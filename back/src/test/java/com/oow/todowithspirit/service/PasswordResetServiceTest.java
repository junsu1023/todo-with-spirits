package com.oow.todowithspirit.service;

import com.oow.todowithspirit.common.exception.ApiException;
import com.oow.todowithspirit.common.exception.ErrorCode;
import com.oow.todowithspirit.domain.auth.RefreshTokenRepository;
import com.oow.todowithspirit.domain.user.PasswordResetCode;
import com.oow.todowithspirit.domain.user.PasswordResetCodeRepository;
import com.oow.todowithspirit.domain.user.User;
import com.oow.todowithspirit.domain.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PasswordResetServiceTest {

    private static final String EMAIL = "user@example.com";

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordResetCodeRepository codeRepository = mock(PasswordResetCodeRepository.class);
    private final RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);

    private PasswordResetService service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new PasswordResetService(userRepository, codeRepository, refreshTokenRepository, encoder, mailSender);
        ReflectionTestUtils.setField(service, "fromEmail", "noreply@example.com");
        user = User.ofLocalSignup(EMAIL, encoder.encode("oldPass12"), "nick");
        ReflectionTestUtils.setField(user, "id", 1L);
    }

    @Test
    void sendCode_unknownEmail_sendsNothing() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        service.sendCode(EMAIL);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
        verify(codeRepository, never()).save(any());
    }

    @Test
    void sendCode_socialOnlyAccount_sendsNothing() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(User.ofSocialSignup(EMAIL, "nick", true)));

        service.sendCode(EMAIL);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendCode_withinCooldown_sendsNothing() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        PasswordResetCode recent = PasswordResetCode.create(1L, encoder.encode("123456"), LocalDateTime.now().plusMinutes(10));
        when(codeRepository.findFirstByUserIdOrderByIdDesc(1L)).thenReturn(Optional.of(recent));

        service.sendCode(EMAIL);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendCode_validAccount_savesHashedCodeAndSendsMail() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(codeRepository.findFirstByUserIdOrderByIdDesc(1L)).thenReturn(Optional.empty());

        service.sendCode(EMAIL);

        verify(codeRepository).save(argThat(code -> code.getCodeHash().startsWith("$2")));
        verify(mailSender).send(argThat((SimpleMailMessage m) -> EMAIL.equals(m.getTo()[0])));
    }

    @Test
    void sendCode_dailyLimitReached_sendsNothing() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(codeRepository.findFirstByUserIdOrderByIdDesc(1L)).thenReturn(Optional.empty());
        when(codeRepository.countByUserIdAndCreatedAtAfter(eq(1L), any())).thenReturn(5L);

        service.sendCode(EMAIL);

        verify(codeRepository, never()).save(any());
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void verifyCode_wrongCode_recordsFailure() {
        PasswordResetCode code = givenCode("123456", LocalDateTime.now().plusMinutes(10));

        assertThatThrownBy(() -> service.verifyCode(EMAIL, "000000"))
                .isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INVALID_RESET_CODE);
        assertThat(code.getFailedAttempts()).isEqualTo(1);
    }

    @Test
    void verifyCode_afterFiveFailures_expires() {
        PasswordResetCode code = givenCode("123456", LocalDateTime.now().plusMinutes(10));
        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> service.verifyCode(EMAIL, "000000")).isInstanceOf(ApiException.class);
        }

        // 맞는 번호를 넣어도 이미 무효
        assertThatThrownBy(() -> service.verifyCode(EMAIL, "123456"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.RESET_CODE_EXPIRED);
        assertThat(code.getFailedAttempts()).isEqualTo(5);
    }

    @Test
    void verifyCode_expired_throwsExpired() {
        givenCode("123456", LocalDateTime.now().minusSeconds(1));

        assertThatThrownBy(() -> service.verifyCode(EMAIL, "123456"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.RESET_CODE_EXPIRED);
    }

    @Test
    void verifyCode_unknownEmail_throwsInvalidCode() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.verifyCode(EMAIL, "123456"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INVALID_RESET_CODE);
    }

    @Test
    void verifyCode_socialOnlyAccount_throwsInvalidCode() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(User.ofSocialSignup(EMAIL, "nick", true)));

        assertThatThrownBy(() -> service.verifyCode(EMAIL, "123456"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INVALID_RESET_CODE);
        verify(codeRepository, never()).findFirstByUserIdOrderByIdDesc(any());
    }

    @Test
    void resetPassword_socialOnlyAccount_keepsNoPassword() {
        User socialUser = User.ofSocialSignup(EMAIL, "nick", true);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(socialUser));

        assertThatThrownBy(() -> service.resetPassword(EMAIL, "123456", "newPass!99"))
                .extracting(e -> ((ApiException) e).getErrorCode()).isEqualTo(ErrorCode.INVALID_RESET_CODE);
        assertThat(socialUser.getPassword()).isNull();
        verify(refreshTokenRepository, never()).deleteAllByUserId(any());
    }

    @Test
    void resetPassword_validCode_changesPasswordAndRevokesTokens() {
        givenCode("123456", LocalDateTime.now().plusMinutes(10));

        service.resetPassword(EMAIL, "123456", "newPass!99");

        assertThat(encoder.matches("newPass!99", user.getPassword())).isTrue();
        verify(codeRepository).deleteAllByUserId(1L);
        verify(refreshTokenRepository).deleteAllByUserId(1L);
    }

    private PasswordResetCode givenCode(String raw, LocalDateTime expiresAt) {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        PasswordResetCode code = PasswordResetCode.create(1L, encoder.encode(raw), expiresAt);
        when(codeRepository.findFirstByUserIdOrderByIdDesc(1L)).thenReturn(Optional.of(code));
        return code;
    }
}
