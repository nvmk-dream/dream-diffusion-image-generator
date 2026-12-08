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
 * 2. Standalone user-created custom prompt chips ("★ Custom" tab).
 * 3. Per-group user-added tags ("Add New Tags" inside ANY built-in section/group).
 * 4. Hidden built-in tag IDs ("Remove Tags" inside ANY group, with one-tap Restore).
 *
 * Uses app-private filesDir so picked images stay available offline with zero storage permissions.
 */
data class UserSectionDef(
    val id: String,
    val title: String,
    val isPillMode: Boolean,
    val multiSelect: Boolean
)

object CustomChipStore {
    private const val PREFS_NAME = "dream_custom_chips_v1"
    private const val KEY_CUSTOM_OPTIONS = "custom_options_json"
    private const val KEY_GROUP_OPTIONS = "group_options_json"
    private const val KEY_HIDDEN_IDS = "hidden_option_ids_json"
    private const val KEY_USER_SECTIONS = "user_sections_json"
    private const val THUMBS_DIR = "custom_chip_thumbs"
    private const val MAX_DIM_PX = 360

    private fun thumbsDir(context: Context): File {
        val dir = File(context.filesDir, THUMBS_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun safeKey(optionId: String): String {
        return optionId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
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

    // --- Standalone ★ Custom tab ---
    fun loadCustomOptions(context: Context): List<PromptChipOption> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CUSTOM_OPTIONS, null) ?: return emptyList()
        return parseOptionArray(raw)
    }

    private fun saveCustomOptions(context: Context, list: List<PromptChipOption>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_OPTIONS, encodeOptionArray(list).toString())
            .apply()
    }

    fun addCustomOption(context: Context, label: String, promptTag: String, info: String? = null): List<PromptChipOption> {
        val cleanLabel = label.trim()
        val cleanTag = promptTag.trim().ifEmpty { cleanLabel }
        val cleanInfo = info?.trim()?.takeIf { it.isNotEmpty() }
        val existing = loadCustomOptions(context)
        val id = "custom_${System.currentTimeMillis()}"
        val updated = existing + PromptChipOption(id = id, label = cleanLabel, promptTag = cleanTag, info = cleanInfo)
        saveCustomOptions(context, updated)
        return updated
    }

    fun deleteCustomOption(context: Context, optionId: String): List<PromptChipOption> {
        removeCustomThumb(context, optionId)
        val updated = loadCustomOptions(context).filterNot { it.id == optionId }
        saveCustomOptions(context, updated)
        return updated
    }

