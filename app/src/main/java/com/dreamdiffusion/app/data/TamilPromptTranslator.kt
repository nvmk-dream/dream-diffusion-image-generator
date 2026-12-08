package com.dreamdiffusion.app.data

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await

/**
 * 100% on-device offline Tamil (தமிழ்) -> English prompt translator powered by Google ML Kit.
 * Downloads a one-time ~30 MB language pack on first use; works completely offline afterward.
 */
object TamilPromptTranslator {
    @Volatile
    private var cachedTranslator: Translator? = null

    private fun getTranslator(): Translator {
        cachedTranslator?.let { return it }
        synchronized(this) {
            cachedTranslator?.let { return it }
            val opts = TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.TAMIL)
                .setTargetLanguage(TranslateLanguage.ENGLISH)
                .build()
            return Translation.getClient(opts).also { cachedTranslator = it }
        }
    }

    /** Returns true if text contains any Unicode Tamil character (U+0B80..U+0BFF). */
    fun containsTamil(text: String): Boolean {
        for (ch in text) {
            if (ch in '\u0B80'..'\u0BFF') return true
        }
        return false
    }

    suspend fun isModelDownloaded(): Boolean {
        return try {
            val taModel = TranslateRemoteModel.Builder(TranslateLanguage.TAMIL).build()
            RemoteModelManager.getInstance().isModelDownloaded(taModel).await()
        } catch (_: Throwable) {
            false
        }
    }

    suspend fun downloadModelIfNeeded(onStatus: (String) -> Unit = {}): Boolean {
        val already = isModelDownloaded()
        if (!already) {
            onStatus("Downloading offline Tamil pack (~30 MB)…")
        }
        // Allow both Wi-Fi and mobile data so users on 4G/5G aren't blocked.
        val conditions = DownloadConditions.Builder().build()
        getTranslator().downloadModelIfNeeded(conditions).await()
        return true
    }

    suspend fun translateToEnglish(
        input: String,
        onStatus: (String) -> Unit = {}
    ): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || !containsTamil(trimmed)) return trimmed

        val already = isModelDownloaded()
        if (!already) {
            onStatus("Downloading Tamil pack (~30 MB)…")
        }
        val conditions = DownloadConditions.Builder().build()
        val translator = getTranslator()
        translator.downloadModelIfNeeded(conditions).await()

        onStatus("Translating Tamil → English…")
        val translated = translator.translate(trimmed).await().trim()
        return translated.ifBlank { trimmed }
    }

    suspend fun deleteModel() {
        try {
            val taModel = TranslateRemoteModel.Builder(TranslateLanguage.TAMIL).build()
            RemoteModelManager.getInstance().deleteDownloadedModel(taModel).await()
        } catch (_: Throwable) {
        }
    }

    fun close() {
        synchronized(this) {
            try {
                cachedTranslator?.close()
            } catch (_: Throwable) {
            }
            cachedTranslator = null
        }
    }
}
