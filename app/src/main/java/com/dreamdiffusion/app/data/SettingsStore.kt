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
    val steps: Int = 6,
    val cfgScale: Float = 1.5f,
    val seedText: String = "-1",
    val negativePrompt: String = "blurry, deformed, harsh freckles, oversharpened, extra fingers, bad anatomy, watermark, low quality",
    val sampler: String = "lcm",
    val scheduler: String = "lcm",
    val loraStrength: Float = 0.85f,
    val img2ImgStrength: Float = 0.55f,
    val autoEnhancePrompt: Boolean = false,
    val fastVaeTaesd: Boolean = true,
    val vaeTiling: Boolean = false,
    val backend: String = "auto",
    val threads: Int = 4
) {
    val parsedSeed: Long
        get() = seedText.trim().toLongOrNull() ?: -1L
}

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("dream_diffusion_prefs", Context.MODE_PRIVATE)

    fun load(defaultThreads: Int): StudioSettings {
        val version = prefs.getInt("prefs_version", 1)
        val selectedId = prefs.getString("selected_model_id", ModelCatalog.ID_REALISTIC_SD15)
            ?: ModelCatalog.ID_REALISTIC_SD15

        // One-time migration from v1.0.0 slow/burnt defaults to v1.1.0 fast smooth defaults
        if (version < 2) {
            val isSd15 = selectedId == ModelCatalog.ID_REALISTIC_SD15
            val migrated = StudioSettings(
                selectedModelId = selectedId,
                width = prefs.getInt("width", 512),
                height = prefs.getInt("height", 512),
                steps = if (isSd15) 6 else 4,
                cfgScale = if (isSd15) 1.5f else 1.0f,
                seedText = prefs.getString("seed_text", "-1") ?: "-1",
                negativePrompt = "blurry, deformed, harsh freckles, oversharpened, extra fingers, bad anatomy, watermark, low quality",
                sampler = if (isSd15) "lcm" else "euler",
                scheduler = if (isSd15) "lcm" else "sgm_uniform",
                loraStrength = 0.85f,
                img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f),
                autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
                fastVaeTaesd = true,
                vaeTiling = false,
                backend = "auto",
                threads = prefs.getInt("threads", defaultThreads).coerceIn(2, 8)
            )
            save(migrated)
            return migrated
        }

        return StudioSettings(
            selectedModelId = selectedId,
            width = prefs.getInt("width", 512),
            height = prefs.getInt("height", 512),
            steps = prefs.getInt("steps", 6),
            cfgScale = prefs.getFloat("cfg_scale", 1.5f),
            seedText = prefs.getString("seed_text", "-1") ?: "-1",
            negativePrompt = prefs.getString(
                "negative_prompt",
                "blurry, deformed, harsh freckles, oversharpened, extra fingers, bad anatomy, watermark, low quality"
            ) ?: "",
            sampler = prefs.getString("sampler", "lcm") ?: "lcm",
            scheduler = prefs.getString("scheduler", "lcm") ?: "lcm",
            loraStrength = prefs.getFloat("lora_strength", 0.85f).coerceIn(0.4f, 1.0f),
            img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f),
            autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
            fastVaeTaesd = prefs.getBoolean("fast_vae_taesd", true),
            vaeTiling = prefs.getBoolean("vae_tiling", false),
            backend = prefs.getString("backend", "auto") ?: "auto",
            threads = prefs.getInt("threads", defaultThreads).coerceIn(2, 8)
        )
    }

    fun save(s: StudioSettings) {
        prefs.edit()
            .putInt("prefs_version", 2)
            .putString("selected_model_id", s.selectedModelId)
            .putInt("width", s.width)
            .putInt("height", s.height)
            .putInt("steps", s.steps)
            .putFloat("cfg_scale", s.cfgScale)
            .putString("seed_text", s.seedText)
            .putString("negative_prompt", s.negativePrompt)
            .putString("sampler", s.sampler)
            .putString("scheduler", s.scheduler)
            .putFloat("lora_strength", s.loraStrength)
            .putFloat("img2img_strength", s.img2ImgStrength)
            .putBoolean("auto_enhance_prompt", s.autoEnhancePrompt)
            .putBoolean("fast_vae_taesd", s.fastVaeTaesd)
            .putBoolean("vae_tiling", s.vaeTiling)
            .putString("backend", s.backend)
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
        val samplerPresets = listOf("lcm", "tcd", "euler", "euler_a", "dpm++2m")
        val backendPresets = listOf("auto" to "Auto (GPU)", "vulkan" to "Vulkan GPU", "cpu" to "CPU")
    }
}
