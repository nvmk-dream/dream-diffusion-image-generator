package com.dreamdiffusion.app.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dreamdiffusion.app.data.CloudFolderItem
import com.dreamdiffusion.app.faceswap.OnnxFaceModelDownloader
import com.dreamdiffusion.app.faceswap.OnnxSlot
import com.dreamdiffusion.app.ui.theme.DreamColors
import com.dreamdiffusion.app.vm.StudioUiState
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceSwapSetupSheet(
    visible: Boolean,
    ui: StudioUiState,
    onDismiss: () -> Unit,
    onToggleAutoFaceSwap: (Boolean) -> Unit,
    onSelectCharacter: (CloudFolderItem, String?) -> Unit,
    onRefreshAvatar: () -> Unit,
    onDownloadRecommended: () -> Unit,
    onDownloadSingle: (OnnxSlot) -> Unit,
    onCancelDownload: () -> Unit,
    onScanDownloads: () -> Unit,
    onImportFiles: (List<Uri>) -> Unit,
    onImportFolder: (Uri) -> Unit,
    onDeleteSlot: (OnnxSlot) -> Unit,
    onToggleMirror: (Boolean) -> Unit,
    onTogglePreferInswapper: (Boolean) -> Unit,
) {
    if (!visible) return

    val ctx = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val multiFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onImportFiles(uris)
    }
    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) onImportFolder(uri)
    }

    val missingMb = OnnxFaceModelDownloader.recommendedTotalMissingMb(ctx)
    val dl = ui.faceSwapDownloadState
    val activeChar = ui.faceSwapCharacters.firstOrNull { it.id == ui.settings.faceSwapCharId }
        ?: CloudFolderItem(ui.settings.faceSwapCharId, ui.settings.faceSwapCharName, "#EC4899", "கி")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF6FBFE),
        modifier = Modifier.testTag("face_swap_setup_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DreamColors.RoyalIndigo.copy(alpha = 0.12f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Face,
                                contentDescription = null,
                                tint = DreamColors.RoyalIndigo,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Character Face Swap (InSwapper)",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = when {
                                ui.isHostedFaceFusionAvailable -> "Connected to FaceFusion Main Page ✓"
                                ui.isFaceSwapReady -> "ONNX Pipeline Ready ✓"
                                else -> "Needs: ${ui.faceSwapMissingText}"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (ui.isHostedFaceFusionAvailable || ui.isFaceSwapReady) {
                                DreamColors.SuccessTeal
                            } else {
                                Color(0xFFB45309)
                            }
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = DreamColors.SlateInk
                    )
                }
            }

            // Auto-Swap Toggle Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (ui.settings.autoFaceSwap) {
                    DreamColors.RoyalIndigo.copy(alpha = 0.10f)
                } else {
                    Color.White
                },
                border = BorderStroke(
                    1.dp,
                    if (ui.settings.autoFaceSwap) DreamColors.RoyalIndigo else Color(0xFFCBE4EE)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto Face Swap on Generate",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DreamColors.DeepInk
                        )
                        Text(
                            text = if (ui.isHostedFaceFusionAvailable) {
                                "Opens FaceFusion Main Page with ${activeChar.name}'s face after generation"
                            } else {
                                "Automatically swaps ${activeChar.name}'s face right after generation"
                            },
                            fontSize = 11.5.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                    Switch(
                        checked = ui.settings.autoFaceSwap,
                        onCheckedChange = onToggleAutoFaceSwap,
                        colors = SwitchDefaults.colors(checkedTrackColor = DreamColors.RoyalIndigo)
                    )
                }
            }

            // Section 1: Cloudinary Character Photo Picker
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFD5EAF3)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0F2F7))
                                .border(2.dp, DreamColors.RoyalIndigo.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val avatarModel: Any? = ui.faceSwapAvatarPath?.let { File(it) }
                                ?: ui.settings.faceSwapAvatarUrl.takeIf { it.startsWith("http") }
                            if (avatarModel != null) {
                                AsyncImage(
                                    model = avatarModel,
                                    contentDescription = activeChar.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = activeChar.letter,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DreamColors.RoyalIndigo
                                )
                            }
                            if (ui.isLoadingFaceSwapAvatar) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0x88FFFFFF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = DreamColors.RoyalIndigo,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeChar.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = DreamColors.DeepInk
                            )
                            Text(
                                text = if (ui.faceSwapAvatarPath != null) {
                                    "Cloudinary face cached offline ✓"
                                } else if (ui.isLoadingFaceSwapAvatar) {
                                    "Fetching Cloudinary photo…"
                                } else {
                                    "Tap refresh to fetch Cloudinary photo"
                                },
                                fontSize = 11.5.sp,
                                color = if (ui.faceSwapAvatarPath != null) DreamColors.SuccessTeal else DreamColors.MutedInk
                            )
                        }
                        IconButton(
                            onClick = onRefreshAvatar,
                            enabled = !ui.isLoadingFaceSwapAvatar
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Refresh character photo",
                                tint = DreamColors.PeacockBlue
                            )
                        }
                    }

                    if (ui.faceSwapAvatarChoices.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ui.faceSwapAvatarChoices.forEach { slot ->
                                val selected = ui.settings.faceSwapAvatarUrl == slot.url
                                Surface(
                                    onClick = { onSelectCharacter(activeChar, slot.url) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) DreamColors.PeacockBlue else Color(0xFFF1F8FC),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) DreamColors.PeacockBlue else Color(0xFFCBE4EE)
                                    )
                                ) {
                                    Text(
                                        text = "${slot.label} Photo",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else DreamColors.SlateInk,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Select Character (Cloudinary)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DreamColors.SlateInk
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(ui.faceSwapCharacters, key = { it.id }) { charItem ->
                            val isSelected = charItem.id == ui.settings.faceSwapCharId
                            Surface(
                                onClick = { onSelectCharacter(charItem, null) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) DreamColors.RoyalIndigo else Color(0xFFF3F8FB),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) DreamColors.RoyalIndigo else Color(0xFFCBE4EE)
                                ),
                                modifier = Modifier.testTag("faceswap_char_chip_${charItem.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = charItem.name,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else DreamColors.DeepInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: InSwapper / ONNX Model Pack
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFD5EAF3)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "InSwapper ONNX Models (Same as FaceFusion Mobile)",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = DreamColors.DeepInk
                    )

                    if (dl.running) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, DreamColors.RoyalIndigo.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val doneMb = dl.doneBytes / (1024f * 1024f)
                                val totalMb = (dl.totalBytes / (1024f * 1024f)).coerceAtLeast(1f)
                                val pct = (dl.progress * 100f).toInt().coerceIn(0, 100)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${dl.fileIndex}/${dl.fileCount} · ${dl.currentLabel}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DreamColors.DeepInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$pct%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DreamColors.RoyalIndigo
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { dl.progress },
                                    color = DreamColors.RoyalIndigo,
                                    trackColor = Color(0xFFDCEEF5),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${String.format("%.1f", doneMb)} / ${String.format("%.1f", totalMb)} MB",
                                        fontSize = 11.sp,
                                        color = DreamColors.MutedInk
                                    )
                                    OutlinedButton(
                                        onClick = onCancelDownload,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Cancel", fontSize = 11.5.sp, color = DreamColors.DangerRed)
                                    }
                                }
                            }
                        }
                    } else if (missingMb > 0) {
                        Button(
                            onClick = onDownloadRecommended,
                            colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("download_inswapper_pack_button")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "1-Tap Download InSwapper Pack (~$missingMb MB)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    // Scan Downloads + Import .onnx + Import Folder
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onScanDownloads,
                            enabled = !dl.running && !ui.isImportingFaceSwapModels,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("scan_downloads_onnx_button")
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Scan Downloads", fontSize = 11.5.sp)
                        }
                        OutlinedButton(
                            onClick = { multiFilePicker.launch(arrayOf("*/*")) },
                            enabled = !dl.running && !ui.isImportingFaceSwapModels,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("import_onnx_files_button")
                        ) {
                            Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Import .onnx", fontSize = 11.5.sp)
                        }
                        OutlinedButton(
                            onClick = { folderPicker.launch(null) },
                            enabled = !dl.running && !ui.isImportingFaceSwapModels,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("import_onnx_folder_button")
                        ) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Import Folder", fontSize = 11.5.sp)
                        }
                    }

                    // Mirror + Engine Preference row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Use hf-mirror.com (if HuggingFace slow)",
                            fontSize = 11.5.sp,
                            color = DreamColors.SlateInk
                        )
                        Switch(
                            checked = ui.settings.faceSwapUseMirror,
                            onCheckedChange = onToggleMirror,
                            modifier = Modifier.scale(0.75f)
                        )
                    }

                    val hasHyperSwap = ui.faceSwapSlots.any { it.slot == OnnxSlot.HYPERSWAP && it.valid }
                    val hasInswapper = ui.faceSwapSlots.any { it.slot == OnnxSlot.INSWAPPER && it.valid }
                    if (hasHyperSwap && hasInswapper) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Swapper:", fontSize = 11.5.sp, color = DreamColors.MutedInk)
                            Surface(
                                onClick = { onTogglePreferInswapper(true) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (ui.settings.faceSwapPreferInswapper) DreamColors.RoyalIndigo else Color(0xFFF1F5F9)
                            ) {
                                Text(
                                    text = "InSwapper 128",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (ui.settings.faceSwapPreferInswapper) Color.White else DreamColors.SlateInk,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                onClick = { onTogglePreferInswapper(false) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (!ui.settings.faceSwapPreferInswapper) DreamColors.RoyalIndigo else Color(0xFFF1F5F9)
                            ) {
                                Text(
                                    text = "HyperSwap 256",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (!ui.settings.faceSwapPreferInswapper) Color.White else DreamColors.SlateInk,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Slot list
                    ui.faceSwapSlots.forEach { info ->
                        val spec = OnnxFaceModelDownloader.specFor(info.slot)
                        val isSlotDownloading = dl.running && dl.currentSlot == info.slot
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF7FBFD),
                            border = BorderStroke(
                                0.8.dp,
                                if (info.valid) DreamColors.SuccessTeal.copy(alpha = 0.5f) else Color(0xFFDCEEF5)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = info.slot.label,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DreamColors.DeepInk
                                    )
                                    Text(
                                        text = if (info.valid) {
                                            "Ready ✓ · ${info.actualFileName} (${info.bytes / (1024 * 1024)} MB)"
                                        } else {
                                            spec.summary
                                        },
                                        fontSize = 11.sp,
                                        color = if (info.valid) DreamColors.SuccessTeal else DreamColors.MutedInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (info.valid) {
                                    IconButton(
                                        onClick = { onDeleteSlot(info.slot) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete ${info.slot.label}",
                                            tint = DreamColors.DangerRed,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = { onDownloadSingle(info.slot) },
                                        enabled = !dl.running,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        if (isSlotDownloading) {
                                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.Download,
                                                contentDescription = "Download ${info.slot.label}",
                                                tint = DreamColors.RoyalIndigo,
                                                modifier = Modifier.size(18.dp)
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
}
