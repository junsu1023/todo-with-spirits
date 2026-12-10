package com.example.data.response

data class NoticePageResponse(
    val items: List<NoticeSummaryResponse>,
    val nextCursor: String?,
    val hasNext: Boolean
)

data class NoticeSummaryResponse(
    val noticeId: Long,
    val title: String,
    val isPinned: Boolean,
    val publishedAt: String
)

// content는 마크다운이다.
data class NoticeResponse(
    val noticeId: Long,
    val title: String,
    val content: String,
    val isPinned: Boolean,
    val publishedAt: String,
    val updatedAt: String
)

data class GuideSummaryResponse(
    val guideId: Long,
    val title: String
)

data class GuideResponse(
    val guideId: Long,
    val title: String,
    val content: String,
    val updatedAt: String
)

data class FaqResponse(
    val faqId: Long,
    val category: String,
    val question: String,
    val answer: String
)

data class PolicySummaryResponse(
    val type: String,
    val title: String,
    val version: String,
    val effectiveDate: String
)

data class PolicyResponse(
    val type: String,
    val title: String,
    val version: String,
    val effectiveDate: String,
    val isCurrent: Boolean,
    val content: String,
    val versions: List<PolicyVersionResponse>
)

// status는 UPCOMING(시행 예정) / CURRENT(현재) / PAST(이전)
data class PolicyVersionResponse(
    val version: String,
    val effectiveDate: String,
    val status: String
)