    // --- Per-group "Add New Tags" (inside ANY built-in group) ---
    fun loadAllGroupOptions(context: Context): Map<String, List<PromptChipOption>> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_GROUP_OPTIONS, null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, List<PromptChipOption>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val gId = keys.next()
                val arr = root.optJSONArray(gId) ?: continue
                result[gId] = parseOptionArray(arr.toString())
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveAllGroupOptions(context: Context, map: Map<String, List<PromptChipOption>>) {
        val root = JSONObject()
        map.forEach { (gId, list) ->
            if (list.isNotEmpty()) {
                root.put(gId, encodeOptionArray(list))
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GROUP_OPTIONS, root.toString())
            .apply()
    }

    fun addGroupOption(
        context: Context,
        groupId: String,
        label: String,
        promptTag: String,
        info: String? = null
    ): Map<String, List<PromptChipOption>> {
        val cleanLabel = label.trim()
        val cleanTag = promptTag.trim().ifEmpty { cleanLabel }
        val cleanInfo = info?.trim()?.takeIf { it.isNotEmpty() }
        val current = loadAllGroupOptions(context).toMutableMap()
        val list = current[groupId].orEmpty()
        val id = "usr_${safeKey(groupId)}_${System.currentTimeMillis()}"
        current[groupId] = list + PromptChipOption(id = id, label = cleanLabel, promptTag = cleanTag, info = cleanInfo)
        saveAllGroupOptions(context, current)
        return current
    }

    fun deleteGroupOption(context: Context, groupId: String, optionId: String): Map<String, List<PromptChipOption>> {
        removeCustomThumb(context, optionId)
        val current = loadAllGroupOptions(context).toMutableMap()
        val updated = current[groupId].orEmpty().filterNot { it.id == optionId }
        if (updated.isEmpty()) current.remove(groupId) else current[groupId] = updated
        saveAllGroupOptions(context, current)
        return current
    }

    // --- Per-group "Remove Tags" (hide/restore built-in tags) ---
    fun loadHiddenIds(context: Context): Set<String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HIDDEN_IDS, null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun saveHiddenIds(context: Context, ids: Set<String>) {
        val arr = JSONArray()
        ids.forEach { arr.put(it) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HIDDEN_IDS, arr.toString())
            .apply()
    }

    fun hideOption(context: Context, optionId: String): Set<String> {
        val updated = loadHiddenIds(context) + optionId
        saveHiddenIds(context, updated)
        return updated
    }

    fun restoreOptions(context: Context, optionIds: Collection<String>): Set<String> {
        val updated = loadHiddenIds(context) - optionIds.toSet()
        saveHiddenIds(context, updated)
        return updated
    }

    // --- User-created top-level Sections / Groups ("+ Group" button) ---
    fun loadUserSections(context: Context): List<UserSectionDef> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USER_SECTIONS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val id = o.optString("id").trim()
                    val title = o.optString("title").trim()
                    if (id.isNotEmpty() && title.isNotEmpty()) {
                        add(
                            UserSectionDef(
                                id = id,
                                title = title,
                                isPillMode = o.optBoolean("isPillMode", false),
                                multiSelect = o.optBoolean("multiSelect", false)
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveUserSections(context: Context, list: List<UserSectionDef>) {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(
                JSONObject()
                    .put("id", s.id)
                    .put("title", s.title)
                    .put("isPillMode", s.isPillMode)
                    .put("multiSelect", s.multiSelect)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_SECTIONS, arr.toString())
            .apply()
    }

    fun addUserSection(
        context: Context,
        title: String,
        isPillMode: Boolean,
        multiSelect: Boolean
    ): Pair<UserSectionDef, List<UserSectionDef>> {
        val clean = title.trim()
        val id = "usec_${System.currentTimeMillis()}"
        val def = UserSectionDef(id = id, title = clean, isPillMode = isPillMode, multiSelect = multiSelect)
        val updated = loadUserSections(context) + def
        saveUserSections(context, updated)
        return def to updated
    }

    fun deleteUserSection(context: Context, sectionId: String): Pair<List<UserSectionDef>, Map<String, List<PromptChipOption>>> {
        val groupId = "ugrp_$sectionId"
        val currentMap = loadAllGroupOptions(context).toMutableMap()
        currentMap[groupId].orEmpty().forEach { opt -> removeCustomThumb(context, opt.id) }
        currentMap.remove(groupId)
        saveAllGroupOptions(context, currentMap)
        val updatedSections = loadUserSections(context).filterNot { it.id == sectionId }
        saveUserSections(context, updatedSections)
        return updatedSections to currentMap
    }

    private fun parseOptionArray(raw: String): List<PromptChipOption> {
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.optString("id").trim()
                    val label = obj.optString("label").trim()
                    val tag = obj.optString("tag").trim()
                    val info = obj.optString("info").trim().takeIf { it.isNotEmpty() }
                    if (id.isNotEmpty() && label.isNotEmpty() && tag.isNotEmpty()) {
                        add(PromptChipOption(id = id, label = label, promptTag = tag, info = info))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeOptionArray(list: List<PromptChipOption>): JSONArray {
        val arr = JSONArray()
        list.forEach { opt ->
            val obj = JSONObject()
                .put("id", opt.id)
                .put("label", opt.label)
                .put("tag", opt.promptTag)
            if (!opt.info.isNullOrBlank()) obj.put("info", opt.info)
            arr.put(obj)
        }
        return arr
    }
}
