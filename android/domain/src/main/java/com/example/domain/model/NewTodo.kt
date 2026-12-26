package com.example.domain.model

import java.time.DayOfWeek
import java.time.LocalDate

data class NewTodo(
    val title: String,
    val isAllDay: Boolean,
    val endDateTime: String,
    val isImportant: Boolean = false,
    val notificationType: AlarmOption = AlarmOption.NONE,
    // 반복 일정이면 endDateTime의 날짜가 반복 시작일이다.
    val repeatType: RepeatOption = RepeatOption.NONE,
    val repeatEndDate: LocalDate? = null,
    val repeatDaysOfWeek: List<DayOfWeek> = emptyList(), // WEEKLY 필수
    val repeatDaysOfMonth: List<Int> = emptyList(), // MONTHLY 필수
    val excludeHoliday: Boolean = false
)
