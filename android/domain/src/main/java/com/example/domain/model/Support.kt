package com.example.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

data class NoticePage(
    val items: List<NoticeSummary>,
    val nextCursor: String?,
    val hasNext: Boolean
)

data class NoticeSummary(
    val noticeId: Long,
    val title: String,
    val isPinned: Boolean,
    val publishedAt: LocalDateTime
)

// content는 마크다운이다.
data class Notice(
    val noticeId: Long,
    val title: String,
    val content: String,
    val isPinned: Boolean,
    val publishedAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class GuideSummary(
    val guideId: Long,
    val title: String
)

data class Guide(
    val guideId: Long,
    val title: String,
    val content: String,
    val updatedAt: LocalDateTime
)

// category는 서버 enum이 정해지지 않아 문자열로 둔다. (예: "계정")
data class Faq(
    val faqId: Long,
    val category: String,
    val question: String,
    val answer: String
)

// type은 서버 enum이 정해지지 않아 문자열로 둔다. (예: "TERMS_OF_SERVICE")
data class PolicySummary(
    val type: String,
    val title: String,
    val version: String,
    val effectiveDate: LocalDate
)

data class Policy(
    val type: String,
    val title: String,
    val version: String,
    val effectiveDate: LocalDate,
    val isCurrent: Boolean,
    val content: String,
    val versions: List<PolicyVersion> // 같은 종류의 전체 버전, 시행일 최신순
)

data class PolicyVersion(
    val version: String,
    val effectiveDate: LocalDate,
    val status: PolicyVersionStatus
)

enum class PolicyVersionStatus { UPCOMING, CURRENT, PAST }
