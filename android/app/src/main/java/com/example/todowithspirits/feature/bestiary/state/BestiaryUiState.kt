package com.example.todowithspirits.feature.bestiary.state

import androidx.compose.runtime.Immutable
import com.example.domain.model.SpiritCollectionItem
import com.example.todowithspirits.feature.bestiary.model.BestiaryCollection
import com.example.todowithspirits.feature.bestiary.model.BestiarySortOption
import com.example.todowithspirits.feature.bestiary.model.BestiarySpiritDetail
import com.example.todowithspirits.feature.bestiary.model.BestiaryTab
import com.example.todowithspirits.feature.bestiary.model.groupByDummyCollection
import com.example.todowithspirits.feature.bestiary.model.toDummyDetail

@Immutable
data class BestiaryUiState(
    // 서버가 내려준 도감 순서
    val spirits: List<SpiritCollectionItem> = emptyList(),
    val selectedTab: BestiaryTab = BestiaryTab.ALL,
    val sortOption: BestiarySortOption = BestiarySortOption.AFFECTION,
    // 모달로 보고 있는 정령 종류. null이면 모달을 닫은 상태다.
    val selectedSpeciesId: Long? = null
) {
    val tabs: List<BestiaryTab> = BestiaryTab.entries
    val sortOptions: List<BestiarySortOption> = BestiarySortOption.entries

    // 보유 정령 수 / 전체 정령 수 (예: 5/6)
    val collectedCountText: String
        get() = "${spirits.count { it.isOwned }}/${spirits.size}"

    val visibleSpirits: List<SpiritCollectionItem>
        get() = when (sortOption) {
            // 획득 일자가 응답에 없어, 만난 순서대로 커지는 spiritId로 정렬한다. 미보유는 도감 순서로 뒤에 둔다.
            BestiarySortOption.ACQUIRED -> spirits.sortedWith(
                compareByDescending<SpiritCollectionItem> { it.isOwned }
                    .thenByDescending { it.spiritId ?: 0L }
            )
            // 미보유는 호감도가 0이라 뒤로 간다. 같은 호감도는 도감 순서를 유지한다.
            BestiarySortOption.AFFECTION -> spirits.sortedByDescending { it.affectionLevel }
            // 미보유를 앞에 두고, 각 묶음 안에서는 도감 순서를 유지한다.
            BestiarySortOption.UNOWNED -> spirits.sortedBy { it.isOwned }
        }

    val selectedSpiritDetail: BestiarySpiritDetail?
        get() = spirits.firstOrNull { it.speciesId == selectedSpeciesId }?.toDummyDetail()

    // 컬렉션 별 탭. 컬렉션마다 도감 순서로 보여준다.
    val collectionSections: List<BestiaryCollectionSection>
        get() = spirits.groupByDummyCollection().map { (collection, items) ->
            BestiaryCollectionSection(
                collection = collection,
                spirits = items,
                collectedCountText = "(${items.count { it.isOwned }}/${items.size})"
            )
        }
}

@Immutable
data class BestiaryCollectionSection(
    val collection: BestiaryCollection,
    val spirits: List<SpiritCollectionItem>,
    val collectedCountText: String // 예: (4/5)
)
