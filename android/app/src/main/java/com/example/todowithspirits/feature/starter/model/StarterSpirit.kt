package com.example.todowithspirits.feature.starter.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.todowithspirits.R
import com.example.todowithspirits.feature.bestiary.model.SpiritElement

// 첫 정령 선택 카드 (디자인 고정 문구).
// TODO: 서버의 후보(알)에는 알 속 정령 종류가 없어 카드 순서대로 후보 slot에 대응시킨다.
//  고른 카드와 실제로 만나는 정령이 다를 수 있으므로, 후보 응답에 종류가 내려오면 그 값으로 카드를 만든다.
enum class StarterSpirit(
    val element: SpiritElement,
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
    @DrawableRes val imageRes: Int
) {
    WIND(SpiritElement.WIND, R.string.starter_spirit_wind_name, R.string.starter_spirit_wind_description, R.drawable.widgetly_wind_spirit),
    // TODO: 물의 정령 기본 표정 이미지가 없어 슬픈 표정을 임시로 쓴다. 디자인 에셋을 받으면 교체한다.
    WATER(SpiritElement.WATER, R.string.starter_spirit_water_name, R.string.starter_spirit_water_description, R.drawable.widgetly_water_sad),
    FIRE(SpiritElement.FIRE, R.string.starter_spirit_fire_name, R.string.starter_spirit_fire_description, R.drawable.fire_spirit)
}
