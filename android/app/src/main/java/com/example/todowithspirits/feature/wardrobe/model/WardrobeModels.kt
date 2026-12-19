package com.example.todowithspirits.feature.wardrobe.model

import androidx.annotation.DrawableRes
import com.example.domain.model.DecorationCategory
import com.example.todowithspirits.R

// 즐겨찾기 탭은 분류와 상관없이 즐겨찾기한 아이템만 모아 보여준다.
enum class WardrobeTab(@DrawableRes val iconRes: Int, val category: DecorationCategory?) {
    FAVORITE(R.drawable.widgetly_star_26, null),
    CLOTH(R.drawable.widgetly_cloth_26, DecorationCategory.CLOTHES),
    ACCESSORY(R.drawable.widgetly_glasses_26, DecorationCategory.ACCESSORY),
    COLOR(R.drawable.widgetly_palette_26, DecorationCategory.COLOR)
}
