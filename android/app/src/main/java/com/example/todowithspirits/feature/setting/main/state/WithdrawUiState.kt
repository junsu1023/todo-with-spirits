package com.example.todowithspirits.feature.setting.main.state

import androidx.annotation.DrawableRes

data class WithdrawUiState(
    val nickname: String = "",
    @DrawableRes val sadSpiritImageRes: Int? = null // 대표 정령의 슬픈 표정. 받기 전에는 비워 둔다
)
