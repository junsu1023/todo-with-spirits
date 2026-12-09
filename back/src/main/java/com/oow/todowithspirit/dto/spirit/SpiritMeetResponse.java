package com.oow.todowithspirit.dto.spirit;

import com.oow.todowithspirit.domain.spirit.SpiritEggOption;
import com.oow.todowithspirit.domain.spirit.SpiritMeet;
import com.oow.todowithspirit.dto.common.AssetResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 정령 만나기 후보(알). 알 속 정령 정보는 담지 않는다 (선택 후 공개).
 * 이 중 1개를 골라 POST /api/spirits/meet/{meetId}/select로 slot을 보낸다.
 */
@Getter
@AllArgsConstructor
public class SpiritMeetResponse {

    private final Long meetId;
    private final List<Candidate> candidates;
    private final long balance; // 후보를 받은 뒤 남은 재화

    public static SpiritMeetResponse of(SpiritMeet meet, Map<Long, SpiritEggOption> eggOptionById, long balance) {
        List<Candidate> candidates = new ArrayList<>();
        for (int slot = 0; slot < meet.getCandidates().size(); slot++) {
            SpiritEggOption egg = eggOptionById.get(meet.getCandidates().get(slot).getEggOptionId());
            candidates.add(new Candidate(slot, egg.getEggName(),
                    AssetResponse.of(egg.getAssetKey(), egg.getImageUrl(), egg.getImageFileName())));
        }
        return new SpiritMeetResponse(meet.getId(), candidates, balance);
    }

    @Getter
    @AllArgsConstructor
    public static class Candidate {
        private final int slot;          // 후보 위치 (0부터). 선택 요청에 사용
        private final String eggName;    // 알 이름 (모양 이름, 알 속 정령과 무관)
        private final AssetResponse image; // 알 모양
    }
}
