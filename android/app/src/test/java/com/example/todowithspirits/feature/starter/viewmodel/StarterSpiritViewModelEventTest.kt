package com.example.todowithspirits.feature.starter.viewmodel

import com.example.domain.model.MetSpirit
import com.example.domain.model.SpiritEgg
import com.example.domain.model.SpiritEggSpecies
import com.example.domain.model.SpiritMeet
import com.example.domain.model.Spirit
import com.example.domain.usecase.GetCurrentSpiritUseCase
import com.example.todowithspirits.testutil.FakeTaskRepository
import com.example.todowithspirits.testutil.FakeDeviceCalendarRepository
import com.example.domain.usecase.GetTaskCalendarUseCase
import com.example.domain.usecase.GetDeviceCalendarEventsUseCase
import com.example.domain.usecase.MeetSpiritUseCase
import com.example.domain.usecase.SelectSpiritCandidateUseCase
import com.example.todowithspirits.feature.starter.model.StarterSpirit
import com.example.todowithspirits.feature.starter.model.StarterSpiritOption
import com.example.todowithspirits.feature.starter.state.StarterSpiritEffect
import com.example.todowithspirits.feature.starter.state.StarterSpiritEvent
import com.example.todowithspirits.testutil.FakeSpiritRepository
import com.example.todowithspirits.util.HomePreloadCache
import com.example.todowithspirits.util.HomePreloader
import com.example.todowithspirits.util.SpiritImagePrefetcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// 첫 정령 선택 화면의 Event → UiState / Effect 흐름을 검증한다.
@OptIn(ExperimentalCoroutinesApi::class)
class StarterSpiritViewModelEventTest {
    private val testDispatcher = StandardTestDispatcher()
    private val spiritRepository = FakeSpiritRepository()

    // 서버는 처음 만나기 후보를 마스터 데이터 순서(파이스트롱 → 운디 → 시로)로 주고 알 속 정령을 공개한다
    private val meet = SpiritMeet(
        meetId = 7,
        candidates = listOf(
            egg(0, SpiritEggSpecies(2, "파이스트롱", "spirit_species_fire_main", null)),
            egg(1, SpiritEggSpecies(3, "운디", "spirit_species_drop_main", null)),
            egg(2, SpiritEggSpecies(6, "시로", "spirit_species_wind_main", null))
        ),
        balance = 0
    )

    private fun egg(slot: Int, species: SpiritEggSpecies?) = SpiritEgg(slot, "알", null, species)
    private val metSpirit = MetSpirit(10, "아기 정령", 2, "아쿠", null)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val homePreloadCache = HomePreloadCache()
    private val taskRepository = FakeTaskRepository()
    private val prefetchedImageUrls = mutableListOf<String>()
    private val spiritImagePrefetcher = object : SpiritImagePrefetcher {
        override suspend fun prefetch(imageUrl: String) {
            prefetchedImageUrls += imageUrl
        }
    }

    private fun buildViewModel() = StarterSpiritViewModel(
        meetSpiritUseCase = MeetSpiritUseCase(spiritRepository),
        selectSpiritCandidateUseCase = SelectSpiritCandidateUseCase(spiritRepository),
        homePreloader = HomePreloader(
            GetCurrentSpiritUseCase(spiritRepository),
            GetTaskCalendarUseCase(taskRepository),
            GetDeviceCalendarEventsUseCase(FakeDeviceCalendarRepository()),
            homePreloadCache,
            spiritImagePrefetcher
        )
    )

    @Test fun enteringShowsCardsInDesignOrderMatchedToRevealedSpecies() = runTest(testDispatcher) {
        spiritRepository.meetResponses += Result.success(meet)

        val viewModel = buildViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(7L, state.meetId)
        assertEquals(
            listOf(
                StarterSpiritOption(2, StarterSpirit.WIND),
                StarterSpiritOption(1, StarterSpirit.WATER),
                StarterSpiritOption(0, StarterSpirit.FIRE)
            ),
            state.options
        )
        assertNull(state.selectedSlot)
        assertFalse(state.canConfirm)
    }

