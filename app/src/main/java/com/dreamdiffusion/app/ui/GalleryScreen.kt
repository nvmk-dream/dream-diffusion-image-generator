package com.dreamdiffusion.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dreamdiffusion.app.data.GalleryItem
import com.dreamdiffusion.app.ui.components.FullscreenImageDialog
import com.dreamdiffusion.app.ui.components.GlassCard
import com.dreamdiffusion.app.ui.theme.DreamColors
import com.dreamdiffusion.app.vm.StudioUiState
import java.io.File

@Composable
fun GalleryScreen(
    ui: StudioUiState,
    onToggleFavorite: (String) -> Unit,
    onDelete: (String) -> Unit,
    onSave: (GalleryItem) -> Unit,
    onShare: (GalleryItem) -> Unit,
    onUploadCloud: (GalleryItem) -> Unit,
    onUseInImg2Img: (GalleryItem) -> Unit,
    onReusePrompt: (String) -> Unit,
    onFixFace: (GalleryItem) -> Unit,
    onFaceSwap: (GalleryItem) -> Unit = {},
    onToast: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var openedItem by remember { mutableStateOf<GalleryItem?>(null) }
    var pendingDelete by remember { mutableStateOf<GalleryItem?>(null) }

    val items = remember(ui.gallery, selectedTab) {
        if (selectedTab == 0) ui.gallery else ui.gallery.filter { it.isFavorite }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Glass Top Header matching Image 4
        Surface(
            color = DreamColors.GlassSurfaceStrong,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "Gallery (${ui.gallery.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DreamColors.DeepInk,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = DreamColors.RoyalIndigo,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = DreamColors.RoyalIndigo,
                            height = 2.5.dp
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.testTag("gallery_tab_all"),
                        text = {
                            Text(
                                "All",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == 0) DreamColors.RoyalIndigo else DreamColors.SlateInk
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.testTag("gallery_tab_favorites"),
                        text = {
                            Text(
                                "Favorites",
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == 1) DreamColors.RoyalIndigo else DreamColors.SlateInk
                            )
                        }
                    )
                }
            }
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(28.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = DreamColors.PeacockBlue,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (selectedTab == 0) "No images yet" else "No favorites yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = DreamColors.DeepInk
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (selectedTab == 0) {
                                "Generated offline images will appear here automatically."
                            } else {
                                "Tap the heart icon on any image to save it to Favorites."
                            },
                            fontSize = 13.sp,
                            color = DreamColors.MutedInk
                        )
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { item ->
                    GalleryGridCard(
                        item = item,
                        onOpen = { openedItem = item },
                        onToggleFav = { onToggleFavorite(item.id) },
                        onRequestDelete = { pendingDelete = item }
                    )
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete image?") },
            text = { Text("This will permanently remove the image from app gallery.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(target.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = DreamColors.DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    openedItem?.let { item ->
        val fresh = ui.gallery.firstOrNull { it.id == item.id } ?: item
        FullscreenImageDialog(
            item = fresh,
            isUploadingCloud = fresh.id in ui.uploadingCloudIds,
            onDismiss = { openedItem = null },
            onToggleFavorite = { onToggleFavorite(fresh.id) },
            onSave = { onSave(fresh) },
            onShare = { onShare(fresh) },
            onUploadCloud = { onUploadCloud(fresh) },
            onUseInImg2Img = { onUseInImg2Img(fresh) },
            onReusePrompt = { onReusePrompt(fresh.prompt) },
            onDelete = { onDelete(fresh.id) },
            onCopiedToast = onToast,
            onFixFace = { onFixFace(fresh) },
            onFaceSwap = { onFaceSwap(fresh) },
            faceSwapLabel = ui.settings.faceSwapCharName
        )
    }
}

@Composable
private fun GalleryGridCard(
    item: GalleryItem,
    onOpen: () -> Unit,
    onToggleFav: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(6.dp, shape, spotColor = Color(0x33084C61))
            .clip(shape)
            .background(Color.White)
            .clickable(onClick = onOpen)
            .testTag("gallery_card_${item.id}")
    ) {
        AsyncImage(
            model = File(item.filePath),
            contentDescription = item.prompt,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Top-left Favorite Heart circle (exact Image 4 style)
        Surface(
            onClick = onToggleFav,
            shape = CircleShape,
            color = Color(0x8A000000),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (item.isFavorite) Color(0xFFFF4D6D) else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Top-right soft red Delete Trash circle (exact Image 4 style)
        Surface(
            onClick = onRequestDelete,
            shape = CircleShape,
            color = DreamColors.DangerSoft,
            border = BorderStroke(1.dp, Color(0x66FFFFFF)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFF7F1D1D),
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // Bottom-left timestamp pill (exact Image 4 style) + optional Cloud badge bottom-right
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xC9FFFFFF)
            ) {
                Text(
                    text = item.formattedTimestamp(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DreamColors.DeepInk,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            if (item.cloudinaryUrl != null) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xE60D9488),
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = "Backed up to Cloudinary",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
