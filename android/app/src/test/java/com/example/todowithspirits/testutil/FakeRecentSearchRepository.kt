package com.example.todowithspirits.testutil

import com.example.domain.repository.RecentSearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// 최근 검색어 저장소 더블. 저장된 목록을 메모리에 들고 있다.
class FakeRecentSearchRepository(initial: List<String> = emptyList()) : RecentSearchRepository {
    override val recentSearches: StateFlow<List<String>> get() = _recentSearches
    private val _recentSearches = MutableStateFlow(initial)

    override fun save(searches: List<String>) {
        _recentSearches.value = searches
    }
}
