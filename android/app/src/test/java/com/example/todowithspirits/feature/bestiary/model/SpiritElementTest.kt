package com.example.todowithspirits.feature.bestiary.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// 서버 정령 종류 에셋 키로 속성을 찾는지 검증한다.
class SpiritElementTest {
    @Test fun mainAndSadKeysResolveToElement() {
        assertEquals(SpiritElement.FIRE, SpiritElement.fromAssetKey("spirit_species_fire_main"))
        assertEquals(SpiritElement.WATER, SpiritElement.fromAssetKey("spirit_species_drop_sad"))
        assertEquals(SpiritElement.WIND, SpiritElement.fromAssetKey("SPIRIT_SPECIES_WIND_SAD"))
        assertEquals(SpiritElement.NATURE, SpiritElement.fromAssetKey("spirit_species_tree_main"))
    }

    @Test fun unknownOrMissingKeyResolvesToNull() {
        assertNull(SpiritElement.fromAssetKey("spirit_species_basic_sad"))
        assertNull(SpiritElement.fromAssetKey(null))
    }
}
