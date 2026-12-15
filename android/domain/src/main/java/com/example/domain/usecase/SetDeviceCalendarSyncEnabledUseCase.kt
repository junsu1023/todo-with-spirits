package com.example.domain.usecase

import com.example.domain.repository.DeviceCalendarRepository
import javax.inject.Inject

class SetDeviceCalendarSyncEnabledUseCase @Inject constructor(
    private val deviceCalendarRepository: DeviceCalendarRepository
) {
    operator fun invoke(enabled: Boolean) = deviceCalendarRepository.setSyncEnabled(enabled)
}
