package com.example.domain.usecase

import com.example.domain.model.DecorationCategory
import com.example.domain.model.ShopItem
import com.example.domain.repository.DecorationRepository
import javax.inject.Inject

class GetShopItemsUseCase @Inject constructor(
    private val decorationRepository: DecorationRepository
) {
    suspend operator fun invoke(category: DecorationCategory? = null): Result<List<ShopItem>> =
        decorationRepository.getShopItems(category)
}
