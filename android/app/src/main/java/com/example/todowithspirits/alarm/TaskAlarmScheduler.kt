package com.example.todowithspirits.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.core.auth.TokenHolder
import com.example.core.tag.TAG
import com.example.domain.model.NotificationSetting
import com.example.domain.model.TaskSummary
import com.example.domain.usecase.GetNotificationSettingUseCase
import com.example.domain.usecase.GetTaskCalendarUseCase
import com.example.domain.usecase.RestoreSessionUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/*
일정 알림(마감 N분 전)을 AlarmManager로 예약하는 저장소.
서버는 알림을 알림 목록에만 저장하고 기기로 보내지 않으므로, 앱이 앞으로 며칠 치 일정을 받아 직접 예약한다.
알람은 슬롯(requestCode 0 ~ MAX_ALARMS - 1)에 담아, 다시 맞출 때 슬롯을 모두 지우고 새로 채운다.
그래서 지워졌거나 완료된 일정의 알람이 따로 저장해 두지 않아도 남지 않는다.
*/
@Singleton
class TaskAlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val restoreSessionUseCase: RestoreSessionUseCase,
    private val getTaskCalendarUseCase: GetTaskCalendarUseCase,
    private val getNotificationSettingUseCase: GetNotificationSettingUseCase
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()
    private val alarmManager by lazy { context.getSystemService(AlarmManager::class.java) }

    // 일정이 바뀌거나, 로그인 상태·알림 설정이 바뀌거나, 알람이 울렸을 때 호출한다.
    fun requestSync(): Job = scope.launch {
        syncMutex.withLock { sync() }
    }

    private suspend fun sync() {
        // 앱 화면 없이(재부팅, 알람) 프로세스가 떴다면 AuthInterceptor가 부트스트랩 완료를 기다리므로, 복원 후 완료를 알린다.
        val isLoggedIn = runCatching { restoreSessionUseCase() }.getOrDefault(false)
        TokenHolder.markBootstrapCompleted()

        if (!isLoggedIn) {
            cancelAll()
            return
        }

        val today = LocalDate.now()
        val calendar = getTaskCalendarUseCase(today, today.plusDays(SYNC_DAYS)).getOrElse {
            // 불러오지 못하면 이미 예약한 알람을 그대로 둔다.
            Log.e(TAG, "task alarm sync failed!", it)
            return
        }
        // 설정이 없거나 불러오지 못하면 서버와 같이 모두 켜진 것으로 본다.
        val setting = getNotificationSettingUseCase().getOrNull()
        val now = LocalDateTime.now()

        val reminders = calendar.items
            .mapNotNull { it.toReminder(setting) }
            .filter { it.notifyAt.isAfter(now) }
            .sortedBy { it.notifyAt }
            .take(MAX_ALARMS)

        cancelAll()
        reminders.forEachIndexed { slot, reminder -> schedule(slot, reminder) }
        Log.d(TAG, "task alarm sync: scheduled ${reminders.size}")
    }

    private fun schedule(slot: Int, reminder: TaskReminder) {
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            slot,
            TaskAlarmReceiver.intent(context, reminder),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAtMillis = reminder.notifyAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        // 정확한 알람 권한이 없으면(Android 12+) 시스템이 조금 늦출 수 있는 알람으로 예약한다.
        if (canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun cancelAll() {
        repeat(MAX_ALARMS) { slot ->
            PendingIntent.getBroadcast(
                context,
                slot,
                Intent(context, TaskAlarmReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )?.let {
                alarmManager.cancel(it)
                it.cancel()
            }
        }
    }

    private fun canScheduleExactAlarms(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    companion object {
        // 오늘부터 며칠 뒤까지 예약할지. 그 뒤 일정은 이후 동기화(앱 실행, 알람 울림 등) 때 예약된다.
        private const val SYNC_DAYS = 7L
        private const val MAX_ALARMS = 50
    }
}

data class TaskReminder(
    val taskId: Long,
    val title: String,
    val date: LocalDate,
    val notifyAt: LocalDateTime,
    val notificationMinutes: Int,
    // 시간을 지정하지 않은 일정이면 23:59:59 마감 기준으로 울린다.
    val isAllDay: Boolean
)

// 서버 TaskReminderScheduler와 같은 규칙: 미완료, 알림 설정 있음, 단발성은 리마인드 / 반복은 루틴 알림 설정을 따른다.
private fun TaskSummary.toReminder(setting: NotificationSetting?): TaskReminder? {
    val minutes = notificationMinutes ?: return null
    if (isCompleted) return null

    val isRepeating = repeatType != null && repeatType != "NONE"
    val isEnabled = when {
        setting == null -> true
        isRepeating -> setting.routineReminderEnabled
        else -> setting.reminderEnabled
    }
    if (!isEnabled) return null

    val deadline = if (isAllDay || endTime == null) ALL_DAY_END_TIME else endTime
    return TaskReminder(
        taskId = taskId,
        title = title,
        date = occurrenceDate,
        notifyAt = occurrenceDate.atTime(deadline).minusMinutes(minutes.toLong()),
        notificationMinutes = minutes,
        isAllDay = isAllDay || endTime == null
    )
}

private val ALL_DAY_END_TIME: LocalTime = LocalTime.of(23, 59, 59)
