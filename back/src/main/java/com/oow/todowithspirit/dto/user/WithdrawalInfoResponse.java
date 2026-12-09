package com.oow.todowithspirit.dto.user;

import com.oow.todowithspirit.domain.spirit.Spirit;
import com.oow.todowithspirit.domain.spirit.SpiritSpecies;
import com.oow.todowithspirit.domain.user.User;
import com.oow.todowithspirit.dto.common.AssetResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 회원탈퇴 화면 정보: "{nickname}님, 벌써 헤어지기엔 너무 아쉬워요..." + 대표 정령의 슬픈 표정 이미지.
 * 안드로이드·데스크톱(Unity)은 image.key, 웹은 image.url을 사용한다.
 */
@Getter
@AllArgsConstructor
public class WithdrawalInfoResponse {

    private final String nickname;
    private final Long spiritId;      // 정령이 하나도 없으면 null
    private final String spiritName;  // 정령이 하나도 없으면 null
    private final AssetResponse image;

    public static WithdrawalInfoResponse of(User user, Spirit spirit, SpiritSpecies species) {
        return new WithdrawalInfoResponse(
                user.getNickname(),
                spirit != null ? spirit.getId() : null,
                spirit != null ? spirit.getSpiritName() : null,
                AssetResponse.of(species.getSadAssetKey(), species.getSadImageUrl(), species.getSadImageFileName()));
    }
}
