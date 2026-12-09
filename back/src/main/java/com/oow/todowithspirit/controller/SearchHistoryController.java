package com.oow.todowithspirit.controller;

import com.oow.todowithspirit.common.response.ApiResponse;
import com.oow.todowithspirit.dto.search.SearchHistoryResponse;
import com.oow.todowithspirit.service.SearchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 최근 검색어. 저장은 일정 검색(GET /api/task/search) 첫 페이지 요청 시 서버가 자동으로 한다.
 */
@RestController
@RequestMapping("/api/task/search/histories")
@RequiredArgsConstructor
public class SearchHistoryController {

    private final SearchHistoryService searchHistoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SearchHistoryResponse>>> getHistories(
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(ApiResponse.success(searchHistoryService.getHistories(userId)));
    }

    // 1개 / 여러 개 / 전체 삭제 공통: DELETE /api/task/search/histories?historyIds=1,2,3
    @DeleteMapping
    public ResponseEntity<ApiResponse<List<SearchHistoryResponse>>> deleteHistories(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) List<Long> historyIds) {
        return ResponseEntity.ok(ApiResponse.success(searchHistoryService.deleteHistories(userId, historyIds)));
    }
}
