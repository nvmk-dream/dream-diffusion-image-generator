package com.dreamdiffusion.app.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.os.Build
import android.util.Base64
import android.util.Log
import com.dreamdiffusion.app.data.TokenizeResult
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.ArrayDeque
import java.util.concurrent.TimeUnit

interface SdProgressListener {
    fun onProgress(stage: String, detail: String, completed: Long, total: Long)
}

/**
 * Isolated child-process engine powered by open-source `xororz/local-dream` (CC-BY-NC-4.0),
 * combining Qualcomm QNN (Hexagon NPU V68+) and Alibaba MNN (CPU / OpenCL).
 *
 * Runs `libstable_diffusion_core.so` on 127.0.0.1:8081 so native errors or OOM never
 * force-stop the Android UI process.
 */
object LocalDreamEngine {
    private const val TAG = "LocalDreamEngine"
    private const val EXECUTABLE_NAME = "libstable_diffusion_core.so"
    private const val RUNTIME_DIR_NAME = "runtime_libs"
    private const val LOG_FILE_NAME = "engine_last.log"
    private const val PORT = 8081
    private const val BASE_URL = "http://127.0.0.1:$PORT"
    private const val MAX_LOG_LINES = 100

    private val lock = Any()
    private val logLock = Any()
    private val logBuffer = ArrayDeque<String>(MAX_LOG_LINES + 1)

    @Volatile
    private var serverProcess: Process? = null

    @Volatile
    private var stopping = false

    @Volatile
    private var activeSignature: String? = null

    @Volatile
    private var activeCall: Call? = null

    @Volatile
    private var cancelRequested = false

    @Volatile
    private var lastError: String = ""

    @Volatile
    private var logFile: File? = null

    private val healthClient = OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(2, TimeUnit.SECONDS)
        .writeTimeout(2, TimeUnit.SECONDS)
        .build()

