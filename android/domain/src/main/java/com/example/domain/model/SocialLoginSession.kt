package com.example.domain.model

data class SocialLoginSession(
    val userId: Long,
    val email: String?,
    val nickname: String,
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val isNewUser: Boolean // 이번 로그인으로 가입한 계정이면 true. 첫 정령 선택 화면으로 보낸다
)
