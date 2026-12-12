package com.example.todowithspirits.util

private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

internal fun isValidEmail(email: String) = EMAIL_REGEX.matches(email)

// 서버 PasswordPolicyValidator와 같은 규칙: 8~20자, 영문/숫자/특수문자 중 2가지 이상.
// 공백, 한글 등 그 외 문자는 허용하지 않는다.
private const val PASSWORD_SPECIAL_CHARACTERS = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~"

// 비밀번호 칸 아래에 보여줄 에러 문구. 규칙에 맞으면 null.
internal fun passwordFormatError(password: String): String? = when {
    password.length < 8 -> "비밀번호는 8자 이상이어야 합니다."
    !isValidPasswordFormat(password) -> "영문/숫자/특수문자 중 2가지 포함 20자 내"
    else -> null
}

internal fun isValidPasswordFormat(password: String): Boolean {
    if (password.length !in 8..20) return false

    val isAsciiLetter = { c: Char -> c in 'A'..'Z' || c in 'a'..'z' }
    val isAsciiDigit = { c: Char -> c in '0'..'9' }
    val isSpecial = { c: Char -> c in PASSWORD_SPECIAL_CHARACTERS }

    if (!password.all { isAsciiLetter(it) || isAsciiDigit(it) || isSpecial(it) }) return false

    val matchedTypeCount = listOf(
        password.any(isAsciiLetter),
        password.any(isAsciiDigit),
        password.any(isSpecial)
    ).count { it }

    return matchedTypeCount >= 2
}
