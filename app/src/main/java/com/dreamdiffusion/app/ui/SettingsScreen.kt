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
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dreamdiffusion.app.data.ModelCatalog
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
    onUpdateSettings: ((StudioSettings) -> StudioSettings) -> Unit
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val s = ui.settings

    Column(modifier = Modifier.fillMaxSize()) {
        // Header (Image 3 exact style)
        Surface(
            color = DreamColors.GlassSurfaceStrong,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (showBackButton) 8.dp else 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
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
                    color = DreamColors.DeepInk
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Models Management Card
            if (!showBackButton) {
                GlassCard(
                    onClick = onOpenModels,
                    goldAccentBorder = true,
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_open_models_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Memory,
                            contentDescription = null,
                            tint = DreamColors.RoyalIndigo,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Offline Models",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = DreamColors.DeepInk
                            )
                            Text(
                                text = "${ui.activeModel.name} · ${ui.downloadedIds.size} installed (${ModelCatalog.formatSize(ui.storageUsedBytes)})",
                                fontSize = 12.5.sp,
                                color = DreamColors.MutedInk
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Manage models",
                            tint = DreamColors.SlateInk
                        )
                    }
                }
            }

            // Card 1: Resolution, Steps, Guidance Scale, Seed (Image 3 style)
            GlassCard(
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Resolution",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = DreamColors.DeepInk
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsStore.resolutionPresets.forEach { preset ->
                        val selected = s.width == preset.width && s.height == preset.height
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onUpdateSettings { it.copy(width = preset.width, height = preset.height) }
                            },
                            label = {
                                Text(
                                    preset.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DreamColors.SoftLavender,
                                selectedLabelColor = DreamColors.RoyalIndigo
                            )
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Sampling Steps",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = DreamColors.DeepInk
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsStore.stepPresets.forEach { st ->
                        val selected = s.steps == st
                        FilterChip(
                            selected = selected,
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
                    text = "4–6 steps recommended for Hyper-SD 1.5 & SDXL Lightning",
                    fontSize = 11.5.sp,
                    color = DreamColors.MutedInk
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Guidance Scale",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = DreamColors.DeepInk
                    )
                    Text(
                        text = String.format("%.1f", s.cfgScale),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DreamColors.RoyalIndigo
                    )
                }
                Slider(
                    value = s.cfgScale,
                    onValueChange = { raw ->
                        val snapped = (raw * 2f).roundToInt() / 2f
                        onUpdateSettings { it.copy(cfgScale = snapped) }
                    },
                    valueRange = 1.0f..10.0f,
                    steps = 17,
                    colors = SliderDefaults.colors(
                        thumbColor = DreamColors.RoyalIndigo,
                        activeTrackColor = DreamColors.RoyalIndigo
                    )
                )
                Text(
                    text = "Keep 1.0–1.5 for distilled Lightning / Hyper fast models",
                    fontSize = 11.5.sp,
                    color = DreamColors.MutedInk
                )

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = s.seedText,
                    onValueChange = { txt ->
                        if (txt.isEmpty() || txt == "-" || txt.matches(Regex("^-?\\d{0,12}$"))) {
                            onUpdateSettings { it.copy(seedText = txt) }
                        }
                    },
                    label = { Text("Seed (-1 = random)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xCCFFFFFF),
                        unfocusedContainerColor = Color(0x99FFFFFF)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("seed_input")
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = s.negativePrompt,
                    onValueChange = { txt -> onUpdateSettings { it.copy(negativePrompt = txt) } },
                    label = { Text("Negative Prompt (optional)") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xCCFFFFFF),
                        unfocusedContainerColor = Color(0x99FFFFFF)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Card 2: Built-in Zero-MB Offline Prompt Helper (fixes Mindix's 1GB download abort!)
            GlassCard(
                goldAccentBorder = true,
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
                            imageVector = Icons.Filled.AutoFixHigh,
                            contentDescription = null,
                            tint = DreamColors.RoyalGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Smart Prompt Helper",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = DreamColors.DeepInk
                            )
                            Text(
                                text = "Built-in · 0 MB download · Instant offline DSLR detail boost",
                                fontSize = 12.sp,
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
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "When switched on, short ideas automatically expand with cinematic lighting, skin texture, and 85mm DSLR cues before generating.",
                    fontSize = 12.5.sp,
                    color = DreamColors.MutedInk
                )
            }

            // Card 3: Sampler & CPU Threads + Cloudinary info
            GlassCard(
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Sampler",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = DreamColors.DeepInk
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsStore.samplerPresets.forEach { method ->
                        val selected = s.sampler == method
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateSettings { it.copy(sampler = method) } },
                            label = { Text(method) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DreamColors.SoftLavender,
                                selectedLabelColor = DreamColors.RoyalIndigo
                            )
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "CPU Threads",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = DreamColors.DeepInk
                    )
                    Text(
                        text = "${s.threads} threads",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DreamColors.PeacockBlue
                    )
                }
                Slider(
                    value = s.threads.toFloat(),
                    onValueChange = { v -> onUpdateSettings { it.copy(threads = v.roundToInt().coerceIn(2, 8)) } },
                    valueRange = 2f..8f,
                    steps = 5,
                    colors = SliderDefaults.colors(
                        thumbColor = DreamColors.PeacockBlue,
                        activeTrackColor = DreamColors.PeacockBlue
                    )
                )
                Text(
                    text = "4–6 threads gives best speed without overheating on Snapdragon phones.",
                    fontSize = 11.5.sp,
                    color = DreamColors.MutedInk
                )

                Spacer(Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0x99E0F2FE),
                    border = BorderStroke(1.dp, Color(0x997DD3FC)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudQueue,
                            contentDescription = null,
                            tint = DreamColors.CloudBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "1-Tap Cloudinary Backup Ready",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DreamColors.DeepInk
                            )
                            Text(
                                text = "Folder: my-girls/offline-dream (online only when tapped)",
                                fontSize = 11.5.sp,
                                color = DreamColors.SlateInk
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}
