package com.example.domain.usecase

import com.example.domain.repository.DeviceCalendarRepository
import javax.inject.Inject

class GetDeviceCalendarSyncEnabledUseCase @Inject constructor(
    private val deviceCalendarRepository: DeviceCalendarRepository
) {
    operator fun invoke(): Boolean = deviceCalendarRepository.isSyncEnabled()
}
