package com.example.todowithspirits.feature.wardrobe.state

import androidx.compose.runtime.Immutable
import com.example.domain.model.DecorationCategory
import com.example.domain.model.WardrobeItem
import com.example.todowithspirits.feature.wardrobe.model.WardrobeTab

@Immutable
data class WardrobeUiState(
    val spiritId: Long? = null, // 옷장을 받기 전에는 null이라 저장할 수 없다
    val spiritName: String = "",
    val spiritImageUrl: String? = null, // 대표 정령 이미지. 받기 전이거나 없으면 비워 둔다
    val tabs: List<WardrobeTab> = WardrobeTab.entries,
    val selectedTab: WardrobeTab = WardrobeTab.FAVORITE,
    val items: List<WardrobeItem> = emptyList(),
    // 분류별 서버에 저장된 착용 아이템 id. 고르는 중인 값(selectedItemIds)과 비교해 확인 버튼 활성화를 정한다.
    val equippedItemIds: Map<DecorationCategory, Long> = emptyMap(),
    val selectedItemIds: Map<DecorationCategory, Long> = emptyMap()
) {
    val visibleItems: List<WardrobeItem>
        get() = when (val category = selectedTab.category) {
            null -> items.filter { it.isFavorite }
            else -> items.filter { it.category == category }
        }

    // 선택된 탭에서 아무것도 착용하지 않은 상태인지. '없음' 칸의 선택 표시에 쓴다.
    val isNoneSelected: Boolean
        get() = when (val category = selectedTab.category) {
            null -> selectedItemIds.isEmpty()
            else -> category !in selectedItemIds
        }

    val isConfirmEnabled: Boolean
        get() = spiritId != null && selectedItemIds != equippedItemIds
}
