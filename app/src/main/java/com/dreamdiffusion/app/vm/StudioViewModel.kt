package com.dreamdiffusion.app.vm

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dreamdiffusion.app.data.AiHordeClient
import com.dreamdiffusion.app.data.AiHordeModelSpec
import com.dreamdiffusion.app.data.CloudProvider
import com.dreamdiffusion.app.data.CloudflareAiClient
import com.dreamdiffusion.app.data.CloudinaryBrowserRepository
import com.dreamdiffusion.app.data.CloudFolderItem
import com.dreamdiffusion.app.data.CloudinaryUploader
import com.dreamdiffusion.app.data.SavedAvatarShortcut
import com.dreamdiffusion.app.faceswap.FaceSwapDownloadState
import com.dreamdiffusion.app.faceswap.FaceSwapOptions
import com.dreamdiffusion.app.faceswap.OnnxFaceModelDownloader
import com.dreamdiffusion.app.faceswap.OnnxFaceModelManager
import com.dreamdiffusion.app.faceswap.OnnxFaceSwapEngine
import com.dreamdiffusion.app.faceswap.OnnxSlot
import com.dreamdiffusion.app.faceswap.OnnxSlotInfo
import com.dreamdiffusion.app.data.CustomChipStore
import com.dreamdiffusion.app.data.PromptChipCatalog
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
import com.dreamdiffusion.app.data.BuiltInEmbeddingCatalog
import com.dreamdiffusion.app.data.EmbeddingManager
import com.dreamdiffusion.app.data.EmbeddingPreset
import com.dreamdiffusion.app.data.ImportEmbeddingOutcome
import com.dreamdiffusion.app.data.ImportedEmbedding
import com.dreamdiffusion.app.data.PromptCompressor
import com.dreamdiffusion.app.data.QuickComboApplyMode
import com.dreamdiffusion.app.data.QuickComboKind
import com.dreamdiffusion.app.data.QuickComboMerger
import com.dreamdiffusion.app.data.SavedComboStore
import com.dreamdiffusion.app.data.SavedPromptCombo
import com.dreamdiffusion.app.data.TamilPromptTranslator
import com.dreamdiffusion.app.data.TokenizeResult
import com.dreamdiffusion.app.engine.FaceDetailer
import com.dreamdiffusion.app.engine.HandDetailer
import com.dreamdiffusion.app.engine.LocalDreamEngine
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

data class FaceFusionBridgeRequest(
    val sourceUrl: String,
    val targetPath: String,
    val characterName: String,
    val prompt: String = "",
)

