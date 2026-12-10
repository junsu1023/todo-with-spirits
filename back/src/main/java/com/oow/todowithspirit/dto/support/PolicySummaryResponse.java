package com.oow.todowithspirit.dto.support;

import com.oow.todowithspirit.domain.support.Policy;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class PolicySummaryResponse {

    private final String type;
    private final String title;
    private final String version;         // 현재 시행 중인 버전
    private final LocalDate effectiveDate;

    public static PolicySummaryResponse from(Policy policy) {
        return new PolicySummaryResponse(policy.getType(), policy.getTitle(), policy.getVersion(), policy.getEffectiveDate());
    }
}
