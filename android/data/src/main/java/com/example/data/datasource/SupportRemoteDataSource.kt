package com.example.data.datasource

import com.example.data.api.SupportApi
import com.example.data.network.apiCall
import com.example.data.response.FaqResponse
import com.example.data.response.GuideResponse
import com.example.data.response.GuideSummaryResponse
import com.example.data.response.NoticePageResponse
import com.example.data.response.NoticeResponse
import com.example.data.response.PolicyResponse
import com.example.data.response.PolicySummaryResponse
import javax.inject.Inject

class SupportRemoteDataSource @Inject constructor(
    private val supportApi: SupportApi
) {
    suspend fun getNotices(cursor: String?, size: Int?): Result<NoticePageResponse> =
        apiCall { supportApi.getNotices(cursor, size) }

    suspend fun getNotice(noticeId: Long): Result<NoticeResponse> = apiCall { supportApi.getNotice(noticeId) }

    suspend fun getGuides(): Result<List<GuideSummaryResponse>> = apiCall { supportApi.getGuides() }

    suspend fun getGuide(guideId: Long): Result<GuideResponse> = apiCall { supportApi.getGuide(guideId) }

    suspend fun getFaqs(category: String?): Result<List<FaqResponse>> = apiCall { supportApi.getFaqs(category) }

    suspend fun getPolicies(): Result<List<PolicySummaryResponse>> = apiCall { supportApi.getPolicies() }

    suspend fun getPolicy(type: String, version: String?): Result<PolicyResponse> =
        apiCall { supportApi.getPolicy(type, version) }
}
