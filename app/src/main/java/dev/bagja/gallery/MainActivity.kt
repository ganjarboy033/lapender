package dev.bagja.gallery

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.Locale

private object GalleryPalette {
    val background = GalleryTokens.background
    val surface = GalleryTokens.surface
    val surfaceStrong = GalleryTokens.surfaceStrong
    val primary = GalleryTokens.primary
    val primarySoft = GalleryTokens.primarySoft
    val text = GalleryTokens.text
    val secondaryText = GalleryTokens.secondaryText
    val outline = GalleryTokens.outline
}

private data class MediaEntry(
    val id: Long,
    val uri: Uri,
    val name: String,
    val album: String,
    val timestamp: Long,
    val isVideo: Boolean
) {
    val stableKey: String get() = uri.toString()
}

private enum class GalleryTab(val label: String) {
    PHOTOS("Photos"), ALBUMS("Albums"), FAVOURITES("Saved"), SEARCH("Search"), SETTINGS("Settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GalleryLabApp() }
    }
}

@Composable
private fun GalleryLabApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gallery-lab", Context.MODE_PRIVATE) }
    var selectedTab by rememberSaveable { mutableStateOf(GalleryTab.PHOTOS) }
    var selectedAlbum by rememberSaveable { mutableStateOf<String?>(null) }
    var searchText by rememberSaveable { mutableStateOf("") }
    var media by remember { mutableStateOf<List<MediaEntry>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var hasAccess by remember { mutableStateOf(hasMediaAccess(context)) }
    var favourites by remember {
        mutableStateOf(prefs.getStringSet("favourites", mutableSetOf<String>()).orEmpty().toSet())
    }
    var preview by remember { mutableStateOf<MediaEntry?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasAccess = result.values.any { it } || hasMediaAccess(context)
    }

    fun requestMediaAccess() {
        val permissions = when {
            Build.VERSION.SDK_INT >= 34 -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
            Build.VERSION.SDK_INT >= 33 -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            )
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(permissions)
    }

    LaunchedEffect(hasAccess) {
        if (hasAccess) {
            busy = true
            media = withContext(Dispatchers.IO) { readMedia(context) }
            busy = false
        }
    }

    fun toggleFavourite(entry: MediaEntry) {
        val updated = favourites.toMutableSet()
        if (!updated.add(entry.stableKey)) updated.remove(entry.stableKey)
        favourites = updated
        prefs.edit().putStringSet("favourites", updated).apply()
    }

    val visibleMedia = remember(media, selectedTab, searchText, favourites, selectedAlbum) {
        var filtered = when (selectedTab) {
            GalleryTab.FAVOURITES -> media.filter { it.stableKey in favourites }
            else -> media
        }
        selectedAlbum?.let { album -> filtered = filtered.filter { it.album == album } }
        if (selectedTab == GalleryTab.SEARCH && searchText.isNotBlank()) {
            val query = searchText.trim().lowercase(Locale.getDefault())
            filtered = filtered.filter {
                it.name.lowercase(Locale.getDefault()).contains(query) ||
                    it.album.lowercase(Locale.getDefault()).contains(query)
            }
        }
        filtered.sortedByDescending { it.timestamp }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = GalleryPalette.primary,
            onPrimary = Color.White,
            secondary = GalleryPalette.primarySoft,
            background = GalleryPalette.background,
            surface = GalleryPalette.background,
            surfaceVariant = GalleryPalette.surface,
            onSurface = GalleryPalette.text,
            onSurfaceVariant = GalleryPalette.secondaryText,
            outline = GalleryPalette.outline
        )
    ) {
        Scaffold(
            containerColor = GalleryPalette.background,
            bottomBar = {
                if (selectedTab != GalleryTab.SETTINGS) {
                    FloatingNavigation(selectedTab = selectedTab, onSelect = {
                        selectedAlbum = null
                        selectedTab = it
                    })
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GalleryPalette.background)
                    .padding(padding)
            ) {
                Header(
                    title = when {
                        selectedTab == GalleryTab.SETTINGS -> "Preferences"
                        selectedAlbum != null -> selectedAlbum!!
                        selectedTab == GalleryTab.PHOTOS -> "Gallery Lab"
                        selectedTab == GalleryTab.ALBUMS -> "Your albums"
                        selectedTab == GalleryTab.FAVOURITES -> "Saved moments"
                        else -> "Find media"
                    },
                    showBack = selectedAlbum != null || selectedTab == GalleryTab.SETTINGS,
                    onBack = {
                        if (selectedAlbum != null) selectedAlbum = null
                        else selectedTab = GalleryTab.PHOTOS
                    },
                    onSettings = { selectedTab = GalleryTab.SETTINGS }
                )

                when {
                    selectedTab == GalleryTab.SETTINGS -> SettingsContent()
                    !hasAccess -> PermissionContent(onRequest = ::requestMediaAccess)
                    selectedTab == GalleryTab.ALBUMS && selectedAlbum == null -> {
                        AlbumsContent(media = media, onAlbumClick = { selectedAlbum = it })
                    }
                    busy -> LoadingContent()
                    selectedTab == GalleryTab.SEARCH -> {
                        SearchContent(
                            query = searchText,
                            onQueryChange = { searchText = it },
                            items = visibleMedia,
                            favourites = favourites,
                            onOpen = { preview = it },
                            onFavourite = ::toggleFavourite
                        )
                    }
                    else -> {
                        val contentTitle = if (selectedTab == GalleryTab.FAVOURITES) "Saved" else ""
                        MediaGrid(
                            entries = visibleMedia,
                            favourites = favourites,
                            onOpen = { preview = it },
                            onFavourite = ::toggleFavourite,
                            topLabel = contentTitle
                        )
                    }
                }
            }
        }

        preview?.let { entry ->
            MediaPreviewDialog(
                entry = entry,
                isFavourite = entry.stableKey in favourites,
                onDismiss = { preview = null },
                onFavourite = { toggleFavourite(entry) }
            )
        }
    }
}

