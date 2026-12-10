package com.example.todowithspirits.feature.search.state

import androidx.compose.runtime.Immutable
import com.example.todowithspirits.feature.calendar.model.PlanItemData
import java.time.LocalDate

@Immutable
data class SearchUiState(
    val input: String = "",
    val query: String = "",
    // 오늘부터 날짜 오름차순으로 정렬된 검색 결과 (같은 날은 공휴일 → 할 일)
    val results: List<PlanItemData> = emptyList(),
    val hasSearched: Boolean = false,
    // 다음 페이지 요청에 쓰는 서버 커서
    val nextCursor: String? = null,
    val hasNext: Boolean = false,
    val isLoadingMore: Boolean = false
) {
    // 같은 날짜의 일정끼리 묶는다. (화면 왼쪽 날짜 열 하나에 카드 여러 개)
    val dateGroups: List<SearchDateGroup>
        get() = results
            .filter { it.endDate != null }
            .groupBy { it.endDate!! }
            .map { (date, items) -> SearchDateGroup(date, items) }
}

@Immutable
data class SearchDateGroup(
    val date: LocalDate,
    val items: List<PlanItemData>
)
