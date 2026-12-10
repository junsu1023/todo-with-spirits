package com.example.domain.usecase

import com.example.domain.model.MetSpirit
import com.example.domain.repository.SpiritRepository
import javax.inject.Inject

class SelectSpiritCandidateUseCase @Inject constructor(
    private val spiritRepository: SpiritRepository
) {
    suspend operator fun invoke(meetId: Long, slot: Int): Result<MetSpirit> = spiritRepository.selectMeetCandidate(meetId, slot)
}
