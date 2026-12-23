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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Memory
import com.dreamdiffusion.app.data.CloudflareAiClient
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.filled.Language
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dreamdiffusion.app.data.AiHordeClient
import com.dreamdiffusion.app.data.CloudProvider
import com.dreamdiffusion.app.data.GalleryItem
import com.dreamdiffusion.app.data.PromptChipCatalog
import com.dreamdiffusion.app.data.SavedPromptCombo
import com.dreamdiffusion.app.data.TamilPromptTranslator
import androidx.compose.ui.text.AnnotatedString
import com.dreamdiffusion.app.ui.components.ActionChipButton
import com.dreamdiffusion.app.ui.components.buildHighlightedPrompt
import com.dreamdiffusion.app.ui.components.FullBodySquareHintBanner
import com.dreamdiffusion.app.ui.components.FullscreenImageDialog
import com.dreamdiffusion.app.ui.components.GenerateQuickPromptStrip
import com.dreamdiffusion.app.ui.components.GlassCard
import com.dreamdiffusion.app.ui.components.SparkleGenerateButton
import com.dreamdiffusion.app.ui.components.ZoomableAsyncImageBox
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
    onToggleCloudEngine: (Boolean) -> Unit,
    onOpenPromptEditor: () -> Unit,
    onPromptChange: (String) -> Unit,
    onSaveQuickCombo: (String) -> Unit = {},
    onApplyQuickCombo: (SavedPromptCombo, Boolean) -> Unit = { _, _ -> },
    onReplaceQuickCombo: ((SavedPromptCombo) -> Unit)? = null,
    onSwitchToPortraitSize: (() -> Unit)? = null,
    onUpdateQuickCombo: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteQuickCombo: (String) -> Unit = {},
    onSyncQuickCombos: () -> Unit = {},
    onModeChange: (GenMode) -> Unit,
    onSourceImagePicked: (android.net.Uri?) -> Unit,
    onPickCloudPhoto: () -> Unit = {},
    onStrengthChange: (Float) -> Unit,
    onGenerate: () -> Unit,
    onCancel: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSave: (GalleryItem) -> Unit,
    onShare: (GalleryItem) -> Unit,
    onUploadCloud: (GalleryItem) -> Unit,
    onUseInImg2Img: (GalleryItem) -> Unit,
    onDelete: (String) -> Unit,
    onClearPreview: () -> Unit,
    onToggleAutoFace: (Boolean) -> Unit,
    onToggleAutoHands: (Boolean) -> Unit,
    onFixFace: (GalleryItem) -> Unit,
    onToggleAutoFaceSwap: (Boolean) -> Unit,
    onOpenFaceSwapSetup: () -> Unit,
    onApplyCharacterFaceSwap: (GalleryItem) -> Unit,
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Dream Diffusion",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DreamColors.DeepInk
                )
                Text(
                    text = if (ui.settings.useCloudEngine) {
                        if (ui.settings.cloudProvider == CloudProvider.AI_HORDE) {
                            "AI Horde NSFW · 500+ Tokens Mode"
                        } else {
                            "Cloudflare HD · 500+ Tokens Mode"
                        }
                    } else {
                        "Offline QNN NPU + CPU Studio"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (ui.settings.useCloudEngine) DreamColors.CloudBlue else DreamColors.PeacockBlue
                )
            }
            val headerContext = LocalContext.current
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://stuffer.ai")).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            headerContext.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(headerContext, "Could not open browser for stuffer.ai", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    color = DreamColors.GlassSurfaceStrong,
                    border = BorderStroke(1.dp, DreamColors.GlassBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_stuffer_ai_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = "Open Stuffer AI website",
                            tint = DreamColors.PeacockBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Stuffer AI",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DreamColors.DeepInk,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    onClick = onOpenAdvancedSettings,
                    shape = CircleShape,
                    color = DreamColors.GlassSurfaceStrong,
                    border = BorderStroke(1.dp, DreamColors.GlassBorder),
                    modifier = Modifier
                        .size(48.dp)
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
        }

        // Engine Mode Selector: Offline (QNN NPU/CPU) vs Cloud HD (Cloudflare FLUX / SDXL)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isCloud = ui.settings.useCloudEngine
            Surface(
                onClick = { if (isCloud) onToggleCloudEngine(false) },
                shape = RoundedCornerShape(14.dp),
                color = if (!isCloud) DreamColors.RoyalIndigo else DreamColors.GlassSurfaceStrong,
                border = BorderStroke(1.dp, if (!isCloud) DreamColors.RoyalIndigo else DreamColors.GlassBorder),
                modifier = Modifier
                    .weight(1f)
                    .testTag("engine_mode_offline")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Memory,
                        contentDescription = null,
                        tint = if (!isCloud) Color.White else DreamColors.SlateInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Offline NPU",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!isCloud) Color.White else DreamColors.DeepInk
                    )
                }
            }
            Surface(
                onClick = { if (!isCloud) onToggleCloudEngine(true) },
                shape = RoundedCornerShape(14.dp),
                color = if (isCloud) DreamColors.CloudBlue else DreamColors.GlassSurfaceStrong,
                border = BorderStroke(1.dp, if (isCloud) DreamColors.CloudBlue else DreamColors.GlassBorder),
                modifier = Modifier
                    .weight(1f)
                    .testTag("engine_mode_cloud")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cloud,
                        contentDescription = null,
                        tint = if (isCloud) Color.White else DreamColors.CloudBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Cloud HD · 500+",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCloud) Color.White else DreamColors.DeepInk
                    )
                }
            }
        }

        val active = ui.activeModel
        val isHordeProvider = ui.settings.cloudProvider == CloudProvider.AI_HORDE
        val activeCloud = CloudflareAiClient.findModel(ui.settings.cloudModelId)
        val activeHorde = AiHordeClient.findModel(ui.settings.aiHordeModelId, ui.hordeModels)
        val cloudConfigured = ui.settings.cloudflareAccountId.isNotBlank() &&
            ui.settings.cloudflareApiToken.isNotBlank()
        val hordeHasKey = ui.settings.aiHordeApiKey.isNotBlank()

        if (ui.settings.useCloudEngine) {
            GlassCard(
                onClick = onOpenAdvancedSettings,
                goldAccentBorder = true,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cloud_model_picker_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(DreamColors.CloudBlue.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cloud,
                            contentDescription = if (isHordeProvider) activeHorde.shortName else activeCloud.name,
                            tint = DreamColors.CloudBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isHordeProvider) "AI Horde · Unfiltered" else "Cloudflare AI",
                                fontSize = 12.sp,
                                color = DreamColors.MutedInk,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.width(6.dp))
                            if (isHordeProvider) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Ready",
                                    tint = DreamColors.SuccessTeal,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = if (hordeHasKey) "Key Set · No NSFW Filter" else "Free Guest · Tap for Key",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DreamColors.SuccessTeal
                                )
                            } else if (cloudConfigured) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Ready",
                                    tint = DreamColors.SuccessTeal,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "Ready · 500+ tok",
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
                                        text = "Tap to add Account ID & Token",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (isHordeProvider) activeHorde.shortName else activeCloud.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DreamColors.DeepInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Configure Cloud Model",
                        tint = DreamColors.SlateInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        } else {
            // Model Picker Card (Mindix exact layout)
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
        }

        // Compact 1-tap Fast Pack Upgrade banner (only when Offline mode & base model downloaded)
        val fastPackDelta = ui.activeFastPackMissing
        if (!ui.settings.useCloudEngine && ui.isActiveModelDownloaded && fastPackDelta != null) {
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
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE0F2FE),
                        border = BorderStroke(1.dp, DreamColors.PeacockBlue.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_img2img_gallery_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                tint = DreamColors.PeacockBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Phone Gallery",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DreamColors.PeacockBlue
                            )
                        }
                    }
                    Surface(
                        onClick = onPickCloudPhoto,
                        enabled = !ui.isDownloadingCloudRef,
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFDBEAFE),
                        border = BorderStroke(1.dp, DreamColors.CloudBlue.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_img2img_cloud_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Cloud,
                                contentDescription = null,
                                tint = DreamColors.CloudBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (ui.isDownloadingCloudRef) "Loading…" else "From Cloudinary",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DreamColors.CloudBlue
                            )
                        }
                    }
                }
            }
        }

        // Prompt Button (opens dedicated Positive & Negative Prompt Studio page)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val promptHasTamil = TamilPromptTranslator.containsTamil(ui.prompt)
            val hasPositive = ui.prompt.isNotBlank()
            val hasNegative = ui.settings.negativePrompt.isNotBlank()

            Surface(
                onClick = onOpenPromptEditor,
                shape = RoundedCornerShape(18.dp),
                color = DreamColors.GlassSurfaceStrong,
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (hasPositive) DreamColors.RoyalIndigo.copy(alpha = 0.45f) else DreamColors.SoftGoldBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_prompt_editor_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        DreamColors.RoyalIndigo.copy(alpha = 0.16f),
                                        DreamColors.PeacockBlue.copy(alpha = 0.14f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = "Open Prompt Editor",
                            tint = DreamColors.RoyalIndigo,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Prompt",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = DreamColors.DeepInk
                            )
                            if (promptHasTamil) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = DreamColors.RoyalIndigo.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "தமிழ்",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DreamColors.RoyalIndigo,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            if (hasNegative) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = DreamColors.PeacockBlue.copy(alpha = 0.13f)
                                ) {
                                    Text(
                                        text = "NEG ✓",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DreamColors.PeacockBlue,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }

                        val highlightedPreview = remember(ui.prompt) {
                            buildHighlightedPrompt(
                                text = ui.prompt.trim().replace("\n", " "),
                                bustColor = DreamColors.BustGreen
                            )
                        }
                        Text(
                            text = if (hasPositive) {
                                highlightedPreview
                            } else {
                                AnnotatedString("Tap to write Positive & Negative prompt…")
                            },
                            fontSize = 12.5.sp,
                            color = if (hasPositive) DreamColors.DeepInk.copy(alpha = 0.80f) else DreamColors.MutedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = DreamColors.MutedInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            GenerateQuickPromptStrip(
                combos = ui.savedCombos,
                currentPrompt = ui.prompt,
                isSyncing = ui.isSyncingPrompts,
                onPromptReplace = onPromptChange,
                onSaveNewCombo = onSaveQuickCombo,
                onApplyCombo = onApplyQuickCombo,
                onReplaceCombo = onReplaceQuickCombo,
                onUpdateCombo = onUpdateQuickCombo,
                onDeleteCombo = onDeleteQuickCombo,
                onSyncCloud = onSyncQuickCombos
            )
            if (hasPositive) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        onClick = { onPromptChange("") },
                        shape = RoundedCornerShape(10.dp),
                        color = DreamColors.DangerSoft,
                        border = BorderStroke(1.dp, DreamColors.DangerRed.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("generate_clear_prompt_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = "Clear prompt",
                                tint = DreamColors.DangerRed,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Clear Prompt",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DreamColors.DangerRed
                            )
                        }
                    }
                }
            }

            // Quick settings summary pill row + 1-tap HD Face toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ui.settings.autoFaceDetailer) {
                        DreamColors.SuccessTeal.copy(alpha = 0.15f)
                    } else {
                        Color(0xCCFFFFFF)
                    },
                    border = BorderStroke(
                        0.9.dp,
                        if (ui.settings.autoFaceDetailer) DreamColors.SuccessTeal else Color(0x99CBE4EE)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FaceRetouchingNatural,
                            contentDescription = "HD Face Switch",
                            tint = if (ui.settings.autoFaceDetailer) DreamColors.SuccessTeal else DreamColors.MutedInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "HD Face ${ui.settings.faceDetailerSteps}s",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (ui.settings.autoFaceDetailer) DreamColors.SuccessTeal else DreamColors.SlateInk
                        )
                        Switch(
                            checked = ui.settings.autoFaceDetailer,
                            onCheckedChange = onToggleAutoFace,
                            colors = SwitchDefaults.colors(checkedTrackColor = DreamColors.SuccessTeal),
                            modifier = Modifier
                                .scale(0.66f)
                                .testTag("toggle_hd_face_switch")
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ui.settings.autoHandDetailer) {
                        DreamColors.RoyalIndigo.copy(alpha = 0.14f)
                    } else {
                        Color(0xCCFFFFFF)
                    },
                    border = BorderStroke(
                        0.9.dp,
                        if (ui.settings.autoHandDetailer) DreamColors.RoyalIndigo else Color(0x99CBE4EE)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PanTool,
                            contentDescription = "HD Hands Switch",
                            tint = if (ui.settings.autoHandDetailer) DreamColors.RoyalIndigo else DreamColors.MutedInk,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "HD Hands ${ui.settings.faceDetailerSteps}s",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (ui.settings.autoHandDetailer) DreamColors.RoyalIndigo else DreamColors.SlateInk
                        )
                        Switch(
                            checked = ui.settings.autoHandDetailer,
                            onCheckedChange = onToggleAutoHands,
                            colors = SwitchDefaults.colors(checkedTrackColor = DreamColors.RoyalIndigo),
                            modifier = Modifier
                                .scale(0.66f)
                                .testTag("toggle_hd_hands_switch")
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ui.settings.autoFaceSwap) {
                        Color(0xFFEC4899).copy(alpha = 0.14f)
                    } else {
                        Color(0xCCFFFFFF)
                    },
                    border = BorderStroke(
                        0.9.dp,
                        if (ui.settings.autoFaceSwap) Color(0xFFEC4899) else Color(0x99CBE4EE)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Face,
                            contentDescription = "Face Swap Switch",
                            tint = if (ui.settings.autoFaceSwap) Color(0xFFDB2777) else DreamColors.MutedInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Face Swap",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (ui.settings.autoFaceSwap) Color(0xFFBE185D) else DreamColors.SlateInk
                        )
                        Switch(
                            checked = ui.settings.autoFaceSwap,
                            onCheckedChange = onToggleAutoFaceSwap,
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFFDB2777)),
                            modifier = Modifier
                                .scale(0.66f)
                                .testTag("toggle_face_swap_switch")
                        )
                    }
                }
                Surface(
                    onClick = onOpenFaceSwapSetup,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xE8FFFFFF),
                    border = BorderStroke(
                        0.9.dp,
                        if (ui.isHostedFaceFusionAvailable || ui.isFaceSwapReady) Color(0xFFDB2777).copy(alpha = 0.55f) else Color(0xFFF59E0B)
                    ),
                    modifier = Modifier.testTag("face_swap_character_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val avatarPath = ui.faceSwapAvatarPath
                        if (!avatarPath.isNullOrBlank()) {
                            AsyncImage(
                                model = File(avatarPath),
                                contentDescription = ui.settings.faceSwapCharName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Face,
                                contentDescription = null,
                                tint = Color(0xFFDB2777),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = "${ui.settings.faceSwapCharName} ▾",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DreamColors.DeepInk,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (ui.isHostedFaceFusionAvailable || ui.isFaceSwapReady) DreamColors.SuccessTeal else Color(0xFFF59E0B)
                                )
                        )
                    }
                }
                if (ui.settings.useCloudEngine) {
                    if (isHordeProvider) {
                        MiniInfoPill("${ui.settings.aiHordeWidth}×${ui.settings.aiHordeHeight}")
                        MiniInfoPill("${ui.settings.aiHordeSteps.coerceIn(10, 50)} steps")
                    } else {
                        val cloudW = if (activeCloud.supportsCustomSize) ui.settings.cloudWidth else 1024
                        val cloudH = if (activeCloud.supportsCustomSize) ui.settings.cloudHeight else 1024
                        MiniInfoPill("${cloudW}×${cloudH}")
                        MiniInfoPill("${ui.settings.cloudSteps.coerceIn(1, activeCloud.maxSteps)} steps")
                    }
                } else {
                    MiniInfoPill("${ui.effectiveLocalWidth}×${ui.effectiveLocalHeight}")
                    MiniInfoPill("${ui.settings.steps} steps")
                }
                MiniInfoPill("CFG ${String.format("%.1f", ui.settings.cfgScale)}")
                if (ui.settings.parsedSeed >= 0L) {
                    MiniInfoPill("Seed ${ui.settings.parsedSeed}")
                }
            }
        }

        // Smart hint when active engine runs at 512×512 square and prompt requests full-body framing
        val isSquare512 = if (ui.settings.useCloudEngine) {
            isHordeProvider && ui.settings.aiHordeWidth == 512 && ui.settings.aiHordeHeight == 512
        } else {
            ui.effectiveLocalWidth == 512 && ui.effectiveLocalHeight == 512
        }
        val showFullBodyHint = isSquare512 && PromptChipCatalog.isFullBodyPrompt(ui.prompt)
        AnimatedVisibility(visible = showFullBodyHint) {
            FullBodySquareHintBanner(
                isNpuSquare = !ui.settings.useCloudEngine && ui.activeModel.isNpu,
                onOpenModels = onOpenModels,
                onEnableCloud = { onToggleCloudEngine(true) },
                onSwitchToPortraitSize = onSwitchToPortraitSize
            )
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
                ZoomableAsyncImageBox(
                    model = File(latest.filePath),
                    contentDescription = latest.prompt,
                    contentScale = ContentScale.Crop,
                    maxScale = 4f,
                    onSingleTap = { previewDialogItem = latest },
                    imageModifier = Modifier.fillMaxSize(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio((latest.width.toFloat() / latest.height.toFloat()).coerceIn(0.6f, 1.5f))
                        .clip(RoundedCornerShape(16.dp))
                ) { _, _ ->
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
                    Surface(
                        onClick = { previewDialogItem = latest },
                        shape = CircleShape,
                        color = Color(0x88000000),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.OpenInFull,
                                contentDescription = "Open fullscreen preview",
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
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
                        icon = Icons.Filled.FaceRetouchingNatural,
                        label = "HD Fix",
                        tint = DreamColors.SuccessTeal,
                        onClick = { if (!ui.isGenerating) onFixFace(latest) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fix_face_result_button")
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

                Spacer(Modifier.height(8.dp))

                Surface(
                    onClick = {
                        if (!ui.isGenerating && !ui.isSwappingFace) {
                            onApplyCharacterFaceSwap(latest)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFBE185D),
                    border = BorderStroke(1.dp, Color(0x88F9A8D4)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apply_character_face_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (ui.isSwappingFace) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = ui.swapStatusLabel.ifBlank { "Swapping ${ui.settings.faceSwapCharName} face…" },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Face,
                                contentDescription = "Apply Character Face (Face Swap)",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "Apply Character Face (Face Swap) · ${ui.settings.faceSwapCharName}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Surface(
                    onClick = onClearPreview,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xAAFFFFFF),
                    border = BorderStroke(1.dp, DreamColors.GlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clear_preview_result_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VisibilityOff,
                            contentDescription = "Clear preview",
                            tint = DreamColors.SlateInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Clear Preview · Gallery Safe ✓",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DreamColors.SlateInk
                        )
                    }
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
            onCopiedToast = onToast,
            onFixFace = { onFixFace(fresh) },
            onFaceSwap = { onApplyCharacterFaceSwap(fresh) },
            faceSwapLabel = ui.settings.faceSwapCharName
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
