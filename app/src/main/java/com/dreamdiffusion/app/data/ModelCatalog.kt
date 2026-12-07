package com.dreamdiffusion.app.data

import android.content.Context
import androidx.annotation.DrawableRes
import com.dreamdiffusion.app.R
import java.io.File

data class SdModelSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val sizeLabel: String,
    val expectedTotalBytes: Long,
    val modelFileName: String,
    val modelUrl: String,
    val loraFileName: String? = null,
    val loraUrl: String? = null,
    val legacyLoraFileName: String? = null,
    val taesdFileName: String? = null,
    val taesdUrl: String? = null,
    val defaultSteps: Int = 6,
    val defaultCfg: Float = 1.5f,
    val defaultSampler: String = "lcm",
    val defaultScheduler: String = "lcm",
    val defaultLoraStrength: Float = 0.85f,
    @DrawableRes val thumbRes: Int = R.drawable.thumb_realistic_sd15,
    val isCustom: Boolean = false
)

object ModelCatalog {
    const val ID_REALISTIC_SD15 = "realistic_sd15"
    const val ID_SDXL_LIGHTNING = "sdxl_lightning"
    private const val LEGACY_HYPER_LORA = "Hyper-SD15-4steps-lora.safetensors"

    val builtInModels: List<SdModelSpec> = listOf(
        SdModelSpec(
            id = ID_REALISTIC_SD15,
            name = "Realistic SD 1.5",
            subtitle = "Photoreal · smooth DSLR skin",
            sizeLabel = "1.77 GB",
            expectedTotalBytes = 1_765_800_000L + 134_637_000L + 9_800_000L,
            modelFileName = "realisticVisionV60B1_v51HyperVAE-Q8_0.gguf",
            modelUrl = "https://huggingface.co/second-state/Realistic_Vision_V6.0_B1-GGUF/resolve/main/realisticVisionV60B1_v51HyperVAE-Q8_0.gguf",
            loraFileName = "lcm-lora-sdv1-5.safetensors",
            loraUrl = "https://huggingface.co/latent-consistency/lcm-lora-sdv1-5/resolve/main/pytorch_lora_weights.safetensors",
            legacyLoraFileName = LEGACY_HYPER_LORA,
            taesdFileName = "taesd_sd15.safetensors",
            taesdUrl = "https://huggingface.co/madebyollin/taesd/resolve/main/diffusion_pytorch_model.safetensors",
            defaultSteps = 6,
            defaultCfg = 1.5f,
            defaultSampler = "lcm",
            defaultScheduler = "lcm",
            defaultLoraStrength = 0.85f,
            thumbRes = R.drawable.thumb_realistic_sd15
        ),
        SdModelSpec(
            id = ID_SDXL_LIGHTNING,
            name = "SDXL Lightning",
            subtitle = "Fast, all-purpose SDXL",
            sizeLabel = "2.42 GB",
            expectedTotalBytes = 2_585_000_000L + 9_800_000L,
            modelFileName = "sdxl_lightning_4step.q4_0.gguf",
            modelUrl = "https://huggingface.co/mzwing/SDXL-Lightning-GGUF/resolve/main/sdxl_lightning_4step.q4_0.gguf",
            loraFileName = null,
            loraUrl = null,
            taesdFileName = "taesd_sdxl.safetensors",
            taesdUrl = "https://huggingface.co/madebyollin/taesdxl/resolve/main/diffusion_pytorch_model.safetensors",
            defaultSteps = 4,
            defaultCfg = 1.0f,
            defaultSampler = "euler",
            defaultScheduler = "sgm_uniform",
            defaultLoraStrength = 1.0f,
            thumbRes = R.drawable.thumb_sdxl_lightning
        )
    )

    fun modelsDir(context: Context): File {
        return File(context.getExternalFilesDir(null) ?: context.filesDir, "models").apply {
            if (!exists()) mkdirs()
        }
    }

    fun getModelFile(context: Context, spec: SdModelSpec): File =
        File(modelsDir(context), spec.modelFileName)

    fun getLoraFile(context: Context, spec: SdModelSpec): File? =
        spec.loraFileName?.let { File(modelsDir(context), it) }

    fun getLegacyLoraFile(context: Context, spec: SdModelSpec): File? =
        spec.legacyLoraFileName?.let { File(modelsDir(context), it) }

    fun getTaesdFile(context: Context, spec: SdModelSpec): File? =
        spec.taesdFileName?.let { File(modelsDir(context), it) }

    fun isBaseModelPresent(context: Context, spec: SdModelSpec): Boolean {
        val mainFile = getModelFile(context, spec)
        return mainFile.exists() && mainFile.length() > 50_000_000L
    }

