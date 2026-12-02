package com.example.todowithspirits.feature.wardrobe.state

sealed interface WardrobeEffect {
    data object NavigateBack : WardrobeEffect
}
