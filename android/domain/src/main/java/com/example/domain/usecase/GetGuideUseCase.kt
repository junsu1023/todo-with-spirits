package com.example.domain.usecase

import com.example.domain.model.Guide
import com.example.domain.repository.SupportRepository
import javax.inject.Inject

class GetGuideUseCase @Inject constructor(
    private val supportRepository: SupportRepository
) {
    suspend operator fun invoke(guideId: Long): Result<Guide> = supportRepository.getGuide(guideId)
}
