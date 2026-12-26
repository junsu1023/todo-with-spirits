package com.example.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// 백업 파일·내보내기 파일에 담는 일정 1건. 다른 계정에서 같은 일정을 다시 만들 수 있는 정보를 담는다.
data class BackupTask(
    val title: String,
    val startDate: LocalDate, // 단발성: 날짜 / 반복: 반복 시작일
    val endTime: LocalTime?, // 하루 종일이면 null
    val isImportant: Boolean,
    val notificationMinutes: Int?,
    val repeatType: RepeatOption,
    val repeatEndDate: LocalDate?,
    val repeatDaysOfWeek: List<DayOfWeek>,
    val repeatDaysOfMonth: List<Int>,
    val excludeHoliday: Boolean,
    // 완료 기록은 내보내기에서 보여주기만 한다. 다시 만들면 보상이 또 지급되므로 동기화하지 않는다. (반복 일정은 항상 false)
    val isCompleted: Boolean,
    val completedAt: LocalDateTime?
) {
    val isAllDay: Boolean get() = endTime == null
}

// 백업 파일로 일정을 다시 만든 결과
data class TaskRestoreResult(
    val restoredCount: Int,
    val failedCount: Int
)
