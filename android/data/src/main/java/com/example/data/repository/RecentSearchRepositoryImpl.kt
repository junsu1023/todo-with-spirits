package com.example.data.repository

import com.example.data.datasource.RecentSearchLocalDataSource
import com.example.domain.repository.RecentSearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// 캘린더 검색 패널과 일정 검색 화면이 같은 목록을 보도록 싱글톤으로 두고, 바뀔 때마다 기기에 저장한다.
class RecentSearchRepositoryImpl(
    private val recentSearchLocalDataSource: RecentSearchLocalDataSource
) : RecentSearchRepository {
    private val _recentSearches = MutableStateFlow(recentSearchLocalDataSource.load())
    override val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    override fun save(searches: List<String>) {
        _recentSearches.value = searches
        recentSearchLocalDataSource.save(searches)
    }
}
