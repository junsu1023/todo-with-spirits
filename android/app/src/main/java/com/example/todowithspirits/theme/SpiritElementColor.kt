package com.example.todowithspirits.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// 정령 속성별 도감 카드 색.
// TODO: 피그마에 접근하지 못해 스크린샷에서 뽑은 근사값이다. 피그마 색상 스타일이 정해지면 맞춘다.
@Immutable
data class SpiritElementColor(
    val border: Color, // 카드 바깥 테두리
    val frame: Color, // 테두리 안쪽 두꺼운 틀
    val gradientMiddle: Color, // 카드 안쪽 배경 세로 그라데이션 (흰색 → 중간 → 아래)
    val gradientBottom: Color,
    val accent: Color, // 닫기 아이콘, 라벨/혜택 문구, 진한 태그, 채워진 특성 아이콘
    val accentLight: Color // 연한 태그, 빈 특성 아이콘
)

object SpiritElementColors {
    val nature = SpiritElementColor(
        border = Color(0xFFB2C3A7),
        frame = Color(0xFFE1EAC9),
        gradientMiddle = Color(0xFFFFFDE9),
        gradientBottom = Color(0xFFD6E1C6),
        accent = Color(0xFF8AA17A),
        accentLight = Color(0xFFD0DEAA)
    )
    val wind = SpiritElementColor(
        border = Color(0xFFCC99B1),
        frame = Color(0xFFFCECF7),
        gradientMiddle = Color(0xFFFFF5F2),
        gradientBottom = Color(0xFFFBC9E9),
        accent = Color(0xFFC795AC),
        accentLight = Color(0xFFF3C6DD)
    )
    val water = SpiritElementColor(
        border = Color(0xFF82C0D2),
        frame = Color(0xFFEAF9FE),
        gradientMiddle = Color(0xFFF5FFFC),
        gradientBottom = Color(0xFFC1DEE6),
        accent = Color(0xFF6FB4C6),
        accentLight = Color(0xFFCFE0E7)
    )
    val fire = SpiritElementColor(
        border = Color(0xFFD97038),
        frame = Color(0xFFF7CDAF),
        gradientMiddle = Color(0xFFFDF4EA),
        gradientBottom = Color(0xFFEFAD87),
        accent = Color(0xFFD2642C),
        accentLight = Color(0xFFF4B98F)
    )
}
