package com.example.data.file

import com.example.data.mapper.toRequest
import com.example.domain.exception.InvalidBackupFileException
import com.example.domain.model.BackupTask
import com.example.domain.model.NewTodo
import com.example.domain.model.RepeatOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// 백업(JSON)·내보내기(CSV) 파일 형식과 반복 일정 생성 요청 매핑을 검증한다.
class TaskFileFormatTest {
    private val single = BackupTask(
        title = "회의, \"주간\"", startDate = LocalDate.of(2026, 12, 30), endTime = LocalTime.of(10, 0),
        isImportant = true, notificationMinutes = 30, repeatType = RepeatOption.NONE, repeatEndDate = null,
        repeatDaysOfWeek = emptyList(), repeatDaysOfMonth = emptyList(), excludeHoliday = false,
        isCompleted = true, completedAt = LocalDateTime.of(2026, 12, 30, 9, 50)
    )
    private val weekly = BackupTask(
        title = "헬스", startDate = LocalDate.of(2026, 12, 7), endTime = null,
        isImportant = false, notificationMinutes = null, repeatType = RepeatOption.WEEKLY,
        repeatEndDate = LocalDate.of(2027, 6, 30), repeatDaysOfWeek = listOf(DayOfWeek.THURSDAY, DayOfWeek.MONDAY),
        repeatDaysOfMonth = emptyList(), excludeHoliday = true, isCompleted = false, completedAt = null
    )

    @Test fun backupJsonRoundTrips() {
        val json = TaskBackupJson.encode(listOf(single, weekly))

        assertEquals(listOf(single, weekly), TaskBackupJson.decode(json))
    }

    @Test fun decodeRejectsOtherJson() {
        assertThrows(InvalidBackupFileException::class.java) { TaskBackupJson.decode("""{"tasks": []}""") }
        assertThrows(InvalidBackupFileException::class.java) { TaskBackupJson.decode("not json") }
    }

    @Test fun decodeRejectsNewerVersion() {
        val json = """{"app": "todo-with-spirits", "version": 99, "tasks": []}"""

        assertThrows(InvalidBackupFileException::class.java) { TaskBackupJson.decode(json) }
    }

    @Test fun decodeRejectsBrokenTask() {
        val json = """{"app": "todo-with-spirits", "version": 1, "tasks": [{"title": "날짜 없음"}]}"""

        assertThrows(InvalidBackupFileException::class.java) { TaskBackupJson.decode(json) }
    }

    @Test fun csvEscapesCellsAndShowsReadableValues() {
        val lines = TaskCsv.encode(listOf(single, weekly)).removePrefix("﻿").split("\r\n")

        assertEquals("제목,날짜,시간,중요,알림,반복,반복 요일,반복 날짜,반복 종료일,공휴일 제외,완료,완료 일시", lines[0])
        assertEquals("\"회의, \"\"주간\"\"\",2026-12-30,10:00,O,30분 전,없음,,,,,O,2026-12-30 09:50", lines[1])
        assertEquals("헬스,2026-12-07,하루 종일,X,없음,매주,월 목,,2027-06-30,O,,", lines[2])
    }

    @Test fun csvStartsWithBomForExcel() {
        assertTrue(TaskCsv.encode(emptyList()).startsWith("﻿"))
    }

    @Test fun singleTodoRequestLeavesRepeatFieldsEmpty() {
        val request = NewTodo(title = "a", isAllDay = true, endDateTime = "2026-12-26T00:00:00").toRequest()

        assertNull(request.repeatType)
        assertNull(request.repeatDaysOfWeek)
        assertNull(request.excludeHoliday)
    }

    @Test fun repeatingTodoRequestCarriesRepeatFields() {
        val request = NewTodo(
            title = "헬스", isAllDay = true, endDateTime = "2026-12-07T00:00:00",
            repeatType = RepeatOption.WEEKLY, repeatEndDate = LocalDate.of(2027, 6, 30),
            repeatDaysOfWeek = listOf(DayOfWeek.MONDAY), excludeHoliday = true
        ).toRequest()

        assertEquals("WEEKLY", request.repeatType)
        assertEquals("2027-06-30", request.repeatEndDate)
        assertEquals(listOf("MONDAY"), request.repeatDaysOfWeek)
        assertEquals(true, request.excludeHoliday)
    }
}
