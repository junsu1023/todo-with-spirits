package com.example.todowithspirits

import android.app.ActivityManager
import android.app.Application
import android.os.Build
import android.os.Process
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import com.example.todowithspirits.alarm.TaskAlarmScheduler
import com.example.todowithspirits.util.TaskRefreshBus
import com.example.todowithspirits.widget.TodoWidgetRepository
import com.kakao.sdk.common.KakaoSdk
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltAndroidApp
class SpiritsTodoApplication : Application(), ImageLoaderFactory {
    @Inject
    lateinit var taskRefreshBus: TaskRefreshBus

    @Inject
    lateinit var todoWidgetRepository: TodoWidgetRepository

    @Inject
    lateinit var taskAlarmScheduler: TaskAlarmScheduler

    private val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()

        KakaoSdk.init(this, BuildConfig.KAKAO_NATIVE_APP_KEY)

        // 위젯과 일정 알림은 메인 프로세스에서만 갱신한다. (숲 화면은 별도 프로세스 ":forest"로 뜬다)
        if (isMainProcess()) {
            taskAlarmScheduler.requestSync()

            // 앱 / 위젯 어디서든 일정이 바뀌면 홈 화면 위젯과 일정 알림도 다시 맞춘다.
            taskRefreshBus.events
                .onEach {
                    todoWidgetRepository.requestUpdate()
                    taskAlarmScheduler.requestSync()
                }
                .launchIn(applicationScope)
        }
    }

    // AsyncImage가 쓰는 기본 ImageLoader. 서버 정령 이미지가 SVG라 SVG 디코더를 붙인다. (PNG 등은 그대로 처리)
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .components { add(SvgDecoder.Factory()) }
        .build()

    private fun isMainProcess(): Boolean {
        val processName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getProcessName()
        } else {
            getSystemService(ActivityManager::class.java)
                ?.runningAppProcesses
                ?.find { it.pid == Process.myPid() }
                ?.processName
        }

        return processName == null || processName == packageName
    }
}
