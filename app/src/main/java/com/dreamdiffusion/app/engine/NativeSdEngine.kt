package com.dreamdiffusion.app.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint

interface SdProgressListener {
    fun onProgress(stage: String, detail: String, completed: Long, total: Long)
}

object NativeSdEngine {
    @Volatile
    private var loadedLib = false
    private var loadError: String? = null

    private fun ensureLibLoaded() {
        if (loadedLib) return
        synchronized(this) {
            if (loadedLib) return
            try {
                System.loadLibrary("dream_sd")
                loadedLib = true
            } catch (t: Throwable) {
                loadError = t.message ?: t.javaClass.simpleName
                throw IllegalStateException("Native engine failed to load: $loadError", t)
            }
        }
    }

    fun getRecommendedThreads(): Int {
        return try {
            ensureLibLoaded()
            val cores = nativeGetPhysicalCores()
            when {
                cores >= 8 -> 6
                cores >= 6 -> 5
                cores >= 4 -> 4
                else -> cores.coerceAtLeast(2)
            }
        } catch (_: Throwable) {
            4
        }
    }

    fun listDevices(): String {
        return try {
            ensureLibLoaded()
            nativeListDevices().trim().ifBlank { "CPU (ARMv8.2 NEON)" }
        } catch (_: Throwable) {
            "CPU (ARMv8.2 NEON)"
        }
    }

    fun getLastError(): String {
        return try {
            ensureLibLoaded()
            nativeGetLastError()
        } catch (_: Throwable) {
            loadError ?: "Native library unavailable"
        }
    }

    fun loadModel(
        modelPath: String,
        taesdPath: String? = null,
        backend: String = "auto",
        threads: Int,
        convDirect: Boolean = true,
        listener: SdProgressListener?
    ): Boolean {
        ensureLibLoaded()
        return nativeLoadModel(
            modelPath,
            taesdPath ?: "",
            backend,
            threads,
            convDirect,
            listener
        )
    }

    fun generateImage(
        prompt: String,
        negativePrompt: String,
        width: Int,
        height: Int,
        steps: Int,
        cfgScale: Float,
        seed: Long,
        sampler: String,
        scheduler: String,
        vaeTiling: Boolean,
        loraPath: String?,
        loraMultiplier: Float,
        initBitmap: Bitmap?,
        strength: Float,
        listener: SdProgressListener?
    ): Bitmap? {
        ensureLibLoaded()
        val initRgb = if (initBitmap != null) {
            bitmapToCenterCroppedRgb(initBitmap, width, height)
        } else {
            null
        }
        val packed = nativeGenerateImage(
            prompt,
            negativePrompt,
            width,
            height,
            steps,
            cfgScale,
            seed,
            sampler,
            scheduler,
            vaeTiling,
            loraPath ?: "",
            loraMultiplier,
            initRgb,
            if (initRgb != null) width else 0,
            if (initRgb != null) height else 0,
            strength,
            listener
        ) ?: return null

        if (packed.size < 2) return null
        val outW = packed[0]
        val outH = packed[1]
        if (outW <= 0 || outH <= 0 || packed.size < 2 + outW * outH) return null

        val bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        bmp.setPixels(packed, 2, outW, 0, 0, outW, outH)
        return bmp
    }

    fun cancel() {
        if (!loadedLib) return
        try {
            nativeCancel()
        } catch (_: Throwable) {
        }
    }

    fun unload() {
        if (!loadedLib) return
        try {
            nativeUnload()
        } catch (_: Throwable) {
        }
    }

    private fun bitmapToCenterCroppedRgb(source: Bitmap, targetW: Int, targetH: Int): ByteArray {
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

        val pixels = IntArray(targetW * targetH)
        scaled.getPixels(pixels, 0, targetW, 0, 0, targetW, targetH)
        scaled.recycle()

        val rgb = ByteArray(targetW * targetH * 3)
        var outIdx = 0
        for (px in pixels) {
            rgb[outIdx++] = ((px shr 16) and 0xFF).toByte()
            rgb[outIdx++] = ((px shr 8) and 0xFF).toByte()
            rgb[outIdx++] = (px and 0xFF).toByte()
        }
        return rgb
    }

    private external fun nativeGetLastError(): String
    private external fun nativeGetPhysicalCores(): Int
    private external fun nativeListDevices(): String
    private external fun nativeLoadModel(
        modelPath: String,
        taesdPath: String,
        backend: String,
        threads: Int,
        convDirect: Boolean,
        listener: SdProgressListener?
    ): Boolean

    private external fun nativeGenerateImage(
        prompt: String,
        negativePrompt: String,
        width: Int,
        height: Int,
        steps: Int,
        cfgScale: Float,
        seed: Long,
        sampler: String,
        scheduler: String,
        vaeTiling: Boolean,
        loraPath: String,
        loraMultiplier: Float,
        initImageRgb: ByteArray?,
        initWidth: Int,
        initHeight: Int,
        strength: Float,
        listener: SdProgressListener?
    ): IntArray?

    private external fun nativeCancel()
    private external fun nativeUnload()
}
