package com.oow.todowithspirit.dto.decoration;

import com.oow.todowithspirit.domain.decoration.Decoration;
import com.oow.todowithspirit.dto.common.AssetResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 옷장에 보이는 보유 아이템 1개.
 */
@Getter
@AllArgsConstructor
public class WardrobeItemResponse {

    private final Long itemId;
    private final String category; // CLOTHES | ACCESSORY | COLOR
    private final String name;
    private final AssetResponse image;
    private final Boolean isFavorite;
    private final Boolean isEquipped; // 이 정령이 착용 중인지

    public static WardrobeItemResponse of(Decoration decoration, boolean isFavorite, boolean isEquipped) {
        return new WardrobeItemResponse(decoration.getId(), decoration.getCategory().name(),
                decoration.getDecorationName(),
                AssetResponse.of(decoration.getAssetKey(), decoration.getImageUrl(), decoration.getImageFileName()),
                isFavorite, isEquipped);
    }
}
