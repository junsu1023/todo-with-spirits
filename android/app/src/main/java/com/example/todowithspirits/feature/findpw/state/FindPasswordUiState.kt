package com.example.todowithspirits.feature.findpw.state

import androidx.compose.runtime.Immutable

enum class FindPasswordStep { EMAIL_VERIFICATION, RESET_PASSWORD }

@Immutable
data class FindPasswordUiState(
    val step: FindPasswordStep = FindPasswordStep.EMAIL_VERIFICATION,
    val email: String = "",
    // 인증번호를 발송하면 인증번호 입력란과 확인 버튼을 보여준다.
    val isCodeSent: Boolean = false,
    val verificationCode: String = "",
    val verificationRemainingSeconds: Int = 0,
    val newPassword: String = "",
    val confirmPassword: String = "",
    // key: "email", "verificationCode", "newPassword", "confirmPassword"
    val fieldErrors: Map<String, String> = emptyMap()
) {
    // 인증번호를 입력하기 시작하면 발송 버튼은 비활성화한다. 다시 받으려면 "인증 메일 다시 보내기"를 쓴다.
    val canSendCode: Boolean
        get() = email.isNotBlank() && verificationCode.isEmpty()

    val canVerifyCode: Boolean
        get() = isCodeSent && verificationCode.isNotBlank()

    val canResetPassword: Boolean
        get() = newPassword.isNotBlank() &&
                confirmPassword.isNotBlank() &&
                fieldErrors.isEmpty()
}
