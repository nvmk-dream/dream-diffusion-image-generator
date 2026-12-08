package com.dreamdiffusion.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

/**
 * Local device-only store for:
 * 1. Custom thumbnail overrides assigned by long-pressing any visual picker card.
 * 2. User-created custom prompt chips ("O. Custom" tab).
 *
 * Uses app-private filesDir so picked images stay available offline with zero storage permissions.
 */
object CustomChipStore {
    private const val PREFS_NAME = "dream_custom_chips_v1"
    private const val KEY_CUSTOM_OPTIONS = "custom_options_json"
    private const val THUMBS_DIR = "custom_chip_thumbs"
    private const val MAX_DIM_PX = 360

    private fun thumbsDir(context: Context): File {
        val dir = File(context.filesDir, THUMBS_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun safeKey(optionId: String): String {
        return optionId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
    }

    fun getCustomThumbFile(context: Context, optionId: String): File? {
        val file = File(thumbsDir(context), "${safeKey(optionId)}.jpg")
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun getAllCustomThumbPaths(context: Context): Map<String, String> {
        val dir = thumbsDir(context)
        val files = dir.listFiles() ?: return emptyMap()
        return files
            .filter { it.isFile && it.extension.equals("jpg", ignoreCase = true) && it.length() > 0L }
            .associate { it.nameWithoutExtension to it.absolutePath }
    }

    fun saveCustomThumbFromUri(context: Context, optionId: String, uri: Uri): String? {
        return try {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            var sample = 1
            val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxSide / sample > MAX_DIM_PX * 2) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                ?: return null

            val scaled = if (decoded.width > MAX_DIM_PX || decoded.height > MAX_DIM_PX) {
                val ratio = MAX_DIM_PX.toFloat() / maxOf(decoded.width, decoded.height).toFloat()
                val w = (decoded.width * ratio).toInt().coerceAtLeast(1)
                val h = (decoded.height * ratio).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, w, h, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val dst = File(thumbsDir(context), "${safeKey(optionId)}.jpg")
            FileOutputStream(dst).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 86, out)
            }
            scaled.recycle()
            dst.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun removeCustomThumb(context: Context, optionId: String) {
        File(thumbsDir(context), "${safeKey(optionId)}.jpg").delete()
    }

    fun loadCustomOptions(context: Context): List<PromptChipOption> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CUSTOM_OPTIONS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.optString("id").trim()
                    val label = obj.optString("label").trim()
                    val tag = obj.optString("tag").trim()
                    if (id.isNotEmpty() && label.isNotEmpty() && tag.isNotEmpty()) {
                        add(PromptChipOption(id = id, label = label, promptTag = tag, drawableRes = null))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCustomOptions(context: Context, list: List<PromptChipOption>) {
        val arr = JSONArray()
        list.forEach { opt ->
            arr.put(
                JSONObject()
                    .put("id", opt.id)
                    .put("label", opt.label)
                    .put("tag", opt.promptTag)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_OPTIONS, arr.toString())
            .apply()
    }

    fun addCustomOption(context: Context, label: String, promptTag: String): List<PromptChipOption> {
        val cleanLabel = label.trim()
        val cleanTag = promptTag.trim().ifEmpty { cleanLabel }
        val existing = loadCustomOptions(context)
        val id = "custom_${System.currentTimeMillis()}"
        val updated = existing + PromptChipOption(id = id, label = cleanLabel, promptTag = cleanTag, drawableRes = null)
        saveCustomOptions(context, updated)
        return updated
    }

    fun deleteCustomOption(context: Context, optionId: String): List<PromptChipOption> {
        removeCustomThumb(context, optionId)
        val updated = loadCustomOptions(context).filterNot { it.id == optionId }
        saveCustomOptions(context, updated)
        return updated
    }
}
