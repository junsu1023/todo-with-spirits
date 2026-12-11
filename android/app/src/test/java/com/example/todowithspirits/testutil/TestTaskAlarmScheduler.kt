package com.example.todowithspirits.testutil

import android.content.ContextWrapper
import com.example.domain.model.NotificationSetting
import com.example.domain.usecase.GetNotificationSettingUseCase
import com.example.domain.usecase.GetTaskCalendarUseCase
import com.example.domain.usecase.RestoreSessionUseCase
import com.example.todowithspirits.alarm.TaskAlarmScheduler

// ViewModel 테스트용 TaskAlarmScheduler.
// FakeAuthRepository.restoreSession()에서 멈추므로 AlarmManager까지 가지 않는다.
fun testTaskAlarmScheduler(): TaskAlarmScheduler = TaskAlarmScheduler(
    context = ContextWrapper(null),
    restoreSessionUseCase = RestoreSessionUseCase(FakeAuthRepository()),
    getTaskCalendarUseCase = GetTaskCalendarUseCase(FakeTaskRepository()),
    getNotificationSettingUseCase = GetNotificationSettingUseCase(
        FakeNotificationSettingRepository(
            NotificationSetting(
                reminderEnabled = true,
                postponedTaskEnabled = true,
                routineReminderEnabled = true,
                streakSaveEnabled = true,
                nightPushEnabled = true
            )
        )
    )
)
