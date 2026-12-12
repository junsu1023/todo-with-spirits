package com.oow.todowithspirit.service;

import tools.jackson.databind.json.JsonMapper;
import com.oow.todowithspirit.domain.auth.RefreshTokenRepository;
import com.oow.todowithspirit.domain.user.*;
import com.oow.todowithspirit.dto.auth.LoginResponse;
import com.oow.todowithspirit.dto.auth.SocialLoginRequest;
import com.oow.todowithspirit.util.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceSocialLoginTest {

    private static final String EMAIL = "user@example.com";
    private static final String PROVIDER_USER_ID = "kakao-1";

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserSocialAccountRepository userSocialAccountRepository = mock(UserSocialAccountRepository.class);
    private final RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
    private final EmailVerificationService emailVerificationService = mock(EmailVerificationService.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final JwtProvider jwtProvider = mock(JwtProvider.class);

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(userRepository, userSocialAccountRepository, refreshTokenRepository,
                emailVerificationService, passwordEncoder, jwtProvider);
        when(jwtProvider.generateAccessToken(any(), any())).thenReturn("access");
        when(jwtProvider.generateRefreshToken()).thenReturn("refresh");
        when(jwtProvider.getRefreshTokenExpirationMs()).thenReturn(60_000L);
    }

    @Test
    void socialLogin_firstLogin_createsUserWithoutSpiritAndMarksNewUser() {
        when(userSocialAccountRepository.findByProviderAndProviderUserId(OAuthProvider.KAKAO, PROVIDER_USER_ID))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        LoginResponse response = service.socialLogin(request(), EMAIL);

        assertThat(response.isNewUser()).isTrue();
        verify(userRepository).save(any(User.class));
        // 첫 정령은 가입 후 정령 선택 화면에서 고른다
        assertThat(savedUser().getRepresentativeSpiritId()).isNull();
    }

    @Test
    void socialLogin_existingAccount_isNotNewUser() {
        User user = User.ofSocialSignup(EMAIL, "nick", true);
        ReflectionTestUtils.setField(user, "id", 1L);
        when(userSocialAccountRepository.findByProviderAndProviderUserId(OAuthProvider.KAKAO, PROVIDER_USER_ID))
                .thenReturn(Optional.of(new UserSocialAccount(user, OAuthProvider.KAKAO, PROVIDER_USER_ID)));

        LoginResponse response = service.socialLogin(request(), EMAIL);

        assertThat(response.isNewUser()).isFalse();
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginResponse_serializesIsNewUserKey() {
        User user = User.ofSocialSignup(EMAIL, "nick", true);
        LoginResponse response = LoginResponse.of("access", "refresh", user, true);

        String json = JsonMapper.builder().build().writeValueAsString(response);

        assertThat(json).contains("\"isNewUser\":true").doesNotContain("\"newUser\"");
    }

    private User savedUser() {
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        return captor.getValue();
    }

    private SocialLoginRequest request() {
        SocialLoginRequest request = new SocialLoginRequest();
        request.setProvider("kakao");
        request.setProviderUserId(PROVIDER_USER_ID);
        return request;
    }
}
