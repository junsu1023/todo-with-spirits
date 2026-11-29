package com.example.todowithspirits.feature.alarm.viewmodel

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.core.tag.TAG
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.usecase.GetNotificationsUseCase
import com.example.domain.usecase.MarkAllNotificationsReadUseCase
import com.example.todowithspirits.feature.alarm.state.AlarmEffect
import com.example.todowithspirits.feature.alarm.state.AlarmEvent
import com.example.todowithspirits.feature.alarm.state.AlarmUiState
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

/*
TODO 알림 실시간성 미지원 상태 (보류):
현재는 AlarmScreen 진입 시 loadNotifications()로 목록을 한 번만 fetch한다. 폴링/구독 로직이 없어서
화면에 머무는 동안 서버에 새 알림이 생겨도 반영되지 않는다(화면을 벗어났다 재진입해야 갱신됨).
알림은 비동기로 아무 때나 발생하는 특성상 실시간 반영이 중요하므로, 추후 아래 중 하나로 보완이 필요하다.
- 화면이 보이는 동안 짧은 주기(예: 15~30초)로 재조회하는 폴링
- FCM 푸시 연동(백엔드의 푸시 발송 지원 필요) 후 수신 시 목록 갱신
*/
@HiltViewModel
class AlarmViewModel @Inject constructor(
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val markAllNotificationsReadUseCase: MarkAllNotificationsReadUseCase
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(AlarmUiState())
    val uiState: StateFlow<AlarmUiState> get() = _uiState.asStateFlow()

    private val _effect = Channel<AlarmEffect>(Channel.BUFFERED)
    val effect: Flow<AlarmEffect> = _effect.receiveAsFlow()

    private var loadMoreJob: Job? = null

    init {
        loadNotifications()
    }

    fun onEvent(event: AlarmEvent) {
        when (event) {
            AlarmEvent.BackClicked -> leaveScreen(AlarmEffect.NavigateBack)
            AlarmEvent.SettingClicked -> leaveScreen(AlarmEffect.NavigateToSetting)
            AlarmEvent.ListEndReached -> loadMore()
        }
    }

    // 화면을 벗어날 때(뒤로가기/설정 아이콘) 새 알림을 모두 읽음 처리한다.
    private fun leaveScreen(effect: AlarmEffect) {
        markAllAsRead()
        sendEffect(effect)
    }

    private fun loadNotifications() {
        viewModelScope.launchWithLoading {
            getNotificationsUseCase()
                .onSuccess { page ->
                    Log.d(TAG, "loadNotifications = $page")
                    _uiState.update {
                        it.copy(
                            notifications = page.items,
                            nextCursor = page.nextCursor,
                            hasNext = page.hasNext
                        )
                    }
                }
                .onFailure {
                    Log.e(TAG, "loadNotifications failed!", it)
                    emitErrorMsg(it.localizedMessage ?: "알림을 불러오지 못했습니다")
                }
        }
    }

    // 스크롤 중 화면 전체를 덮지 않도록 로딩 오버레이 없이 불러온다. 요청이 겹쳐 같은 페이지를 두 번 붙이지 않게 막는다.
    private fun loadMore() {
        val state = _uiState.value
        val cursor = state.nextCursor
        if (!state.hasNext || cursor == null || loadMoreJob?.isActive == true) return

        loadMoreJob = viewModelScope.launch {
            getNotificationsUseCase(cursor = cursor)
                .onSuccess { page ->
                    Log.d(TAG, "loadMore notifications = $page")
                    _uiState.update {
                        it.copy(
                            notifications = it.notifications + page.items,
                            nextCursor = page.nextCursor,
                            hasNext = page.hasNext
                        )
                    }
                }
                .onFailure {
                    Log.e(TAG, "loadMore notifications failed!", it)
                    emitErrorMsg(it.localizedMessage ?: "알림을 불러오지 못했습니다")
                }
        }
    }

    // 화면 이탈을 막을 필요는 없어서 로딩 상태 없이 백그라운드로 요청만 보내고,
    // 실패해도 사용자에게 별도 안내는 하지 않는다.
    private fun markAllAsRead() {
        if (_uiState.value.notifications.none { !it.read }) return

        viewModelScope.launch {
            markAllNotificationsReadUseCase()
                .onFailure { Log.e(TAG, "markAllNotificationsRead failed!", it) }
        }
    }

    private fun sendEffect(effect: AlarmEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
