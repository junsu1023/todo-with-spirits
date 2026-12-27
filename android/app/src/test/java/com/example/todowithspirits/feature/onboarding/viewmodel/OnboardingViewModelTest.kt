package com.example.todowithspirits.feature.onboarding.viewmodel

import com.example.domain.repository.OnboardingRepository
import com.example.domain.usecase.CompleteOnboardingUseCase
import com.example.todowithspirits.feature.onboarding.state.OnboardingEffect
import com.example.todowithspirits.feature.onboarding.state.OnboardingEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// 시작하기를 누르면 온보딩 완료를 저장하고 로그인으로 이동하는지 검증한다.
@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private var completed = false
    private val onboardingRepository = object : OnboardingRepository {
        override fun isCompleted(): Boolean = completed
        override fun complete() {
            completed = true
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test fun startClickedCompletesOnboardingAndNavigatesToLogin() = runTest(testDispatcher) {
        val viewModel = OnboardingViewModel(CompleteOnboardingUseCase(onboardingRepository))

        viewModel.onEvent(OnboardingEvent.StartClicked)

        assertEquals(OnboardingEffect.NavigateToLogin, viewModel.effect.first())
        assertTrue(completed)
    }
}
