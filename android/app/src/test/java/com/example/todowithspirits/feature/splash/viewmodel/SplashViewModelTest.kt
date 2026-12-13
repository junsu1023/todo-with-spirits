package com.example.todowithspirits.feature.splash.viewmodel

import com.example.domain.usecase.NeedsStarterSpiritUseCase
import com.example.domain.usecase.RestoreSessionUseCase
import com.example.todowithspirits.testutil.FakeAuthRepository
import com.example.todowithspirits.testutil.testUserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

// 앱 시작 시 세션과 대표 정령 유무로 첫 화면을 정하는지 검증한다.
@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val authRepository = FakeAuthRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel() = SplashViewModel(
        restoreSessionUseCase = RestoreSessionUseCase(authRepository),
        needsStarterSpiritUseCase = NeedsStarterSpiritUseCase(authRepository)
    )

    @Test fun noSessionGoesToLogin() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = false

        val viewModel = buildViewModel()
        runCurrent()

        assertEquals(SplashDestination.LOGIN, viewModel.destination.value)
    }

    @Test fun loggedInWithoutRepresentativeSpiritGoesToStarterSpirit() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = true
        authRepository.userProfileResponse.complete(Result.success(testUserProfile(representativeSpiritId = null)))

        val viewModel = buildViewModel()
        runCurrent()

        assertEquals(SplashDestination.STARTER_SPIRIT, viewModel.destination.value)
    }

    @Test fun loggedInWithRepresentativeSpiritGoesHome() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = true
        authRepository.userProfileResponse.complete(Result.success(testUserProfile()))

        val viewModel = buildViewModel()
        runCurrent()

        assertEquals(SplashDestination.HOME, viewModel.destination.value)
    }

    @Test fun profileFailureGoesHome() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = true
        authRepository.userProfileResponse.complete(Result.failure(IllegalStateException("네트워크 오류")))

        val viewModel = buildViewModel()
        runCurrent()

        assertEquals(SplashDestination.HOME, viewModel.destination.value)
    }
}
