package com.oow.todowithspirit.domain.spirit;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 정령 만나기 후보 알 1개. 알 속 정령(speciesId)은 선택 전까지 클라이언트에 알려주지 않는다.
 * 알 모양(eggOptionId)은 정령과 무관하게 무작위라 모양으로 정령을 추측할 수 없다.
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class SpiritMeetCandidate {

    @Column(name = "species_id", nullable = false)
    private Long speciesId;

    @Column(name = "egg_option_id", nullable = false)
    private Long eggOptionId;
}
