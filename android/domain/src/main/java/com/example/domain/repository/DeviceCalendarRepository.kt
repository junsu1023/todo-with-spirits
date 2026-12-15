package com.example.domain.repository

import com.example.domain.model.DeviceCalendarEvent
import java.time.LocalDate

interface DeviceCalendarRepository {
    // 연동을 켰고 캘린더 권한도 있을 때만 true다. (설정에서 권한을 끄면 false)
    fun isSyncEnabled(): Boolean

    fun setSyncEnabled(enabled: Boolean)

    // [from, to] 날짜에 걸친 일정. 공휴일 캘린더는 제외한다.
    suspend fun getEvents(from: LocalDate, to: LocalDate): Result<List<DeviceCalendarEvent>>
}
