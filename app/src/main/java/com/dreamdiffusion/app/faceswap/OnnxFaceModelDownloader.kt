package com.dreamdiffusion.app.faceswap

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class OnnxRemoteSpec(
    val slot: OnnxSlot,
    val fileName: String,
    val repo: String,
    val remotePath: String,
    val bytes: Long,
    val sha256: String,
    val summary: String,
    val includeInRecommendedBulk: Boolean,
) {
    val sizeMb: Int get() = ((bytes + 524_287L) / 1_048_576L).toInt()
    fun urlFor(useMirror: Boolean): String {
        val host = if (useMirror) "https://hf-mirror.com" else "https://huggingface.co"
        return "$host/$repo/resolve/main/$remotePath"
    }
}

object OnnxFaceModelDownloader {
    val catalog: List<OnnxRemoteSpec> = listOf(
        OnnxRemoteSpec(
            slot = OnnxSlot.DETECTOR,
            fileName = "yoloface_8n.onnx",
            repo = "facefusion/models-3.0.0",
            remotePath = "yoloface_8n.onnx",
            bytes = 12_923_499L,
            sha256 = "f34f796db542b337425b787a1cb13b3a80fa99e2d25702d7392f29502d248a8f",
            summary = "yoloface_8n.onnx (~12 MB) · Fast face detector",
            includeInRecommendedBulk = true,
        ),
        OnnxRemoteSpec(
            slot = OnnxSlot.RECOGNIZER,
            fileName = "w600k_r50.onnx",
            repo = "facefusion/models-3.0.0",
            remotePath = "arcface_w600k_r50.onnx",
            bytes = 174_388_474L,
            sha256 = "f1f79dc3b0b79a69f94799af1fffebff09fbd78fd96a275fd8f0cbbea23270d1",
            summary = "w600k_r50.onnx (~166 MB) · Identity embedding",
            includeInRecommendedBulk = true,
        ),
        OnnxRemoteSpec(
            slot = OnnxSlot.INSWAPPER,
            fileName = "inswapper_128.onnx",
            repo = "facefusion/models-3.0.0",
            remotePath = "inswapper_128.onnx",
            bytes = 555_303_150L,
            sha256 = "a290273ed497312095dac48cdef20feec9d5208298223dd01288ab202b54bea7",
            summary = "inswapper_128.onnx (~530 MB) · InSwapper FP32",
            includeInRecommendedBulk = true,
        ),
        OnnxRemoteSpec(
            slot = OnnxSlot.HYPERSWAP,
            fileName = "hyperswap_1a_256.onnx",
            repo = "facefusion/models-3.3.0",
            remotePath = "hyperswap_1a_256.onnx",
            bytes = 402_742_682L,
            sha256 = "c0e98a8a03a238f461ed3d2570e426b49f46745ee400854a60dceeb70c246add",
            summary = "hyperswap_1a_256.onnx (~384 MB) · HD 256px swapper",
            includeInRecommendedBulk = false,
        ),
        OnnxRemoteSpec(
            slot = OnnxSlot.ENHANCER,
            fileName = "gfpgan_1.4.onnx",
            repo = "facefusion/models-3.0.0",
            remotePath = "gfpgan_1.4.onnx",
            bytes = 340_299_087L,
            sha256 = "accc4757b26bdb89b32b4d3500d4f79c9dff97c1dd7c7104bf9dcb95e3311385",
            summary = "gfpgan_1.4.onnx (~325 MB) · Face enhancer",
            includeInRecommendedBulk = false,
        ),
    )

    fun specFor(slot: OnnxSlot): OnnxRemoteSpec = catalog.first { it.slot == slot }

    private val _state = MutableStateFlow(FaceSwapDownloadState())
    val state: StateFlow<FaceSwapDownloadState> = _state.asStateFlow()

    @Volatile
    private var cancelled = false

    fun cancel() {
        cancelled = true
    }

    fun missingRecommendedSpecs(ctx: Context): List<OnnxRemoteSpec> =
        catalog.filter { it.includeInRecommendedBulk && OnnxFaceModelManager.fileFor(ctx, it.slot) == null }

    fun recommendedTotalMissingMb(ctx: Context): Int =
        missingRecommendedSpecs(ctx).sumOf { it.sizeMb }

