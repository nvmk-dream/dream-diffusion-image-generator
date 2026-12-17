package com.dreamdiffusion.app.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteOrder

data class TokenizeResult(
    val count: Int,
    val maxLength: Int = 500,
    val overflowOffset: Int = -1
)

data class CompressionResult(
    val compressed: String,
    val beforeTokens: Int,
    val afterTokens: Int,
    val savedTokens: Int
)

data class ImportedEmbedding(
    val fileName: String,
    val stem: String,
    val sizeBytes: Long,
    val vectorTokens: Int,
    val tensorDims: String
)

data class EmbeddingInspection(
    val isValid: Boolean,
    val stem: String = "",
    val vectorTokens: Int = 0,
    val tensorDims: String = "",
    val errorMessage: String = ""
)

sealed class ImportEmbeddingOutcome {
    data class Success(val embedding: ImportedEmbedding) : ImportEmbeddingOutcome()
    data class InvalidFormat(val warningMessage: String) : ImportEmbeddingOutcome()
}

data class SavedPromptCombo(
    val id: String,
    val name: String,
    val positivePrompt: String,
    val negativePrompt: String = "",
    val updatedAt: Long = 0L
)

object PromptCompressor {

    private val protectedPhrases = listOf(
        "depth of field", "out of focus", "work of art", "point of view",
        "close up", "close-up", "medium shot", "full body", "upper body",
        "three-point lighting", "golden hour", "soft studio lighting"
    )

    private val deduplicatableSubjectNouns = setOf(
        "woman", "girl", "female", "lady", "person", "human",
        "photo", "photography", "photograph", "image", "picture",
        "lighting", "light", "details", "detail", "detailed",
        "texture", "skin", "hair", "background", "body", "face"
    )

    private val redundantQualityTiers = listOf(
        listOf("masterpiece", "best quality", "high quality"),
        listOf("ultra detailed", "highly detailed", "fine details", "intricate details"),
        listOf("ultra high resolution", "high definition", "8k", "4k"),
        listOf("photorealistic", "ultra realistic", "hyperrealistic", "true-to-life")
    )

    private val fillerWordRegex = Regex("\\b(a|an|the|very|extremely|really|super|quite)\\b", RegexOption.IGNORE_CASE)

    private val negArtCluster = setOf(
        "painting", "oil painting", "digital art", "illustration", "3d render",
        "cgi", "semi-realistic", "anime", "cartoon", "sketch", "drawing", "2d", "3d"
    )
    private val negSkinCluster = setOf(
        "airbrushed", "plastic skin", "overly smooth skin", "wax figure",
        "doll", "over-processed", "hdr look", "waxy skin", "skin spots", "skin blemishes"
    )
    private val negQualityCluster = setOf(
        "worst quality", "low quality", "normal quality", "lowres", "low resolution",
        "blurry", "watermark", "watermarks", "text", "signature", "jpeg artifacts",
        "poorly drawn", "unclear photo", "bad photo", "pixelated", "error", "cropped"
    )
    private val negHandCluster = setOf(
        "bad anatomy", "bad hands", "extra fingers", "bad hand structure",
        "missing fingers", "fused fingers", "mutated hands", "deformed hands",
        "ugly fingers", "six fingers", "four fingers", "extra digit", "long fingers"
    )
    private val negFaceCluster = setOf(
        "asymmetric eyes", "cross-eyed", "deformed eyes", "bad pupils",
        "blurry face", "melted face", "distorted mouth", "bad teeth", "crooked nose",
        "poorly drawn face", "bad face", "deformed"
    )

