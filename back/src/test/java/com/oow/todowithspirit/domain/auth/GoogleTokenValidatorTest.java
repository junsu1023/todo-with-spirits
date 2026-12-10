package com.oow.todowithspirit.domain.auth;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.ExpectedCount.never;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GoogleTokenValidatorTest {

    private static final String TOKEN_INFO = "https://oauth2.googleapis.com/tokeninfo?access_token=tok";
    private static final String USER_INFO = "https://www.googleapis.com/oauth2/v3/userinfo";

    private RestTemplate restTemplate;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
    }

    private GoogleTokenValidator validator(String clientIds) {
        return new GoogleTokenValidator(restTemplate, clientIds);
    }

    private void tokenInfo(String aud) {
        server.expect(requestTo(TOKEN_INFO))
                .andRespond(withSuccess("{\"aud\":\"" + aud + "\",\"azp\":\"" + aud + "\",\"sub\":\"g-1\"}", MediaType.APPLICATION_JSON));
    }

    private void userInfo(String json) {
        server.expect(requestTo(USER_INFO)).andExpect(header("Authorization", "Bearer tok"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }

    @Test
    void validToken_returnsVerifiedEmail() {
        tokenInfo("web-client");
        userInfo("{\"sub\":\"g-1\",\"email\":\"a@gmail.com\",\"email_verified\":true}");

        assertThat(validator("android-client, web-client").validate("tok", "g-1")).isEqualTo("a@gmail.com");
        server.verify();
    }

    @Test
    void unverifiedEmail_returnsNull() {
        tokenInfo("web-client");
        userInfo("{\"sub\":\"g-1\",\"email\":\"a@gmail.com\",\"email_verified\":false}");

        assertThat(validator("web-client").validate("tok", "g-1")).isNull();
    }

    @Test
    void tokenFromAnotherApp_isRejected_beforeUserInfo() {
        tokenInfo("someone-elses-client");
        server.expect(never(), requestTo(USER_INFO));

        assertThatThrownBy(() -> validator("web-client").validate("tok", "g-1"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INVALID_PROVIDER_TOKEN);
        server.verify();
    }

    @Test
    void userIdMismatch_isRejected() {
        tokenInfo("web-client");
        userInfo("{\"sub\":\"other\",\"email\":\"a@gmail.com\",\"email_verified\":true}");

        assertThatThrownBy(() -> validator("web-client").validate("tok", "g-1"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INVALID_PROVIDER_TOKEN);
    }

    @Test
    void invalidToken_isRejected() {
        server.expect(requestTo(TOKEN_INFO)).andRespond(withStatus(HttpStatus.BAD_REQUEST));

        assertThatThrownBy(() -> validator("web-client").validate("tok", "g-1"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INVALID_PROVIDER_TOKEN);
    }

    @Test
    void notConfigured_rejectsWithoutCallingGoogle() {
        assertThatThrownBy(() -> validator("  ").validate("tok", "g-1"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INTERNAL_SERVER_ERROR);
        server.verify();
    }
}
