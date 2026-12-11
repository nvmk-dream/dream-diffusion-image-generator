package com.dreamdiffusion.app.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import com.dreamdiffusion.app.data.ModelCatalog
import com.dreamdiffusion.app.data.SdModelSpec
import com.dreamdiffusion.app.data.StudioSettings
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import kotlinx.coroutines.tasks.await
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class HandDetailResult(
    val bitmap: Bitmap,
    val handsRefined: Int,
    val detectedCount: Int,
    val skippedReason: String? = null
)

/**
 * Offline ADetailer-style 2nd-pass Hand Detailer for SD 1.5 (NPU & CPU).
 *
 * Solves low-latent-resolution deformed fingers/hands in 512x512 by:
 * 1. Detecting left/right wrist + finger landmarks offline via ML Kit Accurate Pose Detection.
 * 2. Computing a generous square crop around each hand (extending past knuckles to fingertips)
 *    and scaling to 512x512 so SD1.5 gets full 64x64 latent cells for all 5 fingers.
 * 3. Running a focused Img2Img refinement pass with hand anatomy guards & seamless cosine feathering.
 */
object HandDetailer {

    private val poseDetector by lazy {
        val opts = AccuratePoseDetectorOptions.Builder()
            .setDetectorMode(AccuratePoseDetectorOptions.SINGLE_IMAGE_MODE)
            .build()
        PoseDetection.getClient(opts)
    }

    suspend fun detectHandBoxes(bitmap: Bitmap): List<Rect> {
        val pose: Pose = try {
            val input = InputImage.fromBitmap(bitmap, 0)
            poseDetector.process(input).await()
        } catch (_: Throwable) {
            return emptyList()
        }

        val candidates = mutableListOf<Rect>()
        extractHandBox(
            pose = pose,
            elbowType = PoseLandmark.LEFT_ELBOW,
            wristType = PoseLandmark.LEFT_WRIST,
            fingerTypes = intArrayOf(
                PoseLandmark.LEFT_THUMB,
                PoseLandmark.LEFT_INDEX,
                PoseLandmark.LEFT_PINKY
            ),
            imgW = bitmap.width,
            imgH = bitmap.height
        )?.let { candidates.add(it) }

        extractHandBox(
            pose = pose,
            elbowType = PoseLandmark.RIGHT_ELBOW,
            wristType = PoseLandmark.RIGHT_WRIST,
            fingerTypes = intArrayOf(
                PoseLandmark.RIGHT_THUMB,
                PoseLandmark.RIGHT_INDEX,
                PoseLandmark.RIGHT_PINKY
            ),
            imgW = bitmap.width,
            imgH = bitmap.height
        )?.let { candidates.add(it) }

        if (candidates.size == 2 && shouldMergeHands(candidates[0], candidates[1])) {
            val a = candidates[0]
            val b = candidates[1]
            return listOf(
                Rect(
                    min(a.left, b.left),
                    min(a.top, b.top),
                    max(a.right, b.right),
                    max(a.bottom, b.bottom)
                )
            )
        }
        return candidates
    }

