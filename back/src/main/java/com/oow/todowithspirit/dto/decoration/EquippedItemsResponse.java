package com.oow.todowithspirit.dto.decoration;

import com.oow.todowithspirit.domain.decoration.Decoration;
import com.oow.todowithspirit.dto.common.AssetResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 정령이 착용한 아이템. 분류마다 1개이며 착용하지 않았으면 null.
 * 클라이언트는 정령 기본 모습 위에 이 아이템들을 그린다.
 */
@Getter
@AllArgsConstructor
public class EquippedItemsResponse {

    private final Item clothes;
    private final Item accessory;
    private final Item color;

    @Getter
    @AllArgsConstructor
    public static class Item {
        private final Long itemId;
        private final String name;
        private final AssetResponse image;

        public static Item from(Decoration item) {
            return new Item(item.getId(), item.getDecorationName(),
                    AssetResponse.of(item.getAssetKey(), item.getImageUrl(), item.getImageFileName()));
        }
    }
}
