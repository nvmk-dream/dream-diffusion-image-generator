package com.dreamdiffusion.app.data

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

data class DownloadProgress(
    val modelId: String,
    val modelName: String,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val speedBytesPerSec: Long,
    val stepLabel: String,
    val isRetrying: Boolean = false
) {
    val fraction: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Running(val progress: DownloadProgress) : DownloadState
    data class Completed(val modelId: String, val modelName: String) : DownloadState
    data class Failed(val modelId: String, val message: String, val resumableBytes: Long) : DownloadState
}

private data class DownloadTarget(
    val url: String,
    val finalFile: File,
    val label: String,
    val minValidBytes: Long,
    val fallbackBytes: Long
)

object ModelDownloader {
    private val _state = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val state: StateFlow<DownloadState> = _state.asStateFlow()

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    @Volatile
    private var cancelRequested = false

    fun requestCancel() {
        cancelRequested = true
    }

    suspend fun downloadModel(
        context: Context,
        spec: SdModelSpec,
        onNotificationTick: (DownloadProgress) -> Unit = {}
    ): Result<Unit> = withContext(Dispatchers.IO) {
        cancelRequested = false
        val dir = ModelCatalog.modelsDir(context)
        val allTargets = buildList {
            add(
                DownloadTarget(
                    url = spec.modelUrl,
                    finalFile = File(dir, spec.modelFileName),
                    label = "Base Model",
                    minValidBytes = 50_000_000L,
                    fallbackBytes = 1_765_000_000L
                )
            )
            if (!spec.loraUrl.isNullOrBlank() && !spec.loraFileName.isNullOrBlank()) {
                add(
                    DownloadTarget(
                        url = spec.loraUrl,
                        finalFile = File(dir, spec.loraFileName),
                        label = "Smooth LCM LoRA",
                        minValidBytes = 10_000_000L,
                        fallbackBytes = 134_637_000L
                    )
                )
            }
            if (!spec.taesdUrl.isNullOrBlank() && !spec.taesdFileName.isNullOrBlank()) {
                add(
                    DownloadTarget(
                        url = spec.taesdUrl,
                        finalFile = File(dir, spec.taesdFileName),
                        label = "Fast VAE (TAESD)",
                        minValidBytes = 1_000_000L,
                        fallbackBytes = 9_800_000L
                    )
                )
            }
        }

        // Only download missing files — preserves already-downloaded 1.64 GB / 2.41 GB .gguf files!
        val missingTargets = allTargets.filterNot {
            it.finalFile.exists() && it.finalFile.length() >= it.minValidBytes
        }

        if (missingTargets.isEmpty()) {
            ModelCatalog.cleanupLegacyLoraIfUpgraded(context, spec)
            _state.value = DownloadState.Completed(spec.id, spec.name)
            return@withContext Result.success(Unit)
        }

        try {
            val remoteSizes = missingTargets.map { t ->
                probeContentLength(t.url) ?: t.fallbackBytes
            }
            val totalToDownload = remoteSizes.sum().coerceAtLeast(1L)

            var finishedPriorBytes = 0L
            for ((index, target) in missingTargets.withIndex()) {
                val partFile = File(dir, "${target.finalFile.name}.part")
                val fileExpected = remoteSizes[index]
                downloadSingleFileWithResume(
                    url = target.url,
                    partFile = partFile,
                    finalFile = target.finalFile,
                    expectedFileSize = fileExpected,
                    onBytes = { fileBytes, speed, retrying ->
                        val totalDone = finishedPriorBytes + fileBytes
                        val p = DownloadProgress(
                            modelId = spec.id,
                            modelName = spec.name,
                            downloadedBytes = totalDone,
                            totalBytes = maxOf(totalToDownload, totalDone),
                            speedBytesPerSec = speed,
                            stepLabel = if (missingTargets.size > 1) "${target.label} (${index + 1}/${missingTargets.size})" else target.label,
                            isRetrying = retrying
                        )
                        _state.value = DownloadState.Running(p)
                        onNotificationTick(p)
                    }
                )
                finishedPriorBytes += target.finalFile.length()
            }

            // Free old 257 MB Hyper-SD LoRA once smooth LCM LoRA is ready
            ModelCatalog.cleanupLegacyLoraIfUpgraded(context, spec)
            _state.value = DownloadState.Completed(spec.id, spec.name)
            Result.success(Unit)
        } catch (ce: CancellationException) {
            val saved = ModelCatalog.hasPartialDownload(context, spec)
            _state.value = DownloadState.Failed(
                spec.id,
                "Paused (${ModelCatalog.formatSize(saved)} saved — tap to resume)",
                saved
            )
            Result.failure(ce)
        } catch (t: Throwable) {
            val saved = ModelCatalog.hasPartialDownload(context, spec)
            val msg = if (cancelRequested) {
                "Paused (${ModelCatalog.formatSize(saved)} saved — tap to resume)"
            } else {
                "${t.message ?: "Network error"} (${ModelCatalog.formatSize(saved)} saved — tap to resume)"
            }
            _state.value = DownloadState.Failed(spec.id, msg, saved)
            Result.failure(t)
        }
    }

