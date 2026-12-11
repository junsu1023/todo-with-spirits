package com.example.todowithspirits.feature.starter.state

import androidx.compose.runtime.Immutable
import com.example.todowithspirits.feature.starter.model.StarterSpirit

@Immutable
data class StarterSpiritUiState(
    val meetId: Long? = null,
    // 서버가 준 후보 수만큼 카드를 보여준다. 카드 순서 = 후보 slot
    val spirits: List<StarterSpirit> = emptyList(),
    val selectedSlot: Int? = null,
    val isLoadFailed: Boolean = false
) {
    val canConfirm: Boolean
        get() = meetId != null && selectedSlot != null
}
