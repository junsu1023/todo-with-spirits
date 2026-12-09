package com.oow.todowithspirit.dto.search;

import com.oow.todowithspirit.domain.search.SearchHistory;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class SearchHistoryResponse {

    private final Long historyId;
    private final String keyword;
    private final LocalDateTime searchedAt;

    public static SearchHistoryResponse from(SearchHistory history) {
        return new SearchHistoryResponse(history.getId(), history.getKeyword(), history.getSearchedAt());
    }
}
