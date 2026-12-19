package com.example.domain.repository

import com.example.domain.model.DecorationCategory
import com.example.domain.model.ShopItem
import com.example.domain.model.ShopPurchase
import com.example.domain.model.Wardrobe
import com.example.domain.model.WardrobeEquipment

interface DecorationRepository {
    // category가 null이면 전체
    suspend fun getShopItems(category: DecorationCategory?): Result<List<ShopItem>>

    suspend fun purchaseShopItem(itemId: Long): Result<ShopPurchase>

    // spiritId가 null이면 대표 정령의 옷장
    suspend fun getWardrobe(spiritId: Long?): Result<Wardrobe>

    // 세 분류의 착용 상태를 통째로 저장한다. 저장 후 옷장을 돌려준다.
    suspend fun saveWardrobeEquipment(spiritId: Long, equipment: WardrobeEquipment): Result<Wardrobe>

    suspend fun setWardrobeFavorite(itemId: Long, isFavorite: Boolean): Result<Unit>
}
