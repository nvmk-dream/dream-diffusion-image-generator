package com.dreamdiffusion.app.faceswap

import android.graphics.PointF
import android.graphics.RectF
import java.io.File

data class OnnxFace(
    val box: RectF,
    val score: Float,
    val landmarks5: List<PointF>,
)

enum class OnnxSlot(
    val id: String,
    val canonicalName: String,
    val label: String,
    val hint: String,
    val requiredForSwap: Boolean,
) {
    DETECTOR(
        id = "detector",
        canonicalName = "yoloface_8n.onnx",
        label = "Face Detector",
        hint = "yoloface_8n.onnx / det_10g.onnx",
        requiredForSwap = false,
    ),
    RECOGNIZER(
        id = "recognizer",
        canonicalName = "w600k_r50.onnx",
        label = "ArcFace Recognizer",
        hint = "w600k_r50.onnx (512-D identity embedding)",
        requiredForSwap = true,
    ),
    INSWAPPER(
        id = "inswapper",
        canonicalName = "inswapper_128.onnx",
        label = "InSwapper 128",
        hint = "inswapper_128.onnx (FP32 face swapper)",
        requiredForSwap = false,
    ),
    HYPERSWAP(
        id = "hyperswap",
        canonicalName = "hyperswap_1a_256.onnx",
        label = "HyperSwap 256 (Optional)",
        hint = "hyperswap_1a_256.onnx (HD 256px swapper)",
        requiredForSwap = false,
    ),
    ENHANCER(
        id = "enhancer",
        canonicalName = "gfpgan_1.4.onnx",
        label = "GFPGAN 1.4 Enhancer (Optional)",
        hint = "gfpgan_1.4.onnx (Sharper swapped face details)",
        requiredForSwap = false,
    ),
}

data class OnnxSlotInfo(
    val slot: OnnxSlot,
    val file: File?,
    val actualFileName: String?,
    val bytes: Long,
    val valid: Boolean,
)

data class FaceSwapOptions(
    val weight: Float = 0.5f,
    val maskBlur: Float = 0.30f,
    val maskPadding: List<Int> = listOf(0, 0, 0, 0),
    val detectorScore: Float = 0.45f,
    val largestOnly: Boolean = false,
    val faceEnhance: Boolean = true,
    val enhanceBlend: Float = 0.85f,
    val preferInswapper: Boolean = true,
)

data class FaceSwapDownloadState(
    val running: Boolean = false,
    val currentSlot: OnnxSlot? = null,
    val activeSlots: Set<OnnxSlot> = emptySet(),
    val fileIndex: Int = 0,
    val fileCount: Int = 0,
    val currentLabel: String = "",
    val doneBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val error: String? = null,
) {
    val progress: Float
        get() = if (totalBytes > 0L) (doneBytes.toDouble() / totalBytes.toDouble()).toFloat().coerceIn(0f, 1f) else 0f
}

data class OnnxImportResult(
    val imported: List<String> = emptyList(),
    val skipped: List<String> = emptyList(),
    val errors: List<String> = emptyList(),
) {
    fun summaryText(): String = when {
        imported.isNotEmpty() -> "Imported: ${imported.joinToString(", ")}"
        errors.isNotEmpty() -> errors.first()
        else -> "No matching Face Swap .onnx files found."
    }
}