    private val generateClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS) // SSE stream stays open across steps
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun getDeviceSummary(): String {
        val soc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.ifBlank { Build.HARDWARE }
        } else {
            Build.HARDWARE
        }
        val suffix = getChipsetSuffix(soc)
        return if (suffix != null) {
            "Qualcomm $soc · Hexagon NPU ($suffix) + MNN CPU"
        } else {
            "$soc · MNN CPU (ARM64)"
        }
    }

    fun getSocModel(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.trim()
        } else {
            "CPU"
        }
    }

    fun isNpuSupported(): Boolean = getChipsetSuffix(getSocModel()) != null

    fun getChipsetSuffix(socRaw: String): String? {
        val soc = socRaw.trim().uppercase()
        val exact = mapOf(
            "SM8475" to "8gen1",
            "SM8450" to "8gen1",
            "SM8550" to "8gen2",
            "SM8550P" to "8gen2",
            "QCS8550" to "8gen2",
            "QCM8550" to "8gen2",
            "SM8650" to "8gen2",
            "SM8650P" to "8gen2",
            "SM8750" to "8gen2",
            "SM8750P" to "8gen2",
            "SM8850" to "8gen2",
            "SM8850P" to "8gen2",
            "SM8735" to "8gen2",
            "SM8845" to "8gen2"
        )
        exact[soc]?.let { return it }
        if (soc.startsWith("SM")) return "min" // Includes SM6450 (Snapdragon 6 Gen 1 / Hexagon V69)
        return null
    }

    fun getLastError(): String = lastError

    fun getRecentLogs(context: Context? = null): String {
        synchronized(logLock) {
            if (logBuffer.isNotEmpty()) {
                return logBuffer.joinToString("\n")
            }
        }
        val f = logFile ?: context?.let { File(it.filesDir, LOG_FILE_NAME) }
        if (f != null && f.exists()) {
            return try {
                f.readText().takeLast(6000)
            } catch (_: Throwable) {
                ""
            }
        }
        return ""
    }

    private fun appendLog(line: String) {
        Log.i(TAG, line)
        synchronized(logLock) {
            if (logBuffer.size >= MAX_LOG_LINES) {
                logBuffer.removeFirst()
            }
            logBuffer.addLast(line)
        }
    }

    private fun flushLogToDisk() {
        val f = logFile ?: return
        try {
            val content = synchronized(logLock) { logBuffer.joinToString("\n") }
            f.writeText(content)
        } catch (_: Throwable) {
        }
    }

    private fun prepareRuntimeLibs(context: Context): File {
        val runtimeDir = File(context.filesDir, RUNTIME_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
        val assetFiles = context.assets.list("qnnlibs") ?: emptyArray()
        for (fileName in assetFiles) {
            val target = File(runtimeDir, fileName)
            val assetSize = try {
                context.assets.open("qnnlibs/$fileName").use { it.available().toLong() }
            } catch (_: Throwable) {
                -1L
            }
            val needsCopy = !target.exists() || (assetSize > 0L && target.length() != assetSize)
            if (needsCopy) {
                context.assets.open("qnnlibs/$fileName").use { input ->
                    target.outputStream().use { output ->
                        input.copyTo(output, 128 * 1024)
                    }
                }
            }
            target.setReadable(true, true)
            target.setExecutable(true, true)
        }
        runtimeDir.setReadable(true, true)
        runtimeDir.setExecutable(true, true)
        return runtimeDir
    }

    private fun isHealthy(): Boolean {
        return try {
            val req = Request.Builder().url("$BASE_URL/health").get().build()
            healthClient.newCall(req).execute().use { it.isSuccessful }
        } catch (_: Throwable) {
            false
        }
    }

    fun isServerReady(): Boolean = serverProcess?.isAlive == true && activeSignature != null

    fun tokenize(prompt: String): TokenizeResult? {
        if (serverProcess?.isAlive != true) return null
        return try {
            val body = JSONObject().put("prompt", prompt).toString()
            val req = Request.Builder()
                .url("$BASE_URL/tokenize")
                .post(body.toRequestBody(jsonMediaType))
                .build()
            healthClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val raw = resp.body?.string() ?: return null
                val json = JSONObject(raw)
                TokenizeResult(
                    count = json.optInt("count", 2),
                    maxLength = json.optInt("max_length", 77),
                    overflowOffset = json.optInt("overflow_offset", -1)
                )
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun loadModel(
        context: Context,
        modelDir: File,
        backendType: String, // "sd15npu" or "sd15cpu"
        width: Int,
        height: Int,
        listener: SdProgressListener? = null
    ): Boolean {
        synchronized(lock) {
            logFile = File(context.filesDir, LOG_FILE_NAME)
            lastError = ""

            val executable = File(context.applicationInfo.nativeLibraryDir, EXECUTABLE_NAME)
            if (!executable.exists()) {
                lastError = "Engine binary missing (${executable.name}). Please reinstall the APK."
                appendLog("ERROR: $lastError")
                flushLogToDisk()
                return false
            }

            val ext = if (backendType == "sd15cpu") ".mnn" else ".bin"
            val hasVaeEncoder = File(modelDir, "vae_encoder$ext").exists()
            val patchFile = if (backendType == "sd15npu" && (width != 512 || height != 512)) {
                val sq = if (width == height) File(modelDir, "$width.patch") else null
                val rect = File(modelDir, "${width}x${height}.patch")
                when {
                    sq != null && sq.exists() -> sq
                    rect.exists() -> rect
                    else -> null
                }
            } else {
                null
            }

            val sig = "${modelDir.absolutePath}|$backendType|${hasVaeEncoder}|${patchFile?.name.orEmpty()}"
            if (activeSignature == sig && serverProcess?.isAlive == true && isHealthy()) {
                return true
            }

            stopServerLocked()

            synchronized(logLock) { logBuffer.clear() }
            listener?.onProgress("loading", "Preparing QNN / MNN runtime…", 0, 0)

            val runtimeDir = try {
                prepareRuntimeLibs(context)
            } catch (t: Throwable) {
                lastError = "Failed to prepare runtime libs: ${t.message}"
                appendLog("ERROR: $lastError")
                flushLogToDisk()
                return false
            }

            val cmd = mutableListOf(
                executable.absolutePath,
                "--type", backendType,
                "--model_dir", modelDir.absolutePath,
                "--port", PORT.toString()
            )
            if (backendType != "sd15cpu") {
                cmd += listOf("--lib_dir", runtimeDir.absolutePath)
            }
            if (!hasVaeEncoder) {
                cmd += "--no_img2img"
            }
            if (patchFile != null) {
                cmd += listOf("--patch", patchFile.absolutePath)
            }
            if (File(modelDir, "V_PRED").exists()) {
                cmd += "--use_v_pred"
            }

            val libPaths = listOf(
                runtimeDir.absolutePath,
                "/system/lib64",
                "/vendor/lib64",
                "/vendor/lib64/egl"
            ).joinToString(":")

            appendLog("SOC: ${getSocModel()} (${getDeviceSummary()})")
            appendLog("CMD: ${cmd.joinToString(" ")}")
            appendLog("Runtime libs: ${runtimeDir.list()?.size ?: 0} files")

            stopping = false
            val proc = try {
                ProcessBuilder(cmd)
                    .directory(File(context.applicationInfo.nativeLibraryDir))
                    .redirectErrorStream(true)
                    .apply {
                        environment()["LD_LIBRARY_PATH"] = libPaths
                        environment()["DSP_LIBRARY_PATH"] = runtimeDir.absolutePath
                    }
                    .start()
            } catch (t: Throwable) {
                lastError = "Failed to launch engine: ${t.message}"
                appendLog("ERROR: $lastError")
                flushLogToDisk()
                return false
            }

            serverProcess = proc
            Thread({
                try {
                    proc.inputStream.bufferedReader().use { reader ->
                        var line: String?
                        while (reader.readLine().also { line = it } != null) {
                            line?.let { appendLog(it) }
                        }
                    }
                    val code = proc.waitFor()
                    appendLog("Engine exited with code $code")
                    flushLogToDisk()
                } catch (t: Throwable) {
                    if (!stopping) {
                        appendLog("Log monitor stopped: ${t.message}")
                        flushLogToDisk()
                    }
                }
            }, "dream-engine-log").apply {
                isDaemon = true
                start()
            }

            listener?.onProgress(
                "loading",
                if (backendType == "sd15npu") "Loading model on Hexagon NPU…" else "Loading model on MNN CPU…",
                0,
                0
            )

            // Wait up to 90s for HTTP /health to come online
            val deadline = System.currentTimeMillis() + 90_000L
            while (System.currentTimeMillis() < deadline) {
                if (!proc.isAlive) {
                    val code = try { proc.exitValue() } catch (_: Throwable) { -1 }
                    val tail = synchronized(logLock) { logBuffer.toList().takeLast(6).joinToString(" | ") }
                    lastError = "Engine stopped (code $code). ${tail.take(260)}"
                    flushLogToDisk()
                    serverProcess = null
                    activeSignature = null
                    return false
                }
                if (isHealthy()) {
                    activeSignature = sig
                    appendLog("Engine ready on $BASE_URL ($backendType)")
                    flushLogToDisk()
                    return true
                }
                try {
                    Thread.sleep(300L)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    break
                }
            }

            lastError = "Engine startup timed out (90s). Check Engine Log in Settings."
            appendLog("ERROR: $lastError")
            flushLogToDisk()
            stopServerLocked()
            return false
        }
    }

    fun generateImage(
        context: Context,
        modelDir: File,
        backendType: String,
        prompt: String,
        negativePrompt: String,
        width: Int,
        height: Int,
        steps: Int,
        cfgScale: Float,
        seed: Long,
        scheduler: String,
        useOpenCl: Boolean,
        initBitmap: Bitmap?,
        strength: Float,
        listener: SdProgressListener?
    ): Bitmap? {
        cancelRequested = false
        lastError = ""

        val ready = loadModel(context, modelDir, backendType, width, height, listener)
        if (!ready) return null

        val safeSeed = (seed and 0x7FFFFFFFL).coerceAtLeast(1L)
        val payload = JSONObject().apply {
            put("prompt", prompt)
            put("negative_prompt", negativePrompt)
            put("steps", steps.coerceIn(1, 50))
            put("cfg", cfgScale.coerceIn(1.0f, 20.0f).toDouble())
            put("seed", safeSeed)
            put("scheduler", scheduler.ifBlank { "dpm_karras" })
            put("width", width)
            put("height", height)
            put("output_format", "png")
            put("show_diffusion_process", false)
            put("use_opencl", useOpenCl && backendType == "sd15cpu")
        }

        if (initBitmap != null) {
            val ext = if (backendType == "sd15cpu") ".mnn" else ".bin"
            if (!File(modelDir, "vae_encoder$ext").exists()) {
                lastError = "This model package does not include vae_encoder for Img2Img."
                return null
            }
            val b64 = bitmapToCenterCroppedPngBase64(initBitmap, width, height)
            payload.put("image", b64)
            payload.put("denoise_strength", strength.coerceIn(0.05f, 0.98f).toDouble())
        }

        val req = Request.Builder()
            .url("$BASE_URL/generate")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .header("Accept", "text/event-stream")
            .build()

        val call = generateClient.newCall(req)
        activeCall = call
        listener?.onProgress("encoding", "Encoding prompt…", 0, steps.toLong())

        return try {
            call.execute().use { resp ->
                if (!resp.isSuccessful) {
                    val errBody = resp.body?.string().orEmpty().take(300)
                    lastError = "Server HTTP ${resp.code}: $errBody"
                    appendLog("ERROR: $lastError")
                    flushLogToDisk()
                    return null
                }
                val body = resp.body ?: run {
                    lastError = "Empty stream response from engine."
                    return null
                }
                val source = body.source()
                var resultBitmap: Bitmap? = null
                while (!source.exhausted()) {
                    if (cancelRequested) {
                        lastError = "CANCELLED"
                        return null
                    }
                    val line = source.readUtf8Line() ?: break
                    if (!line.startsWith("data:")) continue
                    val dataStr = line.removePrefix("data:").trim()
                    if (dataStr.isEmpty()) continue
                    val obj = try {
                        JSONObject(dataStr)
                    } catch (_: Throwable) {
                        continue
                    }
                    when (obj.optString("type")) {
                        "progress" -> {
                            val step = obj.optInt("step", 0)
                            val total = obj.optInt("total_steps", steps)
                            if (step >= total && total > 0) {
                                listener?.onProgress("decoding", "Decoding high-detail image…", step.toLong(), total.toLong())
                            } else {
                                listener?.onProgress("sampling", "Sampling step $step / $total", step.toLong(), total.toLong())
                            }
                        }
                        "complete" -> {
                            val imgB64 = obj.optString("image", "")
                            if (imgB64.isBlank()) {
                                lastError = "Engine returned an empty image."
                                return null
                            }
                            val bytes = Base64.decode(imgB64, Base64.DEFAULT)
                            resultBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            if (resultBitmap == null) {
                                lastError = "Could not decode output PNG (${bytes.size} bytes)."
                                return null
                            }
                            val genMs = obj.optLong("generation_time_ms", 0L)
                            appendLog("Complete: ${resultBitmap.width}x${resultBitmap.height} in ${genMs}ms")
                            flushLogToDisk()
                            return resultBitmap
                        }
                        "error" -> {
                            val msg = obj.optString("message", "Unknown generation error")
                            lastError = if (cancelRequested || msg.contains("aborted", true)) "CANCELLED" else msg
                            appendLog("ERROR event: $lastError")
                            flushLogToDisk()
                            return null
                        }
                    }
                }
                if (resultBitmap == null && lastError.isEmpty()) {
                    lastError = if (cancelRequested) {
                        "CANCELLED"
                    } else if (serverProcess?.isAlive != true) {
                        val tail = synchronized(logLock) { logBuffer.toList().takeLast(4).joinToString(" | ") }
                        "Engine exited during generation. ${tail.take(240)}"
                    } else {
                        "Generation stream ended unexpectedly."
                    }
                    flushLogToDisk()
                }
                resultBitmap
            }
        } catch (ioe: IOException) {
            lastError = if (cancelRequested || call.isCanceled()) {
                "CANCELLED"
            } else {
                "Engine connection error: ${ioe.message}"
            }
            appendLog("IOException: $lastError")
            flushLogToDisk()
            null
        } catch (t: Throwable) {
            lastError = if (cancelRequested) "CANCELLED" else (t.message ?: t.javaClass.simpleName)
            appendLog("Throwable: $lastError")
            flushLogToDisk()
            null
        } finally {
            activeCall = null
        }
    }

    fun cancel() {
        cancelRequested = true
        try {
            activeCall?.cancel()
        } catch (_: Throwable) {
        }
    }

    fun unload() {
        synchronized(lock) {
            cancel()
            stopServerLocked()
        }
    }

    private fun stopServerLocked() {
        stopping = true
        activeSignature = null
        val proc = serverProcess ?: return
        serverProcess = null
        try {
            proc.destroy()
            if (!proc.waitFor(1500, TimeUnit.MILLISECONDS)) {
                proc.destroyForcibly()
            }
        } catch (_: Throwable) {
            try {
                proc.destroyForcibly()
            } catch (_: Throwable) {
            }
        }
    }

    private fun bitmapToCenterCroppedPngBase64(source: Bitmap, targetW: Int, targetH: Int): String {
        val scaled = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(scaled)
        val scale = maxOf(
            targetW.toFloat() / source.width.toFloat(),
            targetH.toFloat() / source.height.toFloat()
        )
        val dx = (targetW - source.width * scale) * 0.5f
        val dy = (targetH - source.height * scale) * 0.5f
        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(dx, dy)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, matrix, paint)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.PNG, 100, out)
        scaled.recycle()
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }
}
