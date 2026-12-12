package com.example.todowithspirits.feature.findpw.state

sealed interface FindPasswordEvent {
    // 상단 뒤로가기와 시스템 뒤로가기. 어디로 돌아갈지는 현재 단계에 따라 ViewModel이 정한다.
    data object BackClicked : FindPasswordEvent
    data class EmailChanged(val email: String) : FindPasswordEvent
    data object SendCodeClicked : FindPasswordEvent
    data class VerificationCodeChanged(val code: String) : FindPasswordEvent
    data object ResendClicked : FindPasswordEvent
    data object VerifyClicked : FindPasswordEvent
    data class NewPasswordChanged(val password: String) : FindPasswordEvent
    data class ConfirmPasswordChanged(val password: String) : FindPasswordEvent
    data object ResetPasswordClicked : FindPasswordEvent
}
