package com.example.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

// 기기 캘린더(삼성/구글 등)의 일정 한 회차. 반복 일정은 회차마다 따로 내려온다.
// 서버에 저장하지 않고 보여주기만 하므로 완료·보상 대상이 아니다.
data class DeviceCalendarEvent(
    val eventId: Long,
    val title: String,
    val begin: LocalDateTime,
    val end: LocalDateTime, // 이 시각은 포함하지 않는다. 종일 일정은 다음 날 자정에 끝난다
    val isAllDay: Boolean,
    val calendarName: String
) {
    private val lastDate: LocalDate
        get() = if (end.isAfter(begin)) end.minusNanos(1).toLocalDate() else begin.toLocalDate()

    // 여러 날에 걸친 일정은 걸친 날마다 보여준다.
    fun occursOn(date: LocalDate): Boolean = !date.isBefore(begin.toLocalDate()) && !date.isAfter(lastDate)

    val dates: List<LocalDate>
        get() = generateSequence(begin.toLocalDate()) { it.plusDays(1) }.takeWhile { !it.isAfter(lastDate) }.toList()
}
