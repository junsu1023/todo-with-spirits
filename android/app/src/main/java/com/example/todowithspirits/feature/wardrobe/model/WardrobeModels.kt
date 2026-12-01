package com.example.todowithspirits.feature.wardrobe.model

import androidx.annotation.DrawableRes
import com.example.todowithspirits.R

// 착용 부위. 부위마다 하나씩 착용할 수 있다.
enum class WardrobeCategory {
    CLOTH,
    ACCESSORY,
    COLOR
}

// 즐겨찾기 탭은 부위와 상관없이 즐겨찾기한 아이템만 모아 보여준다.
enum class WardrobeTab(@DrawableRes val iconRes: Int, val category: WardrobeCategory?) {
    FAVORITE(R.drawable.widgetly_star_26, null),
    CLOTH(R.drawable.widgetly_cloth_26, WardrobeCategory.CLOTH),
    ACCESSORY(R.drawable.widgetly_glasses_26, WardrobeCategory.ACCESSORY),
    COLOR(R.drawable.widgetly_palette_26, WardrobeCategory.COLOR)
}

data class WardrobeItem(
    val id: Long,
    val name: String,
    val category: WardrobeCategory,
    val imageUrl: String?,
    val isFavorite: Boolean
)
