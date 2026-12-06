package com.example.todowithspirits.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.todowithspirits.R

// 앱 전체 기본 폰트. 피그마의 모든 텍스트가 Pretendard다.
val Pretendard = FontFamily(
    Font(R.font.pretendard_light, FontWeight.Light),
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_medium, FontWeight.Medium),
    Font(R.font.pretendard_semibold, FontWeight.SemiBold),
    Font(R.font.pretendard_bold, FontWeight.Bold)
)

// Material 컴포넌트(버튼, 다이얼로그 등)가 쓰는 기본 글꼴도 Pretendard로 맞춘다. 크기·굵기는 Material 기본값 그대로.
val Typography = Typography().run {
    Typography(
        displayLarge = displayLarge.copy(fontFamily = Pretendard),
        displayMedium = displayMedium.copy(fontFamily = Pretendard),
        displaySmall = displaySmall.copy(fontFamily = Pretendard),
        headlineLarge = headlineLarge.copy(fontFamily = Pretendard),
        headlineMedium = headlineMedium.copy(fontFamily = Pretendard),
        headlineSmall = headlineSmall.copy(fontFamily = Pretendard),
        titleLarge = titleLarge.copy(fontFamily = Pretendard),
        titleMedium = titleMedium.copy(fontFamily = Pretendard),
        titleSmall = titleSmall.copy(fontFamily = Pretendard),
        bodyLarge = bodyLarge.copy(fontFamily = Pretendard),
        bodyMedium = bodyMedium.copy(fontFamily = Pretendard),
        bodySmall = bodySmall.copy(fontFamily = Pretendard),
        labelLarge = labelLarge.copy(fontFamily = Pretendard),
        labelMedium = labelMedium.copy(fontFamily = Pretendard),
        labelSmall = labelSmall.copy(fontFamily = Pretendard)
    )
}
