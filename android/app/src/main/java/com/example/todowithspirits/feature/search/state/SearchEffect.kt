package com.example.todowithspirits.feature.search.state

sealed interface SearchEffect {
    data object NavigateBack : SearchEffect
    data class NavigateToEditTask(val taskId: Long) : SearchEffect
}
