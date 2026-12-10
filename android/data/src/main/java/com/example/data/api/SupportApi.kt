package com.example.data.api

import com.example.data.constant.URLConstant
import com.example.data.response.ApiResponse
import com.example.data.response.FaqResponse
import com.example.data.response.GuideResponse
import com.example.data.response.GuideSummaryResponse
import com.example.data.response.NoticePageResponse
import com.example.data.response.NoticeResponse
import com.example.data.response.PolicyResponse
import com.example.data.response.PolicySummaryResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// 고객지원(공지사항, 이용안내, QnA, 약관). 로그인 없이 조회한다.
interface SupportApi {
    @GET(URLConstant.SUPPORT.NOTICES)
    suspend fun getNotices(
        @Query("cursor") cursor: String?,
        @Query("size") size: Int?
    ): Response<ApiResponse<NoticePageResponse>>

    @GET(URLConstant.SUPPORT.NOTICE_DETAIL)
    suspend fun getNotice(@Path("noticeId") noticeId: Long): Response<ApiResponse<NoticeResponse>>

    @GET(URLConstant.SUPPORT.GUIDES)
    suspend fun getGuides(): Response<ApiResponse<List<GuideSummaryResponse>>>

    @GET(URLConstant.SUPPORT.GUIDE_DETAIL)
    suspend fun getGuide(@Path("guideId") guideId: Long): Response<ApiResponse<GuideResponse>>

    @GET(URLConstant.SUPPORT.FAQS)
    suspend fun getFaqs(@Query("category") category: String?): Response<ApiResponse<List<FaqResponse>>>

    @GET(URLConstant.SUPPORT.POLICIES)
    suspend fun getPolicies(): Response<ApiResponse<List<PolicySummaryResponse>>>

    @GET(URLConstant.SUPPORT.POLICY_DETAIL)
    suspend fun getPolicy(
        @Path("type") type: String,
        @Query("version") version: String?
    ): Response<ApiResponse<PolicyResponse>>
}