@Composable
private fun Header(
    title: String,
    showBack: Boolean,
    onBack: () -> Unit,
    onSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBack) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontSize = 23.sp,
            fontWeight = FontWeight.SemiBold,
            color = GalleryPalette.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        FilledTonalIconButton(onClick = onSettings) {
            Icon(Icons.Filled.Settings, contentDescription = "Settings")
        }
    }
}

@Composable
private fun FloatingNavigation(selectedTab: GalleryTab, onSelect: (GalleryTab) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 14.dp),
        shape = RoundedCornerShape(32.dp),
        color = GalleryPalette.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(GalleryTab.PHOTOS, selectedTab, Icons.Filled.PhotoLibrary, onSelect)
            NavItem(GalleryTab.ALBUMS, selectedTab, Icons.Filled.Folder, onSelect)
            NavItem(GalleryTab.FAVOURITES, selectedTab, Icons.Filled.Favorite, onSelect)
            NavItem(GalleryTab.SEARCH, selectedTab, Icons.Filled.Search, onSelect)
        }
    }
}

@Composable
private fun NavItem(
    tab: GalleryTab,
    selected: GalleryTab,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onSelect: (GalleryTab) -> Unit
) {
    val active = tab == selected
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable { onSelect(tab) },
        color = if (active) GalleryPalette.primary else Color.Transparent,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (active) 14.dp else 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tab.label,
                tint = if (active) Color.White else GalleryPalette.secondaryText,
                modifier = Modifier.size(18.dp)
            )
            if (active) {
                Spacer(Modifier.width(7.dp))
                Text(tab.label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun PermissionContent(onRequest: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.Collections, contentDescription = null, tint = GalleryPalette.primary, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(18.dp))
        Text("Your library starts here", fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Allow access to photos and videos so this app can display media stored on this device.",
            color = GalleryPalette.secondaryText
        )
        Spacer(Modifier.height(18.dp))
        Button(onClick = onRequest, colors = ButtonDefaults.buttonColors(containerColor = GalleryPalette.primary)) {
            Text("Allow media access")
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Loading your library…", color = GalleryPalette.secondaryText)
    }
}

@Composable
private fun MediaGrid(
    entries: List<MediaEntry>,
    favourites: Set<String>,
    onOpen: (MediaEntry) -> Unit,
    onFavourite: (MediaEntry) -> Unit,
    topLabel: String = ""
) {
    if (entries.isEmpty()) {
        EmptyContent(
            title = if (topLabel == "Saved") "Nothing saved yet" else "No media found",
            message = if (topLabel == "Saved") "Use the save action on a photo to keep it close." else "Photos and videos on this device will appear here."
        )
        return
    }
    val grouped = entries.groupBy { dayLabel(it.timestamp) }
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        grouped.forEach { (day, dayItems) ->
            item(key = "date-$day", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    day,
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 15.dp, bottom = 7.dp),
                    color = GalleryPalette.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            items(dayItems, key = { it.stableKey }) { entry ->
                MediaTile(
                    entry = entry,
                    isFavourite = entry.stableKey in favourites,
                    onClick = { onOpen(entry) },
                    onFavourite = { onFavourite(entry) }
                )
            }
        }
    }
}

