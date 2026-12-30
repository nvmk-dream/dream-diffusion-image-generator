package com.dreamdiffusion.app.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dreamdiffusion.app.data.BuiltInEmbeddingCatalog
import com.dreamdiffusion.app.data.ImportedEmbedding
import com.dreamdiffusion.app.data.PromptChipCatalog
import com.dreamdiffusion.app.data.QuickComboMerger
import com.dreamdiffusion.app.data.SavedPromptCombo
import com.dreamdiffusion.app.data.TokenizeResult
import com.dreamdiffusion.app.ui.theme.DreamColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClipTokenMeterBar(
    tokenCount: Int,
    exactInfo: TokenizeResult?,
    maxBudgetOverride: Int = 77,
    compressedBadge: String? = null,
    showSortButton: Boolean,
    onCompress: () -> Unit,
    onSort: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    testTagPrefix: String
) {
    val isCloudBudget = maxBudgetOverride > 77
    val maxBudget = if (isCloudBudget) maxBudgetOverride else (exactInfo?.maxLength ?: maxBudgetOverride)
    val displayCount = exactInfo?.count ?: tokenCount
    val isExact = exactInfo != null
    val overBudget = displayCount > maxBudget
    val warnBudget = displayCount in (maxBudget - 11)..maxBudget
    val meterColor = when {
        overBudget -> DreamColors.DangerRed
        warnBudget -> Color(0xFFD97706)
        else -> Color(0xFF0F766E)
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = meterColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, meterColor.copy(alpha = 0.35f)),
                modifier = Modifier.testTag("${testTagPrefix}_clip_meter")
            ) {
                Text(
                    text = when {
                        isCloudBudget -> "CLOUD: ~$displayCount / $maxBudget ✓"
                        isExact -> "CLIP: $displayCount / $maxBudget ✓"
                        else -> "CLIP: ~$displayCount / $maxBudget"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = meterColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            if (!compressedBadge.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DreamColors.SuccessTeal.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, DreamColors.SuccessTeal.copy(alpha = 0.42f)),
                    modifier = Modifier.testTag("${testTagPrefix}_compressed_badge")
                ) {
                    Text(
                        text = compressedBadge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DreamColors.SuccessTeal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            } else if (overBudget) {
                Text(
                    text = "Over $maxBudget — cut ஆகலாம்",
                    fontSize = 11.sp,
                    color = meterColor,
                    modifier = Modifier.align(Alignment.CenterVertically),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onCompress,
                shape = RoundedCornerShape(8.dp),
                color = DreamColors.SuccessTeal.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, DreamColors.SuccessTeal.copy(alpha = 0.40f)),
                modifier = Modifier.testTag("${testTagPrefix}_compress_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Compress,
                        contentDescription = "Compress tokens",
                        tint = DreamColors.SuccessTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Compress",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DreamColors.SuccessTeal
                    )
                }
            }

            if (showSortButton && onSort != null) {
                Surface(
                    onClick = onSort,
                    shape = RoundedCornerShape(8.dp),
                    color = DreamColors.RoyalIndigo.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("${testTagPrefix}_sort_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapVert,
                            contentDescription = "Sort by prompt priority",
                            tint = DreamColors.RoyalIndigo,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Sort",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DreamColors.RoyalIndigo
                        )
                    }
                }
            }

            if (onClear != null) {
                Surface(
                    onClick = onClear,
                    shape = RoundedCornerShape(8.dp),
                    color = DreamColors.DangerSoft,
                    border = BorderStroke(1.dp, DreamColors.DangerRed.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("${testTagPrefix}_clear_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = "Clear prompt",
                            tint = DreamColors.DangerRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Clear",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DreamColors.DangerRed
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuickPromptChipPill(
    combo: SavedPromptCombo,
    isActive: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(12.dp)
    Surface(
        shape = shape,
        color = if (isActive) DreamColors.RoyalIndigo else DreamColors.GlassSurfaceStrong,
        border = BorderStroke(
            width = if (isActive) 1.2.dp else 1.dp,
            color = if (isActive) DreamColors.RoyalIndigo else DreamColors.RoyalIndigo.copy(alpha = 0.28f)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .combinedClickable(
                onClick = onTap,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            )
            .testTag("combo_chip_${combo.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isActive) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Active",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = combo.name,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isActive) Color.White else DreamColors.DeepInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SaveQuickPromptDialog(
    initialPrompt: String,
    onDismiss: () -> Unit,
    onSave: (name: String, editedPrompt: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var promptText by remember(initialPrompt) { mutableStateOf(initialPrompt) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Prompt Save", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Chip பெயர் (எ.கா: xxxx1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val bustHighlight = remember { BustPromptVisualTransformation() }
                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    visualTransformation = bustHighlight,
                    label = { Text("Positive Prompt") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 160.dp)
                )
                Text(
                    text = "☁️ Save செய்தவுடன் Cloudinary-இலும் backup ஆகும் · Long-Press செய்து எப்போது வேண்டுமானாலும் மாற்றலாம்.",
                    fontSize = 11.sp,
                    color = DreamColors.MutedInk
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name.trim(), promptText.trim())
                    onDismiss()
                },
                enabled = name.isNotBlank() && promptText.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditQuickPromptDialog(
    combo: SavedPromptCombo,
    onDismiss: () -> Unit,
    onSaveEdit: (id: String, newName: String, newPrompt: String) -> Unit,
    onAppendToBox: (SavedPromptCombo) -> Unit,
    onReplaceAllInBox: ((SavedPromptCombo) -> Unit)? = null,
    onDelete: (id: String) -> Unit
) {
    var name by remember(combo.id) { mutableStateOf(combo.name) }
    var promptText by remember(combo.id) { mutableStateOf(combo.positivePrompt) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Prompt மாற்றம் / Edit", fontWeight = FontWeight.Bold, fontSize = 16.5.sp)
                IconButton(
                    onClick = {
                        onDelete(combo.id)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("delete_combo_${combo.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete saved prompt",
                        tint = DreamColors.DangerRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Chip பெயர்") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val bustHighlight = remember { BustPromptVisualTransformation() }
                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    visualTransformation = bustHighlight,
                    label = { Text("Positive Prompt") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                )
            }
        },
        confirmButton = {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (onReplaceAllInBox != null) {
                    TextButton(
                        onClick = {
                            onReplaceAllInBox(combo)
                            onDismiss()
                        }
                    ) {
                        Text("Replace All")
                    }
                }
                TextButton(
                    onClick = {
                        onAppendToBox(combo)
                        onDismiss()
                    }
                ) {
                    Text("+ Add")
                }
                Button(
                    onClick = {
                        onSaveEdit(combo.id, name.trim(), promptText.trim())
                        onDismiss()
                    },
                    enabled = name.isNotBlank() && promptText.isNotBlank()
                ) {
                    Text("Update")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun GenerateQuickPromptStrip(
    combos: List<SavedPromptCombo>,
    currentPrompt: String,
    isSyncing: Boolean,
    onPromptReplace: (String) -> Unit,
    onSaveNewCombo: (name: String) -> Unit,
    onApplyCombo: (combo: SavedPromptCombo, append: Boolean) -> Unit,
    onReplaceCombo: ((SavedPromptCombo) -> Unit)? = null,
    onUpdateCombo: (id: String, newName: String, newPrompt: String) -> Unit,
    onDeleteCombo: (id: String) -> Unit,
    onSyncCloud: () -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var editingCombo by remember { mutableStateOf<SavedPromptCombo?>(null) }

    if (combos.isNotEmpty() || currentPrompt.isNotBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = DreamColors.RoyalIndigo,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Quick Chips (Tap: Combine · Long-Press: Edit)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DreamColors.MutedInk
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onSyncCloud,
                        shape = RoundedCornerShape(8.dp),
                        color = DreamColors.GlassSurfaceStrong,
                        border = BorderStroke(0.8.dp, DreamColors.GlassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("generate_sync_prompts_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(11.dp),
                                    strokeWidth = 1.6.dp,
                                    color = DreamColors.RoyalIndigo
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.CloudSync,
                                    contentDescription = "Sync Cloudinary Prompts",
                                    tint = DreamColors.CloudBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = "Sync",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DreamColors.CloudBlue
                            )
                        }
                    }
                    if (currentPrompt.isNotBlank()) {
                        Surface(
                            onClick = { showSaveDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            color = DreamColors.RoyalIndigo,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("generate_save_quick_chip_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Save prompt as Quick Chip",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Save",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (combos.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    combos.forEach { combo ->
                        val active = QuickComboMerger.isActive(currentPrompt, combo)
                        QuickPromptChipPill(
                            combo = combo,
                            isActive = active,
                            onTap = { onApplyCombo(combo, false) },
                            onLongPress = { editingCombo = combo }
                        )
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        SaveQuickPromptDialog(
            initialPrompt = currentPrompt,
            onDismiss = { showSaveDialog = false },
            onSave = { name, editedPrompt ->
                if (editedPrompt != currentPrompt.trim()) {
                    onPromptReplace(editedPrompt)
                }
                onSaveNewCombo(name)
            }
        )
    }

    editingCombo?.let { combo ->
        EditQuickPromptDialog(
            combo = combo,
            onDismiss = { editingCombo = null },
            onSaveEdit = onUpdateCombo,
            onAppendToBox = { onApplyCombo(it, true) },
            onReplaceAllInBox = onReplaceCombo,
            onDelete = onDeleteCombo
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FullBodySquareHintBanner(
    isNpuSquare: Boolean,
    isSquare512: Boolean = true,
    hasLensConflict: Boolean = false,
    isLowCfgModel: Boolean = false,
    onFixLensConflict: (() -> Unit)? = null,
    onOpenModels: (() -> Unit)? = null,
    onEnableCloud: (() -> Unit)? = null,
    onSwitchToPortraitSize: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFDF3D7),
        border = BorderStroke(1.dp, DreamColors.RoyalGold.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("full_body_square_hint_banner")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = "Resolution hint",
                    tint = Color(0xFFB45309),
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(18.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = when {
                            isNpuSquare -> "512×512 NPU — Full Body crop ஆகலாம்"
                            hasLensConflict -> "85mm portrait lens — Full Body crop ஆகலாம்"
                            isLowCfgModel -> "Low CFG Hyper model — Negative Prompt weak"
                            else -> "512×512 Square — Full Body crop ஆகலாம்"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78350F)
                    )
                    if (isSquare512) {
                        Text(
                            text = if (isNpuSquare) {
                                "முழு உடல் தலை முதல் கால் வரை & முகம்/கை தெளிவாக வர CPU Portrait (512×768) அல்லது Cloud (512×768 / 768×1024) பயன்படுத்தவும். NPU 512×512-ல் மட்டுமே இயங்கும்."
                            } else {
                                "முழு உடல் படம் பாதி நெஞ்சு வரை வெட்டப்படாமல் வர 512×768 Portrait அளவுக்கு மாற்றவும்."
                            },
                            fontSize = 11.sp,
                            lineHeight = 15.5.sp,
                            color = Color(0xFF92400E)
                        )
                    }
                    if (hasLensConflict) {
                        Text(
                            text = "⚠️ '85mm portrait lens / bokeh' நீக்கி '24mm wide angle lens' மாற்றினால் முழு உடல் எளிதாக வரும்.",
                            fontSize = 10.8.sp,
                            lineHeight = 15.sp,
                            color = Color(0xFF7C2D12)
                        )
                    }
                    if (isLowCfgModel) {
                        Text(
                            text = "⚡ Hyper CFG ≤ 2.5-இல் negative prompt weak. Positive-இல் 'very wide shot, feet on ground, floor' சேர்க்கவும் அல்லது Realisian V6 / AbsoluteReality பயன்படுத்தவும்.",
                            fontSize = 10.8.sp,
                            lineHeight = 15.sp,
                            color = Color(0xFF7C2D12)
                        )
                    }
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (hasLensConflict && onFixLensConflict != null) {
                    Surface(
                        onClick = onFixLensConflict,
                        shape = RoundedCornerShape(9.dp),
                        color = Color(0xFFB45309),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hint_fix_lens_conflict_button")
                    ) {
                        Text(
                            text = "Fix → 24mm Wide",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                if (isNpuSquare) {
                    if (onOpenModels != null) {
                        Surface(
                            onClick = onOpenModels,
                            shape = RoundedCornerShape(9.dp),
                            color = DreamColors.RoyalIndigo,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("hint_open_models_button")
                        ) {
                            Text(
                                text = "CPU / Models",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (onEnableCloud != null) {
                        Surface(
                            onClick = onEnableCloud,
                            shape = RoundedCornerShape(9.dp),
                            color = DreamColors.CloudBlue,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("hint_enable_cloud_button")
                        ) {
                            Text(
                                text = "Cloud Portrait",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                } else if (isSquare512 && onSwitchToPortraitSize != null) {
                    Surface(
                        onClick = onSwitchToPortraitSize,
                        shape = RoundedCornerShape(9.dp),
                        color = DreamColors.RoyalIndigo,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hint_switch_portrait_size_button")
                    ) {
                        Text(
                            text = "512×768 Portrait மாற்று",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SavedCombosCard(
    combos: List<SavedPromptCombo>,
    currentPrompt: String,
    canSaveCurrent: Boolean,
    isSyncing: Boolean,
    syncStatus: String?,
    onPromptReplace: (String) -> Unit,
    onSaveCombo: (name: String, includeNegative: Boolean) -> Unit,
    onApplyCombo: (combo: SavedPromptCombo, append: Boolean) -> Unit,
    onReplaceCombo: ((SavedPromptCombo) -> Unit)? = null,
    onUpdateCombo: (id: String, newName: String, newPrompt: String) -> Unit,
    onDeleteCombo: (id: String) -> Unit,
    onSyncCloud: () -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var editingCombo by remember { mutableStateOf<SavedPromptCombo?>(null) }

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmarks,
                        contentDescription = null,
                        tint = DreamColors.RoyalIndigo,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Quick Chips · சுருக்கு விசை",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = syncStatus?.let { "$it · Tap: Combine · Long-Press: Edit" }
                                ?: "Tap: Combine (Quality + Character) · Long-Press: Edit",
                            fontSize = 11.sp,
                            color = DreamColors.MutedInk,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onSyncCloud,
                        shape = RoundedCornerShape(10.dp),
                        color = DreamColors.GlassSurfaceStrong,
                        border = BorderStroke(1.dp, DreamColors.GlassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sync_prompt_combo_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(13.dp),
                                    strokeWidth = 1.8.dp,
                                    color = DreamColors.RoyalIndigo
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.CloudSync,
                                    contentDescription = "Sync with Cloudinary",
                                    tint = DreamColors.CloudBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "Sync",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DreamColors.CloudBlue
                            )
                        }
                    }
                    Surface(
                        onClick = { if (canSaveCurrent) showSaveDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        color = if (canSaveCurrent) DreamColors.RoyalIndigo else Color(0xFFE2E8F0),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("save_prompt_combo_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BookmarkAdd,
                                contentDescription = "Save current prompt",
                                tint = if (canSaveCurrent) Color.White else DreamColors.MutedInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "+ Save",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (canSaveCurrent) Color.White else DreamColors.MutedInk
                            )
                        }
                    }
                }
            }
            if (combos.isEmpty()) {
                Text(
                    text = "இன்னும் எந்த Quick Chip-உம் சேமிக்கப்படவில்லை. Prompt எழுதி '+ Save' அழுத்தி பெயரிட்டு சேமிக்கவும்.",
                    fontSize = 11.5.sp,
                    color = DreamColors.MutedInk
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    combos.forEach { combo ->
                        val active = QuickComboMerger.isActive(currentPrompt, combo)
                        QuickPromptChipPill(
                            combo = combo,
                            isActive = active,
                            onTap = { onApplyCombo(combo, false) },
                            onLongPress = { editingCombo = combo }
                        )
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        SaveQuickPromptDialog(
            initialPrompt = currentPrompt,
            onDismiss = { showSaveDialog = false },
            onSave = { name, editedPrompt ->
                if (editedPrompt != currentPrompt.trim()) {
                    onPromptReplace(editedPrompt)
                }
                onSaveCombo(name, false)
            }
        )
    }

    editingCombo?.let { combo ->
        EditQuickPromptDialog(
            combo = combo,
            onDismiss = { editingCombo = null },
            onSaveEdit = onUpdateCombo,
            onAppendToBox = { onApplyCombo(it, true) },
            onReplaceAllInBox = onReplaceCombo,
            onDelete = onDeleteCombo
        )
    }
}

@Composable
fun EmbeddingsManagerCard(
    positivePrompt: String,
    negativePrompt: String,
    embeddings: List<ImportedEmbedding>,
    isImporting: Boolean,
    downloadingIds: Set<String>,
    warningMessage: String?,
    onTogglePositiveBooster: (Boolean) -> Unit,
    onToggleNegativeSaver: (Boolean) -> Unit,
    onImportUri: (Uri) -> Unit,
    onInsertEmbedding: (stem: String, intoNegative: Boolean) -> Unit,
    onDeleteEmbedding: (fileName: String) -> Unit,
    onDismissWarning: () -> Unit
) {
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportUri(uri)
    }

    val isPositiveBoosterOn = remember(positivePrompt) {
        PromptChipCatalog.splitTokens(positivePrompt).any {
            it.equals(BuiltInEmbeddingCatalog.POSITIVE_BOOSTER_STEM, ignoreCase = true)
        }
    }
    val isNegativeSaverOn = remember(negativePrompt) {
        val tokens = PromptChipCatalog.splitTokens(negativePrompt)
        tokens.any { it.equals(BuiltInEmbeddingCatalog.NEGATIVE_EASY_STEM, ignoreCase = true) } &&
            tokens.any { it.equals(BuiltInEmbeddingCatalog.NEGATIVE_HAND_STEM, ignoreCase = true) }
    }

    val posInstalled = embeddings.any {
        it.stem.equals(BuiltInEmbeddingCatalog.POSITIVE_BOOSTER_STEM, ignoreCase = true)
    }
    val negInstalled = embeddings.any {
        it.stem.equals(BuiltInEmbeddingCatalog.NEGATIVE_EASY_STEM, ignoreCase = true)
    } && embeddings.any {
        it.stem.equals(BuiltInEmbeddingCatalog.NEGATIVE_HAND_STEM, ignoreCase = true)
    }

    val isPosDownloading = BuiltInEmbeddingCatalog.POSITIVE_BOOSTER_ID in downloadingIds
    val isNegDownloading = BuiltInEmbeddingCatalog.NEGATIVE_EASY_ID in downloadingIds ||
        BuiltInEmbeddingCatalog.NEGATIVE_HAND_ID in downloadingIds

    val customEmbeddings = remember(embeddings) {
        embeddings.filter { it.fileName.lowercase() !in BuiltInEmbeddingCatalog.builtInFileNamesLower }
    }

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Extension,
                        contentDescription = null,
                        tint = DreamColors.PeacockBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Smart Token Saver · AI Boosters",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "1-Tap ON/OFF · Auto-downloads SD1.5 (.safetensors)",
                            fontSize = 11.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                }

                Surface(
                    onClick = { if (!isImporting) filePicker.launch(arrayOf("*/*")) },
                    shape = RoundedCornerShape(10.dp),
                    color = DreamColors.PeacockBlue,
                    modifier = Modifier.testTag("import_embedding_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.UploadFile,
                            contentDescription = "Import .safetensors embedding",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isImporting) "Checking…" else "+ Import",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            if (!warningMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DreamColors.DangerSoft,
                    border = BorderStroke(1.dp, DreamColors.DangerRed.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("embedding_format_warning")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = "Format warning",
                            tint = DreamColors.DangerRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = warningMessage,
                            fontSize = 11.5.sp,
                            color = DreamColors.DangerRed,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissWarning,
                            modifier = Modifier.size(22.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss warning",
                                tint = DreamColors.DangerRed,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            // Switch 1: Positive Portrait Booster (fcDetailPortrait · 16 tok)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isPositiveBoosterOn) DreamColors.RoyalIndigo.copy(alpha = 0.10f) else DreamColors.GlassSurfaceStrong,
                border = BorderStroke(
                    1.dp,
                    if (isPositiveBoosterOn) DreamColors.RoyalIndigo.copy(alpha = 0.48f) else DreamColors.RoyalIndigo.copy(alpha = 0.22f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_positive_booster")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FaceRetouchingNatural,
                            contentDescription = null,
                            tint = DreamColors.RoyalIndigo,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Positive Portrait Booster",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DreamColors.DeepInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (posInstalled) DreamColors.SuccessTeal.copy(alpha = 0.14f) else DreamColors.RoyalIndigo.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = when {
                                            isPosDownloading -> "Saving…"
                                            posInstalled -> "Ready ✓"
                                            else -> "Auto-Get"
                                        },
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (posInstalled) DreamColors.SuccessTeal else DreamColors.RoyalIndigo,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "fcDetailPortrait · 16 tok — முகம், தோல் & கண் detail கூட்டும்",
                                fontSize = 11.sp,
                                color = DreamColors.MutedInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (isPosDownloading) {
                        CircularProgressIndicator(
                            strokeWidth = 2.5.dp,
                            color = DreamColors.RoyalIndigo,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Switch(
                            checked = isPositiveBoosterOn,
                            onCheckedChange = onTogglePositiveBooster,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = DreamColors.RoyalIndigo,
                                checkedThumbColor = Color.White
                            ),
                            modifier = Modifier.testTag("switch_positive_booster")
                        )
                    }
                }
            }

            // Switch 2: Negative Token Saver (EasyNegative + badhandv4 · 14 tok)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isNegativeSaverOn) DreamColors.SuccessTeal.copy(alpha = 0.10f) else DreamColors.GlassSurfaceStrong,
                border = BorderStroke(
                    1.dp,
                    if (isNegativeSaverOn) DreamColors.SuccessTeal.copy(alpha = 0.48f) else DreamColors.PeacockBlue.copy(alpha = 0.24f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_negative_saver")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = DreamColors.SuccessTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Negative Token Saver",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DreamColors.DeepInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (negInstalled) DreamColors.SuccessTeal.copy(alpha = 0.14f) else DreamColors.PeacockBlue.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = when {
                                            isNegDownloading -> "Saving…"
                                            negInstalled -> "Ready ✓"
                                            else -> "Auto-Get"
                                        },
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (negInstalled) DreamColors.SuccessTeal else DreamColors.PeacockBlue,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "EasyNegative + badhandv4 · 14 tok — நீளமான negative-ஐ ≤55/77 ஆக சுருக்கும்",
                                fontSize = 11.sp,
                                color = DreamColors.MutedInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (isNegDownloading) {
                        CircularProgressIndicator(
                            strokeWidth = 2.5.dp,
                            color = DreamColors.SuccessTeal,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Switch(
                            checked = isNegativeSaverOn,
                            onCheckedChange = onToggleNegativeSaver,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = DreamColors.SuccessTeal,
                                checkedThumbColor = Color.White
                            ),
                            modifier = Modifier.testTag("switch_negative_saver")
                        )
                    }
                }
            }

            if (customEmbeddings.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Custom Imported (.safetensors)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DreamColors.PeacockBlue
                    )
                    customEmbeddings.forEach { emb ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DreamColors.GlassSurfaceStrong,
                            border = BorderStroke(1.dp, DreamColors.PeacockBlue.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = emb.stem,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DreamColors.DeepInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${emb.tensorDims} · ${emb.vectorTokens} tok · ${(emb.sizeBytes / 1024).coerceAtLeast(1)} KB",
                                        fontSize = 10.5.sp,
                                        color = DreamColors.MutedInk
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = { onInsertEmbedding(emb.stem, false) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = DreamColors.RoyalIndigo.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "+Pos",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DreamColors.RoyalIndigo,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = { onInsertEmbedding(emb.stem, true) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = DreamColors.PeacockBlue.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "+Neg",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DreamColors.PeacockBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteEmbedding(emb.fileName) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete embedding",
                                            tint = DreamColors.DangerRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
