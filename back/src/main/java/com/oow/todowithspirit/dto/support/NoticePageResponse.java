package com.oow.todowithspirit.dto.support;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class NoticePageResponse {

    private final List<NoticeSummaryResponse> items;
    private final String nextCursor; // 더 없으면 null
    private final Boolean hasNext;
}
