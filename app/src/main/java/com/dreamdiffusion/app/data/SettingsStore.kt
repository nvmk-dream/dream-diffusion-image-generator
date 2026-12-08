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
    val steps: Int = 20,
    val cfgScale: Float = 7.0f,
    val seedText: String = "-1",
    val negativePrompt: String = "lowres, bad anatomy, bad hands, text, error, missing fingers, extra digit, cropped, worst quality, low quality, jpeg artifacts, watermark, blurry, deformed",
    val scheduler: String = "dpm_karras",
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
        // One-time migration from v1.x GGUF defaults to v2.0 QNN NPU / MNN CPU defaults
        if (version < 3) {
            val migrated = StudioSettings(
                selectedModelId = ModelCatalog.defaultModelIdForDevice,
                width = 512,
                height = 512,
                steps = 20,
                cfgScale = 7.0f,
                seedText = "-1",
                negativePrompt = "lowres, bad anatomy, bad hands, text, error, missing fingers, extra digit, cropped, worst quality, low quality, jpeg artifacts, watermark, blurry, deformed",
                scheduler = "dpm_karras",
                img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f).coerceIn(0.1f, 0.95f),
                autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
                useOpenCl = false
            )
            save(migrated)
            return migrated
        }
        return StudioSettings(
            selectedModelId = prefs.getString("selected_model_id", ModelCatalog.defaultModelIdForDevice)
                ?: ModelCatalog.defaultModelIdForDevice,
            width = prefs.getInt("width", 512),
            height = prefs.getInt("height", 512),
            steps = prefs.getInt("steps", 20).coerceIn(1, 50),
            cfgScale = prefs.getFloat("cfg_scale", 7.0f).coerceIn(1.0f, 20.0f),
            seedText = prefs.getString("seed_text", "-1") ?: "-1",
            negativePrompt = prefs.getString(
                "negative_prompt",
                "lowres, bad anatomy, bad hands, text, error, missing fingers, extra digit, cropped, worst quality, low quality, jpeg artifacts, watermark, blurry, deformed"
            ) ?: "",
            scheduler = prefs.getString("scheduler", "dpm_karras") ?: "dpm_karras",
            img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f).coerceIn(0.1f, 0.95f),
            autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
            useOpenCl = prefs.getBoolean("use_opencl", false)
        )
    }

    fun save(s: StudioSettings) {
        prefs.edit()
            .putInt("prefs_version", 3)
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
        val resolutionPresets = listOf(
            ResolutionPreset("512×512 (Fast NPU)", 512, 512),
            ResolutionPreset("384×512 (CPU)", 384, 512),
            ResolutionPreset("512×640 (CPU)", 512, 640)
        )
        val stepPresets = listOf(12, 16, 20, 28)
        val schedulerPresets = listOf(
            "dpm_karras" to "DPM++ 2M Karras",
            "dpm" to "DPM++ 2M",
            "euler_a" to "Euler A",
            "euler_a_karras" to "Euler A Karras",
            "euler" to "Euler",
            "dpm_sde_karras" to "DPM++ SDE Karras",
            "lcm" to "LCM"
        )
    }
}
