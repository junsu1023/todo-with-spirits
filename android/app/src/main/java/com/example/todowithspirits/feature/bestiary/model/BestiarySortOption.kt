package com.example.todowithspirits.feature.bestiary.model

import androidx.annotation.StringRes
import com.example.todowithspirits.R

enum class BestiarySortOption(@StringRes val labelRes: Int) {
    AFFECTION(R.string.sort_by_affection), // 호감도 높은 정령부터
    ACQUIRED(R.string.sort_by_acquired), // 최근에 만난 정령부터
    UNOWNED(R.string.sort_by_unowned) // 아직 못 만난 정령부터
}
