package com.example.todowithspirits.feature.search.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.domain.usecase.AddRecentSearchUseCase
import com.example.todowithspirits.testutil.FakeRecentSearchRepository
import com.example.todowithspirits.feature.search.model.DummySearchResults
import com.example.todowithspirits.feature.search.state.SearchEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

// 일정 검색 화면: 넘어온 검색어로 바로 검색하고, 날짜별로 묶는다.
// 검색 API가 없어 지금은 검색어와 상관없이 더미 결과를 보여 준다.
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val recentSearchRepository = FakeRecentSearchRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel(query: String) = SearchViewModel(
        savedStateHandle = SavedStateHandle(mapOf(SEARCH_QUERY_ARG to query)),
        addRecentSearchUseCase = AddRecentSearchUseCase(recentSearchRepository)
    )

    @Test fun searchesInitialQueryAndGroupsResultsByDateInOrder() {
        val viewModel = buildViewModel("미팅")

        val state = viewModel.uiState.value
        assertEquals("미팅", state.input)
        assertEquals(DummySearchResults, state.results)
        assertEquals(
            listOf(LocalDate.of(2026, 11, 25), LocalDate.of(2026, 11, 26)),
            state.dateGroups.take(2).map { it.date }
        )
        assertEquals(listOf(1, 2), state.dateGroups.first().items.map { it.id })
        assertTrue(recentSearchRepository.recentSearches.value.isEmpty())
    }

    @Test fun submittingNewQueryRecordsRecentSearch() {
        val viewModel = buildViewModel("미팅")

        viewModel.onEvent(SearchEvent.InputChanged("마감"))
        viewModel.onEvent(SearchEvent.Submitted)

        assertEquals("마감", viewModel.uiState.value.query)
        assertEquals(listOf("마감"), recentSearchRepository.recentSearches.value)
    }

    @Test fun blankInitialQueryDoesNotSearch() {
        val viewModel = buildViewModel("")

        assertTrue(!viewModel.uiState.value.hasSearched)
    }
}
