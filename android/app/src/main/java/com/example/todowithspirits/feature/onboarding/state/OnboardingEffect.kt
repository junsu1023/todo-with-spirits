package com.example.todowithspirits.feature.onboarding.state

sealed interface OnboardingEffect {
    data object NavigateToLogin : OnboardingEffect
}
