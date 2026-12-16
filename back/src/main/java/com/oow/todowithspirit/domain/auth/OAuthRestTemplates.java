package com.oow.todowithspirit.domain.auth;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * 소셜 로그인 토큰 검증용 HTTP 클라이언트
 * - 기본 RestTemplate은 연결·응답 대기 시간이 무제한이라,
 * - 구글/카카오에 연결되지 않으면(방화벽, NAT 미설정, 장애) 로그인 요청이 끝나지 않고 서버 스레드를 계속 붙잡음
 * - 타임아웃 시 실패 응답 반환
 */
final class OAuthRestTemplates {

    static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    static final Duration READ_TIMEOUT = Duration.ofSeconds(5);

    private OAuthRestTemplates() {
    }

    static RestTemplate create() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT);
        factory.setReadTimeout(READ_TIMEOUT);
        return new RestTemplate(factory);
    }
}