package com.example.todowithspirits.feature.search.state

sealed interface SearchEvent {
    data object BackClicked : SearchEvent
    data object CloseClicked : SearchEvent
    data class InputChanged(val input: String) : SearchEvent
    data object Submitted : SearchEvent
    // 결과 목록 끝에 닿음
    data object LoadMore : SearchEvent
    // 공휴일은 할 일이 아니라 누를 수 없다.
    data class ItemClicked(val taskId: Long) : SearchEvent
}
