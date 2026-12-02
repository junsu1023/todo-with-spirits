package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.spirit.Spirit;
import com.oow.todowithspirit.domain.spirit.SpiritRepository;
import com.oow.todowithspirit.domain.subscription.Subscription;
import com.oow.todowithspirit.domain.subscription.SubscriptionRepository;
import com.oow.todowithspirit.domain.user.OAuthProvider;
import com.oow.todowithspirit.domain.user.User;
import com.oow.todowithspirit.domain.user.UserRepository;
import com.oow.todowithspirit.domain.user.UserSocialAccountRepository;
import com.oow.todowithspirit.dto.user.EmailUpdateRequest;
import com.oow.todowithspirit.dto.user.PasswordChangeRequest;
import com.oow.todowithspirit.dto.user.UserProfileResponse;
import com.oow.todowithspirit.dto.user.UserProfileUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserSocialAccountRepository userSocialAccountRepository;
    private final SpiritRepository spiritRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final EmailVerificationService emailVerificationService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        List<OAuthProvider> providers = userSocialAccountRepository.findProvidersByUserId(userId);

        return UserProfileResponse.of(user, providers, isPremium(userId));
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UserProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        Long representativeSpiritId = request.getRepresentativeSpiritId();
        if (representativeSpiritId != null) {
            validateSpiritOwnership(userId, representativeSpiritId);
        }

        user.updateProfile(request.getNickname(), representativeSpiritId);

        List<OAuthProvider> providers = userSocialAccountRepository.findProvidersByUserId(userId);

        return UserProfileResponse.of(user, providers, isPremium(userId));
    }

    @Transactional
    public UserProfileResponse updateEmail(Long userId, EmailUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        String newEmail = request.getEmail();
        if (newEmail.equals(user.getEmail())) {
            throw new ApiException(ErrorCode.DUPLICATE_EMAIL, "email", "New email must be different from current email");
        }
        if (userRepository.existsByEmail(newEmail)) {
            throw new ApiException(ErrorCode.DUPLICATE_EMAIL, "email", "Email already in use");
        }

        user.updateEmail(newEmail);

        List<OAuthProvider> providers = userSocialAccountRepository.findProvidersByUserId(userId);

        return UserProfileResponse.of(user, providers, isPremium(userId));
    }

    private boolean isPremium(Long userId) {
        return subscriptionRepository.findByUserId(userId)
                .map(Subscription::isActive)
                .orElse(false);
    }

    /**
     * 비밀번호 변경. 이메일로 가입한 계정만 가능하다(소셜 전용 계정은 비밀번호가 없음).
     * 현재 비밀번호 불일치는 401이 아닌 400으로 응답한다. 401은 클라이언트가 토큰 만료로 처리해 로그아웃시킬 수 있기 때문.
     */
    @Transactional
    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        if (user.getPassword() == null) {
            throw new ApiException(ErrorCode.PASSWORD_NOT_SET, "This account has no password (social login only)");
        }
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ApiException(ErrorCode.INVALID_CURRENT_PASSWORD, "currentPassword", "Current password does not match");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new ApiException(ErrorCode.SAME_AS_CURRENT_PASSWORD, "newPassword", "New password must be different from current password");
        }

        user.changePassword(passwordEncoder.encode(request.getNewPassword()));
    }

    @Transactional
    public void withdraw(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        userRepository.delete(user);
    }

    private void validateSpiritOwnership(Long userId, Long spiritId) {
        Spirit spirit = spiritRepository.findById(spiritId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Spirit not found"));

        if (!spirit.getUser().getId().equals(userId)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "You do not own this spirit");
        }
    }
}