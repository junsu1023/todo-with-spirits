package com.example.todowithspirits.feature.starter.state

import androidx.compose.runtime.Immutable
import com.example.todowithspirits.feature.starter.model.StarterSpiritOption

@Immutable
data class StarterSpiritUiState(
    val meetId: Long? = null,
    // 디자인 순서(시로 → 아쿠 → 파이)로 정렬한 카드. 각 카드는 알 속 정령이 같은 후보 slot을 가진다
    val options: List<StarterSpiritOption> = emptyList(),
    val selectedSlot: Int? = null,
    val isLoadFailed: Boolean = false
) {
    val canConfirm: Boolean
        get() = meetId != null && selectedSlot != null
}
