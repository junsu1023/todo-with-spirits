package com.example.data.datasource

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract.Calendars
import android.provider.CalendarContract.Instances
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.example.domain.model.DeviceCalendarEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton

// 기기 캘린더(Calendar Provider)를 읽는다. 삼성캘린더·구글 캘린더 등 기기에 연결된 캘린더가 모두 여기에 모인다.
// 연동 on/off만 기기에 저장하고 일정은 저장하지 않는다.
@Singleton
class DeviceCalendarLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isSyncEnabled(): Boolean = prefs.getBoolean(KEY_SYNC_ENABLED, false)

    fun setSyncEnabled(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_SYNC_ENABLED, enabled) }
    }

    fun hasReadPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    suspend fun getEvents(from: LocalDate, to: LocalDate): Result<List<DeviceCalendarEvent>> = withContext(Dispatchers.IO) {
        runCatching {
            val calendarIds = queryVisibleCalendarIds()
            if (calendarIds.isEmpty()) return@runCatching emptyList()

            val zone = ZoneId.systemDefault()
            val uri = Instances.CONTENT_URI.buildUpon().also {
                ContentUris.appendId(it, from.atStartOfDay(zone).toInstant().toEpochMilli())
                ContentUris.appendId(it, to.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli())
            }.build()

            context.contentResolver.query(
                uri,
                INSTANCE_PROJECTION,
                "${Instances.CALENDAR_ID} IN (${calendarIds.joinToString()})",
                null,
                "${Instances.BEGIN} ASC"
            )?.use { cursor ->
                buildList {
                    while (cursor.moveToNext()) {
                        val isAllDay = cursor.getInt(4) == 1
                        // 종일 일정의 시각은 UTC 자정 기준으로 저장된다.
                        val eventZone = if (isAllDay) ZoneOffset.UTC else zone
                        add(
                            DeviceCalendarEvent(
                                eventId = cursor.getLong(0),
                                title = cursor.getString(1).orEmpty(),
                                begin = cursor.getLong(2).toLocalDateTime(eventZone),
                                end = cursor.getLong(3).toLocalDateTime(eventZone),
                                isAllDay = isAllDay,
                                calendarName = cursor.getString(5).orEmpty()
                            )
                        )
                    }
                }
            }.orEmpty()
        }
    }

    // 캘린더 앱에서 켜 둔 캘린더 중 공휴일 캘린더를 뺀 id 목록
    private fun queryVisibleCalendarIds(): List<Long> =
        context.contentResolver.query(
            Calendars.CONTENT_URI,
            CALENDAR_PROJECTION,
            "${Calendars.VISIBLE} = 1",
            null,
            null
        )?.use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    val accountType = cursor.getString(1).orEmpty()
                    val ownerAccount = cursor.getString(2).orEmpty()
                    if (!isHolidayCalendar(accountType, ownerAccount)) add(cursor.getLong(0))
                }
            }
        }.orEmpty()

    // 구글 공휴일 캘린더는 "...#holiday@group.v.calendar.google.com", 삼성 공휴일 캘린더는 계정 유형에 holiday가 들어간다.
    private fun isHolidayCalendar(accountType: String, ownerAccount: String): Boolean =
        accountType.contains(HOLIDAY, ignoreCase = true) || ownerAccount.contains("#$HOLIDAY@", ignoreCase = true)

    private fun Long.toLocalDateTime(zone: ZoneId): LocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(this), zone)

    private companion object {
        const val PREFS_NAME = "device_calendar"
        const val KEY_SYNC_ENABLED = "sync_enabled"
        const val HOLIDAY = "holiday"

        val CALENDAR_PROJECTION = arrayOf(Calendars._ID, Calendars.ACCOUNT_TYPE, Calendars.OWNER_ACCOUNT)

        val INSTANCE_PROJECTION = arrayOf(
            Instances.EVENT_ID,
            Instances.TITLE,
            Instances.BEGIN,
            Instances.END,
            Instances.ALL_DAY,
            Instances.CALENDAR_DISPLAY_NAME
        )
    }
}
