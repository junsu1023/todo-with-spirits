package com.example.domain.repository

import kotlinx.coroutines.flow.StateFlow

// 일정 검색의 최근 검색어. 기기에 저장되어 앱을 다시 켜도 남는다.
// 목록을 어떻게 바꿀지(순서, 중복, 개수)는 UseCase가 정하고, Repository는 받은 목록을 그대로 보관한다.
interface RecentSearchRepository {
    val recentSearches: StateFlow<List<String>>

    fun save(searches: List<String>)
}
