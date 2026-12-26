package com.example.todowithspirits.feature.bestiary.model

import com.example.domain.model.SpiritCollectionItem
import org.junit.Assert.assertEquals
import org.junit.Test

// 도감 상세 카드의 속성(배경색)을 서버 종류 에셋 키로 정하는지 검증한다.
class BestiarySpiritDetailTest {
    private fun owned(speciesId: Long, imageKey: String?) = SpiritCollectionItem(
        speciesId = speciesId, speciesName = "파이스트롱", imageKey = imageKey, imageUrl = null,
        isOwned = true, spiritId = 95, affectionLevel = 1, isRepresentative = true
    )

    private fun elementOf(item: SpiritCollectionItem) = (item.toDummyDetail() as BestiarySpiritDetail.Owned).element

    @Test fun elementFollowsImageKeyNotSpeciesId() {
        // speciesId 2는 예전 더미 매핑에서 WATER가 되던 값이다.
        assertEquals(SpiritElement.FIRE, elementOf(owned(2, "spirit_species_fire_main")))
        assertEquals(SpiritElement.WATER, elementOf(owned(3, "spirit_species_drop_main")))
        assertEquals(SpiritElement.WIND, elementOf(owned(6, "spirit_species_wind_main")))
        assertEquals(SpiritElement.NATURE, elementOf(owned(7, "spirit_species_tree_main")))
    }

    @Test fun unknownImageKeyFallsBackToNature() {
        assertEquals(SpiritElement.NATURE, elementOf(owned(9, "spirit_species_star_main")))
        assertEquals(SpiritElement.NATURE, elementOf(owned(9, null)))
    }

    @Test fun ownedSpiritShowsSpeciesName() {
        val detail = owned(2, "spirit_species_fire_main").toDummyDetail() as BestiarySpiritDetail.Owned

        assertEquals("파이스트롱", detail.name)
    }
}
