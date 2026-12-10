package com.oow.todowithspirit.dto.support;

import com.oow.todowithspirit.domain.support.Notice;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class NoticeSummaryResponse {

    private final Long noticeId;
    private final String title;
    private final Boolean isPinned;
    private final LocalDateTime publishedAt;

    public static NoticeSummaryResponse from(Notice notice) {
        return new NoticeSummaryResponse(notice.getId(), notice.getTitle(), notice.isPinned(), notice.getPublishedAt());
    }
}
