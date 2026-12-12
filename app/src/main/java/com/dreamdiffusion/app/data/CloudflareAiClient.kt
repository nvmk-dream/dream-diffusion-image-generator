package com.dreamdiffusion.app.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

enum class CloudSchemaType {
    FLUX1_JSON,
    FLUX2_MULTIPART,
    SDXL_JSON,
    LEONARDO_JSON
}

data class CloudModelSpec(
    val id: String,
    val name: String,
    val shortName: String,
    val subtitle: String,
    val schemaType: CloudSchemaType,
    val defaultSteps: Int,
    val maxSteps: Int,
    val defaultGuidance: Float,
    val supportsNegative: Boolean,
    val supportsImg2Img: Boolean,
    val supportsCustomSize: Boolean
)

object CloudflareAiClient {

    const val DEFAULT_MODEL_ID = "@cf/black-forest-labs/flux-1-schnell"

    val models: List<CloudModelSpec> = listOf(
        CloudModelSpec(
            id = "@cf/black-forest-labs/flux-1-schnell",
            name = "FLUX.1 Schnell (12B)",
            shortName = "FLUX.1 Schnell",
            subtitle = "Free Quota · ~500 tokens · 1024×1024 · Steps 1–8",
            schemaType = CloudSchemaType.FLUX1_JSON,
            defaultSteps = 6,
            maxSteps = 8,
            defaultGuidance = 3.5f,
            supportsNegative = false,
            supportsImg2Img = false,
            supportsCustomSize = false
        ),
        CloudModelSpec(
            id = "@cf/black-forest-labs/flux-2-klein-4b",
            name = "FLUX.2 Klein 4B",
            shortName = "FLUX.2 Klein 4B",
            subtitle = "Ultra-Fast HD · 500+ tokens · Custom Size & Img2Img",
            schemaType = CloudSchemaType.FLUX2_MULTIPART,
            defaultSteps = 4,
            maxSteps = 8,
            defaultGuidance = 3.5f,
            supportsNegative = false,
            supportsImg2Img = true,
            supportsCustomSize = true
        ),
        CloudModelSpec(
            id = "@cf/black-forest-labs/flux-2-klein-9b",
            name = "FLUX.2 Klein 9B",
            shortName = "FLUX.2 Klein 9B",
            subtitle = "High Detail FLUX.2 · 500+ tokens · Custom Size & Img2Img",
            schemaType = CloudSchemaType.FLUX2_MULTIPART,
            defaultSteps = 4,
            maxSteps = 8,
            defaultGuidance = 3.5f,
            supportsNegative = false,
            supportsImg2Img = true,
            supportsCustomSize = true
        ),
        CloudModelSpec(
            id = "@cf/black-forest-labs/flux-2-dev",
            name = "FLUX.2 Dev",
            shortName = "FLUX.2 Dev",
            subtitle = "Max FLUX Realism · 500+ tokens · Custom Size & Img2Img",
            schemaType = CloudSchemaType.FLUX2_MULTIPART,
            defaultSteps = 20,
            maxSteps = 28,
            defaultGuidance = 4.0f,
            supportsNegative = false,
            supportsImg2Img = true,
            supportsCustomSize = true
        ),
        CloudModelSpec(
            id = "@cf/bytedance/stable-diffusion-xl-lightning",
            name = "SDXL Lightning",
            shortName = "SDXL Lightning",
            subtitle = "Fast SDXL · Neg Prompt · Custom HD & Img2Img",
            schemaType = CloudSchemaType.SDXL_JSON,
            defaultSteps = 8,
            maxSteps = 20,
            defaultGuidance = 2.5f,
            supportsNegative = true,
            supportsImg2Img = true,
            supportsCustomSize = true
        ),
        CloudModelSpec(
            id = "@cf/stabilityai/stable-diffusion-xl-base-1.0",
            name = "SDXL 1.0 Base",
            shortName = "SDXL 1.0",
            subtitle = "Classic SDXL · Neg Prompt · Custom HD & Img2Img",
            schemaType = CloudSchemaType.SDXL_JSON,
            defaultSteps = 20,
            maxSteps = 20,
            defaultGuidance = 7.5f,
            supportsNegative = true,
            supportsImg2Img = true,
            supportsCustomSize = true
        ),
        CloudModelSpec(
            id = "@cf/leonardo/phoenix-1.0",
            name = "Leonardo Phoenix 1.0",
            shortName = "Phoenix 1.0",
            subtitle = "Sharp Prompt Adherence · Neg Prompt · HD",
            schemaType = CloudSchemaType.LEONARDO_JSON,
            defaultSteps = 20,
            maxSteps = 30,
            defaultGuidance = 4.0f,
            supportsNegative = true,
            supportsImg2Img = false,
            supportsCustomSize = true
        ),
        CloudModelSpec(
            id = "@cf/leonardo/lucid-origin",
            name = "Leonardo Lucid Origin",
            shortName = "Lucid Origin",
            subtitle = "Crisp Studio Photoreal · Neg Prompt · HD",
            schemaType = CloudSchemaType.LEONARDO_JSON,
            defaultSteps = 20,
            maxSteps = 30,
            defaultGuidance = 4.5f,
            supportsNegative = true,
            supportsImg2Img = false,
            supportsCustomSize = true
        )
    )

