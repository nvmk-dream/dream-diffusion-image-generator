package com.dreamdiffusion.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.runtime.LaunchedEffect
import com.dreamdiffusion.app.data.CloudProvider
import com.dreamdiffusion.app.data.SavedPromptCombo
import com.dreamdiffusion.app.ui.components.BustPromptVisualTransformation
import com.dreamdiffusion.app.ui.components.ClipTokenMeterBar
import com.dreamdiffusion.app.ui.components.EmbeddingsManagerCard
import com.dreamdiffusion.app.ui.components.FullBodySquareHintBanner
import com.dreamdiffusion.app.ui.components.SavedCombosCard
import kotlinx.coroutines.delay
import android.net.Uri
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dreamdiffusion.app.data.CustomChipStore
import com.dreamdiffusion.app.data.PromptChipCatalog
import com.dreamdiffusion.app.data.SettingsStore
import com.dreamdiffusion.app.data.TamilPromptTranslator
import com.dreamdiffusion.app.ui.components.GlassCard
import com.dreamdiffusion.app.ui.components.PromptVisualPickerCard
import com.dreamdiffusion.app.ui.theme.DreamColors
import com.dreamdiffusion.app.vm.StudioUiState

@Composable
fun PromptEditorScreen(
    ui: StudioUiState,
    onBack: () -> Unit,
    onPromptChange: (String) -> Unit,
    onNegativePromptChange: (String) -> Unit,
    onRandomPrompt: () -> Unit,
    onEnhancePrompt: () -> Unit,
    onTranslatePrompt: () -> Unit,
    onCompressPositive: () -> Unit,
    onCompressNegative: () -> Unit,
    onRefreshTokenCounts: () -> Unit,
    onSaveCombo: (name: String, includeNegative: Boolean) -> Unit,
    onApplyCombo: (combo: SavedPromptCombo, append: Boolean) -> Unit,
    onReplaceCombo: ((SavedPromptCombo) -> Unit)? = null,
    onOpenModels: (() -> Unit)? = null,
    onEnableCloud: (() -> Unit)? = null,
    onSwitchToPortraitSize: (() -> Unit)? = null,
    onUpdateCombo: (id: String, newName: String, newPrompt: String) -> Unit,
    onDeleteCombo: (id: String) -> Unit,
    onSyncCloudPrompts: () -> Unit,
    onTogglePositiveBooster: (Boolean) -> Unit,
    onToggleNegativeSaver: (Boolean) -> Unit,
    onImportEmbedding: (Uri) -> Unit,
    onInsertEmbedding: (stem: String, intoNegative: Boolean) -> Unit,
    onDeleteEmbedding: (fileName: String) -> Unit,
    onDismissEmbeddingWarning: () -> Unit,
    onSaveAndGenerate: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val promptHasTamil = TamilPromptTranslator.containsTamil(ui.prompt)
    val clipTokenCount = remember(ui.prompt) { PromptChipCatalog.estimateClipTokens(ui.prompt) }
    val negClipTokenCount = remember(ui.settings.negativePrompt) {
        PromptChipCatalog.estimateClipTokens(ui.settings.negativePrompt)
    }

    LaunchedEffect(ui.prompt, ui.settings.negativePrompt, ui.loadedModelId) {
        delay(220L)
        onRefreshTokenCounts()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("prompt_editor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = DreamColors.DeepInk
                    )
                }
                Text(
                    text = "Prompt Studio",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = DreamColors.DeepInk
                )
            }

            Surface(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                color = DreamColors.RoyalIndigo,
                modifier = Modifier.testTag("prompt_editor_top_done_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Done",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Done",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Positive Prompt Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            goldAccentBorder = true,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = "Positive Prompt",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "English அல்லது தமிழ் (auto-translates offline)",
                            fontSize = 11.sp,
                            color = DreamColors.MutedInk,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onEnhancePrompt,
                            shape = RoundedCornerShape(10.dp),
                            color = DreamColors.GlassSurfaceStrong,
                            border = BorderStroke(1.dp, DreamColors.SoftGoldBorder),
                            modifier = Modifier.testTag("prompt_editor_enhance_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoFixHigh,
                                    contentDescription = "Enhance RAW prompt",
                                    tint = DreamColors.RoyalGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "RAW",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DreamColors.DeepInk,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            onClick = onRandomPrompt,
                            shape = RoundedCornerShape(10.dp),
                            color = DreamColors.GlassSurfaceStrong,
                            border = BorderStroke(1.dp, DreamColors.GlassBorder),
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("prompt_editor_random_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Casino,
                                    contentDescription = "Random prompt",
                                    tint = DreamColors.DeepInk,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        if (ui.prompt.isNotBlank()) {
                            Surface(
                                onClick = { onPromptChange("") },
                                shape = RoundedCornerShape(10.dp),
                                color = DreamColors.GlassSurfaceStrong,
                                border = BorderStroke(1.dp, DreamColors.GlassBorder),
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("prompt_editor_clear_positive_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = "Clear positive prompt",
                                        tint = DreamColors.MutedInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                val bustHighlight = remember { BustPromptVisualTransformation() }
                OutlinedTextField(
                    value = ui.prompt,
                    onValueChange = onPromptChange,
                    visualTransformation = bustHighlight,
                    placeholder = {
                        Text(
                            "Describe what you want to see in English or தமிழ்…",
                            color = DreamColors.MutedInk.copy(alpha = 0.78f),
                            fontSize = 14.sp
                        )
                    },
                    minLines = 5,
                    maxLines = 10,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xEBFFFFFF),
                        unfocusedContainerColor = Color(0xD6FFFFFF),
                        focusedBorderColor = DreamColors.RoyalIndigo,
                        unfocusedBorderColor = Color(0xB39BC4D4),
                        focusedTextColor = DreamColors.DeepInk,
                        unfocusedTextColor = DreamColors.DeepInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 148.dp)
                        .testTag("positive_prompt_input")
                )

                // Live SD 1.5 CLIP 77-Token Meter + Compress + Priority Sort
                if (ui.prompt.isNotBlank()) {
                    ClipTokenMeterBar(
                        tokenCount = clipTokenCount,
                        exactInfo = if (ui.settings.useCloudEngine) null else ui.posTokenInfo,
                        maxBudgetOverride = if (ui.settings.useCloudEngine) 500 else 77,
                        compressedBadge = ui.lastPosCompressBadge,
                        showSortButton = ui.prompt.contains(","),
                        onCompress = onCompressPositive,
                        onSort = {
                            val ordered = CustomChipStore.buildAllOrderedSections(context)
                            val extra = CustomChipStore.loadAllGroupOptions(context)
                            val sorted = PromptChipCatalog.reorderPromptByPriority(
                                prompt = ui.prompt,
                                orderedSections = ordered,
                                extraByGroup = extra
                            )
                            if (sorted != ui.prompt) onPromptChange(sorted)
                        },
                        onClear = { onPromptChange("") },
                        testTagPrefix = "positive"
                    )
                }

                // Smart hint when active engine runs at 512×512 square and prompt requests full-body framing
                val isSquare512 = if (ui.settings.useCloudEngine) {
                    ui.settings.cloudProvider == CloudProvider.AI_HORDE &&
                        ui.settings.aiHordeWidth == 512 && ui.settings.aiHordeHeight == 512
                } else {
                    ui.effectiveLocalWidth == 512 && ui.effectiveLocalHeight == 512
                }
                val isFullBody = PromptChipCatalog.isFullBodyPrompt(ui.prompt)
                val hasLensConflict = PromptChipCatalog.hasFullBodyLensConflict(ui.prompt)
                val isLowCfgFullBody = isFullBody && !ui.settings.useCloudEngine && ui.settings.cfgScale <= 2.5f
                if (isFullBody && (isSquare512 || hasLensConflict || isLowCfgFullBody)) {
                    FullBodySquareHintBanner(
                        isNpuSquare = isSquare512 && !ui.settings.useCloudEngine && ui.activeModel.isNpu,
                        isSquare512 = isSquare512,
                        hasLensConflict = hasLensConflict,
                        isLowCfgModel = isLowCfgFullBody,
                        onFixLensConflict = {
                            onPromptChange(PromptChipCatalog.fixFullBodyLensConflicts(ui.prompt))
                        },
                        onOpenModels = onOpenModels,
                        onEnableCloud = onEnableCloud,
                        onSwitchToPortraitSize = onSwitchToPortraitSize
                    )
                }

                // Tamil -> English offline auto-translate banner
                if (promptHasTamil || !ui.lastTranslatedPrompt.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xCCEEF2FF),
                        border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (promptHasTamil) {
                                    if (ui.isTamilPackReady) "தமிழ் → EN · Auto-translates offline"
                                    else "தமிழ் detected · Downloads ~30 MB offline pack once"
                                } else {
                                    "EN: ${ui.lastTranslatedPrompt.orEmpty()}"
                                },
                                fontSize = 11.5.sp,
                                color = DreamColors.DeepInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (promptHasTamil) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    onClick = onTranslatePrompt,
                                    shape = RoundedCornerShape(8.dp),
                                    color = DreamColors.RoyalIndigo,
                                    modifier = Modifier.testTag("prompt_editor_translate_button")
                                ) {
                                    Text(
                                        text = if (ui.isTranslatingPrompt) "…" else "Translate",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

            }
        }

        // Quick Chips ("சுருக்கு விசை" 1-Tap Presets + Long-Press Edit + Cloudinary Sync)
        SavedCombosCard(
            combos = ui.savedCombos,
            currentPrompt = ui.prompt,
            canSaveCurrent = ui.prompt.isNotBlank(),
            isSyncing = ui.isSyncingPrompts,
            syncStatus = ui.promptSyncStatus,
            onPromptReplace = onPromptChange,
            onSaveCombo = onSaveCombo,
            onApplyCombo = onApplyCombo,
            onReplaceCombo = onReplaceCombo,
            onUpdateCombo = onUpdateCombo,
            onDeleteCombo = onDeleteCombo,
            onSyncCloud = onSyncCloudPrompts
        )

        // Visual Option Picker (A. Photography & Quality ... F. Fashion)
        PromptVisualPickerCard(
            currentPrompt = ui.prompt,
            onPromptChange = onPromptChange
        )

        // Negative Prompt Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Negative Prompt",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = DreamColors.DeepInk
                            )
                            if (ui.autoSyncedNegCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = DreamColors.SuccessTeal.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "Auto +${ui.autoSyncedNegCount} ✓",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DreamColors.SuccessTeal,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Auto-syncs counters when you type or pick Positive chips",
                            fontSize = 11.sp,
                            color = DreamColors.MutedInk
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { onNegativePromptChange(SettingsStore.DEFAULT_PHOTO_NEGATIVE_PROMPT) },
                            shape = RoundedCornerShape(10.dp),
                            color = DreamColors.GlassSurfaceStrong,
                            border = BorderStroke(1.dp, DreamColors.GlassBorder),
                            modifier = Modifier.testTag("prompt_editor_reset_negative_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = "Reset default negative prompt",
                                    tint = DreamColors.PeacockBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "Reset",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DreamColors.DeepInk
                                )
                            }
                        }

                        if (ui.settings.negativePrompt.isNotBlank()) {
                            Surface(
                                onClick = { onNegativePromptChange("") },
                                shape = RoundedCornerShape(10.dp),
                                color = DreamColors.GlassSurfaceStrong,
                                border = BorderStroke(1.dp, DreamColors.GlassBorder),
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("prompt_editor_clear_negative_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = "Clear negative prompt",
                                        tint = DreamColors.MutedInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = ui.settings.negativePrompt,
                    onValueChange = onNegativePromptChange,
                    placeholder = {
                        Text(
                            "painting, illustration, 3d render, blurry, deformed…",
                            color = DreamColors.MutedInk.copy(alpha = 0.78f),
                            fontSize = 13.5.sp
                        )
                    },
                    minLines = 4,
                    maxLines = 8,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xEBFFFFFF),
                        unfocusedContainerColor = Color(0xD6FFFFFF),
                        focusedBorderColor = DreamColors.PeacockBlue,
                        unfocusedBorderColor = Color(0xB39BC4D4),
                        focusedTextColor = DreamColors.DeepInk,
                        unfocusedTextColor = DreamColors.DeepInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                        .testTag("negative_prompt_input")
                )

                if (ui.settings.negativePrompt.isNotBlank()) {
                    ClipTokenMeterBar(
                        tokenCount = negClipTokenCount,
                        exactInfo = if (ui.settings.useCloudEngine) null else ui.negTokenInfo,
                        maxBudgetOverride = if (ui.settings.useCloudEngine) 500 else 77,
                        compressedBadge = ui.lastNegCompressBadge,
                        showSortButton = false,
                        onCompress = onCompressNegative,
                        onClear = { onNegativePromptChange("") },
                        testTagPrefix = "negative"
                    )
                }
            }
        }

        // Offline Textual Inversion Embeddings (.safetensors · 768-dim SD1.5)
        EmbeddingsManagerCard(
            positivePrompt = ui.prompt,
            negativePrompt = ui.settings.negativePrompt,
            embeddings = ui.importedEmbeddings,
            isImporting = ui.isImportingEmbedding,
            downloadingIds = ui.downloadingEmbeddingIds,
            warningMessage = ui.embeddingWarning,
            onTogglePositiveBooster = onTogglePositiveBooster,
            onToggleNegativeSaver = onToggleNegativeSaver,
            onImportUri = onImportEmbedding,
            onInsertEmbedding = onInsertEmbedding,
            onDeleteEmbedding = onDeleteEmbedding,
            onDismissWarning = onDismissEmbeddingWarning
        )

        // Bottom Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, DreamColors.RoyalIndigo.copy(alpha = 0.45f)),
                modifier = Modifier
                    .weight(0.36f)
                    .height(52.dp)
                    .testTag("prompt_editor_done_button")
            ) {
                Text(
                    text = "Done",
                    color = DreamColors.DeepInk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                )
            }

            Button(
                onClick = onSaveAndGenerate,
                enabled = ui.prompt.isNotBlank() && !ui.isGenerating,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color(0x6694A3B8)
                ),
                modifier = Modifier
                    .weight(0.64f)
                    .height(52.dp)
                    .testTag("prompt_editor_generate_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (ui.prompt.isNotBlank() && !ui.isGenerating) {
                                Brush.horizontalGradient(
                                    listOf(DreamColors.RoyalIndigo, DreamColors.PeacockBlue)
                                )
                            } else {
                                Brush.horizontalGradient(
                                    listOf(Color(0x8064748B), Color(0x8064748B))
                                )
                            },
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (ui.isGenerating) "Generating…" else "Save & Generate",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                    }
                }
            }
        }
    }
}
