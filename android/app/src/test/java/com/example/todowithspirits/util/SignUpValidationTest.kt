package com.example.todowithspirits.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// 비밀번호 규칙이 서버 PasswordPolicyValidator와 같은지 검증한다.
class SignUpValidationTest {
    @Test fun lengthMustBeBetween8And20() {
        assertFalse(isValidPasswordFormat("abc1234"))
        assertTrue(isValidPasswordFormat("abc12345"))
        assertTrue(isValidPasswordFormat("abcdefghij1234567890"))
        assertFalse(isValidPasswordFormat("abcdefghij12345678901"))
    }

    @Test fun requiresTwoCharacterTypes() {
        assertFalse(isValidPasswordFormat("abcdefgh"))
        assertFalse(isValidPasswordFormat("12345678"))
        assertTrue(isValidPasswordFormat("abcdefg!"))
        assertTrue(isValidPasswordFormat("1234567!"))
    }

    @Test fun shortPasswordShowsLengthErrorFirst() {
        assertEquals("비밀번호는 8자 이상이어야 합니다.", passwordFormatError("abc"))
        assertEquals("영문/숫자/특수문자 중 2가지 포함 20자 내", passwordFormatError("abcdefgh"))
        assertNull(passwordFormatError("abc12345"))
    }

    @Test fun rejectsSpaceAndNonAsciiCharacters() {
        assertFalse(isValidPasswordFormat("abc 12345"))
        assertFalse(isValidPasswordFormat("비밀번호abc123"))
    }
}
