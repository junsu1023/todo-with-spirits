package com.example.todowithspirits.feature.wardrobe.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.model.DecorationCategory
import com.example.domain.model.Wardrobe
import com.example.domain.model.WardrobeEquipment
import com.example.domain.usecase.GetWardrobeUseCase
import com.example.domain.usecase.SaveWardrobeEquipmentUseCase
import com.example.domain.usecase.SetWardrobeFavoriteUseCase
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
class WardrobeViewModel @Inject constructor(
    private val getWardrobeUseCase: GetWardrobeUseCase,
    private val saveWardrobeEquipmentUseCase: SaveWardrobeEquipmentUseCase,
    private val setWardrobeFavoriteUseCase: SetWardrobeFavoriteUseCase
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(WardrobeUiState())
    val uiState: StateFlow<WardrobeUiState> = _uiState.asStateFlow()

    private val _effect = Channel<WardrobeEffect>(Channel.BUFFERED)
    val effect: Flow<WardrobeEffect> = _effect.receiveAsFlow()

    init {
        loadWardrobe()
    }

    fun onEvent(event: WardrobeEvent) {
        when (event) {
            WardrobeEvent.BackClicked -> sendEffect(WardrobeEffect.NavigateBack)
            // TODO: 상점 / 되돌리기 동작은 기획이 정해지면 연결한다.
            WardrobeEvent.StoreClicked -> Unit
            WardrobeEvent.ResetClicked -> Unit
            WardrobeEvent.ConfirmClicked -> saveEquipment()
            is WardrobeEvent.TabSelected -> _uiState.update { it.copy(selectedTab = event.tab) }
            WardrobeEvent.NoneClicked -> takeOff()
            is WardrobeEvent.ItemClicked -> putOn(event.itemId)
            is WardrobeEvent.FavoriteToggled -> toggleFavorite(event.itemId)
        }
    }

    // 대표 정령의 옷장. 저장된 착용 상태를 고른 상태의 시작값으로 둔다.
    private fun loadWardrobe() {
        viewModelScope.launchWithLoading {
            getWardrobeUseCase()
                .onSuccess { wardrobe -> applyWardrobe(wardrobe) }
                .onFailure { emitErrorMsg(it.localizedMessage ?: "옷장을 불러오지 못했습니다") }
        }
    }

    // 세 분류의 착용 상태를 한 번에 저장한다. 고르지 않은 분류는 착용 해제로 보낸다.
    private fun saveEquipment() {
        val state = _uiState.value
        val spiritId = state.spiritId ?: return
        if (!state.isConfirmEnabled) return

        val equipment = WardrobeEquipment(
            clothesId = state.selectedItemIds[DecorationCategory.CLOTHES],
            accessoryId = state.selectedItemIds[DecorationCategory.ACCESSORY],
            colorId = state.selectedItemIds[DecorationCategory.COLOR]
        )
        viewModelScope.launchWithLoading {
            saveWardrobeEquipmentUseCase(spiritId, equipment)
                .onSuccess { wardrobe -> applyWardrobe(wardrobe) }
                .onFailure { emitErrorMsg(it.localizedMessage ?: "착용 상태를 저장하지 못했습니다") }
        }
    }

    private fun applyWardrobe(wardrobe: Wardrobe) {
        val equippedItemIds = buildMap {
            wardrobe.equipment.clothesId?.let { put(DecorationCategory.CLOTHES, it) }
            wardrobe.equipment.accessoryId?.let { put(DecorationCategory.ACCESSORY, it) }
            wardrobe.equipment.colorId?.let { put(DecorationCategory.COLOR, it) }
        }
        _uiState.update {
            it.copy(
                spiritId = wardrobe.spiritId,
                spiritName = wardrobe.spiritName,
                spiritImageUrl = wardrobe.spiritImageUrl,
                // 앱이 모르는 분류의 아이템은 놓을 탭이 없어 뺀다.
                items = wardrobe.items.filter { item -> item.category != DecorationCategory.UNKNOWN },
                equippedItemIds = equippedItemIds,
                selectedItemIds = equippedItemIds
            )
        }
    }

    // 분류 탭에서는 그 분류만, 즐겨찾기 탭에서는 전부 벗긴다.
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

    // 별은 바로 바꿔 보여주고, 저장에 실패하면 되돌린다.
    private fun toggleFavorite(itemId: Long) {
        val item = _uiState.value.items.firstOrNull { it.id == itemId } ?: return
        val isFavorite = !item.isFavorite
        updateFavorite(itemId, isFavorite)

        viewModelScope.launch {
            setWardrobeFavoriteUseCase(itemId, isFavorite)
                .onFailure {
                    updateFavorite(itemId, !isFavorite)
                    emitErrorMsg(it.localizedMessage ?: "즐겨찾기를 바꾸지 못했습니다")
                }
        }
    }

    private fun updateFavorite(itemId: Long, isFavorite: Boolean) {
        _uiState.update { state ->
            state.copy(items = state.items.map { if (it.id == itemId) it.copy(isFavorite = isFavorite) else it })
        }
    }

    private fun sendEffect(effect: WardrobeEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
