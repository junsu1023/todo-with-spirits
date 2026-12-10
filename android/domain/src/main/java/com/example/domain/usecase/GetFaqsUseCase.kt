package com.example.domain.usecase

import com.example.domain.model.Faq
import com.example.domain.repository.SupportRepository
import javax.inject.Inject

class GetFaqsUseCase @Inject constructor(
    private val supportRepository: SupportRepository
) {
    suspend operator fun invoke(category: String? = null): Result<List<Faq>> = supportRepository.getFaqs(category)
}
