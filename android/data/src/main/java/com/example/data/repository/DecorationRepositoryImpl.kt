package com.example.data.repository

import com.example.data.datasource.SpiritRemoteDataSource
import com.example.data.mapper.toDomain
import com.example.data.mapper.toRequest
import com.example.domain.model.DecorationCategory
import com.example.domain.model.ShopItem
import com.example.domain.model.ShopPurchase
import com.example.domain.model.Wardrobe
import com.example.domain.model.WardrobeEquipment
import com.example.domain.repository.DecorationRepository
import javax.inject.Inject

class DecorationRepositoryImpl @Inject constructor(
    private val spiritRemoteDataSource: SpiritRemoteDataSource
) : DecorationRepository {
    override suspend fun getShopItems(category: DecorationCategory?): Result<List<ShopItem>> =
        spiritRemoteDataSource.getShopItems(category?.name).mapCatching { items -> items.map { it.toDomain() } }

    override suspend fun purchaseShopItem(itemId: Long): Result<ShopPurchase> =
        spiritRemoteDataSource.purchaseShopItem(itemId).mapCatching { it.toDomain() }

    override suspend fun getWardrobe(spiritId: Long?): Result<Wardrobe> =
        spiritRemoteDataSource.getWardrobe(spiritId).mapCatching { it.toDomain() }

    override suspend fun saveWardrobeEquipment(spiritId: Long, equipment: WardrobeEquipment): Result<Wardrobe> =
        spiritRemoteDataSource.saveWardrobeEquipment(spiritId, equipment.toRequest()).mapCatching { it.toDomain() }

    override suspend fun setWardrobeFavorite(itemId: Long, isFavorite: Boolean): Result<Unit> =
        spiritRemoteDataSource.setWardrobeFavorite(itemId, isFavorite)
}
