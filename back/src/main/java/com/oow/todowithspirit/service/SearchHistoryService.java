package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.search.SearchHistoryRepository;
import com.oow.todowithspirit.dto.search.SearchHistoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SearchHistoryService {

    public static final int MAX_HISTORIES = 10;
    // 한 번에 삭제할 수 있는 id 수 (저장 개수보다 넉넉하게: 다른 기기에서 이미 지워진 id가 섞여도 되도록)
    public static final int MAX_DELETE_IDS = 50;

    private final SearchHistoryRepository searchHistoryRepository;

    @Transactional(readOnly = true)
    public List<SearchHistoryResponse> getHistories(Long userId) {
        return searchHistoryRepository.findAllByUserIdOrderBySearchedAtDescIdDesc(userId).stream()
                .map(SearchHistoryResponse::from)
                .toList();
    }

    /**
     * 검색어 기록. 일정 검색 첫 페이지 요청 시 호출된다.
     * 같은 검색어면 검색 시각만 갱신해 맨 앞으로 올리고, 최근 10개만 남긴다.
     */
    @Transactional
    public void record(Long userId, String keyword) {
        searchHistoryRepository.upsert(userId, keyword.trim());
        searchHistoryRepository.deleteOlderThanLatest(userId, MAX_HISTORIES);
    }

    /**
     * 검색어 삭제 (1개, 여러 개, 전체 모두 이 메서드로). 남은 목록을 돌려준다.
     * 이미 지워졌거나 본인 것이 아닌 id는 무시한다 (다른 기기에서 먼저 지운 경우에도 실패하지 않도록).
     */
    @Transactional
    public List<SearchHistoryResponse> deleteHistories(Long userId, List<Long> historyIds) {
        if (historyIds == null || historyIds.isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "historyIds", "historyIds is required");
        }
        if (historyIds.size() > MAX_DELETE_IDS) {
            throw new ApiException(ErrorCode.INVALID_PARAMETER, "historyIds", "historyIds must be 50 or fewer");
        }
        List<Long> ids = historyIds.stream().filter(Objects::nonNull).distinct().toList();
        if (!ids.isEmpty()) {
            searchHistoryRepository.deleteAllByUserIdAndIdIn(userId, ids);
        }
        return getHistories(userId);
    }
}
