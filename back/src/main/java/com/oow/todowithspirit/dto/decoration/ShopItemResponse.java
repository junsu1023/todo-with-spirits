package com.oow.todowithspirit.dto.decoration;

import com.oow.todowithspirit.domain.decoration.Decoration;
import com.oow.todowithspirit.dto.common.AssetResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 상점 아이템 1개.
 */
@Getter
@AllArgsConstructor
public class ShopItemResponse {

    private final Long itemId;
    private final String code;
    private final String category; // CLOTHES | ACCESSORY | COLOR
    private final String name;
    private final long price;
    private final AssetResponse image;
    private final Boolean isOwned;

    public static ShopItemResponse of(Decoration item, boolean isOwned) {
        return new ShopItemResponse(item.getId(), item.getCode(), item.getCategory().name(),
                item.getDecorationName(), item.getPrice(),
                AssetResponse.of(item.getAssetKey(), item.getImageUrl(), item.getImageFileName()),
                isOwned);
    }
}
