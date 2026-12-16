package com.oow.todowithspirit.domain.auth;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.dto.auth.GoogleAccessTokenInfoResponse;
import com.oow.todowithspirit.dto.auth.GoogleTokenInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Set;

/**
 * 구글 액세스 토큰 검증.
 * 1. tokeninfo로 토큰이 우리 앱(허용된 클라이언트 ID)에서 발급됐는지 확인 — 다른 앱의 토큰으로 로그인하는 것을 막음
 * 2. userinfo로 사용자 ID(sub)가 요청 값과 같은지 확인하고, 구글이 인증한 이메일을 가져옴
 */
@Component
@Slf4j
public class GoogleTokenValidator {

    private static final String TOKEN_INFO_URL = "https://oauth2.googleapis.com/tokeninfo?access_token={token}";
    private static final String USER_INFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo";

    private final RestTemplate restTemplate;
    private final Set<String> allowedClientIds;

    @Autowired
    public GoogleTokenValidator(@Value("${oauth.google.client-ids:}") String clientIds) {
        this(OAuthRestTemplates.create(), clientIds);
    }

    GoogleTokenValidator(RestTemplate restTemplate, String clientIds) {
        this.restTemplate = restTemplate;
        this.allowedClientIds = AllowedClientIds.parse(clientIds);
    }

    public String validate(String accessToken, String expectedProviderUserId) {
        log.info("[validate] Validating Google access token for providerUserId: {}", expectedProviderUserId);

        if (allowedClientIds.isEmpty()) {
            // 설정이 없으면 발급처를 확인할 수 없으므로 로그인을 막음 (안전한 기본값)
            log.error("[validate] oauth.google.client-ids (GOOGLE_CLIENT_IDS) is not configured");
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "Google login is not configured");
        }

        GoogleAccessTokenInfoResponse accessTokenInfo = callTokenInfoApi(accessToken);
        if (!allowedClientIds.contains(accessTokenInfo.getAud()) && !allowedClientIds.contains(accessTokenInfo.getAzp())) {
            log.warn("[validate] Google token was issued to another client. aud = {}, azp = {}", accessTokenInfo.getAud(), accessTokenInfo.getAzp());
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        }

        GoogleTokenInfoResponse userInfo = callUserInfoApi(accessToken);
        String googleUserId = userInfo.getSub();
        if (!googleUserId.equals(expectedProviderUserId)) {
            log.warn("[validate] Google user ID mismatch: expected = {}, actual = {}", expectedProviderUserId, googleUserId);
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        }

        log.info("[validate] Google token validation successful for providerUserId = {}", expectedProviderUserId);
        return userInfo.isVerifiedEmail() ? userInfo.getEmail() : null;
    }

    private GoogleAccessTokenInfoResponse callTokenInfoApi(String accessToken) {
        GoogleAccessTokenInfoResponse body;
        try {
            body = restTemplate.getForObject(TOKEN_INFO_URL, GoogleAccessTokenInfoResponse.class, accessToken);
        } catch (HttpClientErrorException e) {
            log.warn("[callTokenInfoApi] Google tokeninfo returned error status {}", e.getStatusCode());
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        } catch (Exception e) {
            log.error("[callTokenInfoApi] Unexpected error while calling Google tokeninfo API", e);
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        if (body == null || (body.getAud() == null && body.getAzp() == null)) {
            log.warn("[callTokenInfoApi] Google tokeninfo response has no client id");
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        }
        return body;
    }

    private GoogleTokenInfoResponse callUserInfoApi(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<GoogleTokenInfoResponse> userInfoResponse;
        try {
            userInfoResponse = restTemplate.exchange(USER_INFO_URL, HttpMethod.GET, request, GoogleTokenInfoResponse.class);
        } catch (HttpClientErrorException e) {
            log.warn("[callUserInfoApi] Google API returned error status {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        } catch (Exception e) {
            log.error("[callUserInfoApi] Unexpected error while calling Google userinfo API", e);
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        GoogleTokenInfoResponse body = userInfoResponse.getBody();
        if (body == null || body.getSub() == null) {
            log.warn("[callUserInfoApi] Google userinfo response body is empty");
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        }

        return body;
    }
}
