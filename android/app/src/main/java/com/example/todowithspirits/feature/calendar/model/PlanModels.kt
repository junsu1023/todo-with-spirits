package com.example.todowithspirits.feature.calendar.model

import androidx.annotation.StringRes
import com.example.domain.model.DeviceCalendarEvent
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
    val isAllDay: Boolean = false,
    // 기기 캘린더(삼성/구글) 일정. 보기만 하므로 완료·펼치기(삭제/수정)가 없다
    val isDeviceEvent: Boolean = false,
    // 목록 key. 기기 캘린더 일정 id는 앱 일정 id와 겹칠 수 있어 따로 만든다
    val key: String = "task-$id"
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

// 여러 날에 걸친 기기 캘린더 일정은 시작한 날이 아니면 종일로 보여준다.
fun DeviceCalendarEvent.toPlanItemData(date: LocalDate): PlanItemData {
    val startsOnDate = begin.toLocalDate() == date
    return PlanItemData(
        id = eventId.toInt(),
        title = title,
        isImportant = false,
        isDone = false,
        endDate = date,
        endTime = begin.toLocalTime().takeIf { startsOnDate && !isAllDay },
        isAllDay = isAllDay || !startsOnDate,
        isDeviceEvent = true,
        key = "device-$eventId-$begin"
    )
}

@get:StringRes
val PlanSortOption.labelRes: Int
    get() = when (this) {
        PlanSortOption.DEADLINE -> R.string.sort_by_time
        PlanSortOption.IMPORTANT -> R.string.sort_by_important
        PlanSortOption.COMPLETE -> R.string.sort_by_complete
    }
