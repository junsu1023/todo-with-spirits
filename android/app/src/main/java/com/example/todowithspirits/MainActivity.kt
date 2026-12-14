package com.example.todowithspirits

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.res.stringResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.todowithspirits.component.ConfirmDialog
import com.example.todowithspirits.theme.SpiritTodoTheme
import com.example.todowithspirits.update.InAppUpdateManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    // 생성 시 ActivityResult를 등록하므로 Activity가 STARTED 되기 전에 만들어야 한다.
    private val inAppUpdateManager = InAppUpdateManager(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            SpiritTodoTheme {
                SpiritsTodoApp()

                if (inAppUpdateManager.isUpdateDownloaded) {
                    ConfirmDialog(
                        title = stringResource(R.string.update_downloaded_title),
                        message = stringResource(R.string.update_downloaded_message),
                        confirmText = stringResource(R.string.update_downloaded_confirm),
                        onCancel = inAppUpdateManager::dismissDownloadedDialog,
                        onConfirm = inAppUpdateManager::completeUpdate
                    )
                }
            }
        }
    }
}
