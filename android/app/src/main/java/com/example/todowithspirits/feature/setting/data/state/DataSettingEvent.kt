package com.example.todowithspirits.feature.setting.data.state

sealed interface DataSettingEvent {
    data object ScreenResumed : DataSettingEvent
    data object BackClicked : DataSettingEvent
    data object ConfirmClicked : DataSettingEvent
    data object BackupClicked : DataSettingEvent
    data object SyncClicked : DataSettingEvent
    data object ExportDataClicked : DataSettingEvent
    // 파일 화면에서 고른 파일의 Uri. 취소하면 null
    data class BackupFileCreated(val uri: String?) : DataSettingEvent
    data class CsvFileCreated(val uri: String?) : DataSettingEvent
    data class BackupFilePicked(val uri: String?) : DataSettingEvent
    data object SyncDialogCanceled : DataSettingEvent
    data object SyncDialogConfirmed : DataSettingEvent
    data class DeviceCalendarSyncToggled(val enabled: Boolean) : DataSettingEvent
    data object DeviceCalendarDialogCanceled : DataSettingEvent
    data object DeviceCalendarDialogConfirmed : DataSettingEvent
    data class CalendarPermissionResulted(val isGranted: Boolean) : DataSettingEvent
}
