package com.oow.todowithspirit.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 구글 tokeninfo 응답. 액세스 토큰을 발급받은 클라이언트(aud/azp)를 확인하는 데 사용한다.
 */
@Getter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleAccessTokenInfoResponse {

    @JsonProperty("aud")
    private String aud;

    @JsonProperty("azp")
    private String azp;

    @JsonProperty("sub")
    private String sub;
}
