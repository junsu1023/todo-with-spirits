package com.example.domain.usecase

import com.example.domain.model.ShopPurchase
import com.example.domain.repository.DecorationRepository
import javax.inject.Inject

class PurchaseShopItemUseCase @Inject constructor(
    private val decorationRepository: DecorationRepository
) {
    suspend operator fun invoke(itemId: Long): Result<ShopPurchase> =
        decorationRepository.purchaseShopItem(itemId)
}
