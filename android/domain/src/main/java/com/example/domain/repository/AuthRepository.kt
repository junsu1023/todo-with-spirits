package com.example.domain.repository

import com.example.domain.model.EmailAvailability
import com.example.domain.model.LoginMethod
import com.example.domain.model.LoginSession
import com.example.domain.model.SignUpResult
import com.example.domain.model.SocialLoginSession
import com.example.domain.model.SocialProvider
import com.example.domain.model.Subscription
import com.example.domain.model.UserProfile
import com.example.domain.model.WithdrawalInfo

interface AuthRepository {
    suspend fun checkEmail(email: String): Result<EmailAvailability>

    suspend fun login(email: String, password: String): Result<LoginSession>

    suspend fun socialLogin(
        provider: SocialProvider,
        providerUserId: String,
        providerAccessToken: String,
        email: String?
    ): Result<SocialLoginSession>

    suspend fun logout(): Result<Unit>

    suspend fun withdraw(): Result<Unit>

    suspend fun getUserProfile(): Result<UserProfile>

    suspend fun updateUserProfile(nickname: String? = null, representativeSpiritId: Long? = null): Result<UserProfile>

    suspend fun getSubscription(): Result<Subscription>

    suspend fun resendEmailVerification(): Result<Unit>

    suspend fun sendEmailVerification(email: String): Result<Unit>

    suspend fun verifyEmailCode(email: String, code: String): Result<Unit>

    suspend fun signUp(email: String, password: String, nickname: String?): Result<SignUpResult>

    // 비밀번호 찾기: 메일 발송 → 인증번호 확인 → 새 비밀번호로 재설정 (비로그인)
    suspend fun sendPasswordResetMail(email: String): Result<Unit>

    suspend fun verifyPasswordResetCode(email: String, code: String): Result<Unit>

    suspend fun resetPassword(email: String, code: String, newPassword: String): Result<Unit>

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit>

    suspend fun getWithdrawalInfo(): Result<WithdrawalInfo>

    suspend fun restoreSession(): Boolean

    fun getLoginMethod(): LoginMethod?
}