    private fun extractHandBox(
        pose: Pose,
        elbowType: Int,
        wristType: Int,
        fingerTypes: IntArray,
        imgW: Int,
        imgH: Int
    ): Rect? {
        val wrist = pose.getPoseLandmark(wristType)
        val visibleFingers = fingerTypes
            .mapNotNull { pose.getPoseLandmark(it) }
            .filter { it.inFrameLikelihood >= 0.40f }

        val wristOk = wrist != null && wrist.inFrameLikelihood >= 0.45f
        if (!wristOk && visibleFingers.size < 2) return null

        val anchorPoints = buildList {
            if (wristOk && wrist != null) add(wrist.position)
            visibleFingers.forEach { add(it.position) }
        }
        if (anchorPoints.isEmpty()) return null

        // Check that hand center is reasonably inside image bounds
        val avgX = anchorPoints.map { it.x }.average().toFloat()
        val avgY = anchorPoints.map { it.y }.average().toFloat()
        if (avgX < -imgW * 0.05f || avgX > imgW * 1.05f || avgY < -imgH * 0.05f || avgY > imgH * 1.05f) {
            return null
        }

        // Extend slightly from wrist toward finger direction because ML Kit finger points sit near knuckles
        val extendedPoints = anchorPoints.toMutableList()
        if (wrist != null && visibleFingers.isNotEmpty()) {
            val fx = visibleFingers.map { it.position.x }.average().toFloat()
            val fy = visibleFingers.map { it.position.y }.average().toFloat()
            val dx = fx - wrist.position.x
            val dy = fy - wrist.position.y
            extendedPoints.add(android.graphics.PointF(fx + dx * 0.65f, fy + dy * 0.65f))
        } else if (wrist != null) {
            val elbow = pose.getPoseLandmark(elbowType)
            if (elbow != null && elbow.inFrameLikelihood >= 0.40f) {
                val dx = wrist.position.x - elbow.position.x
                val dy = wrist.position.y - elbow.position.y
                extendedPoints.add(android.graphics.PointF(wrist.position.x + dx * 0.42f, wrist.position.y + dy * 0.42f))
            }
        }

        var minX = extendedPoints.minOf { it.x }
        var maxX = extendedPoints.maxOf { it.x }
        var minY = extendedPoints.minOf { it.y }
        var maxY = extendedPoints.maxOf { it.y }

        val minHandSpan = max(32f, min(imgW, imgH) * 0.11f)
        val rawW = maxX - minX
        val rawH = maxY - minY
        if (rawW < minHandSpan) {
            val pad = (minHandSpan - rawW) * 0.5f
            minX -= pad
            maxX += pad
        }
        if (rawH < minHandSpan) {
            val pad = (minHandSpan - rawH) * 0.5f
            minY -= pad
            maxY += pad
        }

        val left = minX.roundToInt().coerceIn(0, imgW - 1)
        val top = minY.roundToInt().coerceIn(0, imgH - 1)
        val right = maxX.roundToInt().coerceIn(left + 1, imgW)
        val bottom = maxY.roundToInt().coerceIn(top + 1, imgH)
        val box = Rect(left, top, right, bottom)
        return if (box.width() >= 20 && box.height() >= 20) box else null
    }

    private fun shouldMergeHands(a: Rect, b: Rect): Boolean {
        val dist = hypot(
            (a.exactCenterX() - b.exactCenterX()).toDouble(),
            (a.exactCenterY() - b.exactCenterY()).toDouble()
        )
        val avgSize = (max(a.width(), a.height()) + max(b.width(), b.height())) * 0.5
        return dist < avgSize * 0.95
    }

