package com.gametinder.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gametinder.app.core.updater.UpdateReleaseInfo
import com.gametinder.app.core.updater.UpdateState
import com.gametinder.app.presentation.theme.GameTinderColors
import java.io.File

@Composable
fun UpdateDialog(
    updateState: UpdateState,
    onDownload: (UpdateReleaseInfo) -> Unit,
    onInstall: (File) -> Unit,
    onIgnore: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current

    when (updateState) {
        is UpdateState.Available -> {
            val info = updateState.info
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = GameTinderColors.SurfaceElevated,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = GameTinderColors.ElectricCyan,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        text = "Доступно обновление ${info.tagName}",
                        style = MaterialTheme.typography.titleLarge,
                        color = GameTinderColors.TextPrimary
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = info.releaseTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = GameTinderColors.ElectricCyan
                        )
                        Text(
                            text = info.changelog,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GameTinderColors.TextSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(GameTinderColors.Background)
                                .padding(12.dp)
                        )
                        if (info.apkSizeBytes > 0L) {
                            val mb = info.apkSizeBytes / (1024f * 1024f)
                            Text(
                                text = "Размер APK: ${"%.1f".format(mb)} МБ",
                                style = MaterialTheme.typography.bodySmall,
                                color = GameTinderColors.TextMuted
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (info.apkDownloadUrl != null) {
                                onDownload(info)
                            } else if (info.htmlUrl.isNotBlank()) {
                                uriHandler.openUri(info.htmlUrl)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GameTinderColors.FlameCoral
                        )
                    ) {
                        Text(if (info.apkDownloadUrl != null) "Скачать и обновить" else "Открыть GitHub")
                    }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = { onIgnore(info.tagName) }) {
                            Text("Пропустить", color = GameTinderColors.TextMuted)
                        }
                        TextButton(onClick = onDismiss) {
                            Text("Позже", color = GameTinderColors.TextSecondary)
                        }
                    }
                }
            )
        }

        is UpdateState.Downloading -> {
            val info = updateState.info
            val pct = (updateState.progress * 100).toInt()
            AlertDialog(
                onDismissRequest = {},
                containerColor = GameTinderColors.SurfaceElevated,
                title = {
                    Text(
                        "Загрузка ${info.tagName}…",
                        color = GameTinderColors.TextPrimary
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LinearProgressIndicator(
                            progress = { updateState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = GameTinderColors.ElectricCyan,
                            trackColor = GameTinderColors.SurfaceHigh
                        )
                        val dlMb = updateState.downloadedBytes / (1024f * 1024f)
                        val totalMb = updateState.totalBytes / (1024f * 1024f)
                        Text(
                            text = if (updateState.totalBytes > 0) {
                                "$pct% (${"%.1f".format(dlMb)} / ${"%.1f".format(totalMb)} МБ)"
                            } else {
                                "${"%.1f".format(dlMb)} МБ"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = GameTinderColors.TextSecondary
                        )
                    }
                },
                confirmButton = {}
            )
        }

        is UpdateState.ReadyToInstall -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = GameTinderColors.SurfaceElevated,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = GameTinderColors.LikeGreen,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        "Готово к установке!",
                        fontWeight = FontWeight.Bold,
                        color = GameTinderColors.TextPrimary
                    )
                },
                text = {
                    Text(
                        "Версия ${updateState.info.tagName} скачана. Нажми «Установить», чтобы обновить GameTinder.",
                        color = GameTinderColors.TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { onInstall(updateState.apkFile) },
                        colors = ButtonDefaults.buttonColors(containerColor = GameTinderColors.LikeGreen)
                    ) {
                        Text("Установить", color = GameTinderColors.Background, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Позже", color = GameTinderColors.TextSecondary)
                    }
                }
            )
        }

        else -> Unit
    }
}
