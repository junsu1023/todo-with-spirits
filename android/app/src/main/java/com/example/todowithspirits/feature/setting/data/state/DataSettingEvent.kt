package com.example.todowithspirits.feature.setting.data.state

sealed interface DataSettingEvent {
    data object ScreenResumed : DataSettingEvent
    data object BackClicked : DataSettingEvent
    data object ConfirmClicked : DataSettingEvent
    data object BackupClicked : DataSettingEvent
    data object SyncClicked : DataSettingEvent
    data object ExportDataClicked : DataSettingEvent
    data class DeviceCalendarSyncToggled(val enabled: Boolean) : DataSettingEvent
    data object DeviceCalendarDialogCanceled : DataSettingEvent
    data object DeviceCalendarDialogConfirmed : DataSettingEvent
    data class CalendarPermissionResulted(val isGranted: Boolean) : DataSettingEvent
}
