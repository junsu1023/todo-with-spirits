package com.example.domain.usecase

import com.example.domain.model.Wardrobe
import com.example.domain.model.WardrobeEquipment
import com.example.domain.repository.DecorationRepository
import javax.inject.Inject

class SaveWardrobeEquipmentUseCase @Inject constructor(
    private val decorationRepository: DecorationRepository
) {
    suspend operator fun invoke(spiritId: Long, equipment: WardrobeEquipment): Result<Wardrobe> =
        decorationRepository.saveWardrobeEquipment(spiritId, equipment)
}
