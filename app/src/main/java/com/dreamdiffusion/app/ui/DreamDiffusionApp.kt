package com.dreamdiffusion.app.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dreamdiffusion.app.data.GalleryItem
import com.dreamdiffusion.app.data.SdModelSpec
import com.dreamdiffusion.app.ui.components.CloudinaryPickerDialog
import com.dreamdiffusion.app.ui.components.CloudinarySaveDialog
import com.dreamdiffusion.app.ui.components.FaceSwapSetupSheet
import com.dreamdiffusion.app.ui.components.PeacockWallpaperBackground
import com.dreamdiffusion.app.ui.theme.DreamColors
import com.dreamdiffusion.app.data.CloudProvider
import com.dreamdiffusion.app.data.PromptChipCatalog
import com.dreamdiffusion.app.vm.StudioViewModel
import kotlinx.coroutines.launch

private enum class BottomTab {
    GENERATE,
    GALLERY,
    SETTINGS
}

private enum class SubScreen {
    NONE,
    MODELS,
    ADVANCED_SETTINGS,
    PROMPT_EDITOR
}

@Composable
fun DreamDiffusionApp(viewModel: StudioViewModel) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentTab by remember { mutableStateOf(BottomTab.GENERATE) }
    var showCloudPicker by remember { mutableStateOf(false) }
    var showFaceSwapSheet by remember { mutableStateOf(false) }
    var pendingCloudSaveItem by remember { mutableStateOf<GalleryItem?>(null) }
    var subScreen by remember { mutableStateOf(SubScreen.NONE) }
    var pendingDownloadSpec by remember { mutableStateOf<SdModelSpec?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        pendingDownloadSpec?.let { spec ->
            pendingDownloadSpec = null
            viewModel.startModelDownload(spec)
        }
    }

    fun triggerDownload(spec: SdModelSpec) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingDownloadSpec = spec
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.startModelDownload(spec)
        }
    }

    fun shareItem(item: GalleryItem) {
        val uri = viewModel.getShareUri(item) ?: return
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, item.prompt)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share generated image"))
    }

    fun showToast(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toast.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.launchFaceFusion.collect { req ->
            val ffClass = runCatching { Class.forName("com.facefusion.mobile.MainActivity") }.getOrNull()
            if (ffClass != null) {
                val intent = Intent(context, ffClass).apply {
                    putExtra("ff_source_url", req.sourceUrl)
                    putExtra("ff_target_url", req.targetPath)
                    putExtra("ff_character_name", req.characterName)
                    if (req.prompt.isNotBlank()) putExtra("ff_prompt", req.prompt)
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                context.startActivity(intent)
            } else {
                showToast("FaceFusion Main Page is available inside My Dream Women 3.0")
            }
        }
    }

    PeacockWallpaperBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) { data ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xF7FFFFFF),
                        border = BorderStroke(1.3.dp, DreamColors.PeacockBlue.copy(alpha = 0.55f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_snackbar_toast")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = DreamColors.RoyalIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = data.visuals.message,
                                color = DreamColors.DeepInk,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                            data.visuals.actionLabel?.let { actionLabel ->
                                TextButton(onClick = { data.performAction() }) {
                                    Text(
                                        text = actionLabel,
                                        color = DreamColors.RoyalIndigo,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (subScreen == SubScreen.NONE) {
                    NavigationBar(
                        containerColor = DreamColors.GlassSurfaceStrong,
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = currentTab == BottomTab.GENERATE,
                            onClick = { currentTab = BottomTab.GENERATE },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == BottomTab.GENERATE) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                    contentDescription = "Generate"
                                )
                            },
                            label = {
                                Text(
                                    "Generate",
                                    fontWeight = if (currentTab == BottomTab.GENERATE) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DreamColors.RoyalIndigo,
                                selectedTextColor = DreamColors.RoyalIndigo,
                                indicatorColor = DreamColors.SoftLavender,
                                unselectedIconColor = DreamColors.SlateInk,
                                unselectedTextColor = DreamColors.SlateInk
                            ),
                            modifier = Modifier.testTag("nav_generate")
                        )
                        NavigationBarItem(
                            selected = currentTab == BottomTab.GALLERY,
                            onClick = { currentTab = BottomTab.GALLERY },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == BottomTab.GALLERY) Icons.Filled.PhotoLibrary else Icons.Outlined.PhotoLibrary,
                                    contentDescription = "Gallery"
                                )
                            },
                            label = {
                                Text(
                                    "Gallery",
                                    fontWeight = if (currentTab == BottomTab.GALLERY) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DreamColors.RoyalIndigo,
                                selectedTextColor = DreamColors.RoyalIndigo,
                                indicatorColor = DreamColors.SoftLavender,
                                unselectedIconColor = DreamColors.SlateInk,
                                unselectedTextColor = DreamColors.SlateInk
                            ),
                            modifier = Modifier.testTag("nav_gallery")
                        )
                        NavigationBarItem(
                            selected = currentTab == BottomTab.SETTINGS,
                            onClick = { currentTab = BottomTab.SETTINGS },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == BottomTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                    contentDescription = "Settings"
                                )
                            },
                            label = {
                                Text(
                                    "Settings",
                                    fontWeight = if (currentTab == BottomTab.SETTINGS) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DreamColors.RoyalIndigo,
                                selectedTextColor = DreamColors.RoyalIndigo,
                                indicatorColor = DreamColors.SoftLavender,
                                unselectedIconColor = DreamColors.SlateInk,
                                unselectedTextColor = DreamColors.SlateInk
                            ),
                            modifier = Modifier.testTag("nav_settings")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (subScreen) {
                    SubScreen.MODELS -> ModelsScreen(
                        ui = ui,
                        onBack = { subScreen = SubScreen.NONE },
                        onRefresh = { viewModel.refreshModels(preloadActive = false) },
                        onSelectModel = { id -> viewModel.selectModel(id, preload = true) },
                        onStartDownload = { spec -> triggerDownload(spec) },
                        onPauseDownload = { viewModel.pauseModelDownload() },
                        onDeleteModel = { spec -> viewModel.deleteModel(spec) },
                        onImportLocalModel = { uri -> viewModel.importLocalModel(uri) }
                    )

                    SubScreen.ADVANCED_SETTINGS -> SettingsScreen(
                        ui = ui,
                        showBackButton = true,
                        onBack = { subScreen = SubScreen.NONE },
                        onOpenModels = { subScreen = SubScreen.MODELS },
                        onUpdateSettings = { viewModel.updateSettings(it) },
                        onNegativePromptChange = { viewModel.updateNegativePrompt(it) },
                        onCompressNegative = { viewModel.compressNegativePrompt() },
                        onVerifyCloudToken = { viewModel.verifyCloudflareToken() },
                        onVerifyHordeKey = { viewModel.verifyAiHordeKey() },
                        onRefreshHordeModels = { viewModel.refreshAiHordeModels() },
                        onCleanLegacyGguf = { viewModel.cleanLegacyGgufFiles() },
                        onDownloadTamilPack = { viewModel.downloadTamilPack() },
                        onDeleteTamilPack = { viewModel.deleteTamilPack() },
                        onGetEngineLog = { viewModel.getFullEngineLog() },
                        onToast = { showToast(it) }
                    )

                    SubScreen.PROMPT_EDITOR -> PromptEditorScreen(
                        ui = ui,
                        onBack = { subScreen = SubScreen.NONE },
                        onPromptChange = { viewModel.updatePrompt(it) },
                        onNegativePromptChange = { neg -> viewModel.updateNegativePrompt(neg) },
                        onRandomPrompt = { viewModel.applyRandomPrompt() },
                        onEnhancePrompt = { viewModel.enhancePromptNow() },
                        onTranslatePrompt = { viewModel.translatePromptNow() },
                        onCompressPositive = { viewModel.compressPositivePrompt() },
                        onCompressNegative = { viewModel.compressNegativePrompt() },
                        onRefreshTokenCounts = { viewModel.refreshTokenCounts() },
                        onSaveCombo = { name, incNeg -> viewModel.savePromptCombo(name, incNeg) },
                        onApplyCombo = { combo, append -> viewModel.applyPromptCombo(combo, append) },
                        onReplaceCombo = { combo -> viewModel.applyPromptCombo(combo, replaceAll = true) },
                        onOpenModels = { subScreen = SubScreen.MODELS },
                        onEnableCloud = {
                            viewModel.updateSettings { it.copy(useCloudEngine = true) }
                            showToast("Switched to Cloud Portrait engine ✓")
                        },
                        onSwitchToPortraitSize = {
                            viewModel.updateSettings { s ->
                                if (s.useCloudEngine && s.cloudProvider == CloudProvider.AI_HORDE) {
                                    s.copy(aiHordeWidth = 512, aiHordeHeight = 768)
                                } else {
                                    s.copy(width = 512, height = 768)
                                }
                            }
                            showToast("Switched to 512×768 Portrait ✓")
                        },
                        onUpdateCombo = { id, newName, newPos -> viewModel.updatePromptCombo(id, newName, newPos) },
                        onDeleteCombo = { id -> viewModel.deletePromptCombo(id) },
                        onSyncCloudPrompts = { viewModel.syncSavedPromptsFromCloud(manual = true) },
                        onTogglePositiveBooster = { enable -> viewModel.togglePositivePortraitBooster(enable) },
                        onToggleNegativeSaver = { enable -> viewModel.toggleNegativeTokenSaver(enable) },
                        onImportEmbedding = { uri -> viewModel.importEmbedding(uri) },
                        onInsertEmbedding = { stem, neg -> viewModel.insertEmbeddingToken(stem, neg) },
                        onDeleteEmbedding = { file -> viewModel.deleteEmbedding(file) },
                        onDismissEmbeddingWarning = { viewModel.dismissEmbeddingWarning() },
                        onSaveAndGenerate = {
                            subScreen = SubScreen.NONE
                            viewModel.generate(
                                onNeedModelDownload = { subScreen = SubScreen.MODELS },
                                onNeedCloudSetup = { subScreen = SubScreen.ADVANCED_SETTINGS }
                            )
                        }
                    )

                    SubScreen.NONE -> when (currentTab) {
                        BottomTab.GENERATE -> GenerateScreen(
                            ui = ui,
                            onOpenModels = { subScreen = SubScreen.MODELS },
                            onUpgradeFastPack = { triggerDownload(ui.activeModel) },
                            onOpenAdvancedSettings = { subScreen = SubScreen.ADVANCED_SETTINGS },
                            onToggleCloudEngine = { enabled ->
                                viewModel.updateSettings { it.copy(useCloudEngine = enabled) }
                            },
                            onOpenPromptEditor = { subScreen = SubScreen.PROMPT_EDITOR },
                            onPromptChange = { viewModel.updatePrompt(it) },
                            onSaveQuickCombo = { name -> viewModel.savePromptCombo(name, false) },
                            onApplyQuickCombo = { combo, append -> viewModel.applyPromptCombo(combo, append) },
                            onReplaceQuickCombo = { combo -> viewModel.applyPromptCombo(combo, replaceAll = true) },
                            onSwitchToPortraitSize = {
                                viewModel.updateSettings { s ->
                                    if (s.useCloudEngine && s.cloudProvider == CloudProvider.AI_HORDE) {
                                        s.copy(aiHordeWidth = 512, aiHordeHeight = 768)
                                    } else {
                                        s.copy(width = 512, height = 768)
                                    }
                                }
                                showToast("Switched to 512×768 Portrait ✓")
                            },
                            onUpdateQuickCombo = { id, newName, newPos -> viewModel.updatePromptCombo(id, newName, newPos) },
                            onDeleteQuickCombo = { id -> viewModel.deletePromptCombo(id) },
                            onSyncQuickCombos = { viewModel.syncSavedPromptsFromCloud(manual = true) },
                            onModeChange = { viewModel.setMode(it) },
                            onSourceImagePicked = { viewModel.setSourceImageUri(it) },
                            onPickCloudPhoto = { showCloudPicker = true },
                            onStrengthChange = { v -> viewModel.updateSettings { it.copy(img2ImgStrength = v) } },
                            onGenerate = {
                                viewModel.generate(
                                    onNeedModelDownload = { subScreen = SubScreen.MODELS },
                                    onNeedCloudSetup = { subScreen = SubScreen.ADVANCED_SETTINGS }
                                )
                            },
                            onCancel = { viewModel.cancelGeneration() },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onSave = { viewModel.exportToPhoneGallery(it) },
                            onShare = { shareItem(it) },
                            onUploadCloud = { item -> pendingCloudSaveItem = item },
                            onUseInImg2Img = { viewModel.useGalleryItemAsImg2Img(it) },
                            onDelete = { viewModel.deleteGalleryItem(it) },
                            onClearPreview = { viewModel.clearLatestPreview() },
                            onToggleAutoFace = { enabled ->
                                viewModel.updateSettings { it.copy(autoFaceDetailer = enabled) }
                            },
                            onToggleAutoHands = { enabled ->
                                viewModel.updateSettings { it.copy(autoHandDetailer = enabled) }
                            },
                            onFixFace = { item ->
                                viewModel.fixFaceOnGalleryItem(
                                    item = item,
                                    onNeedModelDownload = { subScreen = SubScreen.MODELS }
                                )
                            },
                            onToggleAutoFaceSwap = { enabled ->
                                viewModel.toggleAutoFaceSwap(enabled) { showFaceSwapSheet = true }
                            },
                            onOpenFaceSwapSetup = { showFaceSwapSheet = true },
                            onApplyCharacterFaceSwap = { item ->
                                viewModel.applyFaceSwapToGalleryItem(item) { showFaceSwapSheet = true }
                            },
                            onToast = { showToast(it) }
                        )

                        BottomTab.GALLERY -> GalleryScreen(
                            ui = ui,
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onDelete = { viewModel.deleteGalleryItem(it) },
                            onSave = { viewModel.exportToPhoneGallery(it) },
                            onShare = { shareItem(it) },
                            onUploadCloud = { item -> pendingCloudSaveItem = item },
                            onUseInImg2Img = { item ->
                                viewModel.useGalleryItemAsImg2Img(item)
                                currentTab = BottomTab.GENERATE
                            },
                            onReusePrompt = { prompt ->
                                viewModel.updatePrompt(PromptChipCatalog.cleanPrompt(prompt))
                                currentTab = BottomTab.GENERATE
                            },
                            onFixFace = { item ->
                                currentTab = BottomTab.GENERATE
                                viewModel.fixFaceOnGalleryItem(
                                    item = item,
                                    onNeedModelDownload = { subScreen = SubScreen.MODELS }
                                )
                            },
                            onFaceSwap = { item ->
                                currentTab = BottomTab.GENERATE
                                viewModel.applyFaceSwapToGalleryItem(item) { showFaceSwapSheet = true }
                            },
                            onToast = { showToast(it) }
                        )

                        BottomTab.SETTINGS -> SettingsScreen(
                            ui = ui,
                            showBackButton = false,
                            onBack = {},
                            onOpenModels = { subScreen = SubScreen.MODELS },
                            onUpdateSettings = { viewModel.updateSettings(it) },
                            onNegativePromptChange = { viewModel.updateNegativePrompt(it) },
                            onCompressNegative = { viewModel.compressNegativePrompt() },
                            onVerifyCloudToken = { viewModel.verifyCloudflareToken() },
                        onVerifyHordeKey = { viewModel.verifyAiHordeKey() },
                        onRefreshHordeModels = { viewModel.refreshAiHordeModels() },
                            onCleanLegacyGguf = { viewModel.cleanLegacyGgufFiles() },
                            onDownloadTamilPack = { viewModel.downloadTamilPack() },
                            onDeleteTamilPack = { viewModel.deleteTamilPack() },
                            onGetEngineLog = { viewModel.getFullEngineLog() },
                            onToast = { showToast(it) }
                        )
                    }
                }
            }
        }

        CloudinaryPickerDialog(
            visible = showCloudPicker,
            title = "Pick Reference Photo",
            onDismiss = { showCloudPicker = false },
            onSelectUrl = { url -> viewModel.pickCloudImageForImg2Img(url) }
        )

        val saveItem = pendingCloudSaveItem
        CloudinarySaveDialog(
            visible = saveItem != null,
            isUploading = saveItem != null && saveItem.id in ui.uploadingCloudIds,
            onDismiss = { pendingCloudSaveItem = null },
            onSaveToFolder = { folder, label ->
                saveItem?.let { item ->
                    viewModel.uploadToCloudinary(item, folder, label)
                }
            }
        )

        FaceSwapSetupSheet(
            visible = showFaceSwapSheet,
            ui = ui,
            onDismiss = { showFaceSwapSheet = false },
            onToggleAutoFaceSwap = { enabled ->
                viewModel.toggleAutoFaceSwap(enabled) { showFaceSwapSheet = true }
            },
            onSelectCharacter = { charItem, url ->
                viewModel.selectFaceSwapCharacter(charItem, url)
            },
            onRefreshAvatar = { viewModel.refreshFaceSwapAvatar() },
            onDownloadRecommended = { viewModel.downloadRecommendedFaceSwapModels() },
            onDownloadSingle = { slot -> viewModel.downloadSingleFaceSwapModel(slot) },
            onCancelDownload = { viewModel.cancelFaceSwapDownload() },
            onScanDownloads = { viewModel.refreshFaceSwapModels(scanDownloads = true, showToast = true) },
            onImportFiles = { uris -> viewModel.importFaceSwapModelUris(uris) },
            onImportFolder = { treeUri -> viewModel.importFaceSwapModelFolder(treeUri) },
            onDeleteSlot = { slot -> viewModel.deleteFaceSwapModel(slot) },
            onToggleMirror = { useMirror -> viewModel.toggleFaceSwapMirror(useMirror) },
            onTogglePreferInswapper = { prefer -> viewModel.toggleFaceSwapPreferInswapper(prefer) },
        )
    }
}
