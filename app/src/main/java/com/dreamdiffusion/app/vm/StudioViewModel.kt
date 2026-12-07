package com.dreamdiffusion.app.vm

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dreamdiffusion.app.data.CloudinaryUploader
import com.dreamdiffusion.app.data.DownloadForegroundService
import com.dreamdiffusion.app.data.DownloadState
import com.dreamdiffusion.app.data.GalleryItem
import com.dreamdiffusion.app.data.GalleryRepository
import com.dreamdiffusion.app.data.ModelCatalog
import com.dreamdiffusion.app.data.ModelDownloader
import com.dreamdiffusion.app.data.PromptEnhancer
import com.dreamdiffusion.app.data.SdModelSpec
import com.dreamdiffusion.app.data.SettingsStore
import com.dreamdiffusion.app.data.StudioSettings
import com.dreamdiffusion.app.engine.NativeSdEngine
import com.dreamdiffusion.app.engine.SdProgressListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class GenMode {
    TXT2IMG,
    IMG2IMG
}

data class StudioUiState(
    val models: List<SdModelSpec> = ModelCatalog.builtInModels,
    val downloadedIds: Set<String> = emptySet(),
    val fastPackMissingMap: Map<String, String> = emptyMap(),
    val partialBytesMap: Map<String, Long> = emptyMap(),
    val storageUsedBytes: Long = 0L,
    val detectedDevices: String = "Detecting GPU/CPU…",
    val settings: StudioSettings = StudioSettings(),
    val prompt: String = "",
    val mode: GenMode = GenMode.TXT2IMG,
    val sourceImageUri: Uri? = null,
    val loadedModelId: String? = null,
    val isLoadingModel: Boolean = false,
    val isGenerating: Boolean = false,
    val statusLabel: String = "",
    val stepCompleted: Int = 0,
    val stepTotal: Int = 0,
    val elapsedSec: Int = 0,
    val latestResult: GalleryItem? = null,
    val gallery: List<GalleryItem> = emptyList(),
    val uploadingCloudIds: Set<String> = emptySet(),
    val isImportingModel: Boolean = false,
    val downloadState: DownloadState = DownloadState.Idle
) {
    val activeModel: SdModelSpec
        get() = models.firstOrNull { it.id == settings.selectedModelId } ?: models.first()

    val isActiveModelDownloaded: Boolean
        get() = activeModel.id in downloadedIds

    val activeFastPackMissing: String?
        get() = fastPackMissingMap[activeModel.id]
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val appCtx = application.applicationContext
    private val settingsStore = SettingsStore(appCtx)
    private val galleryRepo = GalleryRepository(appCtx)

    private val _ui = MutableStateFlow(StudioUiState())
    val ui: StateFlow<StudioUiState> = _ui.asStateFlow()

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    private var activeGenJob: Job? = null
    private var timerJob: Job? = null
    private var loadedContextSig: String? = null

    init {
        val defaultThreads = NativeSdEngine.getRecommendedThreads()
        val loadedSettings = settingsStore.load(defaultThreads)
        val savedGallery = galleryRepo.loadAll()
        _ui.update {
            it.copy(
                settings = loadedSettings,
                gallery = savedGallery,
                latestResult = savedGallery.firstOrNull()
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            val devices = NativeSdEngine.listDevices()
            _ui.update { it.copy(detectedDevices = devices) }
        }
        refreshModels(preloadActive = true)

        viewModelScope.launch {
            ModelDownloader.state.collect { ds ->
                _ui.update { it.copy(downloadState = ds) }
                if (ds is DownloadState.Completed) {
                    loadedContextSig = null
                    refreshModels(preloadActive = false)
                    selectModel(ds.modelId, preload = true)
                    _toast.tryEmit("${ds.modelName} updated & ready!")
                } else if (ds is DownloadState.Failed) {
                    refreshModels(preloadActive = false)
                }
            }
        }
    }

    fun applyIncomingPrompt(incoming: String?) {
        if (!incoming.isNullOrBlank()) {
            _ui.update { it.copy(prompt = incoming.trim()) }
        }
    }

    fun refreshModels(preloadActive: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = ModelCatalog.getAllModels(appCtx)
            all.forEach { ModelCatalog.cleanupLegacyLoraIfUpgraded(appCtx, it) }
            val usable = all.filter { ModelCatalog.isModelUsable(appCtx, it) }.map { it.id }.toSet()
            val missingPack = buildMap {
                all.forEach { spec ->
                    ModelCatalog.missingFastPackLabel(appCtx, spec)?.let { put(spec.id, it) }
                }
            }
            val partials = all.associate { it.id to ModelCatalog.hasPartialDownload(appCtx, it) }
            val used = ModelCatalog.totalUsedBytes(appCtx)
            _ui.update { cur ->
                val safeSelected = if (all.any { it.id == cur.settings.selectedModelId }) {
                    cur.settings.selectedModelId
                } else {
                    all.first().id
                }
                cur.copy(
                    models = all,
                    downloadedIds = usable,
                    fastPackMissingMap = missingPack,
                    partialBytesMap = partials,
                    storageUsedBytes = used,
                    settings = cur.settings.copy(selectedModelId = safeSelected)
                )
            }
            if (preloadActive) {
                val cur = _ui.value
                if (cur.isActiveModelDownloaded && !cur.isLoadingModel && !cur.isGenerating) {
                    preloadModel(cur.activeModel)
                }
            }
        }
    }

    fun selectModel(modelId: String, preload: Boolean = true) {
        val target = _ui.value.models.firstOrNull { it.id == modelId } ?: return
        val updatedSettings = _ui.value.settings.copy(
            selectedModelId = target.id,
            steps = target.defaultSteps,
            cfgScale = target.defaultCfg,
            sampler = target.defaultSampler,
            scheduler = target.defaultScheduler,
            loraStrength = target.defaultLoraStrength
        )
        settingsStore.save(updatedSettings)
        _ui.update { it.copy(settings = updatedSettings) }
        if (preload && target.id in _ui.value.downloadedIds && !_ui.value.isGenerating) {
            preloadModel(target)
        }
    }

    fun startModelDownload(spec: SdModelSpec) {
        if (spec.isCustom || spec.modelUrl.isBlank()) return
        DownloadForegroundService.start(appCtx, spec.id)
        val delta = ModelCatalog.missingFastPackLabel(appCtx, spec)
        if (delta != null) {
            _toast.tryEmit("Downloading Fast Pack ($delta) — reusing your .gguf model!")
        } else {
            _toast.tryEmit("Downloading ${spec.name} (resumable)…")
        }
    }

    fun pauseModelDownload() {
        DownloadForegroundService.cancel(appCtx)
    }

    fun deleteModel(spec: SdModelSpec) {
        viewModelScope.launch(Dispatchers.IO) {
            if (_ui.value.loadedModelId == spec.id) {
                NativeSdEngine.unload()
                loadedContextSig = null
                _ui.update { it.copy(loadedModelId = null) }
            }
            ModelCatalog.deleteModel(appCtx, spec)
            refreshModels(preloadActive = false)
            _toast.tryEmit("Deleted ${spec.name}")
        }
    }

    fun importLocalModel(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update { it.copy(isImportingModel = true) }
            try {
                var displayName = "imported_model.gguf"
                appCtx.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && c.moveToFirst()) {
                        displayName = c.getString(idx) ?: displayName
                    }
                }
                if (!displayName.endsWith(".gguf", true) && !displayName.endsWith(".safetensors", true)) {
                    _toast.tryEmit("Please select a .gguf or .safetensors model file")
                    return@launch
                }
                val dest = File(ModelCatalog.modelsDir(appCtx), displayName)
                appCtx.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output ->
                        input.copyTo(output, bufferSize = 256 * 1024)
                    }
                }
                refreshModels(preloadActive = false)
                _toast.tryEmit("Imported $displayName")
            } catch (t: Throwable) {
                _toast.tryEmit("Import failed: ${t.message}")
            } finally {
                _ui.update { it.copy(isImportingModel = false) }
            }
        }
    }

    private fun resolveTaesdPath(spec: SdModelSpec, settings: StudioSettings): String? {
        if (!settings.fastVaeTaesd) return null
        return ModelCatalog.getTaesdFile(appCtx, spec)
            ?.takeIf { it.exists() && it.length() > 1_000_000L }
            ?.absolutePath
    }

    private fun contextSignature(spec: SdModelSpec, settings: StudioSettings, taesdPath: String?): String {
        return "${spec.id}|${taesdPath.orEmpty()}|${settings.backend}|${settings.threads}"
    }

    private fun preloadModel(spec: SdModelSpec) {
        viewModelScope.launch(Dispatchers.IO) {
            if (_ui.value.isLoadingModel || _ui.value.isGenerating) return@launch
            val settings = _ui.value.settings
            val taesdPath = resolveTaesdPath(spec, settings)
            val sig = contextSignature(spec, settings, taesdPath)
            if (loadedContextSig == sig && _ui.value.loadedModelId == spec.id) return@launch

            _ui.update {
                it.copy(
                    isLoadingModel = true,
                    statusLabel = "Getting the model ready…"
                )
            }
            val modelFile = ModelCatalog.getModelFile(appCtx, spec)
            val ok = try {
                NativeSdEngine.loadModel(
                    modelPath = modelFile.absolutePath,
                    taesdPath = taesdPath,
                    backend = settings.backend,
                    threads = settings.threads,
                    convDirect = true,
                    listener = null
                )
            } catch (t: Throwable) {
                _toast.tryEmit(t.message ?: "Model load error")
                false
            }
            if (ok) loadedContextSig = sig
            _ui.update {
                it.copy(
                    isLoadingModel = false,
                    loadedModelId = if (ok) spec.id else it.loadedModelId,
                    statusLabel = if (ok) "" else "Failed to ready model"
                )
            }
        }
    }

    fun updatePrompt(value: String) {
        _ui.update { it.copy(prompt = value) }
    }

    fun applyRandomPrompt() {
        _ui.update { it.copy(prompt = PromptEnhancer.randomPrompt()) }
    }

    fun enhancePromptNow() {
        _ui.update { it.copy(prompt = PromptEnhancer.enhance(it.prompt)) }
        _toast.tryEmit("Prompt enhanced offline!")
    }

    fun setMode(mode: GenMode) {
        _ui.update { it.copy(mode = mode) }
    }

    fun setSourceImageUri(uri: Uri?) {
        _ui.update { it.copy(sourceImageUri = uri) }
    }

    fun useGalleryItemAsImg2Img(item: GalleryItem) {
        val uri = Uri.fromFile(File(item.filePath))
        _ui.update {
            it.copy(
                mode = GenMode.IMG2IMG,
                sourceImageUri = uri,
                prompt = item.prompt
            )
        }
        _toast.tryEmit("Loaded into Img2Img!")
    }

    fun updateSettings(transform: (StudioSettings) -> StudioSettings) {
        val prev = _ui.value.settings
        val next = transform(prev)
        settingsStore.save(next)
        _ui.update { it.copy(settings = next) }
        if (prev.fastVaeTaesd != next.fastVaeTaesd || prev.backend != next.backend || prev.threads != next.threads) {
            loadedContextSig = null
        }
    }

    fun generate(onNeedModelDownload: () -> Unit = {}) {
        val cur = _ui.value
        if (cur.isGenerating) return

        val spec = cur.activeModel
        if (!cur.isActiveModelDownloaded) {
            _toast.tryEmit("Download ${spec.name} first!")
            onNeedModelDownload()
            return
        }

        val rawPrompt = cur.prompt.trim()
        if (rawPrompt.isEmpty()) {
            _toast.tryEmit("Please enter a prompt or tap the dice icon")
            return
        }

        if (cur.mode == GenMode.IMG2IMG && cur.sourceImageUri == null) {
            _toast.tryEmit("Select a source photo for Img2Img")
            return
        }

        val finalPrompt = if (cur.settings.autoEnhancePrompt) {
            PromptEnhancer.enhance(rawPrompt)
        } else {
            rawPrompt
        }

        activeGenJob?.cancel()
        timerJob?.cancel()

        val startMs = System.currentTimeMillis()
        val taesdPath = resolveTaesdPath(spec, cur.settings)
        val sig = contextSignature(spec, cur.settings, taesdPath)
        _ui.update {
            it.copy(
                isGenerating = true,
                elapsedSec = 0,
                stepCompleted = 0,
                stepTotal = cur.settings.steps,
                statusLabel = if (loadedContextSig == sig) "Preparing prompt…" else "Getting the model ready…"
            )
        }

        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(500L)
                val sec = ((System.currentTimeMillis() - startMs) / 1000L).toInt()
                _ui.update { it.copy(elapsedSec = sec) }
            }
        }

        activeGenJob = viewModelScope.launch(Dispatchers.IO) {
            var initBmp: Bitmap? = null
            try {
                val listener = object : SdProgressListener {
                    override fun onProgress(stage: String, detail: String, completed: Long, total: Long) {
                        val label = when {
                            stage.contains("load", true) -> "Getting the model ready…"
                            stage.contains("sampl", true) -> {
                                if (total > 0) "Sampling step $completed / $total" else "Sampling…"
                            }
                            stage.contains("vae", true) || stage.contains("decod", true) -> {
                                if (taesdPath != null) "Fast TAESD decode…" else "Decoding image…"
                            }
                            stage.contains("cond", true) || stage.contains("encod", true) -> "Encoding prompt…"
                            else -> detail.ifBlank { stage.replaceFirstChar { c -> c.uppercase() } }
                        }
                        _ui.update {
                            it.copy(
                                statusLabel = label,
                                stepCompleted = completed.toInt().coerceAtLeast(0),
                                stepTotal = total.toInt().coerceAtLeast(0)
                            )
                        }
                    }
                }

                if (loadedContextSig != sig) {
                    val modelFile = ModelCatalog.getModelFile(appCtx, spec)
                    val ok = NativeSdEngine.loadModel(
                        modelPath = modelFile.absolutePath,
                        taesdPath = taesdPath,
                        backend = cur.settings.backend,
                        threads = cur.settings.threads,
                        convDirect = true,
                        listener = listener
                    )
                    if (!ok) {
                        throw IllegalStateException(NativeSdEngine.getLastError().ifBlank { "Model failed to load" })
                    }
                    loadedContextSig = sig
                    _ui.update { it.copy(loadedModelId = spec.id) }
                }

                if (cur.mode == GenMode.IMG2IMG && cur.sourceImageUri != null) {
                    initBmp = decodeBitmapFromUri(cur.sourceImageUri)
                        ?: throw IllegalStateException("Could not read selected source photo")
                }

                // Prefer smooth LCM LoRA; if user hasn't downloaded the +137 MB update yet, fall back cleanly to legacy Hyper-SD LoRA with safer tcd + 0.72 strength
                val newLora = ModelCatalog.getLoraFile(appCtx, spec)?.takeIf { it.exists() && it.length() > 10_000_000L }
                val legacyLora = if (newLora == null) {
                    ModelCatalog.getLegacyLoraFile(appCtx, spec)?.takeIf { it.exists() && it.length() > 10_000_000L }
                } else null

                val activeLoraFile = newLora ?: legacyLora
                val effectiveSampler = if (legacyLora != null && cur.settings.sampler == "lcm") "tcd" else cur.settings.sampler
                val effectiveScheduler = if (legacyLora != null && cur.settings.scheduler == "lcm") "sgm_uniform" else cur.settings.scheduler
                val effectiveLoraMul = if (legacyLora != null) 0.72f else cur.settings.loraStrength

                val actualSeed = if (cur.settings.parsedSeed < 0L) {
                    (1L..Int.MAX_VALUE.toLong()).random()
                } else {
                    cur.settings.parsedSeed
                }

                // Avoid 9-minute tiled VAE overhead on 512x512 unless user explicitly toggled VAE Tiling ON
                val useTiling = cur.settings.vaeTiling && taesdPath == null

                val outBmp = NativeSdEngine.generateImage(
                    prompt = finalPrompt,
                    negativePrompt = cur.settings.negativePrompt.trim(),
                    width = cur.settings.width,
                    height = cur.settings.height,
                    steps = cur.settings.steps,
                    cfgScale = cur.settings.cfgScale,
                    seed = actualSeed,
                    sampler = effectiveSampler,
                    scheduler = effectiveScheduler,
                    vaeTiling = useTiling,
                    loraPath = activeLoraFile?.absolutePath,
                    loraMultiplier = effectiveLoraMul,
                    initBitmap = initBmp,
                    strength = cur.settings.img2ImgStrength,
                    listener = listener
                )

                if (outBmp == null) {
                    val err = NativeSdEngine.getLastError()
                    if (err == "CANCELLED") {
                        _toast.tryEmit("Generation stopped")
                    } else {
                        _toast.tryEmit(err.ifBlank { "Generation failed" })
                    }
                    return@launch
                }

                val totalSec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                val saved = galleryRepo.saveGenerated(
                    bitmap = outBmp,
                    prompt = finalPrompt,
                    modelName = spec.name,
                    steps = cur.settings.steps,
                    cfgScale = cur.settings.cfgScale,
                    seed = actualSeed,
                    elapsedSeconds = totalSec,
                    isImg2Img = cur.mode == GenMode.IMG2IMG
                )
                outBmp.recycle()

                val updatedGallery = galleryRepo.loadAll()
                _ui.update {
                    it.copy(
                        latestResult = saved,
                        gallery = updatedGallery
                    )
                }
                _toast.tryEmit("Done in ${saved.formattedElapsed()}!")
            } catch (t: Throwable) {
                _toast.tryEmit(t.message ?: "Generation error")
            } finally {
                initBmp?.recycle()
                timerJob?.cancel()
                _ui.update {
                    it.copy(
                        isGenerating = false,
                        statusLabel = "",
                        stepCompleted = 0,
                        stepTotal = 0
                    )
                }
            }
        }
    }

    fun cancelGeneration() {
        NativeSdEngine.cancel()
        _ui.update { it.copy(statusLabel = "Stopping…") }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = galleryRepo.toggleFavorite(id)
            _ui.update { cur ->
                cur.copy(
                    gallery = updated,
                    latestResult = cur.latestResult?.let { lr -> updated.firstOrNull { it.id == lr.id } ?: lr }
                )
            }
        }
    }

    fun deleteGalleryItem(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = galleryRepo.delete(id)
            _ui.update { cur ->
                cur.copy(
                    gallery = updated,
                    latestResult = if (cur.latestResult?.id == id) updated.firstOrNull() else cur.latestResult
                )
            }
            _toast.tryEmit("Deleted from gallery")
        }
    }

    fun exportToPhoneGallery(item: GalleryItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = galleryRepo.exportToPhoneGallery(item)
            _toast.tryEmit(if (ok) "Saved to Pictures/DreamDiffusion" else "Save failed")
        }
    }

    fun getShareUri(item: GalleryItem): Uri? = galleryRepo.getShareUri(item)

    fun uploadToCloudinary(item: GalleryItem) {
        if (item.id in _ui.value.uploadingCloudIds) return
        viewModelScope.launch {
            _ui.update { it.copy(uploadingCloudIds = it.uploadingCloudIds + item.id) }
            val result = CloudinaryUploader.uploadImage(
                filePath = item.filePath,
                tag = if (item.isImg2Img) "dream_img2img" else "dream_txt2img"
            )
            result.onSuccess { url ->
                val updated = withContext(Dispatchers.IO) {
                    galleryRepo.updateCloudinaryUrl(item.id, url)
                }
                _ui.update { cur ->
                    cur.copy(
                        gallery = updated,
                        latestResult = cur.latestResult?.let { lr -> updated.firstOrNull { it.id == lr.id } ?: lr }
                    )
                }
                _toast.tryEmit("Uploaded to Cloudinary! (my-girls/offline-dream)")
            }.onFailure { err ->
                _toast.tryEmit(err.message ?: "Cloudinary upload failed")
            }
            _ui.update { it.copy(uploadingCloudIds = it.uploadingCloudIds - item.id) }
        }
    }

    private fun decodeBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            if (uri.scheme == "file") {
                BitmapFactory.decodeFile(uri.path)
            } else {
                appCtx.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
        } catch (_: Throwable) {
            null
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        activeGenJob?.cancel()
        NativeSdEngine.cancel()
        super.onCleared()
    }
}