data class StudioUiState(
    val models: List<SdModelSpec> = ModelCatalog.builtInModels,
    val downloadedIds: Set<String> = emptySet(),
    val fastPackMissingMap: Map<String, String> = emptyMap(),
    val partialBytesMap: Map<String, Long> = emptyMap(),
    val storageUsedBytes: Long = 0L,
    val legacyGgufBytes: Long = 0L,
    val detectedDevices: String = LocalDreamEngine.getDeviceSummary(),
    val engineLogPreview: String = "",
    val lastEngineError: String? = null,
    val settings: StudioSettings = StudioSettings(),
    val prompt: String = "",
    val lastTranslatedPrompt: String? = null,
    val isTamilPackReady: Boolean = false,
    val isTamilPackDownloading: Boolean = false,
    val isTranslatingPrompt: Boolean = false,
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
    val downloadState: DownloadState = DownloadState.Idle,
    val importedEmbeddings: List<ImportedEmbedding> = emptyList(),
    val savedCombos: List<SavedPromptCombo> = emptyList(),
    val isSyncingPrompts: Boolean = false,
    val promptSyncStatus: String? = null,
    val posTokenInfo: TokenizeResult? = null,
    val negTokenInfo: TokenizeResult? = null,
    val lastPosCompressBadge: String? = null,
    val lastNegCompressBadge: String? = null,
    val isImportingEmbedding: Boolean = false,
    val downloadingEmbeddingIds: Set<String> = emptySet(),
    val embeddingWarning: String? = null,
    val autoSyncedNegCount: Int = 0,
    val isTestingCloudToken: Boolean = false,
    val cloudTokenStatus: String? = null,
    val hordeModels: List<AiHordeModelSpec> = AiHordeClient.curatedModels,
    val isTestingHordeKey: Boolean = false,
    val hordeKeyStatus: String? = null,
    val isRefreshingHordeModels: Boolean = false,
    val isDownloadingCloudRef: Boolean = false,
    val effectiveLocalWidth: Int = 512,
    val effectiveLocalHeight: Int = ModelCatalog.defaultLocalHeightForDevice,
    val faceSwapCharacters: List<CloudFolderItem> = CloudinaryBrowserRepository.builtInCharactersList(),
    val faceSwapAvatarPath: String? = null,
    val faceSwapAvatarChoices: List<SavedAvatarShortcut> = emptyList(),
    val isLoadingFaceSwapAvatar: Boolean = false,
    val faceSwapSlots: List<OnnxSlotInfo> = emptyList(),
    val isFaceSwapReady: Boolean = false,
    val faceSwapMissingText: String = "w600k_r50.onnx + inswapper_128.onnx",
    val faceSwapDownloadState: FaceSwapDownloadState = FaceSwapDownloadState(),
    val isImportingFaceSwapModels: Boolean = false,
    val isSwappingFace: Boolean = false,
    val swapStatusLabel: String = "",
    val isHostedFaceFusionAvailable: Boolean = runCatching {
        Class.forName("com.facefusion.mobile.MainActivity")
    }.isSuccess,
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

    private val _launchFaceFusion = MutableSharedFlow<FaceFusionBridgeRequest>(extraBufferCapacity = 4)
    val launchFaceFusion: SharedFlow<FaceFusionBridgeRequest> = _launchFaceFusion.asSharedFlow()

    private fun hasHostFaceFusion(): Boolean = _ui.value.isHostedFaceFusionAvailable

    private var activeGenJob: Job? = null
    private var timerJob: Job? = null
    private var tokenizeJob: Job? = null
    private var lastAutoNegativeTags: Set<String> = emptySet()
    private var lastAppliedQualityComboId: String? = null
    private var lastAppliedCharacterComboId: String? = null

    companion object {
        const val IMG2IMG_IDENTITY_PROMPT =
            "Create a hyper-realistic 4K portrait of the same person from the uploaded reference image (maintain exact facial features, skin tone, and identity)."
    }

    init {
        val loadedSettings = settingsStore.load()
        val savedGallery = galleryRepo.loadAll()
        val initialEmbeddings = EmbeddingManager.listImported(appCtx)
        val initialCombos = SavedComboStore.load(appCtx)
        _ui.update { cur ->
            val activeSpec = cur.models.firstOrNull { it.id == loadedSettings.selectedModelId } ?: cur.models.first()
            val (effW, effH) = resolveEffectiveSize(activeSpec, loadedSettings)
            cur.copy(
                detectedDevices = LocalDreamEngine.getDeviceSummary(),
                engineLogPreview = LocalDreamEngine.getRecentLogs(appCtx),
                settings = loadedSettings,
                effectiveLocalWidth = effW,
                effectiveLocalHeight = effH,
                gallery = savedGallery,
                latestResult = savedGallery.firstOrNull(),
                importedEmbeddings = initialEmbeddings,
                savedCombos = initialCombos
            )
        }

        refreshModels(preloadActive = true)
        syncSavedPromptsFromCloud(manual = false)
        viewModelScope.launch(Dispatchers.IO) {
            val taReady = TamilPromptTranslator.isModelDownloaded()
            _ui.update { it.copy(isTamilPackReady = taReady) }
        }
        seedRecommendedEmbeddingsIfFirstRun()
        initFaceSwapState(loadedSettings)

        viewModelScope.launch {
            ModelDownloader.state.collect { ds ->
                _ui.update { it.copy(downloadState = ds) }
                if (ds is DownloadState.Completed) {
                    refreshModels(preloadActive = false)
                    selectModel(ds.modelId, preload = true)
                    _toast.tryEmit("${ds.modelName} ready!")
                } else if (ds is DownloadState.Failed) {
                    refreshModels(preloadActive = false)
                }
            }
        }
    }

    override fun onCleared() {
        LocalDreamEngine.unload()
        TamilPromptTranslator.close()
        super.onCleared()
    }

    fun applyIncomingPrompt(incoming: String?) {
        if (!incoming.isNullOrBlank()) {
            _ui.update { it.copy(prompt = incoming.trim()) }
        }
    }

    fun applyIncomingCharacter(charId: String?, charName: String?, faceUrl: String?) {
        val rawId = charId?.trim().orEmpty()
        val rawName = charName?.trim().orEmpty()
        val rawFace = faceUrl?.trim().orEmpty()
        if (rawId.isEmpty() && rawName.isEmpty() && rawFace.isEmpty()) return

        val known = _ui.value.faceSwapCharacters
        val matched = known.firstOrNull { rawId.isNotEmpty() && it.id.equals(rawId, ignoreCase = true) }
            ?: known.firstOrNull { rawName.isNotEmpty() && it.name.equals(rawName, ignoreCase = true) }
            ?: known.firstOrNull {
                rawName.isNotEmpty() &&
                    (it.name.contains(rawName, ignoreCase = true) || rawName.contains(it.name, ignoreCase = true))
            }

        val resolved = matched ?: CloudFolderItem(
            id = rawId.ifBlank { rawName.lowercase().replace(Regex("[^a-z0-9_]+"), "_").ifBlank { "kiruthika" } },
            name = rawName.ifBlank { "கிருத்திகா" },
            colorHex = "#EC4899",
            letter = (rawName.ifBlank { "கி" }).take(1).uppercase()
        )
        selectFaceSwapCharacter(resolved, rawFace.takeIf { it.startsWith("http://") || it.startsWith("https://") })
    }

    fun applyIncomingSourceUrl(url: String?) {
        val clean = url?.trim().orEmpty()
        if (clean.startsWith("http://") || clean.startsWith("https://")) {
            pickCloudImageForImg2Img(clean)
        } else if (clean.startsWith("file://") || clean.startsWith("content://") || clean.startsWith("/")) {
            val uri = if (clean.startsWith("/")) Uri.fromFile(File(clean)) else Uri.parse(clean)
            setMode(GenMode.IMG2IMG)
            setSourceImageUri(uri)
        }
    }

    fun pickCloudImageForImg2Img(url: String) {
        if (_ui.value.isDownloadingCloudRef) return
        viewModelScope.launch {
            _ui.update { it.copy(isDownloadingCloudRef = true) }
            val res = CloudinaryBrowserRepository.downloadImageToCache(appCtx, url)
            res.onSuccess { file ->
                setMode(GenMode.IMG2IMG)
                setSourceImageUri(Uri.fromFile(file))
                _toast.tryEmit("☁️ Cloudinary photo loaded for Img2Img ✓")
            }.onFailure { err ->
                _toast.tryEmit(err.message ?: "Could not load Cloudinary photo")
            }
            _ui.update { it.copy(isDownloadingCloudRef = false) }
        }
    }

    fun refreshModels(preloadActive: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = ModelCatalog.getAllModels(appCtx)
            val usable = all.filter { ModelCatalog.isModelUsable(appCtx, it) }.map { it.id }.toSet()
            val partials = all.associate { it.id to ModelCatalog.hasPartialDownload(appCtx, it) }
            val used = ModelCatalog.totalUsedBytes(appCtx)
            val legacy = ModelCatalog.legacyGgufBytes(appCtx)

            _ui.update { cur ->
                val safeSelected = if (all.any { it.id == cur.settings.selectedModelId }) {
                    cur.settings.selectedModelId
                } else {
                    all.first().id
                }
                val nextSettings = cur.settings.copy(selectedModelId = safeSelected)
                val activeSpec = all.firstOrNull { it.id == safeSelected } ?: all.first()
                val (effW, effH) = resolveEffectiveSize(activeSpec, nextSettings)
                cur.copy(
                    models = all,
                    downloadedIds = usable,
                    fastPackMissingMap = emptyMap(),
                    partialBytesMap = partials,
                    storageUsedBytes = used,
                    legacyGgufBytes = legacy,
                    settings = nextSettings,
                    effectiveLocalWidth = effW,
                    effectiveLocalHeight = effH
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

    fun cleanLegacyGgufFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            val freed = ModelCatalog.deleteLegacyGgufFiles(appCtx)
            refreshModels(preloadActive = false)
            if (freed > 0L) {
                _toast.tryEmit("Freed ${ModelCatalog.formatSize(freed)} of old GGUF models")
            } else {
                _toast.tryEmit("No old GGUF files found")
            }
        }
    }

    fun getFullEngineLog(): String {
        val log = LocalDreamEngine.getRecentLogs(appCtx)
        _ui.update { it.copy(engineLogPreview = log) }
        return log.ifBlank { "No engine logs yet. Download a model and press Generate." }
    }

    fun selectModel(modelId: String, preload: Boolean = true) {
        val curState = _ui.value
        val target = curState.models.firstOrNull { it.id == modelId } ?: return
        val prevWasNpu = curState.activeModel.isNpu
        val curSettings = curState.settings
        val (nextW, nextH) = when {
            target.isNpu -> resolveEffectiveSize(target, curSettings)
            prevWasNpu && curSettings.width == 512 && curSettings.height == 512 -> 512 to 768
            else -> curSettings.width to curSettings.height
        }
        val updatedSettings = curSettings.copy(
            selectedModelId = target.id,
            width = nextW,
            height = nextH,
            steps = target.defaultSteps,
            cfgScale = target.defaultCfg,
            scheduler = target.defaultScheduler
        )
        val (effW, effH) = resolveEffectiveSize(target, updatedSettings)
        settingsStore.save(updatedSettings)
        _ui.update {
            it.copy(
                settings = updatedSettings,
                effectiveLocalWidth = effW,
                effectiveLocalHeight = effH,
                lastEngineError = null
            )
        }
        if (preload && target.id in _ui.value.downloadedIds && !_ui.value.isGenerating) {
            preloadModel(target)
        }
    }

    fun startModelDownload(spec: SdModelSpec) {
        if (spec.isCustom || spec.downloadUrl.isBlank()) return
        DownloadForegroundService.start(appCtx, spec.id)
        val kind = if (spec.isNpu) "NPU package" else "MNN CPU package"
        _toast.tryEmit("Downloading ${spec.name} ($kind · resumable)…")
    }

    fun pauseModelDownload() {
        DownloadForegroundService.cancel(appCtx)
    }

    fun deleteModel(spec: SdModelSpec) {
        viewModelScope.launch(Dispatchers.IO) {
            if (_ui.value.loadedModelId == spec.id) {
                LocalDreamEngine.unload()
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
            val tempZip = File(ModelCatalog.downloadsCacheDir(appCtx), "import_tmp.zip")
            try {
                var displayName = "imported_model.zip"
                appCtx.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && c.moveToFirst()) {
                        displayName = c.getString(idx) ?: displayName
                    }
                }
                if (!displayName.endsWith(".zip", true)) {
                    _toast.tryEmit("Select a QNN / MNN .zip model package")
                    return@launch
                }
                appCtx.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(tempZip).use { output ->
                        input.copyTo(output, bufferSize = 256 * 1024)
                    }
                }
                val safeId = "custom_" + displayName.substringBeforeLast('.')
                    .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                    .take(28)
                val destDir = File(ModelCatalog.modelsRootDir(appCtx), safeId)
                ModelDownloader.extractZipFlattened(tempZip, destDir)
                val valid = File(destDir, "unet.bin").exists() || File(destDir, "unet.mnn").exists()
                if (!valid) {
                    destDir.deleteRecursively()
                    _toast.tryEmit("Zip is missing unet.bin or unet.mnn")
                    return@launch
                }
                refreshModels(preloadActive = false)
                _toast.tryEmit("Imported ${displayName.substringBeforeLast('.')}")
            } catch (t: Throwable) {
                _toast.tryEmit("Import failed: ${t.message}")
            } finally {
                tempZip.delete()
                _ui.update { it.copy(isImportingModel = false) }
            }
        }
    }

    private fun resolveEffectiveSize(spec: SdModelSpec, settings: StudioSettings): Pair<Int, Int> {
        if (!spec.isNpu) return settings.width to settings.height
        val dir = ModelCatalog.getModelDir(appCtx, spec)
        val w = settings.width
        val h = settings.height
        if (w == 512 && h == 512) return 512 to 512
        val hasPatch = (w == h && File(dir, "$w.patch").exists()) || File(dir, "${w}x${h}.patch").exists()
        return if (hasPatch) w to h else 512 to 512
    }

    private fun preloadModel(spec: SdModelSpec) {
        viewModelScope.launch(Dispatchers.IO) {
            if (_ui.value.isLoadingModel || _ui.value.isGenerating) return@launch
            val settings = _ui.value.settings
            val (w, h) = resolveEffectiveSize(spec, settings)
            _ui.update {
                it.copy(
                    isLoadingModel = true,
                    lastEngineError = null,
                    statusLabel = if (spec.isNpu) "Starting Hexagon NPU…" else "Starting MNN CPU…"
                )
            }
            val ok = try {
                LocalDreamEngine.loadModel(
                    context = appCtx,
                    modelDir = ModelCatalog.getModelDir(appCtx, spec),
                    backendType = spec.backendType,
                    width = w,
                    height = h,
                    listener = null
                )
            } catch (t: Throwable) {
                _toast.tryEmit(t.message ?: "Engine start failed")
                false
            }
            val err = if (ok) null else LocalDreamEngine.getLastError().ifBlank { "Engine failed to start" }
            _ui.update {
                it.copy(
                    isLoadingModel = false,
                    loadedModelId = if (ok) spec.id else null,
                    lastEngineError = err,
                    engineLogPreview = LocalDreamEngine.getRecentLogs(appCtx),
                    statusLabel = ""
                )
            }
            if (!ok && err != null) {
                _toast.tryEmit(err.take(120))
            }
        }
    }

    private fun applyPositiveAndSyncNegative(
        newPrompt: String,
        clearTranslated: Boolean = false,
        translatedOverride: String? = null,
        tamilReadyOverride: Boolean? = null
    ) {
        val curSettings = _ui.value.settings
        val plan = PromptChipCatalog.computeAutoNegativeSync(newPrompt)
        val (syncedNeg, nextAutoTags) = PromptChipCatalog.applyAutoNegativeSync(
            currentNegative = curSettings.negativePrompt,
            previousAutoTags = lastAutoNegativeTags,
            plan = plan
        )
        lastAutoNegativeTags = nextAutoTags
        val nextSettings = if (syncedNeg != curSettings.negativePrompt) {
            curSettings.copy(negativePrompt = syncedNeg).also { settingsStore.save(it) }
        } else {
            curSettings
        }
        _ui.update { cur ->
            cur.copy(
                prompt = newPrompt,
                settings = nextSettings,
                autoSyncedNegCount = nextAutoTags.size,
                lastPosCompressBadge = null,
                lastTranslatedPrompt = when {
                    translatedOverride != null -> translatedOverride
                    clearTranslated || newPrompt.isBlank() -> null
                    else -> cur.lastTranslatedPrompt
                },
                isTamilPackReady = tamilReadyOverride ?: cur.isTamilPackReady
            )
        }
        refreshTokenCounts()
    }

    fun updatePrompt(value: String) {
        applyPositiveAndSyncNegative(value)
    }

    fun updateNegativePrompt(value: String) {
        if (value.isBlank()) {
            lastAutoNegativeTags = emptySet()
        }
        updateSettings { it.copy(negativePrompt = value) }
        _ui.update { cur ->
            cur.copy(
                autoSyncedNegCount = if (value.isBlank()) 0 else cur.autoSyncedNegCount,
                lastNegCompressBadge = null
            )
        }
        refreshTokenCounts()
    }

    fun clearLatestPreview() {
        _ui.update { it.copy(latestResult = null) }
        _toast.tryEmit("Preview cleared (image saved safely in Gallery ✓)")
    }

    fun applyRandomPrompt() {
        applyPositiveAndSyncNegative(PromptEnhancer.randomPrompt(), clearTranslated = true)
    }

    fun translatePromptNow() {
        val current = _ui.value.prompt.trim()
        if (current.isEmpty()) {
            _toast.tryEmit("Type a Tamil prompt first")
            return
        }
        if (!TamilPromptTranslator.containsTamil(current)) {
            _toast.tryEmit("Prompt is already in English")
            return
        }
        if (_ui.value.isTranslatingPrompt) return
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update { it.copy(isTranslatingPrompt = true) }
            try {
                val en = TamilPromptTranslator.translateToEnglish(current) { st ->
                    _toast.tryEmit(st)
                }
                applyPositiveAndSyncNegative(
                    newPrompt = en,
                    translatedOverride = en,
                    tamilReadyOverride = true
                )
                _toast.tryEmit("Translated to English!")
            } catch (t: Throwable) {
                _toast.tryEmit("Connect internet once to download offline Tamil pack (~30 MB)")
            } finally {
                _ui.update { it.copy(isTranslatingPrompt = false) }
            }
        }
    }

    fun downloadTamilPack() {
        if (_ui.value.isTamilPackDownloading) return
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update { it.copy(isTamilPackDownloading = true) }
            try {
                TamilPromptTranslator.downloadModelIfNeeded()
                _ui.update { it.copy(isTamilPackReady = true) }
                _toast.tryEmit("Offline Tamil → English pack ready (~30 MB)!")
            } catch (_: Throwable) {
                _toast.tryEmit("Download failed — check internet connection")
            } finally {
                _ui.update { it.copy(isTamilPackDownloading = false) }
            }
        }
    }

    fun deleteTamilPack() {
        viewModelScope.launch(Dispatchers.IO) {
            TamilPromptTranslator.deleteModel()
            _ui.update { it.copy(isTamilPackReady = false) }
            _toast.tryEmit("Removed offline Tamil pack")
        }
    }

    fun enhancePromptNow() {
        val current = _ui.value.prompt.trim()
        if (current.isEmpty()) {
            _toast.tryEmit("Type a short idea first, then tap ✨")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val hasTamil = TamilPromptTranslator.containsTamil(current)
            if (hasTamil) {
                _ui.update { it.copy(isTranslatingPrompt = true) }
            }
            try {
                val baseEnglish = if (hasTamil) {
                    TamilPromptTranslator.translateToEnglish(current) { st -> _toast.tryEmit(st) }
                } else {
                    current
                }
                val isCloud = _ui.value.settings.useCloudEngine
                val targetBudget = if (isCloud) 500 else 75
                val maxDisplay = if (isCloud) 500 else 77
                val expanded = PromptEnhancer.enhance(
                    raw = baseEnglish,
                    maxTargetTokens = targetBudget,
                    tokenCounter = ::measureRealOrConservativeTokens
                )
                val tokCount = measureRealOrConservativeTokens(expanded)
                withContext(Dispatchers.Main) {
                    applyPositiveAndSyncNegative(
                        newPrompt = expanded,
                        translatedOverride = if (hasTamil) baseEnglish else null,
                        tamilReadyOverride = if (hasTamil) true else null
                    )
                }
                _toast.tryEmit(
                    if (hasTamil) "Translated & Smart Expanded ($tokCount / $maxDisplay tok ✓)"
                    else "Smart Expanded ($tokCount / $maxDisplay tok ✓)"
                )
            } catch (_: Throwable) {
                _toast.tryEmit("Connect internet once to download offline Tamil pack (~30 MB)")
            } finally {
                if (hasTamil) {
                    _ui.update { it.copy(isTranslatingPrompt = false) }
                }
            }
        }
    }

    fun refreshTokenCounts() {
        tokenizeJob?.cancel()
        tokenizeJob = viewModelScope.launch(Dispatchers.IO) {
            if (!LocalDreamEngine.isServerReady()) {
                _ui.update { it.copy(posTokenInfo = null, negTokenInfo = null) }
                return@launch
            }
            val posText = _ui.value.prompt.trim()
            val negText = _ui.value.settings.negativePrompt.trim()
            val posInfo = if (posText.isEmpty()) TokenizeResult(2, 77, -1) else LocalDreamEngine.tokenize(posText)
            val negInfo = if (negText.isEmpty()) TokenizeResult(2, 77, -1) else LocalDreamEngine.tokenize(negText)
            _ui.update { it.copy(posTokenInfo = posInfo, negTokenInfo = negInfo) }
        }
    }

    private fun measureRealOrConservativeTokens(text: String): Int {
        val clean = text.trim()
        if (clean.isEmpty()) return 2
        if (LocalDreamEngine.isServerReady()) {
            LocalDreamEngine.tokenize(clean)?.count?.let { return it }
        }
        return (PromptChipCatalog.estimateClipTokens(clean) * 1.2f).toInt() + 2
    }

    fun compressPositivePrompt() {
        val current = _ui.value.prompt.trim()
        if (current.isEmpty()) {
            _toast.tryEmit("Positive prompt காலியாக உள்ளது")
            return
        }
        val stems = _ui.value.importedEmbeddings.map { it.stem }.toSet()
        val isCloud = _ui.value.settings.useCloudEngine
        val targetBudget = if (isCloud) 500 else 75
        val maxDisplay = if (isCloud) 500 else 77
        viewModelScope.launch(Dispatchers.IO) {
            val serverReady = !isCloud && LocalDreamEngine.isServerReady()
            val res = PromptCompressor.compressPrompt(
                prompt = current,
                isNegative = false,
                protectedEmbeddings = stems,
                maxTargetTokens = targetBudget,
                tokenCounter = ::measureRealOrConservativeTokens
            )
            if (res.compressed != current) {
                val exactPos = if (isCloud) {
                    null
                } else if (serverReady) {
                    LocalDreamEngine.tokenize(res.compressed)
                } else {
                    TokenizeResult(count = res.afterTokens, maxLength = 77, overflowOffset = -1)
                }
                val badge = "${res.beforeTokens} → ${res.afterTokens} ✓"
                withContext(Dispatchers.Main) {
                    applyPositiveAndSyncNegative(res.compressed)
                    _ui.update { it.copy(posTokenInfo = exactPos, lastPosCompressBadge = badge) }
                }
                val diff = res.savedTokens
                _toast.tryEmit(
                    if (diff > 0) "Positive சுருக்கப்பட்டது: ${res.beforeTokens} → ${res.afterTokens} (-$diff tok ✓)"
                    else "Prompt சுத்தமாக்கப்பட்டது (${res.afterTokens} tok ✓)"
                )
            } else if (res.beforeTokens <= targetBudget) {
                _toast.tryEmit("Prompt ஏற்கனவே சுருக்கமாக உள்ளது (${res.beforeTokens} tok ✓)")
            } else {
                _toast.tryEmit("Custom வார்த்தைகள் அதிகம் உள்ளன (${res.beforeTokens} / $maxDisplay tok)")
            }
        }
    }

    fun compressNegativePrompt() {
        val current = _ui.value.settings.negativePrompt.trim()
        if (current.isEmpty()) {
            _toast.tryEmit("Negative prompt காலியாக உள்ளது")
            return
        }
        val stems = _ui.value.importedEmbeddings.map { it.stem }.toSet()
        val isCloud = _ui.value.settings.useCloudEngine
        val targetBudget = if (isCloud) 500 else 75
        val maxDisplay = if (isCloud) 500 else 77
        viewModelScope.launch(Dispatchers.IO) {
            val serverReady = !isCloud && LocalDreamEngine.isServerReady()
            val res = PromptCompressor.compressPrompt(
                prompt = current,
                isNegative = true,
                protectedEmbeddings = stems,
                maxTargetTokens = targetBudget,
                tokenCounter = ::measureRealOrConservativeTokens
            )
            if (res.compressed != current) {
                val nextSettings = _ui.value.settings.copy(negativePrompt = res.compressed)
                settingsStore.save(nextSettings)
                val exactNeg = if (isCloud) {
                    null
                } else if (serverReady) {
                    LocalDreamEngine.tokenize(res.compressed)
                } else {
                    TokenizeResult(count = res.afterTokens, maxLength = 77, overflowOffset = -1)
                }
                val badge = "${res.beforeTokens} → ${res.afterTokens} ✓"
                _ui.update {
                    it.copy(
                        settings = nextSettings,
                        negTokenInfo = exactNeg,
                        lastNegCompressBadge = badge
                    )
                }
                val diff = res.savedTokens
                _toast.tryEmit(
                    if (diff > 0) "Negative சுருக்கப்பட்டது: ${res.beforeTokens} → ${res.afterTokens} (-$diff tok ✓)"
                    else "Negative சுத்தமாக்கப்பட்டது (${res.afterTokens} tok ✓)"
                )
            } else if (res.beforeTokens <= targetBudget) {
                _toast.tryEmit("Negative ஏற்கனவே சுருக்கமாக உள்ளது (${res.beforeTokens} tok ✓)")
            } else {
                _toast.tryEmit("Protected embeddings நீங்கலாக சில வார்த்தைகளைக் குறைக்கவும் (${res.beforeTokens} / $maxDisplay tok)")
            }
        }
    }

    fun importEmbedding(uri: Uri) {
        if (_ui.value.isImportingEmbedding) return
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update { it.copy(isImportingEmbedding = true, embeddingWarning = null) }
            when (val outcome = EmbeddingManager.importFromUri(appCtx, uri)) {
                is ImportEmbeddingOutcome.InvalidFormat -> {
                    _ui.update {
                        it.copy(
                            isImportingEmbedding = false,
                            embeddingWarning = outcome.warningMessage
                        )
                    }
                    _toast.tryEmit(outcome.warningMessage.take(120))
                }
                is ImportEmbeddingOutcome.Success -> {
                    val refreshed = EmbeddingManager.listImported(appCtx)
                    val emb = outcome.embedding
                    val canReloadNow = !_ui.value.isGenerating && !_ui.value.isLoadingModel && _ui.value.isActiveModelDownloaded
                    if (canReloadNow && _ui.value.loadedModelId != null) {
                        LocalDreamEngine.unload()
                        _ui.update {
                            it.copy(
                                isImportingEmbedding = false,
                                importedEmbeddings = refreshed,
                                embeddingWarning = null,
                                loadedModelId = null
                            )
                        }
                        preloadModel(_ui.value.activeModel)
                    } else {
                        _ui.update {
                            it.copy(
                                isImportingEmbedding = false,
                                importedEmbeddings = refreshed,
                                embeddingWarning = null
                            )
                        }
                    }
                    _toast.tryEmit("Imported '${emb.stem}' (${emb.tensorDims} · ${emb.vectorTokens} tok ✓)")
                }
            }
        }
    }

    fun deleteEmbedding(fileName: String) {
        settingsStore.markAutoEmbeddingSeeded()
        viewModelScope.launch(Dispatchers.IO) {
            EmbeddingManager.deleteEmbedding(appCtx, fileName)
            val refreshed = EmbeddingManager.listImported(appCtx)
            val canReloadNow = !_ui.value.isGenerating && !_ui.value.isLoadingModel && _ui.value.isActiveModelDownloaded
            if (canReloadNow && _ui.value.loadedModelId != null) {
                LocalDreamEngine.unload()
                _ui.update {
                    it.copy(
                        importedEmbeddings = refreshed,
                        loadedModelId = null
                    )
                }
                preloadModel(_ui.value.activeModel)
            } else {
                _ui.update { it.copy(importedEmbeddings = refreshed) }
            }
            _toast.tryEmit("Removed $fileName")
        }
    }

    fun dismissEmbeddingWarning() {
        _ui.update { it.copy(embeddingWarning = null) }
    }

    private fun seedRecommendedEmbeddingsIfFirstRun() {
        if (settingsStore.isAutoEmbeddingSeeded()) return
        viewModelScope.launch(Dispatchers.IO) {
            val existingNames = EmbeddingManager.listImported(appCtx)
                .map { it.fileName.lowercase() }
                .toSet()
            val missing = BuiltInEmbeddingCatalog.presets.filter {
                it.recommendedAuto && it.fileName.lowercase() !in existingNames
            }
            if (missing.isEmpty()) {
                settingsStore.markAutoEmbeddingSeeded()
                return@launch
            }
            var downloadedAny = false
            for (preset in missing) {
                val outcome = EmbeddingManager.downloadPreset(appCtx, preset)
                if (outcome is ImportEmbeddingOutcome.Success) {
                    downloadedAny = true
                }
            }
            if (downloadedAny) {
                settingsStore.markAutoEmbeddingSeeded()
                val refreshed = EmbeddingManager.listImported(appCtx)
                val canReloadNow = !_ui.value.isGenerating && !_ui.value.isLoadingModel && _ui.value.isActiveModelDownloaded
                if (canReloadNow && _ui.value.loadedModelId != null) {
                    LocalDreamEngine.unload()
                    _ui.update { it.copy(importedEmbeddings = refreshed, loadedModelId = null) }
                    preloadModel(_ui.value.activeModel)
                } else {
                    _ui.update { it.copy(importedEmbeddings = refreshed) }
                }
                _toast.tryEmit("Smart Boosters ready (Portrait + Negative Saver ✓)")
            }
        }
    }

    fun togglePositivePortraitBooster(enable: Boolean) {
        val stem = BuiltInEmbeddingCatalog.POSITIVE_BOOSTER_STEM
        if (!enable) {
            val next = PromptCompressor.stripTokens(_ui.value.prompt, setOf(stem))
            applyPositiveAndSyncNegative(next)
            _toast.tryEmit("Positive Portrait Booster OFF")
            return
        }
        val preset = BuiltInEmbeddingCatalog.presets.first {
            it.id == BuiltInEmbeddingCatalog.POSITIVE_BOOSTER_ID
        }
        viewModelScope.launch(Dispatchers.IO) {
            val existing = EmbeddingManager.listImported(appCtx)
            val alreadyInstalled = existing.any { it.fileName.equals(preset.fileName, ignoreCase = true) }
            if (!alreadyInstalled) {
                _ui.update {
                    it.copy(
                        downloadingEmbeddingIds = it.downloadingEmbeddingIds + preset.id,
                        embeddingWarning = null
                    )
                }
                when (val outcome = EmbeddingManager.downloadPreset(appCtx, preset)) {
                    is ImportEmbeddingOutcome.InvalidFormat -> {
                        _ui.update {
                            it.copy(
                                downloadingEmbeddingIds = it.downloadingEmbeddingIds - preset.id,
                                embeddingWarning = outcome.warningMessage
                            )
                        }
                        _toast.tryEmit(outcome.warningMessage.take(120))
                        return@launch
                    }
                    is ImportEmbeddingOutcome.Success -> {
                        settingsStore.markAutoEmbeddingSeeded()
                        val refreshed = EmbeddingManager.listImported(appCtx)
                        val canReloadNow = !_ui.value.isGenerating && !_ui.value.isLoadingModel && _ui.value.isActiveModelDownloaded
                        if (canReloadNow && _ui.value.loadedModelId != null) {
                            LocalDreamEngine.unload()
                            _ui.update {
                                it.copy(
                                    downloadingEmbeddingIds = it.downloadingEmbeddingIds - preset.id,
                                    importedEmbeddings = refreshed,
                                    loadedModelId = null
                                )
                            }
                            preloadModel(_ui.value.activeModel)
                        } else {
                            _ui.update {
                                it.copy(
                                    downloadingEmbeddingIds = it.downloadingEmbeddingIds - preset.id,
                                    importedEmbeddings = refreshed
                                )
                            }
                        }
                    }
                }
            }
            val currentTokens = PromptChipCatalog.splitTokens(_ui.value.prompt)
            val nextPrompt = if (currentTokens.any { it.equals(stem, ignoreCase = true) }) {
                _ui.value.prompt.trim()
            } else if (currentTokens.isEmpty()) {
                stem
            } else {
                (currentTokens + stem).joinToString(", ")
            }
            withContext(Dispatchers.Main) {
                applyPositiveAndSyncNegative(nextPrompt)
            }
            _toast.tryEmit("Positive Portrait Booster ON ($stem · 16 tok ✓)")
        }
    }

    fun toggleNegativeTokenSaver(enable: Boolean) {
        val stems = setOf(
            BuiltInEmbeddingCatalog.NEGATIVE_EASY_STEM,
            BuiltInEmbeddingCatalog.NEGATIVE_HAND_STEM
        )
        if (!enable) {
            val nextNeg = PromptCompressor.stripTokens(_ui.value.settings.negativePrompt, stems)
            updateNegativePrompt(nextNeg)
            _toast.tryEmit("Negative Token Saver OFF")
            return
        }
        val targets = BuiltInEmbeddingCatalog.presets.filter {
            it.id == BuiltInEmbeddingCatalog.NEGATIVE_EASY_ID ||
                it.id == BuiltInEmbeddingCatalog.NEGATIVE_HAND_ID
        }
        viewModelScope.launch(Dispatchers.IO) {
            val existingNames = EmbeddingManager.listImported(appCtx)
                .map { it.fileName.lowercase() }
                .toSet()
            val missing = targets.filter { it.fileName.lowercase() !in existingNames }
            if (missing.isNotEmpty()) {
                val ids = missing.map { it.id }.toSet()
                _ui.update {
                    it.copy(
                        downloadingEmbeddingIds = it.downloadingEmbeddingIds + ids,
                        embeddingWarning = null
                    )
                }
                var okAny = false
                var firstErr: String? = null
                for (preset in missing) {
                    when (val outcome = EmbeddingManager.downloadPreset(appCtx, preset)) {
                        is ImportEmbeddingOutcome.Success -> okAny = true
                        is ImportEmbeddingOutcome.InvalidFormat -> if (firstErr == null) firstErr = outcome.warningMessage
                    }
                }
                val refreshed = EmbeddingManager.listImported(appCtx)
                val stillMissing = targets.any { t ->
                    refreshed.none { it.fileName.equals(t.fileName, ignoreCase = true) }
                }
                val canReloadNow = !_ui.value.isGenerating && !_ui.value.isLoadingModel && _ui.value.isActiveModelDownloaded
                if (okAny && canReloadNow && _ui.value.loadedModelId != null) {
                    LocalDreamEngine.unload()
                    _ui.update {
                        it.copy(
                            downloadingEmbeddingIds = it.downloadingEmbeddingIds - ids,
                            importedEmbeddings = refreshed,
                            embeddingWarning = firstErr,
                            loadedModelId = null
                        )
                    }
                    preloadModel(_ui.value.activeModel)
                } else {
                    _ui.update {
                        it.copy(
                            downloadingEmbeddingIds = it.downloadingEmbeddingIds - ids,
                            importedEmbeddings = refreshed,
                            embeddingWarning = firstErr
                        )
                    }
                }
                if (stillMissing) {
                    _toast.tryEmit((firstErr ?: "Download failed — check internet").take(120))
                    return@launch
                }
                settingsStore.markAutoEmbeddingSeeded()
            }

            val nextNeg = PromptCompressor.compressNegativeWithEmbeddings(_ui.value.settings.negativePrompt)
            withContext(Dispatchers.Main) {
                updateNegativePrompt(nextNeg)
            }
            val tokCount = if (LocalDreamEngine.isServerReady()) {
                LocalDreamEngine.tokenize(nextNeg)?.count ?: PromptChipCatalog.estimateClipTokens(nextNeg)
            } else {
                PromptChipCatalog.estimateClipTokens(nextNeg)
            }
            _toast.tryEmit("Negative Token Saver ON ($tokCount / 77 tok ✓)")
        }
    }

    fun downloadEmbeddingPreset(preset: EmbeddingPreset) {
        if (preset.id in _ui.value.downloadingEmbeddingIds) return
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update {
                it.copy(
                    downloadingEmbeddingIds = it.downloadingEmbeddingIds + preset.id,
                    embeddingWarning = null
                )
            }
            when (val outcome = EmbeddingManager.downloadPreset(appCtx, preset)) {
                is ImportEmbeddingOutcome.InvalidFormat -> {
                    _ui.update {
                        it.copy(
                            downloadingEmbeddingIds = it.downloadingEmbeddingIds - preset.id,
                            embeddingWarning = outcome.warningMessage
                        )
                    }
                    _toast.tryEmit(outcome.warningMessage.take(120))
                }
                is ImportEmbeddingOutcome.Success -> {
                    settingsStore.markAutoEmbeddingSeeded()
                    val refreshed = EmbeddingManager.listImported(appCtx)
                    val emb = outcome.embedding
                    val canReloadNow = !_ui.value.isGenerating && !_ui.value.isLoadingModel && _ui.value.isActiveModelDownloaded
                    if (canReloadNow && _ui.value.loadedModelId != null) {
                        LocalDreamEngine.unload()
                        _ui.update {
                            it.copy(
                                downloadingEmbeddingIds = it.downloadingEmbeddingIds - preset.id,
                                importedEmbeddings = refreshed,
                                loadedModelId = null
                            )
                        }
                        preloadModel(_ui.value.activeModel)
                    } else {
                        _ui.update {
                            it.copy(
                                downloadingEmbeddingIds = it.downloadingEmbeddingIds - preset.id,
                                importedEmbeddings = refreshed
                            )
                        }
                    }
                    _toast.tryEmit("Downloaded '${emb.stem}' (${emb.tensorDims} · ${emb.vectorTokens} tok ✓)")
                }
            }
        }
    }

    fun autoDownloadRecommendedEmbeddings() {
        val existingNames = _ui.value.importedEmbeddings.map { it.fileName.lowercase() }.toSet()
        val targets = BuiltInEmbeddingCatalog.presets.filter {
            it.recommendedAuto && it.fileName.lowercase() !in existingNames
        }
        if (targets.isEmpty()) {
            _toast.tryEmit("Recommended Token Savers (EasyNegative + badhandv4) ஏற்கனவே உள்ளன ✓")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val ids = targets.map { it.id }.toSet()
            _ui.update {
                it.copy(
                    downloadingEmbeddingIds = it.downloadingEmbeddingIds + ids,
                    embeddingWarning = null
                )
            }
            var okCount = 0
            var firstErr: String? = null
            for (preset in targets) {
                when (val outcome = EmbeddingManager.downloadPreset(appCtx, preset)) {
                    is ImportEmbeddingOutcome.Success -> okCount++
                    is ImportEmbeddingOutcome.InvalidFormat -> if (firstErr == null) firstErr = outcome.warningMessage
                }
            }
            settingsStore.markAutoEmbeddingSeeded()
            val refreshed = EmbeddingManager.listImported(appCtx)
            val canReloadNow = !_ui.value.isGenerating && !_ui.value.isLoadingModel && _ui.value.isActiveModelDownloaded
            if (okCount > 0 && canReloadNow && _ui.value.loadedModelId != null) {
                LocalDreamEngine.unload()
                _ui.update {
                    it.copy(
                        downloadingEmbeddingIds = it.downloadingEmbeddingIds - ids,
                        importedEmbeddings = refreshed,
                        embeddingWarning = firstErr,
                        loadedModelId = null
                    )
                }
                preloadModel(_ui.value.activeModel)
            } else {
                _ui.update {
                    it.copy(
                        downloadingEmbeddingIds = it.downloadingEmbeddingIds - ids,
                        importedEmbeddings = refreshed,
                        embeddingWarning = firstErr
                    )
                }
            }
            if (okCount > 0) {
                _toast.tryEmit("$okCount Token Saver embeddings downloaded ✓ (+Neg தட்டி சேர்க்கவும்)")
            } else if (firstErr != null) {
                _toast.tryEmit(firstErr.take(120))
            }
        }
    }

    fun insertEmbeddingToken(stem: String, intoNegative: Boolean) {
        if (intoNegative) {
            val cur = _ui.value.settings.negativePrompt.trim()
            val exists = PromptChipCatalog.splitTokens(cur).any { it.equals(stem, ignoreCase = true) }
            if (exists) {
                _toast.tryEmit("'$stem' ஏற்கனவே Negative-ல் உள்ளது")
                return
            }
            val next = if (cur.isEmpty()) stem else "$stem, $cur"
            updateSettings { it.copy(negativePrompt = next) }
            _toast.tryEmit("Added '$stem' to Negative prompt")
        } else {
            val cur = _ui.value.prompt.trim()
            val exists = PromptChipCatalog.splitTokens(cur).any { it.equals(stem, ignoreCase = true) }
            if (exists) {
                _toast.tryEmit("'$stem' ஏற்கனவே Prompt-ல் உள்ளது")
                return
            }
            val next = if (cur.isEmpty()) stem else "$cur, $stem"
            updatePrompt(next)
            _toast.tryEmit("Added '$stem' to Positive prompt")
        }
        refreshTokenCounts()
    }

    private var promptSyncJob: Job? = null

    private fun pushSavedPromptsToCloud(list: List<SavedPromptCombo>, silent: Boolean = false) {
        promptSyncJob?.cancel()
        promptSyncJob = viewModelScope.launch {
            _ui.update { it.copy(isSyncingPrompts = true, promptSyncStatus = "☁️ Syncing…") }
            val res = CloudinaryBrowserRepository.pushSavedPrompts(list)
            res.onSuccess {
                SavedComboStore.clearDeletedIds(appCtx)
                _ui.update { it.copy(isSyncingPrompts = false, promptSyncStatus = "☁️ Synced") }
            }.onFailure {
                _ui.update { it.copy(isSyncingPrompts = false, promptSyncStatus = "Local ✓ (Cloud pending)") }
                if (!silent) {
                    _toast.tryEmit("Local saved ✓ · Cloud sync later")
                }
            }
        }
    }

    fun syncSavedPromptsFromCloud(manual: Boolean = true) {
        viewModelScope.launch {
            _ui.update { it.copy(isSyncingPrompts = true, promptSyncStatus = "☁️ Syncing…") }
            val res = CloudinaryBrowserRepository.fetchSavedPrompts()
            res.onSuccess { cloudList ->
                val (merged, needsPush) = SavedComboStore.mergeWithCloud(appCtx, cloudList)
                _ui.update { it.copy(savedCombos = merged) }
                if (needsPush) {
                    pushSavedPromptsToCloud(merged, silent = !manual)
                } else {
                    _ui.update { it.copy(isSyncingPrompts = false, promptSyncStatus = "☁️ Synced") }
                    if (manual) _toast.tryEmit("☁️ Cloudinary Prompts Synced (${merged.size}) ✓")
                }
            }.onFailure { err ->
                _ui.update { it.copy(isSyncingPrompts = false, promptSyncStatus = "Offline (Local)") }
                if (manual) _toast.tryEmit(err.message ?: "Cloudinary sync failed")
            }
        }
    }

    fun savePromptCombo(name: String, includeNegative: Boolean = false) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val pos = _ui.value.prompt.trim()
        if (pos.isEmpty()) {
            _toast.tryEmit("Save செய்ய Positive Prompt காலியாக உள்ளது")
            return
        }
        val updated = SavedComboStore.save(appCtx, clean, pos, "")
        _ui.update { it.copy(savedCombos = updated) }
        _toast.tryEmit("Saved '$clean' ✓")
        pushSavedPromptsToCloud(updated, silent = true)
    }

    fun updatePromptCombo(id: String, newName: String, newPositivePrompt: String) {
        val cleanName = newName.trim()
        val cleanPos = newPositivePrompt.trim()
        if (cleanName.isEmpty() || cleanPos.isEmpty()) {
            _toast.tryEmit("பெயர் மற்றும் Prompt காலியாக இருக்கக் கூடாது")
            return
        }
        val updated = SavedComboStore.update(appCtx, id, cleanName, cleanPos)
        _ui.update { it.copy(savedCombos = updated) }
        _toast.tryEmit("Updated '$cleanName' ✓")
        pushSavedPromptsToCloud(updated, silent = true)
    }

    fun applyPromptCombo(
        combo: SavedPromptCombo,
        append: Boolean = false,
        replaceAll: Boolean = false
    ) {
        if (combo.positivePrompt.isBlank()) return
        val mode = when {
            replaceAll -> QuickComboApplyMode.REPLACE_ALL
            append -> QuickComboApplyMode.APPEND
            else -> QuickComboApplyMode.SMART_MERGE
        }
        val cur = _ui.value
        val orderedSections = CustomChipStore.buildAllOrderedSections(appCtx)
        val extraByGroup = CustomChipStore.loadAllGroupOptions(appCtx)
        val res = QuickComboMerger.apply(
            currentPrompt = cur.prompt,
            target = combo,
            allCombos = cur.savedCombos,
            mode = mode,
            lastAppliedQualityId = lastAppliedQualityComboId,
            lastAppliedCharacterId = lastAppliedCharacterComboId,
            orderedSections = orderedSections,
            extraByGroup = extraByGroup
        )
        when {
            mode == QuickComboApplyMode.REPLACE_ALL || res.kind == QuickComboKind.CUSTOM -> {
                lastAppliedQualityComboId = if (res.kind == QuickComboKind.QUALITY) combo.id else null
                lastAppliedCharacterComboId = if (res.kind == QuickComboKind.CHARACTER) combo.id else null
            }
            res.kind == QuickComboKind.QUALITY -> {
                lastAppliedQualityComboId = if (res.wasRemoved) null else combo.id
            }
            res.kind == QuickComboKind.CHARACTER -> {
                lastAppliedCharacterComboId = if (res.wasRemoved) null else combo.id
            }
        }
        applyPositiveAndSyncNegative(res.prompt)
        val has85mmFullBodyConflict = !res.wasRemoved &&
            res.prompt.contains("85mm", ignoreCase = true) &&
            PromptChipCatalog.isFullBodyPrompt(res.prompt)
        val toastText = if (has85mmFullBodyConflict) {
            "${res.toastMessage} · குறிப்பு: Full Body-க்கு 85mm-ஐ விட 50mm/35mm சிறந்தது"
        } else {
            res.toastMessage
        }
        _toast.tryEmit(toastText)
    }

    fun deletePromptCombo(id: String) {
        val updated = SavedComboStore.delete(appCtx, id)
        _ui.update { it.copy(savedCombos = updated) }
        _toast.tryEmit("Deleted saved prompt")
        pushSavedPromptsToCloud(updated, silent = true)
    }

    fun setMode(mode: GenMode) {
        val curPrompt = _ui.value.prompt.trim()
        val hasIdentityLine = IMG2IMG_IDENTITY_PROMPT.lowercase() in curPrompt.lowercase()
        val nextPrompt = when (mode) {
            GenMode.IMG2IMG -> {
                if (hasIdentityLine) curPrompt
                else if (curPrompt.isEmpty()) IMG2IMG_IDENTITY_PROMPT
                else "$IMG2IMG_IDENTITY_PROMPT, ${curPrompt.trimStart(',').trim()}"
            }
            GenMode.TXT2IMG -> {
                if (!hasIdentityLine) _ui.value.prompt
                else PromptChipCatalog.splitTokens(curPrompt)
                    .filterNot { it.equals(IMG2IMG_IDENTITY_PROMPT, ignoreCase = true) }
                    .joinToString(", ")
            }
        }
        _ui.update { it.copy(mode = mode) }
        if (nextPrompt != _ui.value.prompt) {
            applyPositiveAndSyncNegative(nextPrompt)
        }
    }

    fun setSourceImageUri(uri: Uri?) {
        _ui.update { it.copy(sourceImageUri = uri) }
    }

    fun useGalleryItemAsImg2Img(item: GalleryItem) {
        val uri = Uri.fromFile(File(item.filePath))
        val raw = item.prompt.trim()
        val nextPrompt = if (IMG2IMG_IDENTITY_PROMPT.lowercase() in raw.lowercase()) {
            raw
        } else if (raw.isEmpty()) {
            IMG2IMG_IDENTITY_PROMPT
        } else {
            "$IMG2IMG_IDENTITY_PROMPT, ${raw.trimStart(',').trim()}"
        }
        _ui.update {
            it.copy(
                mode = GenMode.IMG2IMG,
                sourceImageUri = uri
            )
        }
        applyPositiveAndSyncNegative(nextPrompt)
        _toast.tryEmit("Loaded into Img2Img!")
    }

    fun updateSettings(transform: (StudioSettings) -> StudioSettings) {
        val cur = _ui.value
        val next = transform(cur.settings)
        val activeSpec = cur.models.firstOrNull { it.id == next.selectedModelId } ?: cur.activeModel
        val (effW, effH) = resolveEffectiveSize(activeSpec, next)
        settingsStore.save(next)
        _ui.update {
            it.copy(
                settings = next,
                effectiveLocalWidth = effW,
                effectiveLocalHeight = effH
            )
        }
    }

    fun verifyCloudflareToken() {
        val s = _ui.value.settings
        if (_ui.value.isTestingCloudToken) return
        viewModelScope.launch {
            _ui.update { it.copy(isTestingCloudToken = true, cloudTokenStatus = "Checking Cloudflare…") }
            val res = CloudflareAiClient.verifyToken(s.cloudflareAccountId, s.cloudflareApiToken)
            res.onSuccess { msg ->
                _ui.update { it.copy(isTestingCloudToken = false, cloudTokenStatus = msg) }
                _toast.tryEmit(msg)
            }.onFailure { err ->
                val msg = err.message ?: "Verification failed"
                _ui.update { it.copy(isTestingCloudToken = false, cloudTokenStatus = msg) }
                _toast.tryEmit(msg.take(140))
            }
        }
    }

    fun verifyAiHordeKey() {
        val s = _ui.value.settings
        if (_ui.value.isTestingHordeKey) return
        viewModelScope.launch {
            _ui.update { it.copy(isTestingHordeKey = true, hordeKeyStatus = "Checking AI Horde…") }
            val res = AiHordeClient.verifyKey(s.aiHordeApiKey)
            res.onSuccess { msg ->
                _ui.update { it.copy(isTestingHordeKey = false, hordeKeyStatus = msg) }
                _toast.tryEmit(msg)
            }.onFailure { err ->
                val msg = err.message ?: "AI Horde check failed"
                _ui.update { it.copy(isTestingHordeKey = false, hordeKeyStatus = msg) }
                _toast.tryEmit(msg.take(140))
            }
        }
    }

    fun refreshAiHordeModels() {
        if (_ui.value.isRefreshingHordeModels) return
        viewModelScope.launch {
            _ui.update { it.copy(isRefreshingHordeModels = true) }
            val res = AiHordeClient.fetchOnlineModels()
            res.onSuccess { list ->
                _ui.update { it.copy(isRefreshingHordeModels = false, hordeModels = list) }
                val onlineCount = list.count { it.workerCount > 0 }
                _toast.tryEmit("AI Horde: $onlineCount online models updated ✓")
            }.onFailure { err ->
                _ui.update { it.copy(isRefreshingHordeModels = false) }
                _toast.tryEmit(err.message?.take(120) ?: "Could not fetch online models")
            }
        }
    }

    fun generate(
        onNeedModelDownload: () -> Unit = {},
        onNeedCloudSetup: () -> Unit = {}
    ) {
        val cur = _ui.value
        if (cur.isGenerating) return
        val isCloud = cur.settings.useCloudEngine
        val isHorde = isCloud && cur.settings.cloudProvider == CloudProvider.AI_HORDE
        val isCloudflare = isCloud && cur.settings.cloudProvider == CloudProvider.CLOUDFLARE
        val spec = cur.activeModel
        val cloudModel = CloudflareAiClient.findModel(cur.settings.cloudModelId)
        val hordeModel = AiHordeClient.findModel(cur.settings.aiHordeModelId, cur.hordeModels)

        if (isCloudflare) {
            if (cur.settings.cloudflareAccountId.isBlank() || cur.settings.cloudflareApiToken.isBlank()) {
                _toast.tryEmit("Settings → Cloud HD-ல் Account ID & API Token கொடுக்கவும்")
                onNeedCloudSetup()
                return
            }
        } else if (!isCloud) {
            if (!cur.isActiveModelDownloaded) {
                _toast.tryEmit("Download ${spec.name} first!")
                onNeedModelDownload()
                return
            }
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
        if (isCloudflare && cur.mode == GenMode.IMG2IMG && !cloudModel.supportsImg2Img) {
            _toast.tryEmit("${cloudModel.shortName} Txt2Img மட்டும்; Img2Img-க்கு FLUX.2 அல்லது SDXL தேர்வு செய்க")
            return
        }
        if (!isCloud && cur.mode == GenMode.IMG2IMG && !ModelCatalog.hasImg2ImgSupport(appCtx, spec)) {
            _toast.tryEmit("Selected model package does not include Img2Img encoder")
            return
        }

        val hasTamil = TamilPromptTranslator.containsTamil(rawPrompt)

        activeGenJob?.cancel()
        timerJob?.cancel()

        val startMs = System.currentTimeMillis()
        val (effW, effH) = resolveEffectiveSize(spec, cur.settings)
        _ui.update {
            it.copy(
                isGenerating = true,
                lastEngineError = null,
                elapsedSec = 0,
                stepCompleted = 0,
                stepTotal = if (isCloud) 0 else cur.settings.steps,
                statusLabel = if (hasTamil) {
                    "Translating Tamil → English…"
                } else if (isHorde) {
                    "Connecting AI Horde · ${hordeModel.shortName}…"
                } else if (isCloudflare) {
                    "Sending to ${cloudModel.shortName} (Cloud HD)…"
                } else if (cur.loadedModelId == spec.id) {
                    "Encoding prompt…"
                } else if (spec.isNpu) {
                    "Starting Hexagon NPU…"
                } else {
                    "Starting MNN CPU…"
                }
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
                        val label = when (stage) {
                            "loading" -> detail.ifBlank { "Starting engine…" }
                            "encoding" -> "Encoding prompt…"
                            "decoding" -> "Decoding high-detail image…"
                            "sampling" -> if (total > 0) "Step $completed / $total" else "Sampling…"
                            else -> detail.ifBlank { "Generating…" }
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

                if (cur.mode == GenMode.IMG2IMG && cur.sourceImageUri != null) {
                    initBmp = decodeBitmapFromUri(cur.sourceImageUri)
                        ?: throw IllegalStateException("Could not read selected source photo")
                }

                val englishPrompt = if (hasTamil) {
                    try {
                        val translated = TamilPromptTranslator.translateToEnglish(rawPrompt) { st ->
                            _ui.update { it.copy(statusLabel = st) }
                        }
                        _ui.update {
                            it.copy(
                                lastTranslatedPrompt = translated,
                                isTamilPackReady = true,
                                statusLabel = if (isHorde) "Connecting AI Horde · ${hordeModel.shortName}…" else if (isCloudflare) "Sending to ${cloudModel.shortName} (Cloud HD)…" else if (cur.loadedModelId == spec.id) "Encoding prompt…" else if (spec.isNpu) "Starting Hexagon NPU…" else "Starting MNN CPU…"
                            )
                        }
                        translated
                    } catch (_: Throwable) {
                        throw IllegalStateException("Connect internet once to download offline Tamil pack (~30 MB)")
                    }
                } else {
                    _ui.update { it.copy(lastTranslatedPrompt = null) }
                    rawPrompt
                }
                val orderedSections = CustomChipStore.buildAllOrderedSections(appCtx)
                val extraByGroup = CustomChipStore.loadAllGroupOptions(appCtx)
                val sanitizedPrompt = PromptChipCatalog.cleanPrompt(englishPrompt)
                val prioritizedPrompt = PromptChipCatalog.reorderPromptByPriority(
                    prompt = sanitizedPrompt,
                    orderedSections = orderedSections,
                    extraByGroup = extraByGroup
                )
                val coalescedPrompt = PromptChipCatalog.coalescePromptForInference(prioritizedPrompt)
                val finalPrompt = if (cur.settings.autoEnhancePrompt) {
                    PromptEnhancer.enhance(
                        raw = coalescedPrompt,
                        maxTargetTokens = if (isCloud) 500 else 75,
                        tokenCounter = ::measureRealOrConservativeTokens
                    )
                } else {
                    coalescedPrompt
                }

                val counterNeg = PromptChipCatalog.autoCounterNegatives(finalPrompt)
                val baseNeg = cur.settings.negativePrompt.trim()
                val effectiveNegative = if (counterNeg.isBlank()) {
                    baseNeg
                } else {
                    val existingLower = baseNeg.split(",").map { it.trim().lowercase() }.toSet()
                    val extraNegTokens = counterNeg.split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() && it.lowercase() !in existingLower }
                    when {
                        extraNegTokens.isEmpty() -> baseNeg
                        baseNeg.isEmpty() -> extraNegTokens.joinToString(", ")
                        else -> "$baseNeg, ${extraNegTokens.joinToString(", ")}"
                    }
                }

                val actualSeed = if (cur.settings.parsedSeed < 0L) {
                    (1L..Int.MAX_VALUE.toLong()).random()
                } else {
                    cur.settings.parsedSeed
                }

                val outBmp: Bitmap? = if (isHorde) {
                    _ui.update {
                        it.copy(
                            statusLabel = "Submitting to AI Horde · ${hordeModel.shortName}…",
                            stepCompleted = 0,
                            stepTotal = 0
                        )
                    }
                    val hordeRes = AiHordeClient.generateImage(
                        apiKeyRaw = cur.settings.aiHordeApiKey,
                        modelId = hordeModel.id,
                        prompt = finalPrompt,
                        negativePrompt = effectiveNegative,
                        width = cur.settings.aiHordeWidth,
                        height = cur.settings.aiHordeHeight,
                        steps = cur.settings.aiHordeSteps,
                        cfgScale = cur.settings.cfgScale,
                        seed = actualSeed,
                        initBitmap = initBmp,
                        img2ImgStrength = cur.settings.img2ImgStrength,
                        onStatus = { st ->
                            _ui.update { it.copy(statusLabel = st) }
                        }
                    )
                    if (hordeRes.isFailure) {
                        val errMsg = hordeRes.exceptionOrNull()?.message ?: "AI Horde generation failed"
                        if (errMsg == "CANCELLED") {
                            _toast.tryEmit("Generation stopped")
                        } else {
                            _ui.update { it.copy(lastEngineError = errMsg) }
                            _toast.tryEmit(errMsg.take(140))
                        }
                        return@launch
                    }
                    hordeRes.getOrNull()
                } else if (isCloudflare) {
                    _ui.update {
                        it.copy(
                            statusLabel = "Generating with ${cloudModel.shortName} (Cloud HD)…",
                            stepCompleted = 0,
                            stepTotal = 0
                        )
                    }
                    val cloudW = if (cloudModel.supportsCustomSize) cur.settings.cloudWidth else 1024
                    val cloudH = if (cloudModel.supportsCustomSize) cur.settings.cloudHeight else 1024
                    val cloudSteps = cur.settings.cloudSteps.coerceIn(1, cloudModel.maxSteps)
                    val cloudRes = CloudflareAiClient.generateImage(
                        accountIdRaw = cur.settings.cloudflareAccountId,
                        apiTokenRaw = cur.settings.cloudflareApiToken,
                        model = cloudModel,
                        prompt = finalPrompt,
                        negativePrompt = effectiveNegative,
                        width = cloudW,
                        height = cloudH,
                        steps = cloudSteps,
                        cfgScale = cur.settings.cfgScale,
                        seed = actualSeed,
                        initBitmap = initBmp,
                        img2ImgStrength = cur.settings.img2ImgStrength
                    )
                    if (cloudRes.isFailure) {
                        val errMsg = cloudRes.exceptionOrNull()?.message ?: "Cloud HD generation failed"
                        if (errMsg == "CANCELLED") {
                            _toast.tryEmit("Generation stopped")
                        } else {
                            _ui.update { it.copy(lastEngineError = errMsg) }
                            _toast.tryEmit(errMsg.take(140))
                        }
                        return@launch
                    }
                    cloudRes.getOrNull()
                } else {
                    LocalDreamEngine.generateImage(
                        context = appCtx,
                        modelDir = ModelCatalog.getModelDir(appCtx, spec),
                        backendType = spec.backendType,
                        prompt = finalPrompt,
                        negativePrompt = effectiveNegative,
                        width = effW,
                        height = effH,
                        steps = cur.settings.steps,
                        cfgScale = cur.settings.cfgScale,
                        seed = actualSeed,
                        scheduler = cur.settings.scheduler,
                        useOpenCl = cur.settings.useOpenCl,
                        initBitmap = initBmp,
                        strength = cur.settings.img2ImgStrength,
                        listener = listener
                    )
                }

                if (outBmp == null) {
                    val err = LocalDreamEngine.getLastError()
                    if (err == "CANCELLED") {
                        _toast.tryEmit("Generation stopped")
                    } else {
                        val msg = err.ifBlank { "Generation failed — check Engine Log in Settings" }
                        _ui.update {
                            it.copy(
                                lastEngineError = msg,
                                engineLogPreview = LocalDreamEngine.getRecentLogs(appCtx)
                            )
                        }
                        _toast.tryEmit(msg.take(140))
                    }
                    return@launch
                }

                if (!isCloud) {
                    _ui.update { it.copy(loadedModelId = spec.id) }
                }
                var finalBitmap = outBmp
                var faceFixedCount = 0
                if (cur.settings.autoFaceDetailer && cur.isActiveModelDownloaded && ModelCatalog.hasImg2ImgSupport(appCtx, spec)) {
                    _ui.update {
                        it.copy(
                            statusLabel = "Detecting face (HD Face Pass 2)…",
                            stepCompleted = 0,
                            stepTotal = cur.settings.steps
                        )
                    }
                    val faceListener = object : SdProgressListener {
                        override fun onProgress(stage: String, detail: String, completed: Long, total: Long) {
                            val label = when (stage) {
                                "decoding" -> "Blending HD Face…"
                                "sampling" -> if (total > 0) "HD Face · Step $completed / $total" else "Refining face…"
                                "encoding" -> "Preparing HD Face…"
                                else -> "Refining face…"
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
                    val faceRes = FaceDetailer.refineFaces(
                        context = appCtx,
                        source = outBmp,
                        spec = spec,
                        settings = cur.settings,
                        userPrompt = finalPrompt,
                        userNegative = effectiveNegative,
                        baseSeed = actualSeed,
                        isManual = false,
                        listener = faceListener
                    )
                    if (faceRes.facesRefined > 0 && faceRes.bitmap !== outBmp) {
                        outBmp.recycle()
                        finalBitmap = faceRes.bitmap
                        faceFixedCount = faceRes.facesRefined
                    } else if (faceRes.skippedReason == "CANCELLED" || LocalDreamEngine.getLastError() == "CANCELLED") {
                        _toast.tryEmit("HD Face stopped — saved Pass 1")
                    }
                }
                var handFixedCount = 0
                if (cur.settings.autoHandDetailer && cur.isActiveModelDownloaded && ModelCatalog.hasImg2ImgSupport(appCtx, spec) && LocalDreamEngine.getLastError() != "CANCELLED") {
                    _ui.update {
                        it.copy(
                            statusLabel = "Detecting hands…",
                            stepCompleted = 0,
                            stepTotal = cur.settings.faceDetailerSteps
                        )
                    }
                    val handListener = object : SdProgressListener {
                        override fun onProgress(stage: String, detail: String, completed: Long, total: Long) {
                            val label = when (stage) {
                                "decoding" -> "Blending HD Hands…"
                                "sampling" -> if (total > 0) "HD Hands · Step $completed / $total" else "Refining hands…"
                                "encoding" -> "Preparing HD Hands…"
                                else -> "Refining hands…"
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
                    val prevBitmap = finalBitmap
                    val handRes = HandDetailer.refineHands(
                        context = appCtx,
                        source = prevBitmap,
                        spec = spec,
                        settings = cur.settings,
                        userPrompt = finalPrompt,
                        userNegative = effectiveNegative,
                        baseSeed = actualSeed,
                        isManual = false,
                        listener = handListener
                    )
                    if (handRes.handsRefined > 0 && handRes.bitmap !== prevBitmap) {
                        prevBitmap.recycle()
                        finalBitmap = handRes.bitmap
                        handFixedCount = handRes.handsRefined
                    } else if (handRes.skippedReason == "CANCELLED" || LocalDreamEngine.getLastError() == "CANCELLED") {
                        _toast.tryEmit("HD Hands stopped — saved previous pass")
                    }
                }
                var faceSwappedName: String? = null
                val shouldHandoffFaceFusion = hasHostFaceFusion() &&
                    cur.settings.autoFaceSwap &&
                    LocalDreamEngine.getLastError() != "CANCELLED"
                if (cur.settings.autoFaceSwap && !hasHostFaceFusion() && LocalDreamEngine.getLastError() != "CANCELLED") {
                    if (OnnxFaceModelManager.hasSwapPipeline(appCtx)) {
                        val charId = cur.settings.faceSwapCharId.ifBlank { "kiruthika" }
                        val charName = cur.settings.faceSwapCharName.ifBlank { "கிருத்திகா" }
                        _ui.update {
                            it.copy(
                                statusLabel = "Loading $charName face…",
                                stepCompleted = 0,
                                stepTotal = 0
                            )
                        }
                        val srcFaceFile = ensureCharacterAvatarFile(charId, cur.settings.faceSwapAvatarUrl)
                        val srcFaceBmp = srcFaceFile?.let { f -> BitmapFactory.decodeFile(f.absolutePath) }
                        if (srcFaceBmp != null) {
                            try {
                                val prevBmp = finalBitmap
                                val swapRes = OnnxFaceSwapEngine.swapStill(
                                    ctx = appCtx,
                                    sourceBitmap = srcFaceBmp,
                                    targetBitmap = prevBmp,
                                    opts = FaceSwapOptions(preferInswapper = cur.settings.faceSwapPreferInswapper),
                                    onStage = { stage ->
                                        _ui.update { it.copy(statusLabel = stage) }
                                    }
                                )
                                if (swapRes.bitmap != null && swapRes.faces > 0) {
                                    prevBmp.recycle()
                                    finalBitmap = swapRes.bitmap
                                    faceSwappedName = charName
                                } else if (!swapRes.error.isNullOrBlank()) {
                                    _toast.tryEmit("Face Swap skipped: ${swapRes.error}")
                                }
                            } finally {
                                srcFaceBmp.recycle()
                            }
                        } else {
                            _toast.tryEmit("Could not load $charName Cloudinary photo for Face Swap")
                        }
                    } else {
                        _toast.tryEmit("Saved! Download InSwapper models for Auto Face Swap.")
                    }
                }
                val totalSec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                val suffixParts = buildList {
                    when {
                        faceFixedCount > 0 && handFixedCount > 0 -> add("HD Face+Hands")
                        faceFixedCount > 0 -> add("HD Face")
                        handFixedCount > 0 -> add("HD Hands")
                    }
                    if (!faceSwappedName.isNullOrBlank()) add("FaceSwap($faceSwappedName)")
                }
                val suffixTag = if (suffixParts.isEmpty()) "" else " · ${suffixParts.joinToString(" · ")}" 
                val baseModelLabel = when {
                    isHorde -> "AI Horde · ${hordeModel.shortName}"
                    isCloudflare -> "Cloud · ${cloudModel.shortName}"
                    else -> spec.name
                }
                val usedSteps = when {
                    isHorde -> cur.settings.aiHordeSteps.coerceIn(10, 50)
                    isCloudflare -> cur.settings.cloudSteps.coerceIn(1, cloudModel.maxSteps)
                    else -> cur.settings.steps
                }
                val saved = galleryRepo.saveGenerated(
                    bitmap = finalBitmap,
                    prompt = finalPrompt,
                    modelName = "$baseModelLabel$suffixTag",
                    steps = usedSteps,
                    cfgScale = cur.settings.cfgScale,
                    seed = actualSeed,
                    elapsedSeconds = totalSec,
                    isImg2Img = cur.mode == GenMode.IMG2IMG
                )
                finalBitmap.recycle()
                val updatedGallery = galleryRepo.loadAll()
                _ui.update {
                    it.copy(
                        latestResult = saved,
                        gallery = updatedGallery,
                        engineLogPreview = LocalDreamEngine.getRecentLogs(appCtx)
                    )
                }
                if (shouldHandoffFaceFusion) {
                    val charId = cur.settings.faceSwapCharId.ifBlank { "kiruthika" }
                    val charName = cur.settings.faceSwapCharName.ifBlank { "கிருத்திகா" }
                    _ui.update { it.copy(statusLabel = "Opening FaceFusion ($charName)…") }
                    val srcSource = resolveCharacterFaceSource(charId, cur.settings.faceSwapAvatarUrl)
                    if (!srcSource.isNullOrBlank()) {
                        _toast.tryEmit("Opening FaceFusion ($charName)…")
                        _launchFaceFusion.tryEmit(
                            FaceFusionBridgeRequest(
                                sourceUrl = srcSource,
                                targetPath = saved.filePath,
                                characterName = charName,
                                prompt = finalPrompt,
                            )
                        )
                    } else {
                        _toast.tryEmit("Saved! Could not load $charName Cloudinary photo for FaceFusion.")
                    }
                } else {
                    val doneMsg = when {
                        !faceSwappedName.isNullOrBlank() -> "Done + Face Swap ($faceSwappedName) in ${saved.formattedElapsed()}!"
                        faceFixedCount > 0 && handFixedCount > 0 -> "Done + HD Face & Hands in ${saved.formattedElapsed()}!"
                        faceFixedCount > 0 -> "Done + HD Face in ${saved.formattedElapsed()}!"
                        handFixedCount > 0 -> "Done + HD Hands in ${saved.formattedElapsed()}!"
                        else -> "Done in ${saved.formattedElapsed()}!"
                    }
                    _toast.tryEmit(doneMsg)
                }
            } catch (t: Throwable) {
                val msg = t.message ?: "Generation error"
                _ui.update {
                    it.copy(
                        lastEngineError = msg,
                        engineLogPreview = LocalDreamEngine.getRecentLogs(appCtx)
                    )
                }
                _toast.tryEmit(msg.take(140))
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
        LocalDreamEngine.cancel()
        CloudflareAiClient.cancel()
        AiHordeClient.cancel()
        _ui.update { it.copy(statusLabel = "Stopping…") }
    }

    fun fixFaceOnGalleryItem(item: GalleryItem, onNeedModelDownload: () -> Unit = {}) {
        val cur = _ui.value
        if (cur.isGenerating) return
        val spec = cur.activeModel
        if (!cur.isActiveModelDownloaded) {
            _toast.tryEmit("Download ${spec.name} first!")
            onNeedModelDownload()
            return
        }
        if (!ModelCatalog.hasImg2ImgSupport(appCtx, spec)) {
            _toast.tryEmit("Selected model package lacks vae_encoder for Fix Face")
            return
        }
        val file = File(item.filePath)
        if (!file.exists()) {
            _toast.tryEmit("Image file not found")
            return
        }

        activeGenJob?.cancel()
        timerJob?.cancel()
        val startMs = System.currentTimeMillis()
        _ui.update {
            it.copy(
                isGenerating = true,
                lastEngineError = null,
                elapsedSec = 0,
                stepCompleted = 0,
                stepTotal = cur.settings.steps,
                statusLabel = "Detecting face…"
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
            var srcBmp: Bitmap? = null
            try {
                srcBmp = BitmapFactory.decodeFile(file.absolutePath)
                    ?: throw IllegalStateException("Could not decode image")
                var workingBmp: Bitmap = srcBmp
                var facesFixed = 0
                var handsFixed = 0
                var lastReason: String? = null

                val faceListener = object : SdProgressListener {
                    override fun onProgress(stage: String, detail: String, completed: Long, total: Long) {
                        val label = when (stage) {
                            "loading" -> detail.ifBlank { "Starting engine…" }
                            "encoding" -> "Encoding cropped face…"
                            "decoding" -> "Blending HD Face…"
                            "sampling" -> if (total > 0) "Fix Face · Step $completed / $total" else "Refining face…"
                            else -> "Refining face…"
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
                val basePrompt = item.prompt.ifBlank { cur.prompt }
                val faceRes = FaceDetailer.refineFaces(
                    context = appCtx,
                    source = workingBmp,
                    spec = spec,
                    settings = cur.settings,
                    userPrompt = basePrompt,
                    userNegative = cur.settings.negativePrompt,
                    baseSeed = item.seed,
                    isManual = true,
                    listener = faceListener
                )
                if (faceRes.facesRefined > 0 && faceRes.bitmap !== workingBmp) {
                    workingBmp = faceRes.bitmap
                    facesFixed = faceRes.facesRefined
                } else {
                    lastReason = faceRes.skippedReason
                }

                if (LocalDreamEngine.getLastError() != "CANCELLED" && lastReason != "CANCELLED") {
                    _ui.update { it.copy(statusLabel = "Detecting hands…", stepCompleted = 0) }
                    val handListener = object : SdProgressListener {
                        override fun onProgress(stage: String, detail: String, completed: Long, total: Long) {
                            val label = when (stage) {
                                "loading" -> detail.ifBlank { "Starting engine…" }
                                "encoding" -> "Encoding cropped hand…"
                                "decoding" -> "Blending HD Hands…"
                                "sampling" -> if (total > 0) "Fix Hands · Step $completed / $total" else "Refining hands…"
                                else -> "Refining hands…"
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
                    val handRes = HandDetailer.refineHands(
                        context = appCtx,
                        source = workingBmp,
                        spec = spec,
                        settings = cur.settings,
                        userPrompt = basePrompt,
                        userNegative = cur.settings.negativePrompt,
                        baseSeed = item.seed,
                        isManual = true,
                        listener = handListener
                    )
                    if (handRes.handsRefined > 0 && handRes.bitmap !== workingBmp) {
                        if (workingBmp !== srcBmp) workingBmp.recycle()
                        workingBmp = handRes.bitmap
                        handsFixed = handRes.handsRefined
                    } else if (facesFixed == 0) {
                        lastReason = handRes.skippedReason
                    }
                }

                if (facesFixed > 0 || handsFixed > 0) {
                    _ui.update { it.copy(loadedModelId = spec.id) }
                    val totalSec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                    val tag = when {
                        facesFixed > 0 && handsFixed > 0 -> "Face+Hand Fix"
                        facesFixed > 0 -> "Face Fix"
                        else -> "Hand Fix"
                    }
                    val saved = galleryRepo.saveGenerated(
                        bitmap = workingBmp,
                        prompt = item.prompt,
                        modelName = "${spec.name} · $tag",
                        steps = cur.settings.steps,
                        cfgScale = cur.settings.cfgScale,
                        seed = item.seed,
                        elapsedSeconds = totalSec,
                        isImg2Img = true
                    )
                    if (workingBmp !== srcBmp) workingBmp.recycle()
                    val updatedGallery = galleryRepo.loadAll()
                    _ui.update {
                        it.copy(
                            latestResult = saved,
                            gallery = updatedGallery,
                            engineLogPreview = LocalDreamEngine.getRecentLogs(appCtx)
                        )
                    }
                    val msg = when {
                        facesFixed > 0 && handsFixed > 0 -> "Face & hands fixed in ${saved.formattedElapsed()}!"
                        facesFixed > 0 -> "Face fixed in ${saved.formattedElapsed()}!"
                        else -> "Hands fixed in ${saved.formattedElapsed()}!"
                    }
                    _toast.tryEmit(msg)
                } else {
                    val reason = lastReason ?: LocalDreamEngine.getLastError()
                    if (reason == "CANCELLED") {
                        _toast.tryEmit("HD Fix stopped")
                    } else {
                        _toast.tryEmit("No face or hands detected in this photo")
                    }
                }
            } catch (t: Throwable) {
                val msg = t.message ?: "Fix Face error"
                _ui.update { it.copy(lastEngineError = msg) }
                _toast.tryEmit(msg.take(140))
            } finally {
                srcBmp?.recycle()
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

    fun uploadToCloudinary(
        item: GalleryItem,
        targetFolder: String = CloudinaryUploader.DEFAULT_FOLDER,
        folderLabel: String = "Offline Dream"
    ) {
        if (item.id in _ui.value.uploadingCloudIds) return
        viewModelScope.launch {
            _ui.update { it.copy(uploadingCloudIds = it.uploadingCloudIds + item.id) }
            val result = CloudinaryUploader.uploadImage(
                filePath = item.filePath,
                folder = targetFolder,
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
                _toast.tryEmit("Saved to Cloudinary ($folderLabel) ✓")
            }.onFailure { err ->
                _toast.tryEmit(err.message ?: "Cloudinary upload failed")
            }
            _ui.update { it.copy(uploadingCloudIds = it.uploadingCloudIds - item.id) }
        }
    }

    private fun initFaceSwapState(loadedSettings: StudioSettings) {
        viewModelScope.launch {
            OnnxFaceModelDownloader.state.collect { fds ->
                _ui.update { it.copy(faceSwapDownloadState = fds) }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            if (!OnnxFaceModelManager.hasSwapPipeline(appCtx)) {
                OnnxFaceModelManager.scanSharedDownloads(appCtx, overwriteExisting = false)
            }
            refreshFaceSwapModelsSync()
            val cachedFile = CloudinaryBrowserRepository.cachedCharacterAvatarFile(appCtx, loadedSettings.faceSwapCharId)
            if (cachedFile != null) {
                _ui.update { it.copy(faceSwapAvatarPath = cachedFile.absolutePath) }
            }
            val chars = CloudinaryBrowserRepository.fetchCharacters()
            val choices = runCatching {
                CloudinaryBrowserRepository.fetchSavedAvatars(loadedSettings.faceSwapCharId)
            }.getOrDefault(emptyList())
            _ui.update {
                it.copy(
                    faceSwapCharacters = chars,
                    faceSwapAvatarChoices = choices,
                )
            }
            if (cachedFile == null) {
                ensureCharacterAvatarFile(loadedSettings.faceSwapCharId, loadedSettings.faceSwapAvatarUrl)
            }
        }
    }

    private fun refreshFaceSwapModelsSync() {
        val slots = OnnxFaceModelManager.statuses(appCtx)
        val ready = OnnxFaceModelManager.hasSwapPipeline(appCtx)
        val missing = OnnxFaceModelManager.missingText(appCtx)
        _ui.update {
            it.copy(
                faceSwapSlots = slots,
                isFaceSwapReady = ready,
                faceSwapMissingText = missing,
            )
        }
    }

    private suspend fun ensureCharacterAvatarFile(charId: String, savedUrl: String): File? {
        val cached = CloudinaryBrowserRepository.cachedCharacterAvatarFile(appCtx, charId)
        if (cached != null) return cached
        _ui.update { it.copy(isLoadingFaceSwapAvatar = true) }
        return try {
            val url = savedUrl.takeIf { it.startsWith("http") }
                ?: CloudinaryBrowserRepository.resolveCharacterAvatarUrl(charId)
            if (url.isNullOrBlank()) return null
            val dl = CloudinaryBrowserRepository.downloadCharacterAvatarFile(appCtx, charId, url)
            val file = dl.getOrNull()
            if (file != null) {
                updateSettings { s ->
                    if (s.faceSwapCharId == charId) s.copy(faceSwapAvatarUrl = url) else s
                }
                _ui.update { cur ->
                    if (cur.settings.faceSwapCharId == charId) {
                        cur.copy(faceSwapAvatarPath = file.absolutePath)
                    } else cur
                }
            }
            file
        } finally {
            _ui.update { it.copy(isLoadingFaceSwapAvatar = false) }
        }
    }

    private suspend fun resolveCharacterFaceSource(charId: String, savedUrl: String): String? {
        val cached = ensureCharacterAvatarFile(charId, savedUrl)
        if (cached != null && cached.exists()) return cached.absolutePath
        if (savedUrl.isNotBlank()) return savedUrl
        return runCatching { CloudinaryBrowserRepository.resolveCharacterAvatarUrl(charId) }.getOrNull()
    }

    fun toggleAutoFaceSwap(enabled: Boolean, onNeedModelSetup: () -> Unit = {}) {
        updateSettings { it.copy(autoFaceSwap = enabled) }
        if (enabled && !hasHostFaceFusion() && !OnnxFaceModelManager.hasSwapPipeline(appCtx)) {
            onNeedModelSetup()
        }
    }

    fun toggleFaceSwapMirror(useMirror: Boolean) {
        updateSettings { it.copy(faceSwapUseMirror = useMirror) }
    }

    fun toggleFaceSwapPreferInswapper(preferInswapper: Boolean) {
        updateSettings { it.copy(faceSwapPreferInswapper = preferInswapper) }
    }

    fun selectFaceSwapCharacter(char: CloudFolderItem, preferredAvatarUrl: String? = null) {
        val charChanged = _ui.value.settings.faceSwapCharId != char.id
        updateSettings {
            it.copy(
                faceSwapCharId = char.id,
                faceSwapCharName = char.name,
                faceSwapAvatarUrl = preferredAvatarUrl ?: if (charChanged) "" else it.faceSwapAvatarUrl,
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update { it.copy(isLoadingFaceSwapAvatar = true) }
            try {
                val choices = runCatching {
                    CloudinaryBrowserRepository.fetchSavedAvatars(char.id)
                }.getOrDefault(emptyList())
                _ui.update { it.copy(faceSwapAvatarChoices = choices) }

                val cached = if (preferredAvatarUrl == null) {
                    CloudinaryBrowserRepository.cachedCharacterAvatarFile(appCtx, char.id)
                } else null

                if (cached != null) {
                    _ui.update { it.copy(faceSwapAvatarPath = cached.absolutePath) }
                } else {
                    val targetUrl = preferredAvatarUrl
                        ?: choices.firstOrNull()?.url
                        ?: CloudinaryBrowserRepository.resolveCharacterAvatarUrl(char.id)
                    if (!targetUrl.isNullOrBlank()) {
                        val res = CloudinaryBrowserRepository.downloadCharacterAvatarFile(appCtx, char.id, targetUrl)
                        res.onSuccess { f ->
                            updateSettings { s ->
                                if (s.faceSwapCharId == char.id) s.copy(faceSwapAvatarUrl = targetUrl) else s
                            }
                            _ui.update { it.copy(faceSwapAvatarPath = f.absolutePath) }
                            _toast.tryEmit("${char.name} photo ready ✓")
                        }.onFailure { err ->
                            _toast.tryEmit(err.message ?: "Failed to load ${char.name} photo")
                        }
                    } else {
                        _ui.update { it.copy(faceSwapAvatarPath = null) }
                        _toast.tryEmit("No Cloudinary profile photo found for ${char.name}")
                    }
                }
            } finally {
                _ui.update { it.copy(isLoadingFaceSwapAvatar = false) }
            }
        }
    }

    fun refreshFaceSwapAvatar() {
        val cur = _ui.value
        val charId = cur.settings.faceSwapCharId.ifBlank { "kiruthika" }
        val charName = cur.settings.faceSwapCharName.ifBlank { "கிருத்திகா" }
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update { it.copy(isLoadingFaceSwapAvatar = true) }
            try {
                val choices = runCatching {
                    CloudinaryBrowserRepository.fetchSavedAvatars(charId)
                }.getOrDefault(emptyList())
                _ui.update { it.copy(faceSwapAvatarChoices = choices) }
                val url = choices.firstOrNull()?.url
                    ?: CloudinaryBrowserRepository.resolveCharacterAvatarUrl(charId)
                if (!url.isNullOrBlank()) {
                    val res = CloudinaryBrowserRepository.downloadCharacterAvatarFile(appCtx, charId, url)
                    res.onSuccess { f ->
                        updateSettings { it.copy(faceSwapAvatarUrl = url) }
                        _ui.update { it.copy(faceSwapAvatarPath = f.absolutePath) }
                        _toast.tryEmit("$charName photo updated from Cloudinary ✓")
                    }.onFailure { err ->
                        _toast.tryEmit(err.message ?: "Cloud photo refresh failed")
                    }
                } else {
                    _toast.tryEmit("No Cloudinary photo found for $charName")
                }
            } finally {
                _ui.update { it.copy(isLoadingFaceSwapAvatar = false) }
            }
        }
    }

    fun refreshFaceSwapModels(scanDownloads: Boolean = false, showToast: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (scanDownloads) {
                val r = OnnxFaceModelManager.scanSharedDownloads(appCtx, overwriteExisting = false)
                refreshFaceSwapModelsSync()
                if (showToast) {
                    _toast.tryEmit(
                        if (r.imported.isNotEmpty()) r.summaryText()
                        else "No InSwapper/ArcFace .onnx found in Downloads — tap Download or Import."
                    )
                }
            } else {
                refreshFaceSwapModelsSync()
            }
        }
    }

    fun downloadRecommendedFaceSwapModels() {
        viewModelScope.launch(Dispatchers.IO) {
            val missing = OnnxFaceModelDownloader.missingRecommendedSpecs(appCtx)
            if (missing.isEmpty()) {
                refreshFaceSwapModelsSync()
                _toast.tryEmit("InSwapper models already installed ✓")
                return@launch
            }
            val err = OnnxFaceModelDownloader.download(
                ctx = appCtx,
                specs = missing,
                useMirror = _ui.value.settings.faceSwapUseMirror,
            ) {
                refreshFaceSwapModelsSync()
            }
            refreshFaceSwapModelsSync()
            if (err == null) {
                _toast.tryEmit("InSwapper Face Swap models ready ✓")
            } else if (err != "Cancelled") {
                _toast.tryEmit(err)
            }
        }
    }

    fun downloadSingleFaceSwapModel(slot: OnnxSlot) {
        viewModelScope.launch(Dispatchers.IO) {
            val spec = OnnxFaceModelDownloader.specFor(slot)
            val err = OnnxFaceModelDownloader.download(
                ctx = appCtx,
                specs = listOf(spec),
                useMirror = _ui.value.settings.faceSwapUseMirror,
            ) {
                refreshFaceSwapModelsSync()
            }
            refreshFaceSwapModelsSync()
            if (err == null) {
                _toast.tryEmit("${spec.fileName} ready ✓")
            } else if (err != "Cancelled") {
                _toast.tryEmit(err)
            }
        }
    }

    fun cancelFaceSwapDownload() {
        OnnxFaceModelDownloader.cancel()
    }

    fun importFaceSwapModelUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update { it.copy(isImportingFaceSwapModels = true) }
            try {
                val imported = mutableListOf<String>()
                val errors = mutableListOf<String>()
                for (uri in uris) {
                    val r = OnnxFaceModelManager.importPickedFile(appCtx, uri, null)
                    imported += r.imported
                    errors += r.errors
                }
                refreshFaceSwapModelsSync()
                when {
                    imported.isNotEmpty() -> _toast.tryEmit("Imported: ${imported.joinToString(", ")}")
                    errors.isNotEmpty() -> _toast.tryEmit(errors.first())
                    else -> _toast.tryEmit("No valid .onnx file imported")
                }
            } finally {
                _ui.update { it.copy(isImportingFaceSwapModels = false) }
            }
        }
    }

    fun importFaceSwapModelFolder(treeUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update { it.copy(isImportingFaceSwapModels = true) }
            try {
                val r = OnnxFaceModelManager.importFromFolderTree(appCtx, treeUri)
                refreshFaceSwapModelsSync()
                _toast.tryEmit(r.summaryText())
            } finally {
                _ui.update { it.copy(isImportingFaceSwapModels = false) }
            }
        }
    }

    fun deleteFaceSwapModel(slot: OnnxSlot) {
        viewModelScope.launch(Dispatchers.IO) {
            OnnxFaceModelManager.deleteSlot(appCtx, slot)
            refreshFaceSwapModelsSync()
            _toast.tryEmit("Deleted ${slot.label}")
        }
    }

    fun applyFaceSwapToGalleryItem(item: GalleryItem, onNeedModelSetup: () -> Unit = {}) {
        val cur = _ui.value
        if (cur.isGenerating || cur.isSwappingFace) return
        val targetFile = File(item.filePath)
        if (!targetFile.exists()) {
            _toast.tryEmit("Target image file not found")
            return
        }
        val charId = cur.settings.faceSwapCharId.ifBlank { "kiruthika" }
        val charName = cur.settings.faceSwapCharName.ifBlank { "கிருத்திகா" }

        if (hasHostFaceFusion()) {
            viewModelScope.launch(Dispatchers.IO) {
                _ui.update {
                    it.copy(
                        isSwappingFace = true,
                        swapStatusLabel = "Opening FaceFusion ($charName)…",
                    )
                }
                try {
                    val srcSource = resolveCharacterFaceSource(charId, cur.settings.faceSwapAvatarUrl)
                    if (srcSource.isNullOrBlank()) {
                        _toast.tryEmit("Could not load $charName Cloudinary photo. Tap chip to pick/refresh photo.")
                    } else {
                        _toast.tryEmit("Opening FaceFusion ($charName)…")
                        _launchFaceFusion.tryEmit(
                            FaceFusionBridgeRequest(
                                sourceUrl = srcSource,
                                targetPath = targetFile.absolutePath,
                                characterName = charName,
                                prompt = item.prompt,
                            )
                        )
                    }
                } finally {
                    _ui.update {
                        it.copy(
                            isSwappingFace = false,
                            swapStatusLabel = "",
                        )
                    }
                }
            }
            return
        }

        if (!OnnxFaceModelManager.hasSwapPipeline(appCtx)) {
            _toast.tryEmit("Download or import InSwapper models (${OnnxFaceModelManager.missingText(appCtx)}) first!")
            onNeedModelSetup()
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val startMs = System.currentTimeMillis()
            _ui.update {
                it.copy(
                    isSwappingFace = true,
                    swapStatusLabel = "Fetching $charName photo…",
                )
            }
            var targetBmp: Bitmap? = null
            var srcBmp: Bitmap? = null
            try {
                val srcFile = ensureCharacterAvatarFile(charId, cur.settings.faceSwapAvatarUrl)
                    ?: throw IllegalStateException("Could not load $charName Cloudinary photo. Tap chip to pick/refresh photo.")
                srcBmp = BitmapFactory.decodeFile(srcFile.absolutePath)
                    ?: throw IllegalStateException("Invalid $charName face image")
                targetBmp = BitmapFactory.decodeFile(targetFile.absolutePath)
                    ?: throw IllegalStateException("Could not decode generated image")

                val res = OnnxFaceSwapEngine.swapStill(
                    ctx = appCtx,
                    sourceBitmap = srcBmp,
                    targetBitmap = targetBmp,
                    opts = FaceSwapOptions(preferInswapper = cur.settings.faceSwapPreferInswapper),
                    onStage = { stage ->
                        _ui.update { it.copy(swapStatusLabel = stage) }
                    },
                )
                val outBmp = res.bitmap
                if (outBmp == null || res.faces <= 0) {
                    _toast.tryEmit(res.error ?: "No face found to swap")
                    return@launch
                }
                val elapsedSec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
                val saved = galleryRepo.saveGenerated(
                    bitmap = outBmp,
                    prompt = item.prompt,
                    modelName = "${item.modelName} · ${res.modelLabel}($charName)",
                    steps = item.steps,
                    cfgScale = item.cfgScale,
                    seed = item.seed,
                    elapsedSeconds = elapsedSec,
                    isImg2Img = true,
                )
                outBmp.recycle()
                val updatedGallery = galleryRepo.loadAll()
                _ui.update {
                    it.copy(
                        latestResult = saved,
                        gallery = updatedGallery,
                    )
                }
                _toast.tryEmit("Face Swapped ($charName) in ${elapsedSec}s ✓")
            } catch (t: Throwable) {
                _toast.tryEmit(t.message?.take(140) ?: "Face Swap failed")
            } finally {
                srcBmp?.recycle()
                targetBmp?.recycle()
                _ui.update {
                    it.copy(
                        isSwappingFace = false,
                        swapStatusLabel = "",
                    )
                }
            }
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
}
