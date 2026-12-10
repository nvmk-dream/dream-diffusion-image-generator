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
    val multiSelect: Boolean,
    val priorityOrder: Int = 215,
    val categoryId: String = "cat_e"
)

data class PriorityTierOption(
    val label: String,
    val priorityOrder: Int,
    val hint: String
)

data class UserSubgroupDef(
    val id: String,
    val sectionId: String,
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
    private const val KEY_USER_SUBGROUPS = "user_subgroups_json"
    private const val KEY_SECTION_TITLES = "section_title_overrides_json"
    private const val KEY_GROUP_TITLES = "group_title_overrides_json"
    private const val KEY_HIDDEN_GROUPS = "hidden_group_ids_json"
    private const val THUMBS_DIR = "custom_chip_thumbs"
    private const val MAX_DIM_PX = 360

    val PRIORITY_TIERS: List<PriorityTierOption> = listOf(
        PriorityTierOption("Quality & Lens", 25, "Image quality, realism & lens"),
        PriorityTierOption("Framing", 55, "Shot distance & angle"),
        PriorityTierOption("Subject", 95, "Region, age, height & body"),
        PriorityTierOption("Face & Hair", 155, "Face, eyes, lips & hair"),
        PriorityTierOption("Body & Lower", 215, "Bust, glutes, shoulders & lower"),
        PriorityTierOption("Dress & Pose", 285, "Dress, jewelry, makeup & pose"),
        PriorityTierOption("Scene & Finish", 335, "Location, lighting, film & finish")
    )

    fun tierLabelFor(priorityOrder: Int): String {
        return PRIORITY_TIERS.minByOrNull { kotlin.math.abs(it.priorityOrder - priorityOrder) }?.label ?: "Body"
    }

    fun inferCategoryFromPriority(priorityOrder: Int): String = when {
        priorityOrder <= 65 || priorityOrder >= 328 -> "cat_a"
        priorityOrder in 315..327 -> "cat_b"
        priorityOrder in 66..115 -> "cat_c"
        priorityOrder in 116..185 || priorityOrder in 245..265 -> "cat_d"
        priorityOrder in 186..244 -> "cat_e"
        else -> "cat_f"
    }

    fun toUserChipSection(def: UserSectionDef): PromptChipSection {
        val grpId = "ugrp_${def.id}"
        return PromptChipSection(
            id = def.id,
            code = "+",
            title = def.title,
            priorityOrder = def.priorityOrder,
            categoryId = def.categoryId.ifBlank { inferCategoryFromPriority(def.priorityOrder) },
            categoryOrder = 900,
            groups = listOf(
                PromptChipGroup(
                    id = grpId,
                    title = def.title,
                    subtitle = if (def.isPillMode) {
                        "${def.title} · Tap Add New Tags or Fill Size Tags"
                    } else {
                        "${def.title} · Long-press any card to add photo"
                    },
                    options = emptyList(),
                    thumbnailAspectRatio = 0.85f,
                    multiSelect = def.multiSelect,
                    isPillMode = def.isPillMode
                )
            )
        )
    }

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
        val parsed = try {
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
                                multiSelect = o.optBoolean("multiSelect", false),
                                priorityOrder = o.optInt("priorityOrder", 215),
                                categoryId = o.optString("categoryId").trim().ifEmpty {
                                    inferCategoryFromPriority(o.optInt("priorityOrder", 215))
                                }
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
        val legacyPussy = parsed.filter { it.title.trim().equals("pussy", ignoreCase = true) }
        if (legacyPussy.isEmpty()) return parsed

        val thumbs = getAllCustomThumbPaths(context)
        val builtInPussyTags = PromptChipCatalogExtra.pussyGroups
            .flatMap { it.options }
            .map { it.promptTag.lowercase() }
            .toSet()
        val groupMap = loadAllGroupOptions(context).toMutableMap()
        val existingBuiltInExtra = groupMap["pussy_style"].orEmpty().toMutableList()
        val seenIds = existingBuiltInExtra.map { it.id }.toMutableSet()
        val seenTags = (builtInPussyTags + existingBuiltInExtra.map { it.promptTag.lowercase() }).toMutableSet()

        legacyPussy.forEach { legacy ->
            val oldGrpId = "ugrp_${legacy.id}"
            groupMap.remove(oldGrpId).orEmpty().forEach { opt ->
                val hasThumb = thumbs.containsKey(safeKey(opt.id))
                val tagLower = opt.promptTag.lowercase()
                if (opt.id !in seenIds && (hasThumb || tagLower !in seenTags)) {
                    existingBuiltInExtra.add(opt)
                    seenIds.add(opt.id)
                    seenTags.add(tagLower)
                }
            }
        }
        if (existingBuiltInExtra.isNotEmpty()) {
            groupMap["pussy_style"] = existingBuiltInExtra
        }
        saveAllGroupOptions(context, groupMap)

        val legacyIds = legacyPussy.map { it.id }.toSet()
        val subs = loadUserSubgroups(context)
        if (subs.any { it.sectionId in legacyIds }) {
            saveUserSubgroups(
                context,
                subs.map { if (it.sectionId in legacyIds) it.copy(sectionId = "sec_pussy") else it }
            )
        }
        val cleaned = parsed.filterNot { it.id in legacyIds }
        saveUserSections(context, cleaned)
        return cleaned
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
                    .put("priorityOrder", s.priorityOrder)
                    .put("categoryId", s.categoryId)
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
        multiSelect: Boolean,
        priorityOrder: Int = 215,
        categoryId: String = inferCategoryFromPriority(priorityOrder)
    ): Pair<UserSectionDef, List<UserSectionDef>> {
        val clean = title.trim()
        val id = "usec_${System.currentTimeMillis()}"
        val def = UserSectionDef(
            id = id,
            title = clean,
            isPillMode = isPillMode,
            multiSelect = multiSelect,
            priorityOrder = priorityOrder,
            categoryId = categoryId
        )
        val updated = loadUserSections(context) + def
        saveUserSections(context, updated)
        return def to updated
    }

    fun updateUserSectionPriority(
        context: Context,
        sectionId: String,
        priorityOrder: Int
    ): List<UserSectionDef> {
        val updated = loadUserSections(context).map {
            if (it.id == sectionId) it.copy(priorityOrder = priorityOrder) else it
        }
        saveUserSections(context, updated)
        return updated
    }

    fun updateUserSectionCategory(
        context: Context,
        sectionId: String,
        categoryId: String
    ): List<UserSectionDef> {
        val updated = loadUserSections(context).map {
            if (it.id == sectionId) it.copy(categoryId = categoryId) else it
        }
        saveUserSections(context, updated)
        return updated
    }

    // --- Section & Subgroup Rename Overrides (works for BOTH built-in & user groups) ---
    fun loadSectionTitleOverrides(context: Context): Map<String, String> =
        loadStringMap(context, KEY_SECTION_TITLES)

    fun renameSection(context: Context, sectionId: String, newTitle: String): Pair<List<UserSectionDef>, Map<String, String>> {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return loadUserSections(context) to loadSectionTitleOverrides(context)
        val userList = loadUserSections(context)
        if (userList.any { it.id == sectionId }) {
            val updatedUsers = userList.map { if (it.id == sectionId) it.copy(title = clean) else it }
            saveUserSections(context, updatedUsers)
            return updatedUsers to loadSectionTitleOverrides(context)
        }
        val map = loadStringMap(context, KEY_SECTION_TITLES).toMutableMap()
        map[sectionId] = clean
        saveStringMap(context, KEY_SECTION_TITLES, map)
        return userList to map
    }

    fun loadGroupTitleOverrides(context: Context): Map<String, String> =
        loadStringMap(context, KEY_GROUP_TITLES)

    fun renameGroup(
        context: Context,
        groupId: String,
        newTitle: String
    ): Triple<List<UserSectionDef>, List<UserSubgroupDef>, Map<String, String>> {
        val clean = newTitle.trim()
        if (clean.isEmpty()) {
            return Triple(loadUserSections(context), loadUserSubgroups(context), loadGroupTitleOverrides(context))
        }
        val subs = loadUserSubgroups(context)
        if (subs.any { it.id == groupId }) {
            val updatedSubs = subs.map { if (it.id == groupId) it.copy(title = clean) else it }
            saveUserSubgroups(context, updatedSubs)
            return Triple(loadUserSections(context), updatedSubs, loadGroupTitleOverrides(context))
        }
        val map = loadStringMap(context, KEY_GROUP_TITLES).toMutableMap()
        map[groupId] = clean
        saveStringMap(context, KEY_GROUP_TITLES, map)
        return Triple(loadUserSections(context), subs, map)
    }

    // --- Hide / Restore Built-in Subgroups ---
    fun loadHiddenGroupIds(context: Context): Set<String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HIDDEN_GROUPS, null) ?: return emptySet()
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

    private fun saveHiddenGroupIds(context: Context, ids: Set<String>) {
        val arr = JSONArray()
        ids.forEach { arr.put(it) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HIDDEN_GROUPS, arr.toString())
            .apply()
    }

    fun hideGroup(context: Context, groupId: String): Set<String> {
        val updated = loadHiddenGroupIds(context) + groupId
        saveHiddenGroupIds(context, updated)
        return updated
    }

    fun restoreGroups(context: Context, groupIds: Collection<String>): Set<String> {
        val updated = loadHiddenGroupIds(context) - groupIds.toSet()
        saveHiddenGroupIds(context, updated)
        return updated
    }

    // --- Custom Subgroups inside ANY Section (built-in or user) ---
    fun loadUserSubgroups(context: Context): List<UserSubgroupDef> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USER_SUBGROUPS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val id = o.optString("id").trim()
                    val secId = o.optString("sectionId").trim()
                    val title = o.optString("title").trim()
                    if (id.isNotEmpty() && secId.isNotEmpty() && title.isNotEmpty()) {
                        add(
                            UserSubgroupDef(
                                id = id,
                                sectionId = secId,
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

    private fun saveUserSubgroups(context: Context, list: List<UserSubgroupDef>) {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(
                JSONObject()
                    .put("id", s.id)
                    .put("sectionId", s.sectionId)
                    .put("title", s.title)
                    .put("isPillMode", s.isPillMode)
                    .put("multiSelect", s.multiSelect)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_SUBGROUPS, arr.toString())
            .apply()
    }

    fun addUserSubgroup(
        context: Context,
        sectionId: String,
        title: String,
        isPillMode: Boolean,
        multiSelect: Boolean
    ): Pair<UserSubgroupDef, List<UserSubgroupDef>> {
        val clean = title.trim()
        val id = "usub_${System.currentTimeMillis()}"
        val def = UserSubgroupDef(
            id = id,
            sectionId = sectionId,
            title = clean,
            isPillMode = isPillMode,
            multiSelect = multiSelect
        )
        val updated = loadUserSubgroups(context) + def
        saveUserSubgroups(context, updated)
        return def to updated
    }

    fun deleteUserSubgroup(
        context: Context,
        subgroupId: String
    ): Pair<List<UserSubgroupDef>, Map<String, List<PromptChipOption>>> {
        val currentMap = loadAllGroupOptions(context).toMutableMap()
        currentMap[subgroupId].orEmpty().forEach { opt -> removeCustomThumb(context, opt.id) }
        currentMap.remove(subgroupId)
        saveAllGroupOptions(context, currentMap)
        val overrides = loadStringMap(context, KEY_GROUP_TITLES).toMutableMap()
        if (overrides.remove(subgroupId) != null) {
            saveStringMap(context, KEY_GROUP_TITLES, overrides)
        }
        val updatedSubs = loadUserSubgroups(context).filterNot { it.id == subgroupId }
        saveUserSubgroups(context, updatedSubs)
        return updatedSubs to currentMap
    }

    fun toUserSubgroup(def: UserSubgroupDef): PromptChipGroup {
        return PromptChipGroup(
            id = def.id,
            title = def.title,
            subtitle = if (def.isPillMode) {
                "${def.title} · Tap Add New Tags or Shape & Size Tags"
            } else {
                "${def.title} · Long-press any card to add photo"
            },
            options = emptyList(),
            thumbnailAspectRatio = 0.85f,
            multiSelect = def.multiSelect,
            isPillMode = def.isPillMode
        )
    }

    /**
     * Single source of truth combining built-in + user sections + custom subgroups + title overrides,
     * sorted by Smart Prompt Priority Order.
     */
    fun buildAllOrderedSections(context: Context): List<PromptChipSection> {
        val userSections = loadUserSections(context).map { toUserChipSection(it) }
        val userSubgroups = loadUserSubgroups(context).groupBy { it.sectionId }
        val secTitles = loadSectionTitleOverrides(context)
        val grpTitles = loadGroupTitleOverrides(context)
        val hiddenGroups = loadHiddenGroupIds(context)

        return (PromptChipCatalog.sections + userSections)
            .map { sec ->
                val customSubs = userSubgroups[sec.id].orEmpty().map { toUserSubgroup(it) }
                val visibleBaseGroups = sec.groups.filterNot { it.id in hiddenGroups }
                val combinedGroups = (visibleBaseGroups + customSubs)
                    .ifEmpty { listOf(sec.groups.first()) }
                    .map { g ->
                        val gTitle = grpTitles[g.id]
                        if (!gTitle.isNullOrBlank()) g.copy(title = gTitle) else g
                    }
                val sTitle = secTitles[sec.id]
                sec.copy(
                    title = if (!sTitle.isNullOrBlank()) sTitle else sec.title,
                    groups = combinedGroups
                )
            }
            .sortedBy { it.priorityOrder }
    }

    /**
     * Honest, anatomically accurate Shape + Size presets (glutes/butts, lower anatomy, or general).
     * When [replaceOldAuto] is true, upgrades old auto-generated `_sz_` presets while keeping
     * user's manually-typed tags intact.
     */
    fun addSizePresetToGroup(
        context: Context,
        groupId: String,
        groupTitle: String,
        replaceOldAuto: Boolean = true
    ): Map<String, List<PromptChipOption>> {
        val topic = groupTitle.replace(Regex("^[+\\s.]+"), "").trim().ifEmpty { "proportion" }
        val lowerTopic = topic.lowercase()
        val isLowerIntimate = listOf("pussy", "yoni", "vulva", "intimate", "groin", "bikini", "labia", "mound")
            .any { it in lowerTopic }
        val isGlutes = listOf("butt", "glute", "hip", "booty", "ass", "bum")
            .any { it in lowerTopic }

        val presets: List<Triple<String, String, String>> = when {
            isLowerIntimate -> listOf(
                Triple("Size: Petite / Flat", "petite flat slim vulva contour, narrow smooth pelvic crease", "மிகச் சிறிய / தட்டையான அமைப்பு"),
                Triple("Size: Small Compact", "small compact neat lower contour, slender close line", "சிறிய நேர்த்தியான அமைப்பு"),
                Triple("Size: Medium Natural", "average natural proportional feminine lower contour", "சாதாரண நடுத்தர அளவு"),
                Triple("Size: Puffy / Raised", "soft raised puffy fleshy mons pubis mound, plump rounded lower contour", "மேடான / பருமனான Puffy வடிவம்"),
                Triple("Size: Full & Plump", "full plump thick rounded lower contour, soft fleshy pelvic fullness", "நிறைவான / சதைப்பற்றுள்ள பெரிய வடிவம்"),
                Triple("Size: Wide & Heavy", "extra full wide heavy plush pelvic build, thick soft lower curves", "மிகவும் அகன்ற / கனமான அமைப்பு"),
                Triple("Shape: Neat Innie", "clean tucked-in innie vulva contour, smooth closed minimal slit", "உள்ளடங்கிய நேர்த்தியான Innie வடிவம்"),
                Triple("Shape: Delicate Fold", "natural soft outie contour with delicate visible inner folds, realistic", "இயல்பான வெளிப்புற மடிப்பு வடிவம்"),
                Triple("Trim: Smooth Bare", "completely smooth hairless clean-shaven lower skin", "முடி இல்லாத சுத்தமான Smooth"),
                Triple("Trim: Light / Strip", "neat light trim or thin vertical landing strip pubic hair", "மெல்லிய Trim / நேர்கோடு வடிவம்"),
                Triple("Trim: Natural Triangle", "neat medium natural triangle pubic hair", "இயல்பான முக்கோண வடிவம்"),
                Triple("Trim: Full Natural", "full untouched natural dense pubic hair", "முழு இயல்பான அடர்த்தியான முடி")
            )
            isGlutes -> listOf(
                Triple("Size: Flat / Petite", "small flat slim buttocks, minimal curve, narrow tight hips", "மிகச் சிறிய / தட்டையான அமைப்பு"),
                Triple("Size: Small & Pert", "small pert lifted firm glutes, compact tight hips", "சிறிய உயர்ந்த / இறுக்கமான அளவு"),
                Triple("Size: Average Balanced", "average medium proportional round buttocks, balanced natural hips", "சாதாரண நடுத்தர அளவு"),
                Triple("Size: Full & Round", "full round protruding bubble butt, curvy hourglass waist and hips", "நிறைவான உருண்டையான Bubble வடிவம்"),
                Triple("Size: Thick & Heavy", "thick heavy wide fleshy glutes, wide curvy hips, thick upper thighs", "தடித்த / சதைப்பற்றுள்ள பெரிய அளவு"),
                Triple("Size: Extra Wide Huge", "huge very thick voluminous glutes, extra wide plush hips", "மிகப் பெரிய / அகலமான அமைப்பு"),
                Triple("Shape: Square (H)", "square athletic H-shape glutes and straight hip silhouette", "சதுர வடிவம் (H-Shape)"),
                Triple("Shape: Pear (Wide Low)", "pear shaped bottom-heavy low wide hips and lower glutes", "பேரிக்காய் வடிவம் (கீழ் அகலம்)"),
                Triple("Shape: Heart (A-Curve)", "heart shaped A-curve glutes, slim upper waist with full lower curve", "இதய வடிவம் (A-Curve)"),
                Triple("Shape: V-Narrow", "V-shaped narrow lower glutes with slim athletic taper", "V-வடிவம் (குறுகிய கீழ் அமைப்பு)"),
                Triple("Shape: Teardrop Soft", "soft natural teardrop glute contour, gentle downward fullness", "மென்மையான Teardrop வடிவம்"),
                Triple("Shape: High Lifted", "high lifted toned sculpted glutes with crisp under-curve", "உயர்ந்த இறுக்கமான வடிவம்")
            )
            else -> listOf(
                Triple("Size: XS / Slim", "extra small slim delicate $lowerTopic", "மிக சிறிய / மெல்லிய அளவு"),
                Triple("Size: Small / Petite", "small petite $lowerTopic", "சிறிய அளவு"),
                Triple("Size: Average / Med", "average medium balanced $lowerTopic", "நடுத்தர அளவு"),
                Triple("Size: Full / Thick", "full thick rounded $lowerTopic", "நிறைவான / தடித்த அளவு"),
                Triple("Size: Plump / Heavy", "plump heavy generous $lowerTopic", "பருமனான அளவு"),
                Triple("Size: Extra Full", "extra full wide prominent $lowerTopic", "மிகவும் பெரிய / அகன்ற அளவு")
            )
        }

        val current = loadAllGroupOptions(context).toMutableMap()
        val rawExisting = current[groupId].orEmpty()
        val thumbs = getAllCustomThumbPaths(context)
        val keptManual = if (replaceOldAuto) {
            rawExisting.filter { opt -> ("_sz_" !in opt.id) || thumbs.containsKey(safeKey(opt.id)) }.toMutableList()
        } else {
            rawExisting.toMutableList()
        }
        val existingLabels = keptManual.map { it.label.lowercase() }.toMutableSet()
        val baseTs = System.currentTimeMillis()
        presets.forEachIndexed { idx, (lbl, tag, inf) ->
            if (lbl.lowercase() !in existingLabels) {
                val id = "usr_${safeKey(groupId)}_sz_${baseTs}_$idx"
                keptManual.add(PromptChipOption(id = id, label = lbl, promptTag = tag, info = inf))
                existingLabels.add(lbl.lowercase())
            }
        }
        current[groupId] = keptManual
        saveAllGroupOptions(context, current)
        return current
    }

    fun deleteUserSection(context: Context, sectionId: String): Pair<List<UserSectionDef>, Map<String, List<PromptChipOption>>> {
        val groupId = "ugrp_$sectionId"
        val currentMap = loadAllGroupOptions(context).toMutableMap()
        currentMap[groupId].orEmpty().forEach { opt -> removeCustomThumb(context, opt.id) }
        currentMap.remove(groupId)
        val subs = loadUserSubgroups(context)
        val remainingSubs = subs.filter { it.sectionId != sectionId }
        subs.filter { it.sectionId == sectionId }.forEach { sub ->
            currentMap[sub.id].orEmpty().forEach { opt -> removeCustomThumb(context, opt.id) }
            currentMap.remove(sub.id)
        }
        saveUserSubgroups(context, remainingSubs)
        saveAllGroupOptions(context, currentMap)
        val updatedSections = loadUserSections(context).filterNot { it.id == sectionId }
        saveUserSections(context, updatedSections)
        return updatedSections to currentMap
    }

    private fun loadStringMap(context: Context, key: String): Map<String, String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(key, null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            val out = mutableMapOf<String, String>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = root.optString(k).trim()
                if (k.isNotBlank() && v.isNotEmpty()) out[k] = v
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveStringMap(context: Context, key: String, map: Map<String, String>) {
        val root = JSONObject()
        map.forEach { (k, v) -> if (v.isNotBlank()) root.put(k, v.trim()) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(key, root.toString())
            .apply()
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
