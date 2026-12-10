package com.example.domain.usecase

import com.example.domain.model.Policy
import com.example.domain.repository.SupportRepository
import javax.inject.Inject

class GetPolicyUseCase @Inject constructor(
    private val supportRepository: SupportRepository
) {
    suspend operator fun invoke(type: String, version: String? = null): Result<Policy> = supportRepository.getPolicy(type, version)
}
