package com.example.todowithspirits.feature.bestiary.viewmodel

import com.example.domain.model.SpiritCollectionItem
import com.example.domain.usecase.ChangeCurrentSpiritUseCase
import com.example.domain.usecase.GetSpiritCollectionUseCase
import com.example.todowithspirits.feature.bestiary.model.BestiaryCollection
import com.example.todowithspirits.feature.bestiary.model.BestiarySortOption
import com.example.todowithspirits.feature.bestiary.model.BestiarySpiritDetail
import com.example.todowithspirits.feature.bestiary.model.BestiaryTab
import com.example.todowithspirits.feature.bestiary.state.BestiaryEvent
import com.example.todowithspirits.testutil.FakeSpiritRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// 정령도감 화면의 Event → UiState 흐름을 검증한다.
@OptIn(ExperimentalCoroutinesApi::class)
class BestiaryViewModelEventTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun spirit(speciesId: Long, affectionLevel: Int, isOwned: Boolean = true) = SpiritCollectionItem(
        speciesId = speciesId,
        speciesName = "종류$speciesId",
        imageUrl = null,
        isOwned = isOwned,
        spiritId = if (isOwned) speciesId else null,
        spiritName = null,
        affectionLevel = affectionLevel,
        isRepresentative = false
    )

    private val collection = listOf(
        spirit(1, affectionLevel = 2),
        spirit(2, affectionLevel = 0, isOwned = false),
        spirit(3, affectionLevel = 5),
        spirit(4, affectionLevel = 2)
    )

    private fun buildViewModel(spirits: List<SpiritCollectionItem> = collection): BestiaryViewModel {
        val repository = FakeSpiritRepository(spirits)
        return BestiaryViewModel(GetSpiritCollectionUseCase(repository), ChangeCurrentSpiritUseCase(repository))
    }

    @Test fun affectionSortPutsHigherAffectionFirstAndKeepsBestiaryOrderForTies() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(BestiaryEvent.SortOptionSelected(BestiarySortOption.ACQUIRED))
        viewModel.onEvent(BestiaryEvent.SortOptionSelected(BestiarySortOption.AFFECTION))

        assertEquals(listOf(3L, 1L, 4L, 2L), viewModel.uiState.value.visibleSpirits.map { it.speciesId })
    }

    @Test fun tabSelectedChangesSelectedTabOnly() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        val before = viewModel.uiState.value.visibleSpirits

        viewModel.onEvent(BestiaryEvent.TabSelected(BestiaryTab.CATEGORY))

        assertEquals(BestiaryTab.CATEGORY, viewModel.uiState.value.selectedTab)
        assertEquals(before, viewModel.uiState.value.visibleSpirits)
    }

    @Test fun defaultSortIsAffection() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        assertEquals(BestiarySortOption.AFFECTION, viewModel.uiState.value.sortOption)
        assertEquals(listOf(3L, 1L, 4L, 2L), viewModel.uiState.value.visibleSpirits.map { it.speciesId })
    }

    @Test fun unownedSortPutsUnownedFirstAndKeepsBestiaryOrder() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(BestiaryEvent.SortOptionSelected(BestiarySortOption.UNOWNED))

        assertEquals(listOf(2L, 1L, 3L, 4L), viewModel.uiState.value.visibleSpirits.map { it.speciesId })
    }

    @Test fun collectedCountTextShowsOwnedOverTotal() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        assertEquals("3/4", viewModel.uiState.value.collectedCountText)
    }

    @Test fun collectionSectionsGroupSpiritsInBestiaryOrderWithCount() = runTest(testDispatcher) {
        val viewModel = buildViewModel(collection + spirit(5, affectionLevel = 1) + spirit(6, affectionLevel = 0, isOwned = false))
        advanceUntilIdle()

        val sections = viewModel.uiState.value.collectionSections

        assertEquals(listOf(BestiaryCollection.NATURE, BestiaryCollection.SPECIAL), sections.map { it.collection })
        assertEquals(listOf(1L, 2L, 3L, 4L, 5L), sections[0].spirits.map { it.speciesId })
        assertEquals("(4/5)", sections[0].collectedCountText)
        assertEquals("(0/1)", sections[1].collectedCountText)
    }

    @Test fun spiritClickedOpensOwnedDetailAndDismissClosesIt() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(BestiaryEvent.SpiritClicked(3L))

        val detail = viewModel.uiState.value.selectedSpiritDetail
        assertTrue(detail is BestiarySpiritDetail.Owned)
        assertEquals(5, (detail as BestiarySpiritDetail.Owned).affectionLevel)

        viewModel.onEvent(BestiaryEvent.SpiritDetailDismissed)

        assertNull(viewModel.uiState.value.selectedSpiritDetail)
    }

    @Test fun undiscoveredSpiritClickedOpensHint() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(BestiaryEvent.SpiritClicked(2L))

        assertTrue(viewModel.uiState.value.selectedSpiritDetail is BestiarySpiritDetail.Undiscovered)
    }

    @Test fun representativeClickedMakesOnlyThatSpiritRepresentative() = runTest(testDispatcher) {
        val viewModel = buildViewModel()
        advanceUntilIdle()

        viewModel.onEvent(BestiaryEvent.RepresentativeClicked(spiritId = 3))
        advanceUntilIdle()

        assertEquals(listOf(3L), viewModel.uiState.value.spirits.filter { it.isRepresentative }.map { it.speciesId })

        viewModel.onEvent(BestiaryEvent.SpiritClicked(speciesId = 3))
        val detail = viewModel.uiState.value.selectedSpiritDetail as BestiarySpiritDetail.Owned
        assertTrue(detail.isRepresentative)
    }
}
