package com.example.todowithspirits.testutil

import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.repository.DeviceCalendarRepository
import java.time.LocalDate

// 기기 캘린더 연동 테스트용 DeviceCalendarRepository 더블. hasPermission으로 권한 유무를 흉내낸다.
class FakeDeviceCalendarRepository(
    var savedSyncEnabled: Boolean = false,
    var hasPermission: Boolean = true,
    private val events: List<DeviceCalendarEvent> = emptyList()
) : DeviceCalendarRepository {
    override fun isSyncEnabled(): Boolean = savedSyncEnabled && hasPermission

    override fun setSyncEnabled(enabled: Boolean) {
        savedSyncEnabled = enabled
    }

    // 실제 기기 캘린더처럼 [from, to]에 걸친 일정만 돌려준다.
    override suspend fun getEvents(from: LocalDate, to: LocalDate): Result<List<DeviceCalendarEvent>> =
        Result.success(events.filter { event -> event.dates.any { !it.isBefore(from) && !it.isAfter(to) } })
}