    fun compressPrompt(
        prompt: String,
        isNegative: Boolean = false,
        protectedEmbeddings: Set<String> = emptySet(),
        maxTargetTokens: Int = 75,
        tokenCounter: ((String) -> Int)? = null
    ): CompressionResult {
        val raw = prompt.trim()
        val measure: (String) -> Int = tokenCounter ?: { s ->
            if (s.isBlank()) 2 else PromptChipCatalog.estimateClipTokens(s) + 2
        }
        val before = measure(raw)
        if (raw.isEmpty()) {
            return CompressionResult("", 0, 0, 0)
        }

        val protectedLower = protectedEmbeddings.map { it.lowercase() }.toMutableSet()
        protectedLower.add("easynegative")
        protectedLower.add("badhandv4")
        protectedLower.add("fcdetailportrait")

        val rawSegments = splitTopLevelCommas(raw)
        val seenSegments = HashSet<String>()
        val seenSubjectNouns = HashSet<String>()
        val dedupedSegments = mutableListOf<String>()

        for (seg in rawSegments) {
            val trimmed = seg.trim()
            if (trimmed.isEmpty()) continue
            val lower = trimmed.lowercase()

            // Preserve weighted blocks `(foo:1.2)`, `[foo]`, or exact embedding names untouched
            if (lower in protectedLower || trimmed.startsWith("(") || trimmed.startsWith("[")) {
                if (seenSegments.add(lower)) {
                    dedupedSegments.add(trimmed)
                }
                continue
            }

            if (!seenSegments.add(lower)) continue

            val cleaned = cleanSegment(trimmed, seenSubjectNouns, isNegative)
            if (cleaned.isNotEmpty()) {
                val cleanLower = cleaned.lowercase()
                if (cleanLower == lower || seenSegments.add(cleanLower)) {
                    dedupedSegments.add(cleaned)
                }
            }
        }

        var working = if (isNegative) {
            consolidateNegativeSmart(dedupedSegments, measure(dedupedSegments.joinToString(", ")) > maxTargetTokens)
        } else {
            consolidatePositiveQuality(dedupedSegments)
        }.map { it.trim().trim(',', ';').replace(Regex("\\s{2,}"), " ") }
            .filter { it.isNotEmpty() }
            .toMutableList()

        // Stage 3: If still above maxTargetTokens (75), progressively trim low-priority boilerplate then tail
        if (measure(working.joinToString(", ")) > maxTargetTokens && working.size > 1) {
            val lowPriorityNeg = negArtCluster + negSkinCluster + negQualityCluster + "cyberrealistic_negative_new"
            if (isNegative) {
                var idx = working.lastIndex
                while (idx >= 0 && measure(working.joinToString(", ")) > maxTargetTokens && working.size > 1) {
                    val segLow = working[idx].lowercase()
                    if (segLow !in protectedLower && segLow in lowPriorityNeg) {
                        working.removeAt(idx)
                    }
                    idx--
                }
            }
            while (measure(working.joinToString(", ")) > maxTargetTokens && working.size > 1) {
                val dropIdx = working.indexOfLast { it.lowercase() !in protectedLower }
                if (dropIdx < 0) break
                working.removeAt(dropIdx)
            }
            if (working.size == 1 && measure(working[0]) > maxTargetTokens &&
                !working[0].startsWith("(") && !working[0].startsWith("[") &&
                working[0].lowercase() !in protectedLower
            ) {
                val words = working[0].split(Regex("\\s+")).toMutableList()
                while (words.size > 1 && measure(words.joinToString(" ")) > maxTargetTokens) {
                    words.removeAt(words.lastIndex)
                }
                working[0] = words.joinToString(" ")
            }
        }

        val finalPrompt = working.joinToString(", ")
        val after = measure(finalPrompt)
        val saved = (before - after).coerceAtLeast(0)
        return CompressionResult(
            compressed = finalPrompt,
            beforeTokens = before,
            afterTokens = after,
            savedTokens = saved
        )
    }

    private fun consolidateNegativeSmart(segments: List<String>, overBudget: Boolean): List<String> {
        val base = consolidateNegativeSegments(segments)
        val lowerSet = base.map { it.lowercase() }.toSet()
        val hasNegEmbedding = "easynegative" in lowerSet || "badhandv4" in lowerSet

        val out = mutableListOf<String>()
        var artCount = 0
        var skinCount = 0
        var qualCount = 0
        var handCount = 0
        var faceCount = 0

        for (seg in base) {
            val low = seg.lowercase()
            if (hasNegEmbedding && low == "cyberrealistic_negative_new") continue
            if ("easynegative" in lowerSet && low in negativeSaverCoveredTags && low != "easynegative" && low != "badhandv4") {
                continue
            }
            if (overBudget || hasNegEmbedding) {
                when {
                    low in negArtCluster -> {
                        if (artCount < 2) {
                            artCount++
                            out.add(seg)
                        }
                    }
                    low in negSkinCluster -> {
                        if (skinCount < 1) {
                            skinCount++
                            out.add(seg)
                        }
                    }
                    low in negQualityCluster -> {
                        if (qualCount < 2) {
                            qualCount++
                            out.add(seg)
                        }
                    }
                    low in negHandCluster -> {
                        val limit = if ("badhandv4" in lowerSet) 1 else 2
                        if (handCount < limit) {
                            handCount++
                            out.add(seg)
                        }
                    }
                    low in negFaceCluster -> {
                        if (faceCount < 3) {
                            faceCount++
                            out.add(seg)
                        }
                    }
                    else -> out.add(seg)
                }
            } else {
                out.add(seg)
            }
        }
        return out
    }

    private fun cleanSegment(
        segment: String,
        seenNouns: MutableSet<String>,
        isNegative: Boolean
    ): String {
        val lower = segment.lowercase()
        val hasProtectedPhrase = protectedPhrases.any { it in lower }

        // Strip filler articles/adverbs only when segment has >= 3 words and no protected idiom
        var working = if (!hasProtectedPhrase && segment.count { it == ' ' } >= 2) {
            fillerWordRegex.replace(segment, " ").replace(Regex("\\s{2,}"), " ").trim()
        } else {
            segment
        }

        if (!isNegative && working.count { it == ' ' } >= 1) {
            val words = working.split(Regex("\\s+")).filter { it.isNotEmpty() }
            val kept = mutableListOf<String>()
            for (w in words) {
                val wClean = w.lowercase().trim(',', '.', ';', ':')
                if (wClean in deduplicatableSubjectNouns) {
                    if (seenNouns.add(wClean)) {
                        kept.add(w)
                    }
                } else {
                    kept.add(w)
                }
            }
            if (kept.isNotEmpty()) {
                working = kept.joinToString(" ")
            }
        }
        return working.trim()
    }

    private fun consolidatePositiveQuality(segments: List<String>): List<String> {
        val lowerSet = segments.map { it.lowercase() }.toSet()
        val drop = HashSet<String>()
        for (tier in redundantQualityTiers) {
            val present = tier.filter { it in lowerSet }
            if (present.size >= 3) {
                // Keep strongest 2 items in that redundant tier, drop extras
                present.drop(2).forEach { drop.add(it) }
            }
        }
        return segments.filterNot { it.lowercase() in drop }
    }

