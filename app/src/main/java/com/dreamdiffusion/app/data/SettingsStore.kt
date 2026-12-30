package com.dreamdiffusion.app.data

import android.content.Context

data class ResolutionPreset(
    val label: String,
    val width: Int,
    val height: Int
)

enum class CloudProvider(val id: String, val label: String) {
    AI_HORDE("ai_horde", "AI Horde (No NSFW Filter)"),
    CLOUDFLARE("cloudflare", "Cloudflare HD");

    companion object {
        fun fromId(raw: String?): CloudProvider =
            entries.firstOrNull { it.id == raw } ?: AI_HORDE
    }
}

data class StudioSettings(
    val selectedModelId: String = ModelCatalog.defaultModelIdForDevice,
    val width: Int = 512,
    val height: Int = ModelCatalog.defaultLocalHeightForDevice,
    val steps: Int = 22,
    val cfgScale: Float = 5.0f,
    val seedText: String = "-1",
    val negativePrompt: String = SettingsStore.DEFAULT_PHOTO_NEGATIVE_PROMPT,
    val scheduler: String = "dpm_sde_karras",
    val img2ImgStrength: Float = 0.55f,
    val autoEnhancePrompt: Boolean = false,
    val useOpenCl: Boolean = false,
    val autoFaceDetailer: Boolean = true,
    val autoHandDetailer: Boolean = true,
    val faceDetailerSteps: Int = 12,
    val faceDetailerStrength: Float = 0.38f,
    val useCloudEngine: Boolean = false,
    val cloudProvider: CloudProvider = CloudProvider.AI_HORDE,
    val cloudflareAccountId: String = "",
    val cloudflareApiToken: String = "",
    val cloudModelId: String = CloudflareAiClient.DEFAULT_MODEL_ID,
    val cloudWidth: Int = 768,
    val cloudHeight: Int = 1024,
    val cloudSteps: Int = 6,
    val aiHordeApiKey: String = "",
    val aiHordeModelId: String = AiHordeClient.DEFAULT_MODEL_ID,
    val aiHordeWidth: Int = 512,
    val aiHordeHeight: Int = 768,
    val aiHordeSteps: Int = 24,
    val autoFaceSwap: Boolean = false,
    val faceSwapCharId: String = "kiruthika",
    val faceSwapCharName: String = "கிருத்திகா",
    val faceSwapAvatarUrl: String = "",
    val faceSwapUseMirror: Boolean = false,
    val faceSwapPreferInswapper: Boolean = true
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
        if (version < 4) {
            val savedId = if (version >= 3) {
                prefs.getString("selected_model_id", ModelCatalog.defaultModelIdForDevice)
                    ?: ModelCatalog.defaultModelIdForDevice
            } else {
                ModelCatalog.defaultModelIdForDevice
            }
            val isHyper = savedId == ModelCatalog.ID_RV_HYPER_NPU
            val defaultH = if (ModelCatalog.isNpuModelId(savedId)) 512 else 768
            val migrated = StudioSettings(
                selectedModelId = savedId,
                width = 512,
                height = defaultH,
                steps = if (isHyper) 10 else 22,
                cfgScale = if (isHyper) 2.0f else 5.0f,
                seedText = "-1",
                negativePrompt = DEFAULT_PHOTO_NEGATIVE_PROMPT,
                scheduler = "dpm_sde_karras",
                img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f).coerceIn(0.1f, 0.95f),
                autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
                useOpenCl = prefs.getBoolean("use_opencl", false),
                autoFaceDetailer = true,
                autoHandDetailer = true,
                faceDetailerSteps = 12,
                faceDetailerStrength = 0.38f,
                cloudWidth = 768,
                cloudHeight = 1024,
                aiHordeWidth = 512,
                aiHordeHeight = 768
            )
            save(migrated)
            return migrated
        }
        val rawNeg = prefs.getString("negative_prompt", DEFAULT_PHOTO_NEGATIVE_PROMPT) ?: ""
        if (version == 4) {
            val updatedNeg = appendMissingFaceGuards(rawNeg)
            val upgraded = StudioSettings(
                selectedModelId = prefs.getString("selected_model_id", ModelCatalog.defaultModelIdForDevice)
                    ?: ModelCatalog.defaultModelIdForDevice,
                width = prefs.getInt("width", 512),
                height = prefs.getInt("height", 512),
                steps = prefs.getInt("steps", 22).coerceIn(1, 50),
                cfgScale = prefs.getFloat("cfg_scale", 5.0f).coerceIn(1.0f, 20.0f),
                seedText = prefs.getString("seed_text", "-1") ?: "-1",
                negativePrompt = updatedNeg,
                scheduler = prefs.getString("scheduler", "dpm_sde_karras") ?: "dpm_sde_karras",
                img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f).coerceIn(0.1f, 0.95f),
                autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
                useOpenCl = prefs.getBoolean("use_opencl", false),
                autoFaceDetailer = true,
                autoHandDetailer = true,
                faceDetailerSteps = 12,
                faceDetailerStrength = 0.38f,
                cloudWidth = 768,
                cloudHeight = 1024
            )
            save(upgraded)
            return upgraded
        }
        if (version == 5) {
            val upgraded = StudioSettings(
                selectedModelId = prefs.getString("selected_model_id", ModelCatalog.defaultModelIdForDevice)
                    ?: ModelCatalog.defaultModelIdForDevice,
                width = prefs.getInt("width", 512),
                height = prefs.getInt("height", 512),
                steps = prefs.getInt("steps", 22).coerceIn(1, 50),
                cfgScale = prefs.getFloat("cfg_scale", 5.0f).coerceIn(1.0f, 20.0f),
                seedText = prefs.getString("seed_text", "-1") ?: "-1",
                negativePrompt = rawNeg,
                scheduler = prefs.getString("scheduler", "dpm_sde_karras") ?: "dpm_sde_karras",
                img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f).coerceIn(0.1f, 0.95f),
                autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
                useOpenCl = prefs.getBoolean("use_opencl", false),
                autoFaceDetailer = true,
                autoHandDetailer = true,
                faceDetailerSteps = 12,
                faceDetailerStrength = prefs.getFloat("face_detailer_strength", 0.38f).coerceIn(0.25f, 0.55f),
                cloudWidth = 768,
                cloudHeight = 1024
            )
            save(upgraded)
            return upgraded
        }
        val selectedId = prefs.getString("selected_model_id", ModelCatalog.defaultModelIdForDevice)
            ?: ModelCatalog.defaultModelIdForDevice
        val isNpu = ModelCatalog.isNpuModelId(selectedId)
        val rawW = prefs.getInt("width", 512)
        val rawH = prefs.getInt("height", if (isNpu) 512 else 768)
        val rawCloudW = prefs.getInt("cf_width", 768).coerceIn(256, 2048)
        val rawCloudH = prefs.getInt("cf_height", 1024).coerceIn(256, 2048)
        val rawHordeW = prefs.getInt("horde_width", 512).coerceIn(256, 1280)
        val rawHordeH = prefs.getInt("horde_height", 768).coerceIn(256, 1280)

        if (version == 6) {
            val upgraded = StudioSettings(
                selectedModelId = selectedId,
                width = rawW,
                height = if (!isNpu && rawW == 512 && rawH == 512) 768 else rawH,
                steps = prefs.getInt("steps", 22).coerceIn(1, 50),
                cfgScale = prefs.getFloat("cfg_scale", 5.0f).coerceIn(1.0f, 20.0f),
                seedText = prefs.getString("seed_text", "-1") ?: "-1",
                negativePrompt = rawNeg,
                scheduler = prefs.getString("scheduler", "dpm_sde_karras") ?: "dpm_sde_karras",
                img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f).coerceIn(0.1f, 0.95f),
                autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
                useOpenCl = prefs.getBoolean("use_opencl", false),
                autoFaceDetailer = true,
                autoHandDetailer = true,
                faceDetailerSteps = prefs.getInt("face_detailer_steps", 12).coerceIn(6, 28),
                faceDetailerStrength = prefs.getFloat("face_detailer_strength", 0.38f).coerceIn(0.25f, 0.55f),
                useCloudEngine = prefs.getBoolean("use_cloud_engine", false),
                cloudProvider = CloudProvider.fromId(prefs.getString("cloud_provider", CloudProvider.AI_HORDE.id)),
                cloudflareAccountId = prefs.getString("cf_account_id", "") ?: "",
                cloudflareApiToken = prefs.getString("cf_api_token", "") ?: "",
                cloudModelId = prefs.getString("cf_model_id", CloudflareAiClient.DEFAULT_MODEL_ID)
                    ?: CloudflareAiClient.DEFAULT_MODEL_ID,
                cloudWidth = if (rawCloudW == 1024 && rawCloudH == 1024) 768 else rawCloudW,
                cloudHeight = if (rawCloudW == 1024 && rawCloudH == 1024) 1024 else rawCloudH,
                cloudSteps = prefs.getInt("cf_steps", 6).coerceIn(1, 30),
                aiHordeApiKey = prefs.getString("horde_api_key", "") ?: "",
                aiHordeModelId = prefs.getString("horde_model_id", AiHordeClient.DEFAULT_MODEL_ID)
                    ?: AiHordeClient.DEFAULT_MODEL_ID,
                aiHordeWidth = rawHordeW,
                aiHordeHeight = if (rawHordeW == 512 && rawHordeH == 512) 768 else rawHordeH,
                aiHordeSteps = prefs.getInt("horde_steps", 24).coerceIn(10, 50)
            )
            save(upgraded)
            return upgraded
        }

        return StudioSettings(
            selectedModelId = selectedId,
            width = rawW,
            height = rawH,
            steps = prefs.getInt("steps", 22).coerceIn(1, 50),
            cfgScale = prefs.getFloat("cfg_scale", 5.0f).coerceIn(1.0f, 20.0f),
            seedText = prefs.getString("seed_text", "-1") ?: "-1",
            negativePrompt = if (rawNeg.trim() == LEGACY_DEFAULT_PHOTO_NEGATIVE_PROMPT) DEFAULT_PHOTO_NEGATIVE_PROMPT else rawNeg,
            scheduler = prefs.getString("scheduler", "dpm_sde_karras") ?: "dpm_sde_karras",
            img2ImgStrength = prefs.getFloat("img2img_strength", 0.55f).coerceIn(0.1f, 0.95f),
            autoEnhancePrompt = prefs.getBoolean("auto_enhance_prompt", false),
            useOpenCl = prefs.getBoolean("use_opencl", false),
            autoFaceDetailer = prefs.getBoolean("auto_face_detailer", true),
            autoHandDetailer = prefs.getBoolean("auto_hand_detailer", true),
            faceDetailerSteps = prefs.getInt("face_detailer_steps", 12).coerceIn(6, 28),
            faceDetailerStrength = prefs.getFloat("face_detailer_strength", 0.38f).coerceIn(0.25f, 0.55f),
            useCloudEngine = prefs.getBoolean("use_cloud_engine", false),
            cloudProvider = CloudProvider.fromId(prefs.getString("cloud_provider", CloudProvider.AI_HORDE.id)),
            cloudflareAccountId = prefs.getString("cf_account_id", "") ?: "",
            cloudflareApiToken = prefs.getString("cf_api_token", "") ?: "",
            cloudModelId = prefs.getString("cf_model_id", CloudflareAiClient.DEFAULT_MODEL_ID)
                ?: CloudflareAiClient.DEFAULT_MODEL_ID,
            cloudWidth = rawCloudW,
            cloudHeight = rawCloudH,
            cloudSteps = prefs.getInt("cf_steps", 6).coerceIn(1, 30),
            aiHordeApiKey = prefs.getString("horde_api_key", "") ?: "",
            aiHordeModelId = prefs.getString("horde_model_id", AiHordeClient.DEFAULT_MODEL_ID)
                ?: AiHordeClient.DEFAULT_MODEL_ID,
            aiHordeWidth = rawHordeW,
            aiHordeHeight = rawHordeH,
            aiHordeSteps = prefs.getInt("horde_steps", 24).coerceIn(10, 50),
            autoFaceSwap = prefs.getBoolean("auto_face_swap", false),
            faceSwapCharId = prefs.getString("face_swap_char_id", "kiruthika")?.takeIf { it.isNotBlank() } ?: "kiruthika",
            faceSwapCharName = prefs.getString("face_swap_char_name", "கிருத்திகா")?.takeIf { it.isNotBlank() } ?: "கிருத்திகா",
            faceSwapAvatarUrl = prefs.getString("face_swap_avatar_url", "") ?: "",
            faceSwapUseMirror = prefs.getBoolean("face_swap_use_mirror", false),
            faceSwapPreferInswapper = prefs.getBoolean("face_swap_prefer_inswapper", true)
        )
    }

    fun save(s: StudioSettings) {
        prefs.edit()
            .putInt("prefs_version", 7)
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
            .putBoolean("auto_face_detailer", s.autoFaceDetailer)
            .putBoolean("auto_hand_detailer", s.autoHandDetailer)
            .putInt("face_detailer_steps", s.faceDetailerSteps.coerceIn(6, 28))
            .putFloat("face_detailer_strength", s.faceDetailerStrength)
            .putBoolean("use_cloud_engine", s.useCloudEngine)
            .putString("cloud_provider", s.cloudProvider.id)
            .putString("cf_account_id", CloudflareAiClient.extractAccountId(s.cloudflareAccountId))
            .putString("cf_api_token", s.cloudflareApiToken.trim())
            .putString("cf_model_id", s.cloudModelId)
            .putInt("cf_width", s.cloudWidth.coerceIn(256, 2048))
            .putInt("cf_height", s.cloudHeight.coerceIn(256, 2048))
            .putInt("cf_steps", s.cloudSteps.coerceIn(1, 30))
            .putString("horde_api_key", s.aiHordeApiKey.trim())
            .putString("horde_model_id", s.aiHordeModelId)
            .putInt("horde_width", s.aiHordeWidth.coerceIn(256, 1280))
            .putInt("horde_height", s.aiHordeHeight.coerceIn(256, 1280))
            .putInt("horde_steps", s.aiHordeSteps.coerceIn(10, 50))
            .putBoolean("auto_face_swap", s.autoFaceSwap)
            .putString("face_swap_char_id", s.faceSwapCharId)
            .putString("face_swap_char_name", s.faceSwapCharName)
            .putString("face_swap_avatar_url", s.faceSwapAvatarUrl)
            .putBoolean("face_swap_use_mirror", s.faceSwapUseMirror)
            .putBoolean("face_swap_prefer_inswapper", s.faceSwapPreferInswapper)
            .apply()
    }

    fun isAutoEmbeddingSeeded(): Boolean = prefs.getBoolean("auto_emb_seeded_v2", false)

    fun markAutoEmbeddingSeeded() {
        prefs.edit().putBoolean("auto_emb_seeded_v2", true).apply()
    }

    private fun appendMissingFaceGuards(base: String): String {
        val clean = base.trim()
        if (clean.isEmpty()) return DEFAULT_PHOTO_NEGATIVE_PROMPT
        val lower = clean.lowercase()
        val guards = listOf(
            "asymmetric eyes",
            "cross-eyed",
            "deformed eyes",
            "blurry face",
            "distorted mouth"
        ).filter { it !in lower }
        return if (guards.isEmpty()) clean else "$clean, ${guards.joinToString(", ")}"
    }

    companion object {
        private const val LEGACY_DEFAULT_PHOTO_NEGATIVE_PROMPT =
            "painting, oil painting, digital art, illustration, 3d render, cgi, semi-realistic, anime, cartoon, sketch, drawing, airbrushed, plastic skin, overly smooth skin, wax figure, doll, over-processed, hdr look, deformed, bad anatomy, bad hands, extra fingers, asymmetric eyes, cross-eyed, deformed eyes, bad pupils, blurry face, melted face, distorted mouth, blurry, watermark, text, low quality"
        const val DEFAULT_PHOTO_NEGATIVE_PROMPT =
            "painting, illustration, 3d render, anime, cartoon, cgi, plastic skin, deformed, bad anatomy, bad hands, extra fingers, asymmetric eyes, blurry face, blurry, watermark, text, low quality"

        val resolutionPresets = listOf(
            ResolutionPreset("512×512 (Fast NPU)", 512, 512),
            ResolutionPreset("384×512 (CPU)", 384, 512),
            ResolutionPreset("512×640 (CPU)", 512, 640),
            ResolutionPreset("512×768 (CPU Portrait)", 512, 768),
            ResolutionPreset("768×512 (CPU Wide)", 768, 512),
            ResolutionPreset("768×768 (CPU HD)", 768, 768)
        )

        val cloudResolutionPresets = listOf(
            ResolutionPreset("768×1024 (Portrait HD)", 768, 1024),
            ResolutionPreset("1024×1024 (Square HD)", 1024, 1024),
            ResolutionPreset("896×1152 (Full Body HD)", 896, 1152),
            ResolutionPreset("1024×768 (Wide HD)", 1024, 768)
        )

        val hordeResolutionPresets = listOf(
            ResolutionPreset("512×768 (Portrait Free)", 512, 768),
            ResolutionPreset("512×512 (Fast Free)", 512, 512),
            ResolutionPreset("768×1024 (SDXL Portrait)", 768, 1024),
            ResolutionPreset("1024×1024 (SDXL HD)", 1024, 1024),
            ResolutionPreset("768×512 (Wide)", 768, 512)
        )

        val stepPresets = listOf(10, 16, 22, 28)
        val faceStepPresets = listOf(8, 10, 12, 16, 20)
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
