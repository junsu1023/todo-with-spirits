package com.example.domain.usecase

import com.example.domain.repository.AuthRepository
import javax.inject.Inject

// 로그인된 계정에 대표 정령이 없으면(가입 후 첫 정령을 아직 고르지 않음) 홈보다 정령 고르기를 먼저 띄운다.
// 프로필 조회에 실패하면 앱이 막히지 않도록 false(홈으로)를 돌려준다. 다음 실행 때 다시 판단한다.
class NeedsStarterSpiritUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Boolean =
        authRepository.getUserProfile().getOrNull()?.let { it.representativeSpiritId == null } ?: false
}
