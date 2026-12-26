package com.example.todowithspirits.testutil

import com.example.domain.model.BackupTask
import com.example.domain.model.RepeatOption
import com.example.domain.model.Task
import com.example.domain.model.TaskCalendar
import com.example.domain.model.TaskSummary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

fun testBackupTask(
    title: String = "물 2L 마시기",
    startDate: LocalDate = LocalDate.of(2026, 12, 1),
    endTime: LocalTime? = null,
    repeatType: RepeatOption = RepeatOption.NONE,
    repeatDaysOfWeek: List<DayOfWeek> = emptyList(),
    notificationMinutes: Int? = null
) = BackupTask(
    title = title, startDate = startDate, endTime = endTime, isImportant = false,
    notificationMinutes = notificationMinutes, repeatType = repeatType, repeatEndDate = null,
    repeatDaysOfWeek = repeatDaysOfWeek, repeatDaysOfMonth = emptyList(), excludeHoliday = false,
    isCompleted = false, completedAt = null
)

fun testTaskSummary(
    taskId: Long,
    title: String,
    occurrenceDate: LocalDate,
    repeatType: String = "NONE",
    isCompleted: Boolean = false,
    endTime: LocalTime? = null
) = TaskSummary(
    completedAt = if (isCompleted) occurrenceDate.atTime(9, 0) else null,
    createdAt = LocalDateTime.of(2026, 1, 1, 0, 0),
    endTime = endTime ?: LocalTime.of(23, 59, 59),
    excludeHoliday = false, growthType = null, growthValue = 10,
    isAllDay = endTime == null, isCompleted = isCompleted, isImportant = false,
    notificationAt = null, notificationMinutes = null, occurrenceDate = occurrenceDate,
    repeatDaysOfMonth = emptyList(), repeatDaysOfWeek = emptyList(), repeatEndDate = null,
    repeatType = repeatType, taskId = taskId, title = title, updatedAt = LocalDateTime.of(2026, 1, 1, 0, 0)
)

fun testTaskCalendar(items: List<TaskSummary>) = TaskCalendar(
    completedCount = items.count { it.isCompleted },
    inCompleteCount = items.count { !it.isCompleted },
    totalCount = items.size,
    items = items
)

fun testCreatedTask(title: String) = Task(
    completedAt = null, createdAt = null, endTime = null, excludeHoliday = false, growthType = null,
    growthValue = 10, isAllDay = true, isCompleted = false, isImportant = false, notificationAt = null,
    notificationMinutes = null, occurrenceDate = null, repeatDaysOfMonth = emptyList(),
    repeatDaysOfWeek = emptyList(), repeatEndDate = null, repeatType = "NONE", startDate = null,
    taskId = 1, title = title, updatedAt = LocalDateTime.of(2026, 1, 1, 0, 0)
)
