package com.dreamdiffusion.app.data

import android.content.Context
import androidx.annotation.DrawableRes
import com.dreamdiffusion.app.R
import com.dreamdiffusion.app.engine.LocalDreamEngine
import java.io.File

data class SdModelSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val sizeLabel: String,
    val expectedTotalBytes: Long,
    val zipFileName: String,
    val downloadUrl: String,
    val isNpu: Boolean,
    val defaultSteps: Int = 22,
    val defaultCfg: Float = 5.0f,
    val defaultScheduler: String = "dpm_sde_karras",
    @DrawableRes val thumbRes: Int = R.drawable.thumb_realistic_sd15,
    val isCustom: Boolean = false
) {
    val backendType: String
        get() = if (isNpu) "sd15npu" else "sd15cpu"
}

object ModelCatalog {
    const val ID_REALISIAN_V6_NPU = "realisian_v6_npu"
    const val ID_RV_HYPER_NPU = "realistic_vision_hyper_npu"
    const val ID_ABS_REALITY_NPU = "abs_reality_npu"
    const val ID_MAJICMIX_NPU = "majicmix_v7_npu"
    const val ID_CHILLOUT_NPU = "chilloutmix_npu"
    const val ID_DREAMSHAPER_NPU = "dreamshaper_v8_npu"
    const val ID_ABS_REALITY_CPU = "abs_reality_cpu"
    const val ID_CHILLOUT_CPU = "chilloutmix_cpu"

    private const val HF_QNN = "https://huggingface.co/xororz/sd-qnn/resolve/main"
    private const val HF_MNN = "https://huggingface.co/xororz/sd-mnn/resolve/main"

    val defaultModelIdForDevice: String
        get() = if (LocalDreamEngine.isNpuSupported()) ID_ABS_REALITY_NPU else ID_ABS_REALITY_CPU

    val defaultLocalHeightForDevice: Int
        get() = if (LocalDreamEngine.isNpuSupported()) 512 else 768

    fun isNpuModelId(modelId: String): Boolean =
        builtInModels.firstOrNull { it.id == modelId }?.isNpu ?: modelId.contains("npu", ignoreCase = true)

