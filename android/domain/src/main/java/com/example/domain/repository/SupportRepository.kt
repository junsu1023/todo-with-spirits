package com.example.domain.repository

import com.example.domain.model.Faq
import com.example.domain.model.Guide
import com.example.domain.model.GuideSummary
import com.example.domain.model.Notice
import com.example.domain.model.NoticePage
import com.example.domain.model.Policy
import com.example.domain.model.PolicySummary

interface SupportRepository {
    suspend fun getNotices(cursor: String? = null, size: Int? = null): Result<NoticePage>

    suspend fun getNotice(noticeId: Long): Result<Notice>

    suspend fun getGuides(): Result<List<GuideSummary>>

    suspend fun getGuide(guideId: Long): Result<Guide>

    // category가 null이면 전체
    suspend fun getFaqs(category: String? = null): Result<List<Faq>>

    // 종류별로 현재 시행 중인 버전만 내려온다.
    suspend fun getPolicies(): Result<List<PolicySummary>>

    // version이 null이면 현재 시행 중인 버전
    suspend fun getPolicy(type: String, version: String? = null): Result<Policy>
}
