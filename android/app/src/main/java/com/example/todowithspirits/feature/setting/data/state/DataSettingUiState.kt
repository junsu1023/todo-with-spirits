package com.example.todowithspirits.feature.setting.data.state

import androidx.compose.runtime.Immutable

@Immutable
data class DataSettingUiState(
    val isDeviceCalendarSyncEnabled: Boolean = false,
    val isDeviceCalendarDialogVisible: Boolean = false,
    // 동기화 확인 팝업에 보여줄, 백업 파일에서 읽은 일정 수. null이면 팝업을 닫는다.
    val syncTaskCount: Int? = null
)
