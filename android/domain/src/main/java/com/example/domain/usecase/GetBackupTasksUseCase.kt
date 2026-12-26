package com.example.domain.usecase

import com.example.domain.model.BackupTask
import com.example.domain.model.RepeatOption
import com.example.domain.model.TaskSummary
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.TaskRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate
import javax.inject.Inject

// 계정의 일정을 모두 모은다.
// 일정 목록 API가 한 번에 90일까지만 조회되어, 가입 1년 전부터 3년 뒤까지를 나눠 조회한 뒤 일정별로 합친다.
// 반복 일정은 회차별로 오므로 가장 이른 회차 날짜를 반복 시작일로 쓴다.
class GetBackupTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(today: LocalDate = LocalDate.now()): Result<List<BackupTask>> = runCatching {
        val signUpDate = authRepository.getUserProfile().getOrThrow().createdAt.toLocalDate()
        val from = minOf(signUpDate, today).minusYears(PastYears)
        val to = today.plusYears(FutureYears)

        val windows = generateSequence(from) { it.plusDays(WindowDays) }
            .takeWhile { !it.isAfter(to) }
            .map { start -> start to minOf(start.plusDays(WindowDays - 1), to) }
            .toList()

        val occurrences = coroutineScope {
            windows
                .map { (start, end) -> async { taskRepository.getTaskCalendar(start, end).getOrThrow().items } }
                .awaitAll()
                .flatten()
        }

        occurrences
            .groupBy { it.taskId }
            .values
            .map { taskOccurrences -> taskOccurrences.minBy { it.occurrenceDate }.toBackupTask() }
            .sortedWith(compareBy({ it.startDate }, { it.endTime }))
    }
}

private const val PastYears = 1L
private const val FutureYears = 3L
private const val WindowDays = 90L

private fun TaskSummary.toBackupTask(): BackupTask {
    val repeat = RepeatOption.entries.find { it.name == repeatType } ?: RepeatOption.NONE
    val isRepeating = repeat != RepeatOption.NONE

    return BackupTask(
        title = title,
        startDate = occurrenceDate,
        endTime = endTime.takeUnless { isAllDay },
        isImportant = isImportant,
        notificationMinutes = notificationMinutes,
        repeatType = repeat,
        repeatEndDate = repeatEndDate.takeIf { isRepeating },
        repeatDaysOfWeek = if (isRepeating) repeatDaysOfWeek else emptyList(),
        repeatDaysOfMonth = if (isRepeating) repeatDaysOfMonth else emptyList(),
        excludeHoliday = isRepeating && excludeHoliday,
        isCompleted = !isRepeating && isCompleted,
        completedAt = completedAt.takeIf { !isRepeating && isCompleted }
    )
}
