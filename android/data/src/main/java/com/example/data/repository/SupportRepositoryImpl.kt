package com.example.data.repository

import com.example.data.datasource.SupportRemoteDataSource
import com.example.data.mapper.toDomain
import com.example.domain.model.Faq
import com.example.domain.model.Guide
import com.example.domain.model.GuideSummary
import com.example.domain.model.Notice
import com.example.domain.model.NoticePage
import com.example.domain.model.Policy
import com.example.domain.model.PolicySummary
import com.example.domain.repository.SupportRepository
import javax.inject.Inject

class SupportRepositoryImpl @Inject constructor(
    private val supportRemoteDataSource: SupportRemoteDataSource
) : SupportRepository {
    override suspend fun getNotices(cursor: String?, size: Int?): Result<NoticePage> =
        supportRemoteDataSource.getNotices(cursor, size).mapCatching { it.toDomain() }

    override suspend fun getNotice(noticeId: Long): Result<Notice> =
        supportRemoteDataSource.getNotice(noticeId).mapCatching { it.toDomain() }

    override suspend fun getGuides(): Result<List<GuideSummary>> =
        supportRemoteDataSource.getGuides().mapCatching { items -> items.map { it.toDomain() } }

    override suspend fun getGuide(guideId: Long): Result<Guide> =
        supportRemoteDataSource.getGuide(guideId).mapCatching { it.toDomain() }

    override suspend fun getFaqs(category: String?): Result<List<Faq>> =
        supportRemoteDataSource.getFaqs(category).mapCatching { items -> items.map { it.toDomain() } }

    override suspend fun getPolicies(): Result<List<PolicySummary>> =
        supportRemoteDataSource.getPolicies().mapCatching { items -> items.map { it.toDomain() } }

    override suspend fun getPolicy(type: String, version: String?): Result<Policy> =
        supportRemoteDataSource.getPolicy(type, version).mapCatching { it.toDomain() }
}
