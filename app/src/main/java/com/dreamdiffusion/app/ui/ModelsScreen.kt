package com.dreamdiffusion.app.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dreamdiffusion.app.data.DownloadState
import com.dreamdiffusion.app.data.ModelCatalog
import com.dreamdiffusion.app.data.SdModelSpec
import com.dreamdiffusion.app.ui.components.GlassCard
import com.dreamdiffusion.app.ui.theme.DreamColors
import com.dreamdiffusion.app.vm.StudioUiState

@Composable
fun ModelsScreen(
    ui: StudioUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSelectModel: (String) -> Unit,
    onStartDownload: (SdModelSpec) -> Unit,
    onPauseDownload: () -> Unit,
    onDeleteModel: (SdModelSpec) -> Unit,
    onImportLocalModel: (android.net.Uri) -> Unit
) {
    BackHandler(onBack = onBack)

    var armedDeleteId by remember { mutableStateOf<String?>(null) }
    var confirmDeleteSpec by remember { mutableStateOf<SdModelSpec?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportLocalModel(uri)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top App Bar (Image 2 exact style + Import local .gguf)
        Surface(
            color = DreamColors.GlassSurfaceStrong,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("models_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = DreamColors.DeepInk
                    )
                }
                Text(
                    text = "Models",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DreamColors.DeepInk,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { filePicker.launch(arrayOf("*/*")) },
                    enabled = !ui.isImportingModel,
                    modifier = Modifier.testTag("import_local_model_button")
                ) {
                    if (ui.isImportingModel) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.FolderOpen,
                            contentDescription = "Import local QNN/MNN .zip model",
                            tint = DreamColors.DeepInk
                        )
                    }
                }
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("refresh_models_button")) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh models",
                        tint = DreamColors.DeepInk
                    )
                }
            }
        }

        // Active Download / Paused Resumable Banner
        val ds = ui.downloadState
        if (ds is DownloadState.Running) {
            val p = ds.progress
            val pct = (p.fraction * 100f).toInt().coerceIn(0, 100)
            val speedMb = p.speedBytesPerSec / (1024.0 * 1024.0)
            GlassCard(
                goldAccentBorder = true,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${p.modelName} · $pct%",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = if (p.isRetrying) {
                                "Reconnecting automatically… progress preserved!"
                            } else {
                                "${p.stepLabel} · ${ModelCatalog.formatSize(p.downloadedBytes)} / ${ModelCatalog.formatSize(p.totalBytes)} · ${String.format("%.1f", speedMb)} MB/s"
                            },
                            fontSize = 11.5.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                    Surface(
                        onClick = onPauseDownload,
                        shape = CircleShape,
                        color = DreamColors.SoftLavender,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("pause_download_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Pause, contentDescription = "Pause download", tint = DreamColors.RoyalIndigo)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { p.fraction },
                    color = DreamColors.RoyalIndigo,
                    trackColor = Color(0xFFDCEEF5),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        } else if (ds is DownloadState.Failed) {
            GlassCard(
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = ds.message,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = DreamColors.DangerRed
                )
            }
        }

        // 2-Column Visual Model Cards (Mindix Image 2 + Video 5 exact behavior)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(ui.models, key = { it.id }) { spec ->
                val isDownloaded = spec.id in ui.downloadedIds
                val isSelected = ui.settings.selectedModelId == spec.id
                val isArmedDelete = armedDeleteId == spec.id
                val runningProgress = (ui.downloadState as? DownloadState.Running)?.progress?.takeIf { it.modelId == spec.id }
                val partialBytes = ui.partialBytesMap[spec.id] ?: 0L
                val missingPack = ui.fastPackMissingMap[spec.id]

                ModelVisualCard(
                    spec = spec,
                    isDownloaded = isDownloaded,
                    isSelected = isSelected,
                    isArmedDelete = isArmedDelete,
                    downloadFraction = runningProgress?.fraction,
                    partialBytes = partialBytes,
                    missingPackLabel = missingPack,
                    onUpgradePack = { onStartDownload(spec) },
                    onCardClick = {
                        when {
                            runningProgress != null -> onPauseDownload()
                            !isDownloaded -> onStartDownload(spec)
                            isSelected -> {
                                // Exact Mindix video 5 interaction: tapping active downloaded card toggles trash icon
                                armedDeleteId = if (isArmedDelete) null else spec.id
                            }
                            else -> {
                                armedDeleteId = null
                                onSelectModel(spec.id)
                            }
                        }
                    },
                    onBadgeClick = {
                        if (isArmedDelete) {
                            confirmDeleteSpec = spec
                        } else if (isDownloaded) {
                            onSelectModel(spec.id)
                        }
                    }
                )
            }
        }

        // Storage Footer
        Surface(
            color = DreamColors.GlassSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Resumable HTTP Range downloads · Safe to switch apps",
                    fontSize = 11.sp,
                    color = DreamColors.MutedInk,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Used: ${ModelCatalog.formatSize(ui.storageUsedBytes)}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = DreamColors.DeepInk
                )
            }
        }
    }

    confirmDeleteSpec?.let { spec ->
        AlertDialog(
            onDismissRequest = { confirmDeleteSpec = null },
            title = { Text("Delete ${spec.name}?") },
            text = { Text("This frees up ${spec.sizeLabel} of device storage. You can re-download anytime.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteModel(spec)
                        armedDeleteId = null
                        confirmDeleteSpec = null
                    }
                ) {
                    Text("Delete", color = DreamColors.DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteSpec = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ModelVisualCard(
    spec: SdModelSpec,
    isDownloaded: Boolean,
    isSelected: Boolean,
    isArmedDelete: Boolean,
    downloadFraction: Float?,
    partialBytes: Long,
    missingPackLabel: String?,
    onUpgradePack: () -> Unit,
    onCardClick: () -> Unit,
    onBadgeClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val borderColor = when {
        isArmedDelete -> DreamColors.DangerRed
        isSelected && isDownloaded -> DreamColors.RoyalIndigo
        else -> DreamColors.GlassBorder
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.84f)
            .shadow(8.dp, shape, spotColor = Color(0x36084C61))
            .clip(shape)
            .border(if (isSelected && isDownloaded) 2.5.dp else 1.2.dp, borderColor, shape)
            .clickable(onClick = onCardClick)
            .testTag("model_card_${spec.id}")
    ) {
        Image(
            painter = painterResource(spec.thumbRes),
            contentDescription = spec.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dim overlay if not yet downloaded
        if (!isDownloaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66061320))
            )
        }

        // Bottom readable scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xCC07131E), Color(0xEE07131E))
                    )
                )
        )

        // Center progress overlay while downloading Fast Pack update for an already-downloaded model
        if (isDownloaded && downloadFraction != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 24.dp)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xCCFFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { downloadFraction },
                    color = DreamColors.RoyalIndigo,
                    strokeWidth = 4.dp,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "${(downloadFraction * 100).toInt()}%",
                    color = DreamColors.DeepInk,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (isDownloaded && missingPackLabel != null) {
            Surface(
                onClick = onUpgradePack,
                shape = RoundedCornerShape(12.dp),
                color = Color(0xE6FEF3C7),
                border = BorderStroke(1.dp, DreamColors.RoyalGold),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 18.dp)
            ) {
                Text(
                    text = "⚡ Fast Pack $missingPackLabel",
                    color = Color(0xFF78350F),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // Top-left Size badge (when downloaded)
        if (isDownloaded) {
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = Color(0x99000000),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = spec.sizeLabel,
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // Top-right Checkmark OR Trash delete toggle (when downloaded)
        if (isDownloaded && (isSelected || isArmedDelete)) {
            Surface(
                onClick = onBadgeClick,
                shape = CircleShape,
                color = if (isArmedDelete) DreamColors.DangerRed else DreamColors.RoyalIndigo,
                border = BorderStroke(1.5.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isArmedDelete) Icons.Filled.Delete else Icons.Filled.Check,
                        contentDescription = if (isArmedDelete) "Delete model" else "Selected model",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Center Download / Progress Circle (when NOT downloaded)
        if (!isDownloaded) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Color(0x88FFFFFF))
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (downloadFraction != null) {
                        CircularProgressIndicator(
                            progress = { downloadFraction },
                            color = DreamColors.RoyalIndigo,
                            trackColor = Color.White.copy(alpha = 0.45f),
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = "${(downloadFraction * 100).toInt()}%",
                            color = DreamColors.DeepInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = "Download ${spec.name}",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when {
                        downloadFraction != null -> "Tap to pause"
                        partialBytes > 1_000_000L -> "Resume (${ModelCatalog.formatSize(partialBytes)})"
                        else -> spec.sizeLabel
                    },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Bottom Name + Subtitle
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = spec.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isArmedDelete) "Tap red trash to delete" else spec.subtitle,
                color = if (isArmedDelete) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.85f),
                fontSize = 11.5.sp,
                lineHeight = 14.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
