package com.example.todowithspirits.feature.setting.data.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.exception.InvalidBackupFileException
import com.example.domain.model.BackupTask
import com.example.domain.usecase.ExportTasksCsvUseCase
import com.example.domain.usecase.GetBackupTasksUseCase
import com.example.domain.usecase.GetDeviceCalendarSyncEnabledUseCase
import com.example.domain.usecase.ReadTaskBackupFileUseCase
import com.example.domain.usecase.RestoreBackupTasksUseCase
import com.example.domain.usecase.SetDeviceCalendarSyncEnabledUseCase
import com.example.domain.usecase.WriteTaskBackupFileUseCase
import com.example.todowithspirits.feature.setting.data.state.DataSettingEffect
import com.example.todowithspirits.feature.setting.data.state.DataSettingEvent
import com.example.todowithspirits.feature.setting.data.state.DataSettingUiState
import com.example.todowithspirits.util.TaskRefreshBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

// 삼성/구글 캘린더 연동은 켤 때만 안내 팝업 → 캘린더 권한 요청을 거친다. 끌 때는 바로 끈다.
// 백업: 일정을 모두 모은 뒤 저장 위치를 골라 JSON 파일로 저장한다. (다른 계정에서 동기화로 불러온다)
// 동기화: 백업 파일을 골라 일정 수를 확인받은 뒤 지금 계정에 일정을 새로 만든다.
// 데이터 내보내기: 일정을 모두 모은 뒤 저장 위치를 골라 CSV 파일로 저장한다.
@HiltViewModel
class DataSettingViewModel @Inject constructor(
    private val getDeviceCalendarSyncEnabledUseCase: GetDeviceCalendarSyncEnabledUseCase,
    private val setDeviceCalendarSyncEnabledUseCase: SetDeviceCalendarSyncEnabledUseCase,
    private val getBackupTasksUseCase: GetBackupTasksUseCase,
    private val writeTaskBackupFileUseCase: WriteTaskBackupFileUseCase,
    private val readTaskBackupFileUseCase: ReadTaskBackupFileUseCase,
    private val restoreBackupTasksUseCase: RestoreBackupTasksUseCase,
    private val exportTasksCsvUseCase: ExportTasksCsvUseCase,
    private val taskRefreshBus: TaskRefreshBus
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(DataSettingUiState())
    val uiState: StateFlow<DataSettingUiState> = _uiState.asStateFlow()

    private val _effect = Channel<DataSettingEffect>(Channel.BUFFERED)
    val effect: Flow<DataSettingEffect> = _effect.receiveAsFlow()

    // 백업·내보내기: 저장 위치를 고르는 동안 모아 둔 일정 / 동기화: 확인 팝업을 띄운 동안 파일에서 읽은 일정
    private var pendingTasks: List<BackupTask> = emptyList()

    fun onEvent(event: DataSettingEvent) {
        when (event) {
            // 설정 앱에서 권한을 끄고 돌아올 수 있어 화면에 돌아올 때마다 다시 확인한다.
            DataSettingEvent.ScreenResumed -> loadDeviceCalendarSync()
            DataSettingEvent.BackClicked,
            DataSettingEvent.ConfirmClicked -> sendEffect(DataSettingEffect.NavigateBack)
            DataSettingEvent.BackupClicked -> collectTasks { sendEffect(DataSettingEffect.CreateBackupFile(fileName("backup", "json"))) }
            DataSettingEvent.ExportDataClicked -> collectTasks { sendEffect(DataSettingEffect.CreateCsvFile(fileName("tasks", "csv"))) }
            DataSettingEvent.SyncClicked -> sendEffect(DataSettingEffect.PickBackupFile)
            is DataSettingEvent.BackupFileCreated -> writeBackupFile(event.uri)
            is DataSettingEvent.CsvFileCreated -> writeCsvFile(event.uri)
            is DataSettingEvent.BackupFilePicked -> readBackupFile(event.uri)
            DataSettingEvent.SyncDialogCanceled -> closeSyncDialog()
            DataSettingEvent.SyncDialogConfirmed -> restoreTasks()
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

    private fun collectTasks(onCollected: () -> Unit) {
        viewModelScope.launchWithLoading {
            getBackupTasksUseCase()
                .onSuccess { tasks ->
                    if (tasks.isEmpty()) {
                        emitErrorMsg("저장된 일정이 없어요")
                        return@onSuccess
                    }
                    pendingTasks = tasks
                    onCollected()
                }
                .onFailure { emitErrorMsg(it.localizedMessage ?: "일정을 불러오지 못했습니다") }
        }
    }

    private fun writeBackupFile(uri: String?) {
        val tasks = pendingTasks.also { pendingTasks = emptyList() }
        if (uri == null || tasks.isEmpty()) return

        viewModelScope.launchWithLoading {
            writeTaskBackupFileUseCase(uri, tasks)
                .onSuccess { sendEffect(DataSettingEffect.ShowBackupCompleted(tasks.size)) }
                .onFailure { emitErrorMsg("백업 파일을 저장하지 못했습니다") }
        }
    }

    private fun writeCsvFile(uri: String?) {
        val tasks = pendingTasks.also { pendingTasks = emptyList() }
        if (uri == null || tasks.isEmpty()) return

        viewModelScope.launchWithLoading {
            exportTasksCsvUseCase(uri, tasks)
                .onSuccess { sendEffect(DataSettingEffect.ShowExportCompleted(tasks.size)) }
                .onFailure { emitErrorMsg("파일을 저장하지 못했습니다") }
        }
    }

    private fun readBackupFile(uri: String?) {
        if (uri == null) return

        viewModelScope.launchWithLoading {
            readTaskBackupFileUseCase(uri)
                .onSuccess { tasks ->
                    if (tasks.isEmpty()) {
                        emitErrorMsg("백업 파일에 일정이 없어요")
                        return@onSuccess
                    }
                    pendingTasks = tasks
                    _uiState.update { it.copy(syncTaskCount = tasks.size) }
                }
                .onFailure { emitErrorMsg((it as? InvalidBackupFileException)?.message ?: "백업 파일을 읽지 못했습니다") }
        }
    }

    private fun closeSyncDialog() {
        pendingTasks = emptyList()
        _uiState.update { it.copy(syncTaskCount = null) }
    }

    private fun restoreTasks() {
        val tasks = pendingTasks
        closeSyncDialog()
        if (tasks.isEmpty()) return

        viewModelScope.launchWithLoading {
            val result = restoreBackupTasksUseCase(tasks)
            // 홈·캘린더 목록과 위젯, 일정 알림을 새 일정에 맞춘다.
            if (result.restoredCount > 0) taskRefreshBus.notifyTaskChanged()
            sendEffect(DataSettingEffect.ShowSyncCompleted(result.restoredCount, result.failedCount))
        }
    }

    private fun sendEffect(effect: DataSettingEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

private val FileDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

private fun fileName(kind: String, extension: String): String =
    "spirits-$kind-${LocalDate.now().format(FileDateFormatter)}.$extension"
