package com.example.domain.usecase

import com.example.domain.model.NoticePage
import com.example.domain.repository.SupportRepository
import javax.inject.Inject

class GetNoticesUseCase @Inject constructor(
    private val supportRepository: SupportRepository
) {
    suspend operator fun invoke(cursor: String? = null, size: Int? = null): Result<NoticePage> = supportRepository.getNotices(cursor, size)
}
