package com.example.todowithspirits.feature.onboarding.state

sealed interface OnboardingEvent {
    data object StartClicked : OnboardingEvent
}
