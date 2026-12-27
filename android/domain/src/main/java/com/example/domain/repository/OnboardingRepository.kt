package com.example.domain.repository

interface OnboardingRepository {
    // 이 기기에서 온보딩을 끝까지 봤는지. 앱을 지우면 초기화된다.
    fun isCompleted(): Boolean

    fun complete()
}
