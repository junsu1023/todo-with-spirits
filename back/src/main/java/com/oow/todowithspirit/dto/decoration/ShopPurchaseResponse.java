package com.oow.todowithspirit.dto.decoration;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ShopPurchaseResponse {

    private final Long itemId;
    private final long balance; // 구매 후 남은 재화
}
