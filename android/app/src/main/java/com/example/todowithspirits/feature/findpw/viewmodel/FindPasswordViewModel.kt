package com.example.todowithspirits.feature.findpw.viewmodel

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.core.tag.TAG
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.exception.FieldValidationException
import com.example.domain.usecase.ResetPasswordUseCase
import com.example.domain.usecase.SendPasswordResetMailUseCase
import com.example.domain.usecase.VerifyPasswordResetCodeUseCase
import com.example.todowithspirits.feature.findpw.state.FindPasswordEffect
import com.example.todowithspirits.feature.findpw.state.FindPasswordEvent
import com.example.todowithspirits.feature.findpw.state.FindPasswordStep
import com.example.todowithspirits.feature.findpw.state.FindPasswordUiState
import com.example.todowithspirits.util.isValidEmail
import com.example.todowithspirits.util.isValidPasswordFormat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class FindPasswordViewModel @Inject constructor(
    private val sendPasswordResetMailUseCase: SendPasswordResetMailUseCase,
    private val verifyPasswordResetCodeUseCase: VerifyPasswordResetCodeUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(FindPasswordUiState())
    val uiState: StateFlow<FindPasswordUiState> get() = _uiState.asStateFlow()

    private val _effect = Channel<FindPasswordEffect>(Channel.BUFFERED)
    val effect: Flow<FindPasswordEffect> = _effect.receiveAsFlow()

    private var verificationTimerJob: Job? = null

    fun onEvent(event: FindPasswordEvent) {
        when (event) {
            FindPasswordEvent.BackClicked -> goBack()
            is FindPasswordEvent.EmailChanged -> setEmail(event.email)
            FindPasswordEvent.SendCodeClicked -> sendCode()
            is FindPasswordEvent.VerificationCodeChanged -> setVerificationCode(event.code)
            FindPasswordEvent.ResendClicked -> resendCode()
            FindPasswordEvent.VerifyClicked -> verifyCode()
            is FindPasswordEvent.NewPasswordChanged -> setNewPassword(event.password)
            is FindPasswordEvent.ConfirmPasswordChanged -> setConfirmPassword(event.password)
            FindPasswordEvent.ResetPasswordClicked -> resetPassword()
        }
    }

    private fun goBack() {
        when (_uiState.value.step) {
            FindPasswordStep.EMAIL_VERIFICATION -> sendEffect(FindPasswordEffect.NavigateBack)
            // 재설정 단계에서 돌아가면 인증을 처음부터 다시 받는다.
            FindPasswordStep.RESET_PASSWORD -> _uiState.update {
                it.copy(
                    step = FindPasswordStep.EMAIL_VERIFICATION,
                    isCodeSent = false,
                    verificationCode = "",
                    newPassword = "",
                    confirmPassword = "",
                    fieldErrors = emptyMap()
                )
            }
        }
    }

    private fun setEmail(email: String) {
        val state = _uiState.value
        if (email == state.email) return

        // 인증번호를 받은 뒤 이메일을 바꾸면 그 인증번호는 쓸 수 없으므로 발송 전 상태로 되돌린다.
        if (state.isCodeSent) cancelVerificationTimer()

        _uiState.update {
            it.copy(
                email = email,
                isCodeSent = false,
                verificationCode = "",
                fieldErrors = it.fieldErrors - "email" - "verificationCode"
            )
        }
    }

    private fun setVerificationCode(code: String) {
        _uiState.update {
            it.copy(verificationCode = code, fieldErrors = it.fieldErrors - "verificationCode")
        }
    }

    private fun setNewPassword(password: String) {
        _uiState.update {
            it.copy(newPassword = password, fieldErrors = it.fieldErrors - "newPassword" - "confirmPassword")
        }
    }

    private fun setConfirmPassword(password: String) {
        _uiState.update {
            it.copy(confirmPassword = password, fieldErrors = it.fieldErrors - "confirmPassword")
        }
    }

    private fun sendCode() {
        val email = _uiState.value.email

        if (!isValidEmail(email)) {
            _uiState.update { it.copy(fieldErrors = mapOf("email" to "유효한 이메일을 입력해주세요.")) }
            return
        }

        viewModelScope.launchWithLoading { sendResetMail(email) }
    }

    private fun resendCode() {
        val email = _uiState.value.email

        viewModelScope.launchWithLoading {
            sendResetMail(email, onSuccess = { sendEffect(FindPasswordEffect.ShowResendSucceeded) })
        }
    }

    private suspend fun sendResetMail(email: String, onSuccess: () -> Unit = {}) {
        sendPasswordResetMailUseCase(email).onSuccess {
            Log.d(TAG, "sendPasswordResetMail success")
            _uiState.update {
                it.copy(isCodeSent = true, verificationCode = "", fieldErrors = emptyMap())
            }
            startVerificationTimer()
            onSuccess()
        }.onFailure { error ->
            Log.e(TAG, "sendPasswordResetMail failed!", error)

            val fieldMessage = (error as? FieldValidationException)?.fieldErrors?.values?.firstOrNull()
            if (fieldMessage != null) {
                _uiState.update { it.copy(fieldErrors = mapOf("email" to fieldMessage)) }
            } else {
                emitErrorMsg(error.localizedMessage ?: "인증 메일 발송에 실패했습니다")
            }
        }
    }

    private fun verifyCode() {
        val state = _uiState.value
        val code = state.verificationCode

        if (!code.matches(Regex("\\d{6}"))) {
            _uiState.update { it.copy(fieldErrors = mapOf("verificationCode" to "인증번호가 일치하지 않습니다.")) }
            return
        }

        viewModelScope.launchWithLoading {
            verifyPasswordResetCodeUseCase(state.email, code).onSuccess {
                Log.d(TAG, "verifyPasswordResetCode success")
                cancelVerificationTimer()
                _uiState.update { it.copy(step = FindPasswordStep.RESET_PASSWORD, fieldErrors = emptyMap()) }
            }.onFailure { error ->
                Log.e(TAG, "verifyPasswordResetCode failed!", error)

                val message = if (error is FieldValidationException) {
                    error.fieldErrors.values.firstOrNull() ?: error.message
                } else {
                    error.localizedMessage
                } ?: "인증번호가 일치하지 않습니다."

                _uiState.update { it.copy(fieldErrors = mapOf("verificationCode" to message)) }
            }
        }
    }

    // 비밀번호 형식·확인 검증은 회원가입, 비밀번호 변경과 같은 규칙을 쓴다.
    private fun resetPassword() {
        val state = _uiState.value
        val errors = mutableMapOf<String, String>()

        if (!isValidPasswordFormat(state.newPassword)) {
            errors["newPassword"] = "영문/숫자/특수문자 중 2가지 포함 20자 내"
        }

        if (state.confirmPassword.isEmpty() || state.confirmPassword != state.newPassword) {
            errors["confirmPassword"] = "비밀번호가 일치하지 않습니다."
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launchWithLoading {
            resetPasswordUseCase(state.email, state.verificationCode, state.newPassword).onSuccess {
                Log.d(TAG, "resetPassword success")
                sendEffect(FindPasswordEffect.PasswordResetCompleted)
            }.onFailure { error ->
                Log.e(TAG, "resetPassword failed!", error)

                if (error is FieldValidationException) {
                    _uiState.update { it.copy(fieldErrors = error.fieldErrors) }
                } else {
                    emitErrorMsg(error.localizedMessage ?: "비밀번호 재설정에 실패했습니다")
                }
            }
        }
    }

    private fun startVerificationTimer() {
        verificationTimerJob?.cancel()

        verificationTimerJob = viewModelScope.launch {
            val endTimeMillis = System.currentTimeMillis() + VERIFICATION_TIME_LIMIT_SECONDS * 1000L

            while (true) {
                val remaining = (endTimeMillis - System.currentTimeMillis()).coerceAtLeast(0L)
                val remainingSeconds = ((remaining + 999L) / 1000L).toInt()

                _uiState.update { it.copy(verificationRemainingSeconds = remainingSeconds) }

                if (remaining <= 0L) {
                    handleVerificationTimeout()
                    break
                }

                val untilNextSecond = remaining % 1000L
                delay((if (untilNextSecond == 0L) 1000L else untilNextSecond).milliseconds)
            }
        }
    }

    private fun cancelVerificationTimer() {
        verificationTimerJob?.cancel()
        verificationTimerJob = null
    }

    private fun handleVerificationTimeout() {
        verificationTimerJob = null
        _uiState.update {
            it.copy(isCodeSent = false, verificationCode = "", fieldErrors = emptyMap())
        }

        emitErrorMsg("인증 시간이 초과되었습니다. 다시 시도해주세요.")
    }

    private fun sendEffect(effect: FindPasswordEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }

    companion object {
        private const val VERIFICATION_TIME_LIMIT_SECONDS = 5 * 60
    }
}
