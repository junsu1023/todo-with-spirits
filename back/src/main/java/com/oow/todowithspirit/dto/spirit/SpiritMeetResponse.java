package com.oow.todowithspirit.dto.spirit;

import com.oow.todowithspirit.domain.spirit.SpiritEggOption;
import com.oow.todowithspirit.domain.spirit.SpiritMeet;
import com.oow.todowithspirit.domain.spirit.SpiritSpecies;
import com.oow.todowithspirit.dto.common.AssetResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 정령 만나기 후보(알). 알 속 정령 정보는 담지 않는다 (선택 후 공개).
 * 단, 처음 만나기(가입 후 첫 정령 고르기)는 species에 알 속 정령을 담아 보여준다. 그 외에는 species가 null.
 * 이 중 1개를 골라 POST /api/spirits/meet/{meetId}/select로 slot을 보낸다.
 */
@Getter
@AllArgsConstructor
public class SpiritMeetResponse {

    private final Long meetId;
    private final List<Candidate> candidates;
    private final long balance; // 후보를 받은 뒤 남은 재화

    public static SpiritMeetResponse of(SpiritMeet meet, Map<Long, SpiritEggOption> eggOptionById,
                                        Map<Long, SpiritSpecies> revealedSpeciesById, long balance) {
        List<Candidate> candidates = new ArrayList<>();
        for (int slot = 0; slot < meet.getCandidates().size(); slot++) {
            SpiritEggOption egg = eggOptionById.get(meet.getCandidates().get(slot).getEggOptionId());
            SpiritSpecies species = revealedSpeciesById.get(meet.getCandidates().get(slot).getSpeciesId());
            candidates.add(new Candidate(slot, egg.getEggName(),
                    AssetResponse.of(egg.getAssetKey(), egg.getImageUrl(), egg.getImageFileName()),
                    species == null ? null : Species.from(species)));
        }
        return new SpiritMeetResponse(meet.getId(), candidates, balance);
    }

    @Getter
    @AllArgsConstructor
    public static class Candidate {
        private final int slot;          // 후보 위치 (0부터). 선택 요청에 사용
        private final String eggName;    // 알 이름 (모양 이름, 알 속 정령과 무관)
        private final AssetResponse image; // 알 모양
        private final Species species;     // 알 속 정령. 처음 만나기에만 담고 그 외에는 null
    }

    @Getter
    @AllArgsConstructor
    public static class Species {
        private final Long speciesId;
        private final String speciesName;
        private final AssetResponse image;

        static Species from(SpiritSpecies species) {
            return new Species(species.getId(), species.getSpeciesName(),
                    AssetResponse.of(species.getAssetKey(), species.getImageUrl(), species.getImageFileName()));
        }
    }
}