    private fun consolidateNegativeSegments(segments: List<String>): List<String> {
        val out = mutableListOf<String>()
        val seenStem = HashSet<String>()
        for (seg in segments) {
            val norm = seg.lowercase()
                .replace(Regex("\\b(very|extremely|super)\\b"), "")
                .replace(Regex("\\s{2,}"), " ")
                .trim()
            if (norm.isNotEmpty() && seenStem.add(norm)) {
                out.add(seg)
            }
        }
        return out
    }

    private fun splitTopLevelCommas(input: String): List<String> {
        val out = mutableListOf<String>()
        val sb = StringBuilder()
        var parenDepth = 0
        var bracketDepth = 0
        for (ch in input) {
            when (ch) {
                '(' -> {
                    parenDepth++
                    sb.append(ch)
                }
                ')' -> {
                    if (parenDepth > 0) parenDepth--
                    sb.append(ch)
                }
                '[' -> {
                    bracketDepth++
                    sb.append(ch)
                }
                ']' -> {
                    if (bracketDepth > 0) bracketDepth--
                    sb.append(ch)
                }
                ',' -> {
                    if (parenDepth == 0 && bracketDepth == 0) {
                        out.add(sb.toString())
                        sb.clear()
                    } else {
                        sb.append(ch)
                    }
                }
                else -> sb.append(ch)
            }
        }
        if (sb.isNotEmpty()) out.add(sb.toString())
        return out
    }

    private val negativeSaverCoveredTags = setOf(
        "cyberrealistic_negative_new",
        "easynegative",
        "badhandv4",
        "painting", "oil painting", "digital art", "illustration", "3d render", "cgi",
        "semi-realistic", "anime", "cartoon", "sketch", "drawing", "airbrushed",
        "plastic skin", "overly smooth skin", "wax figure", "doll", "over-processed",
        "hdr look", "deformed", "bad anatomy", "bad hands", "extra fingers",
        "bad hand structure", "blurry", "watermark", "text", "low quality",
        "worst quality", "normal quality"
    )

    fun stripTokens(prompt: String, stemsToRemove: Set<String>): String {
        val removeLower = stemsToRemove.map { it.lowercase() }.toSet()
        return splitTopLevelCommas(prompt)
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.lowercase() !in removeLower }
            .joinToString(", ")
    }

    fun compressNegativeWithEmbeddings(prompt: String): String {
        val kept = mutableListOf<String>()
        val seen = HashSet<String>()
        for (rawSeg in splitTopLevelCommas(prompt)) {
            val seg = rawSeg.trim()
            if (seg.isEmpty()) continue
            val lower = seg.lowercase()
            if (lower in negativeSaverCoveredTags) continue
            if (seen.add(lower)) {
                kept.add(seg)
            }
        }
        val prefix = listOf("EasyNegative", "badhandv4")
        return (prefix + kept).joinToString(", ")
    }
}

object EmbeddingManager {

    private const val MAX_HEADER_BYTES = 2 * 1024 * 1024L

    fun embeddingsDir(context: Context): File {
        val root = context.getExternalFilesDir(null) ?: context.filesDir
        return File(root, "embeddings").apply {
            if (!exists()) mkdirs()
        }
    }

    fun inspectSafeTensorsFile(file: File): EmbeddingInspection {
        return try {
            FileInputStream(file).use { fis ->
                inspectSafeTensorsStream(fis, file.name, file.length())
            }
        } catch (t: Throwable) {
            EmbeddingInspection(
                isValid = false,
                errorMessage = "File படிக்க முடியவில்லை: ${t.message ?: "Unknown error"}"
            )
        }
    }

    fun inspectSafeTensorsStream(
        input: InputStream,
        fileName: String,
        knownSizeBytes: Long = -1L
    ): EmbeddingInspection {
        val lowerName = fileName.lowercase()
        if (lowerName.endsWith(".pt") || lowerName.endsWith(".pth") ||
            lowerName.endsWith(".bin") || lowerName.endsWith(".ckpt")
        ) {
            return EmbeddingInspection(
                isValid = false,
                errorMessage = "PyTorch (.pt / .bin) format இந்த engine-ல் நேரடியாக வேலை செய்யாது! .safetensors (SD1.5 · 768-dim) மட்டுமே ஆதரிக்கப்படும்."
            )
        }
        if (!lowerName.endsWith(".safetensors")) {
            return EmbeddingInspection(
                isValid = false,
                errorMessage = "தவறான file format ('$fileName'). .safetensors embedding file மட்டுமே தேர்வு செய்யவும்."
            )
        }

        val lenBuf = ByteArray(8)
        if (!readExact(input, lenBuf)) {
            return EmbeddingInspection(
                isValid = false,
                errorMessage = "File காலியாக அல்லது சிதைந்த நிலையில் உள்ளது (.safetensors header இல்லை)."
            )
        }
        val headerLen = ByteBuffer.wrap(lenBuf).order(ByteOrder.LITTLE_ENDIAN).long
        if (headerLen <= 2L || headerLen > MAX_HEADER_BYTES) {
            return EmbeddingInspection(
                isValid = false,
                errorMessage = "தவறான .safetensors header (size=$headerLen). இது சரியான embedding file அல்ல."
            )
        }
        if (knownSizeBytes > 0 && headerLen + 8L >= knownSizeBytes) {
            return EmbeddingInspection(
                isValid = false,
                errorMessage = "File முழுமையாக இல்லை (truncated .safetensors data)."
            )
        }

        val headerBytes = ByteArray(headerLen.toInt())
        if (!readExact(input, headerBytes)) {
            return EmbeddingInspection(
                isValid = false,
                errorMessage = "Header படிக்க முடியவில்லை — சிதைந்த .safetensors file."
            )
        }

        val json = try {
            JSONObject(String(headerBytes, Charsets.UTF_8))
        } catch (_: Throwable) {
            return EmbeddingInspection(
                isValid = false,
                errorMessage = "JSON header தவறானது — இது சரியான .safetensors embedding அல்ல."
            )
        }

        var has768 = false
        var has1280 = false
        var has2048 = false
        var vectorTokens = 1
        val shapesText = mutableListOf<String>()

        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key == "__metadata__") continue
            val entry = json.optJSONObject(key) ?: continue
            val shapeArr = entry.optJSONArray("shape") ?: continue
            if (shapeArr.length() == 0) continue

