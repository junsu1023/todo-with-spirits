package com.oow.todowithspirit.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 카카오 액세스 토큰 정보 응답. 토큰을 발급받은 앱(app_id)을 확인하는 데 사용한다.
 */
@Getter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class KakaoAccessTokenInfoResponse {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("app_id")
    private Long appId;
}
