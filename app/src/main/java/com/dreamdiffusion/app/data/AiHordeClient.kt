package com.dreamdiffusion.app.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class AiHordeModelSpec(
    val id: String,
    val shortName: String,
    val subtitle: String,
    val isSdxl: Boolean,
    val workerCount: Int = -1
)

object AiHordeClient {
    const val BASE_URL = "https://aihorde.net/api/v2"
    const val GUEST_API_KEY = "0000000000"
    const val CLIENT_AGENT = "DreamDiffusion:2.0.57:nvmk-dream"
    const val DEFAULT_MODEL_ID = "ICBINP - I Can't Believe It's Not Photography"

    val curatedModels: List<AiHordeModelSpec> = listOf(
        AiHordeModelSpec(
            id = "ICBINP - I Can't Believe It's Not Photography",
            shortName = "ICBINP Realism",
            subtitle = "Photorealistic SD1.5 · Fast Queue · NSFW OK",
            isSdxl = false
        ),
        AiHordeModelSpec(
            id = "AlbedoBase XL (SDXL)",
            shortName = "AlbedoBase XL",
            subtitle = "Top SDXL 1024×1024 Realism · NSFW OK",
            isSdxl = true
        ),
        AiHordeModelSpec(
            id = "Fustercluck",
            shortName = "Fustercluck",
            subtitle = "Unfiltered Realism SD1.5 · High Workers",
            isSdxl = false
        ),
        AiHordeModelSpec(
            id = "epiCRealism",
            shortName = "epiCRealism",
            subtitle = "Natural DSLR Skin & Portrait SD1.5 · NSFW OK",
            isSdxl = false
        ),
        AiHordeModelSpec(
            id = "Dreamshaper",
            shortName = "Dreamshaper",
            subtitle = "Versatile Detail SD1.5 · Fast Workers",
            isSdxl = false
        ),
        AiHordeModelSpec(
            id = "SDXL 1.0",
            shortName = "SDXL 1.0",
            subtitle = "Classic 1024×1024 SDXL · NSFW OK",
            isSdxl = true
        ),
        AiHordeModelSpec(
            id = "AbsoluteReality",
            shortName = "AbsoluteReality",
            subtitle = "Crisp Studio Portrait SD1.5 · NSFW OK",
            isSdxl = false
        ),
        AiHordeModelSpec(
            id = "Deliberate",
            shortName = "Deliberate",
            subtitle = "High-Detail Realism SD1.5 · NSFW OK",
            isSdxl = false
        ),
        AiHordeModelSpec(
            id = "Pony Diffusion XL",
            shortName = "Pony XL",
            subtitle = "Detailed XL · Unfiltered Workers",
            isSdxl = true
        )
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var activeCall: Call? = null

    @Volatile
    private var activeJobId: String? = null

    @Volatile
    private var activeApiKeyForCancel: String = GUEST_API_KEY

    @Volatile
    private var cancelled = false

    fun effectiveKey(raw: String): String {
        val trimmed = raw.trim()
        return trimmed.ifEmpty { GUEST_API_KEY }
    }

    fun findModel(id: String, liveModels: List<AiHordeModelSpec> = curatedModels): AiHordeModelSpec {
        return liveModels.firstOrNull { it.id == id }
            ?: curatedModels.firstOrNull { it.id == id }
            ?: curatedModels.first()
    }

    fun cancel() {
        cancelled = true
        runCatching { activeCall?.cancel() }
        val jid = activeJobId
        val key = activeApiKeyForCancel
        if (!jid.isNullOrBlank()) {
            Thread {
                runCatching {
                    val req = Request.Builder()
                        .url("$BASE_URL/generate/status/$jid")
                        .header("apikey", key)
                        .header("Client-Agent", CLIENT_AGENT)
                        .delete()
                        .build()
                    client.newCall(req).execute().close()
                }
            }.start()
        }
    }

    suspend fun verifyKey(rawApiKey: String): Result<String> = withContext(Dispatchers.IO) {
        val key = effectiveKey(rawApiKey)
        if (key == GUEST_API_KEY) {
            return@withContext Result.success("Guest Mode ✓ (0000000000 · Standard Queue)")
        }
        try {
            val req = Request.Builder()
                .url("$BASE_URL/find_user")
                .header("apikey", key)
                .header("Client-Agent", CLIENT_AGENT)
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IOException(parseHordeError(body, resp.code)))
                }
                val obj = JSONObject(body)
                val username = obj.optString("username", "User")
                val kudos = obj.optDouble("kudos", 0.0).toInt()
                Result.success("✓ $username · $kudos Kudos")
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun fetchOnlineModels(): Result<List<AiHordeModelSpec>> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("$BASE_URL/status/models?type=image&model_state=known")
                .header("Client-Agent", CLIENT_AGENT)
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IOException(parseHordeError(body, resp.code)))
                }
                val arr = JSONArray(body)
                val workerMap = HashMap<String, Int>()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val name = o.optString("name")
                    val cnt = o.optInt("count", 0)
                    if (name.isNotBlank() && cnt > 0) {
                        workerMap[name] = cnt
                    }
                }
                val updatedCurated = curatedModels.map { spec ->
                    spec.copy(workerCount = workerMap[spec.id] ?: 0)
                }
                val curatedIds = curatedModels.map { it.id }.toSet()
                val extras = workerMap.entries
                    .filter { (name, cnt) ->
                        cnt >= 4 &&
                            name !in curatedIds &&
                            !name.contains("Inpainting", ignoreCase = true)
                    }
                    .sortedByDescending { it.value }
                    .take(10)
                    .map { (name, cnt) ->
                        val isXl = name.contains("XL", ignoreCase = true) ||
                            name.contains("Pony", ignoreCase = true) ||
                            name.contains("Flux", ignoreCase = true)
                        AiHordeModelSpec(
                            id = name,
                            shortName = name.substringBefore(" - ").take(22),
                            subtitle = "${if (isXl) "SDXL" else "SD1.5"} · $cnt online workers",
                            isSdxl = isXl,
                            workerCount = cnt
                        )
                    }
                val combined = (updatedCurated.filter { it.workerCount > 0 } +
                    updatedCurated.filter { it.workerCount <= 0 } +
                    extras).distinctBy { it.id }
                Result.success(combined)
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun generateImage(
        apiKeyRaw: String,
        modelId: String,
        prompt: String,
        negativePrompt: String,
        width: Int,
        height: Int,
        steps: Int,
        cfgScale: Float,
        seed: Long,
        initBitmap: Bitmap? = null,
        img2ImgStrength: Float = 0.55f,
        onStatus: (String) -> Unit = {}
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        cancelled = false
        activeJobId = null
        val key = effectiveKey(apiKeyRaw)
        activeApiKeyForCancel = key

        try {
            val safeW = ((width / 64).coerceAtLeast(4) * 64).coerceIn(256, 1280)
            val safeH = ((height / 64).coerceAtLeast(4) * 64).coerceIn(256, 1280)
            val safeSteps = steps.coerceIn(10, 50)
            val combinedPrompt = if (negativePrompt.isNotBlank()) {
                "${prompt.trim()} ### ${negativePrompt.trim()}"
            } else {
                prompt.trim()
            }

            val paramsObj = JSONObject().apply {
                put("sampler_name", "k_dpmpp_2m")
                put("cfg_scale", (cfgScale.coerceIn(1.0f, 15.0f) * 10f).roundToInt() / 10.0)
                put("width", safeW)
                put("height", safeH)
                put("steps", safeSteps)
                put("n", 1)
                put("karras", true)
                put("clip_skip", 1)
                if (seed > 0L) {
                    put("seed", seed.toString())
                }
                if (initBitmap != null) {
                    put("denoising_strength", String.format(Locale.US, "%.2f", img2ImgStrength.coerceIn(0.1f, 0.95f)).toDouble())
                }
            }

            val payload = JSONObject().apply {
                put("prompt", combinedPrompt)
                put("params", paramsObj)
                put("nsfw", true)
                put("censor_nsfw", false)
                put("trusted_workers", false)
                put("slow_workers", true)
                put("r2", true)
                put("allow_downgrade", true)
                put("models", JSONArray().put(modelId.ifBlank { DEFAULT_MODEL_ID }))
                if (initBitmap != null) {
                    val b64 = bitmapToBase64Jpeg(initBitmap, safeW, safeH)
                    put("source_image", b64)
                    put("source_processing", "img2img")
                }
            }

            onStatus("Submitting to AI Horde…")
            val submitReq = Request.Builder()
                .url("$BASE_URL/generate/async")
                .header("apikey", key)
                .header("Client-Agent", CLIENT_AGENT)
                .header("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            val jobId: String
            val submitCall = client.newCall(submitReq)
            activeCall = submitCall
            submitCall.execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IOException(parseHordeError(raw, resp.code)))
                }
                val obj = JSONObject(raw)
                jobId = obj.optString("id")
                if (jobId.isBlank()) {
                    return@withContext Result.failure(IOException("AI Horde did not return a Job ID"))
                }
            }
            activeJobId = jobId

            val pollDeadline = System.currentTimeMillis() + 240_000L
            while (!cancelled && System.currentTimeMillis() < pollDeadline) {
                delay(2400L)
                if (cancelled) break

                val checkReq = Request.Builder()
                    .url("$BASE_URL/generate/check/$jobId")
                    .header("Client-Agent", CLIENT_AGENT)
                    .get()
                    .build()
                val checkCall = client.newCall(checkReq)
                activeCall = checkCall

                var done = false
                checkCall.execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        if (resp.code == 404) {
                            return@withContext Result.failure(IOException("AI Horde job expired — please retry"))
                        }
                        return@withContext Result.failure(IOException(parseHordeError(raw, resp.code)))
                    }
                    val obj = JSONObject(raw)
                    done = obj.optBoolean("done", false)
                    val faulted = obj.optBoolean("faulted", false)
                    val isPossible = obj.optBoolean("is_possible", true)
                    if (faulted) {
                        return@withContext Result.failure(IOException("AI Horde worker faulted — please retry or pick another model"))
                    }
                    if (!isPossible) {
                        return@withContext Result.failure(IOException("No online NSFW worker supports this model/size right now — try ICBINP or AlbedoBase XL"))
                    }
                    val qPos = obj.optInt("queue_position", 0)
                    val waitSec = obj.optInt("wait_time", 0)
                    val processing = obj.optInt("processing", 0)
                    val msg = when {
                        done -> "Downloading HD image…"
                        processing > 0 -> "AI Horde rendering… (~${waitSec.coerceAtLeast(3)}s)"
                        qPos > 0 -> "AI Horde Queue #$qPos · ~${waitSec.coerceAtLeast(5)}s"
                        else -> "Waiting for AI Horde worker… (~${waitSec.coerceAtLeast(5)}s)"
                    }
                    onStatus(msg)
                }
                if (done) break
            }

            if (cancelled) {
                return@withContext Result.failure(IOException("CANCELLED"))
            }
            if (System.currentTimeMillis() >= pollDeadline) {
                cancel()
                return@withContext Result.failure(IOException("AI Horde timed out (4m) — workers are busy, please retry"))
            }

            val statusReq = Request.Builder()
                .url("$BASE_URL/generate/status/$jobId")
                .header("Client-Agent", CLIENT_AGENT)
                .get()
                .build()
            val statusCall = client.newCall(statusReq)
            activeCall = statusCall

            val imgRef: String
            var wasCensored = false
            statusCall.execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IOException(parseHordeError(raw, resp.code)))
                }
                val obj = JSONObject(raw)
                val gens = obj.optJSONArray("generations")
                if (gens == null || gens.length() == 0) {
                    return@withContext Result.failure(IOException("AI Horde returned 0 images"))
                }
                val first = gens.getJSONObject(0)
                wasCensored = first.optBoolean("censored", false)
                imgRef = first.optString("img")
            }

            if (wasCensored) {
                return@withContext Result.failure(
                    IOException("Worker censored this image — try Fustercluck, ICBINP Realism, or AlbedoBase XL")
                )
            }
            if (imgRef.isBlank()) {
                return@withContext Result.failure(IOException("AI Horde returned empty image URL"))
            }

            val bmp: Bitmap? = if (imgRef.startsWith("http://") || imgRef.startsWith("https://")) {
                val dlReq = Request.Builder().url(imgRef).get().build()
                val dlCall = client.newCall(dlReq)
                activeCall = dlCall
                dlCall.execute().use { dlResp ->
                    if (!dlResp.isSuccessful) {
                        return@withContext Result.failure(IOException("Image download failed (HTTP ${dlResp.code})"))
                    }
                    val bytes = dlResp.body?.bytes() ?: ByteArray(0)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }
            } else {
                val decoded = Base64.decode(imgRef, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
            }

            if (bmp == null) {
                Result.failure(IOException("Failed to decode AI Horde image"))
            } else {
                Result.success(bmp)
            }
        } catch (t: Throwable) {
            if (cancelled) {
                Result.failure(IOException("CANCELLED"))
            } else {
                Result.failure(t)
            }
        } finally {
            activeCall = null
            activeJobId = null
        }
    }

    private fun bitmapToBase64Jpeg(bmp: Bitmap, targetW: Int, targetH: Int): String {
        val scaled = if (bmp.width != targetW || bmp.height != targetH) {
            Bitmap.createScaledBitmap(bmp, targetW, targetH, true)
        } else {
            bmp
        }
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 92, baos)
        if (scaled !== bmp) scaled.recycle()
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    private fun parseHordeError(body: String, httpCode: Int): String {
        return try {
            val obj = JSONObject(body)
            val rc = obj.optString("rc")
            val msg = obj.optString("message").ifBlank { body.take(160) }
            when {
                rc == "KudosUpfront" -> "Kudos limit reached for this resolution — switch to 512×512 or wait a moment ($msg)"
                rc == "InvalidAPIKey" || httpCode == 401 || httpCode == 403 -> "Invalid AI Horde API Key — check Settings"
                httpCode == 429 -> "AI Horde rate limit — wait 5s and retry ($msg)"
                msg.isNotBlank() -> "AI Horde: $msg"
                else -> "AI Horde HTTP $httpCode"
            }
        } catch (_: Throwable) {
            "AI Horde HTTP $httpCode: ${body.take(120)}"
        }
    }
}
