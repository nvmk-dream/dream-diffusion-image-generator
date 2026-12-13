package com.dreamdiffusion.app.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class GalleryItem(
    val id: String,
    val filePath: String,
    val prompt: String,
    val modelName: String,
    val width: Int,
    val height: Int,
    val steps: Int,
    val cfgScale: Float,
    val seed: Long,
    val elapsedSeconds: Int,
    val createdAtMillis: Long,
    val isFavorite: Boolean = false,
    val isImg2Img: Boolean = false,
    val cloudinaryUrl: String? = null
) {
    fun formattedTimestamp(): String {
        val sdf = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())
        return sdf.format(Date(createdAtMillis))
    }

    fun formattedElapsed(): String {
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        return if (mins > 0) String.format("%d:%02d", mins, secs) else "${secs}s"
    }
}

class GalleryRepository(private val context: Context) {
    private val galleryDir: File = File(context.filesDir, "gallery").apply {
        if (!exists()) mkdirs()
    }
    private val indexFile: File = File(galleryDir, "gallery_index.json")

    @Synchronized
    fun loadAll(): List<GalleryItem> {
        if (!indexFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(indexFile.readText())
            val list = mutableListOf<GalleryItem>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val path = o.optString("filePath")
                if (path.isNotBlank() && File(path).exists()) {
                    list.add(
                        GalleryItem(
                            id = o.optString("id"),
                            filePath = path,
                            prompt = o.optString("prompt"),
                            modelName = o.optString("modelName"),
                            width = o.optInt("width", 512),
                            height = o.optInt("height", 512),
                            steps = o.optInt("steps", 4),
                            cfgScale = o.optDouble("cfgScale", 1.0).toFloat(),
                            seed = o.optLong("seed", -1L),
                            elapsedSeconds = o.optInt("elapsedSeconds", 0),
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                            isFavorite = o.optBoolean("isFavorite", false),
                            isImg2Img = o.optBoolean("isImg2Img", false),
                            cloudinaryUrl = o.optString("cloudinaryUrl").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
            list.sortedByDescending { it.createdAtMillis }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    @Synchronized
    fun saveGenerated(
        bitmap: Bitmap,
        prompt: String,
        modelName: String,
        steps: Int,
        cfgScale: Float,
        seed: Long,
        elapsedSeconds: Int,
        isImg2Img: Boolean
    ): GalleryItem {
        val id = UUID.randomUUID().toString().take(12)
        val ts = System.currentTimeMillis()
        val file = File(galleryDir, "dream_${ts}_$id.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val item = GalleryItem(
            id = id,
            filePath = file.absolutePath,
            prompt = prompt,
            modelName = modelName,
            width = bitmap.width,
            height = bitmap.height,
            steps = steps,
            cfgScale = cfgScale,
            seed = seed,
            elapsedSeconds = elapsedSeconds,
            createdAtMillis = ts,
            isFavorite = false,
            isImg2Img = isImg2Img
        )
        val current = loadAll().toMutableList()
        current.add(0, item)
        persist(current)
        return item
    }

    @Synchronized
    fun toggleFavorite(id: String): List<GalleryItem> {
        val updated = loadAll().map {
            if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
        }
        persist(updated)
        return updated
    }

    @Synchronized
    fun updateCloudinaryUrl(id: String, url: String): List<GalleryItem> {
        val updated = loadAll().map {
            if (it.id == id) it.copy(cloudinaryUrl = url) else it
        }
        persist(updated)
        return updated
    }

    @Synchronized
    fun delete(id: String): List<GalleryItem> {
        val current = loadAll()
        current.firstOrNull { it.id == id }?.let { File(it.filePath).delete() }
        val updated = current.filterNot { it.id == id }
        persist(updated)
        return updated
    }

    fun exportToPhoneGallery(item: GalleryItem): Boolean {
        val src = File(item.filePath)
        if (!src.exists()) return false
        return try {
            val fileName = "DreamDiffusion_${item.createdAtMillis}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/DreamDiffusion")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                src.inputStream().use { it.copyTo(out) }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun getShareUri(item: GalleryItem): Uri? {
        val f = File(item.filePath)
        if (!f.exists()) return null
        return FileProvider.getUriForFile(context, "${context.packageName}.ddfileprovider", f)
    }

    private fun persist(items: List<GalleryItem>) {
        val arr = JSONArray()
        items.forEach { it ->
            arr.put(
                JSONObject().apply {
                    put("id", it.id)
                    put("filePath", it.filePath)
                    put("prompt", it.prompt)
                    put("modelName", it.modelName)
                    put("width", it.width)
                    put("height", it.height)
                    put("steps", it.steps)
                    put("cfgScale", it.cfgScale.toDouble())
                    put("seed", it.seed)
                    put("elapsedSeconds", it.elapsedSeconds)
                    put("createdAtMillis", it.createdAtMillis)
                    put("isFavorite", it.isFavorite)
                    put("isImg2Img", it.isImg2Img)
                    put("cloudinaryUrl", it.cloudinaryUrl ?: "")
                }
            )
        }
        indexFile.writeText(arr.toString())
    }
}
