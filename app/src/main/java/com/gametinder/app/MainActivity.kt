package com.gametinder.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.gametinder.app.core.updater.AppUpdateManager
import com.gametinder.app.core.updater.UpdateState
import com.gametinder.app.domain.repository.SettingsRepository
import com.gametinder.app.presentation.components.UpdateDialog
import com.gametinder.app.presentation.navigation.GameTinderNavHost
import com.gametinder.app.presentation.theme.GameTinderTheme
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val updateManager: AppUpdateManager by inject()
    private val settingsRepository: SettingsRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            GameTinderTheme {
                val scope = rememberCoroutineScope()
                val updateState by updateManager.state.collectAsState()
                val settings by settingsRepository.observeSettings().collectAsState(initial = null)

                LaunchedEffect(Unit) {
                    val ignored = settingsRepository.getSettings().ignoredUpdateVersion
                    val result = updateManager.checkForUpdates(silent = true)
                    if (result is UpdateState.Available && result.info.tagName == ignored) {
                        updateManager.dismiss()
                    }
                }

                GameTinderNavHost()

                val showDialog = updateState is UpdateState.Available ||
                    updateState is UpdateState.Downloading ||
                    updateState is UpdateState.ReadyToInstall

                if (showDialog && settings != null) {
                    UpdateDialog(
                        updateState = updateState,
                        onDownload = { info -> scope.launch { updateManager.downloadUpdate(info) } },
                        onInstall = { file -> updateManager.installApk(file) },
                        onIgnore = { tag ->
                            scope.launch {
                                settingsRepository.ignoreUpdateVersion(tag)
                                updateManager.dismiss()
                            }
                        },
                        onDismiss = { updateManager.dismiss() }
                    )
                }
            }
        }
    }
}
