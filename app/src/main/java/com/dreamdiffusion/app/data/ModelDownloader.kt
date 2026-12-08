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
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.zip.ZipInputStream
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
    data class Failed(val modelId: String, val message: String, val savedBytes: Long) : DownloadState
}

/**
 * Resumable HTTP Range downloader + Zip-Slip-safe extractor for QNN/MNN model packages.
 */
object ModelDownloader {
    private val _state = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val state: StateFlow<DownloadState> = _state.asStateFlow()

    @Volatile
    private var cancelRequested = false

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(true)
        .build()

    fun requestCancel() {
        cancelRequested = true
    }

    fun resetIdle() {
        if (_state.value !is DownloadState.Running) {
            _state.value = DownloadState.Idle
        }
    }

    suspend fun downloadModel(
        context: Context,
        spec: SdModelSpec,
        onNotificationTick: (DownloadProgress) -> Unit = {}
    ): Result<Unit> = withContext(Dispatchers.IO) {
        cancelRequested = false
        if (ModelCatalog.isModelUsable(context, spec)) {
            _state.value = DownloadState.Completed(spec.id, spec.name)
            return@withContext Result.success(Unit)
        }
        if (spec.downloadUrl.isBlank() || spec.zipFileName.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("No download URL for ${spec.name}"))
        }

        val cacheDir = ModelCatalog.downloadsCacheDir(context)
        val zipFile = ModelCatalog.getZipFile(context, spec)
        val partFile = File(cacheDir, "${spec.zipFileName}.part")
        val targetDir = ModelCatalog.getModelDir(context, spec)

        try {
            val remoteSize = probeContentLength(spec.downloadUrl) ?: spec.expectedTotalBytes

            if (!zipFile.exists() || (remoteSize > 0L && zipFile.length() < remoteSize)) {
                downloadSingleFileWithResume(
                    url = spec.downloadUrl,
                    partFile = partFile,
                    finalFile = zipFile,
                    expectedFileSize = remoteSize,
                    onBytes = { done, speed, retrying ->
                        val p = DownloadProgress(
                            modelId = spec.id,
                            modelName = spec.name,
                            downloadedBytes = done,
                            totalBytes = maxOf(remoteSize, done, 1L),
                            speedBytesPerSec = speed,
                            stepLabel = if (spec.isNpu) "Downloading NPU package" else "Downloading MNN CPU package",
                            isRetrying = retrying
                        )
                        _state.value = DownloadState.Running(p)
                        onNotificationTick(p)
                    }
                )
            }

            // Extract zip cleanly into targetDir (auto-flattens single top-level folder)
            val extractingStart = DownloadProgress(
                modelId = spec.id,
                modelName = spec.name,
                downloadedBytes = 0L,
                totalBytes = 100L,
                speedBytesPerSec = 0L,
                stepLabel = "Extracting model files…"
            )
            _state.value = DownloadState.Running(extractingStart)
            onNotificationTick(extractingStart)

            extractZipFlattened(zipFile, targetDir) { pct ->
                val p = DownloadProgress(
                    modelId = spec.id,
                    modelName = spec.name,
                    downloadedBytes = pct.toLong(),
                    totalBytes = 100L,
                    speedBytesPerSec = 0L,
                    stepLabel = "Extracting model files… $pct%"
                )
                _state.value = DownloadState.Running(p)
                onNotificationTick(p)
            }

            if (!ModelCatalog.isModelUsable(context, spec)) {
                targetDir.deleteRecursively()
                throw IOException("Extracted package is missing required QNN/MNN files.")
            }

            // Free the ~1 GB .zip now that extraction succeeded
            zipFile.delete()
            partFile.delete()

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
                "${t.message ?: "Download error"} (${ModelCatalog.formatSize(saved)} saved — tap to resume)"
            }
            _state.value = DownloadState.Failed(spec.id, msg, saved)
            Result.failure(t)
        }
    }

    fun extractZipFlattened(
        zipFile: File,
        destDir: File,
        onPercent: (Int) -> Unit = {}
    ) {
        val tempDir = File(destDir.parentFile, "${destDir.name}.extracting")
        if (tempDir.exists()) tempDir.deleteRecursively()
        tempDir.mkdirs()

        val totalZipBytes = zipFile.length().coerceAtLeast(1L)
        var lastPct = -1
        val canonicalRoot = tempDir.canonicalFile

        val buffer = ByteArray(256 * 1024)
        val fis = FileInputStream(zipFile)
        val channel = fis.channel
        ZipInputStream(BufferedInputStream(fis, 256 * 1024)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (cancelRequested) {
                    tempDir.deleteRecursively()
                    throw CancellationException("Extraction paused")
                }
                if (!entry.isDirectory) {
                    val cleanName = entry.name.replace('\\', '/').trimStart('/')
                    // Flatten path if it's a model component file; skip __MACOSX junk
                    if (!cleanName.startsWith("__MACOSX/") && !cleanName.endsWith(".DS_Store")) {
                        val fileNameOnly = cleanName.substringAfterLast('/')
                        if (fileNameOnly.isNotEmpty()) {
                            val outFile = File(tempDir, fileNameOnly).canonicalFile
                            if (!outFile.path.startsWith(canonicalRoot.path + File.separator)) {
                                throw SecurityException("Blocked unsafe zip entry: ${entry.name}")
                            }
                            outFile.parentFile?.mkdirs()
                            FileOutputStream(outFile).use { fos ->
                                while (true) {
                                    if (cancelRequested) {
                                        tempDir.deleteRecursively()
                                        throw CancellationException("Extraction paused")
                                    }
                                    val r = zis.read(buffer)
                                    if (r == -1) break
                                    fos.write(buffer, 0, r)
                                }
                            }
                        }
                    }
                }
                val pos = try { channel.position() } catch (_: Throwable) { 0L }
                val pct = ((pos * 100L) / totalZipBytes).toInt().coerceIn(0, 99)
                if (pct != lastPct) {
                    lastPct = pct
                    onPercent(pct)
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        if (destDir.exists()) destDir.deleteRecursively()
        if (!tempDir.renameTo(destDir)) {
            tempDir.copyRecursively(destDir, overwrite = true)
            tempDir.deleteRecursively()
        }
        onPercent(100)
    }

    private fun probeContentLength(url: String): Long? {
        return try {
            val req = Request.Builder()
                .url(url)
                .head()
                .header("User-Agent", "DreamDiffusionAndroid/2.0")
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
                    throw IOException("Could not finalize downloaded archive")
                }
                return
            }
            try {
                val reqBuilder = Request.Builder()
                    .url(url)
                    .header("User-Agent", "DreamDiffusionAndroid/2.0")
                    .header("Connection", "keep-alive")
                if (existing > 0L) {
                    reqBuilder.header("Range", "bytes=$existing-")
                }
                client.newCall(reqBuilder.build()).execute().use { resp ->
                    if (resp.code == 416 && existing > 10_000_000L) {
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
                        throw IOException("Interrupted at ${ModelCatalog.formatSize(written)} / ${ModelCatalog.formatSize(targetLength)}")
                    }
                    if (finalFile.exists()) finalFile.delete()
                    if (!partFile.renameTo(finalFile)) {
                        throw IOException("Failed to rename .part archive")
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
