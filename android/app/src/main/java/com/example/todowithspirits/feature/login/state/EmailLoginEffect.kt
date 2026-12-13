package com.example.todowithspirits.feature.login.state

sealed interface EmailLoginEffect {
    data object NavigateBack : EmailLoginEffect
    data object NavigateToHome : EmailLoginEffect
    data object NavigateToStarterSpirit : EmailLoginEffect // 대표 정령이 없는 계정
    data object NavigateToFindPassword : EmailLoginEffect
}
