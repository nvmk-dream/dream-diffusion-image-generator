package com.dreamdiffusion.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dreamdiffusion.app.data.GalleryItem
import com.dreamdiffusion.app.data.TamilPromptTranslator
import com.dreamdiffusion.app.ui.components.ActionChipButton
import com.dreamdiffusion.app.ui.components.FullscreenImageDialog
import com.dreamdiffusion.app.ui.components.GlassCard
import com.dreamdiffusion.app.ui.components.SparkleGenerateButton
import com.dreamdiffusion.app.ui.theme.DreamColors
import com.dreamdiffusion.app.vm.GenMode
import com.dreamdiffusion.app.vm.StudioUiState
import java.io.File

@Composable
fun GenerateScreen(
    ui: StudioUiState,
    onOpenModels: () -> Unit,
    onUpgradeFastPack: () -> Unit,
    onOpenAdvancedSettings: () -> Unit,
    onPromptChange: (String) -> Unit,
    onRandomPrompt: () -> Unit,
    onEnhancePrompt: () -> Unit,
    onTranslatePrompt: () -> Unit = {},
    onModeChange: (GenMode) -> Unit,
    onSourceImagePicked: (android.net.Uri?) -> Unit,
    onStrengthChange: (Float) -> Unit,
    onGenerate: () -> Unit,
    onCancel: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSave: (GalleryItem) -> Unit,
    onShare: (GalleryItem) -> Unit,
    onUploadCloud: (GalleryItem) -> Unit,
    onUseInImg2Img: (GalleryItem) -> Unit,
    onDelete: (String) -> Unit,
    onToast: (String) -> Unit
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onSourceImagePicked(uri)
    }

    var previewDialogItem by remember { mutableStateOf<GalleryItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header (Mindix style + peacock gold accent)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Dream Diffusion",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DreamColors.DeepInk
                )
                Text(
                    text = "Offline AI Image Generator",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = DreamColors.PeacockBlue
                )
            }
            Surface(
                onClick = onOpenAdvancedSettings,
                shape = CircleShape,
                color = DreamColors.GlassSurfaceStrong,
                border = BorderStroke(1.dp, DreamColors.GlassBorder),
                modifier = Modifier
                    .size(46.dp)
                    .testTag("open_advanced_settings_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Advanced Settings",
                        tint = DreamColors.DeepInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Model Picker Card (Mindix exact layout)
        val active = ui.activeModel
        GlassCard(
            onClick = onOpenModels,
            goldAccentBorder = true,
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("model_picker_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(active.thumbRes),
                    contentDescription = active.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .border(1.dp, DreamColors.SoftGoldBorder, RoundedCornerShape(13.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Model",
                            fontSize = 12.sp,
                            color = DreamColors.MutedInk,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.width(6.dp))
                        if (ui.isActiveModelDownloaded) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Downloaded",
                                tint = DreamColors.SuccessTeal,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = if (ui.loadedModelId == active.id) "Loaded" else "Ready",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DreamColors.SuccessTeal
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = "Tap to download (${active.sizeLabel})",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = active.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DreamColors.DeepInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Switch model",
                    tint = DreamColors.SlateInk,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // Compact 1-tap Fast Pack Upgrade banner (only when base .gguf is already downloaded)
        val fastPackDelta = ui.activeFastPackMissing
        if (ui.isActiveModelDownloaded && fastPackDelta != null) {
            Surface(
                onClick = onUpgradeFastPack,
                shape = RoundedCornerShape(16.dp),
                color = Color(0xEBFEF3C7),
                border = BorderStroke(1.dp, DreamColors.RoyalGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upgrade_fast_pack_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "⚡ Speed & Smooth Skin Pack ($fastPackDelta)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF78350F)
                        )
                        Text(
                            text = "Adds Fast VAE (9 MB) + smooth LCM LoRA · Keeps your .gguf!",
                            fontSize = 11.sp,
                            color = Color(0xFF92400E)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DreamColors.RoyalGold
                    ) {
                        Text(
                            text = "Get",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Mode Toggle: Text to Image | Img2Img (Photo-to-Photo)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DreamColors.GlassSurface,
            border = BorderStroke(1.dp, DreamColors.GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ModeTabChip(
                    label = "Text to Image",
                    selected = ui.mode == GenMode.TXT2IMG,
                    onClick = { onModeChange(GenMode.TXT2IMG) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_txt2img_tab")
                )
                ModeTabChip(
                    label = "Img2Img (Photo)",
                    selected = ui.mode == GenMode.IMG2IMG,
                    onClick = { onModeChange(GenMode.IMG2IMG) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_img2img_tab")
                )
            }
        }

        // Img2Img Source Image Picker & Strength Slider
        AnimatedVisibility(visible = ui.mode == GenMode.IMG2IMG) {
            GlassCard(
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFE0F2F7))
                            .border(1.2.dp, DreamColors.PeacockBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("pick_img2img_photo_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (ui.sourceImageUri != null) {
                            AsyncImage(
                                model = ui.sourceImageUri,
                                contentDescription = "Source photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                onClick = { onSourceImagePicked(null) },
                                shape = CircleShape,
                                color = Color(0xAA000000),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "Clear photo",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Filled.AddPhotoAlternate,
                                    contentDescription = "Pick source photo",
                                    tint = DreamColors.PeacockBlue,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = "Pick photo",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DreamColors.PeacockBlue
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Denoise Strength",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DreamColors.DeepInk
                            )
                            Text(
                                text = "${(ui.settings.img2ImgStrength * 100).toInt()}%",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DreamColors.RoyalIndigo
                            )
                        }
                        Slider(
                            value = ui.settings.img2ImgStrength,
                            onValueChange = onStrengthChange,
                            valueRange = 0.2f..0.85f,
                            colors = SliderDefaults.colors(
                                thumbColor = DreamColors.RoyalIndigo,
                                activeTrackColor = DreamColors.PeacockBlue
                            )
                        )
                        Text(
                            text = "Low keeps original face/pose · High transforms more",
                            fontSize = 11.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                }
            }
        }

        // Prompt Section (Mindix layout + Enhance + Random Dice)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Prompt",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = DreamColors.DeepInk
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onEnhancePrompt,
                        shape = RoundedCornerShape(12.dp),
                        color = DreamColors.GlassSurfaceStrong,
                        border = BorderStroke(1.dp, DreamColors.SoftGoldBorder),
                        modifier = Modifier.testTag("enhance_prompt_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoFixHigh,
                                contentDescription = "Enhance prompt offline",
                                tint = DreamColors.RoyalGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Enhance",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DreamColors.DeepInk
                            )
                        }
                    }
                    Surface(
                        onClick = onRandomPrompt,
                        shape = RoundedCornerShape(12.dp),
                        color = DreamColors.GlassSurfaceStrong,
                        border = BorderStroke(1.dp, DreamColors.GlassBorder),
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("random_prompt_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Casino,
                                contentDescription = "Random prompt",
                                tint = DreamColors.DeepInk,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = ui.prompt,
                onValueChange = onPromptChange,
                placeholder = {
                    Text(
                        "Type in English or தமிழ் (auto-translates offline)…",
                        color = DreamColors.MutedInk.copy(alpha = 0.78f),
                        fontSize = 14.sp
                    )
                },
                minLines = 4,
                maxLines = 7,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xE0FFFFFF),
                    unfocusedContainerColor = Color(0xCCFFFFFF),
                    focusedBorderColor = DreamColors.RoyalIndigo,
                    unfocusedBorderColor = Color(0xB39BC4D4),
                    focusedTextColor = DreamColors.DeepInk,
                    unfocusedTextColor = DreamColors.DeepInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 126.dp)
                    .testTag("prompt_input")
            )

            val promptHasTamil = TamilPromptTranslator.containsTamil(ui.prompt)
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
                            .padding(horizontal = 10.dp, vertical = 7.dp),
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
                                modifier = Modifier.testTag("translate_tamil_button")
                            ) {
                                Text(
                                    text = if (ui.isTranslatingPrompt) "…" else "Translate",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick settings summary pill row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniInfoPill("${ui.settings.width}×${ui.settings.height}")
                MiniInfoPill("${ui.settings.steps} steps")
                MiniInfoPill("CFG ${String.format("%.1f", ui.settings.cfgScale)}")
                if (ui.settings.parsedSeed >= 0L) {
                    MiniInfoPill("Seed ${ui.settings.parsedSeed}")
                }
            }
        }

        // Primary Gradient Generate Button
        SparkleGenerateButton(
            isLoadingModel = ui.isLoadingModel,
            isGenerating = ui.isGenerating,
            statusLabel = ui.statusLabel,
            elapsedSec = ui.elapsedSec,
            onGenerate = onGenerate,
            onCancel = onCancel
        )

        // Step Progress Bar while sampling
        AnimatedVisibility(visible = ui.isGenerating && ui.stepTotal > 0) {
            val frac = (ui.stepCompleted.toFloat() / ui.stepTotal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { frac },
                color = DreamColors.RoyalIndigo,
                trackColor = Color(0x88FFFFFF),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }

        // Latest Result Preview Card (Mindix style + Save/Share/Cloudinary)
        val latest = ui.latestResult
        if (latest != null) {
            val isUploading = latest.id in ui.uploadingCloudIds
            GlassCard(
                cornerRadius = 22.dp,
                goldAccentBorder = true,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("result_preview_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio((latest.width.toFloat() / latest.height.toFloat()).coerceIn(0.6f, 1.5f))
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { previewDialogItem = latest }
                ) {
                    AsyncImage(
                        model = File(latest.filePath),
                        contentDescription = latest.prompt,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        onClick = { onToggleFavorite(latest.id) },
                        shape = CircleShape,
                        color = Color(0x88000000),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (latest.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (latest.isFavorite) Color(0xFFFF4D6D) else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (latest.isImg2Img) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xAA0891B2),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "Img2Img",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Done in ${latest.formattedElapsed()} · ${latest.modelName}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DreamColors.SlateInk
                    )
                    Text(
                        text = "${latest.width}×${latest.height}",
                        fontSize = 11.5.sp,
                        color = DreamColors.MutedInk
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionChipButton(
                        icon = Icons.Filled.Download,
                        label = "Save",
                        onClick = { onSave(latest) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_result_button")
                    )
                    ActionChipButton(
                        icon = Icons.Filled.Share,
                        label = "Share",
                        onClick = { onShare(latest) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_result_button")
                    )
                    ActionChipButton(
                        icon = if (latest.cloudinaryUrl != null) Icons.Filled.CloudDone else Icons.Filled.CloudUpload,
                        label = if (latest.cloudinaryUrl != null) "Saved" else "Cloud",
                        tint = if (latest.cloudinaryUrl != null) DreamColors.SuccessTeal else DreamColors.CloudBlue,
                        isLoading = isUploading,
                        onClick = { onUploadCloud(latest) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cloud_upload_result_button")
                    )
                }
            }
        } else {
            GlassCard(
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Ready to create offline ✨",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = DreamColors.DeepInk
                    )
                    Text(
                        text = if (ui.isActiveModelDownloaded) {
                            "Type a prompt or tap the dice icon, then press Generate."
                        } else {
                            "Tap the Model card above to 1-tap download AbsoluteReality NPU (~947 MB · resumable)."
                        },
                        fontSize = 13.sp,
                        color = DreamColors.MutedInk
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }

    previewDialogItem?.let { item ->
        val fresh = ui.gallery.firstOrNull { it.id == item.id } ?: item
        FullscreenImageDialog(
            item = fresh,
            isUploadingCloud = fresh.id in ui.uploadingCloudIds,
            onDismiss = { previewDialogItem = null },
            onToggleFavorite = { onToggleFavorite(fresh.id) },
            onSave = { onSave(fresh) },
            onShare = { onShare(fresh) },
            onUploadCloud = { onUploadCloud(fresh) },
            onUseInImg2Img = { onUseInImg2Img(fresh) },
            onReusePrompt = { onPromptChange(fresh.prompt) },
            onDelete = { onDelete(fresh.id) },
            onCopiedToast = onToast
        )
    }
}

@Composable
private fun ModeTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(DreamColors.RoyalIndigo, DreamColors.PeacockBlue))
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else DreamColors.SlateInk
        )
    }
}

@Composable
private fun MiniInfoPill(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xB8FFFFFF),
        border = BorderStroke(0.8.dp, Color(0x99CBE4EE))
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = DreamColors.SlateInk,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
