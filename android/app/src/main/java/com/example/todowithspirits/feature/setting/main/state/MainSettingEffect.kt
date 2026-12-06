package com.example.todowithspirits.feature.setting.main.state

sealed interface MainSettingEffect {
    data object NavigateBack : MainSettingEffect
    data class NavigateToMenu(val menu: SettingMenu) : MainSettingEffect
    // 로그아웃 후 백스택을 비우고 로그인 화면으로 간다.
    data object NavigateToLogin : MainSettingEffect
}
