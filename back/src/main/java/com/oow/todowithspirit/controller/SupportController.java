package com.oow.todowithspirit.controller;

import com.oow.todowithspirit.common.response.ApiResponse;
import com.oow.todowithspirit.dto.support.*;
import com.oow.todowithspirit.service.SupportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 고객 지원 (설정 > 고객 지원). 로그인 없이 조회 가능 (약관은 회원가입 전에도 봐야 함).
 */
@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
public class SupportController {

    private final SupportService supportService;

    @GetMapping("/notices")
    public ResponseEntity<ApiResponse<NoticePageResponse>> getNotices(
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(ApiResponse.success(supportService.getNotices(cursor, size)));
    }

    @GetMapping("/notices/{noticeId}")
    public ResponseEntity<ApiResponse<NoticeDetailResponse>> getNotice(@PathVariable Long noticeId) {
        return ResponseEntity.ok(ApiResponse.success(supportService.getNotice(noticeId)));
    }

    @GetMapping("/guides")
    public ResponseEntity<ApiResponse<List<GuideSummaryResponse>>> getGuides() {
        return ResponseEntity.ok(ApiResponse.success(supportService.getGuides()));
    }

    @GetMapping("/guides/{guideId}")
    public ResponseEntity<ApiResponse<GuideDetailResponse>> getGuide(@PathVariable Long guideId) {
        return ResponseEntity.ok(ApiResponse.success(supportService.getGuide(guideId)));
    }

    @GetMapping("/faqs")
    public ResponseEntity<ApiResponse<List<FaqResponse>>> getFaqs(
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(ApiResponse.success(supportService.getFaqs(category)));
    }

    @GetMapping("/policies")
    public ResponseEntity<ApiResponse<List<PolicySummaryResponse>>> getPolicies() {
        return ResponseEntity.ok(ApiResponse.success(supportService.getPolicies()));
    }

    @GetMapping("/policies/{type}")
    public ResponseEntity<ApiResponse<PolicyDetailResponse>> getPolicy(
            @PathVariable String type,
            @RequestParam(required = false) String version) {
        return ResponseEntity.ok(ApiResponse.success(supportService.getPolicy(type, version)));
    }
}
