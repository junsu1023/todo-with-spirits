package com.example.domain.usecase

import com.example.domain.repository.DecorationRepository
import javax.inject.Inject

class SetWardrobeFavoriteUseCase @Inject constructor(
    private val decorationRepository: DecorationRepository
) {
    suspend operator fun invoke(itemId: Long, isFavorite: Boolean): Result<Unit> =
        decorationRepository.setWardrobeFavorite(itemId, isFavorite)
}
