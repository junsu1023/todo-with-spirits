package com.example.todowithspirits.feature.calendar.viewmodel

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.core.tag.TAG
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.model.PlanSortOption
import com.example.domain.usecase.CancelTaskCompletionUseCase
import com.example.domain.usecase.CompleteTaskUseCase
import com.example.domain.usecase.DeleteTaskSearchHistoriesUseCase
import com.example.domain.usecase.DeleteTasksUseCase
import com.example.domain.usecase.GetDeviceCalendarEventsUseCase
import com.example.domain.usecase.GetDisplaySettingUseCase
import com.example.domain.usecase.GetTaskCalendarUseCase
import com.example.domain.usecase.GetTaskSearchHistoriesUseCase
import com.example.todowithspirits.feature.calendar.model.PlanItemData
import com.example.todowithspirits.feature.calendar.model.toPlanItemData
import com.example.todowithspirits.feature.calendar.state.CalendarEffect
import com.example.todowithspirits.feature.calendar.state.CalendarEvent
import com.example.todowithspirits.feature.calendar.state.CalendarUiState
import com.example.todowithspirits.util.TaskRefreshBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val getTaskCalendarUseCase: GetTaskCalendarUseCase,
    private val deleteTasksUseCase: DeleteTasksUseCase,
    private val completeTaskUseCase: CompleteTaskUseCase,
    private val cancelTaskCompletionUseCase: CancelTaskCompletionUseCase,
    private val taskRefreshBus: TaskRefreshBus,
    private val getTaskSearchHistoriesUseCase: GetTaskSearchHistoriesUseCase,
    private val deleteTaskSearchHistoriesUseCase: DeleteTaskSearchHistoriesUseCase,
    private val getDisplaySettingUseCase: GetDisplaySettingUseCase,
    private val getDeviceCalendarEventsUseCase: GetDeviceCalendarEventsUseCase
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> get() = _uiState.asStateFlow()

    private val _effect = Channel<CalendarEffect>(Channel.BUFFERED)
    val effect: Flow<CalendarEffect> = _effect.receiveAsFlow()

    // 기기 캘린더 일정 전체(최근 3개월 ~ 1년 후). 날짜를 바꿀 때마다 기기에 다시 묻지 않도록 화면에 들어올 때 한 번 받아 둔다.
    private var deviceEvents: List<DeviceCalendarEvent> = emptyList()

    // 서버와 맞추는 중인 완료 토글 (taskId → 사용자가 마지막으로 누른 완료 상태).
    // 응답 전에 목록을 다시 받아도 화면의 체크가 되돌아가지 않게 덮어쓴다.
    private val pendingCompletions = mutableMapOf<Long, Boolean>()

    init {
        loadPlans()
        loadCalendarEvents()
        loadDdayVisibility()
        loadDeviceEvents()

        // 이미 화면에 목록이 있으므로 다른 화면·완료 토글로 인한 갱신은 로딩 없이 받는다.
        taskRefreshBus.events
            .onEach {
                loadPlans(showLoading = false)
                loadCalendarEvents(showLoading = false)
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: CalendarEvent) {
        when (event) {
            CalendarEvent.BackClicked -> sendEffect(CalendarEffect.NavigateBack)
            CalendarEvent.AddClicked -> sendEffect(CalendarEffect.NavigateToAdd(_uiState.value.selectedDate))
            is CalendarEvent.DateSelected -> selectDate(event.date)
            is CalendarEvent.MonthChanged -> changeMonth(event.month)
            CalendarEvent.YearMonthClicked -> _uiState.update { it.copy(isDatePickerOpen = true) }
            CalendarEvent.DatePickerDismissed -> _uiState.update { it.copy(isDatePickerOpen = false) }
            is CalendarEvent.DatePicked -> {
                _uiState.update { it.copy(isDatePickerOpen = false) }
                selectDate(event.date)
            }
            CalendarEvent.HideCompletedToggled -> toggleHideCompleted()
            is CalendarEvent.SortOptionSelected -> _uiState.update { it.copy(sortOption = event.option) }
            is CalendarEvent.TaskClicked -> _uiState.update {
                it.copy(expandedTaskId = if (it.expandedTaskId == event.taskId) null else event.taskId)
            }
            is CalendarEvent.TaskCompletionToggled -> toggleTaskCompletion(event.taskId.toLong(), event.isDone, event.date)
            is CalendarEvent.TaskDeleteClicked -> deleteTask(event.taskId.toLong())
            is CalendarEvent.TaskEditClicked -> sendEffect(CalendarEffect.NavigateToEditTask(event.taskId.toLong()))
            CalendarEvent.SearchClicked -> {
                _uiState.update { it.copy(isSearchOpen = true) }
                loadRecentSearches()
            }
            CalendarEvent.SearchClosed -> _uiState.update { it.copy(isSearchOpen = false, searchInput = "") }
            is CalendarEvent.SearchInputChanged -> _uiState.update { it.copy(searchInput = event.input) }
            CalendarEvent.SearchSubmitted -> search(_uiState.value.searchInput)
            is CalendarEvent.RecentSearchClicked -> search(event.query)
            is CalendarEvent.RecentSearchRemoved -> deleteRecentSearches(listOf(event.historyId))
            CalendarEvent.RecentSearchesCleared -> deleteRecentSearches(_uiState.value.recentSearches.map { it.historyId })
        }
    }

    // 패널을 닫고 일정 검색 화면으로 이동한다. 최근 검색어는 검색 API를 부를 때 서버가 저장한다.
    private fun search(input: String) {
        val query = input.trim()
        if (query.isEmpty()) return

        _uiState.update { it.copy(isSearchOpen = false, searchInput = "") }
        sendEffect(CalendarEffect.NavigateToSearch(query))
    }

    // 검색 패널이 열릴 때 서버의 최근 검색어를 받아 온다. 실패하면 목록 없이 검색창만 보인다.
    private fun loadRecentSearches() {
        viewModelScope.launch {
            getTaskSearchHistoriesUseCase()
                .onSuccess { histories -> _uiState.update { it.copy(recentSearches = histories) } }
                .onFailure {
                    emitErrorMsg(it.localizedMessage ?: "최근 검색어를 불러오지 못했습니다")
                }
        }
    }

    // 서버가 삭제 후 남은 목록을 돌려주므로 그대로 반영한다.
    private fun deleteRecentSearches(historyIds: List<Long>) {
        if (historyIds.isEmpty()) return

        viewModelScope.launch {
            deleteTaskSearchHistoriesUseCase(historyIds)
                .onSuccess { histories -> _uiState.update { it.copy(recentSearches = histories) } }
                .onFailure {
                    emitErrorMsg(it.localizedMessage ?: "최근 검색어를 삭제하지 못했습니다")
                }
        }
    }

    private fun selectDate(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date, expandedTaskId = null, devicePlans = devicePlansOn(date)) }
        loadPlans()
    }

    // 연동이 꺼져 있으면 빈 목록이 온다. 실패해도 앱 일정은 그대로 보여준다.
    private fun loadDeviceEvents() {
        viewModelScope.launch {
            getDeviceCalendarEventsUseCase()
                .onSuccess { events ->
                    deviceEvents = events
                    _uiState.update {
                        it.copy(
                            devicePlans = devicePlansOn(it.selectedDate),
                            deviceEventDates = events.flatMap { event -> event.dates }.toSet()
                        )
                    }
                }
                .onFailure { Log.e(TAG, "getDeviceCalendarEvents failed!", it) }
        }
    }

    private fun devicePlansOn(date: LocalDate): List<PlanItemData> =
        deviceEvents.filter { it.occursOn(date) }.map { it.toPlanItemData(date) }

    private fun changeMonth(month: YearMonth) {
        if (month == _uiState.value.calendarMonth) return

        _uiState.update { it.copy(calendarMonth = month) }
        loadCalendarEvents()
    }

    private fun toggleHideCompleted() {
        _uiState.update {
            val hidden = !it.isHidden
            val sortOption = if (hidden && it.sortOption == PlanSortOption.COMPLETE) {
                PlanSortOption.DEADLINE
            } else {
                it.sortOption
            }

            it.copy(isHidden = hidden, sortOption = sortOption)
        }
    }

    // 체크는 바로 반영하고 서버 요청은 로딩 없이 보낸다.
    // 요청 중에 다시 눌러도 화면은 바로 바꾸고, 일정마다 요청을 하나씩 보내며 마지막으로 누른 상태에 맞춘다.
    private fun toggleTaskCompletion(taskId: Long, isDone: Boolean, taskDate: LocalDate?) {
        val targetDone = !isDone
        val isSyncing = taskId in pendingCompletions
        pendingCompletions[taskId] = targetDone
        setPlanDone(taskId, targetDone)

        if (!isSyncing) syncTaskCompletion(taskId, serverDone = isDone, date = taskDate ?: _uiState.value.selectedDate)
    }

    private fun syncTaskCompletion(taskId: Long, serverDone: Boolean, date: LocalDate) {
        viewModelScope.launch {
            var confirmedDone = serverDone
            var failure: Throwable? = null

            while (failure == null) {
                val targetDone = pendingCompletions[taskId] ?: break
                if (targetDone == confirmedDone) break

                val result = if (targetDone) completeTaskUseCase(taskId, date).map { } else cancelTaskCompletionUseCase(taskId, date)
                result
                    .onSuccess { confirmedDone = targetDone }
                    .onFailure { failure = it }
            }
            pendingCompletions.remove(taskId)

            // 실패하면 서버에 마지막으로 반영된 상태로 되돌린다.
            failure?.let {
                setPlanDone(taskId, confirmedDone)
                val fallback = if (confirmedDone) "완료 취소에 실패했습니다" else "완료 처리에 실패했습니다"
                emitErrorMsg(it.localizedMessage ?: fallback)
            }
            if (confirmedDone != serverDone) taskRefreshBus.notifyTaskChanged()
        }
    }

    private fun setPlanDone(taskId: Long, isDone: Boolean) {
        _uiState.update { state ->
            state.copy(plans = state.plans.map { if (it.id.toLong() == taskId) it.copy(isDone = isDone) else it })
        }
    }

    private fun sendEffect(effect: CalendarEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }

    private fun loadPlans(showLoading: Boolean = true) {
        launchLoadable(showLoading) {
            val selectedDate = _uiState.value.selectedDate

            getTaskCalendarUseCase(selectedDate, selectedDate)
                .onSuccess { calendar ->
                    val plans = calendar.items.map { item ->
                        val plan = item.toPlanItemData()
                        pendingCompletions[item.taskId]?.let { plan.copy(isDone = it) } ?: plan
                    }
                    _uiState.update { it.copy(plans = plans) }
                }
                .onFailure {
                    emitErrorMsg(it.localizedMessage ?: "플랜을 불러오지 못했습니다")
                }
        }
    }

    private fun deleteTask(taskId: Long) {
        viewModelScope.launchWithLoading {
            deleteTasksUseCase(listOf(taskId))
                .onSuccess {
                    taskRefreshBus.notifyTaskChanged()
                }
                .onFailure {
                    emitErrorMsg(it.localizedMessage ?: "삭제하지 못했습니다")
                }
        }
    }

    // 디스플레이 설정의 "플랜 디데이 표시"를 따른다. 불러오지 못하면 표시하지 않는다.
    private fun loadDdayVisibility() {
        viewModelScope.launch {
            getDisplaySettingUseCase()
                .onSuccess { setting -> _uiState.update { it.copy(isDdayVisible = setting.ddayDisplayEnabled) } }
        }
    }

    private fun loadCalendarEvents(showLoading: Boolean = true) {
        launchLoadable(showLoading) {
            val month = _uiState.value.calendarMonth
            val monthStart = month.atDay(1)
            val monthEnd = month.atEndOfMonth()

            getTaskCalendarUseCase(monthStart, monthEnd)
                .onSuccess { calendar ->
                    val events = calendar.items
                        .groupBy { it.occurrenceDate }
                        .mapValues { (_, items) -> items.count { it.isImportant } }

                    _uiState.update { it.copy(calendarEvents = events) }
                }
                .onFailure {
                    emitErrorMsg(it.localizedMessage ?: "캘린더 일정을 불러오지 못했습니다")
                }
        }
    }

    // launchWithLoading과 같은 에러 처리에서 로딩 표시만 뺀다.
    private fun launchLoadable(showLoading: Boolean, block: suspend CoroutineScope.() -> Unit) {
        if (showLoading) {
            viewModelScope.launchWithLoading(block = block)
            return
        }
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitErrorMsg(e.localizedMessage ?: "알 수 없는 에러 발생")
            }
        }
    }
}
