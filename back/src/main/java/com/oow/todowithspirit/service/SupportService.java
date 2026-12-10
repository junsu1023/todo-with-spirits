package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.support.*;
import com.oow.todowithspirit.dto.support.*;
import com.oow.todowithspirit.dto.support.PolicyDetailResponse.PolicyVersionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * 고객 지원: 공지사항, 이용 안내, FAQ, 약관 및 정책 조회. 내용은 운영자가 SQL로 등록한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupportService {

    public static final int DEFAULT_NOTICE_SIZE = 20;
    public static final int MAX_NOTICE_SIZE = 50;
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    private final NoticeRepository noticeRepository;
    private final GuideRepository guideRepository;
    private final FaqRepository faqRepository;
    private final PolicyRepository policyRepository;

    // ---------------------------------------------------------------- 공지사항

    public NoticePageResponse getNotices(String cursor, Integer size) {
        int pageSize = size == null ? DEFAULT_NOTICE_SIZE : size;
        if (pageSize < 1 || pageSize > MAX_NOTICE_SIZE) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "size", "Size must be between 1 and 50");
        }
        LocalDateTime now = LocalDateTime.now(ZONE);
        PageRequest limit = PageRequest.of(0, pageSize + 1);

        List<Notice> rows;
        if (cursor == null) {
            rows = noticeRepository.findFirstPage(now, limit);
        } else {
            NoticeCursor after = NoticeCursor.decode(cursor);
            rows = after.pinned()
                    ? noticeRepository.findAfterPinned(now, after.publishedAt(), after.id(), limit)
                    : noticeRepository.findAfterUnpinned(now, after.publishedAt(), after.id(), limit);
        }

        boolean hasNext = rows.size() > pageSize;
        List<Notice> page = hasNext ? rows.subList(0, pageSize) : rows;
        String nextCursor = hasNext ? NoticeCursor.of(page.get(pageSize - 1)).encode() : null;
        return new NoticePageResponse(page.stream().map(NoticeSummaryResponse::from).toList(), nextCursor, hasNext);
    }

    public NoticeDetailResponse getNotice(Long noticeId) {
        return noticeRepository.findPublishedById(noticeId, LocalDateTime.now(ZONE))
                .map(NoticeDetailResponse::from)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Notice not found"));
    }

    // ---------------------------------------------------------------- 이용 안내

    public List<GuideSummaryResponse> getGuides() {
        return guideRepository.findAllByIsPublishedTrueOrderBySortOrderAscIdAsc().stream()
                .map(GuideSummaryResponse::from)
                .toList();
    }

    public GuideDetailResponse getGuide(Long guideId) {
        return guideRepository.findByIdAndIsPublishedTrue(guideId)
                .map(GuideDetailResponse::from)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Guide not found"));
    }

    // ---------------------------------------------------------------- FAQ

    public List<FaqResponse> getFaqs(String category) {
        List<Faq> faqs = (category == null || category.isBlank())
                ? faqRepository.findAllByIsPublishedTrueOrderBySortOrderAscIdAsc()
                : faqRepository.findAllByCategoryAndIsPublishedTrueOrderBySortOrderAscIdAsc(category.trim());
        return faqs.stream().map(FaqResponse::from).toList();
    }

    // ---------------------------------------------------------------- 약관 및 정책

    /**
     * 종류별 현재 시행 중인 버전 목록. 아직 시행 전 버전만 있는 종류는 빠진다.
     */
    public List<PolicySummaryResponse> getPolicies() {
        LocalDate today = LocalDate.now(ZONE);
        // 정렬: sort_order → type → 시행일 최신순. 종류별로 처음 만나는 시행 중 버전이 현재 버전
        Map<String, Policy> current = new LinkedHashMap<>();
        for (Policy policy : policyRepository.findAllByOrderBySortOrderAscTypeAscEffectiveDateDescIdDesc()) {
            if (!policy.getEffectiveDate().isAfter(today)) {
                current.putIfAbsent(policy.getType(), policy);
            }
        }
        return current.values().stream().map(PolicySummaryResponse::from).toList();
    }

    /**
     * 약관 본문. version이 없으면 현재 시행 중인 버전, 있으면 해당 버전(이전·시행 예정 버전 포함).
     */
    public PolicyDetailResponse getPolicy(String type, String version) {
        LocalDate today = LocalDate.now(ZONE);
        List<Policy> versions = policyRepository.findAllByTypeOrderByEffectiveDateDescIdDesc(type);
        Optional<Policy> currentPolicy = versions.stream()
                .filter(policy -> !policy.getEffectiveDate().isAfter(today))
                .findFirst();

        Policy target = (version == null || version.isBlank())
                ? currentPolicy.orElse(null)
                : versions.stream().filter(policy -> policy.getVersion().equals(version.trim())).findFirst().orElse(null);
        if (target == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "Policy not found");
        }

        Long currentId = currentPolicy.map(Policy::getId).orElse(null);
        List<PolicyVersionResponse> history = versions.stream()
                .map(policy -> new PolicyVersionResponse(policy.getVersion(), policy.getEffectiveDate(),
                        policy.getId().equals(currentId) ? "CURRENT"
                                : policy.getEffectiveDate().isAfter(today) ? "UPCOMING" : "PAST"))
                .toList();
        return PolicyDetailResponse.of(target, target.getId().equals(currentId), history);
    }

    /**
     * 공지 목록 커서: (고정 여부, 게시 시각, id). 클라이언트에게는 의미 없는 문자열(Base64).
     */
    record NoticeCursor(boolean pinned, LocalDateTime publishedAt, long id) {

        static NoticeCursor of(Notice notice) {
            return new NoticeCursor(notice.isPinned(), notice.getPublishedAt(), notice.getId());
        }

        String encode() {
            String raw = (pinned ? "P" : "N") + "|" + publishedAt + "|" + id;
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        }

        static NoticeCursor decode(String cursor) {
            try {
                String[] parts = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8).split("\\|");
                if (parts.length != 3 || !(parts[0].equals("P") || parts[0].equals("N"))) {
                    throw new IllegalArgumentException();
                }
                return new NoticeCursor(parts[0].equals("P"), LocalDateTime.parse(parts[1]), Long.parseLong(parts[2]));
            } catch (RuntimeException e) {
                throw new ApiException(ErrorCode.INVALID_PARAMETER, "cursor", "Invalid cursor");
            }
        }
    }
}
