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
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class KakaoTokenValidatorTest {

    private static final String TOKEN_INFO = "https://kapi.kakao.com/v1/user/access_token_info";
    private static final String USER_INFO = "https://kapi.kakao.com/v2/user/me";

    private RestTemplate restTemplate;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
    }

    private KakaoTokenValidator validator(String appIds) {
        return new KakaoTokenValidator(restTemplate, appIds);
    }

    private void tokenInfo(long appId) {
        server.expect(requestTo(TOKEN_INFO)).andExpect(header("Authorization", "Bearer tok"))
                .andRespond(withSuccess("{\"id\":111,\"app_id\":" + appId + ",\"expires_in\":3600}", MediaType.APPLICATION_JSON));
    }

    private void userInfo(String json) {
        server.expect(requestTo(USER_INFO)).andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }

    @Test
    void validToken_returnsVerifiedEmail() {
        tokenInfo(1234);
        userInfo("{\"id\":111,\"kakao_account\":{\"has_email\":true,\"is_email_valid\":true,\"is_email_verified\":true,\"email\":\"k@kakao.com\"}}");

        assertThat(validator("1234").validate("tok", "111")).isEqualTo("k@kakao.com");
        server.verify();
    }

    @Test
    void noEmailConsent_returnsNullWithoutError() {
        tokenInfo(1234);
        userInfo("{\"id\":111,\"kakao_account\":{\"email_needs_agreement\":true}}");

        assertThat(validator("1234").validate("tok", "111")).isNull();
    }

    @Test
    void noKakaoAccountField_returnsNullWithoutError() {
        tokenInfo(1234);
        userInfo("{\"id\":111}");

        assertThat(validator("1234").validate("tok", "111")).isNull();
    }

    @Test
    void tokenFromAnotherApp_isRejected_beforeUserInfo() {
        tokenInfo(9999);
        server.expect(never(), requestTo(USER_INFO));

        assertThatThrownBy(() -> validator("1234").validate("tok", "111"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INVALID_PROVIDER_TOKEN);
        server.verify();
    }

    @Test
    void userIdMismatch_isRejected() {
        tokenInfo(1234);
        userInfo("{\"id\":222}");

        assertThatThrownBy(() -> validator("1234").validate("tok", "111"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INVALID_PROVIDER_TOKEN);
    }

    @Test
    void invalidToken_isRejected() {
        server.expect(requestTo(TOKEN_INFO)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThatThrownBy(() -> validator("1234").validate("tok", "111"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INVALID_PROVIDER_TOKEN);
    }

    @Test
    void notConfigured_rejectsWithoutCallingKakao() {
        assertThatThrownBy(() -> validator("").validate("tok", "111"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INTERNAL_SERVER_ERROR);
        server.verify();
    }
}
