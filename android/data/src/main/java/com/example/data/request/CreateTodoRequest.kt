package com.example.data.request

// 반복 필드는 반복 일정일 때만 채운다. null은 Gson이 보내지 않아 서버 기본값(단발성)이 적용된다.
data class CreateTodoRequest(
    val title: String,
    val isAllDay: Boolean,
    val endDateTime: String,
    val isImportant: Boolean = false,
    val notificationType: String = "NONE",
    val repeatType: String? = null,
    val repeatEndDate: String? = null,
    val repeatDaysOfWeek: List<String>? = null,
    val repeatDaysOfMonth: List<Int>? = null,
    val excludeHoliday: Boolean? = null
)
