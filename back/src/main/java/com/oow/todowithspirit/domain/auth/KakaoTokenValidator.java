package com.oow.todowithspirit.domain.auth;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.dto.auth.KakaoAccessTokenInfoResponse;
import com.oow.todowithspirit.dto.auth.KakaoTokenInfoResponse;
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
 * 카카오 액세스 토큰 검증.
 * 1. 토큰 정보 API로 토큰이 우리 앱(허용된 앱 ID)에서 발급됐는지 확인 — 다른 앱의 토큰으로 로그인하는 것을 막음
 * 2. 사용자 정보 API로 사용자 ID가 요청 값과 같은지 확인하고, 카카오가 인증한 이메일을 가져옴
 */
@Component
@Slf4j
public class KakaoTokenValidator {

    private static final String TOKEN_INFO_URL = "https://kapi.kakao.com/v1/user/access_token_info";
    private static final String USER_INFO_URL = "https://kapi.kakao.com/v2/user/me";

    private final RestTemplate restTemplate;
    private final Set<String> allowedAppIds;

    @Autowired
    public KakaoTokenValidator(@Value("${oauth.kakao.app-ids:}") String appIds) {
        this(OAuthRestTemplates.create(), appIds);
    }

    KakaoTokenValidator(RestTemplate restTemplate, String appIds) {
        this.restTemplate = restTemplate;
        this.allowedAppIds = AllowedClientIds.parse(appIds);
    }

    public String validate(String accessToken, String expectedProviderUserId) {
        log.info("[validate] Validating Kakao access token for providerUserId: {}", expectedProviderUserId);

        if (allowedAppIds.isEmpty()) {
            // 설정이 없으면 발급처를 확인할 수 없으므로 로그인을 막음 (안전한 기본값)
            log.error("[validate] oauth.kakao.app-ids (KAKAO_APP_IDS) is not configured");
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "Kakao login is not configured");
        }

        KakaoAccessTokenInfoResponse accessTokenInfo = get(TOKEN_INFO_URL, accessToken, KakaoAccessTokenInfoResponse.class);
        if (accessTokenInfo.getAppId() == null || !allowedAppIds.contains(String.valueOf(accessTokenInfo.getAppId()))) {
            log.warn("[validate] Kakao token was issued to another app. app_id = {}", accessTokenInfo.getAppId());
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        }

        KakaoTokenInfoResponse userInfo = getTokenInfo(accessToken);
        String kakaoUserId = String.valueOf(userInfo.getId());
        if (!kakaoUserId.equals(expectedProviderUserId)) {
            log.warn("[validate] Kakao user ID mismatch: expected = {}, actual = {}", expectedProviderUserId, kakaoUserId);
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        }

        log.info("[validate] Kakao token validation successful for providerUserId = {}", expectedProviderUserId);
        // 이메일 동의 항목이 없으면 kakao_account 필드가 비어 있을 수 있어 null-safe한 DTO 메서드로 판단
        return userInfo.isVerifiedEmail() ? userInfo.getKakaoAccount().getEmail() : null;
    }

    public KakaoTokenInfoResponse getTokenInfo(String accessToken) {
        KakaoTokenInfoResponse body = get(USER_INFO_URL, accessToken, KakaoTokenInfoResponse.class);
        if (body.getId() == null) {
            log.warn("[getTokenInfo] Kakao user info response has no id");
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        }
        return body;
    }

    private <T> T get(String url, String accessToken, Class<T> responseType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        ResponseEntity<T> response;
        try {
            response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), responseType);
        } catch (HttpClientErrorException e) {
            log.warn("[get] Kakao API returned error status {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        } catch (Exception e) {
            log.error("[get] Unexpected error while calling Kakao API {}", url, e);
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        T body = response.getBody();
        if (body == null) {
            log.warn("[get] Kakao API response body is empty. url = {}", url);
            throw new ApiException(ErrorCode.INVALID_PROVIDER_TOKEN);
        }
        return body;
    }
}
