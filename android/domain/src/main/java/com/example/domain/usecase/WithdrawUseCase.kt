package com.example.domain.usecase

import com.example.domain.repository.AuthRepository
import com.example.domain.repository.RecentSearchRepository
import javax.inject.Inject

class WithdrawUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val recentSearchRepository: RecentSearchRepository
) {
    // 최근 검색어는 기기에 남으므로, 다음에 로그인하는 계정에 보이지 않게 함께 지운다.
    suspend operator fun invoke(): Result<Unit> = authRepository.withdraw()
        .onSuccess { recentSearchRepository.save(emptyList()) }
}
