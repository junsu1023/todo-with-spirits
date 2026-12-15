package com.example.todowithspirits.feature.setting.data.state

import androidx.compose.runtime.Immutable

@Immutable
data class DataSettingUiState(
    val isDeviceCalendarSyncEnabled: Boolean = false,
    val isDeviceCalendarDialogVisible: Boolean = false
)
