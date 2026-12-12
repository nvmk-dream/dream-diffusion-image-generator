package com.dreamdiffusion.app.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SavedCombosCard(
    combos: List<SavedPromptCombo>,
    canSaveCurrent: Boolean,
    onSaveCombo: (name: String, includeNegative: Boolean) -> Unit,
    onApplyCombo: (combo: SavedPromptCombo, append: Boolean) -> Unit,
    onDeleteCombo: (id: String) -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var comboToConfirm by remember { mutableStateOf<SavedPromptCombo?>(null) }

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
                            text = "Saved Combos · சுருக்கு விசை",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "1-Tap-ல் உங்களுக்குப் பிடித்த Prompt combo-வை load செய்யலாம்",
                            fontSize = 11.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                }

                Surface(
                    onClick = { if (canSaveCurrent) showSaveDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    color = if (canSaveCurrent) DreamColors.RoyalIndigo else Color(0xFFE2E8F0),
                    modifier = Modifier.testTag("save_prompt_combo_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkAdd,
                            contentDescription = "Save current combo",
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

            if (combos.isEmpty()) {
                Text(
                    text = "இன்னும் எந்த combo-வும் சேமிக்கப்படவில்லை. Tags தேர்வு செய்த பிறகு '+ Save' அழுத்தி சேமிக்கவும்.",
                    fontSize = 11.5.sp,
                    color = DreamColors.MutedInk
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    combos.forEach { combo ->
                        Surface(
                            onClick = { comboToConfirm = combo },
                            shape = RoundedCornerShape(12.dp),
                            color = DreamColors.GlassSurfaceStrong,
                            border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.28f)),
                            modifier = Modifier.testTag("combo_chip_${combo.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = combo.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DreamColors.DeepInk
                                )
                                if (combo.negativePrompt.isNotBlank()) {
                                    Text(
                                        text = "+NEG",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DreamColors.PeacockBlue
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteCombo(combo.id) },
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Delete combo",
                                        tint = DreamColors.MutedInk,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var name by remember { mutableStateOf("") }
        var includeNeg by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Prompt Combo", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Combo பெயர் (எ.கா: சேலை Portrait)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = includeNeg,
                            onCheckedChange = { includeNeg = it }
                        )
                        Text(
                            text = "Negative Prompt-ஐயும் சேர்த்து சேமிக்கவும்",
                            fontSize = 12.5.sp,
                            color = DreamColors.DeepInk
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCombo(name, includeNeg)
                        showSaveDialog = false
                    },
                    enabled = name.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    comboToConfirm?.let { combo ->
        AlertDialog(
            onDismissRequest = { comboToConfirm = null },
            title = { Text(combo.name, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = combo.positivePrompt.take(180),
                        fontSize = 12.sp,
                        color = DreamColors.SlateInk
                    )
                    Text(
                        text = "தற்போதைய prompt-ஐ மாற்ற வேண்டுமா அல்லது இறுதியில் சேர்க்க வேண்டுமா?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = DreamColors.DeepInk
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            onApplyCombo(combo, true)
                            comboToConfirm = null
                        }
                    ) {
                        Text("+ Append")
                    }
                    Button(
                        onClick = {
                            onApplyCombo(combo, false)
                            comboToConfirm = null
                        }
                    ) {
                        Text("Replace")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { comboToConfirm = null }) {
                    Text("Cancel")
                }
            }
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
