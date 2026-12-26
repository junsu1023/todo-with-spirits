package com.example.todowithspirits.feature.setting.data

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todowithspirits.R
import com.example.todowithspirits.component.ConfirmDialog
import com.example.todowithspirits.component.LoadingOverlay
import com.example.todowithspirits.component.SettingActionRow
import com.example.todowithspirits.component.SpiritsTodoPrimaryButton
import com.example.todowithspirits.component.TopNaviBar
import com.example.todowithspirits.feature.setting.data.state.DataSettingEffect
import com.example.todowithspirits.feature.setting.data.state.DataSettingEvent
import com.example.todowithspirits.feature.setting.data.state.DataSettingUiState
import com.example.todowithspirits.feature.setting.component.DisplayToggleRow
import com.example.todowithspirits.feature.setting.data.viewmodel.DataSettingViewModel
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.util.ObserveAsEffect
import com.example.todowithspirits.util.ToastUtil

@Composable
fun DataSettingRoute(
    navigateBack: () -> Unit,
    dataSettingViewModel: DataSettingViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by dataSettingViewModel.uiState.collectAsStateWithLifecycle()
    val isLoading by dataSettingViewModel.isLoading.collectAsStateWithLifecycle()
    val calendarPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        dataSettingViewModel.onEvent(DataSettingEvent.CalendarPermissionResulted(isGranted))
    }
    val backupFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(BackupMimeType)) { uri ->
        dataSettingViewModel.onEvent(DataSettingEvent.BackupFileCreated(uri?.toString()))
    }
    val csvFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(CsvMimeType)) { uri ->
        dataSettingViewModel.onEvent(DataSettingEvent.CsvFileCreated(uri?.toString()))
    }
    val backupFilePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        dataSettingViewModel.onEvent(DataSettingEvent.BackupFilePicked(uri?.toString()))
    }

    LaunchedEffect(dataSettingViewModel) {
        dataSettingViewModel.errorMsg.collect { message -> ToastUtil.show(context, message) }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        dataSettingViewModel.onEvent(DataSettingEvent.ScreenResumed)
    }

    ObserveAsEffect(dataSettingViewModel.effect) { effect ->
        when (effect) {
            DataSettingEffect.NavigateBack -> navigateBack()
            DataSettingEffect.RequestCalendarPermission -> calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
            DataSettingEffect.ShowCalendarPermissionDenied ->
                ToastUtil.show(context, context.getString(R.string.device_calendar_permission_denied))
            is DataSettingEffect.CreateBackupFile -> backupFileLauncher.launch(effect.fileName)
            is DataSettingEffect.CreateCsvFile -> csvFileLauncher.launch(effect.fileName)
            DataSettingEffect.PickBackupFile -> backupFilePickerLauncher.launch(BackupPickMimeTypes)
            is DataSettingEffect.ShowBackupCompleted ->
                ToastUtil.show(context, context.getString(R.string.backup_completed, effect.taskCount))
            is DataSettingEffect.ShowExportCompleted ->
                ToastUtil.show(context, context.getString(R.string.export_data_completed, effect.taskCount))
            is DataSettingEffect.ShowSyncCompleted -> {
                val message = if (effect.failedCount == 0) {
                    context.getString(R.string.sync_completed, effect.restoredCount)
                } else {
                    context.getString(R.string.sync_partially_failed, effect.restoredCount, effect.failedCount)
                }
                ToastUtil.show(context, message)
            }
        }
    }

    DataSettingScreen(uiState = uiState, isLoading = isLoading, onEvent = dataSettingViewModel::onEvent)
}

private const val BackupMimeType = "application/json"
private const val CsvMimeType = "text/csv"
// 파일 앱에 따라 .json을 application/octet-stream이나 text/plain으로 알려주기도 해서 함께 고를 수 있게 한다.
private val BackupPickMimeTypes = arrayOf(BackupMimeType, "application/octet-stream", "text/plain")

@Composable
fun DataSettingScreen(
    uiState: DataSettingUiState,
    isLoading: Boolean,
    onEvent: (DataSettingEvent) -> Unit
) {
    BackHandler { onEvent(DataSettingEvent.BackClicked) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .background(SpiritTodoTheme.color.back01)
                .verticalScroll(rememberScrollState())
        ) {
            TopNaviBar(
                leftIconRes = R.drawable.widgetly_back_24,
                title = stringResource(R.string.data_setting),
                onLeftIconClick = { onEvent(DataSettingEvent.BackClicked) }
            )

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                SettingActionRow(label = stringResource(R.string.backup), onClick = { onEvent(DataSettingEvent.BackupClicked) })

                SettingActionRow(label = stringResource(R.string.sync), onClick = { onEvent(DataSettingEvent.SyncClicked) })

                SettingActionRow(label = stringResource(R.string.export_data), onClick = { onEvent(DataSettingEvent.ExportDataClicked) })

                DisplayToggleRow(
                    label = stringResource(R.string.device_calendar_sync),
                    checked = uiState.isDeviceCalendarSyncEnabled,
                    onCheckedChange = { onEvent(DataSettingEvent.DeviceCalendarSyncToggled(it)) }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            SpiritsTodoPrimaryButton(
                text = stringResource(R.string.check),
                onClick = { onEvent(DataSettingEvent.ConfirmClicked) },
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            Spacer(Modifier.height(48.dp))
        }

        if (uiState.isDeviceCalendarDialogVisible) {
            ConfirmDialog(
                title = stringResource(R.string.device_calendar_sync),
                message = stringResource(R.string.device_calendar_sync_dialog_message),
                confirmText = stringResource(R.string.check),
                onCancel = { onEvent(DataSettingEvent.DeviceCalendarDialogCanceled) },
                onConfirm = { onEvent(DataSettingEvent.DeviceCalendarDialogConfirmed) }
            )
        }

        uiState.syncTaskCount?.let { taskCount ->
            ConfirmDialog(
                title = stringResource(R.string.sync),
                message = stringResource(R.string.sync_dialog_message, taskCount),
                confirmText = stringResource(R.string.check),
                onCancel = { onEvent(DataSettingEvent.SyncDialogCanceled) },
                onConfirm = { onEvent(DataSettingEvent.SyncDialogConfirmed) }
            )
        }

        LoadingOverlay(isLoading = isLoading)
    }
}
