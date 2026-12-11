package com.example.todowithspirits.feature.starter.state

sealed interface StarterSpiritEffect {
    data object NavigateToHome : StarterSpiritEffect
}
