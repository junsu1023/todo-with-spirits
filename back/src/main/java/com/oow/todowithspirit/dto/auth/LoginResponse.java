package com.oow.todowithspirit.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.oow.todowithspirit.domain.user.User;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LoginResponse {

    private final String tokenType;
    private final String accessToken;
    private final String refreshToken;
    private final Long userId;
    private final String email;
    private final String nickname;
    // 이번 요청으로 가입한 계정이면 true (소셜 첫 로그인). 앱은 첫 정령 선택 화면을 띄운다
    @JsonProperty("isNewUser")
    private final boolean newUser;

    public static LoginResponse of(String accessToken, String refreshToken, User user, boolean newUser) {
        return new LoginResponse("Bearer", accessToken, refreshToken,
                user.getId(), user.getEmail(), user.getNickname(), newUser);
    }
}