package com.dreamdiffusion.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.dreamdiffusion.app.R
import com.dreamdiffusion.app.data.GalleryItem
import com.dreamdiffusion.app.ui.theme.DreamColors
import java.io.File

@Composable
fun PeacockWallpaperBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_peacock_wallpaper),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x73F4FBFE),
                            DreamColors.WallpaperScrim,
                            Color(0x66EAF6FA)
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    goldAccentBorder: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = if (goldAccentBorder) {
        Brush.linearGradient(listOf(Color(0xE6FFFFFF), DreamColors.SoftGoldBorder, Color(0xCCBEE9F4)))
    } else {
        Brush.linearGradient(listOf(Color(0xE6FFFFFF), Color(0x99D8EEF5)))
    }
    Surface(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = Color(0x24084C61),
                spotColor = Color(0x28084C61)
            )
            .border(1.2.dp, borderBrush, shape)
            .clip(shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = shape,
        color = DreamColors.GlassSurface,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SparkleGenerateButton(
    isLoadingModel: Boolean,
    isGenerating: Boolean,
    statusLabel: String,
    elapsedSec: Int,
    onGenerate: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    val busy = isGenerating || isLoadingModel
    val gradient = if (isGenerating) {
        Brush.horizontalGradient(listOf(Color(0xFF3B49DF), Color(0xFF0E7490)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF5B5CF6), Color(0xFF4B6EF5), Color(0xFF0891B2)))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .shadow(10.dp, shape, spotColor = Color(0x554B56E8))
                .clip(shape)
                .background(gradient)
                .border(1.dp, Color(0x66FFFFFF), shape)
                .clickable(enabled = !busy, onClick = onGenerate)
                .testTag("generate_button"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.4.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    val timeText = if (isGenerating && elapsedSec > 0) {
                        val m = elapsedSec / 60
                        val s = elapsedSec % 60
                        if (m > 0) " (${m}:${String.format("%02d", s)})" else " (${s}s)"
                    } else ""
                    Text(
                        text = (statusLabel.ifBlank { "Getting the model ready…" }) + timeText,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Generate",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp,
                        letterSpacing = 0.2.sp
                    )
                }
            }
        }

        if (isGenerating) {
            Surface(
                onClick = onCancel,
                shape = CircleShape,
                color = DreamColors.DangerSoft,
                border = BorderStroke(1.dp, DreamColors.DangerRed.copy(alpha = 0.4f)),
                modifier = Modifier
                    .size(56.dp)
                    .testTag("cancel_generate_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = "Stop generation",
                        tint = DreamColors.DangerRed,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ActionChipButton(
    icon: ImageVector,
    label: String,
    tint: Color = DreamColors.DeepInk,
    containerColor: Color = Color(0xCCFFFFFF),
    isLoading: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, Color(0xB3DCEEF5)),
        modifier = modifier.height(42.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = tint,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ZoomableAsyncImageBox(
    model: Any,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    maxScale: Float = 5f,
    showZoomHint: Boolean = true,
    onSingleTap: (() -> Unit)? = null,
    onZoomChanged: ((Float) -> Unit)? = null,
    overlayContent: @Composable BoxScope.(scale: Float, resetZoom: () -> Unit) -> Unit = { _, _ -> }
) {
    var scale by remember(model) { mutableFloatStateOf(1f) }
    var offset by remember(model) { mutableStateOf(Offset.Zero) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    fun clampOffset(raw: Offset, targetScale: Float): Offset {
        if (targetScale <= 1.01f) return Offset.Zero
        val maxX = ((boxSize.width * (targetScale - 1f)) / 2f).coerceAtLeast(0f)
        val maxY = ((boxSize.height * (targetScale - 1f)) / 2f).coerceAtLeast(0f)
        return Offset(raw.x.coerceIn(-maxX, maxX), raw.y.coerceIn(-maxY, maxY))
    }

    val resetZoom: () -> Unit = {
        scale = 1f
        offset = Offset.Zero
        onZoomChanged?.invoke(1f)
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { boxSize = it }
            .pointerInput(model, maxScale) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pointers = event.changes.count { it.pressed }
                        val zoom = event.calculateZoom()
                        val pan = event.calculatePan()
                        if (pointers >= 2 || scale > 1.01f) {
                            val nextScale = (scale * zoom).coerceIn(1f, maxScale)
                            val nextOffset = if (nextScale <= 1.01f) {
                                Offset.Zero
                            } else {
                                clampOffset(offset + pan, nextScale)
                            }
                            if (nextScale != scale || nextOffset != offset) {
                                scale = nextScale
                                offset = nextOffset
                                onZoomChanged?.invoke(nextScale)
                            }
                            event.changes.forEach { if (it.pressed) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .pointerInput(model, onSingleTap) {
                detectTapGestures(
                    onTap = {
                        if (scale > 1.05f && onSingleTap == null) {
                            resetZoom()
                        } else {
                            onSingleTap?.invoke()
                        }
                    },
                    onDoubleTap = { tapPos ->
                        if (scale > 1.05f) {
                            resetZoom()
                        } else {
                            val targetScale = 2.4f.coerceAtMost(maxScale)
                            val center = Offset(boxSize.width / 2f, boxSize.height / 2f)
                            val focalShift = (center - tapPos) * (targetScale - 1f)
                            scale = targetScale
                            offset = clampOffset(focalShift, targetScale)
                            onZoomChanged?.invoke(targetScale)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = imageModifier.graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                translationX = offset.x,
                translationY = offset.y
            )
        )

        if (showZoomHint) {
            if (scale > 1.05f) {
                Surface(
                    onClick = resetZoom,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xAA000000),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "Reset zoom",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${String.format(java.util.Locale.US, "%.1f", scale)}× · Reset",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0x77000000),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ZoomIn,
                            contentDescription = "Pinch to zoom",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Pinch / 2× tap zoom",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        overlayContent(scale, resetZoom)
    }
}

@Composable
fun FullscreenImageDialog(
    item: GalleryItem,
    isUploadingCloud: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onUploadCloud: () -> Unit,
    onUseInImg2Img: () -> Unit,
    onReusePrompt: () -> Unit,
    onDelete: () -> Unit,
    onCopiedToast: (String) -> Unit,
    onFixFace: (() -> Unit)? = null
) {
    val clipboard = LocalClipboardManager.current
    var zoomScale by remember { mutableFloatStateOf(1f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF00A1420))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState(), enabled = zoomScale <= 1.02f)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${item.modelName} · ${item.width}×${item.height}",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Row {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (item.isFavorite) Color(0xFFFF4D6D) else Color.White
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                ZoomableAsyncImageBox(
                    model = File(item.filePath),
                    contentDescription = item.prompt,
                    contentScale = ContentScale.Fit,
                    maxScale = 5f,
                    onZoomChanged = { zoomScale = it },
                    imageModifier = Modifier.fillMaxWidth(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF111E2E))
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionChipButton(
                        icon = Icons.Filled.Download,
                        label = "Save",
                        onClick = onSave,
                        modifier = Modifier.weight(1f)
                    )
                    ActionChipButton(
                        icon = Icons.Filled.Share,
                        label = "Share",
                        onClick = onShare,
                        modifier = Modifier.weight(1f)
                    )
                    ActionChipButton(
                        icon = if (item.cloudinaryUrl != null) Icons.Filled.CloudDone else Icons.Filled.CloudUpload,
                        label = if (item.cloudinaryUrl != null) "Backed up" else "Cloud",
                        tint = if (item.cloudinaryUrl != null) DreamColors.SuccessTeal else DreamColors.CloudBlue,
                        isLoading = isUploadingCloud,
                        onClick = {
                            if (item.cloudinaryUrl != null) {
                                clipboard.setText(AnnotatedString(item.cloudinaryUrl))
                                onCopiedToast("Cloudinary URL copied!")
                            } else {
                                onUploadCloud()
                            }
                        },
                        modifier = Modifier.weight(1.1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onUseInImg2Img()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DreamColors.PeacockBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PhotoFilter, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Use in Img2Img", fontSize = 13.sp)
                    }
                    Button(
                        onClick = {
                            onReusePrompt()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DreamColors.RoyalIndigo),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reuse Prompt", fontSize = 13.sp)
                    }
                }

                if (onFixFace != null) {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onDismiss()
                            onFixFace()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fullscreen_fix_face_button")
                    ) {
                        Icon(Icons.Filled.FaceRetouchingNatural, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Fix Face & Hands (HD Pass)", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0x26FFFFFF),
                    border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Done in ${item.formattedElapsed()} · Steps ${item.steps} · CFG ${String.format("%.1f", item.cfgScale)} · Seed ${item.seed}",
                                color = Color(0xFFBAE6FD),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(item.prompt))
                                    onCopiedToast("Prompt copied!")
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ContentCopy,
                                    contentDescription = "Copy prompt",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.prompt,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        if (item.cloudinaryUrl != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Cloud: ${item.cloudinaryUrl}",
                                color = Color(0xFF6EE7B7),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable {
                                    clipboard.setText(AnnotatedString(item.cloudinaryUrl))
                                    onCopiedToast("Cloudinary URL copied!")
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    ActionChipButton(
                        icon = Icons.Filled.Delete,
                        label = "Delete Image",
                        tint = DreamColors.DangerRed,
                        containerColor = DreamColors.DangerSoft,
                        onClick = {
                            onDelete()
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}
