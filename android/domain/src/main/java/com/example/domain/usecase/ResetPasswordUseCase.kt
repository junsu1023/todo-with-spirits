package com.example.domain.usecase

import com.example.domain.repository.AuthRepository
import javax.inject.Inject

class ResetPasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, code: String, newPassword: String): Result<Unit> = authRepository.resetPassword(email, code, newPassword)
}
