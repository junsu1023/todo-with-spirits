package com.example.todowithspirits.feature.calendar.state

import java.time.LocalDate

sealed interface CalendarEffect {
    data object NavigateBack : CalendarEffect
    // 달력에서 고른 날짜를 일정 추가 화면의 기본 날짜로 넘긴다.
    data class NavigateToAdd(val date: LocalDate) : CalendarEffect
    data class NavigateToEditTask(val taskId: Long) : CalendarEffect
    data class NavigateToSearch(val query: String) : CalendarEffect
}
