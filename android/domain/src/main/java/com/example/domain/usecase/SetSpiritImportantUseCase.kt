package com.example.domain.usecase

import com.example.domain.repository.SpiritRepository
import javax.inject.Inject

class SetSpiritImportantUseCase @Inject constructor(
    private val spiritRepository: SpiritRepository
) {
    suspend operator fun invoke(spiritId: Long, isImportant: Boolean): Result<Unit> = spiritRepository.setSpiritImportant(spiritId, isImportant)
}
