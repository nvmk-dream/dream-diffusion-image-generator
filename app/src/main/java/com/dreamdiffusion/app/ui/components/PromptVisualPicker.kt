package com.dreamdiffusion.app.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.dreamdiffusion.app.data.CustomChipStore
import com.dreamdiffusion.app.data.PromptChipCatalog
import com.dreamdiffusion.app.data.PromptChipGroup
import com.dreamdiffusion.app.data.PromptChipOption
import com.dreamdiffusion.app.data.PromptChipSection
import com.dreamdiffusion.app.ui.theme.DreamColors
import java.io.File

private const val CUSTOM_SECTION_ID = "sec_custom"
private const val CUSTOM_GROUP_ID = "custom_chips"

/**
 * Interactive Visual Option Picker card for Prompt Studio.
 * - Single-select per built-in sub-category group (A–N).
 * - Multi-select user-created tags in O. Custom.
 * - Long-press ANY photo/placeholder card to set or replace its thumbnail offline via Photo Picker.
 */
@Composable
fun PromptVisualPickerCard(
    currentPrompt: String,
    onPromptChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var expanded by remember { mutableStateOf(true) }
    var customOptions by remember { mutableStateOf(CustomChipStore.loadCustomOptions(context)) }
    var customThumbs by remember { mutableStateOf(CustomChipStore.getAllCustomThumbPaths(context)) }
    var thumbVersion by remember { mutableIntStateOf(0) }

    var longPressedOption by remember { mutableStateOf<Pair<PromptChipOption, Boolean>?>(null) }
    var pendingPickOptionId by remember { mutableStateOf<String?>(null) }
    var showAddCustomDialog by remember { mutableStateOf(false) }

    val thumbPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val optId = pendingPickOptionId
        pendingPickOptionId = null
        if (uri != null && optId != null) {
            val saved = CustomChipStore.saveCustomThumbFromUri(context, optId, uri)
            if (saved != null) {
                customThumbs = CustomChipStore.getAllCustomThumbPaths(context)
                thumbVersion++
            }
        }
    }

    val allSections = remember(customOptions) {
        val customSection = PromptChipSection(
            id = CUSTOM_SECTION_ID,
            code = "O",
            title = "Custom",
            groups = listOf(
                PromptChipGroup(
                    id = CUSTOM_GROUP_ID,
                    title = "My Chips",
                    subtitle = "உங்கள் சொந்த prompt chips · Long-press செய்து photo மாற்றலாம்",
                    options = customOptions,
                    thumbnailAspectRatio = 0.85f
                )
            )
        )
        PromptChipCatalog.sections + customSection
    }

    var selectedSectionId by remember { mutableStateOf(allSections.first().id) }
    var selectedGroupBySection by remember {
        mutableStateOf(allSections.associate { it.id to it.groups.first().id })
    }

    val activeSection = allSections.firstOrNull { it.id == selectedSectionId } ?: allSections.first()
    val activeGroupId = selectedGroupBySection[activeSection.id] ?: activeSection.groups.first().id
    val activeGroup = activeSection.groups.firstOrNull { it.id == activeGroupId } ?: activeSection.groups.first()
    val isCustomSection = activeSection.id == CUSTOM_SECTION_ID

    val activeBuiltInSelections = remember(currentPrompt) {
        PromptChipCatalog.allSelected(currentPrompt)
    }
    val activeCustomSelections = remember(currentPrompt, customOptions) {
        customOptions.filter { PromptChipCatalog.isTagSelected(currentPrompt, it) }
    }
    val totalSelectedCount = activeBuiltInSelections.size + activeCustomSelections.size

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { expanded = !expanded }
                    .padding(vertical = 2.dp)
                    .testTag("visual_picker_header"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(DreamColors.RoyalIndigo.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Style,
                            contentDescription = "Quick Visual Picker",
                            tint = DreamColors.RoyalIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Quick Visual Picker",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = DreamColors.DeepInk
                            )
                            if (totalSelectedCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = DreamColors.RoyalIndigo
                                ) {
                                    Text(
                                        text = "$totalSelectedCount",
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Tap = select · Long-press = change photo",
                            fontSize = 11.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (totalSelectedCount > 0) {
                        Surface(
                            onClick = {
                                var cleaned = PromptChipCatalog.clearAllChipTags(currentPrompt)
                                customOptions.forEach { opt ->
                                    if (PromptChipCatalog.isTagSelected(cleaned, opt)) {
                                        cleaned = PromptChipCatalog.toggleMultiSelect(cleaned, opt)
                                    }
                                }
                                onPromptChange(cleaned)
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = DreamColors.GlassSurfaceStrong,
                            border = BorderStroke(1.dp, DreamColors.GlassBorder),
                            modifier = Modifier.testTag("visual_picker_clear_all")
                        ) {
                            Text(
                                text = "Clear",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DreamColors.MutedInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse picker" else "Expand picker",
                        tint = DreamColors.DeepInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Active selected chips strip
            if (totalSelectedCount > 0) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(activeBuiltInSelections, key = { "${it.first.id}_${it.second.id}" }) { (group, option) ->
                        SelectedPill(
                            option = option,
                            onRemove = {
                                onPromptChange(PromptChipCatalog.toggleSingleSelect(currentPrompt, group, option))
                            }
                        )
                    }
                    items(activeCustomSelections, key = { "cust_${it.id}" }) { option ->
                        SelectedPill(
                            option = option,
                            onRemove = {
                                onPromptChange(PromptChipCatalog.toggleMultiSelect(currentPrompt, option))
                            }
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Top-level Section Tabs (A..O)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(allSections, key = { it.id }) { section ->
                            val isSelected = section.id == activeSection.id
                            val count = if (section.id == CUSTOM_SECTION_ID) {
                                activeCustomSelections.size
                            } else {
                                PromptChipCatalog.countSelectedInSection(currentPrompt, section)
                            }
                            Surface(
                                onClick = { selectedSectionId = section.id },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) DreamColors.RoyalIndigo else DreamColors.GlassSurfaceStrong,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) DreamColors.RoyalIndigo else DreamColors.GlassBorder
                                ),
                                modifier = Modifier.testTag("section_tab_${section.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "${section.code}. ${section.title}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else DreamColors.DeepInk
                                    )
                                    if (count > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(17.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) Color.White.copy(alpha = 0.25f)
                                                    else DreamColors.RoyalIndigo.copy(alpha = 0.16f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$count",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else DreamColors.RoyalIndigo
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Sub-category pills
                    if (activeSection.groups.size > 1) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(activeSection.groups, key = { it.id }) { group ->
                                val isGroupActive = group.id == activeGroup.id
                                val hasPick = PromptChipCatalog.findSelected(currentPrompt, group) != null
                                Surface(
                                    onClick = {
                                        selectedGroupBySection = selectedGroupBySection + (activeSection.id to group.id)
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isGroupActive) {
                                        DreamColors.PeacockBlue.copy(alpha = 0.18f)
                                    } else {
                                        Color(0x99FFFFFF)
                                    },
                                    border = BorderStroke(
                                        width = if (isGroupActive) 1.3.dp else 1.dp,
                                        color = if (isGroupActive) DreamColors.PeacockBlue else DreamColors.GlassBorder
                                    ),
                                    modifier = Modifier.testTag("group_tab_${group.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (hasPick) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(DreamColors.RoyalIndigo)
                                            )
                                        }
                                        Text(
                                            text = "${group.title} (${group.options.size})",
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isGroupActive) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isGroupActive) DreamColors.DeepInk else DreamColors.MutedInk
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Subtitle + Add Custom button for O. Custom
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = activeGroup.subtitle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = DreamColors.MutedInk,
                            modifier = Modifier.weight(1f)
                        )
                        if (isCustomSection) {
                            Surface(
                                onClick = { showAddCustomDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                color = DreamColors.RoyalIndigo,
                                modifier = Modifier.testTag("add_custom_chip_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "Add custom chip",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Add Chip",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    val isSwatchGroup = activeGroup.options.firstOrNull()?.swatchColors != null
                    if (isCustomSection && customOptions.isEmpty()) {
                        Surface(
                            onClick = { showAddCustomDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xAAFFFFFF),
                            border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = DreamColors.RoyalIndigo,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "No custom chips yet — tap + Add Chip",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DreamColors.DeepInk
                                )
                                Text(
                                    text = "Add your own prompt tags & long-press to attach photos",
                                    fontSize = 11.sp,
                                    color = DreamColors.MutedInk,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else if (isSwatchGroup) {
                        val selectedInGroup = remember(currentPrompt, activeGroup.id) {
                            PromptChipCatalog.findSelected(currentPrompt, activeGroup)
                        }
                        ColorSwatchGrid(
                            group = activeGroup,
                            selectedOptionId = selectedInGroup?.id,
                            onSelect = { opt ->
                                onPromptChange(PromptChipCatalog.toggleSingleSelect(currentPrompt, activeGroup, opt))
                            }
                        )
                    } else {
                        val selectedIds = remember(currentPrompt, activeGroup.id, customOptions) {
                            if (isCustomSection) {
                                activeCustomSelections.map { it.id }.toSet()
                            } else {
                                setOfNotNull(PromptChipCatalog.findSelected(currentPrompt, activeGroup)?.id)
                            }
                        }
                        PhotoThumbnailGrid(
                            group = activeGroup,
                            selectedIds = selectedIds,
                            customThumbs = customThumbs,
                            thumbVersion = thumbVersion,
                            onSelect = { opt ->
                                if (isCustomSection) {
                                    onPromptChange(PromptChipCatalog.toggleMultiSelect(currentPrompt, opt))
                                } else {
                                    onPromptChange(PromptChipCatalog.toggleSingleSelect(currentPrompt, activeGroup, opt))
                                }
                            },
                            onLongPress = { opt ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                longPressedOption = opt to isCustomSection
                            }
                        )
                    }
                }
            }
        }
    }

    // Long-Press Thumbnail Action Dialog
    longPressedOption?.let { (option, isCustom) ->
        val safeKey = option.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val hasCustomThumb = customThumbs.containsKey(safeKey)
        AlertDialog(
            onDismissRequest = { longPressedOption = null },
            title = {
                Text(
                    text = option.label.replace("\n", " "),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Tag: \"${option.promptTag}\"",
                        fontSize = 12.sp,
                        color = DreamColors.MutedInk
                    )
                    Button(
                        onClick = {
                            val id = option.id
                            longPressedOption = null
                            pendingPickOptionId = id
                            thumbPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(if (hasCustomThumb || option.drawableRes != null) "Change Thumbnail Photo" else "Pick Thumbnail Photo")
                    }
                    if (hasCustomThumb) {
                        OutlinedButton(
                            onClick = {
                                CustomChipStore.removeCustomThumb(context, option.id)
                                customThumbs = CustomChipStore.getAllCustomThumbPaths(context)
                                thumbVersion++
                                longPressedOption = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text(if (option.drawableRes != null) "Reset to Default Photo" else "Remove Photo")
                        }
                    }
                    if (isCustom) {
                        OutlinedButton(
                            onClick = {
                                if (PromptChipCatalog.isTagSelected(currentPrompt, option)) {
                                    onPromptChange(PromptChipCatalog.toggleMultiSelect(currentPrompt, option))
                                }
                                customOptions = CustomChipStore.deleteCustomOption(context, option.id)
                                customThumbs = CustomChipStore.getAllCustomThumbPaths(context)
                                thumbVersion++
                                longPressedOption = null
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Delete Custom Chip")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { longPressedOption = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Add Custom Chip Dialog
    if (showAddCustomDialog) {
        var newLabel by remember { mutableStateOf("") }
        var newTag by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddCustomDialog = false },
            title = { Text("Add Custom Chip", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newLabel,
                        onValueChange = { newLabel = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newTag,
                        onValueChange = { newTag = it },
                        label = { Text("English Prompt Tag") },
                        placeholder = { Text("Same as name if empty") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Tip: சேர்த்த பிறகு அந்த card-ஐ long-press செய்து photo வைக்கலாம்.",
                        fontSize = 11.sp,
                        color = DreamColors.MutedInk
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = newLabel.trim().isNotEmpty(),
                    onClick = {
                        customOptions = CustomChipStore.addCustomOption(context, newLabel, newTag)
                        showAddCustomDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCustomDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SelectedPill(
    option: PromptChipOption,
    onRemove: () -> Unit
) {
    Surface(
        onClick = onRemove,
        shape = RoundedCornerShape(20.dp),
        color = DreamColors.RoyalIndigo.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.42f)),
        modifier = Modifier.testTag("selected_chip_${option.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            option.swatchColors?.firstOrNull()?.let { hex ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(0.6.dp, Color.White, CircleShape)
                )
            }
            Text(
                text = option.label.replace("\n", " "),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = DreamColors.RoyalIndigo
            )
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove ${option.label}",
                tint = DreamColors.RoyalIndigo,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
private fun PhotoThumbnailGrid(
    group: PromptChipGroup,
    selectedIds: Set<String>,
    customThumbs: Map<String, String>,
    thumbVersion: Int,
    onSelect: (PromptChipOption) -> Unit,
    onLongPress: (PromptChipOption) -> Unit
) {
    val rows = remember(group.id, group.options) { group.options.chunked(3) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { option ->
                    val safeKey = option.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                    ThumbnailOptionCard(
                        option = option,
                        isSelected = option.id in selectedIds,
                        aspectRatio = group.thumbnailAspectRatio,
                        fitFullImage = group.fitFullImage,
                        customThumbPath = customThumbs[safeKey],
                        thumbVersion = thumbVersion,
                        onClick = { onSelect(option) },
                        onLongClick = { onLongPress(option) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThumbnailOptionCard(
    option: PromptChipOption,
    isSelected: Boolean,
    aspectRatio: Float,
    fitFullImage: Boolean,
    customThumbPath: String?,
    thumbVersion: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)

    Surface(
        shape = shape,
        color = if (isSelected) DreamColors.RoyalIndigo.copy(alpha = 0.14f) else Color(0xEBFFFFFF),
        border = BorderStroke(
            width = if (isSelected) 2.2.dp else 1.dp,
            color = if (isSelected) DreamColors.RoyalIndigo else Color(0x889BC4D4)
        ),
        shadowElevation = if (isSelected) 3.dp else 0.dp,
        modifier = modifier
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("chip_option_${option.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
                    .clip(RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp))
                    .background(if (fitFullImage) Color(0xFFE8E7EC) else Color(0xFFE9ECEF)),
                contentAlignment = Alignment.Center
            ) {
                if (customThumbPath != null) {
                    val req = remember(customThumbPath, thumbVersion) {
                        ImageRequest.Builder(context)
                            .data(File(customThumbPath))
                            .memoryCacheKey("${customThumbPath}_$thumbVersion")
                            .diskCacheKey("${customThumbPath}_$thumbVersion")
                            .build()
                    }
                    AsyncImage(
                        model = req,
                        contentDescription = option.label.replace("\n", " "),
                        contentScale = if (fitFullImage) ContentScale.Fit else ContentScale.Crop,
                        alignment = if (fitFullImage) Alignment.BottomCenter else Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (option.drawableRes != null) {
                    Image(
                        painter = painterResource(id = option.drawableRes),
                        contentDescription = option.label.replace("\n", " "),
                        contentScale = if (fitFullImage) ContentScale.Fit else ContentScale.Crop,
                        alignment = if (fitFullImage) Alignment.BottomCenter else Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = "Hold to add photo",
                            tint = DreamColors.RoyalIndigo.copy(alpha = 0.65f),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Hold to add\nphoto",
                            fontSize = 9.sp,
                            lineHeight = 10.5.sp,
                            color = DreamColors.MutedInk,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(DreamColors.RoyalIndigo)
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .background(if (isSelected) DreamColors.RoyalIndigo else Color(0xF5FFFFFF))
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.label,
                    fontSize = 10.sp,
                    lineHeight = 11.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isSelected) Color.White else DreamColors.DeepInk,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ColorSwatchGrid(
    group: PromptChipGroup,
    selectedOptionId: String?,
    onSelect: (PromptChipOption) -> Unit
) {
    val rows = remember(group.id) { group.options.chunked(4) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { option ->
                    ColorSwatchCard(
                        option = option,
                        isSelected = option.id == selectedOptionId,
                        onClick = { onSelect(option) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(4 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchCard(
    option: PromptChipOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = (option.swatchColors ?: listOf(0xFF1A1A1A, 0xFF333333)).map { Color(it) }
    val primaryColor = colors.first()
    val checkTint = if (primaryColor.luminance() > 0.58f) DreamColors.DeepInk else Color.White

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) DreamColors.RoyalIndigo.copy(alpha = 0.14f) else Color(0xCCFFFFFF),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) DreamColors.RoyalIndigo else Color(0x709BC4D4)
        ),
        modifier = modifier.testTag("chip_option_${option.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(colors = colors),
                        shape = CircleShape
                    )
                    .border(
                        width = if (isSelected) 2.2.dp else 1.2.dp,
                        color = if (isSelected) Color.White else Color(0x55000000),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected ${option.label}",
                        tint = checkTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Text(
                text = option.label,
                fontSize = 10.sp,
                lineHeight = 11.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) DreamColors.RoyalIndigo else DreamColors.DeepInk,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
