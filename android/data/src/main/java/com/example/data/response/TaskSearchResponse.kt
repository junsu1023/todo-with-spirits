package com.example.data.response

// 일정 검색 한 페이지. items가 비어 있어도 hasNext가 true일 수 있다(1년치씩 검색).
data class TaskSearchResponse(
    val items: List<TaskSearchItemResponse>,
    val nextCursor: String?,
    val hasNext: Boolean
)

// type은 TASK(할 일) 또는 HOLIDAY(공휴일). 공휴일은 taskId가 null이다.
data class TaskSearchItemResponse(
    val type: String,
    val date: String,
    val taskId: Long?,
    val title: String,
    val endTime: String,
    val isAllDay: Boolean,
    val isImportant: Boolean,
    val isRepeating: Boolean,
    val isCompleted: Boolean,
    val isHoliday: Boolean
)

data class TaskSearchHistoryResponse(
    val historyId: Long,
    val keyword: String,
    val searchedAt: String
)
