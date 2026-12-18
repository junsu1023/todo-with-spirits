package com.oow.todowithspirit.dto.decoration;

import com.oow.todowithspirit.dto.common.AssetResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 옷장 화면: 정령 정보 + 저장된 착용 상태 + 보유한 옷장 아이템 목록.
 */
@Getter
@AllArgsConstructor
public class WardrobeResponse {

    private final Long spiritId;
    private final String spiritName;
    private final AssetResponse spiritImage;       // 정령 기본 모습 (착용 아이템은 클라이언트가 위에 그림)
    private final WardrobeEquipment equipped;      // 저장된 착용 상태
    private final List<WardrobeItemResponse> items; // 보유한 옷장 아이템 (분류 → 표시 순서)
}
