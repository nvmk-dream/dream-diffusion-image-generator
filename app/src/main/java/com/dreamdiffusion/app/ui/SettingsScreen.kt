package com.dreamdiffusion.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.filled.Refresh
import com.dreamdiffusion.app.data.AiHordeClient
import com.dreamdiffusion.app.data.CloudProvider
import com.dreamdiffusion.app.data.CloudflareAiClient
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Language
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dreamdiffusion.app.data.ModelCatalog
import com.dreamdiffusion.app.data.PromptChipCatalog
import com.dreamdiffusion.app.ui.components.ClipTokenMeterBar
import com.dreamdiffusion.app.data.SettingsStore
import com.dreamdiffusion.app.data.StudioSettings
import com.dreamdiffusion.app.ui.components.GlassCard
import com.dreamdiffusion.app.ui.theme.DreamColors
import com.dreamdiffusion.app.vm.StudioUiState
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    ui: StudioUiState,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onOpenModels: () -> Unit,
    onUpdateSettings: ((StudioSettings) -> StudioSettings) -> Unit,
    onNegativePromptChange: (String) -> Unit = { v -> onUpdateSettings { it.copy(negativePrompt = v) } },
    onCompressNegative: () -> Unit = {},
    onVerifyCloudToken: () -> Unit = {},
    onVerifyHordeKey: () -> Unit = {},
    onRefreshHordeModels: () -> Unit = {},
    onCleanLegacyGguf: () -> Unit = {},
    onDownloadTamilPack: () -> Unit = {},
    onDeleteTamilPack: () -> Unit = {},
    onGetEngineLog: () -> String = { ui.engineLogPreview },
    onToast: (String) -> Unit = {}
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val s = ui.settings
    val clipboard = LocalClipboardManager.current
    var showToken by remember { mutableStateOf(false) }
    var showHordeKey by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = DreamColors.DeepInk
                    )
                }
            }
            Text(
                text = if (showBackButton) "Advanced Settings" else "Settings",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = DreamColors.DeepInk
            )
        }

        // Card 1: Hardware Engine & Active Model
        GlassCard(
            goldAccentBorder = true,
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = DreamColors.RoyalGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "QNN NPU & MNN Engine",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = DreamColors.DeepInk
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Device: ${ui.detectedDevices}",
                fontSize = 12.sp,
                color = DreamColors.SuccessTeal,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Runs in an isolated local engine process so native errors never force-stop the app.",
                fontSize = 11.5.sp,
                color = DreamColors.MutedInk
            )

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = DreamColors.GlassBorder)
            Spacer(Modifier.height(12.dp))

            Surface(
                onClick = onOpenModels,
                shape = RoundedCornerShape(14.dp),
                color = Color(0xAAFFFFFF),
                border = BorderStroke(1.dp, DreamColors.GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_models_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Memory,
                            contentDescription = null,
                            tint = DreamColors.RoyalIndigo,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = ui.activeModel.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.5.sp,
                                color = DreamColors.DeepInk
                            )
                            Text(
                                text = "${if (ui.activeModel.isNpu) "Hexagon NPU" else "MNN CPU"} · Storage: ${ModelCatalog.formatSize(ui.storageUsedBytes)}",
                                fontSize = 11.5.sp,
                                color = DreamColors.MutedInk
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Manage models",
                        tint = DreamColors.MutedInk
                    )
                }
            }

            if (!ui.activeModel.isNpu) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OpenCL GPU (MNN models)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "Optional GPU acceleration for MNN CPU packages",
                            fontSize = 11.5.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                    Switch(
                        checked = s.useOpenCl,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(useOpenCl = enabled) }
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = DreamColors.PeacockBlue)
                    )
                }
            }

            // Optional 1-tap cleanup of old v1.x .gguf models to reclaim storage
            if (ui.legacyGgufBytes > 10_000_000L) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onCleanLegacyGguf,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFEF3C7),
                        contentColor = Color(0xFF92400E)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clean_legacy_gguf_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Free ${ModelCatalog.formatSize(ui.legacyGgufBytes)} old v1 GGUF files",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Card 1.5: Cloud HD Engine (AI Horde NSFW Free + Cloudflare Workers AI · 500+ Tokens)
        val selectedCloudModel = CloudflareAiClient.findModel(s.cloudModelId)
        val selectedHordeModel = AiHordeClient.findModel(s.aiHordeModelId, ui.hordeModels)
        GlassCard(
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cloud,
                        contentDescription = null,
                        tint = DreamColors.CloudBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Cloud HD Engine (500+ Tokens)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "AI Horde (No NSFW Filter) or Cloudflare · QNN stays intact",
                            fontSize = 11.5.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                }
                Switch(
                    checked = s.useCloudEngine,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(useCloudEngine = enabled) }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = DreamColors.CloudBlue),
                    modifier = Modifier.testTag("settings_cloud_engine_switch")
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Cloud Provider",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = DreamColors.DeepInk
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CloudProvider.entries.forEach { provider ->
                    val selected = s.cloudProvider == provider
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onUpdateSettings { it.copy(cloudProvider = provider) }
                            if (provider == CloudProvider.AI_HORDE && ui.hordeModels.all { it.workerCount < 0 }) {
                                onRefreshHordeModels()
                            }
                        },
                        label = { Text(provider.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (provider == CloudProvider.AI_HORDE) Color(0xFFD1FAE5) else Color(0xFFDBEAFE),
                            selectedLabelColor = if (provider == CloudProvider.AI_HORDE) DreamColors.SuccessTeal else DreamColors.CloudBlue
                        ),
                        modifier = Modifier.testTag("settings_provider_${provider.id}")
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            if (s.cloudProvider == CloudProvider.AI_HORDE) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✓ NSFW Unfiltered (nsfw: true) · Paste your free aihorde.net API Key below (or leave empty for Guest Mode).",
                        fontSize = 11.5.sp,
                        color = Color(0xFF065F46),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = s.aiHordeApiKey,
                    onValueChange = { raw ->
                        onUpdateSettings { it.copy(aiHordeApiKey = raw.trim()) }
                    },
                    label = { Text("AI Horde API Key (Optional · Paste here)") },
                    placeholder = { Text("Paste key or leave blank for Guest 0000000000") },
                    singleLine = true,
                    visualTransformation = if (showHordeKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showHordeKey = !showHordeKey }) {
                            Icon(
                                imageVector = if (showHordeKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showHordeKey) "Hide key" else "Show key"
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DreamColors.SuccessTeal,
                        unfocusedBorderColor = DreamColors.GlassBorder,
                        focusedContainerColor = Color(0xAAFFFFFF),
                        unfocusedContainerColor = Color(0x88FFFFFF)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_horde_api_key")
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onVerifyHordeKey,
                        enabled = !ui.isTestingHordeKey,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("settings_verify_horde_key")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = DreamColors.SuccessTeal,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (ui.isTestingHordeKey) "Checking…" else "Verify Key & Kudos",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (!ui.hordeKeyStatus.isNullOrBlank()) {
                        Text(
                            text = ui.hordeKeyStatus,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (ui.hordeKeyStatus.contains("✓")) DreamColors.SuccessTeal else DreamColors.DangerRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "AI Horde Model",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = DreamColors.DeepInk
                    )
                    TextButton(
                        onClick = onRefreshHordeModels,
                        enabled = !ui.isRefreshingHordeModels,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("settings_refresh_horde_models")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh online models",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (ui.isRefreshingHordeModels) "Loading…" else "Refresh Workers",
                            fontSize = 11.5.sp
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ui.hordeModels.forEach { hm ->
                        val chipTitle = if (hm.workerCount > 0) "${hm.shortName} (${hm.workerCount})" else hm.shortName
                        FilterChip(
                            selected = s.aiHordeModelId == hm.id,
                            onClick = {
                                onUpdateSettings { curSet ->
                                    val nextW = if (hm.isSdxl && curSet.aiHordeWidth < 768) 768 else if (!hm.isSdxl && curSet.aiHordeWidth > 768) 512 else curSet.aiHordeWidth
                                    val nextH = if (hm.isSdxl && curSet.aiHordeHeight < 768) 1024 else if (!hm.isSdxl && curSet.aiHordeHeight > 768) 768 else curSet.aiHordeHeight
                                    curSet.copy(
                                        aiHordeModelId = hm.id,
                                        aiHordeWidth = nextW,
                                        aiHordeHeight = nextH
                                    )
                                }
                            },
                            label = { Text(chipTitle) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFD1FAE5),
                                selectedLabelColor = DreamColors.SuccessTeal
                            )
                        )
                    }
                }
                Text(
                    text = selectedHordeModel.subtitle,
                    fontSize = 11.5.sp,
                    color = DreamColors.MutedInk
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "AI Horde Resolution",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = DreamColors.DeepInk
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsStore.hordeResolutionPresets.forEach { preset ->
                        val selected = s.aiHordeWidth == preset.width && s.aiHordeHeight == preset.height
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onUpdateSettings {
                                    it.copy(aiHordeWidth = preset.width, aiHordeHeight = preset.height)
                                }
                            },
                            label = { Text(preset.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFD1FAE5),
                                selectedLabelColor = DreamColors.SuccessTeal
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "AI Horde Steps",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = DreamColors.DeepInk
                    )
                    Text(
                        text = "${s.aiHordeSteps.coerceIn(10, 50)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = DreamColors.SuccessTeal
                    )
                }
                Slider(
                    value = s.aiHordeSteps.coerceIn(10, 50).toFloat(),
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(aiHordeSteps = v.roundToInt().coerceIn(10, 50)) }
                    },
                    valueRange = 10f..50f,
                    colors = SliderDefaults.colors(
                        thumbColor = DreamColors.SuccessTeal,
                        activeTrackColor = DreamColors.SuccessTeal
                    )
                )
            } else {
                OutlinedTextField(
                    value = s.cloudflareAccountId,
                    onValueChange = { raw ->
                        val cleaned = CloudflareAiClient.extractAccountId(raw)
                        onUpdateSettings { it.copy(cloudflareAccountId = cleaned) }
                    },
                    label = { Text("Cloudflare Account ID (or Dashboard URL)") },
                    placeholder = { Text("32-hex Account ID or Cloudflare URL") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DreamColors.CloudBlue,
                        unfocusedBorderColor = DreamColors.GlassBorder,
                        focusedContainerColor = Color(0xAAFFFFFF),
                        unfocusedContainerColor = Color(0x88FFFFFF)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_cf_account_id")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = s.cloudflareApiToken,
                    onValueChange = { tok ->
                        onUpdateSettings { it.copy(cloudflareApiToken = tok.trim()) }
                    },
                    label = { Text("Cloudflare API Token (Workers AI)") },
                    placeholder = { Text("cfut_...") },
                    singleLine = true,
                    visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showToken = !showToken }) {
                            Icon(
                                imageVector = if (showToken) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showToken) "Hide token" else "Show token"
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DreamColors.CloudBlue,
                        unfocusedBorderColor = DreamColors.GlassBorder,
                        focusedContainerColor = Color(0xAAFFFFFF),
                        unfocusedContainerColor = Color(0x88FFFFFF)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_cf_api_token")
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onVerifyCloudToken,
                        enabled = !ui.isTestingCloudToken,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("settings_verify_cf_token")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = DreamColors.SuccessTeal,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (ui.isTestingCloudToken) "Verifying…" else "Verify Token ✓",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (!ui.cloudTokenStatus.isNullOrBlank()) {
                        Text(
                            text = ui.cloudTokenStatus,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (ui.cloudTokenStatus.contains("✓")) DreamColors.SuccessTeal else DreamColors.DangerRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Cloud Model",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = DreamColors.DeepInk
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CloudflareAiClient.models.forEach { cm ->
                        FilterChip(
                            selected = s.cloudModelId == cm.id,
                            onClick = {
                                onUpdateSettings {
                                    it.copy(
                                        cloudModelId = cm.id,
                                        cloudSteps = cm.defaultSteps
                                    )
                                }
                            },
                            label = { Text(cm.shortName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFDBEAFE),
                                selectedLabelColor = DreamColors.CloudBlue
                            )
                        )
                    }
                }
                Text(
                    text = selectedCloudModel.subtitle,
                    fontSize = 11.5.sp,
                    color = DreamColors.MutedInk
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Cloud HD Resolution",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = DreamColors.DeepInk
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsStore.cloudResolutionPresets.forEach { preset ->
                        val selected = s.cloudWidth == preset.width && s.cloudHeight == preset.height
                        FilterChip(
                            selected = selected,
                            enabled = selectedCloudModel.supportsCustomSize,
                            onClick = {
                                onUpdateSettings {
                                    it.copy(cloudWidth = preset.width, cloudHeight = preset.height)
                                }
                            },
                            label = { Text(preset.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFDBEAFE),
                                selectedLabelColor = DreamColors.CloudBlue
                            )
                        )
                    }
                }
                if (!selectedCloudModel.supportsCustomSize) {
                    Text(
                        text = "FLUX.1 Schnell runs at native 1024×1024; pick FLUX.2 Klein or SDXL for Portrait 768×1024 / 896×1152.",
                        fontSize = 11.sp,
                        color = DreamColors.MutedInk
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Cloud Steps",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = DreamColors.DeepInk
                    )
                    Text(
                        text = "${s.cloudSteps.coerceIn(1, selectedCloudModel.maxSteps)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = DreamColors.CloudBlue
                    )
                }
                Slider(
                    value = s.cloudSteps.coerceIn(1, selectedCloudModel.maxSteps).toFloat(),
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(cloudSteps = v.roundToInt().coerceIn(1, selectedCloudModel.maxSteps)) }
                    },
                    valueRange = 1f..selectedCloudModel.maxSteps.toFloat().coerceAtLeast(2f),
                    colors = SliderDefaults.colors(
                        thumbColor = DreamColors.CloudBlue,
                        activeTrackColor = DreamColors.CloudBlue
                    )
                )
            }
        }

        // Card 2: Resolution, Steps, CFG, Scheduler, Seed, Negative Prompt
        GlassCard(
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Generation Quality",
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                color = DreamColors.DeepInk
            )
            Spacer(Modifier.height(10.dp))

            // Resolution
            Text(
                text = "Resolution",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = DreamColors.DeepInk
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsStore.resolutionPresets.forEach { preset ->
                    val selected = s.width == preset.width && s.height == preset.height
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onUpdateSettings { it.copy(width = preset.width, height = preset.height) }
                        },
                        label = { Text(preset.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DreamColors.SoftLavender,
                            selectedLabelColor = DreamColors.RoyalIndigo
                        )
                    )
                }
            }
            if (ui.activeModel.isNpu) {
                Text(
                    text = "NPU runs natively at 512×512 (for higher 512×768 / 768×768 use CPU model, or turn ON HD Face & HD Hands for NPU!).",
                    fontSize = 11.5.sp,
                    color = DreamColors.MutedInk
                )
            }

            Spacer(Modifier.height(14.dp))

            // Steps
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Steps",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = DreamColors.DeepInk
                )
                Text(
                    text = "${s.steps}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DreamColors.RoyalIndigo
                )
            }
            Slider(
                value = s.steps.toFloat(),
                onValueChange = { v -> onUpdateSettings { it.copy(steps = v.roundToInt().coerceIn(4, 40)) } },
                valueRange = 4f..40f,
                colors = SliderDefaults.colors(
                    thumbColor = DreamColors.RoyalIndigo,
                    activeTrackColor = DreamColors.RoyalIndigo
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsStore.stepPresets.forEach { st ->
                    FilterChip(
                        selected = s.steps == st,
                        onClick = { onUpdateSettings { it.copy(steps = st) } },
                        label = { Text("$st") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DreamColors.SoftLavender,
                            selectedLabelColor = DreamColors.RoyalIndigo
                        )
                    )
                }
            }
            Text(
                text = "16–20 steps gives full smooth DSLR quality on Hexagon NPU (~20–35s).",
                fontSize = 11.5.sp,
                color = DreamColors.MutedInk
            )

            Spacer(Modifier.height(14.dp))

            // Guidance Scale (CFG)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Guidance Scale (CFG)",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = DreamColors.DeepInk
                )
                Text(
                    text = String.format("%.1f", s.cfgScale),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DreamColors.RoyalIndigo
                )
            }
            Slider(
                value = s.cfgScale,
                onValueChange = { v ->
                    val snapped = (v * 2f).roundToInt() / 2f
                    onUpdateSettings { it.copy(cfgScale = snapped.coerceIn(1.0f, 15.0f)) }
                },
                valueRange = 1.0f..15.0f,
                colors = SliderDefaults.colors(
                    thumbColor = DreamColors.RoyalIndigo,
                    activeTrackColor = DreamColors.RoyalIndigo
                )
            )
            Text(
                text = "Recommended: 6.5–7.5 for DPM++ / Euler A (1.5–2.0 for LCM).",
                fontSize = 11.5.sp,
                color = DreamColors.MutedInk
            )

            Spacer(Modifier.height(14.dp))

            // Scheduler
            Text(
                text = "Sampler / Scheduler",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = DreamColors.DeepInk
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsStore.schedulerPresets.forEach { (id, label) ->
                    FilterChip(
                        selected = s.scheduler == id,
                        onClick = { onUpdateSettings { it.copy(scheduler = id) } },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DreamColors.SoftLavender,
                            selectedLabelColor = DreamColors.RoyalIndigo
                        )
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Seed
            OutlinedTextField(
                value = s.seedText,
                onValueChange = { v -> onUpdateSettings { it.copy(seedText = v) } },
                label = { Text("Seed (-1 = Random)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DreamColors.RoyalIndigo,
                    unfocusedBorderColor = DreamColors.GlassBorder,
                    focusedContainerColor = Color(0xAAFFFFFF),
                    unfocusedContainerColor = Color(0x88FFFFFF)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // Negative prompt
            OutlinedTextField(
                value = s.negativePrompt,
                onValueChange = onNegativePromptChange,
                label = { Text("Negative Prompt") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DreamColors.RoyalIndigo,
                    unfocusedBorderColor = DreamColors.GlassBorder,
                    focusedContainerColor = Color(0xAAFFFFFF),
                    unfocusedContainerColor = Color(0x88FFFFFF)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (s.negativePrompt.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                ClipTokenMeterBar(
                    tokenCount = PromptChipCatalog.estimateClipTokens(s.negativePrompt),
                    exactInfo = if (s.useCloudEngine) null else ui.negTokenInfo,
                    maxBudgetOverride = if (s.useCloudEngine) 500 else 77,
                    compressedBadge = ui.lastNegCompressBadge,
                    showSortButton = false,
                    onCompress = onCompressNegative,
                    onClear = { onNegativePromptChange("") },
                    testTagPrefix = "settings_negative"
                )
            }
        }

        // Card 3: Built-in HD Face Detailer + Prompt Helper
        GlassCard(
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.FaceRetouchingNatural,
                        contentDescription = null,
                        tint = DreamColors.SuccessTeal,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "HD Face (2-Pass Switch)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "Default OFF · Flip Switch ON for ${s.faceDetailerSteps}-step eye/face pass",
                            fontSize = 11.5.sp,
                            color = if (s.autoFaceDetailer) DreamColors.SuccessTeal else DreamColors.MutedInk,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Switch(
                    checked = s.autoFaceDetailer,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(autoFaceDetailer = enabled) }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = DreamColors.SuccessTeal),
                    modifier = Modifier.testTag("settings_auto_hd_face_switch")
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PanTool,
                        contentDescription = null,
                        tint = DreamColors.RoyalIndigo,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "HD Hands (2-Pass Switch)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "கை விரல்கள் பிழைகளை ${s.faceDetailerSteps}-step 512×512 crop-ல் சரிசெய்யும்",
                            fontSize = 11.5.sp,
                            color = if (s.autoHandDetailer) DreamColors.RoyalIndigo else DreamColors.MutedInk,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Switch(
                    checked = s.autoHandDetailer,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(autoHandDetailer = enabled) }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = DreamColors.RoyalIndigo),
                    modifier = Modifier.testTag("settings_auto_hd_hands_switch")
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HD Face & Hands Steps",
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = DreamColors.DeepInk
                )
                Text(
                    text = "${s.faceDetailerSteps} steps",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DreamColors.RoyalIndigo
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                com.dreamdiffusion.app.data.SettingsStore.faceStepPresets.forEach { st ->
                    FilterChip(
                        selected = s.faceDetailerSteps == st,
                        onClick = { onUpdateSettings { it.copy(faceDetailerSteps = st) } },
                        label = {
                            Text(
                                text = "$st",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DreamColors.SuccessTeal.copy(alpha = 0.18f),
                            selectedLabelColor = DreamColors.SuccessTeal
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Face Fix Strength",
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = DreamColors.DeepInk
                )
                Text(
                    text = String.format("%.2f", s.faceDetailerStrength),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DreamColors.RoyalIndigo
                )
            }
            Slider(
                value = s.faceDetailerStrength,
                onValueChange = { v ->
                    val snapped = ((v * 20f).roundToInt() / 20f).coerceIn(0.25f, 0.55f)
                    onUpdateSettings { it.copy(faceDetailerStrength = snapped) }
                },
                valueRange = 0.25f..0.55f,
                colors = SliderDefaults.colors(
                    thumbColor = DreamColors.SuccessTeal,
                    activeTrackColor = DreamColors.SuccessTeal
                )
            )
            Text(
                text = "0.35–0.42 keeps original face identity while sharpening eyes & lips.",
                fontSize = 11.sp,
                color = DreamColors.MutedInk
            )
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = DreamColors.GlassBorder)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoFixHigh,
                        contentDescription = null,
                        tint = DreamColors.RoyalIndigo,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Auto Prompt Enhancer",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "Built-in · 0 MB download · Offline DSLR detail boost",
                            fontSize = 11.5.sp,
                            color = DreamColors.SuccessTeal,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Switch(
                    checked = s.autoEnhancePrompt,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(autoEnhancePrompt = enabled) }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = DreamColors.RoyalIndigo)
                )
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = DreamColors.GlassBorder)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Translate,
                        contentDescription = null,
                        tint = DreamColors.PeacockBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Offline தமிழ் → English",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = when {
                                ui.isTamilPackDownloading -> "Downloading ~30 MB pack…"
                                ui.isTamilPackReady -> "✓ Ready · 100% offline auto-translate"
                                else -> "~30 MB one-time ML Kit download"
                            },
                            fontSize = 11.5.sp,
                            color = if (ui.isTamilPackReady) DreamColors.SuccessTeal else DreamColors.MutedInk,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        if (ui.isTamilPackReady) onDeleteTamilPack() else onDownloadTamilPack()
                    },
                    enabled = !ui.isTamilPackDownloading,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("tamil_pack_button")
                ) {
                    Text(
                        text = when {
                            ui.isTamilPackDownloading -> "…"
                            ui.isTamilPackReady -> "Remove"
                            else -> "Download"
                        },
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Card 4: Live Engine Log & Diagnostics
        GlassCard(
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Terminal,
                        contentDescription = null,
                        tint = DreamColors.PeacockBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Engine Log",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DreamColors.DeepInk
                    )
                }
                OutlinedButton(
                    onClick = {
                        val txt = onGetEngineLog()
                        clipboard.setText(AnnotatedString(txt))
                        onToast("Engine log copied!")
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("copy_engine_log_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Copy log",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Copy Log", fontSize = 12.sp)
                }
            }
            if (!ui.lastEngineError.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Last Error: ${ui.lastEngineError}",
                    fontSize = 11.5.sp,
                    color = DreamColors.DangerRed,
                    fontWeight = FontWeight.SemiBold
                )
            }
            val snippet = ui.engineLogPreview.lines().takeLast(6).joinToString("\n")
            if (snippet.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCC0F172A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = snippet,
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // Quick Links Card
        val linkContext = LocalContext.current
        GlassCard(
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = null,
                    tint = DreamColors.PeacockBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Quick Links",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DreamColors.DeepInk
                )
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://stuffer.ai")).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        linkContext.startActivity(intent)
                    } catch (_: Exception) {
                        onToast("Could not open browser for stuffer.ai")
                    }
                },
                shape = RoundedCornerShape(14.dp),
                color = DreamColors.GlassSurfaceStrong,
                border = BorderStroke(1.dp, DreamColors.GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_stuffer_ai_link")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Stuffer AI",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "https://stuffer.ai",
                            fontSize = 11.5.sp,
                            color = DreamColors.PeacockBlue
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open https://stuffer.ai",
                        tint = DreamColors.PeacockBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Card 5: Cloud Upload Info & Open-Source Attribution
        GlassCard(
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CloudQueue,
                    contentDescription = null,
                    tint = DreamColors.CloudBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Cloudinary · my-girls/offline-dream",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DreamColors.DeepInk
                )
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = DreamColors.GlassBorder)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = DreamColors.MutedInk,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(top = 2.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Dream Diffusion v2.0 · Offline inference core powered by open-source xororz/local-dream v2.8.1 (CC-BY-NC-4.0), Alibaba MNN & Qualcomm QNN Runtime (non-commercial personal use).",
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = DreamColors.MutedInk
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}
