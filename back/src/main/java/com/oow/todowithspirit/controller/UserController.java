package com.oow.todowithspirit.controller;

import com.oow.todowithspirit.common.response.ApiResponse;
import com.oow.todowithspirit.dto.user.EmailUpdateRequest;
import com.oow.todowithspirit.dto.user.EmailVerificationSendRequest;
import com.oow.todowithspirit.dto.user.EmailVerifyRequest;
import com.oow.todowithspirit.dto.user.PasswordChangeRequest;
import com.oow.todowithspirit.dto.user.UserProfileResponse;
import com.oow.todowithspirit.dto.user.UserProfileUpdateRequest;
import com.oow.todowithspirit.dto.user.WithdrawalInfoResponse;
import com.oow.todowithspirit.service.EmailVerificationService;
import com.oow.todowithspirit.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final EmailVerificationService emailVerificationService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile(
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(ApiResponse.success(userService.getProfile(userId)));
    }

    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMyProfile(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody UserProfileUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(userService.updateProfile(userId, request)));
    }

    @PatchMapping("/me/email")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMyEmail(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody EmailUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(userService.updateEmail(userId, request)));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changeMyPassword(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody PasswordChangeRequest request) {
        userService.changePassword(userId, request);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 회원탈퇴 화면 정보 (닉네임 + 대표 정령의 슬픈 표정 이미지)
    @GetMapping("/me/withdrawal")
    public ResponseEntity<ApiResponse<WithdrawalInfoResponse>> getWithdrawalInfo(
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(ApiResponse.success(userService.getWithdrawalInfo(userId)));
    }

    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> withdraw(
            @AuthenticationPrincipal Long userId) {
        userService.withdraw(userId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/me/email/verify/send")
    public ResponseEntity<ApiResponse<Void>> resendEmailVerification(
            @AuthenticationPrincipal Long userId) {
        emailVerificationService.resendForAccount(userId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/email/verify/send")
    public ResponseEntity<ApiResponse<Void>> sendEmailVerification(@Valid @RequestBody EmailVerificationSendRequest request) {
        emailVerificationService.sendSignupVerificationCode(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/email/verify")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@Valid @RequestBody EmailVerifyRequest request) {
        emailVerificationService.verifyCode(request.getEmail(), request.getCode());
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}