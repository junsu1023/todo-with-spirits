package com.example.todowithspirits.feature.starter.viewmodel

import com.example.domain.model.MetSpirit
import com.example.domain.model.SpiritEgg
import com.example.domain.model.SpiritMeet
import com.example.domain.usecase.MeetSpiritUseCase
import com.example.domain.usecase.SelectSpiritCandidateUseCase
import com.example.todowithspirits.feature.starter.model.StarterSpirit
import com.example.todowithspirits.feature.starter.state.StarterSpiritEffect
import com.example.todowithspirits.feature.starter.state.StarterSpiritEvent
import com.example.todowithspirits.testutil.FakeSpiritRepository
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

    private val meet = SpiritMeet(
        meetId = 7,
        candidates = listOf(SpiritEgg(0, "알", null), SpiritEgg(1, "알", null), SpiritEgg(2, "알", null)),
        balance = 0
    )
    private val metSpirit = MetSpirit(10, "아기 정령", 2, "아쿠", null)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel() = StarterSpiritViewModel(
        meetSpiritUseCase = MeetSpiritUseCase(spiritRepository),
        selectSpiritCandidateUseCase = SelectSpiritCandidateUseCase(spiritRepository)
    )

    @Test fun enteringLoadsCandidatesAsCards() = runTest(testDispatcher) {
        spiritRepository.meetResponses += Result.success(meet)

        val viewModel = buildViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(7L, state.meetId)
        assertEquals(StarterSpirit.entries, state.spirits)
        assertNull(state.selectedSlot)
        assertFalse(state.canConfirm)
    }

    @Test fun fewerCandidatesShowFewerCards() = runTest(testDispatcher) {
        spiritRepository.meetResponses += Result.success(meet.copy(candidates = meet.candidates.take(2)))

        val viewModel = buildViewModel()
        advanceUntilIdle()

        assertEquals(listOf(StarterSpirit.WIND, StarterSpirit.WATER), viewModel.uiState.value.spirits)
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
        assertTrue(viewModel.uiState.value.spirits.isEmpty())

        viewModel.onEvent(StarterSpiritEvent.RetryClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoadFailed)
        assertEquals(StarterSpirit.entries, viewModel.uiState.value.spirits)
    }
}
