package com.example.todowithspirits.util

import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.model.Spirit
import com.example.domain.model.TaskSummary
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 홈으로 가기 전에 미리 받아 둔 홈 첫 화면 데이터. 받지 못한 항목은 null이고 홈에서 다시 받는다.
 *
 * @property date 일정을 받은 날짜. 홈에 들어갈 때 날짜가 바뀌었으면 일정은 쓰지 않는다.
 */
data class HomePreload(
    val date: LocalDate,
    val spirit: Spirit? = null,
    val todayTasks: List<TaskSummary>? = null,
    val deviceEvents: List<DeviceCalendarEvent>? = null
)

/*
스플래시·첫 정령 선택에서 미리 받아 둔 홈 데이터를 홈 화면에 넘겨주기 위한 앱 전역 보관소.
홈이 처음 그려질 때 정령과 오늘 일정이 늦게 나타나지 않도록 초기 상태로 쓴다.
로그아웃 후 다른 계정으로 들어와도 이전 데이터가 보이지 않게 한 번 꺼내면 비운다.
*/
@Singleton
class HomePreloadCache @Inject constructor() {
    private var preload: HomePreload? = null

    fun put(preload: HomePreload) {
        this.preload = preload
    }

    fun take(): HomePreload? = preload.also { preload = null }
}
