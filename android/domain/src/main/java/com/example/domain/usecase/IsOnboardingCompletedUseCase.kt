package com.example.domain.usecase

import com.example.domain.repository.OnboardingRepository
import javax.inject.Inject

class IsOnboardingCompletedUseCase @Inject constructor(
    private val onboardingRepository: OnboardingRepository
) {
    operator fun invoke(): Boolean = onboardingRepository.isCompleted()
}
