package com.example.todowithspirits.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// 재부팅, 앱 업데이트, 시간·시간대 변경, 정확한 알람 권한 변경 시 예약된 알람이 사라지거나 어긋나므로 다시 예약한다.
@AndroidEntryPoint
class TaskAlarmRescheduleReceiver : BroadcastReceiver() {
    @Inject
    lateinit var taskAlarmScheduler: TaskAlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        taskAlarmScheduler.requestSync().invokeOnCompletion { pendingResult.finish() }
    }
}
