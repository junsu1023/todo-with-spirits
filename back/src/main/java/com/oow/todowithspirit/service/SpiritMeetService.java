package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.currency.CurrencyReason;
import com.oow.todowithspirit.domain.spirit.*;
import com.oow.todowithspirit.domain.user.User;
import com.oow.todowithspirit.domain.user.UserRepository;
import com.oow.todowithspirit.dto.spirit.SpiritMeetResponse;
import com.oow.todowithspirit.dto.spirit.SpiritMeetSelectResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * "정령 만나기": 재화를 내고 후보 알(기본 3개, 남은 종류가 적으면 그 수만큼)을 받은 뒤, 그중 1개를 골라 만난다.
 * 알마다 들어 있는 정령은 서버가 미리 정해 저장하고, 고르기 전에는 알 모양만 알려준다.
 * 고르기 전에 다시 요청하면 재화를 더 받지 않고 같은 후보를 돌려준다 (다시 뽑기 방지).
 * 처음 만나기(가입 후 첫 정령 고르기)는 재화를 받지 않고, 마스터 데이터 순서대로 후보를 정하며 알 속 정령을 공개한다.
 * 가격·후보 수는 application.yml의 spirit.meet.* (환경변수 SPIRIT_MEET_COST, SPIRIT_MEET_CANDIDATE_COUNT)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SpiritMeetService {

    @Value("${spirit.meet.cost:100}")
    private long meetCost;

    @Value("${spirit.meet.candidate-count:3}")
    private int candidateCount;

    private final SpiritRepository spiritRepository;
    private final UserRepository userRepository;
    private final CurrencyService currencyService;
    private final SpiritSpeciesRepository spiritSpeciesRepository;
    private final SpiritMeetRepository spiritMeetRepository;
    private final SpiritEggOptionRepository spiritEggOptionRepository;
    private final SpiritService spiritService;

    /**
     * 후보 받기. 선택 대기 중인 만나기가 있으면 재화를 받지 않고 그 후보를 그대로 돌려준다.
     */
    @Transactional
    public SpiritMeetResponse draw(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        Optional<SpiritMeet> pending = spiritMeetRepository.findByUserIdAndStatus(userId, SpiritMeetStatus.PENDING);
        if (pending.isPresent()) {
            return toResponse(pending.get(), userId);
        }

        Set<Long> ownedSpeciesIds = spiritService.ownedSpiritsBySpecies(userId, user.getRepresentativeSpiritId()).keySet();
        List<Long> unmetSpeciesIds = new ArrayList<>(spiritSpeciesRepository.findAllByOrderBySortOrderAsc().stream()
                .filter(species -> !species.isBasic())
                .map(SpiritSpecies::getId)
                .filter(id -> !ownedSpeciesIds.contains(id))
                .toList());
        if (unmetSpeciesIds.isEmpty()) {
            throw new ApiException(ErrorCode.ALL_SPECIES_MET, "You have already met all the spirits");
        }

        List<Long> eggOptionIds = eggOptionIdsForCandidates();

        boolean isFirstMeet = !spiritMeetRepository.existsByUserId(userId);
        long cost = isFirstMeet ? 0 : meetCost;
        if (cost > 0) {
            currencyService.debit(userId, cost, CurrencyReason.SPIRIT_MEET);
        }

        // 알 속 정령: 만나지 않은 종류 중 서로 다르게. 처음 만나기는 마스터 데이터 순서, 이후는 무작위
        // 알 모양: 정령과 무관하게 무작위
        if (!isFirstMeet) {
            Collections.shuffle(unmetSpeciesIds);
        }
        Collections.shuffle(eggOptionIds);
        int count = Math.min(Math.max(candidateCount, 1), unmetSpeciesIds.size());
        List<SpiritMeetCandidate> candidates = new ArrayList<>();
        for (int slot = 0; slot < count; slot++) {
            candidates.add(new SpiritMeetCandidate(unmetSpeciesIds.get(slot), eggOptionIds.get(slot % eggOptionIds.size())));
        }

        SpiritMeet meet;
        try {
            meet = spiritMeetRepository.saveAndFlush(SpiritMeet.start(userId, cost, candidates));
        } catch (DataIntegrityViolationException e) {
            // 동시에 들어온 다른 요청이 먼저 후보를 만듦. 이 요청의 재화 차감은 함께 롤백된다
            throw new ApiException(ErrorCode.MEET_IN_PROGRESS, "Spirit meet is already in progress");
        }
        return toResponse(meet, userId);
    }

    /**
     * 선택 대기 중인 후보 조회 (앱을 껐다 켜서 선택 화면으로 돌아올 때). 없으면 null.
     */
    public SpiritMeetResponse getPending(Long userId) {
        return spiritMeetRepository.findByUserIdAndStatus(userId, SpiritMeetStatus.PENDING)
                .map(meet -> toResponse(meet, userId))
                .orElse(null);
    }

    /**
     * 후보 알 중 1개를 골라 그 안의 정령을 만난다. 새 정령은 대표(동행) 정령으로 지정된다.
     */
    @Transactional
    public SpiritMeetSelectResponse select(Long userId, Long meetId, int slot) {
        SpiritMeet meet = spiritMeetRepository.findByIdAndUserIdForUpdate(meetId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Spirit meet not found"));
        if (!meet.isPending()) {
            throw new ApiException(ErrorCode.ALREADY_COMPLETED, "Spirit has already been selected");
        }
        SpiritMeetCandidate picked = meet.candidateAt(slot);
        if (picked == null) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "slot", "Slot must be between 0 and " + (meet.getCandidates().size() - 1));
        }
        Long speciesId = picked.getSpeciesId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));
        if (spiritService.ownedSpiritsBySpecies(userId, user.getRepresentativeSpiritId()).containsKey(speciesId)) {
            throw new ApiException(ErrorCode.SPECIES_ALREADY_OWNED, "You already have this spirit");
        }
        SpiritSpecies species = spiritSpeciesRepository.findById(speciesId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Spirit species not found"));

        Spirit spirit = spiritRepository.save(new Spirit(user, species));
        spiritService.assignRandomTraits(spirit.getId());
        user.setRepresentativeSpiritId(spirit.getId());
        meet.complete(speciesId, spirit.getId());

        return SpiritMeetSelectResponse.of(spirit, species);
    }

    // 후보로 보여줄 알 모양: 튜토리얼 알을 뺀 활성 알 (없으면 활성 알 전체)
    private List<Long> eggOptionIdsForCandidates() {
        List<SpiritEggOption> eggs = spiritEggOptionRepository.findAllByIsActiveTrueAndIsTutorialFalse();
        if (eggs.isEmpty()) {
            eggs = spiritEggOptionRepository.findAllByIsActiveTrue();
        }
        if (eggs.isEmpty()) {
            throw new ApiException(ErrorCode.NOT_FOUND, "Spirit egg options not found");
        }
        return new ArrayList<>(eggs.stream().map(SpiritEggOption::getId).toList());
    }

    private SpiritMeetResponse toResponse(SpiritMeet meet, Long userId) {
        List<Long> eggOptionIds = meet.getCandidates().stream().map(SpiritMeetCandidate::getEggOptionId).toList();
        Map<Long, SpiritEggOption> eggOptionById = spiritEggOptionRepository.findAllById(eggOptionIds).stream()
                .collect(Collectors.toMap(SpiritEggOption::getId, Function.identity()));
        // 처음 만나기(무료)는 알 속 정령을 보여주고 고르게 한다
        Map<Long, SpiritSpecies> speciesById = meet.getCost() == 0
                ? spiritSpeciesRepository.findAllById(meet.getCandidates().stream().map(SpiritMeetCandidate::getSpeciesId).toList())
                        .stream()
                        .collect(Collectors.toMap(SpiritSpecies::getId, Function.identity()))
                : Map.of();
        return SpiritMeetResponse.of(meet, eggOptionById, speciesById, currencyService.getBalance(userId));
    }
}