    suspend fun refineHands(
        context: Context,
        source: Bitmap,
        spec: SdModelSpec,
        settings: StudioSettings,
        userPrompt: String,
        userNegative: String,
        baseSeed: Long,
        isManual: Boolean,
        listener: SdProgressListener? = null
    ): HandDetailResult {
        if (!ModelCatalog.hasImg2ImgSupport(context, spec)) {
            return HandDetailResult(source, 0, 0, "Selected model lacks Img2Img vae_encoder")
        }

        val hands = detectHandBoxes(source)
        if (hands.isEmpty()) {
            return HandDetailResult(source, 0, 0, "No hands detected")
        }

        val targetHands = if (isManual) {
            hands
        } else {
            // Skip only if a hand already fills > 68% of the frame (extreme hand close-up).
            hands.filter { it.width() <= (source.width * 0.68f).roundToInt() }
        }
        if (targetHands.isEmpty()) {
            return HandDetailResult(source, 0, hands.size, "Hand close-up already full-res")
        }

        val canvasBitmap = source.copy(Bitmap.Config.ARGB_8888, true)
        val modelDir: File = ModelCatalog.getModelDir(context, spec)
        val handPrompt = buildHandPrompt(userPrompt)
        val handNegative = buildHandNegative(userNegative)

        val isHyper = spec.id == ModelCatalog.ID_RV_HYPER_NPU ||
            spec.defaultCfg <= 2.5f ||
            settings.cfgScale <= 2.5f ||
            settings.scheduler == "lcm"

        val handSteps = settings.faceDetailerSteps.coerceIn(6, 28)
        val handCfg = if (isHyper) {
            settings.cfgScale.coerceIn(1.5f, 2.5f)
        } else {
            settings.cfgScale.coerceIn(4.5f, 6.5f)
        }
        val baseStrength = settings.faceDetailerStrength.coerceIn(0.25f, 0.55f)
        val strength = if (isManual) {
            max(baseStrength + 0.06f, 0.44f).coerceAtMost(0.55f)
        } else {
            (baseStrength + 0.05f).coerceIn(0.32f, 0.52f)
        }

        var refinedCount = 0
        targetHands.forEachIndexed { idx, bbox ->
            val cropRect = computeHandSquareCrop(bbox, canvasBitmap.width, canvasBitmap.height)
            if (cropRect.width() < 48 || cropRect.height() < 48) return@forEachIndexed

            val cropBmp = Bitmap.createBitmap(
                canvasBitmap,
                cropRect.left,
                cropRect.top,
                cropRect.width(),
                cropRect.height()
            )
            val crop512 = Bitmap.createScaledBitmap(cropBmp, 512, 512, true)
            cropBmp.recycle()

            val handSeed = if (baseSeed > 0L) (baseSeed + 14929L + idx) else (1L..Int.MAX_VALUE.toLong()).random()
            val refined512 = try {
                LocalDreamEngine.generateImage(
                    context = context,
                    modelDir = modelDir,
                    backendType = spec.backendType,
                    prompt = handPrompt,
                    negativePrompt = handNegative,
                    width = 512,
                    height = 512,
                    steps = handSteps,
                    cfgScale = handCfg,
                    seed = handSeed,
                    scheduler = settings.scheduler,
                    useOpenCl = settings.useOpenCl,
                    initBitmap = crop512,
                    strength = strength,
                    listener = listener
                )
            } finally {
                crop512.recycle()
            }

            if (refined512 != null) {
                val restoredPatch = Bitmap.createScaledBitmap(
                    refined512,
                    cropRect.width(),
                    cropRect.height(),
                    true
                )
                refined512.recycle()
                blendHandPatch(
                    dst = canvasBitmap,
                    patch = restoredPatch,
                    cropRect = cropRect,
                    handInCrop = Rect(
                        bbox.left - cropRect.left,
                        bbox.top - cropRect.top,
                        bbox.right - cropRect.left,
                        bbox.bottom - cropRect.top
                    )
                )
                restoredPatch.recycle()
                refinedCount++
            }
        }

        return if (refinedCount > 0) {
            HandDetailResult(canvasBitmap, refinedCount, hands.size)
        } else {
            canvasBitmap.recycle()
            HandDetailResult(source, 0, hands.size, LocalDreamEngine.getLastError().ifBlank { "Hand pass failed" })
        }
    }

    private fun computeHandSquareCrop(bbox: Rect, imgW: Int, imgH: Int): Rect {
        val handSize = max(bbox.width(), bbox.height())
        val side = (handSize * 2.15f).roundToInt()
            .coerceAtLeast(160)
            .coerceAtMost(min(imgW, imgH))
        val cx = bbox.centerX()
        val cy = bbox.centerY()
        val left = (cx - side / 2).coerceIn(0, (imgW - side).coerceAtLeast(0))
        val top = (cy - side / 2).coerceIn(0, (imgH - side).coerceAtLeast(0))
        return Rect(left, top, left + side, top + side)
    }

