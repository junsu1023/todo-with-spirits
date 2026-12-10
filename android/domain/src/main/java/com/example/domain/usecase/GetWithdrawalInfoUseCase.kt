package com.example.domain.usecase

import com.example.domain.model.WithdrawalInfo
import com.example.domain.repository.AuthRepository
import javax.inject.Inject

class GetWithdrawalInfoUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<WithdrawalInfo> = authRepository.getWithdrawalInfo()
}
