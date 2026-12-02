package com.example.todowithspirits.feature.wardrobe.state

import com.example.todowithspirits.feature.wardrobe.model.WardrobeTab

sealed interface WardrobeEvent {
    data object BackClicked : WardrobeEvent
    data object StoreClicked : WardrobeEvent
    data object ResetClicked : WardrobeEvent
    data object ConfirmClicked : WardrobeEvent
    data class TabSelected(val tab: WardrobeTab) : WardrobeEvent
    data object NoneClicked : WardrobeEvent
    data class ItemClicked(val itemId: Long) : WardrobeEvent
    data class FavoriteToggled(val itemId: Long) : WardrobeEvent
}