    fun download(
        ctx: Context,
        specs: List<OnnxRemoteSpec>,
        useMirror: Boolean,
        onSlotDone: (OnnxSlot) -> Unit = {},
    ): String? {
        if (specs.isEmpty()) return null
        if (_state.value.running) return "Face Swap download already running"
        cancelled = false
        val total = specs.sumOf { it.bytes }
        var done = 0L
        _state.value = FaceSwapDownloadState(
            running = true,
            activeSlots = specs.map { it.slot }.toSet(),
            fileCount = specs.size,
            fileIndex = 0,
            doneBytes = 0L,
            totalBytes = total,
        )
        return try {
            for ((idx, spec) in specs.withIndex()) {
                if (cancelled) {
                    _state.value = _state.value.copy(running = false, error = "Cancelled")
                    return "Cancelled"
                }
                _state.value = _state.value.copy(
                    fileIndex = idx + 1,
                    currentSlot = spec.slot,
                    currentLabel = "${spec.slot.label} (${spec.fileName})",
                )
                val baseDone = done
                val err = fetchOne(ctx, spec, useMirror, baseDone) { curDone ->
                    done = curDone
                    _state.value = _state.value.copy(doneBytes = curDone)
                }
                if (err != null) {
                    _state.value = _state.value.copy(running = false, currentSlot = null, activeSlots = emptySet(), error = err)
                    return err
                }
                onSlotDone(spec.slot)
            }
            _state.value = _state.value.copy(running = false, currentSlot = null, activeSlots = emptySet(), error = null)
            null
        } catch (t: Throwable) {
            val msg = t.message ?: t.toString()
            _state.value = _state.value.copy(running = false, currentSlot = null, activeSlots = emptySet(), error = msg)
            msg
        }
    }

    private fun fetchOne(
        ctx: Context,
        spec: OnnxRemoteSpec,
        useMirror: Boolean,
        baseDone: Long,
        onProgress: (Long) -> Unit,
    ): String? {
        val dir = OnnxFaceModelManager.slotDir(ctx, spec.slot)
        val part = File(dir, spec.fileName + ".part")
        if (part.exists() && part.length() > spec.bytes) part.delete()
        var from = if (part.exists()) part.length() else 0L
        if (from == spec.bytes) {
            onProgress(baseDone + from)
            return verifyAndCommit(ctx, spec, part)
        }
        var conn: HttpURLConnection? = null
        try {
            val (opened, code) = openFollowingRedirects(spec.urlFor(useMirror), from)
            conn = opened
            if (from > 0L && code != HttpURLConnection.HTTP_PARTIAL) {
                part.delete()
                from = 0L
            }
            if (code != HttpURLConnection.HTTP_OK && code != HttpURLConnection.HTTP_PARTIAL) {
                return "HTTP $code for ${spec.fileName}"
            }
            var cur = baseDone + from
            onProgress(cur)
            var lastEmit = System.currentTimeMillis()
            conn.inputStream.use { input ->
                FileOutputStream(part, from > 0L).use { out ->
                    val buf = ByteArray(1 shl 16)
                    while (true) {
                        if (cancelled) return "Cancelled"
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        cur += n
                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= 120L) {
                            onProgress(cur)
                            lastEmit = now
                        }
                    }
                }
            }
            onProgress(cur)
            if (cancelled) return "Cancelled"
            return verifyAndCommit(ctx, spec, part)
        } catch (t: Throwable) {
            return "${spec.fileName}: ${t.message ?: t.toString()}"
        } finally {
            conn?.disconnect()
        }
    }

    private fun openFollowingRedirects(startUrl: String, fromByte: Long): Pair<HttpURLConnection, Int> {
        var current = URL(startUrl)
        repeat(8) {
            val c = (current.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 30_000
                readTimeout = 60_000
                setRequestProperty("User-Agent", "DreamDiffusion/2.0")
                if (fromByte > 0L) setRequestProperty("Range", "bytes=$fromByte-")
            }
            val code = c.responseCode
            if (code == HttpURLConnection.HTTP_MOVED_TEMP ||
                code == HttpURLConnection.HTTP_MOVED_PERM ||
                code == 307 || code == 308
            ) {
                val loc = c.getHeaderField("Location")
                c.disconnect()
                if (loc.isNullOrBlank()) return c to code
                current = URL(current, loc)
            } else {
                return c to code
            }
        }
        error("Too many redirects for $startUrl")
    }

    private fun verifyAndCommit(ctx: Context, spec: OnnxRemoteSpec, part: File): String? {
        if (!part.exists() || part.length() != spec.bytes) {
            val got = if (part.exists()) part.length() else 0L
            part.delete()
            return "${spec.fileName}: expected ${spec.bytes} bytes, got $got"
        }
        val md = MessageDigest.getInstance("SHA-256")
        part.inputStream().use { s ->
            val buf = ByteArray(1 shl 20)
            while (true) {
                val n = s.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        val digest = md.digest().joinToString("") { "%02x".format(it) }
        if (!digest.equals(spec.sha256, ignoreCase = true)) {
            part.delete()
            return "${spec.fileName}: checksum mismatch"
        }
        val committed = OnnxFaceModelManager.commitDownloadedFile(ctx, spec.slot, part, spec.fileName)
            ?: return "${spec.fileName}: failed to load in ONNX Runtime"
        if (!committed.exists()) return "${spec.fileName}: save failed"
        return null
    }
}
