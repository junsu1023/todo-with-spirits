package com.example.domain.usecase

import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.repository.DeviceCalendarRepository
import java.time.LocalDate
import javax.inject.Inject

// 기기 캘린더 일정을 불러온다. 기본 범위는 오늘 기준 최근 3개월 ~ 1년 후다. 연동이 꺼져 있으면 빈 목록이다.
// 서버에 저장하지 않으므로 화면에 들어올 때마다 다시 불러온다.
class GetDeviceCalendarEventsUseCase @Inject constructor(
    private val deviceCalendarRepository: DeviceCalendarRepository
) {
    suspend operator fun invoke(
        today: LocalDate = LocalDate.now(),
        from: LocalDate = today.minusMonths(PAST_MONTHS),
        to: LocalDate = today.plusYears(FUTURE_YEARS)
    ): Result<List<DeviceCalendarEvent>> {
        if (!deviceCalendarRepository.isSyncEnabled()) return Result.success(emptyList())

        return deviceCalendarRepository.getEvents(from, to)
    }

    private companion object {
        const val PAST_MONTHS = 3L
        const val FUTURE_YEARS = 1L
    }
}
