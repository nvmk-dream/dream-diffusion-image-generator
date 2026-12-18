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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.text.buildAnnotatedString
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
import com.dreamdiffusion.app.data.UserSectionDef
import com.dreamdiffusion.app.ui.theme.DreamColors
import java.io.File

private const val CUSTOM_CATEGORY_ID = "cat_custom"
private const val CUSTOM_SECTION_ID = "sec_custom"
private const val CUSTOM_GROUP_ID = "custom_chips"

/**
 * Interactive Visual Option Picker card for Prompt Studio.
 * - Photo Thumbnail Grids (2-col wide for Eyes/Teeth, 3-col for Hair/Body/Face/Bust/Lighting/etc.)
 * - Color Swatch Circles (Hair Colour, Skin Tone, Eye Colour)
 * - Pill Chips with (i) info tooltip (Age, Arm Pose, Body Pose, Dress, Location, Distance, Cam Angle)
 * - Universal "Add New Tags" & "Remove Tags" inside EVERY group
 * - Long-press ANY photo/placeholder card to set or replace its thumbnail offline via Photo Picker
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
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
    var userSections by remember { mutableStateOf(CustomChipStore.loadUserSections(context)) }
    var userSubgroups by remember { mutableStateOf(CustomChipStore.loadUserSubgroups(context)) }
    var sectionTitleOverrides by remember { mutableStateOf(CustomChipStore.loadSectionTitleOverrides(context)) }
    var groupTitleOverrides by remember { mutableStateOf(CustomChipStore.loadGroupTitleOverrides(context)) }
    var hiddenGroupIds by remember { mutableStateOf(CustomChipStore.loadHiddenGroupIds(context)) }
    var groupAddedOptions by remember { mutableStateOf(CustomChipStore.loadAllGroupOptions(context)) }
    var hiddenIds by remember { mutableStateOf(CustomChipStore.loadHiddenIds(context)) }
    var customThumbs by remember { mutableStateOf(CustomChipStore.getAllCustomThumbPaths(context)) }
    var thumbVersion by remember { mutableIntStateOf(0) }

    var removeMode by remember { mutableStateOf(false) }
    var longPressedInfo by remember { mutableStateOf<Triple<PromptChipOption, String, Boolean>?>(null) }
    var infoDialogOption by remember { mutableStateOf<PromptChipOption?>(null) }
    var addTagTargetGroup by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingPickOptionId by remember { mutableStateOf<String?>(null) }
    var showAddGroupDialog by remember { mutableStateOf(false) }
    var deleteGroupTarget by remember { mutableStateOf<PromptChipSection?>(null) }
    var priorityEditTarget by remember { mutableStateOf<UserSectionDef?>(null) }
    var editGroupSectionId by remember { mutableStateOf<String?>(null) }
    var addSubgroupSectionId by remember { mutableStateOf<String?>(null) }
    var renameSubgroupTarget by remember { mutableStateOf<PromptChipGroup?>(null) }
    var pendingConflict by remember { mutableStateOf<Triple<PromptChipGroup, PromptChipOption, List<PromptChipCatalog.ConflictHit>>?>(null) }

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

    val orderedSections = remember(
        userSections, userSubgroups, sectionTitleOverrides, groupTitleOverrides, hiddenGroupIds
    ) {
        val subsBySec = userSubgroups.groupBy { it.sectionId }
        val mappedUserSections = userSections.map { def -> CustomChipStore.toUserChipSection(def) }
        (PromptChipCatalog.sections + mappedUserSections)
            .map { sec ->
                val customSubs = subsBySec[sec.id].orEmpty().map { CustomChipStore.toUserSubgroup(it) }
                val visibleBase = sec.groups.filterNot { it.id in hiddenGroupIds }
                val combinedGroups = (visibleBase + customSubs)
                    .ifEmpty { listOf(sec.groups.first()) }
                    .map { g ->
                        val gTitle = groupTitleOverrides[g.id]
                        if (!gTitle.isNullOrBlank()) g.copy(title = gTitle) else g
                    }
                val sTitle = sectionTitleOverrides[sec.id]
                sec.copy(
                    title = if (!sTitle.isNullOrBlank()) sTitle else sec.title,
                    groups = combinedGroups
                )
            }
            .sortedBy { it.priorityOrder }
    }
    val userSectionIds = remember(userSections) { userSections.map { it.id }.toSet() }
    val allSections = remember(customOptions, orderedSections) {
        val customSection = PromptChipSection(
            id = CUSTOM_SECTION_ID,
            code = "★",
            title = "Custom",
            priorityOrder = 999,
            groups = listOf(
                PromptChipGroup(
                    id = CUSTOM_GROUP_ID,
                    title = "My Chips",
                    subtitle = "உங்கள் சொந்த prompt chips · Long-press = photo",
                    options = customOptions,
                    thumbnailAspectRatio = 0.85f,
                    multiSelect = true
                )
            )
        )
        orderedSections + customSection
    }

    var selectedCategoryId by remember { mutableStateOf(PromptChipCatalog.categories.first().id) }
    var selectedSectionId by remember { mutableStateOf(allSections.first().id) }
    var selectedGroupBySection by remember {
        mutableStateOf(allSections.associate { it.id to it.groups.first().id })
    }

    val activeCategorySections = remember(selectedCategoryId, orderedSections, allSections) {
        if (selectedCategoryId == CUSTOM_CATEGORY_ID) {
            listOf(allSections.last())
        } else {
            orderedSections
                .filter { it.categoryId == selectedCategoryId }
                .sortedWith(compareBy({ it.categoryOrder }, { it.priorityOrder }))
                .ifEmpty { listOf(allSections.first()) }
        }
    }
    val activeSection = activeCategorySections.firstOrNull { it.id == selectedSectionId }
        ?: activeCategorySections.first()
    val activeGroupId = selectedGroupBySection[activeSection.id] ?: activeSection.groups.first().id
    val activeGroup = activeSection.groups.firstOrNull { it.id == activeGroupId } ?: activeSection.groups.first()
    val isCustomSection = activeSection.id == CUSTOM_SECTION_ID
    val isUserSection = remember(activeSection.id, userSections) { userSections.any { it.id == activeSection.id } }
    val isSwatchGroup = activeGroup.options.firstOrNull()?.let { it.swatchColors != null && it.drawableRes == null } == true

    val extraInActiveGroup = if (isCustomSection) emptyList() else groupAddedOptions[activeGroup.id].orEmpty()
    val visibleOptions = remember(activeGroup, extraInActiveGroup, hiddenIds) {
        (activeGroup.options + extraInActiveGroup).filterNot { it.id in hiddenIds }
    }
    val hiddenInActiveGroup = remember(activeGroup, hiddenIds) {
        activeGroup.options.filter { it.id in hiddenIds }.map { it.id }
    }
    val userAddedIdsInActive = remember(extraInActiveGroup, customOptions, isCustomSection) {
        if (isCustomSection) customOptions.map { it.id }.toSet()
        else extraInActiveGroup.map { it.id }.toSet()
    }

    val activeBuiltInSelections = remember(currentPrompt, groupAddedOptions, orderedSections) {
        orderedSections.flatMap { sec ->
            sec.groups.flatMap { g ->
                PromptChipCatalog.findAllSelected(currentPrompt, g, groupAddedOptions[g.id].orEmpty())
                    .map { g to it }
            }
        }
    }
    val activeCustomSelections = remember(currentPrompt, customOptions) {
        customOptions.filter { PromptChipCatalog.isTagSelected(currentPrompt, it) }
    }
    val totalSelectedCount = activeBuiltInSelections.size + activeCustomSelections.size

    fun handleRemoveOrHide(opt: PromptChipOption) {
        if (PromptChipCatalog.isTagSelected(currentPrompt, opt)) {
            onPromptChange(PromptChipCatalog.toggleMultiSelect(currentPrompt, opt))
        }
        if (isCustomSection) {
            customOptions = CustomChipStore.deleteCustomOption(context, opt.id)
        } else if (opt.id in userAddedIdsInActive) {
            groupAddedOptions = CustomChipStore.deleteGroupOption(context, activeGroup.id, opt.id)
        } else {
            hiddenIds = CustomChipStore.hideOption(context, opt.id)
        }
        customThumbs = CustomChipStore.getAllCustomThumbPaths(context)
        thumbVersion++
    }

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
                                (customOptions + groupAddedOptions.values.flatten()).forEach { opt ->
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

            // Active selected pills strip
            if (totalSelectedCount > 0) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(activeBuiltInSelections, key = { "${it.first.id}_${it.second.id}" }) { (group, option) ->
                        SelectedPill(
                            option = option,
                            isBustGroup = group.id in PromptChipCatalog.bustNeutralGroupIds,
                            onRemove = {
                                onPromptChange(
                                    PromptChipCatalog.toggleInGroup(
                                        currentPrompt = currentPrompt,
                                        group = group,
                                        option = option,
                                        extraOptions = groupAddedOptions[group.id].orEmpty(),
                                        orderedSections = orderedSections,
                                        extraByGroup = groupAddedOptions
                                    )
                                )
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
                    // Level 1: Main Categories (A..F + ★ Custom)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(PromptChipCatalog.categories, key = { it.id }) { cat ->
                            val isCatSelected = selectedCategoryId == cat.id
                            val catCount = orderedSections
                                .filter { it.categoryId == cat.id }
                                .sumOf { sec ->
                                    PromptChipCatalog.countSelectedInSection(currentPrompt, sec, groupAddedOptions)
                                }
                            Surface(
                                onClick = {
                                    selectedCategoryId = cat.id
                                    val firstInCat = orderedSections
                                        .filter { it.categoryId == cat.id }
                                        .sortedWith(compareBy({ it.categoryOrder }, { it.priorityOrder }))
                                        .firstOrNull()
                                    if (firstInCat != null) selectedSectionId = firstInCat.id
                                    removeMode = false
                                },
                                shape = RoundedCornerShape(13.dp),
                                color = if (isCatSelected) DreamColors.RoyalIndigo else DreamColors.GlassSurfaceStrong,
                                border = BorderStroke(
                                    width = 1.2.dp,
                                    color = if (isCatSelected) DreamColors.RoyalIndigo else DreamColors.GlassBorder
                                ),
                                modifier = Modifier.testTag("category_tab_${cat.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "${cat.code}. ${cat.title}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCatSelected) Color.White else DreamColors.DeepInk
                                    )
                                    if (catCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(17.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isCatSelected) Color.White.copy(alpha = 0.25f)
                                                    else DreamColors.RoyalIndigo.copy(alpha = 0.16f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$catCount",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCatSelected) Color.White else DreamColors.RoyalIndigo
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item(key = CUSTOM_CATEGORY_ID) {
                            val isCatSelected = selectedCategoryId == CUSTOM_CATEGORY_ID
                            val cCount = activeCustomSelections.size
                            Surface(
                                onClick = {
                                    selectedCategoryId = CUSTOM_CATEGORY_ID
                                    selectedSectionId = CUSTOM_SECTION_ID
                                    removeMode = false
                                },
                                shape = RoundedCornerShape(13.dp),
                                color = if (isCatSelected) DreamColors.RoyalIndigo else DreamColors.GlassSurfaceStrong,
                                border = BorderStroke(
                                    width = 1.2.dp,
                                    color = if (isCatSelected) DreamColors.RoyalIndigo else DreamColors.GlassBorder
                                ),
                                modifier = Modifier.testTag("category_tab_$CUSTOM_CATEGORY_ID")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "★. Custom",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCatSelected) Color.White else DreamColors.DeepInk
                                    )
                                    if (cCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(17.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isCatSelected) Color.White.copy(alpha = 0.25f)
                                                    else DreamColors.RoyalIndigo.copy(alpha = 0.16f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$cCount",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCatSelected) Color.White else DreamColors.RoyalIndigo
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Level 2: Groups inside active Category + pinned "+ Group" button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(activeCategorySections, key = { it.id }) { section ->
                            val isSelected = section.id == activeSection.id
                            val count = if (section.id == CUSTOM_SECTION_ID) {
                                activeCustomSelections.size
                            } else {
                                PromptChipCatalog.countSelectedInSection(currentPrompt, section, groupAddedOptions)
                            }
                            val tabShape = RoundedCornerShape(11.dp)
                            Surface(
                                shape = tabShape,
                                color = if (isSelected) DreamColors.PeacockBlue else Color(0xD9FFFFFF),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) DreamColors.PeacockBlue else DreamColors.GlassBorder
                                ),
                                modifier = Modifier
                                    .clip(tabShape)
                                    .combinedClickable(
                                        onClick = {
                                            selectedSectionId = section.id
                                            removeMode = false
                                        },
                                        onLongClick = {
                                            if (section.id != CUSTOM_SECTION_ID) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                editGroupSectionId = section.id
                                            }
                                        }
                                    )
                                    .testTag("section_tab_${section.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = if (section.code.isBlank()) section.title else "${section.code}. ${section.title}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else DreamColors.DeepInk
                                    )
                                    if (count > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) Color.White.copy(alpha = 0.25f)
                                                    else DreamColors.PeacockBlue.copy(alpha = 0.16f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$count",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else DreamColors.PeacockBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Surface(
                        onClick = { showAddGroupDialog = true },
                        shape = RoundedCornerShape(11.dp),
                        color = DreamColors.PeacockBlue.copy(alpha = 0.14f),
                        border = BorderStroke(1.2.dp, DreamColors.PeacockBlue),
                        modifier = Modifier.testTag("add_new_group_tab")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add new group",
                                tint = DreamColors.PeacockBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Group",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = DreamColors.PeacockBlue
                            )
                        }
                    }
                    }

                    // Sub-category pills (+ quick "+ Sub" button)
                    if (!isCustomSection && (activeSection.groups.size > 1 || userSubgroups.any { it.sectionId == activeSection.id })) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(activeSection.groups, key = { it.id }) { group ->
                                val isGroupActive = group.id == activeGroup.id
                                val extraCnt = groupAddedOptions[group.id].orEmpty().size
                                val visibleCnt = (group.options.count { it.id !in hiddenIds }) + extraCnt
                                val hasPick = PromptChipCatalog.findAllSelected(
                                    currentPrompt, group, groupAddedOptions[group.id].orEmpty()
                                ).isNotEmpty()
                                val subShape = RoundedCornerShape(20.dp)
                                Surface(
                                    shape = subShape,
                                    color = if (isGroupActive) {
                                        DreamColors.PeacockBlue.copy(alpha = 0.18f)
                                    } else {
                                        Color(0x99FFFFFF)
                                    },
                                    border = BorderStroke(
                                        width = if (isGroupActive) 1.3.dp else 1.dp,
                                        color = if (isGroupActive) DreamColors.PeacockBlue else DreamColors.GlassBorder
                                    ),
                                    modifier = Modifier
                                        .clip(subShape)
                                        .combinedClickable(
                                            onClick = {
                                                selectedGroupBySection = selectedGroupBySection + (activeSection.id to group.id)
                                                removeMode = false
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                renameSubgroupTarget = group
                                            }
                                        )
                                        .testTag("group_tab_${group.id}")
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
                                        group.drawableRes?.let { iconRes ->
                                            Image(
                                                painter = painterResource(id = iconRes),
                                                contentDescription = group.title,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "${group.title} ($visibleCnt)",
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isGroupActive) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isGroupActive) DreamColors.DeepInk else DreamColors.MutedInk
                                        )
                                    }
                                }
                            }
                            item(key = "add_sub_chip") {
                                Surface(
                                    onClick = { addSubgroupSectionId = activeSection.id },
                                    shape = RoundedCornerShape(20.dp),
                                    color = DreamColors.RoyalIndigo.copy(alpha = 0.10f),
                                    border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.4f)),
                                    modifier = Modifier.testTag("quick_add_subgroup_tab")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Add subgroup", tint = DreamColors.RoyalIndigo, modifier = Modifier.size(13.dp))
                                        Text("Sub", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DreamColors.RoyalIndigo)
                                    }
                                }
                            }
                        }
                    }

                    // Section Note (helpful Tamil guide for sections with >1 sub-groups)
                    val sectionNote = activeSection.note
                    if (!isCustomSection && !sectionNote.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DreamColors.RoyalIndigo.copy(alpha = 0.07f),
                            border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.20f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = "Note",
                                    tint = DreamColors.RoyalIndigo,
                                    modifier = Modifier.padding(top = 1.dp).size(14.dp)
                                )
                                Text(
                                    text = sectionNote,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.5.sp,
                                    color = DreamColors.DeepInk,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Group subtitle + selection mode badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (removeMode) "Tap any tag to remove/hide it" else activeGroup.subtitle,
                            fontSize = 11.sp,
                            fontWeight = if (removeMode) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (removeMode) Color(0xFFDC2626) else DreamColors.MutedInk,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (activeGroup.multiSelect) {
                                DreamColors.PeacockBlue.copy(alpha = 0.14f)
                            } else {
                                DreamColors.RoyalIndigo.copy(alpha = 0.10f)
                            }
                        ) {
                            Text(
                                text = if (activeGroup.multiSelect) "Multi" else "Single",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeGroup.multiSelect) DreamColors.PeacockBlue else DreamColors.RoyalIndigo,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Active selections IDs for this group
                    val selectedIds = remember(currentPrompt, activeGroup.id, extraInActiveGroup, customOptions) {
                        if (isCustomSection) {
                            activeCustomSelections.map { it.id }.toSet()
                        } else {
                            PromptChipCatalog.findAllSelected(currentPrompt, activeGroup, extraInActiveGroup)
                                .map { it.id }.toSet()
                        }
                    }


                    fun handleOptionTap(opt: PromptChipOption) {
                        if (removeMode) {
                            handleRemoveOrHide(opt)
                            return
                        }
                        if (isCustomSection) {
                            onPromptChange(PromptChipCatalog.toggleMultiSelect(currentPrompt, opt))
                            return
                        }
                        if (!PromptChipCatalog.isTagSelected(currentPrompt, opt)) {
                            val conflicts = PromptChipCatalog.findCrossGroupConflicts(
                                currentPrompt = currentPrompt,
                                targetGroup = activeGroup,
                                targetOption = opt,
                                orderedSections = orderedSections,
                                extraByGroup = groupAddedOptions
                            )
                            if (conflicts.isNotEmpty()) {
                                pendingConflict = Triple(activeGroup, opt, conflicts)
                                return
                            }
                        }
                        onPromptChange(
                            PromptChipCatalog.toggleInGroup(
                                currentPrompt = currentPrompt,
                                group = activeGroup,
                                option = opt,
                                extraOptions = extraInActiveGroup,
                                orderedSections = orderedSections,
                                extraByGroup = groupAddedOptions
                            )
                        )
                    }

                    if (visibleOptions.isEmpty()) {
                        Surface(
                            onClick = { addTagTargetGroup = activeGroup.id to activeGroup.title },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xAAFFFFFF),
                            border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = DreamColors.RoyalIndigo,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = "No tags yet — tap Add New Tags or Size Tags",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DreamColors.DeepInk
                                )
                            }
                        }
                    } else if (activeGroup.isPillMode) {
                        PillTagFlowGrid(
                            options = visibleOptions,
                            selectedIds = selectedIds,
                            removeMode = removeMode,
                            customThumbs = customThumbs,
                            thumbVersion = thumbVersion,
                            onSelect = { opt -> handleOptionTap(opt) },
                            onLongPress = { opt ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                longPressedInfo = Triple(
                                    opt,
                                    activeGroup.id,
                                    isCustomSection || opt.id in userAddedIdsInActive
                                )
                            },
                            onShowInfo = { opt -> infoDialogOption = opt }
                        )
                    } else if (isSwatchGroup) {
                        val swatchItems = visibleOptions.filter { it.swatchColors != null }
                        val extraTextItems = visibleOptions.filter { it.swatchColors == null }
                        if (swatchItems.isNotEmpty()) {
                            ColorSwatchGrid(
                                options = swatchItems,
                                selectedIds = selectedIds,
                                removeMode = removeMode,
                                onSelect = { opt -> handleOptionTap(opt) }
                            )
                        }
                        if (extraTextItems.isNotEmpty()) {
                            PillTagFlowGrid(
                                options = extraTextItems,
                                selectedIds = selectedIds,
                                removeMode = removeMode,
                                customThumbs = customThumbs,
                                thumbVersion = thumbVersion,
                                onSelect = { opt -> handleOptionTap(opt) },
                                onLongPress = { opt ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    longPressedInfo = Triple(
                                        opt,
                                        activeGroup.id,
                                        isCustomSection || opt.id in userAddedIdsInActive
                                    )
                                },
                                onShowInfo = { opt -> infoDialogOption = opt }
                            )
                        }
                    } else {
                        PhotoThumbnailGrid(
                            options = visibleOptions,
                            columns = activeGroup.columns,
                            aspectRatio = activeGroup.thumbnailAspectRatio,
                            fitFullImage = activeGroup.fitFullImage,
                            centerImage = activeGroup.centerImage,
                            selectedIds = selectedIds,
                            removeMode = removeMode,
                            customThumbs = customThumbs,
                            thumbVersion = thumbVersion,
                            onSelect = { opt -> handleOptionTap(opt) },
                            onLongPress = { opt ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                longPressedInfo = Triple(
                                    opt,
                                    activeGroup.id,
                                    isCustomSection || opt.id in userAddedIdsInActive
                                )
                            }
                        )
                    }

                    val activeUserDef = remember(activeSection.id, userSections) {
                        userSections.firstOrNull { it.id == activeSection.id }
                    }
                    // Universal Bottom Action Row: "+ Add New Tags" · "Remove Tags" · "Size Tags" · "Priority" · "Delete"
                    GroupTagActionRow(
                        removeMode = removeMode,
                        hiddenCount = hiddenInActiveGroup.size,
                        canDeleteGroup = isUserSection,
                        canEditGroup = !isCustomSection,
                        showSizePresetButton = isUserSection || visibleOptions.isEmpty(),
                        priorityLabel = activeUserDef?.let { CustomChipStore.tierLabelFor(it.priorityOrder) },
                        onAddTag = { addTagTargetGroup = activeGroup.id to activeGroup.title },
                        onEditGroup = { editGroupSectionId = activeSection.id },
                        onAddSubgroup = { addSubgroupSectionId = activeSection.id },
                        onFillSizeTags = {
                            val topicHint = if (activeSection.title.equals(activeGroup.title, ignoreCase = true)) {
                                activeSection.title
                            } else {
                                "${activeSection.title} ${activeGroup.title}"
                            }
                            groupAddedOptions = CustomChipStore.addSizePresetToGroup(
                                context = context,
                                groupId = activeGroup.id,
                                groupTitle = topicHint,
                                replaceOldAuto = true
                            )
                        },
                        onEditPriority = {
                            if (activeUserDef != null) priorityEditTarget = activeUserDef
                        },
                        onToggleRemove = { removeMode = !removeMode },
                        onRestoreHidden = {
                            hiddenIds = CustomChipStore.restoreOptions(context, hiddenInActiveGroup)
                        },
                        onDeleteGroup = { deleteGroupTarget = activeSection }
                    )
                }
            }
        }
    }

    // (i) Info Tooltip Dialog
    infoDialogOption?.let { opt ->
        AlertDialog(
            onDismissRequest = { infoDialogOption = null },
            title = {
                Text(
                    text = buildOptionTitleWithSubLabel(opt.label, opt.subLabel, opt.subLabelColor),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!opt.info.isNullOrBlank()) {
                        Text(opt.info, fontSize = 13.5.sp, color = DreamColors.DeepInk)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DreamColors.RoyalIndigo.copy(alpha = 0.08f)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                append("Prompt tag: \"")
                                append(buildHighlightedPrompt(opt.promptTag, bustColor = DreamColors.BustGreen))
                                append("\"")
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = DreamColors.RoyalIndigo,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { infoDialogOption = null }) { Text("OK") }
            }
        )
    }

    // Long-Press Thumbnail Action Dialog
    longPressedInfo?.let { (option, groupId, isUserCreated) ->
        val safeKey = CustomChipStore.safeKey(option.id)
        val hasCustomThumb = customThumbs.containsKey(safeKey)
        AlertDialog(
            onDismissRequest = { longPressedInfo = null },
            title = {
                Text(
                    text = buildOptionTitleWithSubLabel(option.label, option.subLabel, option.subLabelColor),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!option.info.isNullOrBlank()) {
                        Text(
                            text = option.info,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = DreamColors.DeepInk
                        )
                    }
                    Text(
                        text = buildAnnotatedString {
                            append("Tag: \"")
                            append(buildHighlightedPrompt(option.promptTag, bustColor = DreamColors.BustGreen))
                            append("\"")
                        },
                        fontSize = 12.sp,
                        lineHeight = 16.5.sp,
                        color = DreamColors.MutedInk
                    )
                    Button(
                        onClick = {
                            val id = option.id
                            longPressedInfo = null
                            pendingPickOptionId = id
                            thumbPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (hasCustomThumb || option.drawableRes != null) "Change Thumbnail Photo" else "Pick Thumbnail Photo")
                    }
                    if (hasCustomThumb) {
                        OutlinedButton(
                            onClick = {
                                CustomChipStore.removeCustomThumb(context, option.id)
                                customThumbs = CustomChipStore.getAllCustomThumbPaths(context)
                                thumbVersion++
                                longPressedInfo = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (option.drawableRes != null) "Reset to Default Photo" else "Remove Photo")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            if (PromptChipCatalog.isTagSelected(currentPrompt, option)) {
                                onPromptChange(PromptChipCatalog.toggleMultiSelect(currentPrompt, option))
                            }
                            if (groupId == CUSTOM_GROUP_ID) {
                                customOptions = CustomChipStore.deleteCustomOption(context, option.id)
                            } else if (isUserCreated) {
                                groupAddedOptions = CustomChipStore.deleteGroupOption(context, groupId, option.id)
                            } else {
                                hiddenIds = CustomChipStore.hideOption(context, option.id)
                            }
                            customThumbs = CustomChipStore.getAllCustomThumbPaths(context)
                            thumbVersion++
                            longPressedInfo = null
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isUserCreated) "Delete Tag" else "Hide Tag")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { longPressedInfo = null }) { Text("Close") }
            }
        )
    }

    // Add New Tag Dialog (works for ANY group!)
    addTagTargetGroup?.let { (groupId, groupTitle) ->
        var newLabel by remember { mutableStateOf("") }
        var newTag by remember { mutableStateOf("") }
        var newInfo by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { addTagTargetGroup = null },
            title = { Text("Add Tag to $groupTitle", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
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
                    OutlinedTextField(
                        value = newInfo,
                        onValueChange = { newInfo = it },
                        label = { Text("Short Description (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!activeGroup.isPillMode && !isSwatchGroup) {
                        Text(
                            text = "Tip: சேர்த்த பிறகு அந்த card-ஐ long-press செய்து photo வைக்கலாம்.",
                            fontSize = 11.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = newLabel.trim().isNotEmpty(),
                    onClick = {
                        if (groupId == CUSTOM_GROUP_ID) {
                            customOptions = CustomChipStore.addCustomOption(context, newLabel, newTag, newInfo)
                        } else {
                            groupAddedOptions = CustomChipStore.addGroupOption(context, groupId, newLabel, newTag, newInfo)
                        }
                        addTagTargetGroup = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { addTagTargetGroup = null }) { Text("Cancel") }
            }
        )
    }

    // Create New Top-Level Group / Section Dialog
    if (showAddGroupDialog) {
        val initialCat = if (selectedCategoryId == CUSTOM_CATEGORY_ID) "cat_e" else selectedCategoryId
        val initialPrio = PromptChipCatalog.categories.firstOrNull { it.id == initialCat }?.defaultPriorityOrder ?: 215
        var groupName by remember { mutableStateOf("") }
        var pillStyle by remember { mutableStateOf(false) }
        var allowMulti by remember { mutableStateOf(false) }
        var selectedCategory by remember { mutableStateOf(initialCat) }
        var selectedPriority by remember { mutableIntStateOf(initialPrio) }
        var autoAddSizeTags by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showAddGroupDialog = false },
            title = { Text("Create New Group", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Group Name (e.g. Footwear, Saree Color)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Card Style", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.DeepInk)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = { pillStyle = false },
                                shape = RoundedCornerShape(10.dp),
                                color = if (!pillStyle) DreamColors.RoyalIndigo else Color(0xFFF1F5F9),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "Photo Cards",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (!pillStyle) Color.White else DreamColors.DeepInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                            Surface(
                                onClick = { pillStyle = true },
                                shape = RoundedCornerShape(10.dp),
                                color = if (pillStyle) DreamColors.RoyalIndigo else Color(0xFFF1F5F9),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "Text Pills",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (pillStyle) Color.White else DreamColors.DeepInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Selection Mode", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.DeepInk)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = { allowMulti = false },
                                shape = RoundedCornerShape(10.dp),
                                color = if (!allowMulti) DreamColors.PeacockBlue else Color(0xFFF1F5F9),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "Single Select",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (!allowMulti) Color.White else DreamColors.DeepInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                            Surface(
                                onClick = { allowMulti = true },
                                shape = RoundedCornerShape(10.dp),
                                color = if (allowMulti) DreamColors.PeacockBlue else Color(0xFFF1F5F9),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "Multi Select",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (allowMulti) Color.White else DreamColors.DeepInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Category (A முதல் F — எதில் சேர்க்க வேண்டும்?)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DreamColors.DeepInk
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PromptChipCatalog.categories.forEach { cat ->
                                val picked = selectedCategory == cat.id
                                Surface(
                                    onClick = {
                                        selectedCategory = cat.id
                                        selectedPriority = cat.defaultPriorityOrder
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (picked) DreamColors.PeacockBlue else Color(0xFFF1F5F9),
                                    border = BorderStroke(
                                        1.dp,
                                        if (picked) DreamColors.PeacockBlue else Color(0xFFCBD5E1)
                                    )
                                ) {
                                    Text(
                                        text = "${cat.code}. ${cat.title}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (picked) Color.White else DreamColors.DeepInk,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Smart Prompt Priority Tier",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DreamColors.DeepInk
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CustomChipStore.PRIORITY_TIERS.forEach { tier ->
                                val picked = selectedPriority == tier.priorityOrder
                                Surface(
                                    onClick = { selectedPriority = tier.priorityOrder },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (picked) DreamColors.RoyalIndigo else Color(0xFFF1F5F9),
                                    border = BorderStroke(
                                        1.dp,
                                        if (picked) DreamColors.RoyalIndigo else Color(0xFFCBD5E1)
                                    )
                                ) {
                                    Text(
                                        text = tier.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (picked) Color.White else DreamColors.DeepInk,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        onClick = { autoAddSizeTags = !autoAddSizeTags },
                        shape = RoundedCornerShape(10.dp),
                        color = if (autoAddSizeTags) DreamColors.PeacockBlue.copy(alpha = 0.14f) else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            1.dp,
                            if (autoAddSizeTags) DreamColors.PeacockBlue else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = if (autoAddSizeTags) DreamColors.PeacockBlue else DreamColors.MutedInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Auto-add Size / பருமன் Tags (6: XS → Extra Full)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DreamColors.DeepInk,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (autoAddSizeTags) "ON" else "OFF",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (autoAddSizeTags) DreamColors.PeacockBlue else DreamColors.MutedInk
                            )
                        }
                    }
                    Text(
                        text = "உருவாக்கியதும் உள்ளே Add New Tags அழுத்தி tags & long-press செய்து photos சேர்க்கலாம்.",
                        fontSize = 11.sp,
                        color = DreamColors.MutedInk
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = groupName.trim().isNotEmpty(),
                    onClick = {
                        val (created, list) = CustomChipStore.addUserSection(
                            context = context,
                            title = groupName,
                            isPillMode = pillStyle,
                            multiSelect = allowMulti,
                            priorityOrder = selectedPriority,
                            categoryId = selectedCategory
                        )
                        if (autoAddSizeTags) {
                            groupAddedOptions = CustomChipStore.addSizePresetToGroup(
                                context = context,
                                groupId = "ugrp_${created.id}",
                                groupTitle = created.title
                            )
                        }
                        userSections = list
                        selectedCategoryId = selectedCategory
                        selectedSectionId = created.id
                        removeMode = false
                        showAddGroupDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo)
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGroupDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Edit Priority Tier Dialog for User-Created Groups
    priorityEditTarget?.let { targetSec ->
        var chosenCategory by remember(targetSec.id) { mutableStateOf(targetSec.categoryId) }
        var chosenPriority by remember(targetSec.id) { mutableIntStateOf(targetSec.priorityOrder) }
        AlertDialog(
            onDismissRequest = { priorityEditTarget = null },
            title = { Text("Category & Order: ${targetSec.title}", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Category (A முதல் F):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DreamColors.DeepInk
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PromptChipCatalog.categories.forEach { cat ->
                            val picked = chosenCategory == cat.id
                            Surface(
                                onClick = { chosenCategory = cat.id },
                                shape = RoundedCornerShape(10.dp),
                                color = if (picked) DreamColors.PeacockBlue else Color(0xFFF1F5F9),
                                border = BorderStroke(
                                    1.dp,
                                    if (picked) DreamColors.PeacockBlue else Color(0xFFCBD5E1)
                                )
                            ) {
                                Text(
                                    text = "${cat.code}. ${cat.title}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (picked) Color.White else DreamColors.DeepInk,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    Text(
                        "Prompt & Tab வரிசையில் இந்த group எங்கே வர வேண்டும் என்பதைத் தேர்வு செய்யவும்:",
                        fontSize = 12.sp,
                        color = DreamColors.MutedInk
                    )
                    CustomChipStore.PRIORITY_TIERS.forEach { tier ->
                        val picked = chosenPriority == tier.priorityOrder
                        Surface(
                            onClick = { chosenPriority = tier.priorityOrder },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) DreamColors.RoyalIndigo.copy(alpha = 0.14f) else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                1.2.dp,
                                if (picked) DreamColors.RoyalIndigo else Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(tier.label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DreamColors.DeepInk)
                                    Text(tier.hint, fontSize = 11.sp, color = DreamColors.MutedInk)
                                }
                                if (picked) {
                                    Icon(Icons.Filled.Check, contentDescription = "Selected", tint = DreamColors.RoyalIndigo, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        CustomChipStore.updateUserSectionCategory(context, targetSec.id, chosenCategory)
                        val updated = CustomChipStore.updateUserSectionPriority(context, targetSec.id, chosenPriority)
                        userSections = updated
                        selectedCategoryId = chosenCategory
                        val newOrdered = (PromptChipCatalog.sections + updated.map { CustomChipStore.toUserChipSection(it) })
                            .sortedBy { it.priorityOrder }
                        val reordered = PromptChipCatalog.reorderPromptByPriority(currentPrompt, newOrdered, groupAddedOptions)
                        if (reordered != currentPrompt) onPromptChange(reordered)
                        priorityEditTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo)
                ) {
                    Text("Save Order")
                }
            },
            dismissButton = {
                TextButton(onClick = { priorityEditTarget = null }) { Text("Cancel") }
            }
        )
    }

    // Confirm Delete Custom Group Dialog
    deleteGroupTarget?.let { sec ->
        AlertDialog(
            onDismissRequest = { deleteGroupTarget = null },
            title = { Text("Delete '${sec.title}'?", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Text("இந்த group மற்றும் அதனுள் சேர்த்த tags/photos அனைத்தும் நீக்கப்படும்.", fontSize = 13.sp)
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    onClick = {
                        val grpId = "ugrp_${sec.id}"
                        var cleaned = currentPrompt
                        groupAddedOptions[grpId].orEmpty().forEach { opt ->
                            if (PromptChipCatalog.isTagSelected(cleaned, opt)) {
                                cleaned = PromptChipCatalog.toggleMultiSelect(cleaned, opt)
                            }
                        }
                        if (cleaned != currentPrompt) onPromptChange(cleaned)
                        val (newSecs, newMap) = CustomChipStore.deleteUserSection(context, sec.id)
                        userSections = newSecs
                        groupAddedOptions = newMap
                        customThumbs = CustomChipStore.getAllCustomThumbPaths(context)
                        thumbVersion++
                        selectedSectionId = PromptChipCatalog.sections.first().id
                        removeMode = false
                        deleteGroupTarget = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteGroupTarget = null }) { Text("Cancel") }
            }
        )
    }

    // Group Editor Dialog (Group Name Change + Subgroups Add / Rename / Remove / Restore)
    editGroupSectionId?.let { targetSecId ->
        val currentSec = orderedSections.firstOrNull { it.id == targetSecId }
        if (currentSec == null) {
            editGroupSectionId = null
        } else {
            val baseBuiltInSec = PromptChipCatalog.sections.firstOrNull { it.id == targetSecId }
            val hiddenBuiltInSubs = remember(targetSecId, hiddenGroupIds) {
                baseBuiltInSec?.groups?.filter { it.id in hiddenGroupIds }.orEmpty()
            }
            var editedTitle by remember(targetSecId, currentSec.title) { mutableStateOf(currentSec.title) }
            AlertDialog(
                onDismissRequest = { editGroupSectionId = null },
                title = { Text("Edit Group: ${currentSec.title}", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        // 1. Group Name Change
                        Text("Group Name", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.DeepInk)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = editedTitle,
                                onValueChange = { editedTitle = it },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                enabled = editedTitle.trim().isNotEmpty() && editedTitle.trim() != currentSec.title,
                                onClick = {
                                    val (uSecs, sOverrides) = CustomChipStore.renameSection(context, targetSecId, editedTitle)
                                    userSections = uSecs
                                    sectionTitleOverrides = sOverrides
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo)
                            ) {
                                Text("Save", fontSize = 12.sp)
                            }
                        }

                        // 2. Subgroups List (Rename / Remove / Add)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Subgroups (${currentSec.groups.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DreamColors.DeepInk
                            )
                            Surface(
                                onClick = { addSubgroupSectionId = targetSecId },
                                shape = RoundedCornerShape(10.dp),
                                color = DreamColors.PeacockBlue.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, DreamColors.PeacockBlue)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, tint = DreamColors.PeacockBlue, modifier = Modifier.size(14.dp))
                                    Text("Add Subgroup", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = DreamColors.PeacockBlue)
                                }
                            }
                        }

                        currentSec.groups.forEach { grp ->
                            val isCustomSub = userSubgroups.any { it.id == grp.id }
                            val canRemoveThis = currentSec.groups.size > 1
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(grp.title, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.DeepInk)
                                        Text(
                                            if (isCustomSub) "Custom subgroup" else "Built-in subgroup",
                                            fontSize = 10.sp,
                                            color = DreamColors.MutedInk
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            onClick = { renameSubgroupTarget = grp },
                                            shape = RoundedCornerShape(8.dp),
                                            color = DreamColors.RoyalIndigo.copy(alpha = 0.10f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "Rename subgroup",
                                                tint = DreamColors.RoyalIndigo,
                                                modifier = Modifier.padding(6.dp).size(16.dp)
                                            )
                                        }
                                        if (canRemoveThis) {
                                            Surface(
                                                onClick = {
                                                    var cleaned = currentPrompt
                                                    (grp.options + groupAddedOptions[grp.id].orEmpty()).forEach { opt ->
                                                        if (PromptChipCatalog.isTagSelected(cleaned, opt)) {
                                                            cleaned = PromptChipCatalog.toggleMultiSelect(cleaned, opt)
                                                        }
                                                    }
                                                    if (cleaned != currentPrompt) onPromptChange(cleaned)

                                                    if (isCustomSub) {
                                                        val (newSubs, newMap) = CustomChipStore.deleteUserSubgroup(context, grp.id)
                                                        userSubgroups = newSubs
                                                        groupAddedOptions = newMap
                                                        customThumbs = CustomChipStore.getAllCustomThumbPaths(context)
                                                        thumbVersion++
                                                    } else {
                                                        hiddenGroupIds = CustomChipStore.hideGroup(context, grp.id)
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0x1ADC2626)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = "Remove subgroup",
                                                    tint = Color(0xFFDC2626),
                                                    modifier = Modifier.padding(6.dp).size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (hiddenBuiltInSubs.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    hiddenGroupIds = CustomChipStore.restoreGroups(
                                        context,
                                        hiddenBuiltInSubs.map { it.id }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restore Hidden Subgroups (${hiddenBuiltInSubs.size})", fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { editGroupSectionId = null }) { Text("Done") }
                }
            )
        }
    }

    // Cross-Subgroup Conflict Confirmation Pop-up
    pendingConflict?.let { (targetGroup, targetOpt, conflicts) ->
        val conflictLabels = conflicts.joinToString(", ") { "'${it.option.label.replace("\n", " ")}'" }
        AlertDialog(
            onDismissRequest = { pendingConflict = null },
            title = { Text("முரண்படும் தேர்வு", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "ஏற்கனவே தேர்வில் உள்ள $conflictLabels உடன் '${targetOpt.label.replace("\n", " ")}' முரண்படலாம்.\n\nபழைய தேர்வை நீக்கிவிட்டு இதைப் போடட்டுமா?",
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPromptChange(
                            PromptChipCatalog.replaceConflictsAndSelect(
                                currentPrompt = currentPrompt,
                                group = targetGroup,
                                option = targetOpt,
                                conflictsToRemove = conflicts.map { it.option },
                                extraOptions = groupAddedOptions[targetGroup.id].orEmpty(),
                                orderedSections = orderedSections,
                                extraByGroup = groupAddedOptions
                            )
                        )
                        pendingConflict = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo)
                ) {
                    Text("ஆம், நீக்கிவிடு")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { pendingConflict = null }) {
                        Text("ரத்து")
                    }
                    OutlinedButton(
                        onClick = {
                            onPromptChange(
                                PromptChipCatalog.toggleInGroup(
                                    currentPrompt = currentPrompt,
                                    group = targetGroup,
                                    option = targetOpt,
                                    extraOptions = groupAddedOptions[targetGroup.id].orEmpty(),
                                    orderedSections = orderedSections,
                                    extraByGroup = groupAddedOptions
                                )
                            )
                            pendingConflict = null
                        }
                    ) {
                        Text("இரண்டையும் வை")
                    }
                }
            }
        )
    }

    // Add Subgroup Dialog
    addSubgroupSectionId?.let { targetSecId ->
        val parentTitle = orderedSections.firstOrNull { it.id == targetSecId }?.title ?: "Group"
        var subTitle by remember { mutableStateOf("") }
        var pillStyle by remember { mutableStateOf(false) }
        var allowMulti by remember { mutableStateOf(false) }
        var autoFillSizes by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { addSubgroupSectionId = null },
            title = { Text("Add Subgroup to $parentTitle", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = subTitle,
                        onValueChange = { subTitle = it },
                        label = { Text("Subgroup Name (e.g. Shape, Size, Pose)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { pillStyle = false },
                            shape = RoundedCornerShape(10.dp),
                            color = if (!pillStyle) DreamColors.RoyalIndigo else Color(0xFFF1F5F9),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Photo Cards",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (!pillStyle) Color.White else DreamColors.DeepInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        Surface(
                            onClick = { pillStyle = true },
                            shape = RoundedCornerShape(10.dp),
                            color = if (pillStyle) DreamColors.RoyalIndigo else Color(0xFFF1F5F9),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Text Pills",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (pillStyle) Color.White else DreamColors.DeepInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { allowMulti = false },
                            shape = RoundedCornerShape(10.dp),
                            color = if (!allowMulti) DreamColors.PeacockBlue else Color(0xFFF1F5F9),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Single Select",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (!allowMulti) Color.White else DreamColors.DeepInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        Surface(
                            onClick = { allowMulti = true },
                            shape = RoundedCornerShape(10.dp),
                            color = if (allowMulti) DreamColors.PeacockBlue else Color(0xFFF1F5F9),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Multi Select",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (allowMulti) Color.White else DreamColors.DeepInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = { autoFillSizes = !autoFillSizes },
                        shape = RoundedCornerShape(10.dp),
                        color = if (autoFillSizes) DreamColors.PeacockBlue.copy(alpha = 0.14f) else Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, if (autoFillSizes) DreamColors.PeacockBlue else Color(0xFFCBD5E1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Auto-add Shape & Size Tags", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.DeepInk)
                            Text(if (autoFillSizes) "ON" else "OFF", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (autoFillSizes) DreamColors.PeacockBlue else DreamColors.MutedInk)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = subTitle.trim().isNotEmpty(),
                    onClick = {
                        val (createdSub, list) = CustomChipStore.addUserSubgroup(
                            context = context,
                            sectionId = targetSecId,
                            title = subTitle,
                            isPillMode = pillStyle,
                            multiSelect = allowMulti
                        )
                        if (autoFillSizes) {
                            groupAddedOptions = CustomChipStore.addSizePresetToGroup(
                                context = context,
                                groupId = createdSub.id,
                                groupTitle = "$parentTitle ${createdSub.title}",
                                replaceOldAuto = true
                            )
                        }
                        userSubgroups = list
                        selectedSectionId = targetSecId
                        selectedGroupBySection = selectedGroupBySection + (targetSecId to createdSub.id)
                        addSubgroupSectionId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo)
                ) {
                    Text("Add Subgroup")
                }
            },
            dismissButton = {
                TextButton(onClick = { addSubgroupSectionId = null }) { Text("Cancel") }
            }
        )
    }

    // Rename Subgroup Dialog
    renameSubgroupTarget?.let { targetGrp ->
        var newSubName by remember(targetGrp.id) { mutableStateOf(targetGrp.title) }
        AlertDialog(
            onDismissRequest = { renameSubgroupTarget = null },
            title = { Text("Rename Subgroup", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                OutlinedTextField(
                    value = newSubName,
                    onValueChange = { newSubName = it },
                    label = { Text("New Subgroup Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = newSubName.trim().isNotEmpty(),
                    onClick = {
                        val (uSecs, uSubs, gOverrides) = CustomChipStore.renameGroup(context, targetGrp.id, newSubName)
                        userSections = uSecs
                        userSubgroups = uSubs
                        groupTitleOverrides = gOverrides
                        renameSubgroupTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameSubgroupTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroupTagActionRow(
    removeMode: Boolean,
    hiddenCount: Int,
    canDeleteGroup: Boolean,
    canEditGroup: Boolean,
    showSizePresetButton: Boolean,
    priorityLabel: String?,
    onAddTag: () -> Unit,
    onEditGroup: () -> Unit,
    onAddSubgroup: () -> Unit,
    onFillSizeTags: () -> Unit,
    onEditPriority: () -> Unit,
    onToggleRemove: () -> Unit,
    onRestoreHidden: () -> Unit,
    onDeleteGroup: () -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp)
    ) {
        Surface(
            onClick = onAddTag,
            shape = RoundedCornerShape(20.dp),
            color = DreamColors.RoyalIndigo.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.40f)),
            modifier = Modifier.testTag("add_new_tags_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = DreamColors.RoyalIndigo, modifier = Modifier.size(14.dp))
                Text("Add New Tags", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.RoyalIndigo)
            }
        }

        if (canEditGroup) {
            Surface(
                onClick = onEditGroup,
                shape = RoundedCornerShape(20.dp),
                color = DreamColors.RoyalIndigo.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.40f)),
                modifier = Modifier.testTag("edit_group_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, tint = DreamColors.RoyalIndigo, modifier = Modifier.size(14.dp))
                    Text("Edit Group", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.RoyalIndigo)
                }
            }

            Surface(
                onClick = onAddSubgroup,
                shape = RoundedCornerShape(20.dp),
                color = DreamColors.PeacockBlue.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, DreamColors.PeacockBlue.copy(alpha = 0.40f)),
                modifier = Modifier.testTag("add_subgroup_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = DreamColors.PeacockBlue, modifier = Modifier.size(14.dp))
                    Text("Subgroup", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.PeacockBlue)
                }
            }
        }

        if (showSizePresetButton) {
            Surface(
                onClick = onFillSizeTags,
                shape = RoundedCornerShape(20.dp),
                color = DreamColors.PeacockBlue.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, DreamColors.PeacockBlue.copy(alpha = 0.50f)),
                modifier = Modifier.testTag("fill_size_tags_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = DreamColors.PeacockBlue, modifier = Modifier.size(14.dp))
                    Text("Shape & Size Tags", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.PeacockBlue)
                }
            }
        }

        if (priorityLabel != null) {
            Surface(
                onClick = onEditPriority,
                shape = RoundedCornerShape(20.dp),
                color = DreamColors.RoyalGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, DreamColors.RoyalGold.copy(alpha = 0.50f)),
                modifier = Modifier.testTag("edit_group_priority_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = null, tint = DreamColors.DeepInk, modifier = Modifier.size(14.dp))
                    Text("Order: $priorityLabel", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.DeepInk)
                }
            }
        }

        Surface(
            onClick = onToggleRemove,
            shape = RoundedCornerShape(20.dp),
            color = if (removeMode) Color(0xFFDC2626) else Color(0xCCFFFFFF),
            border = BorderStroke(1.dp, if (removeMode) Color(0xFFDC2626) else DreamColors.GlassBorder),
            modifier = Modifier.testTag("remove_tags_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (removeMode) Icons.Filled.Check else Icons.Filled.RemoveCircleOutline,
                    contentDescription = null,
                    tint = if (removeMode) Color.White else DreamColors.MutedInk,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (removeMode) "Done Removing" else "Remove Tags",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (removeMode) Color.White else DreamColors.MutedInk
                )
            }
        }

        if (hiddenCount > 0) {
            Surface(
                onClick = onRestoreHidden,
                shape = RoundedCornerShape(20.dp),
                color = DreamColors.PeacockBlue.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, DreamColors.PeacockBlue.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = DreamColors.PeacockBlue, modifier = Modifier.size(14.dp))
                    Text("Restore ($hiddenCount)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DreamColors.PeacockBlue)
                }
            }
        }

        if (canDeleteGroup) {
            Surface(
                onClick = onDeleteGroup,
                shape = RoundedCornerShape(20.dp),
                color = Color(0x1ADC2626),
                border = BorderStroke(1.dp, Color(0x66DC2626)),
                modifier = Modifier.testTag("delete_group_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(14.dp))
                    Text("Delete Group", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFDC2626))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun PillTagFlowGrid(
    options: List<PromptChipOption>,
    selectedIds: Set<String>,
    removeMode: Boolean,
    customThumbs: Map<String, String> = emptyMap(),
    thumbVersion: Int = 0,
    onSelect: (PromptChipOption) -> Unit,
    onLongPress: (PromptChipOption) -> Unit = {},
    onShowInfo: (PromptChipOption) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        options.forEach { option ->
            val isSelected = option.id in selectedIds
            val borderColor = when {
                removeMode -> Color(0xFFEF4444)
                isSelected -> DreamColors.RoyalIndigo
                else -> Color(0x999BC4D4)
            }
            val bgColor = when {
                removeMode -> Color(0x1FEF4444)
                isSelected -> DreamColors.RoyalIndigo
                else -> Color(0xEBFFFFFF)
            }
            val textColor = when {
                removeMode -> Color(0xFFB91C1C)
                isSelected -> Color.White
                else -> DreamColors.DeepInk
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = bgColor,
                border = BorderStroke(if (isSelected || removeMode) 1.5.dp else 1.dp, borderColor),
                modifier = Modifier.testTag("chip_option_${option.id}")
            ) {
                val safeKey = CustomChipStore.safeKey(option.id)
                val pillCustomThumb = customThumbs[safeKey]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.combinedClickable(
                        onClick = { onSelect(option) },
                        onLongClick = { onLongPress(option) }
                    )
                ) {
                    if (pillCustomThumb != null) {
                        val context = LocalContext.current
                        val req = remember(pillCustomThumb, thumbVersion) {
                            ImageRequest.Builder(context)
                                .data(File(pillCustomThumb))
                                .memoryCacheKey("${pillCustomThumb}_$thumbVersion")
                                .diskCacheKey("${pillCustomThumb}_$thumbVersion")
                                .build()
                        }
                        AsyncImage(
                            model = req,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .padding(start = 7.dp)
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    } else {
                        option.drawableRes?.let { iconRes ->
                            Image(
                                painter = painterResource(id = iconRes),
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(start = 7.dp)
                                    .size(17.dp)
                            )
                        }
                    }
                    Text(
                        text = buildOptionTitleWithSubLabel(
                            label = option.label,
                            subLabel = option.subLabel,
                            subLabelColor = option.subLabelColor,
                            baseColor = textColor
                        ),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor,
                        modifier = Modifier.padding(
                            start = 12.dp,
                            end = if (removeMode || option.info != null) 6.dp else 12.dp,
                            top = 7.dp,
                            bottom = 7.dp
                        )
                    )
                    if (removeMode) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Remove ${option.label}",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier
                                .padding(end = 9.dp)
                                .size(15.dp)
                        )
                    } else if (option.info != null) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(14.dp)
                                .background(textColor.copy(alpha = 0.25f))
                        )
                        Box(
                            modifier = Modifier
                                .clickable { onShowInfo(option) }
                                .padding(horizontal = 7.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "Info about ${option.label}",
                                tint = textColor.copy(alpha = 0.78f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedPill(
    option: PromptChipOption,
    onRemove: () -> Unit,
    isBustGroup: Boolean = false
) {
    val accent = if (isBustGroup) DreamColors.BustGreen else DreamColors.RoyalIndigo
    val bg = if (isBustGroup) DreamColors.BustGreenSoft else DreamColors.RoyalIndigo.copy(alpha = 0.12f)
    Surface(
        onClick = onRemove,
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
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
                text = buildOptionTitleWithSubLabel(
                    label = option.label,
                    subLabel = option.subLabel,
                    subLabelColor = option.subLabelColor,
                    baseColor = accent
                ),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove ${option.label}",
                tint = accent,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
private fun PhotoThumbnailGrid(
    options: List<PromptChipOption>,
    columns: Int,
    aspectRatio: Float,
    fitFullImage: Boolean,
    centerImage: Boolean,
    selectedIds: Set<String>,
    removeMode: Boolean,
    customThumbs: Map<String, String>,
    thumbVersion: Int,
    onSelect: (PromptChipOption) -> Unit,
    onLongPress: (PromptChipOption) -> Unit
) {
    val safeCols = columns.coerceIn(2, 4)
    val rows = remember(options, safeCols) { options.chunked(safeCols) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { option ->
                    val safeKey = CustomChipStore.safeKey(option.id)
                    ThumbnailOptionCard(
                        option = option,
                        isSelected = option.id in selectedIds,
                        removeMode = removeMode,
                        aspectRatio = aspectRatio,
                        fitFullImage = fitFullImage,
                        centerImage = centerImage,
                        customThumbPath = customThumbs[safeKey],
                        thumbVersion = thumbVersion,
                        onClick = { onSelect(option) },
                        onLongClick = { onLongPress(option) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(safeCols - rowItems.size) {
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
    removeMode: Boolean,
    aspectRatio: Float,
    fitFullImage: Boolean,
    centerImage: Boolean,
    customThumbPath: String?,
    thumbVersion: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)
    val contentScale = if (fitFullImage) ContentScale.Fit else ContentScale.Crop
    val alignment = when {
        centerImage -> Alignment.Center
        fitFullImage -> Alignment.BottomCenter
        else -> Alignment.TopCenter
    }

    Surface(
        shape = shape,
        color = if (isSelected) DreamColors.RoyalIndigo.copy(alpha = 0.14f) else Color(0xEBFFFFFF),
        border = BorderStroke(
            width = if (isSelected || removeMode) 2.2.dp else 1.dp,
            color = when {
                removeMode -> Color(0xFFEF4444)
                isSelected -> DreamColors.RoyalIndigo
                else -> Color(0x889BC4D4)
            }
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
                        contentDescription = listOfNotNull(option.label.replace("\n", " "), option.subLabel).joinToString(" "),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (option.drawableRes != null) {
                    Image(
                        painter = painterResource(id = option.drawableRes),
                        contentDescription = listOfNotNull(option.label.replace("\n", " "), option.subLabel).joinToString(" "),
                        contentScale = contentScale,
                        alignment = alignment,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = "Hold to add photo",
                            tint = DreamColors.RoyalIndigo.copy(alpha = 0.65f),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Hold to add\nphoto",
                            fontSize = 8.5.sp,
                            lineHeight = 10.sp,
                            color = DreamColors.MutedInk,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                option.swatchColors?.firstOrNull()?.let { hex ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(5.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }

                if (removeMode) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626))
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(13.dp))
                    }
                } else if (isSelected) {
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
                        Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(13.dp))
                    }
                }
            }

            val subLabelText = option.subLabel?.takeIf { it.isNotBlank() }
            val activeBg = isSelected && !removeMode
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (subLabelText != null) 40.dp else 34.dp)
                    .background(if (activeBg) DreamColors.RoyalIndigo else Color(0xF5FFFFFF))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                if (subLabelText != null) {
                    val subColor = option.subLabelColor?.let(::Color)
                        ?: if (activeBg) Color.White else DreamColors.DeepInk
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.5.dp)
                    ) {
                        Text(
                            text = option.label,
                            fontSize = 11.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeBg) Color.White else DreamColors.DeepInk,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (activeBg && option.subLabelColor != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White)
                                    .padding(horizontal = 6.dp, vertical = 0.5.dp)
                            ) {
                                Text(
                                    text = subLabelText,
                                    fontSize = 9.5.sp,
                                    lineHeight = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = subColor,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = subLabelText,
                                fontSize = 9.5.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = subColor,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Text(
                        text = option.label,
                        fontSize = 10.sp,
                        lineHeight = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (activeBg) Color.White else DreamColors.DeepInk,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchGrid(
    options: List<PromptChipOption>,
    selectedIds: Set<String>,
    removeMode: Boolean,
    onSelect: (PromptChipOption) -> Unit
) {
    val rows = remember(options) { options.chunked(4) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { option ->
                    ColorSwatchCard(
                        option = option,
                        isSelected = option.id in selectedIds,
                        removeMode = removeMode,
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
    removeMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = (option.swatchColors ?: listOf(0xFF1A1A1A, 0xFF333333)).map { Color(it) }
    val primaryColor = colors.first()
    val checkTint = if (primaryColor.luminance() > 0.58f) DreamColors.DeepInk else Color.White

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected && !removeMode) DreamColors.RoyalIndigo.copy(alpha = 0.14f) else Color(0xCCFFFFFF),
        border = BorderStroke(
            width = if (isSelected || removeMode) 2.dp else 1.dp,
            color = when {
                removeMode -> Color(0xFFEF4444)
                isSelected -> DreamColors.RoyalIndigo
                else -> Color(0x709BC4D4)
            }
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
                    .background(brush = Brush.linearGradient(colors = colors), shape = CircleShape)
                    .border(
                        width = if (isSelected) 2.2.dp else 1.2.dp,
                        color = if (isSelected) Color.White else Color(0x55000000),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (removeMode) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                } else if (isSelected) {
                    Icon(Icons.Filled.Check, contentDescription = "Selected ${option.label}", tint = checkTint, modifier = Modifier.size(19.dp))
                }
            }
            Text(
                text = option.label,
                fontSize = 10.sp,
                lineHeight = 11.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected && !removeMode) DreamColors.RoyalIndigo else DreamColors.DeepInk,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
