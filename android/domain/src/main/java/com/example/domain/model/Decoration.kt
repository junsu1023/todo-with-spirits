package com.example.domain.model

// 상점·옷장 아이템 분류. 정령은 분류마다 1개씩 착용한다.
enum class DecorationCategory {
    CLOTHES,
    ACCESSORY,
    COLOR,
    UNKNOWN;

    companion object {
        fun fromApiValue(value: String): DecorationCategory =
            entries.find { it.name == value } ?: UNKNOWN
    }
}

// 상점 아이템. 구매하면 계정에 보유되어 모든 정령이 착용할 수 있다.
data class ShopItem(
    val id: Long,
    val code: String,
    val category: DecorationCategory,
    val name: String,
    val price: Long,
    val imageKey: String?, // Unity 에셋 키
    val imageUrl: String?, // 웹용 에셋이 아직 없으면 null
    val isOwned: Boolean
)

data class ShopPurchase(
    val itemId: Long,
    val balance: Long // 구매 후 잔액
)

// 옷장 화면: 정령 기본 모습 + 저장된 착용 상태 + 보유한 아이템 목록.
data class Wardrobe(
    val spiritId: Long,
    val spiritName: String,
    val spiritImageKey: String?,
    val spiritImageUrl: String?, // 정령 기본 모습. 착용 아이템은 클라이언트가 위에 그린다
    val equipment: WardrobeEquipment,
    val items: List<WardrobeItem> // 분류 → 표시 순서로 정렬되어 온다
)

// 분류별 착용한 아이템 id. null이면 그 분류는 착용하지 않음.
data class WardrobeEquipment(
    val clothesId: Long? = null,
    val accessoryId: Long? = null,
    val colorId: Long? = null
)

// 옷장에 보이는 보유 아이템.
data class WardrobeItem(
    val id: Long,
    val category: DecorationCategory,
    val name: String,
    val imageKey: String?,
    val imageUrl: String?,
    val isFavorite: Boolean,
    val isEquipped: Boolean // 이 정령이 착용 중인지
)

// 정령이 착용한 아이템. 착용하지 않은 분류는 null.
data class EquippedItems(
    val clothes: EquippedItem? = null,
    val accessory: EquippedItem? = null,
    val color: EquippedItem? = null
)

data class EquippedItem(
    val id: Long,
    val name: String,
    val imageKey: String?,
    val imageUrl: String?
)
