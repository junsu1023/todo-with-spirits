package com.example.data.response

// 회원탈퇴 화면 정보. 정령이 하나도 없으면 spiritId, spiritName은 null이고 image는 기본 정령의 슬픈 표정이다.
data class WithdrawalInfoResponse(
    val nickname: String,
    val spiritId: Long?,
    val spiritName: String?,
    val image: AssetResponse?
)
