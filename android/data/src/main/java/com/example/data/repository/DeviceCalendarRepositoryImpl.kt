package com.example.data.repository

import com.example.data.datasource.DeviceCalendarLocalDataSource
import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.repository.DeviceCalendarRepository
import java.time.LocalDate

class DeviceCalendarRepositoryImpl(
    private val deviceCalendarLocalDataSource: DeviceCalendarLocalDataSource
) : DeviceCalendarRepository {
    override fun isSyncEnabled(): Boolean =
        deviceCalendarLocalDataSource.isSyncEnabled() && deviceCalendarLocalDataSource.hasReadPermission()

    override fun setSyncEnabled(enabled: Boolean) = deviceCalendarLocalDataSource.setSyncEnabled(enabled)

    override suspend fun getEvents(from: LocalDate, to: LocalDate): Result<List<DeviceCalendarEvent>> =
        deviceCalendarLocalDataSource.getEvents(from, to)
}
