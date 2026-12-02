package com.example.todowithspirits.feature.wardrobe.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.core.viewmodel.BaseViewModel
import com.example.todowithspirits.feature.wardrobe.model.WardrobeCategory
import com.example.todowithspirits.feature.wardrobe.model.WardrobeItem
import com.example.todowithspirits.feature.wardrobe.state.WardrobeEffect
import com.example.todowithspirits.feature.wardrobe.state.WardrobeEvent
import com.example.todowithspirits.feature.wardrobe.state.WardrobeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WardrobeViewModel @Inject constructor() : BaseViewModel() {
    // TODO: 옷장 API가 생기면 더미 데이터 대신 서버의 보유 아이템 / 착용 상태를 불러온다.
    private val _uiState = MutableStateFlow(
        WardrobeUiState(
            items = DummyWardrobeItems,
            equippedItemIds = DummyEquippedItemIds,
            selectedItemIds = DummyEquippedItemIds
        )
    )
    val uiState: StateFlow<WardrobeUiState> = _uiState.asStateFlow()

    private val _effect = Channel<WardrobeEffect>(Channel.BUFFERED)
    val effect: Flow<WardrobeEffect> = _effect.receiveAsFlow()

    fun onEvent(event: WardrobeEvent) {
        when (event) {
            WardrobeEvent.BackClicked -> sendEffect(WardrobeEffect.NavigateBack)
            // TODO: 상점 / 되돌리기 / 확인 동작은 기획이 정해지면 연결한다.
            WardrobeEvent.StoreClicked -> Unit
            WardrobeEvent.ResetClicked -> Unit
            WardrobeEvent.ConfirmClicked -> Unit
            is WardrobeEvent.TabSelected -> _uiState.update { it.copy(selectedTab = event.tab) }
            WardrobeEvent.NoneClicked -> takeOff()
            is WardrobeEvent.ItemClicked -> putOn(event.itemId)
            is WardrobeEvent.FavoriteToggled -> toggleFavorite(event.itemId)
        }
    }

    // 부위 탭에서는 그 부위만, 즐겨찾기 탭에서는 전부 벗긴다.
    private fun takeOff() {
        _uiState.update { state ->
            val category = state.selectedTab.category
            state.copy(selectedItemIds = if (category == null) emptyMap() else state.selectedItemIds - category)
        }
    }

    private fun putOn(itemId: Long) {
        _uiState.update { state ->
            val item = state.items.firstOrNull { it.id == itemId } ?: return@update state
            state.copy(selectedItemIds = state.selectedItemIds + (item.category to item.id))
        }
    }

    private fun toggleFavorite(itemId: Long) {
        _uiState.update { state ->
            state.copy(
                items = state.items.map { if (it.id == itemId) it.copy(isFavorite = !it.isFavorite) else it }
            )
        }
    }

    private fun sendEffect(effect: WardrobeEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }

    private companion object {
        val DummyWardrobeItems: List<WardrobeItem> = WardrobeCategory.entries.flatMapIndexed { categoryIndex, category ->
            (1..15).map { index ->
                WardrobeItem(
                    id = categoryIndex * 100L + index,
                    name = "${category.name.lowercase()}_$index",
                    category = category,
                    imageUrl = null,
                    isFavorite = index == 1
                )
            }
        }

        val DummyEquippedItemIds: Map<WardrobeCategory, Long> = mapOf(WardrobeCategory.CLOTH to 1L)
    }
}
