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
    WIND(SpiritElement.WIND, R.string.starter_spirit_wind_name, R.string.starter_spirit_wind_description, R.drawable.widgetly_start_wind),
    WATER(SpiritElement.WATER, R.string.starter_spirit_water_name, R.string.starter_spirit_water_description, R.drawable.widgetly_start_water),
    FIRE(SpiritElement.FIRE, R.string.starter_spirit_fire_name, R.string.starter_spirit_fire_description, R.drawable.widgetly_start_fire);

    companion object {
        fun fromAssetKey(key: String?): StarterSpirit? =
            SpiritElement.fromAssetKey(key)?.let { element -> entries.find { it.element == element } }
    }
}

// 화면에 보여줄 카드와 그 카드를 고를 때 서버에 보낼 후보 slot
data class StarterSpiritOption(
    val slot: Int,
    val spirit: StarterSpirit,
    val imageUrl: String? = null // 알 속 정령 종류 이미지. 없으면 카드의 기본 이미지를 쓴다
)
