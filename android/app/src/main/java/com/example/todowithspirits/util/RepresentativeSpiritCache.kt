package com.example.todowithspirits.util

import com.example.domain.model.Spirit
import javax.inject.Inject
import javax.inject.Singleton

/*
스플래시에서 미리 받아 둔 대표 정령을 홈 화면에 넘겨주기 위한 앱 전역 보관소.
홈이 처음 그려질 때 정령이 늦게 나타나지 않도록 초기 상태로 쓴다.
로그아웃 후 다른 계정으로 들어와도 이전 정령이 보이지 않게 한 번 꺼내면 비운다.
*/
@Singleton
class RepresentativeSpiritCache @Inject constructor() {
    private var spirit: Spirit? = null

    fun put(spirit: Spirit) {
        this.spirit = spirit
    }

    fun take(): Spirit? = spirit.also { spirit = null }
}
