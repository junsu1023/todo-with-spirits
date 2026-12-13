package com.example.todowithspirits.testutil

import com.example.domain.model.EmailAvailability
import com.example.domain.model.LoginMethod
import com.example.domain.model.LoginSession
import com.example.domain.model.SignUpResult
import com.example.domain.model.SocialLoginSession
import com.example.domain.model.SocialProvider
import com.example.domain.model.Subscription
import com.example.domain.model.UserProfile
import com.example.domain.model.WithdrawalInfo
import com.example.domain.repository.AuthRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation

// 로그인 테스트용 AuthRepository 더블.
class FakeAuthRepository : AuthRepository {
    data class SocialLoginRequest(
        val provider: SocialProvider,
        val providerUserId: String,
        val providerAccessToken: String,
        val email: String?
    )

    // 응답 시점을 테스트에서 정한다.
    val socialLoginResponse = CompletableDeferred<Result<SocialLoginSession>>()
    val socialLoginRequests = mutableListOf<SocialLoginRequest>()
    val loginResponse = CompletableDeferred<Result<LoginSession>>()
    val loginRequests = mutableListOf<Pair<String, String>>()
    val checkEmailResponse = CompletableDeferred<Result<EmailAvailability>>()
    val checkEmailRequests = mutableListOf<String>()
    // 재발송 응답을 따로 정할 수 있도록 교체할 수 있다.
    var sendVerificationResponse = CompletableDeferred<Result<Unit>>()
    val verifyCodeResponse = CompletableDeferred<Result<Unit>>()
    val verifyCodeRequests = mutableListOf<Pair<String, String>>()
    val signUpResponse = CompletableDeferred<Result<SignUpResult>>()
    val updateProfileResponse = CompletableDeferred<Result<UserProfile>>()
    val updatedNicknames = mutableListOf<String?>()
    val restoreSessionRequested = CompletableDeferred<Unit>()
    // 다시 불러오는 응답을 따로 정할 수 있도록 교체할 수 있다.
    var userProfileResponse = CompletableDeferred<Result<UserProfile>>()
    var savedLoginMethod: LoginMethod? = null

    override suspend fun socialLogin(
        provider: SocialProvider,
        providerUserId: String,
        providerAccessToken: String,
        email: String?
    ): Result<SocialLoginSession> {
        socialLoginRequests += SocialLoginRequest(provider, providerUserId, providerAccessToken, email)
        return socialLoginResponse.await()
    }

    override suspend fun login(email: String, password: String): Result<LoginSession> {
        loginRequests += email to password
        return loginResponse.await()
    }

    override suspend fun checkEmail(email: String): Result<EmailAvailability> {
        checkEmailRequests += email
        return checkEmailResponse.await()
    }

    override suspend fun sendEmailVerification(email: String): Result<Unit> = sendVerificationResponse.await()

    override suspend fun verifyEmailCode(email: String, code: String): Result<Unit> {
        verifyCodeRequests += email to code
        return verifyCodeResponse.await()
    }

    override suspend fun signUp(email: String, password: String, nickname: String?): Result<SignUpResult> =
        signUpResponse.await()

    override suspend fun updateUserProfile(nickname: String?, representativeSpiritId: Long?): Result<UserProfile> {
        updatedNicknames += nickname
        return updateProfileResponse.await()
    }

    // TodoWidgetRepository.requestUpdate()가 여기까지만 진행되고 실제 위젯(Glance)은 건드리지 않도록 멈춰 둔다.
    // null이면 응답 없이 기다린다 (위젯 갱신 요청 여부만 확인하는 테스트용)
    var restoreSessionResult: Boolean? = null

    override suspend fun restoreSession(): Boolean {
        restoreSessionRequested.complete(Unit)
        return restoreSessionResult ?: awaitCancellation()
    }

    var logoutResponse: Result<Unit> = Result.success(Unit)
    var logoutCount = 0
        private set

    override suspend fun logout(): Result<Unit> {
        logoutCount++
        return logoutResponse
    }
    override suspend fun withdraw(): Result<Unit> = notUsed()
    override suspend fun getUserProfile(): Result<UserProfile> = userProfileResponse.await()
    override suspend fun getSubscription(): Result<Subscription> = notUsed()
    override suspend fun resendEmailVerification(): Result<Unit> = notUsed()
    override fun getLoginMethod(): LoginMethod? = savedLoginMethod

    private fun notUsed(): Nothing = error("이 테스트에서는 쓰지 않는다")

    var sendPasswordResetMailResponse: Result<Unit> = Result.success(Unit)
    val sendPasswordResetMailRequests = mutableListOf<String>()
    var verifyPasswordResetCodeResponse: Result<Unit> = Result.success(Unit)
    val verifyPasswordResetCodeRequests = mutableListOf<Pair<String, String>>()
    var resetPasswordResponse: Result<Unit> = Result.success(Unit)
    val resetPasswordRequests = mutableListOf<Triple<String, String, String>>()

    override suspend fun sendPasswordResetMail(email: String): Result<Unit> {
        sendPasswordResetMailRequests += email
        return sendPasswordResetMailResponse
    }

    override suspend fun verifyPasswordResetCode(email: String, code: String): Result<Unit> {
        verifyPasswordResetCodeRequests += email to code
        return verifyPasswordResetCodeResponse
    }

    override suspend fun resetPassword(email: String, code: String, newPassword: String): Result<Unit> {
        resetPasswordRequests += Triple(email, code, newPassword)
        return resetPasswordResponse
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> = Result.success(Unit)

    override suspend fun getWithdrawalInfo(): Result<WithdrawalInfo> = Result.failure(UnsupportedOperationException())
}