            val dims = (0 until shapeArr.length()).map { shapeArr.optInt(it, -1) }
            shapesText.add(dims.joinToString("×"))
            val lastDim = dims.lastOrNull() ?: -1
            if (lastDim == 768) {
                has768 = true
                vectorTokens = if (dims.size >= 2 && dims[0] > 0) dims[0] else 1
            } else if (lastDim == 1280) {
                has1280 = true
            } else if (lastDim == 2048 || lastDim == 1024) {
                has2048 = true
            }
        }

        if (shapesText.isEmpty()) {
            return EmbeddingInspection(
                isValid = false,
                errorMessage = "இந்த .safetensors file-ல் எந்த tensor-உம் இல்லை."
            )
        }

        if (!has768) {
            val detected = shapesText.take(3).joinToString(", ")
            val reason = when {
                has1280 -> "SDXL Embedding (1280-dim) கண்டறியப்பட்டது! நம் app-ன் SD1.5 models-க்கு 768-dim tensor மட்டுமே வேலை செய்யும்."
                has2048 -> "SDXL / Flux / Unsupported dim ($detected) கண்டறியப்பட்டது! SD1.5 (768-dim) embedding மட்டுமே தேவை."
                else -> "SD1.5-க்கு தேவையான 768-dim tensor இல்லை (கண்டறியப்பட்டது: [$detected]). LoRA அல்லது தவறான file-ஆக இருக்கலாம்."
            }
            return EmbeddingInspection(isValid = false, errorMessage = reason)
        }

        val rawStem = fileName.substringBeforeLast('.')
        val cleanStem = sanitizeStem(rawStem)
        val dimSummary = "${vectorTokens}×768"
        return EmbeddingInspection(
            isValid = true,
            stem = cleanStem,
            vectorTokens = vectorTokens,
            tensorDims = dimSummary
        )
    }

    fun importFromUri(context: Context, uri: Uri): ImportEmbeddingOutcome {
        var displayName = "embedding.safetensors"
        context.contentResolver.query(uri, null, null, null, null)?.use { c ->
            val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && c.moveToFirst()) {
                displayName = c.getString(idx)?.takeIf { it.isNotBlank() } ?: displayName
            }
        }

        val lower = displayName.lowercase()
        if (lower.endsWith(".pt") || lower.endsWith(".pth") ||
            lower.endsWith(".bin") || lower.endsWith(".ckpt") ||
            !lower.endsWith(".safetensors")
        ) {
            val check = context.contentResolver.openInputStream(uri)?.use {
                inspectSafeTensorsStream(it, displayName)
            } ?: EmbeddingInspection(isValid = false, errorMessage = "தவறான file format.")
            return ImportEmbeddingOutcome.InvalidFormat(check.errorMessage)
        }

        val dir = embeddingsDir(context)
        val tempFile = File(dir, ".tmp_import_${System.currentTimeMillis()}.safetensors")
        return try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > 64L * 1024L * 1024L) {
                        return ImportEmbeddingOutcome.InvalidFormat(
                            "File அளவு மிகப் பெரியது (>64 MB). Textual Inversion embedding சில KB–MB மட்டுமே இருக்கும்; இது full model/LoRA ஆக இருக்கலாம்."
                        )
                    }
                    out.write(buf, 0, read)
                }
                out.toByteArray()
            } ?: return ImportEmbeddingOutcome.InvalidFormat("File திறக்க முடியவில்லை.")

            FileOutputStream(tempFile).use { it.write(bytes) }
            val inspection = inspectSafeTensorsFile(tempFile)
            if (!inspection.isValid) {
                tempFile.delete()
                return ImportEmbeddingOutcome.InvalidFormat(inspection.errorMessage)
            }

            val destFileName = "${inspection.stem}.safetensors"
            val destFile = File(dir, destFileName)
            if (destFile.exists()) destFile.delete()
            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }

            ImportEmbeddingOutcome.Success(
                ImportedEmbedding(
                    fileName = destFileName,
                    stem = inspection.stem,
                    sizeBytes = destFile.length(),
                    vectorTokens = inspection.vectorTokens,
                    tensorDims = inspection.tensorDims
                )
            )
        } catch (t: Throwable) {
            tempFile.delete()
            ImportEmbeddingOutcome.InvalidFormat("Import பிழை: ${t.message ?: "Unknown error"}")
        }
    }

    fun listImported(context: Context): List<ImportedEmbedding> {
        val dir = embeddingsDir(context)
        val files = dir.listFiles { f ->
            f.isFile && !f.name.startsWith(".") && f.name.endsWith(".safetensors", ignoreCase = true)
        } ?: return emptyList()

        return files.sortedBy { it.name.lowercase() }.map { file ->
            val info = inspectSafeTensorsFile(file)
            ImportedEmbedding(
                fileName = file.name,
                stem = info.stem.ifBlank { file.nameWithoutExtension },
                sizeBytes = file.length(),
                vectorTokens = if (info.vectorTokens > 0) info.vectorTokens else 1,
                tensorDims = info.tensorDims.ifBlank { "768" }
            )
        }
    }

    fun deleteEmbedding(context: Context, fileName: String): Boolean {
        val target = File(embeddingsDir(context), fileName)
        return target.exists() && target.delete()
    }

    private fun sanitizeStem(raw: String): String {
        val cleaned = raw.trim()
            .replace(Regex("\\s+"), "_")
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .trim('_')
        return cleaned.ifBlank { "ti_embedding_${System.currentTimeMillis() % 10000}" }
    }

    suspend fun downloadPreset(
        context: Context,
        preset: EmbeddingPreset
    ): ImportEmbeddingOutcome {
        val dir = embeddingsDir(context)
        val tempFile = File(dir, ".tmp_dl_${System.currentTimeMillis()}_${preset.fileName}")
        return try {
            var currentUrl = preset.downloadUrl
            var conn: HttpURLConnection? = null
            var redirects = 0
            while (redirects < 6) {
                val urlObj = URL(currentUrl)
                val c = (urlObj.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 25_000
                    setRequestProperty("User-Agent", "DreamDiffusion/2.0 (Android)")
                }
                val code = c.responseCode
                if (code in 300..399) {
                    val loc = c.getHeaderField("Location")
                    c.disconnect()
                    if (loc.isNullOrBlank()) {
                        return ImportEmbeddingOutcome.InvalidFormat("Download redirect காலியாக உள்ளது.")
                    }
                    currentUrl = URL(urlObj, loc).toString()
                    redirects++
                    continue
                }
                conn = c
                break
            }

            val activeConn = conn
                ?: return ImportEmbeddingOutcome.InvalidFormat("பல redirects காரணமாக download தோல்வியடைந்தது.")

            try {
                if (activeConn.responseCode !in 200..299) {
                    return ImportEmbeddingOutcome.InvalidFormat(
                        "Server error HTTP ${activeConn.responseCode} — Internet இணைப்பைச் சரிபார்க்கவும்."
                    )
                }
                activeConn.inputStream.use { input ->
                    FileOutputStream(tempFile).use { out ->
                        val buf = ByteArray(32 * 1024)
                        var total = 0L
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            total += read
                            if (total > 64L * 1024L * 1024L) {
                                tempFile.delete()
                                return ImportEmbeddingOutcome.InvalidFormat("File அளவு >64 MB — download நிறுத்தப்பட்டது.")
                            }
                            out.write(buf, 0, read)
                        }
                    }
                }
            } finally {
                activeConn.disconnect()
            }

            val inspection = inspectSafeTensorsFile(tempFile)
            if (!inspection.isValid) {
                tempFile.delete()
                return ImportEmbeddingOutcome.InvalidFormat(inspection.errorMessage)
            }

            val destFile = File(dir, preset.fileName)
            if (destFile.exists()) destFile.delete()
            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }

            ImportEmbeddingOutcome.Success(
                ImportedEmbedding(
                    fileName = preset.fileName,
                    stem = preset.stem,
                    sizeBytes = destFile.length(),
                    vectorTokens = inspection.vectorTokens,
                    tensorDims = inspection.tensorDims
                )
            )
        } catch (t: Throwable) {
            tempFile.delete()
            ImportEmbeddingOutcome.InvalidFormat("Download பிழை: ${t.message ?: "Check internet"}")
        }
    }

    private fun readExact(input: InputStream, dest: ByteArray): Boolean {
        var offset = 0
        while (offset < dest.size) {
            val read = input.read(dest, offset, dest.size - offset)
            if (read <= 0) return false
            offset += read
        }
        return true
    }
}

