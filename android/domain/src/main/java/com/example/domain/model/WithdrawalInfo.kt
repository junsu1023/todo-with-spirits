package com.example.domain.model

// 회원탈퇴 화면에 보여줄 정보. 정령이 없으면 spiritId, spiritName은 null이고 imageUrl은 기본 정령의 슬픈 표정이다.
data class WithdrawalInfo(
    val nickname: String,
    val spiritId: Long?,
    val spiritName: String?,
    val imageKey: String?, // 대표 정령 종류의 슬픈 표정 에셋 키
    val imageUrl: String?
)
