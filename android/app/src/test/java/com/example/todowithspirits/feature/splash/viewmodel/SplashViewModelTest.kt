package com.example.todowithspirits.feature.splash.viewmodel

import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.model.Spirit
import com.example.domain.model.TaskCalendar
import com.example.domain.repository.OnboardingRepository
import com.example.domain.usecase.GetCurrentSpiritUseCase
import com.example.todowithspirits.testutil.FakeTaskRepository
import com.example.todowithspirits.testutil.FakeDeviceCalendarRepository
import com.example.domain.usecase.GetTaskCalendarUseCase
import com.example.domain.usecase.GetDeviceCalendarEventsUseCase
import com.example.domain.usecase.IsOnboardingCompletedUseCase
import com.example.domain.usecase.NeedsStarterSpiritUseCase
import com.example.domain.usecase.RestoreSessionUseCase
import com.example.todowithspirits.testutil.FakeAuthRepository
import com.example.todowithspirits.testutil.FakeSpiritRepository
import com.example.todowithspirits.util.HomePreloadCache
import com.example.todowithspirits.util.HomePreloader
import com.example.todowithspirits.util.SpiritImagePrefetcher
import com.example.todowithspirits.testutil.testTaskSummary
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
import java.time.LocalDate

// 앱 시작 시 세션과 대표 정령 유무로 첫 화면을 정하는지 검증한다.
@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val authRepository = FakeAuthRepository()
    private val spiritRepository = FakeSpiritRepository()
    private val homePreloadCache = HomePreloadCache()
    private val taskRepository = FakeTaskRepository()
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
        homePreloader = HomePreloader(
            GetCurrentSpiritUseCase(spiritRepository),
            GetTaskCalendarUseCase(taskRepository),
            GetDeviceCalendarEventsUseCase(FakeDeviceCalendarRepository()),
            homePreloadCache,
            spiritImagePrefetcher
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
        assertEquals(spirit, homePreloadCache.take()?.spirit)
        assertEquals(listOf("https://img/fire.png"), prefetchedImageUrls)
    }

    @Test fun representativeSpiritFailureStillGoesHome() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = true
        authRepository.userProfileResponse.complete(Result.success(testUserProfile()))
        spiritRepository.currentSpiritResponse = Result.failure(IllegalStateException("네트워크 오류"))

        val viewModel = buildViewModel()
        runCurrent()

        assertEquals(SplashDestination.HOME, viewModel.destination.value)
        assertNull(homePreloadCache.take()?.spirit)
    }

    @Test fun starterSpiritDoesNotPreloadRepresentativeSpirit() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = true
        authRepository.userProfileResponse.complete(Result.success(testUserProfile(representativeSpiritId = null)))
        spiritRepository.currentSpiritResponse = Result.success(spirit)

        buildViewModel()
        runCurrent()

        assertNull(homePreloadCache.take())
        assertEquals(emptyList<String>(), prefetchedImageUrls)
    }

    @Test fun goingHomePreloadsTodayTasks() = runTest(testDispatcher) {
        authRepository.restoreSessionResult = true
        authRepository.userProfileResponse.complete(Result.success(testUserProfile()))
        spiritRepository.currentSpiritResponse = Result.success(spirit)
        val tasks = listOf(testTaskSummary(1, "운동", LocalDate.now()))
        taskRepository.taskCalendarResult = Result.success(
            TaskCalendar(completedCount = 0, inCompleteCount = 1, totalCount = 1, items = tasks)
        )

        buildViewModel()
        runCurrent()

        val preload = homePreloadCache.take()
        assertEquals(tasks, preload?.todayTasks)
        assertEquals(emptyList<DeviceCalendarEvent>(), preload?.deviceEvents)
    }
}
