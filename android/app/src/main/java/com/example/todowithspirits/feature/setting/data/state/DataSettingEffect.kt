package com.example.todowithspirits.feature.setting.data.state

sealed interface DataSettingEffect {
    data object NavigateBack : DataSettingEffect
    data object RequestCalendarPermission : DataSettingEffect
    data object ShowCalendarPermissionDenied : DataSettingEffect
    // 저장할 위치를 고르는 파일 화면을 띄운다. fileName은 미리 채워 둘 이름
    data class CreateBackupFile(val fileName: String) : DataSettingEffect
    data class CreateCsvFile(val fileName: String) : DataSettingEffect
    data object PickBackupFile : DataSettingEffect
    data class ShowBackupCompleted(val taskCount: Int) : DataSettingEffect
    data class ShowSyncCompleted(val restoredCount: Int, val failedCount: Int) : DataSettingEffect
    data class ShowExportCompleted(val taskCount: Int) : DataSettingEffect
}
