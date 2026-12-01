package com.example.todowithspirits.feature.alarm.state

sealed interface AlarmEvent {
    // 상단 뒤로가기와 시스템 뒤로가기
    data object BackClicked : AlarmEvent
    data object SettingClicked : AlarmEvent
    // 목록 끝 근처까지 스크롤했을 때. 다음 페이지가 있으면 이어서 불러온다.
    data object ListEndReached : AlarmEvent
}
