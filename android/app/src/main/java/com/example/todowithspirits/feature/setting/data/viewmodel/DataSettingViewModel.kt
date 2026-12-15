package com.example.todowithspirits.feature.setting.data.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.usecase.GetDeviceCalendarSyncEnabledUseCase
import com.example.domain.usecase.SetDeviceCalendarSyncEnabledUseCase
import com.example.todowithspirits.feature.setting.data.state.DataSettingEffect
import com.example.todowithspirits.feature.setting.data.state.DataSettingEvent
import com.example.todowithspirits.feature.setting.data.state.DataSettingUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// 삼성/구글 캘린더 연동은 켤 때만 안내 팝업 → 캘린더 권한 요청을 거친다. 끌 때는 바로 끈다.
@HiltViewModel
class DataSettingViewModel @Inject constructor(
    private val getDeviceCalendarSyncEnabledUseCase: GetDeviceCalendarSyncEnabledUseCase,
    private val setDeviceCalendarSyncEnabledUseCase: SetDeviceCalendarSyncEnabledUseCase
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(DataSettingUiState())
    val uiState: StateFlow<DataSettingUiState> = _uiState.asStateFlow()

    private val _effect = Channel<DataSettingEffect>(Channel.BUFFERED)
    val effect: Flow<DataSettingEffect> = _effect.receiveAsFlow()

    fun onEvent(event: DataSettingEvent) {
        when (event) {
            // 설정 앱에서 권한을 끄고 돌아올 수 있어 화면에 돌아올 때마다 다시 확인한다.
            DataSettingEvent.ScreenResumed -> loadDeviceCalendarSync()
            DataSettingEvent.BackClicked,
            DataSettingEvent.ConfirmClicked -> sendEffect(DataSettingEffect.NavigateBack)
            // TODO 백업/동기화/데이터 내보내기 기능이 생기면 연결
            DataSettingEvent.BackupClicked,
            DataSettingEvent.SyncClicked,
            DataSettingEvent.ExportDataClicked -> Unit
            is DataSettingEvent.DeviceCalendarSyncToggled -> toggleDeviceCalendarSync(event.enabled)
            DataSettingEvent.DeviceCalendarDialogCanceled -> _uiState.update { it.copy(isDeviceCalendarDialogVisible = false) }
            DataSettingEvent.DeviceCalendarDialogConfirmed -> {
                _uiState.update { it.copy(isDeviceCalendarDialogVisible = false) }
                sendEffect(DataSettingEffect.RequestCalendarPermission)
            }
            is DataSettingEvent.CalendarPermissionResulted -> onCalendarPermissionResulted(event.isGranted)
        }
    }

    private fun loadDeviceCalendarSync() {
        _uiState.update { it.copy(isDeviceCalendarSyncEnabled = getDeviceCalendarSyncEnabledUseCase()) }
    }

    private fun toggleDeviceCalendarSync(enabled: Boolean) {
        if (enabled) {
            _uiState.update { it.copy(isDeviceCalendarDialogVisible = true) }
        } else {
            setDeviceCalendarSyncEnabledUseCase(false)
            _uiState.update { it.copy(isDeviceCalendarSyncEnabled = false) }
        }
    }

    private fun onCalendarPermissionResulted(isGranted: Boolean) {
        if (!isGranted) {
            sendEffect(DataSettingEffect.ShowCalendarPermissionDenied)
            return
        }

        setDeviceCalendarSyncEnabledUseCase(true)
        loadDeviceCalendarSync()
    }

    private fun sendEffect(effect: DataSettingEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