@Composable
private fun MediaTile(
    entry: MediaEntry,
    isFavourite: Boolean,
    onClick: () -> Unit,
    onFavourite: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(1.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(GalleryPalette.surfaceStrong)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = entry.uri,
            contentDescription = entry.name,
            modifier = Modifier.fillMaxWidth().height(118.dp),
            contentScale = ContentScale.Crop
        )
        if (entry.isVideo) {
            Box(Modifier.align(Alignment.Center).size(30.dp).background(Color.Black.copy(alpha = 0.52f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Video", tint = Color.White)
            }
        }
        if (isFavourite) {
            IconButton(onClick = onFavourite, modifier = Modifier.align(Alignment.TopEnd).size(34.dp)) {
                Icon(Icons.Filled.Favorite, contentDescription = "Remove from saved", tint = Color.White)
            }
        }
    }
}

@Composable
private fun AlbumsContent(media: List<MediaEntry>, onAlbumClick: (String) -> Unit) {
    val albums = media.groupBy { it.album }.toList().sortedBy { it.first.lowercase(Locale.getDefault()) }
    if (albums.isEmpty()) {
        EmptyContent("No albums yet", "Albums are created automatically from folders on your device.")
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(albums, key = { it.first }) { (name, entries) ->
            Card(
                onClick = { onAlbumClick(name) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GalleryPalette.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(Modifier.padding(8.dp)) {
                    AsyncImage(
                        model = entries.firstOrNull()?.uri,
                        contentDescription = name,
                        modifier = Modifier.fillMaxWidth().height(142.dp).clip(RoundedCornerShape(15.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${entries.size} items", color = GalleryPalette.secondaryText, fontSize = 12.sp)
                    Spacer(Modifier.height(5.dp))
                }
            }
        }
    }
}

@Composable
private fun SearchContent(
    query: String,
    onQueryChange: (String) -> Unit,
    items: List<MediaEntry>,
    favourites: Set<String>,
    onOpen: (MediaEntry) -> Unit,
    onFavourite: (MediaEntry) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search filenames or albums") },
            shape = RoundedCornerShape(28.dp)
        )
        MediaGrid(items, favourites, onOpen, onFavourite)
    }
}

@Composable
private fun SettingsContent() {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SettingsCard("Appearance", "Theme and color choices are planned for a later increment.")
        SettingsCard("Privacy", "Media access is requested only when you choose to enable the library.")
        SettingsCard("Backup", "Cloud backup providers are not connected in this starter build.")
        SettingsCard("About", "Gallery Lab · independent Android gallery starter · 0.1.0")
    }
}

@Composable
private fun SettingsCard(title: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.surface), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(5.dp))
            Text(detail, color = GalleryPalette.secondaryText, fontSize = 13.sp)
        }
    }
}

@Composable
private fun EmptyContent(title: String, message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(26.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.ImageSearch, contentDescription = null, tint = GalleryPalette.primary, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(message, color = GalleryPalette.secondaryText)
    }
}

