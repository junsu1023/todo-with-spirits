package com.example.domain.usecase

import com.example.domain.model.PolicySummary
import com.example.domain.repository.SupportRepository
import javax.inject.Inject

class GetPoliciesUseCase @Inject constructor(
    private val supportRepository: SupportRepository
) {
    suspend operator fun invoke(): Result<List<PolicySummary>> = supportRepository.getPolicies()
}
