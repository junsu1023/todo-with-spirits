package com.example.domain.usecase

import com.example.domain.model.AlarmOption
import com.example.domain.model.BackupTask
import com.example.domain.model.NewTodo
import com.example.domain.model.TaskRestoreResult
import com.example.domain.repository.TaskRepository
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

// 백업한 일정을 지금 로그인한 계정에 새로 만든다. 일부가 실패해도 나머지는 계속 만든다.
// 완료 기록은 다시 만들지 않는다. (완료 시 보상이 지급되어 백업 파일로 보상을 반복해 받을 수 있게 된다)
class RestoreBackupTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(tasks: List<BackupTask>): TaskRestoreResult {
        val restoredCount = tasks.count { taskRepository.createTodo(it.toNewTodo()).isSuccess }
        return TaskRestoreResult(restoredCount = restoredCount, failedCount = tasks.size - restoredCount)
    }
}

private val EndDateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

// 하루 종일이면 서버가 시각을 무시한다.
private fun BackupTask.toNewTodo(): NewTodo = NewTodo(
    title = title,
    isAllDay = isAllDay,
    endDateTime = startDate.atTime(endTime ?: LocalTime.MIDNIGHT).format(EndDateTimeFormatter),
    isImportant = isImportant,
    notificationType = AlarmOption.fromMinutes(notificationMinutes),
    repeatType = repeatType,
    repeatEndDate = repeatEndDate,
    repeatDaysOfWeek = repeatDaysOfWeek,
    repeatDaysOfMonth = repeatDaysOfMonth,
    excludeHoliday = excludeHoliday
)