    val builtInModels: List<SdModelSpec> by lazy {
        val suffix = LocalDreamEngine.getChipsetSuffix(LocalDreamEngine.getSocModel()) ?: "min"
        val npuBadge = "NPU ($suffix)"
        listOf(
            SdModelSpec(
                id = ID_RV_HYPER_NPU,
                name = "RealisticVision Hyper NPU",
                subtitle = "⚡ $npuBadge · Raw DSLR photo (~22s · 10 steps)",
                sizeLabel = "959 MB",
                expectedTotalBytes = 1_005_957_458L,
                zipFileName = "RealisticVisionHyper_qnn2.28_$suffix.zip",
                downloadUrl = "$HF_QNN/RealisticVisionHyper_qnn2.28_$suffix.zip",
                isNpu = true,
                defaultSteps = 10,
                defaultCfg = 2.0f,
                defaultScheduler = "dpm_sde_karras",
                thumbRes = R.drawable.thumb_realistic_sd15
            ),
            SdModelSpec(
                id = ID_REALISIAN_V6_NPU,
                name = "Realisian V6 NPU",
                subtitle = "⚡ $npuBadge · True candid camera · zero painting",
                sizeLabel = "1.09 GB",
                expectedTotalBytes = 1_166_389_677L,
                zipFileName = "RealisianV6_qnn2.28_$suffix.zip",
                downloadUrl = "$HF_QNN/RealisianV6_qnn2.28_$suffix.zip",
                isNpu = true,
                defaultSteps = 22,
                defaultCfg = 5.0f,
                defaultScheduler = "dpm_sde_karras",
                thumbRes = R.drawable.thumb_realistic_sd15
            ),
            SdModelSpec(
                id = ID_ABS_REALITY_NPU,
                name = "AbsoluteReality NPU",
                subtitle = "⚡ $npuBadge · DSLR photoreal (~25s)",
                sizeLabel = "947 MB",
                expectedTotalBytes = 993_451_663L,
                zipFileName = "AbsoluteReality_qnn2.28_$suffix.zip",
                downloadUrl = "$HF_QNN/AbsoluteReality_qnn2.28_$suffix.zip",
                isNpu = true,
                defaultSteps = 20,
                defaultCfg = 5.0f,
                defaultScheduler = "dpm_sde_karras",
                thumbRes = R.drawable.thumb_realistic_sd15
            ),
            SdModelSpec(
                id = ID_MAJICMIX_NPU,
                name = "MajicmixRealistic NPU",
                subtitle = "⚡ $npuBadge · Smooth studio portraits",
                sizeLabel = "947 MB",
                expectedTotalBytes = 993_000_000L,
                zipFileName = "MajicmixRealisticV7_qnn2.28_$suffix.zip",
                downloadUrl = "$HF_QNN/MajicmixRealisticV7_qnn2.28_$suffix.zip",
                isNpu = true,
                defaultSteps = 20,
                defaultCfg = 5.0f,
                defaultScheduler = "dpm_sde_karras",
                thumbRes = R.drawable.thumb_realistic_sd15
            ),
            SdModelSpec(
                id = ID_CHILLOUT_NPU,
                name = "ChilloutMix NPU",
                subtitle = "⚡ $npuBadge · Natural skin & lighting",
                sizeLabel = "947 MB",
                expectedTotalBytes = 993_000_000L,
                zipFileName = "ChilloutMix_qnn2.28_$suffix.zip",
                downloadUrl = "$HF_QNN/ChilloutMix_qnn2.28_$suffix.zip",
                isNpu = true,
                defaultSteps = 20,
                defaultCfg = 5.0f,
                defaultScheduler = "dpm_sde_karras",
                thumbRes = R.drawable.thumb_sdxl_lightning
            ),
            SdModelSpec(
                id = ID_DREAMSHAPER_NPU,
                name = "DreamShaper V8 NPU",
                subtitle = "⚡ $npuBadge · Cinematic & artistic",
                sizeLabel = "947 MB",
                expectedTotalBytes = 993_000_000L,
                zipFileName = "DreamShaperV8_qnn2.28_$suffix.zip",
                downloadUrl = "$HF_QNN/DreamShaperV8_qnn2.28_$suffix.zip",
                isNpu = true,
                defaultSteps = 20,
                defaultCfg = 5.0f,
                defaultScheduler = "dpm_sde_karras",
                thumbRes = R.drawable.thumb_sdxl_lightning
            ),
            SdModelSpec(
                id = ID_ABS_REALITY_CPU,
                name = "AbsoluteReality CPU",
                subtitle = "MNN CPU fallback · Any ARM64 phone",
                sizeLabel = "1.11 GB",
                expectedTotalBytes = 1_190_041_452L,
                zipFileName = "AbsoluteReality.zip",
                downloadUrl = "$HF_MNN/AbsoluteReality.zip",
                isNpu = false,
                defaultSteps = 16,
                defaultCfg = 5.0f,
                defaultScheduler = "dpm_sde_karras",
                thumbRes = R.drawable.thumb_realistic_sd15
            ),
            SdModelSpec(
                id = ID_CHILLOUT_CPU,
                name = "ChilloutMix CPU",
                subtitle = "MNN CPU fallback · Realistic portraits",
                sizeLabel = "1.11 GB",
                expectedTotalBytes = 1_190_000_000L,
                zipFileName = "ChilloutMix.zip",
                downloadUrl = "$HF_MNN/ChilloutMix.zip",
                isNpu = false,
                defaultSteps = 16,
                defaultCfg = 5.0f,
                defaultScheduler = "dpm_sde_karras",
                thumbRes = R.drawable.thumb_sdxl_lightning
            )
        )
    }

    fun modelsRootDir(context: Context): File {
        return File(context.getExternalFilesDir(null) ?: context.filesDir, "qnn_models").apply {
            if (!exists()) mkdirs()
        }
    }

