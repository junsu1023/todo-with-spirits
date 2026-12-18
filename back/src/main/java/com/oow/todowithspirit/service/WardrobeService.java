package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.decoration.*;
import com.oow.todowithspirit.domain.spirit.Spirit;
import com.oow.todowithspirit.domain.spirit.SpiritRepository;
import com.oow.todowithspirit.domain.spirit.SpiritSpecies;
import com.oow.todowithspirit.domain.spirit.SpiritSpeciesRepository;
import com.oow.todowithspirit.domain.user.User;
import com.oow.todowithspirit.domain.user.UserRepository;
import com.oow.todowithspirit.dto.common.AssetResponse;
import com.oow.todowithspirit.dto.decoration.EquippedItemsResponse;
import com.oow.todowithspirit.dto.decoration.WardrobeEquipment;
import com.oow.todowithspirit.dto.decoration.WardrobeItemResponse;
import com.oow.todowithspirit.dto.decoration.WardrobeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 옷장: 보유한 옷·소품·색상 아이템을 정령별로 착용한다 (분류마다 1개).
 * 아이템 보유(구매)는 계정 단위라 한 번 사면 모든 정령이 착용할 수 있다. 구매는 상점(ShopService)에서 한다.
 * 화면에서 고르는 동안은 클라이언트가 미리보기만 하고, 저장(✓)할 때 착용 상태 전체를 한 번에 보낸다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WardrobeService {

    private final UserRepository userRepository;
    private final SpiritRepository spiritRepository;
    private final SpiritSpeciesRepository spiritSpeciesRepository;
    private final DecorationRepository decorationRepository;
    private final UserDecorationRepository userDecorationRepository;
    private final SpiritEquipmentRepository spiritEquipmentRepository;

    /**
     * 옷장 조회. spiritId가 없으면 대표 정령 기준.
     */
    public WardrobeResponse getWardrobe(Long userId, Long spiritId) {
        Spirit spirit = spiritId != null ? ownedSpirit(userId, spiritId) : representativeSpirit(userId);
        return toResponse(userId, spirit);
    }

    /**
     * 착용 상태 저장 (✓ 버튼). 세 분류의 착용 상태를 통째로 바꾼다. null인 분류는 착용 해제.
     */
    @Transactional
    public WardrobeResponse saveEquipment(Long userId, Long spiritId, WardrobeEquipment request) {
        Spirit spirit = ownedSpirit(userId, spiritId);

        Map<DecorationCategory, Long> requested = new EnumMap<>(DecorationCategory.class);
        requested.put(DecorationCategory.CLOTHES, request.getClothesId());
        requested.put(DecorationCategory.ACCESSORY, request.getAccessoryId());
        requested.put(DecorationCategory.COLOR, request.getColorId());

        Set<Long> ownedIds = userDecorationRepository.findAllByUserId(userId).stream()
                .map(UserDecoration::getDecorationId)
                .collect(Collectors.toSet());

        List<SpiritEquipment> equipments = new ArrayList<>();
        for (Map.Entry<DecorationCategory, Long> entry : requested.entrySet()) {
            Long decorationId = entry.getValue();
            if (decorationId == null) {
                continue;
            }
            String field = fieldName(entry.getKey());
            Decoration decoration = decorationRepository.findById(decorationId)
                    .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, field, "Item not found"));
            if (decoration.getCategory() != entry.getKey()) {
                throw new ApiException(ErrorCode.INVALID_PARAMETER, field,
                        "Item is not " + entry.getKey().name() + " (actual: " + decoration.getCategory().name() + ")");
            }
            if (!ownedIds.contains(decorationId)) {
                throw new ApiException(ErrorCode.NOT_FOUND, field, "You do not own this item");
            }
            equipments.add(new SpiritEquipment(spirit.getId(), entry.getKey(), decorationId));
        }

        spiritEquipmentRepository.deleteAllBySpiritId(spirit.getId());
        spiritEquipmentRepository.saveAll(equipments);
        spiritEquipmentRepository.flush();

        return toResponse(userId, spirit);
    }

    /**
     * 즐겨찾기(★) 설정·해제. 보유한 아이템만 가능.
     */
    @Transactional
    public void changeFavorite(Long userId, Long itemId, boolean isFavorite) {
        UserDecoration owned = userDecorationRepository.findByUserIdAndDecorationId(userId, itemId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "You do not own this item"));
        owned.changeFavorite(isFavorite);
    }

    /**
     * 정령이 착용한 아이템 (대표 정령 조회 등 다른 화면에서 정령을 그릴 때 사용).
     */
    public EquippedItemsResponse getEquippedItems(Long spiritId) {
        Map<DecorationCategory, Long> equipped = spiritEquipmentRepository.findAllBySpiritId(spiritId).stream()
                .collect(Collectors.toMap(SpiritEquipment::getCategory, SpiritEquipment::getDecorationId));
        Map<Long, Decoration> items = decorationRepository.findAllById(equipped.values()).stream()
                .collect(Collectors.toMap(Decoration::getId, Function.identity()));
        Function<DecorationCategory, EquippedItemsResponse.Item> itemOf = category ->
                Optional.ofNullable(equipped.get(category)).map(items::get).map(EquippedItemsResponse.Item::from).orElse(null);
        return new EquippedItemsResponse(itemOf.apply(DecorationCategory.CLOTHES),
                itemOf.apply(DecorationCategory.ACCESSORY),
                itemOf.apply(DecorationCategory.COLOR));
    }

    private WardrobeResponse toResponse(Long userId, Spirit spirit) {
        Map<DecorationCategory, Long> equipped = spiritEquipmentRepository.findAllBySpiritId(spirit.getId()).stream()
                .collect(Collectors.toMap(SpiritEquipment::getCategory, SpiritEquipment::getDecorationId));
        Set<Long> equippedIds = new HashSet<>(equipped.values());

        Map<Long, UserDecoration> owned = userDecorationRepository.findAllByUserId(userId).stream()
                .collect(Collectors.toMap(UserDecoration::getDecorationId, Function.identity()));
        List<WardrobeItemResponse> items = decorationRepository.findAllById(owned.keySet()).stream()
                .sorted(Comparator.comparing(Decoration::getCategory)
                        .thenComparingInt(Decoration::getSortOrder)
                        .thenComparing(Decoration::getId))
                .map(decoration -> WardrobeItemResponse.of(decoration,
                        owned.get(decoration.getId()).isFavorite(),
                        equippedIds.contains(decoration.getId())))
                .toList();

        return new WardrobeResponse(spirit.getId(), spirit.getSpiritName(), speciesImage(spirit),
                new WardrobeEquipment(equipped.get(DecorationCategory.CLOTHES),
                        equipped.get(DecorationCategory.ACCESSORY),
                        equipped.get(DecorationCategory.COLOR)),
                items);
    }

    // 종류가 지정되지 않은 예전 정령은 기본 종류(정렬 순서가 가장 앞)의 모습
    private AssetResponse speciesImage(Spirit spirit) {
        SpiritSpecies species = Optional.ofNullable(spirit.getSpeciesId())
                .flatMap(spiritSpeciesRepository::findById)
                .or(spiritSpeciesRepository::findFirstByOrderBySortOrderAscIdAsc)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Spirit species not found"));
        return AssetResponse.of(species.getAssetKey(), species.getImageUrl(), species.getImageFileName());
    }

    private Spirit representativeSpirit(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));
        if (user.getRepresentativeSpiritId() == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "Representative spirit is not set");
        }
        return ownedSpirit(userId, user.getRepresentativeSpiritId());
    }

    // 다른 사용자의 정령도 존재 여부를 드러내지 않도록 같은 404
    private Spirit ownedSpirit(Long userId, Long spiritId) {
        return spiritRepository.findById(spiritId)
                .filter(spirit -> spirit.getUser().getId().equals(userId))
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Spirit not found"));
    }

    private static String fieldName(DecorationCategory category) {
        return switch (category) {
            case CLOTHES -> "clothesId";
            case ACCESSORY -> "accessoryId";
            case COLOR -> "colorId";
        };
    }
}
