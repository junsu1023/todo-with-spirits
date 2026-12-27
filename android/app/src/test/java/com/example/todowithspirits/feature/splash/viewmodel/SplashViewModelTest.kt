package com.example.todowithspirits.feature.splash.viewmodel

import com.example.domain.model.Spirit
import com.example.domain.repository.OnboardingRepository
import com.example.domain.usecase.GetCurrentSpiritUseCase
import com.example.domain.usecase.IsOnboardingCompletedUseCase
import com.example.domain.usecase.NeedsStarterSpiritUseCase
import com.example.domain.usecase.RestoreSessionUseCase
import com.example.todowithspirits.testutil.FakeAuthRepository
import com.example.todowithspirits.testutil.FakeSpiritRepository
import com.example.todowithspirits.util.RepresentativeSpiritCache
import com.example.todowithspirits.util.RepresentativeSpiritPreloader
import com.example.todowithspirits.util.SpiritImagePrefetcher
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
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

// 앱 시작 시 세션과 대표 정령 유무로 첫 화면을 정하는지 검증한다.
@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val authRepository = FakeAuthRepository()
    private val spiritRepository = FakeSpiritRepository()
    private val representativeSpiritCache = RepresentativeSpiritCache()
    private var onboardingCompleted = true
    private val onboardingRepository = object : OnboardingRepository {
        override fun isCompleted(): Boolean = onboardingCompleted
        override fun complete() {
            onboardingCompleted = true
        }
    }
    private val prefetchedImageUrls = mutableListOf<String>()
    private val spiritImagePrefetcher = object : SpiritImagePrefetcher {
        override suspend fun prefetch(imageUrl: String) {
            prefetchedImageUrls += imageUrl
        }
    }
    private val spirit = Spirit(
        id = 50, spiritName = "파이", exp = 0, imageKey = null, imageUrl = "https://img/fire.png", traits = emptyList()
    )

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
        needsStarterSpiritUseCase = NeedsStarterSpiritUseCase(authRepository),
        isOnboardingCompletedUseCase = IsOnboardingCompletedUseCase(onboardingRepository),
        representativeSpiritPreloader = RepresentativeSpiritPreloader(
            GetCurrentSpiritUseCase(spiritRepository), representativeSpiritCache, spiritImagePrefetcher
        )
    )

    @Test fun noSessionGoesToLogin() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = false

        val viewModel = buildViewModel()
        runCurrent()

        assertEquals(SplashDestination.LOGIN, viewModel.destination.value)
    }

    @Test fun firstInstallWithoutSessionGoesToOnboarding() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = false
        onboardingCompleted = false

        val viewModel = buildViewModel()
        runCurrent()

        assertEquals(SplashDestination.ONBOARDING, viewModel.destination.value)
    }

    @Test fun loggedInSkipsOnboardingEvenIfNotCompleted() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = true
        onboardingCompleted = false
        authRepository.userProfileResponse.complete(Result.success(testUserProfile(representativeSpiritId = null)))

        val viewModel = buildViewModel()
        runCurrent()

        assertEquals(SplashDestination.STARTER_SPIRIT, viewModel.destination.value)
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

    @Test fun goingHomePreloadsRepresentativeSpiritAndImage() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = true
        authRepository.userProfileResponse.complete(Result.success(testUserProfile()))
        spiritRepository.currentSpiritResponse = Result.success(spirit)

        val viewModel = buildViewModel()
        runCurrent()

        assertEquals(SplashDestination.HOME, viewModel.destination.value)
        assertEquals(spirit, representativeSpiritCache.take())
        assertEquals(listOf("https://img/fire.png"), prefetchedImageUrls)
    }

    @Test fun representativeSpiritFailureStillGoesHome() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = true
        authRepository.userProfileResponse.complete(Result.success(testUserProfile()))
        spiritRepository.currentSpiritResponse = Result.failure(IllegalStateException("네트워크 오류"))

        val viewModel = buildViewModel()
        runCurrent()

        assertEquals(SplashDestination.HOME, viewModel.destination.value)
        assertNull(representativeSpiritCache.take())
    }

    @Test fun starterSpiritDoesNotPreloadRepresentativeSpirit() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = true
        authRepository.userProfileResponse.complete(Result.success(testUserProfile(representativeSpiritId = null)))
        spiritRepository.currentSpiritResponse = Result.success(spirit)

        buildViewModel()
        runCurrent()

        assertNull(representativeSpiritCache.take())
        assertEquals(emptyList<String>(), prefetchedImageUrls)
    }
}
