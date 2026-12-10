package com.oow.todowithspirit.domain.user;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 비밀번호 찾기 인증번호. 사용자당 가장 최근 1개만 유효하다.
 * 인증번호는 원문이 아닌 해시로 저장한다.
 */
@Entity
@Table(name = "password_reset_codes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PasswordResetCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "code_hash", nullable = false, length = 100)
    private String codeHash;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public static PasswordResetCode create(Long userId, String codeHash, LocalDateTime expiresAt) {
        PasswordResetCode prc = new PasswordResetCode();
        prc.userId = userId;
        prc.codeHash = codeHash;
        prc.failedAttempts = 0;
        prc.expiresAt = expiresAt;
        prc.createdAt = LocalDateTime.now();
        return prc;
    }

    public boolean isExpired() {
        return expiresAt.isBefore(LocalDateTime.now());
    }

    public boolean isLocked(int maxAttempts) {
        return failedAttempts >= maxAttempts;
    }

    public void recordFailure() {
        this.failedAttempts++;
    }
}