    /** True when the model can generate offline right now (base .gguf present). */
    fun isModelUsable(context: Context, spec: SdModelSpec): Boolean =
        isBaseModelPresent(context, spec)

    /** True when base .gguf is downloaded, plus recommended Fast VAE (TAESD) & smooth LCM LoRA are ready. */
    fun isFastPackComplete(context: Context, spec: SdModelSpec): Boolean {
        if (!isBaseModelPresent(context, spec)) return false
        val loraOk = spec.loraFileName == null ||
            getLoraFile(context, spec)?.let { it.exists() && it.length() > 10_000_000L } == true
        val taesdOk = spec.taesdFileName == null ||
            getTaesdFile(context, spec)?.let { it.exists() && it.length() > 1_000_000L } == true
        return loraOk && taesdOk
    }

    /** Approximate remaining MB needed to add missing Fast VAE (9 MB) / smooth LCM LoRA (128 MB). */
    fun missingFastPackLabel(context: Context, spec: SdModelSpec): String? {
        if (!isBaseModelPresent(context, spec) || isFastPackComplete(context, spec)) return null
        var mb = 0
        if (spec.loraFileName != null && getLoraFile(context, spec)?.let { it.exists() && it.length() > 10_000_000L } != true) {
            mb += 128
        }
        if (spec.taesdFileName != null && getTaesdFile(context, spec)?.let { it.exists() && it.length() > 1_000_000L } != true) {
            mb += 9
        }
        return if (mb > 0) "+$mb MB" else null
    }

    /** Cleans up old 257 MB Hyper-SD LoRA once smooth LCM LoRA is safely installed. */
    fun cleanupLegacyLoraIfUpgraded(context: Context, spec: SdModelSpec) {
        val newLora = getLoraFile(context, spec) ?: return
        val oldLora = getLegacyLoraFile(context, spec) ?: return
        if (newLora.exists() && newLora.length() > 10_000_000L && oldLora.exists()) {
            oldLora.delete()
            File(modelsDir(context), "${oldLora.name}.part").delete()
        }
    }

    fun hasPartialDownload(context: Context, spec: SdModelSpec): Long {
        val dir = modelsDir(context)
        var bytes = 0L
        listOfNotNull(spec.modelFileName, spec.loraFileName, spec.taesdFileName).forEach { name ->
            val f = File(dir, name)
            val part = File(dir, "$name.part")
            if (f.exists()) bytes += f.length()
            else if (part.exists()) bytes += part.length()
        }
        return bytes
    }

    fun getAllModels(context: Context): List<SdModelSpec> {
        val knownFiles = builtInModels.flatMap {
            listOfNotNull(it.modelFileName, it.loraFileName, it.legacyLoraFileName, it.taesdFileName)
        }.toSet()
        val customs = modelsDir(context)
            .listFiles()
            ?.filter { f ->
                f.isFile &&
                    (f.name.endsWith(".gguf", ignoreCase = true) || f.name.endsWith(".safetensors", ignoreCase = true)) &&
                    !f.name.endsWith(".part", ignoreCase = true) &&
                    f.name !in knownFiles &&
                    f.length() > 50_000_000L
            }
            ?.sortedBy { it.name.lowercase() }
            ?.map { f ->
                val gb = f.length() / (1024.0 * 1024.0 * 1024.0)
                SdModelSpec(
                    id = "custom_${f.name}",
                    name = f.nameWithoutExtension.replace('_', ' ').take(28),
                    subtitle = "Imported local model",
                    sizeLabel = String.format("%.2f GB", gb),
                    expectedTotalBytes = f.length(),
                    modelFileName = f.name,
                    modelUrl = "",
                    defaultSteps = 6,
                    defaultCfg = 1.5f,
                    thumbRes = R.drawable.thumb_realistic_sd15,
                    isCustom = true
                )
            }
            .orEmpty()
        return builtInModels + customs
    }

    fun deleteModel(context: Context, spec: SdModelSpec) {
        val dir = modelsDir(context)
        listOfNotNull(spec.modelFileName, spec.loraFileName, spec.legacyLoraFileName, spec.taesdFileName).forEach {
            File(dir, it).delete()
            File(dir, "$it.part").delete()
        }
    }

    fun totalUsedBytes(context: Context): Long {
        return modelsDir(context).listFiles()?.sumOf { if (it.isFile) it.length() else 0L } ?: 0L
    }

    fun formatSize(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        if (gb >= 1.0) return String.format("%.2f GB", gb)
        val mb = bytes / (1024.0 * 1024.0)
        return String.format("%.0f MB", mb)
    }
}