    fun findModel(id: String): CloudModelSpec =
        models.firstOrNull { it.id == id } ?: models.first()

    fun extractAccountId(raw: String): String {
        val clean = raw.trim()
        if (clean.isEmpty()) return ""
        val match = Regex("([a-fA-F0-9]{32})").find(clean)
        return match?.groupValues?.get(1)?.lowercase() ?: clean
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val pngMediaType = "image/png".toMediaType()

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var activeCall: Call? = null

    @Volatile
    private var cancelled: Boolean = false

    fun cancel() {
        cancelled = true
        try {
            activeCall?.cancel()
        } catch (_: Throwable) {
        }
    }

    suspend fun verifyToken(accountIdRaw: String, apiTokenRaw: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val accountId = extractAccountId(accountIdRaw)
                val token = apiTokenRaw.trim()
                if (token.isEmpty()) {
                    return@withContext Result.failure(IOException("Cloudflare API Token காலியாக உள்ளது"))
                }
                val verifyReq = Request.Builder()
                    .url("https://api.cloudflare.com/client/v4/user/tokens/verify")
                    .header("Authorization", "Bearer $token")
                    .get()
                    .build()
                client.newCall(verifyReq).execute().use { resp ->
                    val bodyStr = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(IOException(parseCloudflareError(bodyStr, resp.code)))
                    }
                    val status = try {
                        JSONObject(bodyStr).optJSONObject("result")?.optString("status").orEmpty()
                    } catch (_: Throwable) {
                        ""
                    }
                    if (!status.equals("active", ignoreCase = true)) {
                        return@withContext Result.failure(IOException("Token status: ${status.ifBlank { "inactive" }}"))
                    }
                }
                if (accountId.isEmpty()) {
                    return@withContext Result.success("API Token active ✓ (Account ID கொடுக்கவும்)")
                }
                val accReq = Request.Builder()
                    .url("https://api.cloudflare.com/client/v4/accounts/$accountId/ai/models/search?per_page=1")
                    .header("Authorization", "Bearer $token")
                    .get()
                    .build()
                client.newCall(accReq).execute().use { resp ->
                    val bodyStr = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(IOException("Account check: ${parseCloudflareError(bodyStr, resp.code)}"))
                    }
                }
                Result.success("Cloudflare Token & Account Active ✓")
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }

    suspend fun generateImage(
        accountIdRaw: String,
        apiTokenRaw: String,
        model: CloudModelSpec,
        prompt: String,
        negativePrompt: String,
        width: Int,
        height: Int,
        steps: Int,
        cfgScale: Float,
        seed: Long,
        initBitmap: Bitmap? = null,
        img2ImgStrength: Float = 0.55f
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        cancelled = false
        try {
            val accountId = extractAccountId(accountIdRaw)
            val token = apiTokenRaw.trim()
            if (accountId.isEmpty() || token.isEmpty()) {
                return@withContext Result.failure(
                    IOException("Settings → Cloud HD-ல் Cloudflare Account ID & Token கொடுக்கவும்")
                )
            }

            val cleanPrompt = prompt.trim()
            val boundedPrompt = if (model.schemaType == CloudSchemaType.FLUX1_JSON && cleanPrompt.length > 2048) {
                cleanPrompt.take(2048)
            } else {
                cleanPrompt
            }

            val safeSteps = steps.coerceIn(1, model.maxSteps)
            val url = "https://api.cloudflare.com/client/v4/accounts/$accountId/ai/run/${model.id}"

            val requestBody = when (model.schemaType) {
                CloudSchemaType.FLUX1_JSON -> {
                    val json = JSONObject().apply {
                        put("prompt", boundedPrompt)
                        put("steps", safeSteps.coerceIn(1, 8))
                    }
                    json.toString().toRequestBody(jsonMediaType)
                }

                CloudSchemaType.FLUX2_MULTIPART -> {
                    val mb = MultipartBody.Builder().setType(MultipartBody.FORM)
                        .addFormDataPart("prompt", boundedPrompt)
                        .addFormDataPart("width", width.coerceIn(256, 2048).toString())
                        .addFormDataPart("height", height.coerceIn(256, 2048).toString())
                        .addFormDataPart("steps", safeSteps.coerceIn(1, model.maxSteps).toString())
                    if (seed >= 0L) {
                        mb.addFormDataPart("seed", seed.toString())
                    }
                    if (initBitmap != null) {
                        val pngBytes = bitmapToPngBytes(initBitmap)
                        mb.addFormDataPart(
                            "input_image_0",
                            "init.png",
                            pngBytes.toRequestBody(pngMediaType)
                        )
                    }
                    mb.build()
                }

                CloudSchemaType.SDXL_JSON -> {
                    val json = JSONObject().apply {
                        put("prompt", boundedPrompt)
                        if (negativePrompt.isNotBlank()) put("negative_prompt", negativePrompt.trim())
                        put("width", width.coerceIn(256, 2048))
                        put("height", height.coerceIn(256, 2048))
                        put("num_steps", safeSteps.coerceIn(1, 20))
                        put("guidance", cfgScale.coerceIn(1f, 20f).toDouble())
                        if (seed >= 0L) put("seed", seed)
                        if (initBitmap != null) {
                            val b64 = Base64.encodeToString(bitmapToPngBytes(initBitmap), Base64.NO_WRAP)
                            put("image_b64", b64)
                            put("strength", img2ImgStrength.coerceIn(0.1f, 0.95f).toDouble())
                        }
                    }
                    json.toString().toRequestBody(jsonMediaType)
                }

                CloudSchemaType.LEONARDO_JSON -> {
                    val json = JSONObject().apply {
                        put("prompt", boundedPrompt)
                        if (negativePrompt.isNotBlank()) put("negative_prompt", negativePrompt.trim())
                        put("width", width.coerceIn(256, 2048))
                        put("height", height.coerceIn(256, 2048))
                        put("num_steps", safeSteps.coerceIn(1, 50))
                        put("guidance", cfgScale.coerceIn(2f, 10f).toDouble())
                        if (seed >= 0L) put("seed", seed)
                    }
                    json.toString().toRequestBody(jsonMediaType)
                }
            }

            val req = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer $token")
                .post(requestBody)
                .build()

            val call = client.newCall(req)
            activeCall = call
            call.execute().use { resp ->
                val rawBytes = resp.body?.bytes() ?: ByteArray(0)
                val cType = resp.header("Content-Type").orEmpty().lowercase()

                if (!resp.isSuccessful) {
                    val text = rawBytes.toString(Charsets.UTF_8)
                    return@withContext Result.failure(IOException(parseCloudflareError(text, resp.code)))
                }

                val bmp: Bitmap? = if (cType.startsWith("image/") || isRawImageHeader(rawBytes)) {
                    BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                } else {
                    val text = rawBytes.toString(Charsets.UTF_8)
                    val obj = JSONObject(text)
                    if (!obj.optBoolean("success", true)) {
                        return@withContext Result.failure(IOException(parseCloudflareError(text, resp.code)))
                    }
                    val imgB64 = obj.optJSONObject("result")?.optString("image").orEmpty()
                    if (imgB64.isBlank()) {
                        return@withContext Result.failure(IOException("Cloudflare returned empty image"))
                    }
                    val decoded = Base64.decode(imgB64, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
                }

                if (bmp == null) {
                    Result.failure(IOException("Failed to decode Cloud HD image"))
                } else {
                    Result.success(bmp)
                }
            }
        } catch (t: Throwable) {
            if (cancelled) {
                Result.failure(IOException("CANCELLED"))
            } else {
                Result.failure(t)
            }
        } finally {
            activeCall = null
        }
    }

    private fun bitmapToPngBytes(bmp: Bitmap): ByteArray {
        val baos = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 95, baos)
        return baos.toByteArray()
    }

    private fun isRawImageHeader(bytes: ByteArray): Boolean {
        if (bytes.size < 4) return false
        val isPng = bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte()
        val isJpg = bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte()
        val isWebp = bytes[0] == 0x52.toByte() && bytes[1] == 0x49.toByte()
        return isPng || isJpg || isWebp
    }

    private fun parseCloudflareError(body: String, httpCode: Int): String {
        return try {
            val obj = JSONObject(body)
            val errArr = obj.optJSONArray("errors")
            val msg = if (errArr != null && errArr.length() > 0) {
                errArr.getJSONObject(0).optString("message")
            } else {
                obj.optString("message")
            }
            if (!msg.isNullOrBlank()) "Cloudflare: $msg" else "Cloudflare HTTP $httpCode"
        } catch (_: Throwable) {
            "Cloudflare HTTP $httpCode"
        }
    }
}
