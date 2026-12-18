package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.currency.CurrencyReason;
import com.oow.todowithspirit.domain.decoration.*;
import com.oow.todowithspirit.dto.decoration.ShopItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 상점: 옷장 아이템(옷·소품·색상)을 재화로 구매한다. 구매한 아이템은 계정에 보유되어 모든 정령이 착용할 수 있다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopService {

    private final DecorationRepository decorationRepository;
    private final UserDecorationRepository userDecorationRepository;
    private final CurrencyService currencyService;

    /**
     * 상점 목록. category가 없으면 전체.
     */
    public List<ShopItemResponse> getItems(Long userId, DecorationCategory category) {
        Set<Long> ownedIds = userDecorationRepository.findAllByUserId(userId).stream()
                .map(UserDecoration::getDecorationId)
                .collect(Collectors.toSet());

        List<Decoration> items = category == null
                ? decorationRepository.findAllByOrderByCategoryAscSortOrderAscIdAsc()
                : decorationRepository.findAllByCategoryOrderBySortOrderAscIdAsc(category);
        return items.stream()
                .map(item -> ShopItemResponse.of(item, ownedIds.contains(item.getId())))
                .toList();
    }

    /**
     * 아이템 구매.
     * @return 구매 후 잔액
     */
    @Transactional
    public long purchase(Long userId, Long itemId) {
        Decoration item = decorationRepository.findById(itemId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Item not found"));
        if (userDecorationRepository.existsByUserIdAndDecorationId(userId, itemId)) {
            throw new ApiException(ErrorCode.ALREADY_COMPLETED, "Already purchased");
        }

        currencyService.debit(userId, item.getPrice(), CurrencyReason.DECORATION_PURCHASE);
        userDecorationRepository.save(new UserDecoration(userId, itemId));

        return currencyService.getBalance(userId);
    }
}
