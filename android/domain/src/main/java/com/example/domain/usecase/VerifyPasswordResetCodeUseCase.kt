package com.example.domain.usecase

import com.example.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyPasswordResetCodeUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, code: String): Result<Unit> = authRepository.verifyPasswordResetCode(email, code)
}
