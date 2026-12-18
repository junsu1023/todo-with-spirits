package com.oow.todowithspirit.controller;

import com.oow.todowithspirit.common.response.ApiResponse;
import com.oow.todowithspirit.dto.decoration.WardrobeEquipment;
import com.oow.todowithspirit.dto.decoration.WardrobeFavoriteRequest;
import com.oow.todowithspirit.dto.decoration.WardrobeResponse;
import com.oow.todowithspirit.service.WardrobeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 옷장. 아이템 구매는 상점(/api/shop)에서 한다.
 */
@RestController
@RequestMapping("/api/wardrobe")
@RequiredArgsConstructor
public class WardrobeController {

    private final WardrobeService wardrobeService;

    // 대표 정령의 옷장
    @GetMapping
    public ResponseEntity<ApiResponse<WardrobeResponse>> getRepresentativeWardrobe(
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(ApiResponse.success(wardrobeService.getWardrobe(userId, null)));
    }

    @GetMapping("/{spiritId}")
    public ResponseEntity<ApiResponse<WardrobeResponse>> getWardrobe(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long spiritId) {
        return ResponseEntity.ok(ApiResponse.success(wardrobeService.getWardrobe(userId, spiritId)));
    }

    // 착용 상태 저장 (✓). 세 분류를 모두 보내고, null은 착용 해제
    @PutMapping("/{spiritId}")
    public ResponseEntity<ApiResponse<WardrobeResponse>> saveEquipment(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long spiritId,
            @RequestBody WardrobeEquipment request) {
        return ResponseEntity.ok(ApiResponse.success(wardrobeService.saveEquipment(userId, spiritId, request)));
    }

    // 즐겨찾기(★) 설정·해제
    @PutMapping("/items/{itemId}/favorite")
    public ResponseEntity<ApiResponse<Void>> changeFavorite(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long itemId,
            @Valid @RequestBody WardrobeFavoriteRequest request) {
        wardrobeService.changeFavorite(userId, itemId, request.getIsFavorite());
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
