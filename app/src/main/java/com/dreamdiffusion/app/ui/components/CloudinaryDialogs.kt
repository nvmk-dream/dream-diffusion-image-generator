package com.dreamdiffusion.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.dreamdiffusion.app.data.CloudFolderItem
import com.dreamdiffusion.app.data.CloudPhotoItem
import com.dreamdiffusion.app.data.CloudStyleItem
import com.dreamdiffusion.app.data.CloudinaryBrowserRepository
import com.dreamdiffusion.app.data.CloudinaryUploader
import com.dreamdiffusion.app.data.SavedAvatarShortcut
import com.dreamdiffusion.app.ui.theme.DreamColors
import kotlinx.coroutines.launch

private enum class CloudPickStep { CHARACTERS, STYLES, PHOTOS }
private enum class CloudSaveStep { FOLDERS, STYLES }

private fun parseCloudHex(hex: String): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex.trim()))
    }.getOrDefault(DreamColors.CloudBlue)
}

@Composable
fun CloudinaryPickerDialog(
    visible: Boolean,
    title: String = "Cloudinary Photo",
    onDismiss: () -> Unit,
    onSelectUrl: (String) -> Unit,
) {
    if (!visible) return

    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf(CloudPickStep.CHARACTERS) }
    var characters by remember { mutableStateOf<List<CloudFolderItem>>(emptyList()) }
    var styles by remember { mutableStateOf(CloudinaryBrowserRepository.defaultStyles) }
    var selectedChar by remember { mutableStateOf<CloudFolderItem?>(null) }
    var savedAvatars by remember { mutableStateOf<List<SavedAvatarShortcut>>(emptyList()) }
    var currentFolderPath by remember { mutableStateOf("") }
    var currentFolderLabel by remember { mutableStateOf("") }
    var photos by remember { mutableStateOf<List<CloudPhotoItem>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    fun loadCharacters() {
        scope.launch {
            loading = true
            characters = CloudinaryBrowserRepository.fetchCharacters()
            styles = CloudinaryBrowserRepository.fetchPhotoStyles()
            loading = false
        }
    }

    fun openFolder(folder: String, label: String) {
        currentFolderPath = folder
        currentFolderLabel = label
        step = CloudPickStep.PHOTOS
        scope.launch {
            loading = true
            photos = CloudinaryBrowserRepository.listImages(folder)
            loading = false
        }
    }

    fun openCharacter(item: CloudFolderItem) {
        selectedChar = item
        if (item.flatFolderPath != null) {
            openFolder(item.flatFolderPath, item.name)
            return
        }
        savedAvatars = emptyList()
        step = CloudPickStep.STYLES
        scope.launch {
            savedAvatars = CloudinaryBrowserRepository.fetchSavedAvatars(item.id)
        }
    }

    LaunchedEffect(visible) {
        if (visible && characters.isEmpty()) {
            loadCharacters()
        }
    }

    val filteredChars = remember(characters, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) characters
        else characters.filter { it.name.lowercase().contains(q) || it.id.lowercase().contains(q) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF0F172A),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, DreamColors.CloudBlue.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.84f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (step != CloudPickStep.CHARACTERS) {
                        IconButton(
                            onClick = {
                                when (step) {
                                    CloudPickStep.PHOTOS -> {
                                        if (selectedChar?.flatFolderPath != null) {
                                            selectedChar = null
                                            step = CloudPickStep.CHARACTERS
                                        } else {
                                            step = CloudPickStep.STYLES
                                        }
                                    }
                                    CloudPickStep.STYLES -> {
                                        selectedChar = null
                                        step = CloudPickStep.CHARACTERS
                                    }
                                    else -> Unit
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    } else {
                        Icon(Icons.Filled.Cloud, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(22.dp))
                    }

                    Column(Modifier.weight(1f)) {
                        Text(
                            text = when (step) {
                                CloudPickStep.CHARACTERS -> title
                                CloudPickStep.STYLES -> selectedChar?.name ?: title
                                CloudPickStep.PHOTOS -> currentFolderLabel
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when (step) {
                                CloudPickStep.CHARACTERS -> "Cloudinary • Select folder or character"
                                CloudPickStep.STYLES -> "Select Avatar or Style folder"
                                CloudPickStep.PHOTOS -> "$currentFolderPath (${photos.size})"
                            },
                            fontSize = 11.5.sp,
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = {
                            when (step) {
                                CloudPickStep.CHARACTERS -> loadCharacters()
                                CloudPickStep.STYLES -> selectedChar?.let { openCharacter(it) }
                                CloudPickStep.PHOTOS -> openFolder(currentFolderPath, currentFolderLabel)
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = Color(0xFF38BDF8), modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color(0xFFCBD5E1), modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(Modifier.height(10.dp))

                when (step) {
                    CloudPickStep.CHARACTERS -> {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(CloudinaryBrowserRepository.quickFolders) { qf ->
                                val accent = parseCloudHex(qf.colorHex)
                                Surface(
                                    color = accent.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                                    modifier = Modifier.clickable { openCharacter(qf) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.Folder, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                        Text(qf.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text("Search AI Girl...", color = Color(0xFF64748B)) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color(0xFF94A3B8)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(10.dp))

                        if (loading && characters.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color(0xFF38BDF8))
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredChars, key = { it.id }) { ch ->
                                    val c = parseCloudHex(ch.colorHex)
                                    Surface(
                                        color = Color(0xFF1E293B),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, Color(0xFF334155)),
                                        modifier = Modifier.clickable { openCharacter(ch) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(c.copy(alpha = 0.25f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(ch.letter, color = c, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            }
                                            Text(
                                                ch.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CloudPickStep.STYLES -> {
                        val ch = selectedChar
                        if (savedAvatars.isNotEmpty()) {
                            Text(
                                "Saved Avatars (1-Tap)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8)
                            )
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(savedAvatars) { av ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(74.dp)
                                            .clickable {
                                                onSelectUrl(av.url)
                                                onDismiss()
                                            }
                                    ) {
                                        AsyncImage(
                                            model = CloudinaryBrowserRepository.toThumbUrl(av.url, 240),
                                            contentDescription = av.label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFF1E293B))
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(av.label, fontSize = 11.sp, color = Color.White, maxLines = 1)
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                        }

                        Text(
                            "Photo Style Folders",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(Modifier.height(8.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(styles, key = { it.id }) { st ->
                                Surface(
                                    color = Color(0xFF1E293B),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.45f)),
                                    modifier = Modifier.clickable {
                                        if (ch != null) {
                                            openFolder("my-girls/${ch.id}/${st.folderName}", "${ch.name} • ${st.name}")
                                        }
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.Folder, contentDescription = null, tint = Color(0xFFA78BFA), modifier = Modifier.size(18.dp))
                                        Text(st.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    CloudPickStep.PHOTOS -> {
                        when {
                            loading -> {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CircularProgressIndicator(color = Color(0xFF38BDF8))
                                        Text("Loading Cloudinary photos...", color = Color(0xFF94A3B8), fontSize = 12.sp)
                                    }
                                }
                            }
                            photos.isEmpty() -> {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("இந்த folder-ல் photos இல்லை", color = Color(0xFFCBD5E1), fontWeight = FontWeight.SemiBold)
                                        OutlinedButton(onClick = { openFolder(currentFolderPath, currentFolderLabel) }) {
                                            Text("Retry", color = Color(0xFF38BDF8))
                                        }
                                    }
                                }
                            }
                            else -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(photos, key = { it.url }) { photo ->
                                        AsyncImage(
                                            model = photo.thumbnailUrl,
                                            contentDescription = photo.publicId,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .aspectRatio(0.82f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFF1E293B))
                                                .clickable {
                                                    onSelectUrl(photo.url)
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
        }
    }
}

@Composable
fun CloudinarySaveDialog(
    visible: Boolean,
    isUploading: Boolean,
    onDismiss: () -> Unit,
    onSaveToFolder: (folder: String, label: String) -> Unit,
) {
    if (!visible) return

    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf(CloudSaveStep.FOLDERS) }
    var characters by remember { mutableStateOf<List<CloudFolderItem>>(emptyList()) }
    var styles by remember { mutableStateOf(CloudinaryBrowserRepository.defaultStyles) }
    var selectedChar by remember { mutableStateOf<CloudFolderItem?>(null) }
    var loading by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    LaunchedEffect(visible) {
        if (visible && characters.isEmpty()) {
            loading = true
            characters = CloudinaryBrowserRepository.fetchCharacters()
            styles = CloudinaryBrowserRepository.fetchPhotoStyles()
            loading = false
        }
    }

    val filteredChars = remember(characters, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) characters
        else characters.filter { it.name.lowercase().contains(q) || it.id.lowercase().contains(q) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF0F172A),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, DreamColors.CloudBlue.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.80f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (step == CloudSaveStep.STYLES) {
                        IconButton(
                            onClick = {
                                selectedChar = null
                                step = CloudSaveStep.FOLDERS
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    } else {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(22.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (step == CloudSaveStep.STYLES) "${selectedChar?.name} • Save Folder" else "Save to Cloudinary",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (step == CloudSaveStep.STYLES) "Pick Photo Style subfolder" else "1-Tap quick save or choose Character / Folder",
                            fontSize = 11.5.sp,
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color(0xFFCBD5E1), modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (step == CloudSaveStep.FOLDERS) {
                    Button(
                        onClick = {
                            onSaveToFolder(CloudinaryUploader.DEFAULT_FOLDER, "Offline Dream")
                            onDismiss()
                        },
                        enabled = !isUploading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DreamColors.CloudBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cloud_quick_save_button")
                    ) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("1-Tap Save → my-girls/offline-dream", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(CloudinaryBrowserRepository.quickFolders.filter { it.id != "offline_dream" }) { qf ->
                            val accent = parseCloudHex(qf.colorHex)
                            Surface(
                                color = accent.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                                modifier = Modifier.clickable {
                                    val folder = qf.flatFolderPath ?: "my-girls/${qf.id}"
                                    onSaveToFolder(folder, qf.name)
                                    onDismiss()
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.Folder, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                    Text("Save → ${qf.name}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search AI Girl folder...", color = Color(0xFF64748B)) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color(0xFF94A3B8)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    if (loading && characters.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF38BDF8))
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredChars, key = { it.id }) { ch ->
                                val c = parseCloudHex(ch.colorHex)
                                Surface(
                                    color = Color(0xFF1E293B),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color(0xFF334155)),
                                    modifier = Modifier.clickable {
                                        selectedChar = ch
                                        step = CloudSaveStep.STYLES
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(c.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(ch.letter, color = c, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                        Text(
                                            ch.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val ch = selectedChar
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(styles, key = { it.id }) { st ->
                            Surface(
                                color = Color(0xFF1E293B),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f)),
                                modifier = Modifier.clickable {
                                    if (ch != null) {
                                        val folder = "my-girls/${ch.id}/${st.folderName}"
                                        onSaveToFolder(folder, "${ch.name} • ${st.name}")
                                        onDismiss()
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Folder, contentDescription = null, tint = Color(0xFFA78BFA), modifier = Modifier.size(18.dp))
                                    Text(st.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
