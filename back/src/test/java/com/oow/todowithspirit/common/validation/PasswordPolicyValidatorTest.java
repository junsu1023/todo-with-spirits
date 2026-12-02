package com.oow.todowithspirit.common.validation;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordPolicyValidatorTest {

    private final PasswordPolicyValidator validator = new PasswordPolicyValidator();

    @ParameterizedTest
    @ValueSource(strings = {
            "abcd1234",             // 영문 + 숫자
            "abcd!@#$",             // 영문 + 특수문자
            "1234!@#$",             // 숫자 + 특수문자
            "Abc123!@",             // 3가지 모두
            "a1b2c3d4e5f6g7h8i9j0", // 20자
    })
    void valid(String password) {
        assertThat(validator.isValid(password, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abcdefgh",              // 영문만
            "12345678",              // 숫자만
            "!@#$%^&*",              // 특수문자만
            "abc123",                // 8자 미만
            "a1b2c3d4e5f6g7h8i9j0k", // 21자
            "abcd 1234",             // 공백
            "비밀번호abcd1234",        // 한글
    })
    void invalid(String password) {
        assertThat(validator.isValid(password, null)).isFalse();
    }

    @org.junit.jupiter.api.Test
    void nullIsLeftToNotBlank() {
        assertThat(validator.isValid(null, null)).isTrue();
    }
}
