package com.example.domain.usecase

import com.example.domain.model.GuideSummary
import com.example.domain.repository.SupportRepository
import javax.inject.Inject

class GetGuidesUseCase @Inject constructor(
    private val supportRepository: SupportRepository
) {
    suspend operator fun invoke(): Result<List<GuideSummary>> = supportRepository.getGuides()
}
