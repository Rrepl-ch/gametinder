package com.gametinder.app.core.updater

import java.io.File

data class UpdateReleaseInfo(
    val versionName: String,
    val tagName: String,
    val releaseTitle: String,
    val changelog: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val currentVersion: String) : UpdateState
    data class Available(val info: UpdateReleaseInfo) : UpdateState
    data class Downloading(val info: UpdateReleaseInfo, val progress: Float, val downloadedBytes: Long, val totalBytes: Long) : UpdateState
    data class ReadyToInstall(val info: UpdateReleaseInfo, val apkFile: File) : UpdateState
    data class Error(val message: String) : UpdateState
}
