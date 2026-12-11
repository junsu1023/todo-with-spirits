package com.example.todowithspirits.alarm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.todowithspirits.MainActivity
import com.example.todowithspirits.R
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// 예약한 일정 알림이 울리면 알림을 띄우고, 다음 알람을 이어서 예약한다.
@AndroidEntryPoint
class TaskAlarmReceiver : BroadcastReceiver() {
    @Inject
    lateinit var taskAlarmScheduler: TaskAlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val title = intent.getStringExtra(EXTRA_TITLE)

        if (taskId != -1L && title != null) {
            showNotification(
                context = context,
                notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, taskId.toInt()),
                message = buildMessage(
                    context = context,
                    title = title,
                    minutes = intent.getIntExtra(EXTRA_MINUTES, 0),
                    isAllDay = intent.getBooleanExtra(EXTRA_IS_ALL_DAY, false)
                )
            )
        }

        val pendingResult = goAsync()
        taskAlarmScheduler.requestSync().invokeOnCompletion { pendingResult.finish() }
    }

    private fun showNotification(context: Context, notificationId: Int, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        createChannel(context)

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.task_alarm_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    // 서버 알림 목록과 같은 문구를 쓴다.
    private fun buildMessage(context: Context, title: String, minutes: Int, isAllDay: Boolean): String =
        if (isAllDay) {
            context.getString(R.string.task_alarm_message_all_day, title)
        } else {
            val time = if (minutes % 60 == 0) {
                context.getString(R.string.task_alarm_hours, minutes / 60)
            } else {
                context.getString(R.string.task_alarm_minutes, minutes)
            }
            context.getString(R.string.task_alarm_message, title, time)
        }

    companion object {
        private const val CHANNEL_ID = "task_alarm"
        private const val EXTRA_TASK_ID = "taskId"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_MINUTES = "minutes"
        private const val EXTRA_IS_ALL_DAY = "isAllDay"
        private const val EXTRA_NOTIFICATION_ID = "notificationId"

        fun intent(context: Context, reminder: TaskReminder): Intent =
            Intent(context, TaskAlarmReceiver::class.java)
                .putExtra(EXTRA_TASK_ID, reminder.taskId)
                .putExtra(EXTRA_TITLE, reminder.title)
                .putExtra(EXTRA_MINUTES, reminder.notificationMinutes)
                .putExtra(EXTRA_IS_ALL_DAY, reminder.isAllDay)
                // 반복 일정은 날짜마다 따로 뜨도록 날짜까지 넣어 만든다.
                .putExtra(EXTRA_NOTIFICATION_ID, (reminder.taskId * 31 + reminder.date.toEpochDay()).hashCode())
    }
}