@Composable
private fun MediaPreviewDialog(
    entry: MediaEntry,
    isFavourite: Boolean,
    onDismiss: () -> Unit,
    onFavourite: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onFavourite, colors = ButtonDefaults.buttonColors(containerColor = GalleryPalette.primary)) {
                Icon(Icons.Filled.Favorite, contentDescription = null)
                Spacer(Modifier.width(7.dp))
                Text(if (isFavourite) "Saved" else "Save")
            }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Close") } },
        title = { Text(entry.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column {
                AsyncImage(
                    model = entry.uri,
                    contentDescription = entry.name,
                    modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.height(9.dp))
                Text("${entry.album} · ${dayLabel(entry.timestamp)}", color = GalleryPalette.secondaryText, fontSize = 12.sp)
            }
        },
        containerColor = GalleryPalette.background
    )
}

private fun hasMediaAccess(context: Context): Boolean {
    val permissions = when {
        Build.VERSION.SDK_INT >= 34 -> listOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        )
        Build.VERSION.SDK_INT >= 33 -> listOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO
        )
        else -> listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
    return permissions.any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
}

private fun readMedia(context: Context): List<MediaEntry> {
    val result = mutableListOf<MediaEntry>()
    result += readImages(context)
    result += readVideos(context)
    return result.sortedByDescending { it.timestamp }
}

private fun readImages(context: Context): List<MediaEntry> = runCatching {
    val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(
        MediaStore.Images.Media._ID,
        MediaStore.Images.Media.DISPLAY_NAME,
        MediaStore.Images.Media.DATE_ADDED,
        MediaStore.Images.Media.DATE_TAKEN,
        MediaStore.Images.Media.BUCKET_DISPLAY_NAME
    )
    context.contentResolver.query(
        collection,
        projection,
        null,
        null,
        "${MediaStore.Images.Media.DATE_ADDED} DESC"
    )?.use { cursor ->
        val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
        val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
        val addedColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
        val takenColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
        val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
        buildList {
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val added = cursor.getLong(addedColumn) * 1000L
                val taken = cursor.getLong(takenColumn)
                add(
                    MediaEntry(
                        id = id,
                        uri = ContentUris.withAppendedId(collection, id),
                        name = cursor.getString(nameColumn).orEmpty(),
                        album = cursor.getString(albumColumn)?.takeIf { it.isNotBlank() } ?: "Device media",
                        timestamp = taken.takeIf { it > 0L } ?: added,
                        isVideo = false
                    )
                )
            }
        }
    }.orEmpty()
}.getOrElse { emptyList() }

private fun readVideos(context: Context): List<MediaEntry> = runCatching {
    val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(
        MediaStore.Video.Media._ID,
        MediaStore.Video.Media.DISPLAY_NAME,
        MediaStore.Video.Media.DATE_ADDED,
        MediaStore.Video.Media.DATE_TAKEN,
        MediaStore.Video.Media.BUCKET_DISPLAY_NAME
    )
    context.contentResolver.query(
        collection,
        projection,
        null,
        null,
        "${MediaStore.Video.Media.DATE_ADDED} DESC"
    )?.use { cursor ->
        val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
        val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
        val addedColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
        val takenColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_TAKEN)
        val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
        buildList {
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val added = cursor.getLong(addedColumn) * 1000L
                val taken = cursor.getLong(takenColumn)
                add(
                    MediaEntry(
                        id = id,
                        uri = ContentUris.withAppendedId(collection, id),
                        name = cursor.getString(nameColumn).orEmpty(),
                        album = cursor.getString(albumColumn)?.takeIf { it.isNotBlank() } ?: "Device media",
                        timestamp = taken.takeIf { it > 0L } ?: added,
                        isVideo = true
                    )
                )
            }
        }
    }.orEmpty()
}.getOrElse { emptyList() }

private fun dayLabel(timestamp: Long): String = runCatching {
    SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
}.getOrDefault("Unknown date")