    @Test fun speciesWithoutCardIsHidden() = runTest(testDispatcher) {
        val tree = egg(1, SpiritEggSpecies(7, "나무", "spirit_species_tree_main", null))
        spiritRepository.meetResponses += Result.success(meet.copy(candidates = listOf(meet.candidates[0], tree)))

        val viewModel = buildViewModel()
        advanceUntilIdle()

        assertEquals(listOf(StarterSpiritOption(0, StarterSpirit.FIRE)), viewModel.uiState.value.options)
    }

    @Test fun unrevealedCandidatesFallBackToCardOrder() = runTest(testDispatcher) {
        spiritRepository.meetResponses += Result.success(meet.copy(candidates = listOf(egg(0, null), egg(1, null))))

        val viewModel = buildViewModel()
        advanceUntilIdle()

        assertEquals(
            listOf(StarterSpiritOption(0, StarterSpirit.WIND), StarterSpiritOption(1, StarterSpirit.WATER)),
            viewModel.uiState.value.options
        )
    }

    @Test fun selectingSpiritEnablesConfirm() = runTest(testDispatcher) {
        spiritRepository.meetResponses += Result.success(meet)
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(StarterSpiritEvent.SpiritSelected(1))

        assertEquals(1, viewModel.uiState.value.selectedSlot)
        assertTrue(viewModel.uiState.value.canConfirm)
    }

    @Test fun confirmSelectsSlotThenNavigatesHome() = runTest(testDispatcher) {
        spiritRepository.meetResponses += Result.success(meet)
        spiritRepository.selectResponse = Result.success(metSpirit)
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(StarterSpiritEvent.SpiritSelected(2))
        viewModel.onEvent(StarterSpiritEvent.ConfirmClicked)

        assertEquals(StarterSpiritEffect.NavigateToHome, viewModel.effect.first())
        assertEquals(listOf(7L to 2), spiritRepository.selectRequests)
    }

    @Test fun selectFailureShowsErrorAndStays() = runTest(testDispatcher) {
        spiritRepository.meetResponses += Result.success(meet)
        spiritRepository.selectResponse = Result.failure(IllegalStateException("이미 선택했어요"))
        val viewModel = buildViewModel()
        val effects = mutableListOf<StarterSpiritEffect>()
        backgroundScope.launch { viewModel.effect.toList(effects) }
        val error = async { viewModel.errorMsg.first() }
        advanceUntilIdle()

        viewModel.onEvent(StarterSpiritEvent.SpiritSelected(0))
        viewModel.onEvent(StarterSpiritEvent.ConfirmClicked)
        advanceUntilIdle()

        assertEquals("이미 선택했어요", error.await())
        assertTrue(effects.isEmpty())
    }

    @Test fun loadFailureShowsRetryThenRetryLoads() = runTest(testDispatcher) {
        spiritRepository.meetResponses += Result.failure(IllegalStateException("잔액이 부족합니다"))
        spiritRepository.meetResponses += Result.success(meet)
        val viewModel = buildViewModel()
        val error = async { viewModel.errorMsg.first() }
        advanceUntilIdle()

        assertEquals("잔액이 부족합니다", error.await())
        assertTrue(viewModel.uiState.value.isLoadFailed)
        assertTrue(viewModel.uiState.value.options.isEmpty())

        viewModel.onEvent(StarterSpiritEvent.RetryClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoadFailed)
        assertEquals(3, viewModel.uiState.value.options.size)
    }

    @Test fun confirmPreloadsRepresentativeSpiritBeforeNavigatingHome() = runTest(testDispatcher) {
        val spirit = Spirit(
            id = 10, spiritName = "아쿠", exp = 0, imageKey = null, imageUrl = "https://img/drop.png", traits = emptyList()
        )
        spiritRepository.meetResponses += Result.success(meet)
        spiritRepository.selectResponse = Result.success(metSpirit)
        spiritRepository.currentSpiritResponse = Result.success(spirit)
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(StarterSpiritEvent.SpiritSelected(2))
        viewModel.onEvent(StarterSpiritEvent.ConfirmClicked)

        assertEquals(StarterSpiritEffect.NavigateToHome, viewModel.effect.first())
        assertEquals(spirit, homePreloadCache.take()?.spirit)
        assertEquals(listOf("https://img/drop.png"), prefetchedImageUrls)
    }
}
