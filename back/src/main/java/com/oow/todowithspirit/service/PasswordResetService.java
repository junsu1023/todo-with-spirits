package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.auth.RefreshTokenRepository;
import com.oow.todowithspirit.domain.user.PasswordResetCode;
import com.oow.todowithspirit.domain.user.PasswordResetCodeRepository;
import com.oow.todowithspirit.domain.user.User;
import com.oow.todowithspirit.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/**
 * 비밀번호 찾기: 이메일로 6자리 인증번호 발송 → 인증번호 확인 → 새 비밀번호 설정.
 * - 가입 여부를 노출하지 않도록 발송 요청은 항상 성공으로 응답한다.
 * - 이메일로 가입한(비밀번호가 있는) 계정에만 발송한다.
 * - 인증번호 5회 틀리면 무효. 재발송은 60초 간격, 계정당 24시간에 5회까지.
 * - 가장 최근 인증번호만 유효하다. 이전 인증번호는 발송 횟수 집계를 위해 남겨 두고, 재설정에 성공하면 모두 삭제한다.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private static final long CODE_EXPIRATION_MINUTES = 10;
    private static final long RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int MAX_SENDS_PER_DAY = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetCodeRepository passwordResetCodeRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Transactional
    public void sendCode(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || user.getPassword() == null) {
            log.info("[sendCode] Skip password reset mail (no account with password)");
            return;
        }

        boolean inCooldown = passwordResetCodeRepository.findFirstByUserIdOrderByIdDesc(user.getId())
                .map(latest -> latest.getCreatedAt().isAfter(LocalDateTime.now().minusSeconds(RESEND_COOLDOWN_SECONDS)))
                .orElse(false);
        if (inCooldown) {
            log.info("[sendCode] Skip password reset mail (cooldown). userId: {}", user.getId());
            return;
        }
        long sentToday = passwordResetCodeRepository.countByUserIdAndCreatedAtAfter(user.getId(), LocalDateTime.now().minusDays(1));
        if (sentToday >= MAX_SENDS_PER_DAY) {
            // 가입 여부가 드러나지 않도록 응답은 그대로 성공. 하루 발송 상한으로 인증번호 대입 시도도 함께 제한
            log.warn("[sendCode] Skip password reset mail (daily limit). userId: {}", user.getId());
            return;
        }

        // 새 인증번호 발급 (가장 최근 것만 유효하므로 이전 인증번호는 자동으로 무효)
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        passwordResetCodeRepository.save(PasswordResetCode.create(
                user.getId(), passwordEncoder.encode(code), LocalDateTime.now().plusMinutes(CODE_EXPIRATION_MINUTES)));

        // 요청 값이 아니라 계정에 저장된 이메일로만 발송
        sendMail(user.getEmail(), code);
    }

    // 인증번호만 확인 (새 비밀번호 입력 화면으로 넘어가기 전). 틀린 횟수는 기록해야 하므로 예외가 나도 롤백하지 않음
    @Transactional(noRollbackFor = ApiException.class)
    public void verifyCode(String email, String code) {
        checkCode(email, code);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public void resetPassword(String email, String code, String newPassword) {
        User user = checkCode(email, code);

        user.changePassword(passwordEncoder.encode(newPassword));
        passwordResetCodeRepository.deleteAllByUserId(user.getId());
        // 비밀번호가 바뀌었으므로 모든 기기에서 다시 로그인하도록 리프레시 토큰 폐기
        refreshTokenRepository.deleteAllByUserId(user.getId());
    }

    private User checkCode(String email, String code) {
        User user = userRepository.findByEmail(email)
                .filter(found -> found.getPassword() != null)
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_RESET_CODE, "code", "Invalid verification code"));

        PasswordResetCode resetCode = passwordResetCodeRepository.findFirstByUserIdOrderByIdDesc(user.getId())
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_RESET_CODE, "code", "Invalid verification code"));

        if (resetCode.isExpired() || resetCode.isLocked(MAX_FAILED_ATTEMPTS)) {
            throw new ApiException(ErrorCode.RESET_CODE_EXPIRED, "code", "Verification code has expired. Please request a new one");
        }
        if (!passwordEncoder.matches(code, resetCode.getCodeHash())) {
            resetCode.recordFailure();
            throw new ApiException(ErrorCode.INVALID_RESET_CODE, "code", "Invalid verification code");
        }
        return user;
    }

    private void sendMail(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("[Todo with Spirit] 비밀번호 재설정 인증번호");
        message.setText("아래 인증번호를 입력하여 비밀번호를 재설정해주세요.\n\n" + code
                + "\n\n인증번호는 " + CODE_EXPIRATION_MINUTES + "분간 유효합니다. 본인이 요청하지 않았다면 이 메일을 무시하세요.");

        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.error("[sendMail] Failed to send password reset email to {}", toEmail, e);
        }
    }
}
