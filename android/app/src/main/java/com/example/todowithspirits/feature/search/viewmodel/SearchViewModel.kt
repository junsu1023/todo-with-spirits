package com.example.todowithspirits.feature.search.viewmodel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.core.tag.TAG
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.model.TaskSearchItem
import com.example.domain.usecase.AddRecentSearchUseCase
import com.example.domain.usecase.SearchTasksUseCase
import com.example.todowithspirits.feature.calendar.model.PlanItemData
import com.example.todowithspirits.feature.search.state.SearchEffect
import com.example.todowithspirits.feature.search.state.SearchEvent
import com.example.todowithspirits.feature.search.state.SearchUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

const val SEARCH_QUERY_ARG = "query"

// 서버는 한 번에 일정 기간만 훑어서, 결과가 비어 있어도 hasNext가 true일 수 있다. 빈 페이지는 이 횟수까지 이어서 요청한다.
private const val MAX_EMPTY_PAGES = 5

@HiltViewModel
class SearchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val addRecentSearchUseCase: AddRecentSearchUseCase,
    private val searchTasksUseCase: SearchTasksUseCase
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> get() = _uiState.asStateFlow()

    private val _effect = Channel<SearchEffect>(Channel.BUFFERED)
    val effect: Flow<SearchEffect> = _effect.receiveAsFlow()

    private var searchJob: Job? = null

    init {
        // 캘린더 화면에서 넘어온 검색어는 이미 최근 검색에 들어가 있다.
        val query = savedStateHandle.get<String>(SEARCH_QUERY_ARG).orEmpty()
        _uiState.update { it.copy(input = query) }
        search(query, addToRecent = false)
    }

    fun onEvent(event: SearchEvent) {
        when (event) {
            SearchEvent.BackClicked,
            SearchEvent.CloseClicked -> viewModelScope.launch { _effect.send(SearchEffect.NavigateBack) }
            is SearchEvent.InputChanged -> _uiState.update { it.copy(input = event.input) }
            SearchEvent.Submitted -> search(_uiState.value.input, addToRecent = true)
            SearchEvent.LoadMore -> loadMore()
            is SearchEvent.ItemClicked -> viewModelScope.launch { _effect.send(SearchEffect.NavigateToEditTask(event.taskId)) }
        }
    }

    private fun search(input: String, addToRecent: Boolean) {
        val query = input.trim()
        if (query.isEmpty()) return
        if (addToRecent) addRecentSearchUseCase(query)

        searchJob?.cancel()
        searchJob = viewModelScope.launchWithLoading {
            _uiState.update { it.copy(query = query, results = emptyList(), nextCursor = null, hasNext = false) }
            loadPages(query, cursor = null)
            _uiState.update { it.copy(hasSearched = true) }
        }
    }

    // 목록 끝에 닿으면 다음 페이지를 붙인다. 이미 불러오는 중이면 무시한다.
    private fun loadMore() {
        val state = _uiState.value
        val cursor = state.nextCursor ?: return
        if (!state.hasNext || searchJob?.isActive == true) return

        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            loadPages(state.query, cursor)
            _uiState.update { it.copy(isLoadingMore = false) }
        }
    }

    private suspend fun loadPages(query: String, cursor: String?) {
        var nextCursor = cursor
        repeat(MAX_EMPTY_PAGES) {
            val page = searchTasksUseCase(keyword = query, cursor = nextCursor)
                .onFailure {
                    Log.e(TAG, "searchTasks failed!", it)
                    emitErrorMsg(it.localizedMessage ?: "일정을 검색하지 못했습니다")
                }
                .getOrNull() ?: return

            _uiState.update { state ->
                state.copy(
                    results = state.results + page.items.map { it.toPlanItemData() },
                    nextCursor = page.nextCursor,
                    hasNext = page.hasNext
                )
            }
            nextCursor = page.nextCursor
            if (page.items.isNotEmpty() || !page.hasNext || nextCursor == null) return
        }
    }
}

// 공휴일은 할 일 id가 없어 -1로 둔다. (검색 결과 카드는 id를 쓰지 않는다)
private fun TaskSearchItem.toPlanItemData(): PlanItemData = PlanItemData(
    id = taskId?.toInt() ?: -1,
    title = title,
    isImportant = isImportant,
    isDone = isCompleted,
    endDate = date,
    endTime = endTime,
    isAllDay = isAllDay
)
