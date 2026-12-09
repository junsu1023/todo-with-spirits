package com.oow.todowithspirit.dto.support;

import com.oow.todowithspirit.domain.support.Guide;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class GuideDetailResponse {

    private final Long guideId;
    private final String title;
    private final String content; // 마크다운
    private final LocalDateTime updatedAt;

    public static GuideDetailResponse from(Guide guide) {
        return new GuideDetailResponse(guide.getId(), guide.getTitle(), guide.getContent(), guide.getUpdatedAt());
    }
}
