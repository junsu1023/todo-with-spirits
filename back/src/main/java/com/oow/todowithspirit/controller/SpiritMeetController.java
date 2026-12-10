package com.oow.todowithspirit.controller;

import com.oow.todowithspirit.common.response.ApiResponse;
import com.oow.todowithspirit.dto.spirit.SpiritMeetResponse;
import com.oow.todowithspirit.dto.spirit.SpiritMeetSelectRequest;
import com.oow.todowithspirit.dto.spirit.SpiritMeetSelectResponse;
import com.oow.todowithspirit.service.SpiritMeetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/spirits/meet")
@RequiredArgsConstructor
public class SpiritMeetController {

    private final SpiritMeetService spiritMeetService;

    // 후보 받기 (재화 차감). 선택 대기 중이면 차감 없이 같은 후보 반환
    @PostMapping
    public ResponseEntity<ApiResponse<SpiritMeetResponse>> draw(
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(ApiResponse.success(spiritMeetService.draw(userId)));
    }

    // 선택 대기 중인 후보 조회. 없으면 detail = null
    @GetMapping
    public ResponseEntity<ApiResponse<SpiritMeetResponse>> getPending(
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(ApiResponse.success(spiritMeetService.getPending(userId)));
    }

    // 후보 알 중 1개 선택 → 알 속 정령 생성 + 대표 정령 지정
    @PostMapping("/{meetId}/select")
    public ResponseEntity<ApiResponse<SpiritMeetSelectResponse>> select(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long meetId,
            @Valid @RequestBody SpiritMeetSelectRequest request) {
        return ResponseEntity.ok(ApiResponse.success(spiritMeetService.select(userId, meetId, request.getSlot())));
    }
}
