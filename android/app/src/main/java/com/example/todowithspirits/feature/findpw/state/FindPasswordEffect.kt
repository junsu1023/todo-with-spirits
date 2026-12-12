package com.example.todowithspirits.feature.findpw.state

sealed interface FindPasswordEffect {
    data object NavigateBack : FindPasswordEffect
    data object ShowResendSucceeded : FindPasswordEffect
    data object PasswordResetCompleted : FindPasswordEffect
}
