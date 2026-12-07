package com.dreamdiffusion.app.data

import android.content.Context

data class ResolutionPreset(
    val label: String,
    val width: Int,
    val height: Int
)

data class StudioSettings(
    val selectedModelId: String = ModelCatalog.ID_REALISTIC_SD15,
    val width: Int = 512,
    val height: Int = 512,
    val steps: Int = 4,
    val cfgScale: Float = 1.0f,
    val seedText: String = "-1",
    val negativePrompt: String = "blurry, deformed, extra fingers, bad anatomy, watermark, low quality",
    val sampler: String = "euler",
    val scheduler: String = "sgm_uniform",
    val img2ImgStrength: Float = 0.55f,
    val autoEnhancePrompt: Boolean = false,
    val threads: Int = 4
) {
    val parsedSeed: Long
        get() = seedText.trim().toLongOrNull() ?: -1L
}

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("dream_diffusion_prefs", Context.MODE_PRIVATE)

    fun load(defaultThreads: Int): StudioSettings {
        return StudioSettings(
            selectedModelId = prefs.getString("selected_model_id", ModelCatalog.ID_REALISTIC_SD15) ?: ModelCatalog.ID_REALISTIC_SD15,
            width = prefs.getInt("width", 512),
            height = prefs.getInt("height", 512),
            steps = prefs.getInt("steps", 4),
            cfgScale = prefs.getFloat("cfg_scale", 1.0f),
            seedText = prefs.getString("seed_text", "-1") ?: "-1",
            negativePrompt = prefs.getString(
                "negative_prompt",
                "blurry, deformed, extra fingers, bad anatomy, watermark, low quality"
            ) ?: "",
            sampler = prefs.getString("sampler", "euler") ?: "euler",
            scheduler = prefs.getString("scheduler", "sgm_uniform") ?: "sgm_uniform",
            img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f),
            autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
            threads = prefs.getInt("threads", defaultThreads).coerceIn(2, 8)
        )
    }

    fun save(s: StudioSettings) {
        prefs.edit()
            .putString("selected_model_id", s.selectedModelId)
            .putInt("width", s.width)
            .putInt("height", s.height)
            .putInt("steps", s.steps)
            .putFloat("cfg_scale", s.cfgScale)
            .putString("seed_text", s.seedText)
            .putString("negative_prompt", s.negativePrompt)
            .putString("sampler", s.sampler)
            .putString("scheduler", s.scheduler)
            .putFloat("img2img_strength", s.img2ImgStrength)
            .putBoolean("auto_enhance_prompt", s.autoEnhancePrompt)
            .putInt("threads", s.threads)
            .apply()
    }

    companion object {
        val resolutionPresets = listOf(
            ResolutionPreset("256×256", 256, 256),
            ResolutionPreset("512×512", 512, 512),
            ResolutionPreset("512×680 (3:4)", 512, 680)
        )
        val stepPresets = listOf(4, 6, 8, 12)
        val samplerPresets = listOf("euler", "euler_a", "lcm", "dpm++2m", "tcd")
    }
}
