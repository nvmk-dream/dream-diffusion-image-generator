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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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

            // Card 1: Speed & Hardware Acceleration (Vulkan GPU + Fast TAESD + VAE Tiling)
            GlassCard(
                goldAccentBorder = true,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = DreamColors.RoyalGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Speed & GPU Acceleration",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = DreamColors.DeepInk
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Detected: ${ui.detectedDevices.replace("\n", " · ")}",
                    fontSize = 11.5.sp,
                    color = DreamColors.PeacockBlue,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsStore.backendPresets.forEach { (key, label) ->
                        val selected = s.backend == key
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateSettings { it.copy(backend = key) } },
                            label = {
                                Text(
                                    label,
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

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = Color(0x559EBAC7))
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Fast VAE (TAESD · 9 MB)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "Decodes 512×512 in ~1 sec instead of minutes",
                            fontSize = 11.5.sp,
                            color = DreamColors.SuccessTeal
                        )
                    }
                    Switch(
                        checked = s.fastVaeTaesd,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(fastVaeTaesd = enabled) }
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = DreamColors.RoyalIndigo)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VAE Tiling (Low-RAM mode)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = "Keep OFF for speed; enable only if app crashes with OOM",
                            fontSize = 11.5.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                    Switch(
                        checked = s.vaeTiling,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(vaeTiling = enabled) }
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = DreamColors.PeacockBlue)
                    )
                }
            }

            // Card 2: Resolution, Steps, Guidance Scale, Seed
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
                    text = "4–6 steps recommended for LCM SD 1.5 & SDXL Lightning",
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
                    text = "Keep 1.0–2.0 for LCM / Lightning smooth natural portraits",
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

            // Card 3: Built-in Zero-MB Offline Prompt Helper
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
                                text = "Built-in · 0 MB download · Instant DSLR detail boost",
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
            }

            // Card 4: Sampler, LoRA Strength, CPU Threads & Cloudinary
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
                            onClick = {
                                val matchingScheduler = if (method == "lcm") "lcm" else "sgm_uniform"
                                onUpdateSettings { it.copy(sampler = method, scheduler = matchingScheduler) }
                            },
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
                        text = "LoRA Strength (SD 1.5)",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = DreamColors.DeepInk
                    )
                    Text(
                        text = String.format("%.2f", s.loraStrength),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DreamColors.RoyalIndigo
                    )
                }
                Slider(
                    value = s.loraStrength,
                    onValueChange = { v ->
                        val snapped = (v * 20f).roundToInt() / 20f
                        onUpdateSettings { it.copy(loraStrength = snapped.coerceIn(0.4f, 1.0f)) }
                    },
                    valueRange = 0.4f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = DreamColors.RoyalIndigo,
                        activeTrackColor = DreamColors.RoyalIndigo
                    )
                )
                Text(
                    text = "0.80–0.85 keeps skin smooth without harsh over-sharpening.",
                    fontSize = 11.5.sp,
                    color = DreamColors.MutedInk
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "CPU Threads (fallback)",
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
