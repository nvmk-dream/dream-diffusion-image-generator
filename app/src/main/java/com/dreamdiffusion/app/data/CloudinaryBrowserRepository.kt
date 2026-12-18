package com.dreamdiffusion.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class CloudFolderItem(
    val id: String,
    val name: String,
    val colorHex: String,
    val letter: String,
    val flatFolderPath: String? = null,
)

data class CloudStyleItem(
    val id: String,
    val name: String,
    val folderName: String,
)

data class CloudPhotoItem(
    val url: String,
    val thumbnailUrl: String,
    val publicId: String,
)

data class SavedAvatarShortcut(
    val label: String,
    val url: String,
)

object CloudinaryBrowserRepository {
    const val API_BASE = "https://my-dream-women-v-3-0.onrender.com"
    const val CLOUDINARY_CLOUD = "dazmrxsyc"
    const val SAVED_PROMPTS_META_KEY = "dream_saved_prompts"
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val quickFolders = listOf(
        CloudFolderItem("offline_dream", "Offline Dream", "#2563EB", "D", flatFolderPath = "my-girls/offline-dream"),
        CloudFolderItem("avatars", "Avatars", "#EC4899", "A", flatFolderPath = "my-girls/avatars"),
        CloudFolderItem("chips_image", "Chips Image", "#A855F7", "C", flatFolderPath = "my-girls/chips-image"),
        CloudFolderItem("common", "Common", "#06B6D4", "G", flatFolderPath = "my-girls/common"),
    )

    private val builtInCharacters = listOf(
        CloudFolderItem("kiruthika", "கிருத்திகா", "#FF6B9D", "கி"),
        CloudFolderItem("priya", "ப்ரியா", "#E91E63", "ப்"),
        CloudFolderItem("arya_machi", "லதா", "#FB8C00", "ல"),
        CloudFolderItem("lakshmi", "காவ்யா", "#8E24AA", "கா"),
        CloudFolderItem("divya", "திவ்யா மிஸ்", "#00897B", "தி"),
        CloudFolderItem("ramya_wife", "மனைவி ராம்யா", "#388E3C", "ரா"),
        CloudFolderItem("rani_mamiyar", "மாமியார் ராணி", "#5E35B1", "மா"),
        CloudFolderItem("sudha", "சுதா", "#00ACC1", "ச"),
        CloudFolderItem("anitha", "அனிதா", "#F4511E", "அ"),
        CloudFolderItem("malar", "மலர்", "#EC407A", "ம"),
        CloudFolderItem("sumathi", "சுமதி", "#FFA726", "சு"),
        CloudFolderItem("maithili", "மைதிலி", "#26A69A", "மை"),
        CloudFolderItem("selvi_wife", "மனைவி செல்வி", "#7CB342", "செ"),
        CloudFolderItem("janani_ex", "முன்னாள் காதலி ஜானனி", "#EF5350", "ஜ"),
        CloudFolderItem("kayal_machinichi", "மச்சினிச்சி கயல்", "#26C6DA", "க"),
        CloudFolderItem("geetha", "கீதா", "#1976D2", "கீ"),
    )

    val defaultStyles = listOf(
        CloudStyleItem("normal", "Normal", "normal"),
        CloudStyleItem("saree", "Saree", "saree"),
        CloudStyleItem("sleeping", "Sleeping", "sleeping"),
        CloudStyleItem("legs", "Legs", "legs"),
        CloudStyleItem("highslit", "High Slit", "highslit"),
        CloudStyleItem("cleavage", "Cleavage", "cleavage"),
        CloudStyleItem("seminude", "Semi Nude", "seminude"),
        CloudStyleItem("nude", "Nude", "nude"),
    )

