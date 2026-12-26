package com.example.todowithspirits.usecase

import com.example.domain.model.AlarmOption
import com.example.domain.model.RepeatOption
import com.example.domain.usecase.GetBackupTasksUseCase
import com.example.domain.usecase.RestoreBackupTasksUseCase
import com.example.todowithspirits.testutil.FakeAuthRepository
import com.example.todowithspirits.testutil.FakeTaskRepository
import com.example.todowithspirits.testutil.testBackupTask
import com.example.todowithspirits.testutil.testCreatedTask
import com.example.todowithspirits.testutil.testTaskCalendar
import com.example.todowithspirits.testutil.testTaskSummary
import com.example.todowithspirits.testutil.testUserProfile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

// 백업할 일정을 모으는 방식과, 백업한 일정을 다시 만드는 요청을 검증한다.
class BackupTasksUseCaseTest {
    private val today = LocalDate.of(2026, 12, 26)
    private val taskRepository = FakeTaskRepository()
    private val authRepository = FakeAuthRepository().apply {
        userProfileResponse.complete(Result.success(testUserProfile())) // 가입일 2026-11-22
    }

    @Test fun collectsFromYearBeforeSignUpToThreeYearsLaterWithin90DayWindows() = runTest {
        GetBackupTasksUseCase(taskRepository, authRepository)(today).getOrThrow()

        val ranges = taskRepository.calendarRanges.map { it.first!! to it.second!! }
        assertEquals(LocalDate.of(2025, 11, 22), ranges.minOf { it.first })
        assertEquals(LocalDate.of(2029, 12, 26), ranges.maxOf { it.second })
        assertTrue(ranges.all { ChronoUnit.DAYS.between(it.first, it.second) <= 90 })
        // 기간이 비거나 겹치지 않고 이어진다.
        ranges.sortedBy { it.first }.zipWithNext().forEach { (prev, next) ->
            assertEquals(prev.second.plusDays(1), next.first)
        }
    }

    @Test fun mergesRepeatingOccurrencesIntoOneTaskStartingAtEarliestDate() = runTest {
        val firstRoutineDate = LocalDate.of(2025, 12, 1)
        val meetingDate = LocalDate.of(2026, 12, 30)
        taskRepository.taskCalendarResultFor = { from, to ->
            val items = buildList {
                val routineDate = if (from == LocalDate.of(2025, 11, 22)) firstRoutineDate else from!!
                add(testTaskSummary(1, "스트레칭", routineDate, repeatType = "DAILY", isCompleted = routineDate == firstRoutineDate))
                if (meetingDate in from!!..to!!) {
                    add(testTaskSummary(2, "회의", meetingDate, isCompleted = true, endTime = LocalTime.of(10, 0)))
                }
            }
            Result.success(testTaskCalendar(items))
        }

        val tasks = GetBackupTasksUseCase(taskRepository, authRepository)(today).getOrThrow()

        val routine = tasks.single { it.title == "스트레칭" }
        assertEquals(firstRoutineDate, routine.startDate)
        assertEquals(RepeatOption.DAILY, routine.repeatType)
        assertFalse(routine.isCompleted) // 반복 일정의 회차별 완료는 담지 않는다
        assertTrue(routine.isAllDay)

        val meeting = tasks.single { it.title == "회의" }
        assertEquals(LocalTime.of(10, 0), meeting.endTime)
        assertTrue(meeting.isCompleted)
        assertEquals(2, tasks.size)
    }

    @Test fun failsWhenAnyWindowFails() = runTest {
        taskRepository.taskCalendarResultFor = { from, _ ->
            if (from == LocalDate.of(2026, 2, 20)) Result.failure(IllegalStateException("네트워크 오류"))
            else Result.success(testTaskCalendar(emptyList()))
        }

        assertTrue(GetBackupTasksUseCase(taskRepository, authRepository)(today).isFailure)
    }

    @Test fun restoreCreatesRepeatingTaskWithRepeatFields() = runTest {
        taskRepository.createTodoResult = Result.success(testCreatedTask("x"))
        val backup = testBackupTask(
            title = "헬스",
            startDate = LocalDate.of(2026, 12, 7),
            endTime = LocalTime.of(19, 30),
            repeatType = RepeatOption.WEEKLY,
            repeatDaysOfWeek = listOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
            notificationMinutes = 30
        )

        val result = RestoreBackupTasksUseCase(taskRepository)(listOf(backup))

        assertEquals(1, result.restoredCount)
        val todo = taskRepository.createdTodos.single()
        assertEquals("2026-12-07T19:30:00", todo.endDateTime)
        assertFalse(todo.isAllDay)
        assertEquals(AlarmOption.THIRTY_MINUTES, todo.notificationType)
        assertEquals(RepeatOption.WEEKLY, todo.repeatType)
        assertEquals(listOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY), todo.repeatDaysOfWeek)
    }

    @Test fun restoreContinuesAfterFailureAndCountsIt() = runTest {
        taskRepository.createTodoResultFor = { todo ->
            if (todo.title == "실패") Result.failure(IllegalStateException("서버 오류")) else Result.success(testCreatedTask(todo.title))
        }

        val result = RestoreBackupTasksUseCase(taskRepository)(
            listOf(testBackupTask("하나"), testBackupTask("실패"), testBackupTask("셋"))
        )

        assertEquals(2, result.restoredCount)
        assertEquals(1, result.failedCount)
        assertEquals(3, taskRepository.createdTodos.size)
    }
}
