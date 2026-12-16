package com.oow.todowithspirit.domain.auth;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.net.ServerSocket;
import java.net.Socket;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OAuthRestTemplatesTest {

    @Test
    void readTimeout_failsInsteadOfWaitingForever() throws Exception {
        // 연결은 받지만 응답을 보내지 않는 서버
        try (ServerSocket server = new ServerSocket(0)) {
            Thread acceptor = new Thread(() -> {
                try (Socket ignored = server.accept()) {
                    Thread.sleep(15_000);
                } catch (Exception ignored) {
                }
            });
            acceptor.setDaemon(true);
            acceptor.start();

            RestTemplate restTemplate = OAuthRestTemplates.create();
            Instant start = Instant.now();
            assertThatThrownBy(() -> restTemplate.getForObject("http://localhost:" + server.getLocalPort(), String.class))
                    .isInstanceOf(ResourceAccessException.class);
            Duration elapsed = Duration.between(start, Instant.now());

            assertThat(elapsed).isGreaterThanOrEqualTo(OAuthRestTemplates.READ_TIMEOUT.minusMillis(500));
            assertThat(elapsed).isLessThan(OAuthRestTemplates.READ_TIMEOUT.plusSeconds(3));
        }
    }

    @Test
    void connectTimeout_failsWhenHostIsUnreachable() {
        // 응답이 오지 않는 사설 주소 (방화벽이 패킷을 버리는 상황과 같음)
        RestTemplate restTemplate = OAuthRestTemplates.create();
        Instant start = Instant.now();
        assertThatThrownBy(() -> restTemplate.getForObject("http://10.255.255.1:81", String.class))
                .isInstanceOf(ResourceAccessException.class);
        assertThat(Duration.between(start, Instant.now()))
                .isLessThan(OAuthRestTemplates.CONNECT_TIMEOUT.plusSeconds(3));
    }
}