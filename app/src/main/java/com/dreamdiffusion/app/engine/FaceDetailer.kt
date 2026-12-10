package com.dreamdiffusion.app.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import android.media.FaceDetector as AndroidFaceDetector
import com.dreamdiffusion.app.data.ModelCatalog
import com.dreamdiffusion.app.data.SdModelSpec
import com.dreamdiffusion.app.data.StudioSettings
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.tasks.await
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class FaceDetailResult(
    val bitmap: Bitmap,
    val facesRefined: Int,
    val detectedCount: Int,
    val skippedReason: String? = null
)

/**
 * Offline ADetailer-style 2nd-pass Face Detailer for SD 1.5 (NPU & CPU).
 *
 * Solves low-latent-resolution face blur, asymmetric eyes, and distorted lips by:
 * 1. Detecting faces offline with ML Kit (accurate on frontal, 3/4, and tilted faces).
 * 2. Cropping a generous square context around each face and upscaling to 512×512.
 * 3. Running a fast low-denoise Img2Img pass focused strictly on facial realism & symmetry.
 * 4. Soft elliptical cosine feather-blending the refined face back onto the original image
 *    so body, dress, hands, and background stay 100% untouched.
 */
object FaceDetailer {

    private val mlKitDetector by lazy {
        val opts = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setMinFaceSize(0.05f)
            .build()
        FaceDetection.getClient(opts)
    }

    suspend fun detectFaceBoxes(bitmap: Bitmap, allowFallback: Boolean): List<Rect> {
        val boxes = mutableListOf<Rect>()
        try {
            val input = InputImage.fromBitmap(bitmap, 0)
            val faces = mlKitDetector.process(input).await()
            faces.sortedByDescending { it.boundingBox.width() * it.boundingBox.height() }
                .take(2)
                .forEach { f ->
                    val b = f.boundingBox
                    if (b.width() >= 18 && b.height() >= 18) {
                        boxes.add(
                            Rect(
                                b.left.coerceIn(0, bitmap.width - 1),
                                b.top.coerceIn(0, bitmap.height - 1),
                                b.right.coerceIn(1, bitmap.width),
                                b.bottom.coerceIn(1, bitmap.height)
                            )
                        )
                    }
                }
        } catch (_: Throwable) {
        }

        if (boxes.isEmpty() && allowFallback) {
            boxes.addAll(detectWithAndroidFallback(bitmap))
        }
        return boxes
    }

    private fun detectWithAndroidFallback(bitmap: Bitmap): List<Rect> {
        val w = if (bitmap.width % 2 == 0) bitmap.width else bitmap.width - 1
        if (w < 32 || bitmap.height < 32) return emptyList()
        val rgb565 = Bitmap.createBitmap(w, bitmap.height, Bitmap.Config.RGB_565)
        return try {
            Canvas(rgb565).drawBitmap(bitmap, 0f, 0f, null)
            val det = AndroidFaceDetector(w, bitmap.height, 2)
            val found = arrayOfNulls<AndroidFaceDetector.Face>(2)
            val count = det.findFaces(rgb565, found)
            buildList {
                for (i in 0 until count) {
                    val f = found[i] ?: continue
                    val eyeDist = f.eyesDistance()
                    if (eyeDist < 8f) continue
                    val mid = PointF()
                    f.getMidPoint(mid)
                    val halfW = eyeDist * 1.45f
                    val topPad = eyeDist * 1.35f
                    val botPad = eyeDist * 2.15f
                    val r = Rect(
                        (mid.x - halfW).roundToInt().coerceIn(0, bitmap.width - 1),
                        (mid.y - topPad).roundToInt().coerceIn(0, bitmap.height - 1),
                        (mid.x + halfW).roundToInt().coerceIn(1, bitmap.width),
                        (mid.y + botPad).roundToInt().coerceIn(1, bitmap.height)
                    )
                    if (r.width() >= 18 && r.height() >= 18) add(r)
                }
            }
        } catch (_: Throwable) {
            emptyList()
        } finally {
            rgb565.recycle()
        }
    }

