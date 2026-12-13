package com.example.todowithspirits.testutil

import com.example.domain.model.LoginType
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import java.time.LocalDateTime

// 대표 정령 유무로 첫 정령 고르기 화면 이동을 검증할 때 쓰는 프로필
fun testUserProfile(representativeSpiritId: Long? = 10L) = UserProfile(
    userId = 1,
    email = "a@b.com",
    emailVerificationStatus = "VERIFIED",
    loginType = LoginType.LOCAL,
    nickname = "정령",
    premium = false,
    provider = null,
    representativeSpiritId = representativeSpiritId,
    role = UserRole.USER,
    createdAt = LocalDateTime.of(2026, 11, 22, 0, 0)
)
