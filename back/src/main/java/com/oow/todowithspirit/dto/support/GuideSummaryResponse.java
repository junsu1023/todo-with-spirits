package com.oow.todowithspirit.dto.support;

import com.oow.todowithspirit.domain.support.Guide;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GuideSummaryResponse {

    private final Long guideId;
    private final String title;

    public static GuideSummaryResponse from(Guide guide) {
        return new GuideSummaryResponse(guide.getId(), guide.getTitle());
    }
}
