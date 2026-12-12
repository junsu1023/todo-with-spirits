package com.example.todowithspirits.feature.starter.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.todowithspirits.R
import com.example.todowithspirits.feature.bestiary.model.SpiritElement

// 첫 정령 선택 카드 (디자인 고정 문구). 선언 순서대로 카드를 보여준다.
// 처음 만나기 후보에는 알 속 정령 종류가 내려오므로, 종류의 에셋 키에 담긴 속성으로 카드를 찾는다.
enum class StarterSpirit(
    val element: SpiritElement,
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
    @DrawableRes val imageRes: Int
) {
    WIND(SpiritElement.WIND, R.string.starter_spirit_wind_name, R.string.starter_spirit_wind_description, R.drawable.widgetly_wind_spirit),
    // TODO: 물의 정령 기본 표정 이미지가 없어 슬픈 표정을 임시로 쓴다. 디자인 에셋을 받으면 교체한다.
    WATER(SpiritElement.WATER, R.string.starter_spirit_water_name, R.string.starter_spirit_water_description, R.drawable.widgetly_water_sad),
    FIRE(SpiritElement.FIRE, R.string.starter_spirit_fire_name, R.string.starter_spirit_fire_description, R.drawable.fire_spirit);

    companion object {
        fun fromAssetKey(key: String?): StarterSpirit? =
            SpiritElement.fromAssetKey(key)?.let { element -> entries.find { it.element == element } }
    }
}

// 화면에 보여줄 카드와 그 카드를 고를 때 서버에 보낼 후보 slot
data class StarterSpiritOption(
    val slot: Int,
    val spirit: StarterSpirit
)
