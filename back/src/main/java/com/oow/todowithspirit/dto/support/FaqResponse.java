package com.oow.todowithspirit.dto.support;

import com.oow.todowithspirit.domain.support.Faq;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FaqResponse {

    private final Long faqId;
    private final String category;
    private final String question;
    private final String answer; // 마크다운

    public static FaqResponse from(Faq faq) {
        return new FaqResponse(faq.getId(), faq.getCategory(), faq.getQuestion(), faq.getAnswer());
    }
}