    private fun httpGet(url: String): String? = runCatching {
        val req = Request.Builder().url(url).get().build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) return null
            res.body?.string()
        }
    }.getOrNull()

    fun builtInCharactersList(): List<CloudFolderItem> = builtInCharacters

    fun cachedCharacterAvatarFile(context: Context, charId: String): File? {
        val dir = File(context.filesDir, "face_swap_avatars")
        val f = File(dir, "${charId}.jpg")
        return if (f.exists() && f.length() > 512L) f else null
    }

    suspend fun resolveCharacterAvatarUrl(charId: String): String? = withContext(Dispatchers.IO) {
        val avatars = runCatching { fetchSavedAvatars(charId) }.getOrDefault(emptyList())
        if (avatars.isNotEmpty()) return@withContext avatars.first().url
        val tryFolders = listOf(
            "my-girls/$charId/normal",
            "my-girls/$charId/selfie",
            "my-girls/$charId",
        )
        for (folder in tryFolders) {
            val imgs = runCatching { listImages(folder) }.getOrDefault(emptyList())
            if (imgs.isNotEmpty()) return@withContext imgs.first().url
        }
        null
    }

    suspend fun downloadCharacterAvatarFile(
        context: Context,
        charId: String,
        imageUrl: String,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(imageUrl).get().build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) {
                    throw IOException("Cloudinary character photo failed (HTTP ${res.code})")
                }
                val bytes = res.body?.bytes() ?: throw IOException("Empty character photo")
                if (bytes.isEmpty()) throw IOException("Empty character photo")
                val dir = File(context.filesDir, "face_swap_avatars").apply { mkdirs() }
                val tmp = File(dir, "${charId}.tmp")
                val out = File(dir, "${charId}.jpg")
                tmp.writeBytes(bytes)
                if (!tmp.renameTo(out)) {
                    tmp.copyTo(out, overwrite = true)
                    tmp.delete()
                }
                out
            }
        }
    }

    fun toThumbUrl(url: String, size: Int = 300): String {
        val marker = "/image/upload/"
        val idx = url.indexOf(marker)
        if (idx < 0) return url
        val after = url.substring(idx + marker.length)
        if (after.startsWith("w_") || after.startsWith("c_")) return url
        return url.substring(0, idx + marker.length) + "w_${size},h_${size},c_fill,q_auto,f_auto/" + after
    }

    private fun isDisplayableImage(url: String, publicId: String, resourceType: String): Boolean {
        if (resourceType.equals("raw", ignoreCase = true) || resourceType.equals("video", ignoreCase = true)) {
            return false
        }
        val lowUrl = url.lowercase()
        val lowId = publicId.lowercase()
        if (lowUrl.contains("/raw/upload/") || lowUrl.contains("/video/upload/")) return false
        if (lowId.startsWith("my-girls/meta/") || lowId.contains("/.folder_placeholder")) return false
        if (lowUrl.endsWith(".json") || lowUrl.endsWith(".txt") || lowUrl.endsWith(".mp4") || lowUrl.endsWith(".webm")) {
            return false
        }
        return url.startsWith("http://") || url.startsWith("https://")
    }

    fun folderToTag(folder: String): String =
        folder.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

    suspend fun fetchCharacters(): List<CloudFolderItem> = withContext(Dispatchers.IO) {
        val out = linkedMapOf<String, CloudFolderItem>()
        builtInCharacters.forEach { out[it.id] = it }

        val raw = httpGet("$API_BASE/api/cloudinary/meta?key=custom_chars")
            ?: httpGet("https://res.cloudinary.com/$CLOUDINARY_CLOUD/raw/upload/my-girls/meta/custom_chars?_t=${System.currentTimeMillis()}")

        if (!raw.isNullOrBlank()) {
            runCatching {
                val arr: JSONArray? = when {
                    raw.trim().startsWith("[") -> JSONArray(raw)
                    else -> {
                        val obj = JSONObject(raw)
                        obj.optJSONArray("data") ?: obj.optJSONArray("value")
                    }
                }
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val id = o.optString("id").trim()
                        val name = o.optString("name").trim()
                        if (id.isNotEmpty() && name.isNotEmpty() && !out.containsKey(id)) {
                            out[id] = CloudFolderItem(
                                id = id,
                                name = name,
                                colorHex = o.optString("color").ifBlank { "#9333EA" },
                                letter = o.optString("letter").ifBlank { name.take(1).uppercase() }
                            )
                        }
                    }
                }
            }
        }
        out.values.toList()
    }

    suspend fun fetchPhotoStyles(): List<CloudStyleItem> = withContext(Dispatchers.IO) {
        val raw = httpGet("$API_BASE/api/photo-styles") ?: return@withContext defaultStyles
        runCatching {
            val arr = if (raw.trim().startsWith("[")) {
                JSONArray(raw)
            } else {
                val obj = JSONObject(raw)
                obj.optJSONArray("styles") ?: obj.optJSONArray("data")
            } ?: return@withContext defaultStyles

            val parsed = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id").ifBlank { o.optString("key") }.trim()
                    val name = o.optString("name").ifBlank { id.replaceFirstChar { it.uppercase() } }.trim()
                    val folder = o.optString("folder").ifBlank { id }.trim()
                    val active = if (o.has("active")) o.optBoolean("active", true) else true
                    if (id.isNotEmpty() && active) {
                        add(CloudStyleItem(id = id, name = name, folderName = folder))
                    }
                }
            }
            if (parsed.isNotEmpty()) parsed else defaultStyles
        }.getOrDefault(defaultStyles)
    }

    suspend fun fetchSavedAvatars(charId: String): List<SavedAvatarShortcut> = withContext(Dispatchers.IO) {
        val metaKey = "persona_edit_$charId"
        val enc = URLEncoder.encode(metaKey, "UTF-8")
        val raw = httpGet("$API_BASE/api/cloudinary/meta?key=$enc")
            ?: httpGet("https://res.cloudinary.com/$CLOUDINARY_CLOUD/raw/upload/my-girls/meta/$enc?_t=${System.currentTimeMillis()}")
            ?: return@withContext emptyList()

        runCatching {
            val root = JSONObject(raw)
            val data = root.optJSONObject("data") ?: root.optJSONObject("value") ?: root
            val seen = linkedSetOf<String>()
            buildList {
                fun addSlot(label: String, key: String) {
                    val u = data.optString(key).trim()
                    if (u.startsWith("http") && seen.add(u)) {
                        add(SavedAvatarShortcut(label, u))
                    }
                }
                addSlot("Main", "avatarPhotoUri")
                addSlot("Normal", "normalAvatarUri")
                addSlot("Prasana", "presanaAvatarUri")
            }
        }.getOrDefault(emptyList())
    }

    suspend fun listImages(folder: String): List<CloudPhotoItem> = withContext(Dispatchers.IO) {
        val enc = URLEncoder.encode(folder, "UTF-8")
        val seen = linkedSetOf<String>()
        val result = mutableListOf<CloudPhotoItem>()

        fun addItem(url: String, publicId: String, resourceType: String = "image") {
            if (!isDisplayableImage(url, publicId, resourceType)) return
            if (seen.add(url)) {
                result.add(
                    CloudPhotoItem(
                        url = url,
                        thumbnailUrl = toThumbUrl(url, 300),
                        publicId = publicId
                    )
                )
            }
        }

        val apiResp = httpGet("$API_BASE/api/cloudinary/list?folder=$enc")
        if (!apiResp.isNullOrBlank()) {
            runCatching {
                val arr = if (apiResp.trim().startsWith("[")) {
                    JSONArray(apiResp)
                } else {
                    val obj = JSONObject(apiResp)
                    obj.optJSONArray("images")
                        ?: obj.optJSONArray("resources")
                        ?: obj.optJSONArray("items")
                }
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val url = o.optString("secure_url").ifBlank { o.optString("url") }.trim()
                        val pid = o.optString("public_id").trim()
                        val rtype = o.optString("resource_type").ifBlank { "image" }
                        addItem(url, pid, rtype)
                    }
                }
            }
        }

        if (result.isEmpty()) {
            val tag = folderToTag(folder)
            val tagResp = httpGet("https://res.cloudinary.com/$CLOUDINARY_CLOUD/image/list/$tag.json?_t=${System.currentTimeMillis()}")
            if (!tagResp.isNullOrBlank()) {
                runCatching {
                    val arr = JSONObject(tagResp).optJSONArray("resources")
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val o = arr.optJSONObject(i) ?: continue
                            val pid = o.optString("public_id").trim()
                            val fmt = o.optString("format").ifBlank { "jpg" }
                            if (pid.isNotEmpty()) {
                                addItem(
                                    "https://res.cloudinary.com/$CLOUDINARY_CLOUD/image/upload/$pid.$fmt",
                                    pid,
                                    "image"
                                )
                            }
                        }
                    }
                }
            }
        }

        result
    }

    suspend fun downloadImageToCache(context: Context, imageUrl: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(imageUrl).get().build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) {
                    throw IOException("Cloudinary download failed (HTTP ${res.code})")
                }
                val bytes = res.body?.bytes() ?: throw IOException("Empty Cloudinary image")
                if (bytes.isEmpty()) throw IOException("Empty Cloudinary image")
                val dir = File(context.cacheDir, "cloud_refs").apply { mkdirs() }
                // Clean old cached refs beyond latest 8
                dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(8)?.forEach {
                    runCatching { it.delete() }
                }
                val out = File(dir, "cloud_ref_${System.currentTimeMillis()}.jpg")
                out.writeBytes(bytes)
                out
            }
        }
    }

    suspend fun fetchSavedPrompts(): Result<List<SavedPromptCombo>> = withContext(Dispatchers.IO) {
        runCatching {
            val apiRaw = httpGet("$API_BASE/api/cloudinary/meta?key=$SAVED_PROMPTS_META_KEY")
            val cdnRaw = if (apiRaw.isNullOrBlank()) {
                httpGet("https://res.cloudinary.com/$CLOUDINARY_CLOUD/raw/upload/my-girls/meta/$SAVED_PROMPTS_META_KEY?_t=${System.currentTimeMillis()}")
            } else null

            val raw = apiRaw ?: cdnRaw ?: throw IOException("Could not reach Cloudinary prompt store")
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || trimmed == "null") return@runCatching emptyList()

            val arr: JSONArray? = when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                trimmed.startsWith("{") -> {
                    val obj = JSONObject(trimmed)
                    if (obj.isNull("data") && !obj.has("value")) return@runCatching emptyList()
                    obj.optJSONArray("data") ?: obj.optJSONArray("value")
                }
                else -> null
            }
            if (arr == null) emptyList() else SavedComboStore.parseJsonArray(arr.toString())
        }
    }

    suspend fun pushSavedPrompts(list: List<SavedPromptCombo>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bodyJson = JSONObject()
                .put("key", SAVED_PROMPTS_META_KEY)
                .put("data", SavedComboStore.toJsonArray(list))
                .toString()
            val req = Request.Builder()
                .url("$API_BASE/api/cloudinary/meta")
                .post(bodyJson.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val respText = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    val msg = runCatching { JSONObject(respText).optString("error") }.getOrNull()
                        ?.takeIf { it.isNotBlank() } ?: "HTTP ${res.code}"
                    throw IOException("Cloudinary sync failed: $msg")
                }
                val ok = runCatching { JSONObject(respText).optBoolean("ok", true) }.getOrDefault(true)
                if (!ok) throw IOException("Cloudinary sync returned failure")
            }
        }
    }
}
