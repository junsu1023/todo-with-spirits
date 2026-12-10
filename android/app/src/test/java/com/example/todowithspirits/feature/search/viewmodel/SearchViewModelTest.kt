package com.example.todowithspirits.feature.search.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.domain.model.TaskSearchItem
import com.example.domain.model.TaskSearchPage
import com.example.domain.usecase.AddRecentSearchUseCase
import com.example.domain.usecase.SearchTasksUseCase
import com.example.todowithspirits.feature.search.state.SearchEffect
import com.example.todowithspirits.feature.search.state.SearchEvent
import com.example.todowithspirits.testutil.FakeRecentSearchRepository
import com.example.todowithspirits.testutil.FakeTaskSearchRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

// 일정 검색 화면: 넘어온 검색어로 바로 서버에 검색하고, 날짜별로 묶는다. 목록 끝에서 다음 페이지를 붙인다.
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

    private fun item(taskId: Long?, title: String, date: LocalDate, isHoliday: Boolean = false) = TaskSearchItem(
        date = date,
        taskId = taskId,
        title = title,
        endTime = LocalTime.of(23, 59, 59),
        isAllDay = true,
        isImportant = false,
        isRepeating = false,
        isCompleted = false,
        isHoliday = isHoliday
    )

    private fun buildViewModel(query: String, repository: FakeTaskSearchRepository) = SearchViewModel(
        savedStateHandle = SavedStateHandle(mapOf(SEARCH_QUERY_ARG to query)),
        addRecentSearchUseCase = AddRecentSearchUseCase(recentSearchRepository),
        searchTasksUseCase = SearchTasksUseCase(repository)
    )

    @Test fun searchesInitialQueryAndGroupsResultsByDate() = runTest(testDispatcher) {
        val repository = FakeTaskSearchRepository(
            pages = mapOf(
                null to TaskSearchPage(
                    items = listOf(
                        item(1, "미팅 준비", LocalDate.of(2026, 12, 10)),
                        item(2, "미팅", LocalDate.of(2026, 12, 10)),
                        item(null, "미팅의 날", LocalDate.of(2026, 12, 12), isHoliday = true)
                    ),
                    nextCursor = null,
                    hasNext = false
                )
            )
        )
        val viewModel = buildViewModel("미팅", repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("미팅", state.input)
        assertEquals(listOf("미팅" to null), repository.requests)
        assertEquals(listOf(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12)), state.dateGroups.map { it.date })
        assertEquals(listOf(1, 2), state.dateGroups.first().items.map { it.id })
        assertTrue(state.hasSearched)
        // 캘린더에서 넘어온 검색어는 최근 검색에 다시 넣지 않는다.
        assertTrue(recentSearchRepository.recentSearches.value.isEmpty())
    }

    @Test fun submittingNewQueryRecordsRecentSearchAndSearchesAgain() = runTest(testDispatcher) {
        val repository = FakeTaskSearchRepository()
        val viewModel = buildViewModel("미팅", repository)
        advanceUntilIdle()

        viewModel.onEvent(SearchEvent.InputChanged("마감"))
        viewModel.onEvent(SearchEvent.Submitted)
        advanceUntilIdle()

        assertEquals("마감", viewModel.uiState.value.query)
        assertEquals(listOf("마감"), recentSearchRepository.recentSearches.value)
        assertEquals(listOf("미팅" to null, "마감" to null), repository.requests)
    }

    @Test fun emptyPageWithHasNextKeepsRequestingAndLoadMoreAppendsNextPage() = runTest(testDispatcher) {
        val repository = FakeTaskSearchRepository(
            pages = mapOf(
                null to TaskSearchPage(emptyList(), nextCursor = "c1", hasNext = true),
                "c1" to TaskSearchPage(listOf(item(1, "미팅", LocalDate.of(2027, 3, 1))), nextCursor = "c2", hasNext = true),
                "c2" to TaskSearchPage(listOf(item(2, "미팅", LocalDate.of(2027, 5, 1))), nextCursor = null, hasNext = false)
            )
        )
        val viewModel = buildViewModel("미팅", repository)
        advanceUntilIdle()

        assertEquals(listOf(1), viewModel.uiState.value.results.map { it.id })

        viewModel.onEvent(SearchEvent.LoadMore)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf(1, 2), state.results.map { it.id })
        assertFalse(state.hasNext)
        assertEquals(listOf<String?>(null, "c1", "c2"), repository.requests.map { it.second })
    }

    @Test fun failedSearchShowsErrorMessage() = runTest(testDispatcher) {
        val repository = FakeTaskSearchRepository(error = IllegalStateException("검색 실패"))
        val viewModel = buildViewModel("미팅", repository)
        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.errorMsg.collect { messages += it }
        }
        advanceUntilIdle()

        assertEquals(listOf("검색 실패"), messages)
    }

    @Test fun clickingItemNavigatesToEditTask() = runTest(testDispatcher) {
        val viewModel = buildViewModel("미팅", FakeTaskSearchRepository())

        viewModel.onEvent(SearchEvent.ItemClicked(7L))

        assertEquals(SearchEffect.NavigateToEditTask(7L), viewModel.effect.first())
    }

    @Test fun blankInitialQueryDoesNotSearch() = runTest(testDispatcher) {
        val repository = FakeTaskSearchRepository()
        val viewModel = buildViewModel("", repository)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.hasSearched)
        assertTrue(repository.requests.isEmpty())
    }
}
