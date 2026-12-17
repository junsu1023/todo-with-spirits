package com.oow.todowithspirit.dto.spirit;

import com.oow.todowithspirit.domain.spirit.Spirit;
import com.oow.todowithspirit.domain.spirit.SpiritSpecies;
import com.oow.todowithspirit.dto.common.AssetResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 고른 후보로 새로 만난 정령. 대표(동행) 정령으로 지정된다.
 */
@Getter
@AllArgsConstructor
public class SpiritMeetSelectResponse {

    private final Long spiritId;
    private final String spiritName;
    private final Long speciesId;
    private final String speciesName;
    private final AssetResponse image; // 정령 만나기 화면용(잘린) 이미지. 없으면 기본 이미지

    public static SpiritMeetSelectResponse of(Spirit spirit, SpiritSpecies species) {
        return new SpiritMeetSelectResponse(spirit.getId(), spirit.getSpiritName(), species.getId(),
                species.getSpeciesName(), SpiritImages.meet(species));
    }
}
