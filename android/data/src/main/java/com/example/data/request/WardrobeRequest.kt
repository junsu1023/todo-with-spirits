package com.example.data.request

// 착용 상태 저장. 세 분류를 모두 보내고, null인 분류는 착용 해제다.
data class WardrobeEquipmentRequest(
    val clothesId: Long?,
    val accessoryId: Long?,
    val colorId: Long?
)

data class WardrobeFavoriteRequest(
    val isFavorite: Boolean
)
