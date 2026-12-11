package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.auth.RefreshToken;
import com.oow.todowithspirit.domain.auth.RefreshTokenRepository;
import com.oow.todowithspirit.domain.user.*;
import com.oow.todowithspirit.dto.auth.*;
import com.oow.todowithspirit.util.JwtProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final UserSocialAccountRepository userSocialAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SpiritService spiritService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Transactional
    public SignupResponse signup(SignupRequest request) {
        userRepository.findByEmail(request.getEmail())
                .ifPresent(existingUser -> {
                    throw new ApiException(ErrorCode.DUPLICATE_EMAIL, "email", buildLoginGuideMessage(existingUser));
                });

        if (!emailVerificationService.isVerified(request.getEmail())) {
            throw new ApiException(ErrorCode.EMAIL_NOT_VERIFIED, "email", "이메일 인증이 완료되지 않았습니다");
        }

        String nickname = StringUtils.hasText(request.getNickname())
                ? request.getNickname()
                : generateDefaultNickname();

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = User.ofLocalSignup(request.getEmail(), encodedPassword, nickname);
        userRepository.save(user);

        spiritService.createDefaultSpirit(user);
        emailVerificationService.consumeVerification(request.getEmail());

        return SignupResponse.from(user);
    }

    @Transactional(readOnly = true)
    public EmailCheckResponse checkEmail(String email) {
        return userRepository.findByEmail(email)
                .map(user -> {
                    List<OAuthProvider> providers = userSocialAccountRepository.findProvidersByUserId(user.getId());
                    OAuthProvider provider = providers.isEmpty() ? null : providers.get(0);
                    return EmailCheckResponse.of(provider);
                })
                .orElseGet(EmailCheckResponse::notRegistered);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password"));

        if (user.getPassword() == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password");
        }

        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getEmail());
        String refreshTokenValue = jwtProvider.generateRefreshToken();
        refreshTokenRepository.save(RefreshToken.create(user.getId(), refreshTokenValue, refreshTokenExpiresAt()));

        return LoginResponse.of(accessToken, refreshTokenValue, user, false);
    }

    @Transactional
    public LoginResponse socialLogin(SocialLoginRequest request, String verifiedEmail) {
        SocialUser socialUser = findOrCreate(request, verifiedEmail);
        User user = socialUser.user();

        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getEmail());
        String refreshTokenValue = jwtProvider.generateRefreshToken();
        refreshTokenRepository.save(RefreshToken.create(user.getId(), refreshTokenValue, refreshTokenExpiresAt()));

        log.info("[socialLogin] Login successful for userId={}, newUser={}", user.getId(), socialUser.newUser());
        return LoginResponse.of(accessToken, refreshTokenValue, user, socialUser.newUser());
    }

    @Transactional
    public TokenRefreshResponse reissue(TokenRefreshRequest request) {
        RefreshToken oldToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_TOKEN));

        if (oldToken.isRevoked()) {
            refreshTokenRepository.deleteAllByUserId(oldToken.getUserId());
            throw new ApiException(ErrorCode.REVOKED_TOKEN);
        }

        if (oldToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(oldToken);
            throw new ApiException(ErrorCode.EXPIRED_TOKEN);
        }

        User user = userRepository.findById(oldToken.getUserId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));

        oldToken.revoke();

        String newAccessToken = jwtProvider.generateAccessToken(user.getId(), user.getEmail());
        String newRefreshToken = jwtProvider.generateRefreshToken();
        refreshTokenRepository.save(RefreshToken.create(user.getId(), newRefreshToken, refreshTokenExpiresAt()));

        return TokenRefreshResponse.of(newAccessToken, newRefreshToken);
    }

    @Transactional
    public void logout(Long userId) {
        refreshTokenRepository.deleteAllByUserId(userId);
    }

    private SocialUser findOrCreate(SocialLoginRequest request, String verifiedEmail) {
        String providerLower = request.getProvider().toLowerCase();
        validateProvider(providerLower);
        OAuthProvider provider = OAuthProvider.valueOf(providerLower.toUpperCase());
        boolean isVerified = (verifiedEmail != null);
        // 소셜 서비스가 인증한 이메일만 사용. 클라이언트가 보낸 이메일은 믿지 않음
        request.setEmail(isVerified ? verifiedEmail : null);

        log.debug("[findOrCreate] provider: {}, providerUserId: {}", provider, request.getProviderUserId());
        return userSocialAccountRepository
                .findByProviderAndProviderUserId(provider, request.getProviderUserId())
                .map(account -> new SocialUser(account.getUser(), false))
                .orElseGet(() -> {
                    log.info("[findOrCreate] No existing user found, creating new social user");
                    return new SocialUser(createSocialUser(request, provider, isVerified), true);
                });
    }

    private User createSocialUser(SocialLoginRequest request, OAuthProvider provider, boolean isVerified) {
        if (StringUtils.hasText(request.getEmail())) {
            userRepository.findByEmail(request.getEmail())
                    .ifPresent(existingUser -> {
                        log.info("[createSocialUser] Email already registered under a different account, blocking signup");
                        throw new ApiException(ErrorCode.DUPLICATE_EMAIL, "email", buildLoginGuideMessage(existingUser));
                    });
        }

        String nickname = StringUtils.hasText(request.getEmail())
                ? request.getEmail().split("@")[0]
                : generateDefaultNickname();
        User user = User.ofSocialSignup(request.getEmail(), nickname, isVerified);
        userRepository.save(user);
        userSocialAccountRepository.save(new UserSocialAccount(user, provider, request.getProviderUserId()));
        spiritService.createDefaultSpirit(user);
        return user;
    }

    private String buildLoginGuideMessage(User existingUser) {
        List<String> methods = new ArrayList<>();
        if (existingUser.getPassword() != null) {
            methods.add("이메일/비밀번호");
        }
        userSocialAccountRepository.findProvidersByUserId(existingUser.getId())
                .forEach(provider -> methods.add(provider.name()));

        return "이미 가입된 이메일입니다. " + String.join(", ", methods) + " 로그인을 이용해주세요.";
    }

    private String generateDefaultNickname() {
        int suffix = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "정령유저_" + suffix;
    }

    private LocalDateTime refreshTokenExpiresAt() {
        return LocalDateTime.now().plusSeconds(jwtProvider.getRefreshTokenExpirationMs() / 1000);
    }

    private void validateProvider(String provider) {
        if (!StringUtils.hasText(provider)) {
            throw new ApiException(ErrorCode.MISSING_PROVIDER);
        }
        if (!provider.equals("google") && !provider.equals("kakao")) {
            log.warn("[validateProvider] Invalid provider [{}]", provider);
            throw new ApiException(ErrorCode.INVALID_PROVIDER, "provider", provider);
        }
    }

    // newUser: 이번 소셜 로그인 요청에서 계정을 새로 만들었는지
    private record SocialUser(User user, boolean newUser) {
    }
}
