package com.example.data.response

// 상점 아이템. category는 CLOTHES | ACCESSORY | COLOR
data class ShopItemResponse(
    val itemId: Long,
    val code: String,
    val category: String,
    val name: String,
    val price: Long,
    val image: AssetResponse?,
    val isOwned: Boolean
)

data class ShopPurchaseResponse(
    val itemId: Long,
    val balance: Long
)

// 옷장 조회 / 착용 상태 저장 응답.
data class WardrobeResponse(
    val spiritId: Long,
    val spiritName: String,
    val spiritImage: AssetResponse?,
    val equipped: WardrobeEquipmentResponse?,
    val items: List<WardrobeItemResponse>?
)

// 분류별 착용한 아이템 id. 착용하지 않았으면 null이다.
data class WardrobeEquipmentResponse(
    val clothesId: Long?,
    val accessoryId: Long?,
    val colorId: Long?
)

data class WardrobeItemResponse(
    val itemId: Long,
    val category: String,
    val name: String,
    val image: AssetResponse?,
    val isFavorite: Boolean,
    val isEquipped: Boolean
)

// 대표 정령 조회 응답의 착용 아이템. 착용하지 않은 분류는 null이다.
data class EquippedItemsResponse(
    val clothes: EquippedItemResponse?,
    val accessory: EquippedItemResponse?,
    val color: EquippedItemResponse?
)

data class EquippedItemResponse(
    val itemId: Long,
    val name: String,
    val image: AssetResponse?
)
