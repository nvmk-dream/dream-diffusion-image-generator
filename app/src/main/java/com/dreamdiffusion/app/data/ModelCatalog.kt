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
    val defaultSteps: Int = 4,
    val defaultCfg: Float = 1.0f,
    val defaultSampler: String = "euler",
    val defaultScheduler: String = "sgm_uniform",
    @DrawableRes val thumbRes: Int = R.drawable.thumb_realistic_sd15,
    val isCustom: Boolean = false
)

object ModelCatalog {
    const val ID_REALISTIC_SD15 = "realistic_sd15"
    const val ID_SDXL_LIGHTNING = "sdxl_lightning"

    val builtInModels: List<SdModelSpec> = listOf(
        SdModelSpec(
            id = ID_REALISTIC_SD15,
            name = "Realistic SD 1.5",
            subtitle = "Photoreal · runs on any device",
            sizeLabel = "1.9 GB",
            expectedTotalBytes = 1_765_800_000L + 269_484_000L,
            modelFileName = "realisticVisionV60B1_v51HyperVAE-Q8_0.gguf",
            modelUrl = "https://huggingface.co/second-state/Realistic_Vision_V6.0_B1-GGUF/resolve/main/realisticVisionV60B1_v51HyperVAE-Q8_0.gguf",
            loraFileName = "Hyper-SD15-4steps-lora.safetensors",
            loraUrl = "https://huggingface.co/ByteDance/Hyper-SD/resolve/main/Hyper-SD15-4steps-lora.safetensors",
            defaultSteps = 4,
            defaultCfg = 1.0f,
            defaultSampler = "euler",
            defaultScheduler = "sgm_uniform",
            thumbRes = R.drawable.thumb_realistic_sd15
        ),
        SdModelSpec(
            id = ID_SDXL_LIGHTNING,
            name = "SDXL Lightning",
            subtitle = "Fast, all-purpose SDXL",
            sizeLabel = "2.4 GB",
            expectedTotalBytes = 2_585_000_000L,
            modelFileName = "sdxl_lightning_4step.q4_0.gguf",
            modelUrl = "https://huggingface.co/mzwing/SDXL-Lightning-GGUF/resolve/main/sdxl_lightning_4step.q4_0.gguf",
            loraFileName = null,
            loraUrl = null,
            defaultSteps = 4,
            defaultCfg = 1.0f,
            defaultSampler = "euler",
            defaultScheduler = "sgm_uniform",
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

    fun isModelDownloaded(context: Context, spec: SdModelSpec): Boolean {
        val mainFile = getModelFile(context, spec)
        val mainOk = mainFile.exists() && mainFile.length() > 50_000_000L
        if (!mainOk) return false
        val loraFile = getLoraFile(context, spec) ?: return true
        return loraFile.exists() && loraFile.length() > 10_000_000L
    }

    fun hasPartialDownload(context: Context, spec: SdModelSpec): Long {
        val dir = modelsDir(context)
        var bytes = 0L
        val mainFile = File(dir, spec.modelFileName)
        val mainPart = File(dir, "${spec.modelFileName}.part")
        if (mainFile.exists()) bytes += mainFile.length()
        else if (mainPart.exists()) bytes += mainPart.length()

        spec.loraFileName?.let { lf ->
            val loraFile = File(dir, lf)
            val loraPart = File(dir, "$lf.part")
            if (loraFile.exists()) bytes += loraFile.length()
            else if (loraPart.exists()) bytes += loraPart.length()
        }
        return bytes
    }

    fun getAllModels(context: Context): List<SdModelSpec> {
        val knownFiles = builtInModels.flatMap { listOfNotNull(it.modelFileName, it.loraFileName) }.toSet()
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
        File(dir, spec.modelFileName).delete()
        File(dir, "${spec.modelFileName}.part").delete()
        spec.loraFileName?.let {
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
