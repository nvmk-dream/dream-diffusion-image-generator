package com.dreamdiffusion.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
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
    onFixFace: (() -> Unit)? = null,
    onFaceSwap: (() -> Unit)? = null,
    faceSwapLabel: String = "Face Swap"
) {
    val clipboard = LocalClipboardManager.current
    var showControls by remember(item.id) { mutableStateOf(true) }
    var showInfoSheet by remember(item.id) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            ZoomableAsyncImageBox(
                model = File(item.filePath),
                contentDescription = item.prompt,
                contentScale = ContentScale.Fit,
                maxScale = 5f,
                showZoomHint = false,
                onSingleTap = {
                    if (showInfoSheet) {
                        showInfoSheet = false
                    } else {
                        showControls = !showControls
                    }
                },
                imageModifier = Modifier.fillMaxSize(),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("fullscreen_image_canvas")
            ) { scale, resetZoom ->
                // Translucent Floating Top Bar
                AnimatedVisibility(
                    visible = showControls,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xCC000000), Color.Transparent)
                                )
                            )
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.modelName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.width}×${item.height} · ${item.formattedElapsed()}",
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 11.5.sp
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (scale > 1.05f) {
                                Surface(
                                    onClick = resetZoom,
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0x88000000),
                                    border = BorderStroke(1.dp, Color(0x44FFFFFF))
                                ) {
                                    Text(
                                        text = "${String.format("%.1f", scale)}× Reset",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            IconButton(onClick = onToggleFavorite) {
                                Icon(
                                    imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (item.isFavorite) Color(0xFFFF4D6D) else Color.White
                                )
                            }
                            IconButton(onClick = { showInfoSheet = !showInfoSheet }) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = "Prompt Details",
                                    tint = if (showInfoSheet) Color(0xFF7DD3FC) else Color.White
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("fullscreen_close_button")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }
                    }
                }

                // Translucent Floating Bottom Bar + Collapsible Prompt Info
                AnimatedVisibility(
                    visible = showControls,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0xD8000000))
                                )
                            )
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (showInfoSheet) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xCC0F172A),
                                border = BorderStroke(1.dp, Color(0x44FFFFFF)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Steps ${item.steps} · CFG ${String.format("%.1f", item.cfgScale)} · Seed ${item.seed}",
                                            color = Color(0xFFBAE6FD),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(item.prompt))
                                                onCopiedToast("Prompt copied!")
                                            },
                                            modifier = Modifier.size(28.dp)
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
                                        text = remember(item.prompt) {
                                            buildHighlightedPrompt(
                                                text = item.prompt,
                                                bustColor = DreamColors.BustGreenOnDark
                                            )
                                        },
                                        color = Color.White.copy(alpha = 0.94f),
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp,
                                        maxLines = 6,
                                        overflow = TextOverflow.Ellipsis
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
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FullscreenOverlayActionPill(
                                icon = Icons.Filled.Download,
                                label = "Save",
                                onClick = onSave
                            )
                            FullscreenOverlayActionPill(
                                icon = Icons.Filled.Share,
                                label = "Share",
                                onClick = onShare
                            )
                            FullscreenOverlayActionPill(
                                icon = Icons.Filled.PhotoFilter,
                                label = "Img2Img",
                                tint = Color(0xFF67E8F9),
                                onClick = {
                                    onUseInImg2Img()
                                    onDismiss()
                                }
                            )
                            FullscreenOverlayActionPill(
                                icon = Icons.Filled.AutoAwesome,
                                label = "Reuse",
                                tint = Color(0xFFC4B5FD),
                                onClick = {
                                    onReusePrompt()
                                    onDismiss()
                                }
                            )
                            if (onFixFace != null) {
                                FullscreenOverlayActionPill(
                                    icon = Icons.Filled.FaceRetouchingNatural,
                                    label = "HD Fix",
                                    tint = Color(0xFF5EEAD4),
                                    modifier = Modifier.testTag("fullscreen_fix_face_button"),
                                    onClick = {
                                        onDismiss()
                                        onFixFace()
                                    }
                                )
                            }
                            if (onFaceSwap != null) {
                                FullscreenOverlayActionPill(
                                    icon = Icons.Filled.Face,
                                    label = faceSwapLabel,
                                    tint = Color(0xFFF9A8D4),
                                    modifier = Modifier.testTag("fullscreen_face_swap_button"),
                                    onClick = {
                                        onDismiss()
                                        onFaceSwap()
                                    }
                                )
                            }
                            FullscreenOverlayActionPill(
                                icon = if (item.cloudinaryUrl != null) Icons.Filled.CloudDone else Icons.Filled.CloudUpload,
                                label = if (item.cloudinaryUrl != null) "Backed up" else "Cloud",
                                tint = if (item.cloudinaryUrl != null) Color(0xFF6EE7B7) else Color(0xFF93C5FD),
                                isLoading = isUploadingCloud,
                                onClick = {
                                    if (item.cloudinaryUrl != null) {
                                        clipboard.setText(AnnotatedString(item.cloudinaryUrl))
                                        onCopiedToast("Cloudinary URL copied!")
                                    } else {
                                        onUploadCloud()
                                    }
                                }
                            )
                            FullscreenOverlayActionPill(
                                icon = Icons.Filled.Delete,
                                label = "Delete",
                                tint = Color(0xFFFCA5A5),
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
    }
}

@Composable
private fun FullscreenOverlayActionPill(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color(0x88111827),
        border = BorderStroke(1.dp, Color(0x3DFFFFFF)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = tint
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