    fun downloadsCacheDir(context: Context): File {
        return File(context.getExternalFilesDir(null) ?: context.filesDir, "qnn_downloads").apply {
            if (!exists()) mkdirs()
        }
    }

    fun legacyGgufDir(context: Context): File {
        return File(context.getExternalFilesDir(null) ?: context.filesDir, "models")
    }

    fun legacyGgufBytes(context: Context): Long {
        val dir = legacyGgufDir(context)
        if (!dir.exists() || !dir.isDirectory) return 0L
        return dirSize(dir)
    }

    fun deleteLegacyGgufFiles(context: Context): Long {
        val dir = legacyGgufDir(context)
        if (!dir.exists()) return 0L
        val bytes = dirSize(dir)
        dir.deleteRecursively()
        return bytes
    }

    fun getModelDir(context: Context, spec: SdModelSpec): File =
        File(modelsRootDir(context), spec.id)

    fun getZipFile(context: Context, spec: SdModelSpec): File =
        File(downloadsCacheDir(context), spec.zipFileName)

    fun isModelUsable(context: Context, spec: SdModelSpec): Boolean {
        val dir = getModelDir(context, spec)
        if (!dir.exists() || !dir.isDirectory) return false
        val ext = if (spec.isNpu) ".bin" else ".mnn"
        val required = listOf(
            "tokenizer.json",
            "clip_v2.mnn",
            "pos_emb.bin",
            "token_emb.bin",
            "unet$ext",
            "vae_decoder$ext"
        )
        return required.all { name ->
            val f = File(dir, name)
            f.exists() && f.length() > 0L
        }
    }

    fun hasImg2ImgSupport(context: Context, spec: SdModelSpec): Boolean {
        val dir = getModelDir(context, spec)
        val ext = if (spec.isNpu) ".bin" else ".mnn"
        val enc = File(dir, "vae_encoder$ext")
        return enc.exists() && enc.length() > 0L
    }

    fun hasPartialDownload(context: Context, spec: SdModelSpec): Long {
        val zip = getZipFile(context, spec)
        val part = File(downloadsCacheDir(context), "${spec.zipFileName}.part")
        return when {
            zip.exists() -> zip.length()
            part.exists() -> part.length()
            else -> 0L
        }
    }

    fun getAllModels(context: Context): List<SdModelSpec> {
        val reserved = builtInModels.map { it.id }.toSet()
        val customs = modelsRootDir(context)
            .listFiles()
            ?.filter { d ->
                d.isDirectory && d.name !in reserved &&
                    (File(d, "unet.bin").exists() || File(d, "unet.mnn").exists())
            }
            ?.sortedBy { it.name.lowercase() }
            ?.map { d ->
                val isNpu = File(d, "unet.bin").exists()
                val bytes = dirSize(d)
                SdModelSpec(
                    id = d.name,
                    name = d.name.removePrefix("custom_").replace('_', ' ').take(26),
                    subtitle = if (isNpu) "⚡ Custom NPU pack" else "Custom MNN CPU pack",
                    sizeLabel = formatSize(bytes),
                    expectedTotalBytes = bytes,
                    zipFileName = "",
                    downloadUrl = "",
                    isNpu = isNpu,
                    thumbRes = R.drawable.thumb_realistic_sd15,
                    isCustom = true
                )
            }
            .orEmpty()
        return builtInModels + customs
    }

    fun deleteModel(context: Context, spec: SdModelSpec) {
        getModelDir(context, spec).deleteRecursively()
        if (spec.zipFileName.isNotBlank()) {
            getZipFile(context, spec).delete()
            File(downloadsCacheDir(context), "${spec.zipFileName}.part").delete()
        }
    }

    fun totalUsedBytes(context: Context): Long {
        return dirSize(modelsRootDir(context)) + dirSize(downloadsCacheDir(context))
    }

    private fun dirSize(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { dirSize(it) } ?: 0L
    }

    fun formatSize(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        if (gb >= 1.0) return String.format("%.2f GB", gb)
        val mb = bytes / (1024.0 * 1024.0)
        return String.format("%.0f MB", mb)
    }
}
