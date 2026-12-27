package com.example.todowithspirits.feature.starter.viewmodel

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.core.tag.TAG
import com.example.core.viewmodel.BaseViewModel
import com.example.domain.model.SpiritEgg
import com.example.domain.usecase.MeetSpiritUseCase
import com.example.domain.usecase.SelectSpiritCandidateUseCase
import com.example.todowithspirits.feature.starter.model.StarterSpirit
import com.example.todowithspirits.feature.starter.model.StarterSpiritOption
import com.example.todowithspirits.feature.starter.state.StarterSpiritEffect
import com.example.todowithspirits.feature.starter.state.StarterSpiritEvent
import com.example.todowithspirits.feature.starter.state.StarterSpiritUiState
import com.example.todowithspirits.util.RepresentativeSpiritPreloader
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

// 가입 후 첫 진입 시 처음 함께할 정령을 고른다.
// 정령 만나기 후보를 받고(첫 만나기는 재화 무료, 고르기 전이면 같은 후보를 다시 준다) 고른 slot으로 정령을 만난다.
// 만난 정령은 서버가 대표 정령으로 지정한다.
@HiltViewModel
class StarterSpiritViewModel @Inject constructor(
    private val meetSpiritUseCase: MeetSpiritUseCase,
    private val selectSpiritCandidateUseCase: SelectSpiritCandidateUseCase,
    private val representativeSpiritPreloader: RepresentativeSpiritPreloader
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(StarterSpiritUiState())
    val uiState: StateFlow<StarterSpiritUiState> = _uiState.asStateFlow()

    private val _effect = Channel<StarterSpiritEffect>(Channel.BUFFERED)
    val effect: Flow<StarterSpiritEffect> = _effect.receiveAsFlow()

    init {
        loadCandidates()
    }

    fun onEvent(event: StarterSpiritEvent) {
        when (event) {
            is StarterSpiritEvent.SpiritSelected -> _uiState.update { it.copy(selectedSlot = event.slot) }
            StarterSpiritEvent.ConfirmClicked -> selectSpirit()
            StarterSpiritEvent.RetryClicked -> loadCandidates()
        }
    }

    private fun loadCandidates() {
        _uiState.update { it.copy(isLoadFailed = false) }

        viewModelScope.launchWithLoading {
            meetSpiritUseCase()
                .onSuccess { meet ->
                    _uiState.update {
                        it.copy(
                            meetId = meet.meetId,
                            options = meet.candidates.toOptions(),
                            selectedSlot = null
                        )
                    }
                }
                .onFailure { error ->
                    Log.e(TAG, "meetSpirit failed!", error)
                    _uiState.update { it.copy(isLoadFailed = true) }
                    emitErrorMsg(error.localizedMessage ?: "정령을 불러오지 못했습니다")
                }
        }
    }

    private fun selectSpirit() {
        val meetId = _uiState.value.meetId ?: return
        val slot = _uiState.value.selectedSlot ?: return

        viewModelScope.launchWithLoading {
            selectSpiritCandidateUseCase(meetId, slot)
                .onSuccess {
                    // 자동 로그인과 같이, 로딩을 유지한 채 대표 정령을 받아 두고 홈으로 간다.
                    representativeSpiritPreloader.preload()
                    sendEffect(StarterSpiritEffect.NavigateToHome)
                }
                .onFailure { error ->
                    Log.e(TAG, "selectMeetCandidate failed!", error)
                    emitErrorMsg(error.localizedMessage ?: "정령을 선택하지 못했습니다")
                }
        }
    }

    // 알 속 정령이 공개된 후보는 같은 정령의 카드에 붙인다.
    // 공개되지 않은 후보(예전에 받아 둔 후보)나 카드를 찾지 못한 경우는
    // 고른 카드와 만나는 정령이 다를 수 있지만 카드 순서대로 붙인다.
    private fun List<SpiritEgg>.toOptions(): List<StarterSpiritOption> {
        val matched = if (any { it.species == null }) {
            emptyList()
        } else {
            mapNotNull { egg ->
                StarterSpirit.fromAssetKey(egg.species?.imageKey)?.let {
                    StarterSpiritOption(egg.slot, it, egg.species?.imageUrl)
                }
            }.sortedBy { it.spirit.ordinal }
        }
        if (matched.isNotEmpty()) return matched

        Log.w(TAG, "starter candidates not matched to cards: ${map { it.species?.imageKey }}")
        return zip(StarterSpirit.entries) { egg, spirit -> StarterSpiritOption(egg.slot, spirit) }
    }

    private fun sendEffect(effect: StarterSpiritEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
