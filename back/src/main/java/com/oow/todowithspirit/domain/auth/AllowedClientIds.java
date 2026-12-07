package com.oow.todowithspirit.domain.auth;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 소셜 토큰을 발급받을 수 있는 우리 앱의 클라이언트 ID 목록 (쉼표로 구분된 설정값).
 */
final class AllowedClientIds {

    private AllowedClientIds() {
    }

    static Set<String> parse(String commaSeparated) {
        if (commaSeparated == null) {
            return Set.of();
        }
        return Arrays.stream(commaSeparated.split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }
}
