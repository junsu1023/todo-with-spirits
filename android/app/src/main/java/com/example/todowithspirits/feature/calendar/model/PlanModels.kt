package com.example.todowithspirits.feature.calendar.model

import androidx.annotation.StringRes
import com.example.domain.model.PlanSortOption
import com.example.domain.model.TaskSummary
import com.example.todowithspirits.R
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

data class PlanItemData(
    val id: Int,
    val title: String,
    val isImportant: Boolean,
    val isDone: Boolean,
    val endDate: LocalDate?,
    val endTime: LocalTime?,
    val isAllDay: Boolean = false
)

// 마감일까지 남은 날짜를 D-n, 당일은 D-Day, 지난 날짜는 D+n으로 표시한다.
fun ddayLabel(endDate: LocalDate, today: LocalDate = LocalDate.now()): String {
    val days = ChronoUnit.DAYS.between(today, endDate)
    return when {
        days > 0 -> "D-$days"
        days < 0 -> "D+${-days}"
        else -> "D-Day"
    }
}

fun TaskSummary.toPlanItemData(): PlanItemData = PlanItemData(
    id = taskId.toInt(),
    title = title,
    isImportant = isImportant,
    isDone = isCompleted,
    endDate = occurrenceDate,
    endTime = endTime,
    isAllDay = isAllDay
)

@get:StringRes
val PlanSortOption.labelRes: Int
    get() = when (this) {
        PlanSortOption.DEADLINE -> R.string.sort_by_time
        PlanSortOption.IMPORTANT -> R.string.sort_by_important
        PlanSortOption.COMPLETE -> R.string.sort_by_complete
    }
