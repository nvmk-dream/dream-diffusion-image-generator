package com.dreamdiffusion.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

object CloudinaryUploader {
    private const val CLOUD_NAME = "dazmrxsyc"
    private const val UPLOAD_PRESET = "my_girls_upload"
    private const val FOLDER = "my-girls/offline-dream"

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    suspend fun uploadImage(filePath: String, tag: String = "dream_offline"): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val file = File(filePath)
                if (!file.exists()) {
                    return@withContext Result.failure(IOException("Image file not found"))
                }
                val body = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "file",
                        file.name,
                        file.asRequestBody("image/png".toMediaType())
                    )
                    .addFormDataPart("upload_preset", UPLOAD_PRESET)
                    .addFormDataPart("folder", FOLDER)
                    .addFormDataPart("tags", tag)
                    .build()

                val request = Request.Builder()
                    .url("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload")
                    .post(body)
                    .build()

                client.newCall(request).execute().use { resp ->
                    val respText = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        val errMsg = try {
                            JSONObject(respText).optJSONObject("error")?.optString("message")
                        } catch (_: Throwable) {
                            null
                        } ?: "HTTP ${resp.code}"
                        return@withContext Result.failure(IOException("Cloudinary upload failed: $errMsg"))
                    }
                    val secureUrl = JSONObject(respText).optString("secure_url")
                    if (secureUrl.isBlank()) {
                        Result.failure(IOException("Cloudinary returned empty URL"))
                    } else {
                        Result.success(secureUrl)
                    }
                }
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }
}
