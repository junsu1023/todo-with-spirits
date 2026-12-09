package com.oow.todowithspirit.dto.support;

import com.oow.todowithspirit.domain.support.Policy;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
public class PolicyDetailResponse {

    private final String type;
    private final String title;
    private final String version;
    private final LocalDate effectiveDate;
    private final Boolean isCurrent;
    private final String content; // 마크다운
    private final List<PolicyVersionResponse> versions; // 같은 type의 전체 버전 (시행일 최신순)

    public static PolicyDetailResponse of(Policy policy, boolean isCurrent, List<PolicyVersionResponse> versions) {
        return new PolicyDetailResponse(policy.getType(), policy.getTitle(), policy.getVersion(),
                policy.getEffectiveDate(), isCurrent, policy.getContent(), versions);
    }

    @Getter
    @AllArgsConstructor
    public static class PolicyVersionResponse {
        private final String version;
        private final LocalDate effectiveDate;
        private final String status; // UPCOMING(시행 예정) | CURRENT(현재) | PAST(이전)
    }
}
