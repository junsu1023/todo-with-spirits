package com.example.todowithspirits.feature.signup.component

import com.example.todowithspirits.feature.signup.SignUpStep

data class SignUpUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val verificationCode: String = "",
    val verificationRemainingSeconds: Int = 0,
    val nickname: String = "", // 가입 후 서버가 만든 임시 닉네임으로 채운다
    val fieldErrors: Map<String, String> = emptyMap(),
    val step: SignUpStep = SignUpStep.CREDENTIALS
) {
    val canProceedCredentials: Boolean
        get() = email.isNotBlank() &&
                password.isNotBlank() &&
                confirmPassword.isNotBlank() &&
                fieldErrors.isEmpty()

    val canVerifyCode: Boolean
        get() = verificationCode.isNotBlank()
}
