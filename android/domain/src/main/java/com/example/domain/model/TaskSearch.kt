package com.example.domain.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// NEXT: from 날짜부터 미래 방향(날짜 오름차순), PREV: from 전날부터 과거 방향(날짜 내림차순)
enum class TaskSearchDirection { NEXT, PREV }

// 일정 검색 한 페이지. items가 비어 있어도 hasNext가 true일 수 있다(서버가 1년치씩 검색).
data class TaskSearchPage(
    val items: List<TaskSearchItem>,
    val nextCursor: String?,
    val hasNext: Boolean
)

// 할 일 또는 공휴일. 공휴일은 taskId가 null이고 endTime은 23:59:59다.
data class TaskSearchItem(
    val date: LocalDate,
    val taskId: Long?,
    val title: String,
    val endTime: LocalTime,
    val isAllDay: Boolean,
    val isImportant: Boolean,
    val isRepeating: Boolean,
    val isCompleted: Boolean,
    val isHoliday: Boolean
)

// 서버에 저장되는 일정 최근 검색어 (최근순 최대 10개)
data class TaskSearchHistory(
    val historyId: Long,
    val keyword: String,
    val searchedAt: LocalDateTime
)
