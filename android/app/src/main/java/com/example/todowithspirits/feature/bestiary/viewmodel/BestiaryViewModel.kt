package com.example.todowithspirits.feature.bestiary.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.usecase.ChangeCurrentSpiritUseCase
import com.example.domain.usecase.GetSpiritCollectionUseCase
import com.example.todowithspirits.feature.bestiary.state.BestiaryEffect
import com.example.todowithspirits.feature.bestiary.state.BestiaryEvent
import com.example.todowithspirits.feature.bestiary.state.BestiaryUiState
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
class BestiaryViewModel @Inject constructor(
    private val getSpiritCollectionUseCase: GetSpiritCollectionUseCase,
    private val changeCurrentSpiritUseCase: ChangeCurrentSpiritUseCase
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(BestiaryUiState())
    val uiState: StateFlow<BestiaryUiState> = _uiState.asStateFlow()

    private val _effect = Channel<BestiaryEffect>(Channel.BUFFERED)
    val effect: Flow<BestiaryEffect> = _effect.receiveAsFlow()

    init {
        loadSpirits()
    }

    fun onEvent(event: BestiaryEvent) {
        when (event) {
            BestiaryEvent.BackClicked -> sendEffect(BestiaryEffect.NavigateBack)
            is BestiaryEvent.TabSelected -> _uiState.update { it.copy(selectedTab = event.tab) }
            is BestiaryEvent.SortOptionSelected -> _uiState.update { it.copy(sortOption = event.option) }
            is BestiaryEvent.SpiritClicked -> _uiState.update { it.copy(selectedSpeciesId = event.speciesId) }
            BestiaryEvent.SpiritDetailDismissed -> _uiState.update { it.copy(selectedSpeciesId = null) }
            is BestiaryEvent.RepresentativeClicked -> changeRepresentative(event.spiritId)
        }
    }

    private fun loadSpirits() {
        viewModelScope.launchWithLoading {
            getSpiritCollectionUseCase()
                .onSuccess { spirits -> _uiState.update { it.copy(spirits = spirits) } }
                .onFailure { emitErrorMsg(it.localizedMessage ?: "정령도감을 불러오지 못했습니다") }
        }
    }

    // 이미 대표인 정령을 다시 누르면 아무것도 하지 않는다. 대표는 항상 하나라 성공하면 나머지는 해제한다.
    private fun changeRepresentative(spiritId: Long) {
        val isAlreadyRepresentative = _uiState.value.spirits.any { it.spiritId == spiritId && it.isRepresentative }
        if (isAlreadyRepresentative) return

        viewModelScope.launchWithLoading {
            changeCurrentSpiritUseCase(spiritId)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(spirits = state.spirits.map { it.copy(isRepresentative = it.spiritId == spiritId) })
                    }
                }
                .onFailure { emitErrorMsg(it.localizedMessage ?: "대표 정령을 바꾸지 못했습니다") }
        }
    }

    private fun sendEffect(effect: BestiaryEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
