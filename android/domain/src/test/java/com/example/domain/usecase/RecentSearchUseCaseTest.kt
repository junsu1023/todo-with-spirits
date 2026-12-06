package com.example.domain.usecase

import com.example.domain.repository.RecentSearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Test

// 최근 검색어 규칙: 맨 앞 추가, 중복은 한 번만, 최대 10개.
class RecentSearchUseCaseTest {
    private class InMemoryRecentSearchRepository(initial: List<String>) : RecentSearchRepository {
        private val state = MutableStateFlow(initial)
        override val recentSearches: StateFlow<List<String>> = state

        override fun save(searches: List<String>) {
            state.value = searches
        }
    }

    @Test fun addMovesExistingQueryToFrontWithoutDuplicate() {
        val repository = InMemoryRecentSearchRepository(listOf("미팅", "마감"))

        AddRecentSearchUseCase(repository)("마감")

        assertEquals(listOf("마감", "미팅"), repository.recentSearches.value)
    }

    @Test fun addKeepsAtMostTenQueries() {
        val repository = InMemoryRecentSearchRepository((1..10).map { "검색$it" })

        AddRecentSearchUseCase(repository)("새 검색")

        assertEquals(10, repository.recentSearches.value.size)
        assertEquals("새 검색", repository.recentSearches.value.first())
        assertEquals("검색9", repository.recentSearches.value.last())
    }

    @Test fun removeAndClear() {
        val repository = InMemoryRecentSearchRepository(listOf("미팅", "마감"))

        RemoveRecentSearchUseCase(repository)("미팅")
        assertEquals(listOf("마감"), repository.recentSearches.value)

        ClearRecentSearchesUseCase(repository)()
        assertEquals(emptyList<String>(), repository.recentSearches.value)
    }
}
