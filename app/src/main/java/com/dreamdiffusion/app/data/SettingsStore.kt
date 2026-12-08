package com.dreamdiffusion.app.data

import android.content.Context

data class ResolutionPreset(
    val label: String,
    val width: Int,
    val height: Int
)

data class StudioSettings(
    val selectedModelId: String = ModelCatalog.defaultModelIdForDevice,
    val width: Int = 512,
    val height: Int = 512,
    val steps: Int = 22,
    val cfgScale: Float = 5.0f,
    val seedText: String = "-1",
    val negativePrompt: String = SettingsStore.DEFAULT_PHOTO_NEGATIVE_PROMPT,
    val scheduler: String = "dpm_sde_karras",
    val img2ImgStrength: Float = 0.55f,
    val autoEnhancePrompt: Boolean = false,
    val useOpenCl: Boolean = false
) {
    val parsedSeed: Long
        get() = seedText.trim().toLongOrNull() ?: -1L

    /** Alias kept for UI compatibility with compact pill labels. */
    val sampler: String
        get() = scheduler
}

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("dream_diffusion_prefs", Context.MODE_PRIVATE)

    fun load(): StudioSettings {
        val version = prefs.getInt("prefs_version", 1)
        // One-time migration to v2.0.12 natural photographic defaults (preserves user's selected v2 model!)
        if (version < 4) {
            val savedId = if (version >= 3) {
                prefs.getString("selected_model_id", ModelCatalog.defaultModelIdForDevice)
                    ?: ModelCatalog.defaultModelIdForDevice
            } else {
                ModelCatalog.defaultModelIdForDevice
            }
            val isHyper = savedId == ModelCatalog.ID_RV_HYPER_NPU
            val migrated = StudioSettings(
                selectedModelId = savedId,
                width = 512,
                height = 512,
                steps = if (isHyper) 10 else 22,
                cfgScale = if (isHyper) 2.0f else 5.0f,
                seedText = "-1",
                negativePrompt = DEFAULT_PHOTO_NEGATIVE_PROMPT,
                scheduler = "dpm_sde_karras",
                img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f).coerceIn(0.1f, 0.95f),
                autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
                useOpenCl = prefs.getBoolean("use_opencl", false)
            )
            save(migrated)
            return migrated
        }
        return StudioSettings(
            selectedModelId = prefs.getString("selected_model_id", ModelCatalog.defaultModelIdForDevice)
                ?: ModelCatalog.defaultModelIdForDevice,
            width = prefs.getInt("width", 512),
            height = prefs.getInt("height", 512),
            steps = prefs.getInt("steps", 22).coerceIn(1, 50),
            cfgScale = prefs.getFloat("cfg_scale", 5.0f).coerceIn(1.0f, 20.0f),
            seedText = prefs.getString("seed_text", "-1") ?: "-1",
            negativePrompt = prefs.getString("negative_prompt", DEFAULT_PHOTO_NEGATIVE_PROMPT) ?: "",
            scheduler = prefs.getString("scheduler", "dpm_sde_karras") ?: "dpm_sde_karras",
            img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f).coerceIn(0.1f, 0.95f),
            autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
            useOpenCl = prefs.getBoolean("use_opencl", false)
        )
    }

    fun save(s: StudioSettings) {
        prefs.edit()
            .putInt("prefs_version", 4)
            .putString("selected_model_id", s.selectedModelId)
            .putInt("width", s.width)
            .putInt("height", s.height)
            .putInt("steps", s.steps)
            .putFloat("cfg_scale", s.cfgScale)
            .putString("seed_text", s.seedText)
            .putString("negative_prompt", s.negativePrompt)
            .putString("scheduler", s.scheduler)
            .putFloat("img2img_strength", s.img2ImgStrength)
            .putBoolean("auto_enhance_prompt", s.autoEnhancePrompt)
            .putBoolean("use_opencl", s.useOpenCl)
            .apply()
    }

    companion object {
        const val DEFAULT_PHOTO_NEGATIVE_PROMPT =
            "painting, oil painting, digital art, illustration, 3d render, cgi, semi-realistic, anime, cartoon, sketch, drawing, airbrushed, plastic skin, overly smooth skin, wax figure, doll, over-processed, hdr look, deformed, bad anatomy, bad hands, extra fingers, blurry, watermark, text, low quality"

        val resolutionPresets = listOf(
            ResolutionPreset("512×512 (Fast NPU)", 512, 512),
            ResolutionPreset("384×512 (CPU)", 384, 512),
            ResolutionPreset("512×640 (CPU)", 512, 640)
        )
        val stepPresets = listOf(10, 16, 22, 28)
        val schedulerPresets = listOf(
            "dpm_sde_karras" to "DPM++ SDE Karras",
            "dpm_karras" to "DPM++ 2M Karras",
            "euler_a" to "Euler A",
            "euler_a_karras" to "Euler A Karras",
            "dpm" to "DPM++ 2M",
            "euler" to "Euler",
            "lcm" to "LCM"
        )
    }
}