object SavedComboStore {
    private const val PREFS_NAME = "dream_prompt_combos"
    private const val KEY_COMBOS = "saved_combos_json"
    private const val KEY_DELETED_IDS = "deleted_combo_ids_json"

    fun load(context: Context): List<SavedPromptCombo> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_COMBOS, null) ?: return emptyList()
        return parseJsonArray(raw)
    }

    fun parseJsonArray(raw: String): List<SavedPromptCombo> {
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id").trim()
                    val name = o.optString("name").trim()
                    val pos = o.optString("positive").trim()
                    val neg = o.optString("negative").trim()
                    val updatedAt = o.optLong("updatedAt", 0L)
                    if (id.isNotEmpty() && name.isNotEmpty() && (pos.isNotEmpty() || neg.isNotEmpty())) {
                        add(
                            SavedPromptCombo(
                                id = id,
                                name = name,
                                positivePrompt = pos,
                                negativePrompt = neg,
                                updatedAt = updatedAt
                            )
                        )
                    }
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun toJsonArray(list: List<SavedPromptCombo>): JSONArray {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(
                JSONObject()
                    .put("id", c.id)
                    .put("name", c.name)
                    .put("positive", c.positivePrompt)
                    .put("negative", c.negativePrompt)
                    .put("updatedAt", c.updatedAt)
            )
        }
        return arr
    }

    private fun persist(context: Context, list: List<SavedPromptCombo>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_COMBOS, toJsonArray(list).toString())
            .apply()
    }

    fun getDeletedIds(context: Context): Set<String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_DELETED_IDS, null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val s = arr.optString(i).trim()
                    if (s.isNotEmpty()) add(s)
                }
            }
        } catch (_: Throwable) {
            emptySet()
        }
    }

    private fun persistDeletedIds(context: Context, ids: Set<String>) {
        val arr = JSONArray()
        ids.forEach { arr.put(it) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DELETED_IDS, arr.toString())
            .apply()
    }

    fun clearDeletedIds(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_DELETED_IDS)
            .apply()
    }

    fun save(
        context: Context,
        name: String,
        positivePrompt: String,
        negativePrompt: String = ""
    ): List<SavedPromptCombo> {
        val cleanName = name.trim().take(36)
        val now = System.currentTimeMillis()
        val current = load(context).toMutableList()
        val existingIdx = current.indexOfFirst { it.name.equals(cleanName, ignoreCase = true) }
        val entry = SavedPromptCombo(
            id = if (existingIdx >= 0) current[existingIdx].id else "combo_$now",
            name = cleanName,
            positivePrompt = positivePrompt.trim(),
            negativePrompt = negativePrompt.trim(),
            updatedAt = now
        )
        if (existingIdx >= 0) {
            current[existingIdx] = entry
        } else {
            current.add(0, entry)
        }
        val deleted = getDeletedIds(context).toMutableSet()
        if (deleted.remove(entry.id)) {
            persistDeletedIds(context, deleted)
        }
        persist(context, current)
        return current
    }

    fun update(
        context: Context,
        id: String,
        newName: String,
        newPositivePrompt: String
    ): List<SavedPromptCombo> {
        val cleanName = newName.trim().take(36)
        val cleanPos = newPositivePrompt.trim()
        if (cleanName.isEmpty() || cleanPos.isEmpty()) return load(context)
        val now = System.currentTimeMillis()
        val current = load(context).toMutableList()
        val idx = current.indexOfFirst { it.id == id }
        if (idx >= 0) {
            current[idx] = current[idx].copy(
                name = cleanName,
                positivePrompt = cleanPos,
                negativePrompt = "",
                updatedAt = now
            )
        } else {
            current.add(
                0,
                SavedPromptCombo(
                    id = id,
                    name = cleanName,
                    positivePrompt = cleanPos,
                    negativePrompt = "",
                    updatedAt = now
                )
            )
        }
        // If another item happened to have the exact same newName, remove older duplicate
        val deduped = current.filterIndexed { i, item ->
            i == (if (idx >= 0) idx else 0) || !item.name.equals(cleanName, ignoreCase = true)
        }
        persist(context, deduped)
        return deduped
    }

    fun delete(context: Context, id: String): List<SavedPromptCombo> {
        val updated = load(context).filterNot { it.id == id }
        persist(context, updated)
        val deleted = getDeletedIds(context).toMutableSet()
        deleted.add(id)
        persistDeletedIds(context, deleted)
        return updated
    }

    /**
     * Merges local saved prompts with Cloudinary cloud prompts.
     * Returns (mergedList, shouldPushBackToCloud).
     */
    fun mergeWithCloud(
        context: Context,
        cloudList: List<SavedPromptCombo>
    ): Pair<List<SavedPromptCombo>, Boolean> {
        val local = load(context)
        val deletedIds = getDeletedIds(context)
        if (local.isEmpty() && deletedIds.isEmpty()) {
            persist(context, cloudList)
            return cloudList to false
        }
        val byId = linkedMapOf<String, SavedPromptCombo>()
        local.forEach { byId[it.id] = it }
        var needsPush = deletedIds.isNotEmpty()
        cloudList.forEach { c ->
            if (c.id in deletedIds) {
                needsPush = true
                return@forEach
            }
            val existing = byId[c.id]
            if (existing == null) {
                // Also avoid duplicating same name if created locally & remotely
                val sameName = byId.values.firstOrNull { it.name.equals(c.name, ignoreCase = true) }
                if (sameName == null) {
                    byId[c.id] = c
                } else if (c.updatedAt > sameName.updatedAt) {
                    byId.remove(sameName.id)
                    byId[c.id] = c
                } else {
                    needsPush = true
                }
            } else if (c.updatedAt > existing.updatedAt) {
                byId[c.id] = c
            } else if (existing.updatedAt > c.updatedAt) {
                needsPush = true
            }
        }
        // Check if local has items missing from cloud
        val cloudIds = cloudList.map { it.id }.toSet()
        if (local.any { it.id !in cloudIds }) {
            needsPush = true
        }
        val merged = byId.values.toList()
        persist(context, merged)
        return merged to needsPush
    }
}

