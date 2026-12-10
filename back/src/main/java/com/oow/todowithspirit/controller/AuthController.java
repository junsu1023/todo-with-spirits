package com.oow.todowithspirit.controller;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.common.response.ApiResponse;
import com.oow.todowithspirit.domain.auth.GoogleTokenValidator;
import com.oow.todowithspirit.domain.auth.KakaoTokenValidator;
import com.oow.todowithspirit.dto.auth.*;
import com.oow.todowithspirit.service.AuthService;
import com.oow.todowithspirit.service.PasswordResetService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Validated
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;
    private final KakaoTokenValidator kakaoTokenValidator;
    private final GoogleTokenValidator googleTokenValidator;

    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<EmailCheckResponse>> checkEmail(
            @Email(message = "Invalid email format") @NotBlank(message = "Email is required") @RequestParam String email) {
        return ResponseEntity.ok(ApiResponse.success(authService.checkEmail(email)));
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignupResponse>> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(authService.signup(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.login(request)));
    }

    @PostMapping("/social/login")
    public ResponseEntity<ApiResponse<LoginResponse>> socialLogin(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody SocialLoginRequest request) {
        log.info("[socialLogin] provider: {}, providerUserId: {}", request.getProvider(), request.getProviderUserId());

        String providerToken = extractTokenFromHeader(authHeader);
        String verifiedEmail = validateProviderToken(request.getProvider(), providerToken, request.getProviderUserId());
        LoginResponse response = authService.socialLogin(request, verifiedEmail);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/reissue")
    public ResponseEntity<ApiResponse<TokenRefreshResponse>> reissue(@Valid @RequestBody TokenRefreshRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.reissue(request)));
    }

    // 비밀번호 찾기 1단계: 인증번호 발송. 가입 여부를 노출하지 않도록 항상 성공 응답
    @PostMapping("/password-reset/send")
    public ResponseEntity<ApiResponse<Void>> sendPasswordResetCode(@Valid @RequestBody PasswordResetSendRequest request) {
        passwordResetService.sendCode(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 비밀번호 찾기 2단계: 인증번호 확인
    @PostMapping("/password-reset/verify")
    public ResponseEntity<ApiResponse<Void>> verifyPasswordResetCode(@Valid @RequestBody PasswordResetVerifyRequest request) {
        passwordResetService.verifyCode(request.getEmail(), request.getCode());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 비밀번호 찾기 3단계: 새 비밀번호 설정
    @PostMapping("/password-reset")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        passwordResetService.resetPassword(request.getEmail(), request.getCode(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@AuthenticationPrincipal Long userId) {
        authService.logout(userId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    private String extractTokenFromHeader(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            log.warn("[extractTokenFromHeader] Invalid Authorization header format");
            throw new ApiException(ErrorCode.UNAUTHORIZED);
        }
        return header.substring(7);
    }

    private String validateProviderToken(String provider, String providerToken, String providerUserId) {
        if ("kakao".equalsIgnoreCase(provider)) {
            return kakaoTokenValidator.validate(providerToken, providerUserId);
        }
        if ("google".equalsIgnoreCase(provider)) {
            return googleTokenValidator.validate(providerToken, providerUserId);
        }
        // 토큰을 검증할 수 없는 provider는 로그인 불가
        log.warn("[validateProviderToken] Unsupported provider [{}]", provider);
        throw new ApiException(ErrorCode.INVALID_PROVIDER, "provider", "Unsupported provider: " + provider);
    }
}
