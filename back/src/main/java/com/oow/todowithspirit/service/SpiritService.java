package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.spirit.*;
import com.oow.todowithspirit.domain.user.User;
import com.oow.todowithspirit.domain.user.UserRepository;
import com.oow.todowithspirit.dto.spirit.RepresentativeSpiritResponse;
import com.oow.todowithspirit.dto.spirit.SpiritCollectionResponse;
import com.oow.todowithspirit.dto.spirit.UpdateRepresentativeSpiritRequest;
import com.oow.todowithspirit.dto.spirit.UpdateSpiritImportantRequest;
import com.oow.todowithspirit.dto.spirit.UpdateSpiritNameRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SpiritService {

    private static final int MIN_TRAITS = 2;
    private static final int MAX_TRAITS = 3;

    private final SpiritRepository spiritRepository;
    private final UserRepository userRepository; // 유저의 대표 정령 ID를 가져오기 위함
    private final SpiritTraitTagRepository spiritTraitTagRepository;
    private final SpiritSpeciesRepository spiritSpeciesRepository;
    private final WardrobeService wardrobeService; // 대표 정령 조회 시 착용 아이템

    /**
     * 정령도감 조회.
     * 전체 정령 종류를 정렬 순서대로 반환하고, 사용자가 보유한 종류는 그 정령의 호감도·중요 여부를 함께 담는다.
     */
    @Transactional(readOnly = true)
    public List<SpiritCollectionResponse> getSpiritCollection(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));
        Long repSpiritId = user.getRepresentativeSpiritId();

        Map<Long, Spirit> ownedBySpecies = ownedSpiritsBySpecies(userId, repSpiritId);

        return spiritSpeciesRepository.findAllByOrderBySortOrderAsc().stream()
                .filter(species -> !species.isBasic())
                .map(species -> {
                    Spirit spirit = ownedBySpecies.get(species.getId());
                    return spirit == null
                            ? SpiritCollectionResponse.notOwned(species)
                            : SpiritCollectionResponse.owned(species, spirit, repSpiritId);
                })
                .toList();
    }

    /**
     * 사용자가 보유한 정령을 종류별로 묶는다 (종류당 1마리).
     * 종류가 지정되지 않은 예전 정령은 기본 종류로 귀속시킨다.
     * 예전 데이터로 같은 종류의 정령이 여러 마리면 대표 정령 → 가장 먼저 만난 정령을 사용한다.
     */
    public Map<Long, Spirit> ownedSpiritsBySpecies(Long userId, Long representativeSpiritId) {
        List<Spirit> spirits = spiritRepository.findAllByUserIdOrderByIdDesc(userId);
        if (spirits.isEmpty()) {
            return Map.of();
        }

        Long defaultSpeciesId = spiritSpeciesRepository.findFirstByOrderBySortOrderAscIdAsc()
                .map(SpiritSpecies::getId)
                .orElse(null);

        Map<Long, Spirit> result = new HashMap<>();
        // id 내림차순이므로 뒤에 오는(먼저 만난) 정령이 덮어쓰고, 대표 정령은 마지막에 우선 적용
        for (Spirit spirit : spirits) {
            Long speciesId = resolveSpeciesId(spirit, defaultSpeciesId);
            if (speciesId != null) {
                result.put(speciesId, spirit);
            }
        }
        spirits.stream()
                .filter(spirit -> spirit.getId().equals(representativeSpiritId))
                .findFirst()
                .ifPresent(rep -> {
                    Long speciesId = resolveSpeciesId(rep, defaultSpeciesId);
                    if (speciesId != null) {
                        result.put(speciesId, rep);
                    }
                });
        return result;
    }

    private Long resolveSpeciesId(Spirit spirit, Long defaultSpeciesId) {
        return spirit.getSpeciesId() != null ? spirit.getSpeciesId() : defaultSpeciesId;
    }

    @Transactional(readOnly = true)
    public RepresentativeSpiritResponse getRepresentativeSpirit(Long userId) {
        // 1. 유저 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        Long repSpiritId = user.getRepresentativeSpiritId();

        // 2. 대표 정령이 설정되어 있지 않은 경우 예외 처리
        if (repSpiritId == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "Representative spirit is not set");
        }

        // 3. 대표 정령 상세 정보 조회 및 반환
        Spirit spirit = spiritRepository.findById(repSpiritId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Representative spirit not found"));

        // 종류가 지정되지 않은 예전 정령은 기본 종류의 모습으로 보여준다
        SpiritSpecies species = Optional.ofNullable(spirit.getSpeciesId())
                .flatMap(spiritSpeciesRepository::findById)
                .or(spiritSpeciesRepository::findFirstByOrderBySortOrderAscIdAsc)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Spirit species not found"));

        return RepresentativeSpiritResponse.from(spirit, species, traitsOf(spirit.getId()),
                wardrobeService.getEquippedItems(spirit.getId()));
    }

    @Transactional
    public void updateRepresentativeSpirit(Long userId, UpdateRepresentativeSpiritRequest request) {
        // 1. 변경하려는 정령 조회
        Spirit targetSpirit = spiritRepository.findById(request.getId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Spirit not found"));

        // 2. 소유권 검증: 이 정령이 현재 로그인한 유저의 정령이 맞는지 확인
        if (!targetSpirit.getUser().getId().equals(userId)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "You do not own this spirit");
        }

        // 3. 유저의 대표 정령 ID 업데이트
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        user.setRepresentativeSpiritId(targetSpirit.getId());
    }

    @Transactional
    public void updateSpiritName(Long userId, Long spiritId, UpdateSpiritNameRequest request) {
        Spirit spirit = spiritRepository.findById(spiritId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Spirit not found"));

        if (!spirit.getUser().getId().equals(userId)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "You do not own this spirit");
        }

        spirit.updateName(request.getSpiritName());
    }

    @Transactional
    public void updateSpiritImportant(Long userId, Long spiritId, UpdateSpiritImportantRequest request) {
        Spirit spirit = spiritRepository.findById(spiritId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Spirit not found"));

        if (!spirit.getUser().getId().equals(userId)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "You do not own this spirit");
        }

        spirit.updateImportant(request.getIsImportant());
    }

    /**
     * 대표 정령 조회.
     * 대표 정령이 없거나 지워졌으면 가장 먼저 만난 정령을 대표로 지정한다.
     * 가입 후 첫 정령을 아직 고르지 않아 정령이 하나도 없으면 비어 있다.
     */
    @Transactional
    public Optional<Spirit> findRepresentativeSpirit(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        if (user.getRepresentativeSpiritId() != null) {
            Optional<Spirit> representative = spiritRepository.findById(user.getRepresentativeSpiritId());
            if (representative.isPresent()) {
                return representative;
            }
        }

        return spiritRepository.findFirstByUserIdOrderByIdAsc(userId)
                .map(firstMet -> {
                    user.setRepresentativeSpiritId(firstMet.getId());
                    return firstMet;
                });
    }

    // 새로 만난 정령에 성격을 무작위로 2~3개 붙인다
    public void assignRandomTraits(Long spiritId) {
        List<SpiritTrait> pool = new ArrayList<>(List.of(SpiritTrait.values()));
        Collections.shuffle(pool);
        int count = ThreadLocalRandom.current().nextInt(MIN_TRAITS, MAX_TRAITS + 1);
        pool.stream()
                .limit(count)
                .forEach(trait -> spiritTraitTagRepository.save(new SpiritTraitTag(spiritId, trait)));
    }

    private List<SpiritTrait> traitsOf(Long spiritId) {
        return spiritTraitTagRepository.findAllBySpiritId(spiritId).stream()
                .map(SpiritTraitTag::getTrait)
                .toList();
    }
}