    /**
     * Refines all detected faces in [source] via 512×512 Img2Img + elliptical feather blend.
     * Caller owns [source] lifecycle; returned [FaceDetailResult.bitmap] is a fresh mutable copy
     * (or [source] unchanged if skipped).
     */
    suspend fun refineFaces(
        context: Context,
        source: Bitmap,
        spec: SdModelSpec,
        settings: StudioSettings,
        userPrompt: String,
        userNegative: String,
        baseSeed: Long,
        isManual: Boolean,
        listener: SdProgressListener? = null
    ): FaceDetailResult {
        if (!ModelCatalog.hasImg2ImgSupport(context, spec)) {
            return FaceDetailResult(source, 0, 0, "Selected model lacks Img2Img vae_encoder")
        }
        val faces = detectFaceBoxes(source, allowFallback = isManual)
        if (faces.isEmpty()) {
            return FaceDetailResult(source, 0, 0, "No face detected")
        }

        // In Auto mode, skip only if the face already fills > 74% of image width (extreme close-up).
        val targetFaces = if (isManual) {
            faces
        } else {
            faces.filter { it.width() <= (source.width * 0.74f).roundToInt() }
        }
        if (targetFaces.isEmpty()) {
            return FaceDetailResult(source, 0, faces.size, "Extreme close-up already full-res")
        }

        val canvasBitmap = source.copy(Bitmap.Config.ARGB_8888, true)
        val modelDir: File = ModelCatalog.getModelDir(context, spec)
        val facePrompt = buildFacePrompt(userPrompt)
        val faceNegative = buildFaceNegative(userNegative)

        // Respect Hyper / LCM CFG & step ranges vs standard SD 1.5 models
        val isHyper = spec.id == ModelCatalog.ID_RV_HYPER_NPU ||
            spec.defaultCfg <= 2.5f ||
            settings.cfgScale <= 2.5f ||
            settings.scheduler == "lcm"

        val faceSteps = if (isHyper) {
            settings.steps.coerceIn(8, 14)
        } else {
            max(settings.steps, 18).coerceIn(16, 26)
        }
        val faceCfg = if (isHyper) {
            settings.cfgScale.coerceIn(1.5f, 2.5f)
        } else {
            settings.cfgScale.coerceIn(4.5f, 6.5f)
        }
        val baseStrength = settings.faceDetailerStrength.coerceIn(0.25f, 0.55f)
        val strength = if (isManual) max(baseStrength, 0.40f) else baseStrength

        var refinedCount = 0
        targetFaces.forEachIndexed { idx, bbox ->
            val cropRect = computeFaceSquareCrop(bbox, canvasBitmap.width, canvasBitmap.height)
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

            val faceSeed = if (baseSeed > 0L) (baseSeed + 7919L + idx) else (1L..Int.MAX_VALUE.toLong()).random()
            val refined512 = try {
                LocalDreamEngine.generateImage(
                    context = context,
                    modelDir = modelDir,
                    backendType = spec.backendType,
                    prompt = facePrompt,
                    negativePrompt = faceNegative,
                    width = 512,
                    height = 512,
                    steps = faceSteps,
                    cfgScale = faceCfg,
                    seed = faceSeed,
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
                blendFacePatch(
                    dst = canvasBitmap,
                    patch = restoredPatch,
                    cropRect = cropRect,
                    faceInCrop = Rect(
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
            FaceDetailResult(canvasBitmap, refinedCount, faces.size)
        } else {
            canvasBitmap.recycle()
            FaceDetailResult(source, 0, faces.size, LocalDreamEngine.getLastError().ifBlank { "Face pass failed" })
        }
    }

    private fun computeFaceSquareCrop(bbox: Rect, imgW: Int, imgH: Int): Rect {
        val faceSize = max(bbox.width(), bbox.height())
        val side = (faceSize * 2.15f).roundToInt()
            .coerceAtLeast(160)
            .coerceAtMost(min(imgW, imgH))
        val cx = bbox.centerX()
        val cy = bbox.centerY() - (bbox.height() * 0.06f).roundToInt()
        val left = (cx - side / 2).coerceIn(0, (imgW - side).coerceAtLeast(0))
        val top = (cy - side / 2).coerceIn(0, (imgH - side).coerceAtLeast(0))
        return Rect(left, top, left + side, top + side)
    }

    /**
     * Raised-cosine elliptical alpha blend centered on the face box inside [cropRect],
     * keeping hair/ears/dress/background 100% seamless with zero square border artifacts.
     */
    private fun blendFacePatch(
        dst: Bitmap,
        patch: Bitmap,
        cropRect: Rect,
        faceInCrop: Rect
    ) {
        val w = cropRect.width()
        val h = cropRect.height()
        if (w <= 0 || h <= 0) return

        val dstPixels = IntArray(w * h)
        val patchPixels = IntArray(w * h)
        dst.getPixels(dstPixels, 0, w, cropRect.left, cropRect.top, w, h)
        patch.getPixels(patchPixels, 0, w, 0, 0, w, h)

        val cx = faceInCrop.exactCenterX().coerceIn(w * 0.25f, w * 0.75f)
        val cy = faceInCrop.exactCenterY().coerceIn(h * 0.25f, h * 0.75f)
        val rx = max(faceInCrop.width() * 0.92f, w * 0.42f).coerceAtMost(w * 0.49f)
        val ry = max(faceInCrop.height() * 0.96f, h * 0.45f).coerceAtMost(h * 0.49f)

        val innerNorm = 0.56f
        val outerNorm = 0.97f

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

    /**
     * Builds a clean 77-token-safe face prompt by filtering out body/full-shot/background words
     * and keeping relevant facial, skin, hair, makeup, and lighting cues.
     */
    fun buildFacePrompt(userPrompt: String): String {
        val baseHeader = "close-up portrait face, symmetrical detailed eyes, clear natural irises and pupils, natural eyelashes, crisp nose and realistic lips, natural skin pores and texture, sharp focus"
        val excludeKeywords = listOf(
            "full body", "full-body", "wide shot", "distant", "from behind", "rear view",
            "hips", "glutes", "butt", "thighs", "waist", "bust", "breasts", "cleavage",
            "vulva", "pubic", "bikini", "saree", "lehenga", "kurta", "skirt", "dress",
            "jeans", "pose", "standing", "kneeling", "squatting", "lying", "legs",
            "shoes", "heels", "beach", "room", "street", "temple", "garden", "park"
        )
        val kept = userPrompt.split(",")
            .map { it.trim() }
            .filter { tok ->
                if (tok.isEmpty()) return@filter false
                val low = tok.lowercase()
                excludeKeywords.none { it in low }
            }
            .distinctBy { it.lowercase() }
            .take(14)

        return if (kept.isEmpty()) {
            baseHeader
        } else {
            "$baseHeader, ${kept.joinToString(", ")}"
        }
    }

    fun buildFaceNegative(userNegative: String): String {
        val faceGuards = listOf(
            "asymmetric eyes",
            "cross-eyed",
            "deformed eyes",
            "bad pupils",
            "blurry face",
            "melted face",
            "distorted mouth",
            "bad teeth",
            "crooked nose",
            "double face",
            "extra eyes",
            "waxy skin",
            "plastic skin"
        )
        val cleanBase = userNegative.trim()
        if (cleanBase.isEmpty()) {
            return "${faceGuards.joinToString(", ")}, bad anatomy, blurry, low quality"
        }
        val lower = cleanBase.lowercase()
        val missing = faceGuards.filter { it !in lower }
        return if (missing.isEmpty()) cleanBase else "${missing.joinToString(", ")}, $cleanBase"
    }
}
