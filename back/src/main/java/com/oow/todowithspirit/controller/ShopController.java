package com.oow.todowithspirit.controller;

import com.oow.todowithspirit.common.response.ApiResponse;
import com.oow.todowithspirit.domain.decoration.DecorationCategory;
import com.oow.todowithspirit.dto.decoration.ShopItemResponse;
import com.oow.todowithspirit.dto.decoration.ShopPurchaseResponse;
import com.oow.todowithspirit.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 상점. 구매한 아이템은 옷장(/api/wardrobe)에서 착용한다.
 */
@RestController
@RequestMapping("/api/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    // 상점 목록. category(CLOTHES | ACCESSORY | COLOR)가 없으면 전체
    @GetMapping("/items")
    public ResponseEntity<ApiResponse<List<ShopItemResponse>>> getItems(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) DecorationCategory category) {
        return ResponseEntity.ok(ApiResponse.success(shopService.getItems(userId, category)));
    }

    @PostMapping("/items/{itemId}/purchase")
    public ResponseEntity<ApiResponse<ShopPurchaseResponse>> purchase(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long itemId) {
        long balance = shopService.purchase(userId, itemId);
        return ResponseEntity.ok(ApiResponse.success(new ShopPurchaseResponse(itemId, balance)));
    }
}
