package com.example.todowithspirits.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// 정령 속성별 도감 카드 색.
// TODO: 그라데이션 외의 색은 피그마에 접근하지 못해 스크린샷에서 뽑은 근사값이다. 피그마 색상 스타일이 정해지면 맞춘다.
@Immutable
data class SpiritElementColor(
    val border: Color, // 카드 바깥 테두리
    val frame: Color, // 테두리 안쪽 두꺼운 틀
    val gradientStops: List<Pair<Float, Color>>, // 카드 안쪽 배경 세로 그라데이션 (위 → 아래, 피그마 중지점)
    val accent: Color, // 닫기 아이콘, 라벨/혜택 문구, 진한 태그
    val accentLight: Color, // 연한 태그
    val traitFilled: Color, // 특성 경험치 아이콘의 찬 부분과 외곽선 (피그마 아이콘 색)
    val traitEmpty: Color // 특성 경험치 아이콘의 빈 부분
)

object SpiritElementColors {
    val nature = SpiritElementColor(
        border = Color(0xFFB2C3A7),
        frame = Color(0xFFE1EAC9),
        gradientStops = listOf(
            0.11f to Color(0xFFFFFFFF),
            0.53f to Color(0xFFFFFDDD),
            0.82f to Color(0xFFEAF7D3),
            1f to Color(0xFFCCDBBE)
        ),
        accent = Color(0xFF8AA17A),
        accentLight = Color(0xFFD0DEAA),
        traitFilled = Color(0xFF84A276),
        traitEmpty = Color(0xFFCDDEA4)
    )
    val wind = SpiritElementColor(
        border = Color(0xFFCC99B1),
        frame = Color(0xFFFCECF7),
        gradientStops = listOf(
            0.24f to Color(0xFFFFFFFF),
            0.69f to Color(0xFFFFF5F2),
            1f to Color(0xFFFBC9E9)
        ),
        accent = Color(0xFFC795AC),
        accentLight = Color(0xFFF3C6DD),
        traitFilled = Color(0xFFD08DAA),
        traitEmpty = Color(0xFFF5BCD5)
    )
    val water = SpiritElementColor(
        border = Color(0xFF82C0D2),
        frame = Color(0xFFEAF9FE),
        gradientStops = listOf(
            0.33f to Color(0xFFFFFFFF),
            0.69f to Color(0xFFEBFFFB),
            1f to Color(0xFFB9DFE7)
        ),
        accent = Color(0xFF6FB4C6),
        accentLight = Color(0xFFCFE0E7),
        traitFilled = Color(0xFF69BBCD),
        traitEmpty = Color(0xFFC7E0E7)
    )
    val fire = SpiritElementColor(
        border = Color(0xFFD97038),
        frame = Color(0xFFF7CDAF),
        gradientStops = listOf(
            0.33f to Color(0xFFFFFFFF),
            0.76f to Color(0xFFFFE9D2),
            1f to Color(0xFFFCA77D)
        ),
        accent = Color(0xFFD2642C),
        accentLight = Color(0xFFF4B98F),
        traitFilled = Color(0xFFE25B0F),
        traitEmpty = Color(0xFFFFB688)
    )
}
