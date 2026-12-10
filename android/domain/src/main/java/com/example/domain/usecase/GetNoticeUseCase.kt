package com.example.domain.usecase

import com.example.domain.model.Notice
import com.example.domain.repository.SupportRepository
import javax.inject.Inject

class GetNoticeUseCase @Inject constructor(
    private val supportRepository: SupportRepository
) {
    suspend operator fun invoke(noticeId: Long): Result<Notice> = supportRepository.getNotice(noticeId)
}