    private fun probeContentLength(url: String): Long? {
        return try {
            val req = Request.Builder()
                .url(url)
                .head()
                .header("User-Agent", "DreamDiffusionAndroid/1.1")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.header("Content-Length")?.toLongOrNull()
                    ?: resp.header("X-Linked-Size")?.toLongOrNull()
            }
        } catch (_: Throwable) {
            null
        }
    }

    private suspend fun downloadSingleFileWithResume(
        url: String,
        partFile: File,
        finalFile: File,
        expectedFileSize: Long,
        onBytes: (downloaded: Long, speedBps: Long, retrying: Boolean) -> Unit
    ) {
        val maxRetries = 6
        var attempt = 0
        var lastError: Throwable? = null

        while (attempt < maxRetries) {
            if (cancelRequested || !coroutineContext.isActive) {
                throw CancellationException("Download paused")
            }

            val existing = if (partFile.exists()) partFile.length() else 0L
            if (expectedFileSize > 0L && existing == expectedFileSize) {
                if (finalFile.exists()) finalFile.delete()
                if (!partFile.renameTo(finalFile)) {
                    throw IOException("Could not finalize downloaded file")
                }
                return
            }

            try {
                val reqBuilder = Request.Builder()
                    .url(url)
                    .header("User-Agent", "DreamDiffusionAndroid/1.1")
                    .header("Connection", "keep-alive")
                if (existing > 0L) {
                    reqBuilder.header("Range", "bytes=$existing-")
                }

                client.newCall(reqBuilder.build()).execute().use { resp ->
                    if (resp.code == 416 && existing > 1_000_000L) {
                        if (finalFile.exists()) finalFile.delete()
                        if (partFile.renameTo(finalFile)) return
                    }
                    if (!resp.isSuccessful && resp.code != 206) {
                        throw IOException("HTTP ${resp.code}: ${resp.message}")
                    }

                    val append = resp.code == 206 && existing > 0L
                    var written = if (append) existing else 0L
                    val body = resp.body ?: throw IOException("Empty response body")
                    val targetLength = if (append) {
                        val rem = body.contentLength()
                        if (rem > 0L) existing + rem else expectedFileSize
                    } else {
                        val len = body.contentLength()
                        if (len > 0L) len else expectedFileSize
                    }

                    val buffer = ByteArray(128 * 1024)
                    var lastTickMs = System.currentTimeMillis()
                    var bytesSinceTick = 0L

                    body.byteStream().use { input ->
                        FileOutputStream(partFile, append).use { output ->
                            while (true) {
                                if (cancelRequested || !coroutineContext.isActive) {
                                    output.flush()
                                    throw CancellationException("Download paused")
                                }
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                written += read
                                bytesSinceTick += read

                                val now = System.currentTimeMillis()
                                val elapsed = now - lastTickMs
                                if (elapsed >= 300L) {
                                    val speed = (bytesSinceTick * 1000L) / elapsed.coerceAtLeast(1L)
                                    onBytes(written, speed, false)
                                    lastTickMs = now
                                    bytesSinceTick = 0L
                                }
                            }
                            output.flush()
                        }
                    }

                    onBytes(written, 0L, false)
                    if (targetLength > 0L && written < targetLength) {
                        throw IOException("Connection interrupted at ${ModelCatalog.formatSize(written)} / ${ModelCatalog.formatSize(targetLength)}")
                    }

                    if (finalFile.exists()) finalFile.delete()
                    if (!partFile.renameTo(finalFile)) {
                        throw IOException("Failed to rename .part file")
                    }
                    return
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                lastError = t
                attempt++
                if (attempt >= maxRetries) break
                val curBytes = if (partFile.exists()) partFile.length() else 0L
                onBytes(curBytes, 0L, true)
                delay(1500L * attempt)
            }
        }
        throw lastError ?: IOException("Download failed after retries")
    }
}
