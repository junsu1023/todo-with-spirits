package com.example.todowithspirits.feature.starter.state

sealed interface StarterSpiritEvent {
    data class SpiritSelected(val slot: Int) : StarterSpiritEvent
    data object ConfirmClicked : StarterSpiritEvent
    data object RetryClicked : StarterSpiritEvent
}
