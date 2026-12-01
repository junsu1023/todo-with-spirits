package com.example.todowithspirits.feature.bestiary.model

import androidx.annotation.StringRes
import com.example.domain.model.SpiritCollectionItem
import com.example.todowithspirits.R

enum class BestiaryCollection(@StringRes val labelRes: Int) {
    NATURE(R.string.bestiary_collection_nature),
    SPECIAL(R.string.bestiary_collection_special)
}

// TODO: 서버 도감 응답에 컬렉션 필드가 추가되면 그 값으로 묶고, 이 더미 분류는 지운다.
//  지금은 도감 순서 앞의 5종을 자연, 나머지를 스페셜로 나눈다.
private const val DummyNatureCount = 5

fun List<SpiritCollectionItem>.groupByDummyCollection(): Map<BestiaryCollection, List<SpiritCollectionItem>> =
    withIndex().groupBy(
        keySelector = { (index, _) -> if (index < DummyNatureCount) BestiaryCollection.NATURE else BestiaryCollection.SPECIAL },
        valueTransform = { it.value }
    )
