package com.example.domain.usecase

import com.example.domain.model.SpiritMeet
import com.example.domain.repository.SpiritRepository
import javax.inject.Inject

class GetPendingSpiritMeetUseCase @Inject constructor(
    private val spiritRepository: SpiritRepository
) {
    suspend operator fun invoke(): Result<SpiritMeet?> = spiritRepository.getPendingMeet()
}
