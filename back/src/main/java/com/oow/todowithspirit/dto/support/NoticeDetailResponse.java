package com.oow.todowithspirit.dto.support;

import com.oow.todowithspirit.domain.support.Notice;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class NoticeDetailResponse {

    private final Long noticeId;
    private final String title;
    private final String content; // 마크다운
    private final Boolean isPinned;
    private final LocalDateTime publishedAt;
    private final LocalDateTime updatedAt;

    public static NoticeDetailResponse from(Notice notice) {
        return new NoticeDetailResponse(notice.getId(), notice.getTitle(), notice.getContent(), notice.isPinned(),
                notice.getPublishedAt(), notice.getUpdatedAt());
    }
}
