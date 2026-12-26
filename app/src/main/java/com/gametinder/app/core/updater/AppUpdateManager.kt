package com.gametinder.app.core.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.gametinder.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

object VersionComparator {
    fun isNewer(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = parse(remoteTag)
        val currentParts = parse(currentVersion)
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    private fun parse(version: String): List<Int> {
        val cleaned = version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
        return cleaned.split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
    }
}

class AppUpdateManager(
    private val context: Context,
    private val gitHubReleaseApi: GitHubReleaseApi,
    private val okHttpClient: OkHttpClient
) {
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    val currentVersion: String = BuildConfig.VERSION_NAME

    suspend fun checkForUpdates(silent: Boolean = false): UpdateState {
        if (!silent) {
            _state.value = UpdateState.Checking
        }
        val result = withContext(Dispatchers.IO) {
            try {
                val response = gitHubReleaseApi.getLatestRelease(
                    owner = BuildConfig.GITHUB_OWNER,
                    repo = BuildConfig.GITHUB_REPO
                )
                if (response.code() == 404) {
                    return@withContext UpdateState.UpToDate(currentVersion)
                }
                if (!response.isSuccessful) {
                    return@withContext UpdateState.Error(
                        "Не удалось проверить обновления (HTTP ${response.code()})"
                    )
                }
                val body = response.body()
                    ?: return@withContext UpdateState.UpToDate(currentVersion)
                if (body.draft) {
                    return@withContext UpdateState.UpToDate(currentVersion)
                }
                if (VersionComparator.isNewer(body.tagName, currentVersion)) {
                    val apkAsset = body.assets.firstOrNull {
                        it.name.endsWith(".apk", ignoreCase = true)
                    }
                    UpdateState.Available(
                        UpdateReleaseInfo(
                            versionName = body.tagName.removePrefix("v").removePrefix("V"),
                            tagName = body.tagName,
                            releaseTitle = body.name?.takeIf { it.isNotBlank() } ?: body.tagName,
                            changelog = body.body?.takeIf { it.isNotBlank() }
                                ?: "Доступно обновление GameTinder.",
                            htmlUrl = body.htmlUrl,
                            apkDownloadUrl = apkAsset?.downloadUrl,
                            apkSizeBytes = apkAsset?.size ?: 0L
                        )
                    )
                } else {
                    UpdateState.UpToDate(currentVersion)
                }
            } catch (e: Exception) {
                UpdateState.Error(
                    if (silent) "" else "Ошибка сети при проверке обновлений: ${e.localizedMessage ?: "нет соединения"}"
                )
            }
        }
        if (silent && (result is UpdateState.UpToDate || result is UpdateState.Error)) {
            if (_state.value !is UpdateState.Available && _state.value !is UpdateState.Downloading) {
                _state.value = UpdateState.Idle
            }
            return result
        }
        _state.value = result
        return result
    }

    suspend fun downloadUpdate(info: UpdateReleaseInfo) {
        val url = info.apkDownloadUrl
        if (url.isNullOrBlank()) {
            _state.value = UpdateState.Error("В релизе ${info.tagName} не найден APK-файл")
            return
        }
        _state.value = UpdateState.Downloading(info, 0f, 0L, info.apkSizeBytes)
        withContext(Dispatchers.IO) {
            try {
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                updatesDir.listFiles()?.forEach { it.delete() }
                val targetFile = File(updatesDir, "GameTinder-${info.versionName}.apk")

                val request = Request.Builder().url(url).build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        _state.value = UpdateState.Error("Ошибка загрузки APK (HTTP ${response.code})")
                        return@withContext
                    }
                    val body = response.body
                        ?: run {
                            _state.value = UpdateState.Error("Пустой ответ при загрузке APK")
                            return@withContext
                        }
                    val total = body.contentLength().takeIf { it > 0L } ?: info.apkSizeBytes
                    var downloaded = 0L
                    var lastEmitted = 0L
                    body.byteStream().use { input ->
                        FileOutputStream(targetFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                if (downloaded - lastEmitted >= 64 * 1024 || downloaded == total) {
                                    lastEmitted = downloaded
                                    val progress = if (total > 0L) {
                                        (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                                    } else 0f
                                    _state.value = UpdateState.Downloading(info, progress, downloaded, total)
                                }
                            }
                        }
                    }
                }
                _state.value = UpdateState.ReadyToInstall(info, targetFile)
            } catch (e: Exception) {
                _state.value = UpdateState.Error("Не удалось скачать обновление: ${e.localizedMessage ?: "ошибка"}")
            }
        }
    }

    fun installApk(apkFile: File): Boolean {
        if (!context.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(permIntent)
            return false
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    }

    fun dismiss() {
        _state.value = UpdateState.Idle
    }
}
