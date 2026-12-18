package com.oow.todowithspirit.dto.decoration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 정령의 착용 상태. 저장 요청 body와 조회 응답의 equipped가 같은 형식이다.
 * 각 값은 착용한 아이템 ID이고, null이면 그 분류는 착용하지 않음(⊘).
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class WardrobeEquipment {

    private Long clothesId;
    private Long accessoryId;
    private Long colorId;
}
