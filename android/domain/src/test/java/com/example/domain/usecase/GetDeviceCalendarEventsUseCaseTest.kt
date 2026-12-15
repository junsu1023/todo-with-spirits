package com.example.domain.usecase

import com.example.domain.model.DeviceCalendarEvent
import com.example.domain.repository.DeviceCalendarRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class GetDeviceCalendarEventsUseCaseTest {
    private class FakeDeviceCalendarRepository(private val syncEnabled: Boolean) : DeviceCalendarRepository {
        var lastRange: Pair<LocalDate, LocalDate>? = null
        val event = DeviceCalendarEvent(
            eventId = 1,
            title = "회의",
            begin = LocalDateTime.of(2026, 12, 15, 10, 0),
            end = LocalDateTime.of(2026, 12, 15, 11, 0),
            isAllDay = false,
            calendarName = "내 캘린더"
        )

        override fun isSyncEnabled(): Boolean = syncEnabled
        override fun setSyncEnabled(enabled: Boolean) = error("not used")

        override suspend fun getEvents(from: LocalDate, to: LocalDate): Result<List<DeviceCalendarEvent>> {
            lastRange = from to to
            return Result.success(listOf(event))
        }
    }

    @Test fun requestsThreeMonthsBeforeToOneYearAfterToday() = runTest {
        val repository = FakeDeviceCalendarRepository(syncEnabled = true)

        val result = GetDeviceCalendarEventsUseCase(repository)(today = LocalDate.of(2026, 12, 15))

        assertEquals(LocalDate.of(2026, 9, 15) to LocalDate.of(2027, 12, 15), repository.lastRange)
        assertEquals(listOf(repository.event), result.getOrNull())
    }

    @Test fun requestsGivenRange() = runTest {
        val repository = FakeDeviceCalendarRepository(syncEnabled = true)
        val today = LocalDate.of(2026, 12, 15)

        GetDeviceCalendarEventsUseCase(repository)(from = today, to = today)

        assertEquals(today to today, repository.lastRange)
    }

    @Test fun multiDayEventOccursOnEveryDayUntilExclusiveEnd() {
        val event = DeviceCalendarEvent(
            eventId = 1,
            title = "여행",
            begin = LocalDateTime.of(2026, 12, 15, 0, 0),
            end = LocalDateTime.of(2026, 12, 18, 0, 0),
            isAllDay = true,
            calendarName = "내 캘린더"
        )

        assertEquals(
            listOf(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 16), LocalDate.of(2026, 12, 17)),
            event.dates
        )
        assertFalse(event.occursOn(LocalDate.of(2026, 12, 18)))
    }

    @Test fun returnsEmptyWithoutQueryingWhenSyncDisabled() = runTest {
        val repository = FakeDeviceCalendarRepository(syncEnabled = false)

        val result = GetDeviceCalendarEventsUseCase(repository)(today = LocalDate.of(2026, 12, 15))

        assertTrue(result.getOrThrow().isEmpty())
        assertEquals(null, repository.lastRange)
    }
}
