package com.dreamdiffusion.app.faceswap

import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap

object OnnxFaceModelManager {
    private const val ONNX_DIR_NAME = "face_swap_onnx"
    private const val EMAP_CACHE_NAME = "inswapper_emap_512x512.f32"
    private const val EMAP_FLOATS = 512 * 512
    private const val EMAP_BYTES = EMAP_FLOATS * 4

    val ortEnv: OrtEnvironment by lazy { OrtEnvironment.getEnvironment() }
    private val sessions = ConcurrentHashMap<String, OrtSession>()

    fun onnxDir(ctx: Context): File = File(ctx.filesDir, ONNX_DIR_NAME).apply { mkdirs() }

    fun slotDir(ctx: Context, slot: OnnxSlot): File =
        File(onnxDir(ctx), slot.id).apply { mkdirs() }

    private fun sharedFaceFusionSlotDir(ctx: Context, slot: OnnxSlot): File? =
        runCatching {
            val ext = ctx.getExternalFilesDir(null) ?: return@runCatching null
            File(File(ext, "models/onnx"), slot.id)
        }.getOrNull()

    fun fileFor(ctx: Context, slot: OnnxSlot): File? {
        val candidates = listOfNotNull(slotDir(ctx, slot), sharedFaceFusionSlotDir(ctx, slot))
        for (sd in candidates) {
            if (!sd.exists() || !sd.isDirectory) continue
            val exact = File(sd, slot.canonicalName)
            if (exact.exists() && exact.length() > 1024L) return exact
            val found = sd.listFiles()
                ?.filter { it.isFile && it.name.endsWith(".onnx", ignoreCase = true) && it.length() > 1024L }
                ?.maxByOrNull { it.lastModified() }
            if (found != null) return found
        }
        return null
    }

    fun activeSwapperFile(ctx: Context, preferInswapper: Boolean = true): File? =
        if (preferInswapper) {
            fileFor(ctx, OnnxSlot.INSWAPPER) ?: fileFor(ctx, OnnxSlot.HYPERSWAP)
        } else {
            fileFor(ctx, OnnxSlot.HYPERSWAP) ?: fileFor(ctx, OnnxSlot.INSWAPPER)
        }

    fun hasSwapPipeline(ctx: Context): Boolean =
        fileFor(ctx, OnnxSlot.RECOGNIZER) != null &&
            (fileFor(ctx, OnnxSlot.INSWAPPER) != null || fileFor(ctx, OnnxSlot.HYPERSWAP) != null)

    fun missingText(ctx: Context): String {
        val missing = buildList {
            if (fileFor(ctx, OnnxSlot.RECOGNIZER) == null) add("w600k_r50.onnx")
            if (fileFor(ctx, OnnxSlot.INSWAPPER) == null && fileFor(ctx, OnnxSlot.HYPERSWAP) == null) {
                add("inswapper_128.onnx")
            }
        }
        return missing.joinToString(" + ")
    }

    fun statuses(ctx: Context): List<OnnxSlotInfo> = OnnxSlot.entries.map { slot ->
        val f = fileFor(ctx, slot)
        if (f != null && f.exists() && f.length() > 1024L) {
            OnnxSlotInfo(
                slot = slot,
                file = f,
                actualFileName = f.name,
                bytes = f.length(),
                valid = true,
            )
        } else {
            OnnxSlotInfo(
                slot = slot,
                file = null,
                actualFileName = null,
                bytes = 0L,
                valid = false,
            )
        }
    }

    fun getOrCreateSession(file: File): OrtSession? {
        val key = "${file.absolutePath}:${file.length()}:${file.lastModified()}"
        sessions[key]?.let { return it }
        return runCatching {
            val opts = OrtSession.SessionOptions().apply {
                setIntraOpNumThreads(4)
                setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
            }
            val s = ortEnv.createSession(file.absolutePath, opts)
            sessions[key] = s
            s
        }.getOrNull()
    }

    private fun closeCachedSession(file: File) {
        val prefix = file.absolutePath + ":"
        sessions.entries.filter { it.key.startsWith(prefix) }.forEach { (k, s) ->
            sessions.remove(k)
            runCatching { s.close() }
        }
    }