data class EmbeddingPreset(
    val id: String,
    val fileName: String,
    val stem: String,
    val displayTitle: String,
    val description: String,
    val sizeLabel: String,
    val vectorTokens: Int,
    val defaultNegative: Boolean,
    val recommendedAuto: Boolean,
    val downloadUrl: String
)

enum class QuickComboKind {
    QUALITY,
    CHARACTER,
    CUSTOM
}

enum class QuickComboApplyMode {
    SMART_MERGE,
    APPEND,
    REPLACE_ALL
}

data class QuickComboMergeResult(
    val prompt: String,
    val toastMessage: String,
    val kind: QuickComboKind,
    val wasRemoved: Boolean
)

/**
 * Smartly combines Quick Chips ("சுருக்கு விசை") so picking a Quality preset (e.g. Realistic 1)
 * and a Character chip (e.g. char_*) preserves both instead of overwriting each other.
 * Switching within the same slot replaces only the previous chip of that slot; tapping an
 * already-active chip toggles it off cleanly.
 */
object QuickComboMerger {

    private val qualityKeywordCues = listOf(
        "raw photo", "photorealistic", "hyperrealistic", "best quality", "masterpiece",
        "ultra detailed", "sharp focus", "lens", "lighting", "bokeh", "depth of field",
        "candid photography", "dslr", "mirrorless", "film grain", "8k", "4k",
        "natural skin texture", "color grading", "softbox", "studio", "golden hour",
        "exposure", "high dynamic range", "hdr", "tack sharp", "fine detail",
        "cinematic", "professional photography", "high resolution", "soft shadows"
    )

