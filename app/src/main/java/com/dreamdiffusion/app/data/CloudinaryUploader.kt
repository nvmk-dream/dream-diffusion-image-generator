package com.dreamdiffusion.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

object CloudinaryUploader {
    private const val CLOUD_NAME = "dazmrxsyc"
    private const val UPLOAD_PRESET = "my_girls_upload"
    const val DEFAULT_FOLDER = "my-girls/offline-dream"
    private const val API_BASE = CloudinaryBrowserRepository.API_BASE

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    suspend fun uploadImage(
        filePath: String,
        folder: String = DEFAULT_FOLDER,
        tag: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val file = File(filePath)
            if (!file.exists()) {
                return@withContext Result.failure(IOException("Image file not found"))
            }
            val cleanFolder = folder.trim().ifBlank { DEFAULT_FOLDER }
            val folderTag = CloudinaryBrowserRepository.folderToTag(cleanFolder)
            val tagsCsv = listOfNotNull(folderTag.takeIf { it.isNotBlank() }, tag?.takeIf { it.isNotBlank() })
                .distinct()
                .joinToString(",")

            // Best-effort folder creation on Render backend
            runCatching {
                val createReq = Request.Builder()
                    .url("$API_BASE/api/cloudinary/create-folder")
                    .post(JSONObject().put("folder", cleanFolder).toString().toRequestBody(jsonMedia))
                    .build()
                client.newCall(createReq).execute().close()
            }

            val mime = if (file.name.lowercase().endsWith(".jpg") || file.name.lowercase().endsWith(".jpeg")) {
                "image/jpeg"
            } else {
                "image/png"
            }

            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file",
                    file.name,
                    file.asRequestBody(mime.toMediaType())
                )
                .addFormDataPart("upload_preset", UPLOAD_PRESET)
                .addFormDataPart("folder", cleanFolder)
                .addFormDataPart("tags", tagsCsv)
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
                val json = JSONObject(respText)
                val secureUrl = json.optString("secure_url").trim()
                val publicId = json.optString("public_id").trim()
                if (secureUrl.isBlank()) {
                    return@withContext Result.failure(IOException("Cloudinary returned empty URL"))
                }

                // Best-effort track so My Dream Women Cloud Gallery updates immediately
                if (publicId.isNotBlank()) {
                    runCatching {
                        val trackJson = JSONObject()
                            .put("folder", cleanFolder)
                            .put("public_id", publicId)
                            .put("url", secureUrl)
                            .toString()
                        val trackReq = Request.Builder()
                            .url("$API_BASE/api/cloudinary/track")
                            .post(trackJson.toRequestBody(jsonMedia))
                            .build()
                        client.newCall(trackReq).execute().close()
                    }
                }

                Result.success(secureUrl)
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }
}
