package com.oow.todowithspirit.dto.spirit;

import com.oow.todowithspirit.domain.spirit.SpiritSpecies;
import com.oow.todowithspirit.dto.common.AssetResponse;

/**
 * 정령 종류 이미지를 응답 형식(key/url/fileName)으로 바꾼다.
 */
final class SpiritImages {

    private SpiritImages() {
    }

    // 정령 만나기 화면(후보 받기·후보 조회·선택 결과)용. 잘린 이미지가 없으면 기본 이미지
    static AssetResponse meet(SpiritSpecies species) {
        return species.hasMeetImage()
                ? AssetResponse.of(species.getMeetAssetKey(), species.getMeetImageUrl(), species.getMeetImageFileName())
                : AssetResponse.of(species.getAssetKey(), species.getImageUrl(), species.getImageFileName());
    }
}