    private val subjectOrSceneCues = listOf(
        "woman", "man", "girl", "boy", "person", "lady", "indian", "asian",
        "sitting", "standing", "sleeping", "walking", "wearing", "saree", "kurta",
        "dress", "face", "forehead", "eyes", "nose", "cheeks", "jawline", "chin", "ears"
    )

    fun classify(combo: SavedPromptCombo): QuickComboKind {
        val idLow = combo.id.trim().lowercase()
        if (idLow.startsWith("char_")) return QuickComboKind.CHARACTER
        if (idLow.startsWith("preset_")) return QuickComboKind.QUALITY

        val tokens = PromptChipCatalog.splitTokens(combo.positivePrompt)
        if (tokens.isEmpty()) return QuickComboKind.CUSTOM
        val fullLow = tokens.joinToString(", ").lowercase()
        val hasSubject = subjectOrSceneCues.any { cue ->
            Regex("\\b${Regex.escape(cue)}\\b").containsMatchIn(fullLow)
        } || Regex("\\b\\d{2}yo\\b").containsMatchIn(fullLow)
        if (hasSubject) return QuickComboKind.CUSTOM

        val qualityHits = tokens.count { tok ->
            val low = tok.lowercase()
            qualityKeywordCues.any { cue -> cue in low }
        }
        return if (qualityHits * 100 / tokens.size >= 70) QuickComboKind.QUALITY else QuickComboKind.CUSTOM
    }

    fun isActive(currentPrompt: String, combo: SavedPromptCombo): Boolean {
        if (currentPrompt.isBlank() || combo.positivePrompt.isBlank()) return false
        val comboKeys = PromptChipCatalog.splitTokens(combo.positivePrompt)
            .map(PromptChipCatalog::normalizeTokenKey)
            .filter { it.isNotEmpty() }
            .distinct()
        if (comboKeys.isEmpty()) return false
        val curKeys = PromptChipCatalog.splitTokens(currentPrompt)
            .map(PromptChipCatalog::normalizeTokenKey)
            .toSet()
        return comboKeys.all { it in curKeys }
    }

    private fun matchRatio(curKeys: Set<String>, combo: SavedPromptCombo): Float {
        val comboKeys = PromptChipCatalog.splitTokens(combo.positivePrompt)
            .map(PromptChipCatalog::normalizeTokenKey)
            .filter { it.isNotEmpty() }
            .distinct()
        if (comboKeys.isEmpty()) return 0f
        return comboKeys.count { it in curKeys }.toFloat() / comboKeys.size.toFloat()
    }

