package com.example.data.repository

import com.example.data.datasource.OnboardingLocalDataSource
import com.example.domain.repository.OnboardingRepository

class OnboardingRepositoryImpl(
    private val onboardingLocalDataSource: OnboardingLocalDataSource
) : OnboardingRepository {
    override fun isCompleted(): Boolean = onboardingLocalDataSource.isCompleted()

    override fun complete() = onboardingLocalDataSource.complete()
}
