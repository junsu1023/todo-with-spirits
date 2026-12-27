package com.example.todowithspirits.feature.home.viewmodel

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.core.tag.TAG
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.model.Spirit
import com.example.domain.model.TaskSummary
import com.example.domain.usecase.CancelTaskCompletionUseCase
import com.example.domain.usecase.CompleteTaskUseCase
import com.example.domain.usecase.DeleteTasksUseCase
import com.example.domain.usecase.GetDeviceCalendarEventsUseCase
import com.example.domain.usecase.GetCurrentSpiritUseCase
import com.example.domain.usecase.GetNotificationsUseCase
import com.example.domain.usecase.GetTaskCalendarUseCase
import com.example.todowithspirits.feature.home.state.HomeEffect
import com.example.todowithspirits.feature.home.state.HomeEvent
import com.example.todowithspirits.feature.home.state.HomeTodayTask
import com.example.todowithspirits.feature.home.state.HomeUiState
import com.example.todowithspirits.feature.bestiary.model.SpiritElement
import com.example.todowithspirits.feature.home.state.SpiritInfo
import com.example.todowithspirits.util.HomePreload
import com.example.todowithspirits.util.HomePreloadCache
import com.example.todowithspirits.util.TaskRefreshBus
import dagger.hilt.android.lifecycle.HiltViewModel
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
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTaskCalendarUseCase: GetTaskCalendarUseCase,
    private val completeTaskUseCase: CompleteTaskUseCase,
    private val cancelTaskCompletionUseCase: CancelTaskCompletionUseCase,
    private val deleteTasksUseCase: DeleteTasksUseCase,
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val getCurrentSpiritUseCase: GetCurrentSpiritUseCase,
    private val getDeviceCalendarEventsUseCase: GetDeviceCalendarEventsUseCase,
    private val taskRefreshBus: TaskRefreshBus,
    homePreloadCache: HomePreloadCache
) : BaseViewModel() {
    // 스플래시·첫 정령 선택에서 미리 받아 온 대표 정령과 오늘 일정이 있으면 첫 화면부터 바로 보여준다.
    private val preload: HomePreload? = homePreloadCache.take()?.let { preload ->
        // 미리 받은 뒤 날짜가 바뀌었으면 일정은 어제 것이므로 버린다.
        if (preload.date == LocalDate.now()) preload else preload.copy(todayTasks = null, deviceEvents = null)
    }

    private val _uiState = MutableStateFlow(
        HomeUiState(
            spiritInfo = preload?.spirit?.toSpiritInfo() ?: SpiritInfo(),
            todayTasks = preload?.todayTasks?.map { it.toHomeTodayTask() }.orEmpty(),
            deviceTodayTasks = preload?.deviceEvents?.toDeviceTodayTasks(LocalDate.now()).orEmpty()
        )
    )
    val uiState: StateFlow<HomeUiState> get() = _uiState.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect: Flow<HomeEffect> = _effect.receiveAsFlow()

    init {
        if (preload?.todayTasks == null) loadTodayTasks()

        taskRefreshBus.events
            .onEach { loadTodayTasks() }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.ScreenResumed -> {
                loadUnreadNotificationCount()
                loadRepresentativeSpirit()
                loadDeviceTodayTasks()
            }
            HomeEvent.SettingClicked -> sendEffect(HomeEffect.NavigateToMyPage)
            HomeEvent.AlarmClicked -> sendEffect(HomeEffect.NavigateToAlarm)
            HomeEvent.BestiaryButtonClicked -> sendEffect(HomeEffect.NavigateToBestiary)
            HomeEvent.CalendarButtonClicked -> sendEffect(HomeEffect.NavigateToCalendar)
            HomeEvent.TodayTasksToggled -> toggleTodayTasks()
            is HomeEvent.TodayTaskCompletionChanged -> changeTodayTaskCompletion(event.id, event.isCompleted)
            is HomeEvent.TodayTaskClicked -> _uiState.update { it.copy(selectedTaskId = event.id) }
            HomeEvent.TodayTaskDetailDismissed -> closeTaskDetail()
            is HomeEvent.TodayTaskDeleteClicked -> deleteTodayTask(event.id)
            HomeEvent.SpiritClicked -> toggleSpiritMenu()
            HomeEvent.SpiritMenuAddClicked -> {
                _uiState.update { it.copy(isSpiritMenuVisible = false) }
                sendEffect(HomeEffect.NavigateToAdd)
            }
            HomeEvent.SpiritClothClicked -> {
                _uiState.update { it.copy(isSpiritMenuVisible = false) }
                sendEffect(HomeEffect.NavigateToWardrobe)
            }
            is HomeEvent.TodayTaskEditClicked -> {
                closeTaskDetail()
                sendEffect(HomeEffect.NavigateToEditTask(event.id))
            }
        }
    }

    private fun toggleTodayTasks() {
        _uiState.update { it.copy(isTodayTasksExpanded = !it.isTodayTasksExpanded) }
    }
    private fun loadTodayTasks() {
        viewModelScope.launchWithLoading {
            val today = LocalDate.now()

            getTaskCalendarUseCase(today, today)
                .onSuccess { calendar ->
                    _uiState.update { state ->
                        state.copy(
                            selectedDate = today,
                            todayTasks = calendar.items.map { it.toHomeTodayTask() }
                        )
                    }
                }
                .onFailure {
                    emitErrorMsg(it.localizedMessage ?: "오늘 일정을 불러오지 못했습니다")
                }
        }
    }

    // 설정에서 캘린더 연동을 켜고 끄거나 기기 캘린더에서 일정을 바꾸고 돌아올 수 있어 화면에 돌아올 때마다 다시 읽는다.
    // 연동이 꺼져 있으면 빈 목록이 온다. 실패해도 앱 일정은 그대로 보여준다.
    private fun loadDeviceTodayTasks() {
        viewModelScope.launch {
            val today = LocalDate.now()

            getDeviceCalendarEventsUseCase(from = today, to = today)
                .onSuccess { events -> _uiState.update { it.copy(deviceTodayTasks = events.toDeviceTodayTasks(today)) } }
                .onFailure { Log.e(TAG, "getDeviceCalendarEvents failed!", it) }
        }
    }

    // 정령 선택·도감에서 대표 정령을 바꾸고 돌아올 수 있어 화면에 돌아올 때마다 다시 받는다.
    // 실패하면 이전 정령을 그대로 보여준다.
    private fun loadRepresentativeSpirit() {
        viewModelScope.launch {
            getCurrentSpiritUseCase()
                .onSuccess { spirit -> _uiState.update { it.copy(spiritInfo = spirit.toSpiritInfo()) } }
                .onFailure { Log.e(TAG, "getCurrentSpirit failed!", it) }
        }
    }

    // 안 읽은 알림 개수를 받는 API가 없어 목록을 페이지 단위로 넘기며 센다.
    // 배지는 99개를 넘으면 99+로만 보여 주므로 100개를 세면 멈춘다.
    private fun loadUnreadNotificationCount() {
        viewModelScope.launch {
            var count = 0
            var cursor: String? = null

            while (true) {
                val page = getNotificationsUseCase(size = NotificationPageSize, cursor = cursor).getOrNull() ?: return@launch
                count += page.items.count { !it.read }
                if (count > MaxBadgeCount || !page.hasNext || page.nextCursor == null) break
                cursor = page.nextCursor
            }

            _uiState.update { it.copy(unreadNotificationCount = count.coerceAtMost(MaxBadgeCount + 1)) }
        }
    }

    private fun changeTodayTaskCompletion(id: Long, isCompleted: Boolean) {
        val date = _uiState.value.todayTasks.find { it.id == id }?.date ?: return

        viewModelScope.launchWithLoading {
            val result = if (isCompleted) {
                completeTaskUseCase(id, date).map { }
            } else {
                cancelTaskCompletionUseCase(id, date)
            }

            result
                .onSuccess { taskRefreshBus.notifyTaskChanged() }
                .onFailure {
                    val fallback = if (isCompleted) "완료 처리에 실패했습니다" else "완료 취소에 실패했습니다"
                    emitErrorMsg(it.localizedMessage ?: fallback)
                }
        }
    }
    private fun toggleSpiritMenu() {
        _uiState.update {
            it.copy(
                isTodayTasksExpanded = false,
                isSpiritMenuVisible = !it.isSpiritMenuVisible
            )
        }
    }

    private fun closeTaskDetail() {
        _uiState.update { it.copy(selectedTaskId = null) }
    }

    private fun deleteTodayTask(id: Long) {
        closeTaskDetail()

        viewModelScope.launchWithLoading {
            deleteTasksUseCase(listOf(id))
                .onSuccess { taskRefreshBus.notifyTaskChanged() }
                .onFailure {
                    emitErrorMsg(it.localizedMessage ?: "삭제하지 못했습니다")
                }
        }
    }

    private fun sendEffect(effect: HomeEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

private const val NotificationPageSize = 50
private const val MaxBadgeCount = 99

private fun Spirit.toSpiritInfo(): SpiritInfo = SpiritInfo(
    name = spiritName,
    imageUrl = imageUrl,
    isImageFacingRight = SpiritElement.fromAssetKey(imageKey)?.isImageFacingRight ?: false
)

private fun TaskSummary.toHomeTodayTask(): HomeTodayTask = HomeTodayTask(
    id = taskId,
    title = title,
    isCompleted = isCompleted,
    isImportant = isImportant,
    date = occurrenceDate,
    time = endTime.takeUnless { isAllDay }
)

// 여러 날에 걸친 일정은 시작한 날이 아니면 시각 없이(종일처럼) 보여준다.
private fun List<DeviceCalendarEvent>.toDeviceTodayTasks(today: LocalDate): List<HomeTodayTask> =
    filter { it.occursOn(today) }.map { it.toHomeTodayTask(today) }

private fun DeviceCalendarEvent.toHomeTodayTask(today: LocalDate): HomeTodayTask = HomeTodayTask(
    id = eventId,
    title = title,
    isCompleted = false,
    isImportant = false,
    date = today,
    time = begin.toLocalTime().takeIf { !isAllDay && begin.toLocalDate() == today },
    isDeviceEvent = true,
    key = "device-$eventId-$begin"
)
