package com.example.todowithspirits.feature.findpw.viewmodel

import androidx.lifecycle.ViewModelStore
import com.example.domain.usecase.ResetPasswordUseCase
import com.example.domain.usecase.SendPasswordResetMailUseCase
import com.example.domain.usecase.VerifyPasswordResetCodeUseCase
import com.example.todowithspirits.feature.findpw.state.FindPasswordEffect
import com.example.todowithspirits.feature.findpw.state.FindPasswordEvent
import com.example.todowithspirits.feature.findpw.state.FindPasswordStep
import com.example.todowithspirits.testutil.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// 비밀번호 찾기(메일 발송 → 인증번호 확인 → 재설정)의 Event → UiState / Effect 흐름을 검증한다.
@OptIn(ExperimentalCoroutinesApi::class)
class FindPasswordViewModelEventTest {
    private val testDispatcher = StandardTestDispatcher()
    private val authRepository = FakeAuthRepository()
    // 테스트가 끝나면 비워서 viewModelScope(인증 타이머)를 취소한다. 그러지 않으면 runTest가 타이머가 끝날 때까지 기다린다.
    private val viewModelStore = ViewModelStore()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel() = FindPasswordViewModel(
        sendPasswordResetMailUseCase = SendPasswordResetMailUseCase(authRepository),
        verifyPasswordResetCodeUseCase = VerifyPasswordResetCodeUseCase(authRepository),
        resetPasswordUseCase = ResetPasswordUseCase(authRepository)
    ).also { viewModelStore.put("findPassword", it) }

    private fun runViewModelTest(body: suspend TestScope.() -> Unit) = runTest(testDispatcher) {
        try {
            body()
        } finally {
            viewModelStore.clear()
        }
    }

    private fun FindPasswordViewModel.sendCodeTo(email: String) {
        onEvent(FindPasswordEvent.EmailChanged(email))
        onEvent(FindPasswordEvent.SendCodeClicked)
    }

    @Test
    fun `잘못된 이메일은 발송 요청 없이 이메일 오류를 보여준다`() = runViewModelTest {
        val viewModel = buildViewModel()

        viewModel.sendCodeTo("wrong")
        runCurrent()

        assertTrue(authRepository.sendPasswordResetMailRequests.isEmpty())
        assertTrue(viewModel.uiState.value.fieldErrors.containsKey("email"))
        assertFalse(viewModel.uiState.value.isCodeSent)
    }

    @Test
    fun `발송에 성공하면 인증번호 입력란을 보여주고 타이머를 시작한다`() = runViewModelTest {
        val viewModel = buildViewModel()

        viewModel.sendCodeTo("user@email.com")
        runCurrent()

        assertEquals(listOf("user@email.com"), authRepository.sendPasswordResetMailRequests)
        assertTrue(viewModel.uiState.value.isCodeSent)
        assertEquals(300, viewModel.uiState.value.verificationRemainingSeconds)
    }

    @Test
    fun `인증번호를 받은 뒤 이메일을 바꾸면 발송 전 상태로 돌아간다`() = runViewModelTest {
        val viewModel = buildViewModel()
        viewModel.sendCodeTo("user@email.com")
        runCurrent()

        viewModel.onEvent(FindPasswordEvent.VerificationCodeChanged("123"))
        viewModel.onEvent(FindPasswordEvent.EmailChanged("other@email.com"))

        assertFalse(viewModel.uiState.value.isCodeSent)
        assertEquals("", viewModel.uiState.value.verificationCode)
    }

    @Test
    fun `인증번호가 틀리면 입력란 아래에 오류를 보여주고 단계는 그대로다`() = runViewModelTest {
        authRepository.verifyPasswordResetCodeResponse = Result.failure(IllegalStateException("인증 번호가 일치하지 않습니다."))
        val viewModel = buildViewModel()
        viewModel.sendCodeTo("user@email.com")
        runCurrent()

        viewModel.onEvent(FindPasswordEvent.VerificationCodeChanged("123456"))
        viewModel.onEvent(FindPasswordEvent.VerifyClicked)
        runCurrent()

        assertEquals("인증 번호가 일치하지 않습니다.", viewModel.uiState.value.fieldErrors["verificationCode"])
        assertEquals(FindPasswordStep.EMAIL_VERIFICATION, viewModel.uiState.value.step)
    }

    @Test
    fun `인증에 성공하면 재설정 단계로 넘어가고 같은 인증번호로 비밀번호를 재설정한다`() = runViewModelTest {
        val viewModel = buildViewModel()
        viewModel.sendCodeTo("user@email.com")
        runCurrent()
        viewModel.onEvent(FindPasswordEvent.VerificationCodeChanged("123456"))
        viewModel.onEvent(FindPasswordEvent.VerifyClicked)
        runCurrent()

        assertEquals(FindPasswordStep.RESET_PASSWORD, viewModel.uiState.value.step)

        viewModel.onEvent(FindPasswordEvent.NewPasswordChanged("abc12345"))
        viewModel.onEvent(FindPasswordEvent.ConfirmPasswordChanged("abc12345"))
        viewModel.onEvent(FindPasswordEvent.ResetPasswordClicked)
        runCurrent()

        assertEquals(listOf(Triple("user@email.com", "123456", "abc12345")), authRepository.resetPasswordRequests)
        assertEquals(FindPasswordEffect.PasswordResetCompleted, viewModel.effect.first())
    }

    @Test
    fun `새 비밀번호가 형식에 맞지 않거나 확인과 다르면 요청하지 않는다`() = runViewModelTest {
        val viewModel = buildViewModel()
        viewModel.sendCodeTo("user@email.com")
        runCurrent()
        viewModel.onEvent(FindPasswordEvent.VerificationCodeChanged("123456"))
        viewModel.onEvent(FindPasswordEvent.VerifyClicked)
        runCurrent()

        viewModel.onEvent(FindPasswordEvent.NewPasswordChanged("abcdefgh"))
        viewModel.onEvent(FindPasswordEvent.ConfirmPasswordChanged("abcdefgx"))
        viewModel.onEvent(FindPasswordEvent.ResetPasswordClicked)
        runCurrent()

        val errors = viewModel.uiState.value.fieldErrors
        assertEquals("영문/숫자/특수문자 중 2가지 포함 20자 내", errors["newPassword"])
        assertTrue(errors.containsKey("confirmPassword"))
        assertTrue(authRepository.resetPasswordRequests.isEmpty())
    }

    @Test
    fun `재설정 단계에서 뒤로가면 인증 단계로 돌아가고 인증을 다시 받는다`() = runViewModelTest {
        val viewModel = buildViewModel()
        viewModel.sendCodeTo("user@email.com")
        runCurrent()
        viewModel.onEvent(FindPasswordEvent.VerificationCodeChanged("123456"))
        viewModel.onEvent(FindPasswordEvent.VerifyClicked)
        runCurrent()

        viewModel.onEvent(FindPasswordEvent.BackClicked)

        assertEquals(FindPasswordStep.EMAIL_VERIFICATION, viewModel.uiState.value.step)
        assertFalse(viewModel.uiState.value.isCodeSent)
        assertEquals("user@email.com", viewModel.uiState.value.email)
    }
}
