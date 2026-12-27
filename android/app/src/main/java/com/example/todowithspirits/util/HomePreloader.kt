package com.example.todowithspirits.util

import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.model.Spirit
import com.example.domain.model.TaskSummary
import com.example.domain.usecase.GetCurrentSpiritUseCase
import com.example.domain.usecase.GetDeviceCalendarEventsUseCase
import com.example.domain.usecase.GetTaskCalendarUseCase
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

/*
홈에 들어가자마자 정령과 오늘 일정이 보이도록 대표 정령(이미지 포함)·오늘 일정·오늘의 기기 캘린더 일정을 함께 받아 둔다.
홈으로 가기 직전 화면(스플래시, 첫 정령 선택)이 로딩 중에 호출한다.
네트워크가 느려도 이전 화면에 묶여 있지 않게 시간을 제한하고, 그때까지 받은 것만 넘긴다. 못 받은 것은 홈에서 다시 받는다.
*/
class HomePreloader @Inject constructor(
    private val getCurrentSpiritUseCase: GetCurrentSpiritUseCase,
    private val getTaskCalendarUseCase: GetTaskCalendarUseCase,
    private val getDeviceCalendarEventsUseCase: GetDeviceCalendarEventsUseCase,
    private val homePreloadCache: HomePreloadCache,
    private val spiritImagePrefetcher: SpiritImagePrefetcher
) {
    suspend fun preload() {
        val today = LocalDate.now()
        var spirit: Spirit? = null
        var todayTasks: List<TaskSummary>? = null
        var deviceEvents: List<DeviceCalendarEvent>? = null

        withTimeoutOrNull(PreloadTimeout) {
            coroutineScope {
                launch {
                    spirit = getCurrentSpiritUseCase().getOrNull()
                    spirit?.imageUrl?.let { spiritImagePrefetcher.prefetch(it) }
                }
                launch { todayTasks = getTaskCalendarUseCase(today, today).getOrNull()?.items }
                launch { deviceEvents = getDeviceCalendarEventsUseCase(from = today, to = today).getOrNull() }
            }
        }

        homePreloadCache.put(HomePreload(today, spirit, todayTasks, deviceEvents))
    }

    private companion object {
        val PreloadTimeout = 5.seconds
    }
}
