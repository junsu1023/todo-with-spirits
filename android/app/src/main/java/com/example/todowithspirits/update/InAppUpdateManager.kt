package com.example.todowithspirits.update

import android.app.Activity
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.core.tag.TAG
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

// 플레이 스토어 인앱 업데이트.
// 평소에는 앱을 쓰는 동안 내려받는 유연한 업데이트를 띄우고, 다 받으면 재시작 팝업으로 설치를 묻는다.
// Play Console 배포 시 우선순위(inAppUpdatePriority)를 4 이상으로 준 버전은 끝나야 앱을 쓸 수 있는 즉시 업데이트를 띄운다.
// 스토어에서 받은 앱에서만 동작하므로 로컬 디버그 빌드에서는 확인이 실패하고 아무것도 뜨지 않는다.
class InAppUpdateManager(private val activity: ComponentActivity) : DefaultLifecycleObserver {
    // Activity 생성자 시점에는 Context가 붙기 전이라 처음 쓸 때(onCreate 이후) 만든다.
    private val appUpdateManager by lazy { AppUpdateManagerFactory.create(activity) }

    // 유연한 업데이트를 다 받아 재시작만 남은 상태. 재시작 팝업 표시에 쓴다.
    var isUpdateDownloaded by mutableStateOf(false)
        private set

    private val updateLauncher = activity.registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        // 사용자가 거절해도 다음 실행 때 다시 묻는다.
        if (result.resultCode != Activity.RESULT_OK) {
            Log.d(TAG, "in-app update not accepted: ${result.resultCode}")
        }
    }

    private val installStateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) isUpdateDownloaded = true
    }

    init {
        activity.lifecycle.addObserver(this)
    }

    override fun onCreate(owner: LifecycleOwner) {
        appUpdateManager.registerListener(installStateListener)
        checkForUpdate()
    }

    // 재시작 팝업을 닫고 나갔다 오거나, 즉시 업데이트 도중 앱을 벗어났다 돌아온 경우를 이어 처리한다.
    override fun onResume(owner: LifecycleOwner) {
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED -> isUpdateDownloaded = true
                    info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS ->
                        startUpdate(info, AppUpdateType.IMMEDIATE)
                }
            }
    }

    override fun onDestroy(owner: LifecycleOwner) {
        appUpdateManager.unregisterListener(installStateListener)
    }

    fun dismissDownloadedDialog() {
        isUpdateDownloaded = false
    }

    // 받아 둔 업데이트를 설치하고 앱을 다시 시작한다.
    fun completeUpdate() {
        isUpdateDownloaded = false
        appUpdateManager.completeUpdate()
    }

    private fun checkForUpdate() {
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                if (info.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE) return@addOnSuccessListener

                val updateType = if (info.updatePriority() >= ImmediateUpdatePriority) {
                    AppUpdateType.IMMEDIATE
                } else {
                    AppUpdateType.FLEXIBLE
                }
                startUpdate(info, updateType)
            }
            .addOnFailureListener { Log.e(TAG, "checkForUpdate failed!", it) }
    }

    private fun startUpdate(info: AppUpdateInfo, @AppUpdateType updateType: Int) {
        if (!info.isUpdateTypeAllowed(updateType)) return

        appUpdateManager.startUpdateFlowForResult(
            info,
            updateLauncher,
            AppUpdateOptions.newBuilder(updateType).build()
        )
    }

    private companion object {
        const val ImmediateUpdatePriority = 4
    }
}