    private fun blendHandPatch(
        dst: Bitmap,
        patch: Bitmap,
        cropRect: Rect,
        handInCrop: Rect
    ) {
        val w = cropRect.width()
        val h = cropRect.height()
        if (w <= 0 || h <= 0) return

        val dstPixels = IntArray(w * h)
        val patchPixels = IntArray(w * h)
        dst.getPixels(dstPixels, 0, w, cropRect.left, cropRect.top, w, h)
        patch.getPixels(patchPixels, 0, w, 0, 0, w, h)

        val cx = handInCrop.exactCenterX().coerceIn(w * 0.25f, w * 0.75f)
        val cy = handInCrop.exactCenterY().coerceIn(h * 0.25f, h * 0.75f)
        val rx = max(handInCrop.width() * 0.90f, w * 0.40f).coerceAtMost(w * 0.48f)
        val ry = max(handInCrop.height() * 0.90f, h * 0.40f).coerceAtMost(h * 0.48f)

        val innerNorm = 0.54f
        val outerNorm = 0.96f

        for (y in 0 until h) {
            val dy = (y - cy) / ry
            val dy2 = dy * dy
            val rowOffset = y * w
            for (x in 0 until w) {
                val dx = (x - cx) / rx
                val dist = sqrt(dx * dx + dy2)
                if (dist >= outerNorm) continue

                val alpha = if (dist <= innerNorm) {
                    1f
                } else {
                    val t = ((dist - innerNorm) / (outerNorm - innerNorm)).coerceIn(0f, 1f)
                    (0.5 * (1.0 + cos(PI * t))).toFloat()
                }
                if (alpha <= 0.004f) continue

                val idx = rowOffset + x
                val bg = dstPixels[idx]
                val fg = patchPixels[idx]
                if (alpha >= 0.996f) {
                    dstPixels[idx] = fg
                } else {
                    val inv = 1f - alpha
                    val r = (((bg ushr 16) and 0xFF) * inv + ((fg ushr 16) and 0xFF) * alpha).roundToInt().coerceIn(0, 255)
                    val g = (((bg ushr 8) and 0xFF) * inv + ((fg ushr 8) and 0xFF) * alpha).roundToInt().coerceIn(0, 255)
                    val b = ((bg and 0xFF) * inv + (fg and 0xFF) * alpha).roundToInt().coerceIn(0, 255)
                    dstPixels[idx] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                }
            }
        }
        dst.setPixels(dstPixels, 0, w, cropRect.left, cropRect.top, w, h)
    }

    fun buildHandPrompt(userPrompt: String): String {
        val baseHeader = "close-up natural human hand, five natural fingers, realistic knuckles and fingernails, natural skin texture, sharp focus, photorealistic"
        val keepCues = listOf("skin", "lighting", "warm", "sunlight", "studio", "indian", "ring", "bangles", "henna", "mehndi", "nail", "gold")
        val kept = userPrompt.split(",")
            .map { it.trim() }
            .filter { tok ->
                tok.isNotEmpty() && keepCues.any { cue -> cue in tok.lowercase() }
            }
            .distinctBy { it.lowercase() }
            .take(8)
        return if (kept.isEmpty()) baseHeader else "$baseHeader, ${kept.joinToString(", ")}"
    }

    fun buildHandNegative(userNegative: String): String {
        val handGuards = listOf(
            "bad hands",
            "extra fingers",
            "missing fingers",
            "fused fingers",
            "mutated hands",
            "deformed hands"
        )
        val cleanBase = userNegative.trim()
        if (cleanBase.isEmpty()) {
            return "${handGuards.joinToString(", ")}, bad anatomy, blurry, low quality"
        }
        val lower = cleanBase.lowercase()
        val missing = handGuards.filter { it !in lower }
        return if (missing.isEmpty()) cleanBase else "${missing.joinToString(", ")}, $cleanBase"
    }
}