    fun apply(
        currentPrompt: String,
        target: SavedPromptCombo,
        allCombos: List<SavedPromptCombo>,
        mode: QuickComboApplyMode = QuickComboApplyMode.SMART_MERGE,
        lastAppliedQualityId: String? = null,
        lastAppliedCharacterId: String? = null,
        orderedSections: List<PromptChipSection> = PromptChipCatalog.sections,
        extraByGroup: Map<String, List<PromptChipOption>> = emptyMap()
    ): QuickComboMergeResult {
        val kind = classify(target)
        val targetTokens = PromptChipCatalog.dedupeTokens(PromptChipCatalog.splitTokens(target.positivePrompt))
        val curTokens = PromptChipCatalog.dedupeTokens(PromptChipCatalog.splitTokens(currentPrompt))

        if (targetTokens.isEmpty()) {
            return QuickComboMergeResult(curTokens.joinToString(", "), "'${target.name}' is empty", kind, false)
        }

        if (mode == QuickComboApplyMode.REPLACE_ALL || (curTokens.isEmpty() && mode != QuickComboApplyMode.APPEND)) {
            val label = if (mode == QuickComboApplyMode.REPLACE_ALL) "Replaced with '${target.name}' ✓" else "Loaded '${target.name}' ✓"
            return QuickComboMergeResult(targetTokens.joinToString(", "), label, kind, false)
        }

        if (mode == QuickComboApplyMode.APPEND) {
            val merged = PromptChipCatalog.dedupeTokens(curTokens + targetTokens).joinToString(", ")
            return QuickComboMergeResult(merged, "Added '${target.name}' ✓", kind, false)
        }

        // SMART_MERGE
        if (kind == QuickComboKind.CUSTOM) {
            return QuickComboMergeResult(targetTokens.joinToString(", "), "Loaded '${target.name}' ✓", kind, false)
        }

        val curKeys = curTokens.map(PromptChipCatalog::normalizeTokenKey).toSet()
        val otherKind = if (kind == QuickComboKind.QUALITY) QuickComboKind.CHARACTER else QuickComboKind.QUALITY
        val protectedKeys = allCombos
            .filter { classify(it) == otherKind && isActive(currentPrompt, it) }
            .flatMap { PromptChipCatalog.splitTokens(it.positivePrompt) }
            .map(PromptChipCatalog::normalizeTokenKey)
            .toSet()

        // Toggle off if this exact chip is already active inside the prompt
        if (isActive(currentPrompt, target)) {
            val targetKeySet = targetTokens.map(PromptChipCatalog::normalizeTokenKey).toSet() - protectedKeys
            val remaining = curTokens.filterNot { PromptChipCatalog.normalizeTokenKey(it) in targetKeySet }
            return QuickComboMergeResult(
                prompt = remaining.joinToString(", "),
                toastMessage = "Removed '${target.name}'",
                kind = kind,
                wasRemoved = true
            )
        }

        // Strip previously active chips of the SAME kind (Quality or Character) while keeping everything else
        val lastSameId = if (kind == QuickComboKind.QUALITY) lastAppliedQualityId else lastAppliedCharacterId
        val minRatio = if (kind == QuickComboKind.QUALITY) 0.70f else 0.55f
        val oldSameKeys = allCombos
            .filter { c ->
                c.id != target.id && classify(c) == kind &&
                    (c.id == lastSameId || isActive(currentPrompt, c) || matchRatio(curKeys, c) >= minRatio)
            }
            .flatMap { PromptChipCatalog.splitTokens(it.positivePrompt) }
            .map(PromptChipCatalog::normalizeTokenKey)
            .toSet() - protectedKeys

        val remaining = curTokens.filterNot { PromptChipCatalog.normalizeTokenKey(it) in oldSameKeys }
        val framingKeys = orderedSections
            .filter { it.id == "sec_distance" }
            .flatMap { it.groups }
            .flatMap { g -> g.options + extraByGroup[g.id].orEmpty() }
            .flatMap { PromptChipCatalog.splitTokens(it.promptTag) }
            .map(PromptChipCatalog::normalizeTokenKey)
            .toSet()

        val assembled = if (kind == QuickComboKind.QUALITY) {
            PromptChipCatalog.dedupeTokens(targetTokens + remaining)
        } else {
            val activeQualityKeys = allCombos
                .filter { classify(it) == QuickComboKind.QUALITY && isActive(remaining.joinToString(", "), it) }
                .flatMap { PromptChipCatalog.splitTokens(it.positivePrompt) }
                .map(PromptChipCatalog::normalizeTokenKey)
                .toSet()
            val qualityPrefix = remaining.filter { PromptChipCatalog.normalizeTokenKey(it) in activeQualityKeys }
            val framingPrefix = remaining.filter {
                val k = PromptChipCatalog.normalizeTokenKey(it)
                k !in activeQualityKeys && k in framingKeys
            }
            val rest = remaining.filter {
                val k = PromptChipCatalog.normalizeTokenKey(it)
                k !in activeQualityKeys && k !in framingKeys
            }
            PromptChipCatalog.dedupeTokens(qualityPrefix + framingPrefix + targetTokens + rest)
        }

        val finalPrompt = assembled.joinToString(", ")
        val toast = when {
            oldSameKeys.isNotEmpty() && remaining.isNotEmpty() -> "Switched to '${target.name}' ✓"
            remaining.isNotEmpty() -> "Combined '${target.name}' ✓"
            else -> "Loaded '${target.name}' ✓"
        }
        return QuickComboMergeResult(finalPrompt, toast, kind, false)
    }
}

object BuiltInEmbeddingCatalog {
    const val POSITIVE_BOOSTER_ID = "fc_detail_portrait"
    const val POSITIVE_BOOSTER_STEM = "fcDetailPortrait"
    const val NEGATIVE_EASY_ID = "easynegative"
    const val NEGATIVE_EASY_STEM = "EasyNegative"
    const val NEGATIVE_HAND_ID = "badhandv4"
    const val NEGATIVE_HAND_STEM = "badhandv4"

    val presets = listOf(
        EmbeddingPreset(
            id = POSITIVE_BOOSTER_ID,
            fileName = "fcDetailPortrait.safetensors",
            stem = POSITIVE_BOOSTER_STEM,
            displayTitle = "Positive Portrait Booster",
            description = "முகம், தோல் & கண் detail கூட்டும் (16 tokens)",
            sizeLabel = "48 KB",
            vectorTokens = 16,
            defaultNegative = false,
            recommendedAuto = true,
            downloadUrl = "https://huggingface.co/Namaku/sd15_embeddings_in_safetensors/resolve/main/fcDetailPortrait.safetensors"
        ),
        EmbeddingPreset(
            id = NEGATIVE_EASY_ID,
            fileName = "EasyNegative.safetensors",
            stem = NEGATIVE_EASY_STEM,
            displayTitle = "EasyNegative",
            description = "~35 negative words-க்கு பதில் ஒரே word (8 tokens)",
            sizeLabel = "24 KB",
            vectorTokens = 8,
            defaultNegative = true,
            recommendedAuto = true,
            downloadUrl = "https://huggingface.co/embed/EasyNegative/resolve/main/EasyNegative.safetensors"
        ),
        EmbeddingPreset(
            id = NEGATIVE_HAND_ID,
            fileName = "badhandv4.safetensors",
            stem = NEGATIVE_HAND_STEM,
            displayTitle = "badhandv4",
            description = "கூடுதல் விரல்கள் / கை பிழைகளைத் தடுக்க (6 tokens)",
            sizeLabel = "18 KB",
            vectorTokens = 6,
            defaultNegative = true,
            recommendedAuto = true,
            downloadUrl = "https://huggingface.co/Eugeoter/badhandv4/resolve/main/badhandv4.safetensors"
        )
    )

    val builtInFileNamesLower: Set<String> = presets.map { it.fileName.lowercase() }.toSet()
}