    fun commitDownloadedFile(ctx: Context, slot: OnnxSlot, partFile: File, destName: String): File? {
        val destDir = slotDir(ctx, slot)
        destDir.listFiles()?.forEach { old ->
            if (!old.name.endsWith(".part")) {
                closeCachedSession(old)
                old.delete()
            }
        }
        val dest = File(destDir, destName)
        if (!partFile.renameTo(dest)) {
            partFile.copyTo(dest, overwrite = true)
            partFile.delete()
        }
        val session = getOrCreateSession(dest)
        if (session == null) {
            closeCachedSession(dest)
            dest.delete()
            return null
        }
        if (slot == OnnxSlot.INSWAPPER) {
            File(onnxDir(ctx), EMAP_CACHE_NAME).delete()
            extractEmap512(ctx, dest)
        }
        return dest
    }

    fun deleteSlot(ctx: Context, slot: OnnxSlot) {
        val sd = slotDir(ctx, slot)
        sd.listFiles()?.forEach { f ->
            closeCachedSession(f)
            f.delete()
        }
        if (slot == OnnxSlot.INSWAPPER) {
            File(onnxDir(ctx), EMAP_CACHE_NAME).delete()
        }
    }

    fun inferSlotFromName(fileName: String): OnnxSlot? {
        val n = fileName.lowercase()
        if (!n.endsWith(".onnx")) return null
        return when {
            n.contains("det_10g") || n.contains("det_500m") || n.contains("retinaface") ||
                n.contains("scrfd") || n.contains("yoloface") -> OnnxSlot.DETECTOR
            n.contains("w600k") || n.contains("arcface") || n.contains("glintr") -> OnnxSlot.RECOGNIZER
            n.contains("inswapper") -> OnnxSlot.INSWAPPER
            n.contains("hyperswap") || n.contains("simswap") || n.contains("ghost") -> OnnxSlot.HYPERSWAP
            n.contains("gfpgan") || n.contains("gpen") || n.contains("codeformer") -> OnnxSlot.ENHANCER
            else -> null
        }
    }

    fun inferSlotFromSession(file: File): OnnxSlot? = runCatching {
        val s = getOrCreateSession(file) ?: return null
        val inputs = s.inputInfo.values.mapNotNull { it.info as? TensorInfo }
        val outputs = s.outputInfo.values.mapNotNull { it.info as? TensorInfo }
        val has112In = inputs.any { it.shape.contentEquals(longArrayOf(1L, 3L, 112L, 112L)) }
        val has512Out = outputs.any { it.shape.lastOrNull() == 512L }
        val hasVecIn = inputs.any { it.shape.size == 2 && it.shape.lastOrNull() == 512L }
        val hasImg640 = inputs.any { it.shape.size == 4 && it.shape[2] == 640L && it.shape[3] == 640L }
        val hasImg128 = inputs.any { it.shape.size == 4 && it.shape[2] == 128L && it.shape[3] == 128L }
        val hasImg256 = inputs.any { it.shape.size == 4 && it.shape[2] == 256L && it.shape[3] == 256L }
        val hasImg512 = inputs.any { it.shape.size == 4 && it.shape[2] == 512L && it.shape[3] == 512L }
        when {
            hasImg640 -> OnnxSlot.DETECTOR
            has112In && has512Out -> OnnxSlot.RECOGNIZER
            hasVecIn && hasImg128 -> OnnxSlot.INSWAPPER
            hasVecIn && hasImg256 -> OnnxSlot.HYPERSWAP
            inputs.size == 1 && (hasImg512 || hasImg256) -> OnnxSlot.ENHANCER
            else -> null
        }
    }.getOrNull()

    fun displayName(ctx: Context, uri: Uri): String {
        val queried = runCatching {
            ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
        }.getOrNull()
        return queried ?: uri.lastPathSegment?.substringAfterLast('/') ?: "model_${System.currentTimeMillis()}.onnx"
    }

