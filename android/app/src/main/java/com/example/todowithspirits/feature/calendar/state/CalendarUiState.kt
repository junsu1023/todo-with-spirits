package com.example.todowithspirits.feature.calendar.state

import androidx.compose.runtime.Immutable
import com.example.domain.model.PlanSortOption
import com.example.domain.model.TaskSearchHistory
import com.example.todowithspirits.feature.calendar.model.PlanItemData
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

@Immutable
data class CalendarUiState(
    val isHidden: Boolean = false,
    val selectedDate: LocalDate = LocalDate.now(),
    val calendarMonth: YearMonth = YearMonth.now(),
    val calendarEvents: Map<LocalDate, Int> = emptyMap(),
    val sortOption: PlanSortOption = PlanSortOption.DEADLINE,
    val plans: List<PlanItemData> = emptyList(),
    val expandedTaskId: Int? = null,
    val isSearchOpen: Boolean = false,
    val searchInput: String = "",
    // 서버에 저장된 최근 검색어 (최근순). 검색 패널을 열 때마다 새로 받는다.
    val recentSearches: List<TaskSearchHistory> = emptyList(),
    val isDdayVisible: Boolean = false,
    val isDatePickerOpen: Boolean = false
) {
    val sortOptions: List<PlanSortOption>
        get() = PlanSortOption.entries.filter { !(isHidden && it == PlanSortOption.COMPLETE) }

    val visiblePlans: List<PlanItemData>
        get() {
            val filtered = plans.filter { !isHidden || !it.isDone }
            return when (sortOption) {
                PlanSortOption.DEADLINE -> filtered.sortedWith(
                    compareBy<PlanItemData> { it.endDate == null && it.endTime == null && it.isAllDay }
                        .thenBy { it.endDate ?: LocalDate.MAX }
                        .thenBy { it.endTime ?: LocalTime.MAX }
                )
                PlanSortOption.IMPORTANT -> filtered.sortedWith(
                    compareByDescending<PlanItemData> { it.isImportant }.thenBy { it.title }
                )
                PlanSortOption.COMPLETE -> filtered.sortedWith(
                    compareByDescending<PlanItemData> { it.isDone }.thenBy { it.title }
                )
            }
        }
}