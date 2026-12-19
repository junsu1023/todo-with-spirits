package com.example.domain.usecase

import com.example.domain.model.Wardrobe
import com.example.domain.repository.DecorationRepository
import javax.inject.Inject

class GetWardrobeUseCase @Inject constructor(
    private val decorationRepository: DecorationRepository
) {
    suspend operator fun invoke(spiritId: Long? = null): Result<Wardrobe> =
        decorationRepository.getWardrobe(spiritId)
}