    fun canonicalDestName(slot: OnnxSlot, rawName: String): String {
        val lower = rawName.lowercase()
        val clean = rawName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return when (slot) {
            OnnxSlot.DETECTOR -> if (lower.contains("yolo")) "yoloface_8n.onnx" else "det_10g.onnx"
            OnnxSlot.RECOGNIZER -> "w600k_r50.onnx"
            OnnxSlot.INSWAPPER -> "inswapper_128.onnx"
            OnnxSlot.HYPERSWAP -> clean
            OnnxSlot.ENHANCER -> if (lower.contains("gpen")) clean else "gfpgan_1.4.onnx"
        }
    }

    fun importPickedFile(ctx: Context, uri: Uri, forcedSlot: OnnxSlot? = null): OnnxImportResult {
        val rawName = displayName(ctx, uri)
        if (!rawName.lowercase().endsWith(".onnx") && forcedSlot == null) {
            return OnnxImportResult(errors = listOf("Please choose a .onnx file ($rawName skipped)."))
        }
        val tmp = File(ctx.cacheDir, "fs_import_${System.nanoTime()}.onnx")
        return try {
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tmp).use { out -> input.copyTo(out, 64 * 1024) }
            } ?: return OnnxImportResult(errors = listOf("Cannot open $rawName"))
            if (tmp.length() < 1024L) {
                tmp.delete()
                return OnnxImportResult(errors = listOf("$rawName is too small"))
            }
            val session = getOrCreateSession(tmp)
            if (session == null) {
                tmp.delete()
                return OnnxImportResult(errors = listOf("$rawName is not a valid ONNX graph"))
            }
            closeCachedSession(tmp)
            val slot = forcedSlot
                ?: inferSlotFromName(rawName)
                ?: inferSlotFromSession(tmp)
                ?: return OnnxImportResult(errors = listOf("$rawName is not a recognized Face Swap model"))
            val destName = canonicalDestName(slot, rawName)
            val destDir = slotDir(ctx, slot)
            destDir.listFiles()?.forEach { old ->
                closeCachedSession(old)
                old.delete()
            }
            val dest = File(destDir, destName)
            if (!tmp.renameTo(dest)) {
                tmp.copyTo(dest, overwrite = true)
                tmp.delete()
            }
            if (slot == OnnxSlot.INSWAPPER) {
                File(onnxDir(ctx), EMAP_CACHE_NAME).delete()
                extractEmap512(ctx, dest)
            }
            OnnxImportResult(imported = listOf("${slot.label} ($destName)"))
        } catch (t: Throwable) {
            tmp.delete()
            OnnxImportResult(errors = listOf("$rawName: ${t.message ?: t.toString()}"))
        }
    }

    fun importFromFolderTree(ctx: Context, treeUri: Uri): OnnxImportResult {
        val imported = mutableListOf<String>()
        val skipped = mutableListOf<String>()
        val errors = mutableListOf<String>()
        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
            ?: return OnnxImportResult(errors = listOf("Invalid folder selection"))
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
        )
        val queue = ArrayDeque<String>()
        queue.add(rootDocId)
        var visited = 0
        while (queue.isNotEmpty() && visited < 12) {
            val docId = queue.removeFirst()
            visited++
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
            runCatching {
                ctx.contentResolver.query(childrenUri, projection, null, null, null)?.use { c ->
                    while (c.moveToNext()) {
                        val cid = c.getString(0) ?: continue
                        val name = c.getString(1) ?: continue
                        val mime = c.getString(2) ?: ""
                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            queue.add(cid)
                        } else if (name.lowercase().endsWith(".onnx")) {
                            val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, cid)
                            val r = importPickedFile(ctx, childUri, null)
                            imported += r.imported
                            errors += r.errors
                        } else {
                            skipped += name
                        }
                    }
                }
            }
        }
        return OnnxImportResult(imported = imported, skipped = skipped, errors = errors)
    }

    /**
     * Scans shared Download folders for already-downloaded FaceFusion / InSwapper .onnx files
     * so users who already downloaded models from My Dream Women Face Swap can reuse them.
     */
    fun scanSharedDownloads(ctx: Context, overwriteExisting: Boolean = false): OnnxImportResult {
        val roots = linkedSetOf<File>()
        runCatching {
            val dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (dl != null && dl.exists()) {
                roots += dl
                dl.listFiles()?.filter { it.isDirectory }?.forEach { roots += it }
            }
        }
        runCatching {
            ctx.getExternalFilesDir(null)?.let { ext ->
                roots += ext
                ext.listFiles()?.filter { it.isDirectory }?.forEach { roots += it }
            }
        }

        val imported = mutableListOf<String>()
        val errors = mutableListOf<String>()
        val handledSlots = mutableSetOf<OnnxSlot>()

        for (dir in roots) {
            if (!dir.exists() || !dir.isDirectory || !dir.canRead()) continue
            val files = runCatching { dir.listFiles() }.getOrNull() ?: continue
            for (src in files) {
                if (!src.isFile || !src.name.endsWith(".onnx", ignoreCase = true) || src.length() < 1024L) continue
                val slot = inferSlotFromName(src.name) ?: continue
                if (!overwriteExisting && fileFor(ctx, slot) != null) continue
                if (slot in handledSlots) continue

                val validSession = getOrCreateSession(src)
                if (validSession == null) {
                    errors += "${src.name} invalid"
                    continue
                }
                closeCachedSession(src)
                val destName = canonicalDestName(slot, src.name)
                val destDir = slotDir(ctx, slot)
                destDir.listFiles()?.forEach { old ->
                    closeCachedSession(old)
                    old.delete()
                }
                val dest = File(destDir, destName)
                runCatching {
                    src.copyTo(dest, overwrite = true)
                    if (slot == OnnxSlot.INSWAPPER) {
                        File(onnxDir(ctx), EMAP_CACHE_NAME).delete()
                        extractEmap512(ctx, dest)
                    }
                    handledSlots += slot
                    imported += "${slot.label} ($destName)"
                }.onFailure {
                    errors += "${src.name}: ${it.message ?: "copy failed"}"
                }
            }
        }
        return OnnxImportResult(imported = imported, errors = errors)
    }

    fun extractEmap512(ctx: Context, inswapperFile: File): FloatArray? {
        if (!inswapperFile.exists()) return null
        val cache = File(onnxDir(ctx), EMAP_CACHE_NAME)
        if (cache.exists() && cache.length() == EMAP_BYTES.toLong()) {
            return runCatching {
                val out = FloatArray(EMAP_FLOATS)
                ByteBuffer.wrap(cache.readBytes()).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(out)
                out
            }.getOrNull()
        }
        val extracted = runCatching { scanOnnxFor512x512Initializer(inswapperFile) }.getOrNull()
        if (extracted != null && extracted.size == EMAP_FLOATS) {
            runCatching {
                val bb = ByteBuffer.allocate(EMAP_BYTES).order(ByteOrder.LITTLE_ENDIAN)
                bb.asFloatBuffer().put(extracted)
                FileOutputStream(cache).use { it.write(bb.array()) }
            }
        }
        return extracted
    }

    private class ProtoReader(private val input: BufferedInputStream, private val limit: Long) {
        var bytesRead: Long = 0L; private set
        fun isEof(): Boolean = bytesRead >= limit
        private fun readByte(): Int {
            if (bytesRead >= limit) return -1
            val b = input.read()
            if (b >= 0) bytesRead++
            return b
        }
        fun readVarint64(): Long {
            var res = 0L; var shift = 0
            while (shift < 64) {
                val b = readByte()
                if (b < 0) break
                res = res or ((b.toLong() and 0x7FL) shl shift)
                if ((b and 0x80) == 0) break
                shift += 7
            }
            return res
        }
        fun readVarint32(): Int = readVarint64().toInt()
        fun skipBytes(n: Long) {
            var rem = n
            val buf = ByteArray(8192)
            while (rem > 0 && !isEof()) {
                val want = minOf(rem, buf.size.toLong()).toInt()
                val got = input.read(buf, 0, want)
                if (got <= 0) break
                bytesRead += got
                rem -= got
            }
        }
        fun readExact(n: Int): ByteArray {
            val out = ByteArray(n)
            var off = 0
            while (off < n) {
                val got = input.read(out, off, n - off)
                if (got <= 0) break
                bytesRead += got
                off += got
            }
            return out
        }
        fun skipField(wire: Int) {
            when (wire) {
                0 -> readVarint64()
                1 -> skipBytes(8)
                2 -> skipBytes(readVarint64())
                5 -> skipBytes(4)
                else -> skipBytes(limit - bytesRead)
            }
        }
        fun readString(): String {
            val len = readVarint32().coerceIn(0, 4096)
            return String(readExact(len), Charsets.UTF_8)
        }
    }

    private fun scanOnnxFor512x512Initializer(file: File): FloatArray? {
        var named: FloatArray? = null
        var last: FloatArray? = null
        BufferedInputStream(FileInputStream(file), 256 * 1024).use { bis ->
            val r = ProtoReader(bis, file.length())
            while (!r.isEof()) {
                val tag = r.readVarint32()
                if (tag <= 0) break
                val field = tag ushr 3
                val wire = tag and 7
                if (field == 7 && wire == 2) {
                    val gEnd = r.bytesRead + r.readVarint64()
                    while (r.bytesRead < gEnd && !r.isEof()) {
                        val gTag = r.readVarint32()
                        if (gTag <= 0) break
                        val gField = gTag ushr 3
                        val gWire = gTag and 7
                        if (gField == 5 && gWire == 2) {
                            val tLen = r.readVarint64()
                            val hit = parseTensor512(r, tLen)
                            if (hit != null) {
                                last = hit.second
                                val l = hit.first.lowercase()
                                if (l == "buffalo" || l.contains("emap")) named = hit.second
                            }
                        } else {
                            r.skipField(gWire)
                        }
                    }
                } else {
                    r.skipField(wire)
                }
            }
        }
        return named ?: last
    }

    private fun parseTensor512(r: ProtoReader, tLen: Long): Pair<String, FloatArray>? {
        if (tLen < EMAP_BYTES.toLong() || tLen > 1_315_000L) {
            r.skipBytes(tLen); return null
        }
        val tEnd = r.bytesRead + tLen
        val dims = mutableListOf<Long>()
        var name = ""
        var floats: FloatArray? = null
        var cursor = 0
        while (r.bytesRead < tEnd && !r.isEof()) {
            val tag = r.readVarint32()
            if (tag <= 0) break
            val field = tag ushr 3
            val wire = tag and 7
            when (field) {
                1 -> if (wire == 0) dims += r.readVarint64()
                else if (wire == 2) {
                    val end = r.bytesRead + r.readVarint32()
                    while (r.bytesRead < end) dims += r.readVarint64()
                } else r.skipField(wire)
                4 -> if (wire == 2) {
                    val bLen = r.readVarint64()
                    if ((dims.isEmpty() || (dims.size == 2 && dims[0] == 512L && dims[1] == 512L)) &&
                        bLen == EMAP_BYTES.toLong()
                    ) {
                        val raw = r.readExact(EMAP_BYTES)
                        val arr = FloatArray(EMAP_FLOATS)
                        ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(arr)
                        floats = arr
                    } else r.skipBytes(bLen)
                } else if (wire == 5) {
                    if (dims.isEmpty() || (dims.size == 2 && dims[0] == 512L && dims[1] == 512L)) {
                        val arr = floats ?: FloatArray(EMAP_FLOATS).also { floats = it }
                        val raw4 = r.readExact(4)
                        if (cursor < EMAP_FLOATS) {
                            arr[cursor++] = ByteBuffer.wrap(raw4).order(ByteOrder.LITTLE_ENDIAN).float
                        }
                    } else r.skipField(wire)
                } else r.skipField(wire)
                8 -> if (wire == 2) name = r.readString() else r.skipField(wire)
                9 -> if (wire == 2) {
                    val bLen = r.readVarint64()
                    if ((dims.isEmpty() || (dims.size == 2 && dims[0] == 512L && dims[1] == 512L)) &&
                        bLen == EMAP_BYTES.toLong()
                    ) {
                        val raw = r.readExact(EMAP_BYTES)
                        val arr = FloatArray(EMAP_FLOATS)
                        ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(arr)
                        floats = arr
                    } else r.skipBytes(bLen)
                } else r.skipField(wire)
                else -> r.skipField(wire)
            }
        }
        val f = floats ?: return null
        if (dims.size == 2 && dims[0] == 512L && dims[1] == 512L) return name to f
        return null
    }
}
