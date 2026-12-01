package com.kashish.world

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.Coil
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

@Immutable
data class NativeGalleryItem(
    val id: String,
    val url: String,
    val caption: String,
    val createdAtMs: Long = 0L,
    val isCurated: Boolean = false
)

private val DEFAULT_CURATED_GALLERY = listOf(
    NativeGalleryItem(
        id = "curated-1",
        url = "https://res.cloudinary.com/dsfcu9y1h/image/upload/v1791174014/Dreamy_Monochrome_Romance_with_Hearts_cie0p4.png",
        caption = "Dreamy romance bathed in infinite hearts ✨",
        isCurated = true
    ),
    NativeGalleryItem(
        id = "curated-2",
        url = "https://res.cloudinary.com/dsfcu9y1h/image/upload/v1790940725/Golden_Gaze_in_a_Neon_Circle_hztvx3.png",
        caption = "Golden gaze that lights up my whole universe 🌙",
        isCurated = true
    ),
    NativeGalleryItem(
        id = "curated-3",
        url = "https://res.cloudinary.com/dsfcu9y1h/image/upload/v1791190420/Kashish_Silver_Calligraphy_with_Hearts_d0gbuz.png",
        caption = "Kashish — the most poetic name in the world 💖",
        isCurated = true
    ),
    NativeGalleryItem(
        id = "curated-4",
        url = "https://res.cloudinary.com/dsfcu9y1h/image/upload/v1791191256/Royal_Purple_Eye_Portrait_Icon_vbflga.png",
        caption = "Eyes holding safe harbors and quiet grace 👑",
        isCurated = true
    )
)

@Composable
fun NativeGalleryScreen(
    site: NativeSiteConfig,
    bottomInsetDp: Int,
    onNavigateTab: (String) -> Unit = {},
    onPlayMusicQuery: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val t = LocalKashishTheme.current

    var remoteItems by remember { mutableStateOf(loadCachedGallery(context)) }
    var isLoading by remember { mutableStateOf(false) }
    var selectedPhoto by remember { mutableStateOf<NativeGalleryItem?>(null) }

    val displayItems = remember(remoteItems, site.hideDefaultGallery) {
        val seen = HashSet<String>()
        val out = ArrayList<NativeGalleryItem>(remoteItems.size + 4)
        remoteItems.forEach { item ->
            if (item.url.isNotBlank() && seen.add(item.url)) {
                out.add(item)
            }
        }
        if (!site.hideDefaultGallery) {
            DEFAULT_CURATED_GALLERY.forEach { curated ->
                if (seen.add(curated.url)) {
                    out.add(curated)
                }
            }
        }
        out
    }

    fun refreshGallery() {
        scope.launch {
            isLoading = true
            val fetched = withContext(Dispatchers.IO) {
                val fsItems = fetchFirestoreMedia(context)
                val cldItems = fetchCloudinaryFolderMedia(
                    cloudName = site.cloudinaryCloudName,
                    folder = site.cloudinaryGalleryFolder
                )
                val seen = HashSet<String>()
                buildList {
                    fsItems.forEach { if (seen.add(it.url)) add(it) }
                    cldItems.forEach { if (seen.add(it.url)) add(it) }
                }
            }
            if (fetched.isNotEmpty()) {
                remoteItems = fetched
            }
            isLoading = false
        }
    }

    LaunchedEffect(site.cloudinaryCloudName, site.cloudinaryGalleryFolder) {
        refreshGallery()
    }

    val topSlots = site.dynamicSlots["gallery_top"].orEmpty()
    val bottomSlots = site.dynamicSlots["gallery_bottom"].orEmpty()
    val videoItems = remember(displayItems) {
        displayItems.filter { item ->
            val u = item.url.lowercase()
            u.contains(".mp4") || u.contains(".mov") || u.contains(".webm") || u.contains("/video/upload/")
        }
    }
    val photoItems = remember(displayItems, videoItems) {
        val videoIds = videoItems.map { it.id }.toSet()
        displayItems.filter { it.id !in videoIds }
    }
    var activeMediaTab by remember { mutableStateOf("photos") }
    val filteredItems = if (activeMediaTab == "videos") videoItems else photoItems

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 12.dp,
            bottom = (bottomInsetDp + 24).dp
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(key = "gallery_header", span = { GridItemSpan(2) }) {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(t.accent.copy(alpha = 0.16f))
                            .border(1.dp, t.accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Collections,
                            contentDescription = null,
                            tint = t.accent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) {
                        Text(
                            text = "Precious Frames 📸",
                            color = t.text,
                            fontSize = 17.5.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (displayItems.isNotEmpty()) "${displayItems.size} cherished moments" else "Tap refresh to sync frames",
                            color = t.textSoft,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    var showUploadPicker by remember { mutableStateOf(false) }
                    var isUploadingMedia by remember { mutableStateOf(false) }
                    var uploadStatusText by remember { mutableStateOf("") }

                    fun uploadUriBatch(uris: List<Uri>) {
                        if (uris.isEmpty() || isUploadingMedia) return
                        isUploadingMedia = true
                        uploadStatusText = "Uploading 0/${uris.size}..."
                        scope.launch(Dispatchers.IO) {
                            var done = 0
                            var succeeded = 0
                            for (u in uris) {
                                val (ok, _) = NativeCloudActions.uploadGalleryMediaSync(
                                    context = context,
                                    mediaUri = u,
                                    caption = "Precious Frame 📸",
                                    onProgress = {}
                                )
                                if (ok) succeeded++
                                done++
                                withContext(Dispatchers.Main) {
                                    uploadStatusText = "Uploading $done/${uris.size}..."
                                }
                            }
                            withContext(Dispatchers.Main) {
                                isUploadingMedia = false
                                uploadStatusText = ""
                                Toast.makeText(context, "Uploaded $succeeded/${uris.size} item(s) to Precious Frames 📸", Toast.LENGTH_SHORT).show()
                                refreshGallery()
                            }
                        }
                    }

                    val multiMediaLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.GetMultipleContents()
                    ) { uris ->
                        if (uris.isNotEmpty()) uploadUriBatch(uris)
                    }

                    val folderTreeLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocumentTree()
                    ) { treeUri ->
                        if (treeUri != null) {
                            val rootDoc = androidx.documentfile.provider.DocumentFile.fromTreeUri(context, treeUri)
                            val mediaUris = rootDoc?.listFiles()
                                ?.filter { doc ->
                                    val m = doc.type.orEmpty().lowercase()
                                    doc.isFile && (m.startsWith("image/") || m.startsWith("video/"))
                                }
                                ?.map { it.uri }
                                .orEmpty()
                            if (mediaUris.isNotEmpty()) {
                                uploadUriBatch(mediaUris)
                            } else {
                                Toast.makeText(context, "No photos or videos found in folder", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (site.features.galleryUpload) {
                            IconButton(
                                onClick = { showUploadPicker = true },
                                enabled = !isUploadingMedia,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(t.accent.copy(alpha = 0.16f))
                                    .border(1.dp, t.accent.copy(alpha = 0.28f), CircleShape)
                            ) {
                                if (isUploadingMedia) {
                                    CircularProgressIndicator(color = t.accent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudUpload,
                                        contentDescription = "Upload",
                                        tint = t.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = { refreshGallery() },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(t.cardSubtle)
                                .border(1.dp, t.cardBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh",
                                tint = t.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (showUploadPicker) {
                        Dialog(onDismissRequest = { showUploadPicker = false }) {
                            KashishRubberDialogSurface(modifier = Modifier.fillMaxWidth()) {
                                KashishSurfaceCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "Upload to Precious Frames 📸",
                                            color = t.text,
                                            fontSize = 17.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Button(
                                            onClick = {
                                                showUploadPicker = false
                                                multiMediaLauncher.launch("*/*")
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Pick Photos / Videos (1 or More)", fontWeight = FontWeight.SemiBold)
                                        }
                                        Button(
                                            onClick = {
                                                showUploadPicker = false
                                                folderTreeLauncher.launch(null)
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = t.cardSubtle, contentColor = t.text),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Upload Entire Folder", fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Storage Usage Progress Bar (25 GB Cloudinary Free Tier)
        item(key = "gallery_storage_bar", span = { GridItemSpan(2) }) {
            val estimatedMb = remember(displayItems) {
                (displayItems.size * 1.8).coerceAtLeast(0.0)
            }
            val usedFraction = (estimatedMb / (25.0 * 1024.0)).toFloat().coerceIn(0.01f, 1f)
            val usedLabel = if (estimatedMb >= 1024.0) {
                String.format(java.util.Locale.US, "%.2f GB", estimatedMb / 1024.0)
            } else {
                String.format(java.util.Locale.US, "%.1f MB", estimatedMb)
            }
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cloud Storage", color = t.text, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        Text("$usedLabel / 25 GB used", color = t.accent, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    LinearProgressIndicator(
                        progress = { usedFraction },
                        color = t.accent,
                        trackColor = t.cardSubtle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }

        item(key = "gallery_media_tabs", span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(t.cardSubtle, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs = listOf(
                    "photos" to "Photos (${photoItems.size})",
                    "videos" to "Videos (${videoItems.size})"
                )
                tabs.forEach { (key, label) ->
                    val selected = activeMediaTab == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) t.accent else Color.Transparent)
                            .clickable { activeMediaTab = key }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else t.textSoft,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (topSlots.isNotEmpty()) {
            item(key = "gallery_top_slots", span = { GridItemSpan(2) }) {
                NativeDynamicSlotList(topSlots, onNavigateTab, onPlayMusicQuery)
            }
        }

        if (isLoading && displayItems.isEmpty()) {
            item(key = "gallery_loading", span = { GridItemSpan(2) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = t.accent)
                }
            }
        } else if (filteredItems.isEmpty()) {
            item(key = "gallery_empty", span = { GridItemSpan(2) }) {
                KashishSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text(
                        text = if (activeMediaTab == "videos") {
                            "No videos synced yet. Tap Upload to add videos ✨"
                        } else {
                            "No photos synced yet. Tap Upload or Refresh ✨"
                        },
                        color = t.textSoft,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            }
        } else {
            items(filteredItems, key = { it.id }, contentType = { "gallery_photo" }) { photo ->
                val resolvedModel = rememberResolvedImageModel(photo.url)
                KashishSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .kashishTouchClickable(pressedScale = 0.96f) { selectedPhoto = photo },
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .background(t.cardSubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            if (resolvedModel != null) {
                                AsyncImage(
                                    model = resolvedModel,
                                    contentDescription = photo.caption,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                CircularProgressIndicator(
                                    color = t.accent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            if (activeMediaTab == "videos") {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.55f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Video",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        if (photo.caption.isNotBlank()) {
                            Text(
                                text = photo.caption,
                                color = t.text,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        if (bottomSlots.isNotEmpty()) {
            item(key = "gallery_bottom_slots", span = { GridItemSpan(2) }) {
                NativeDynamicSlotList(bottomSlots, onNavigateTab, onPlayMusicQuery)
            }
        }
    }

    selectedPhoto?.let { activePhoto ->
        val startIndex = remember(activePhoto.id, filteredItems) {
            filteredItems.indexOfFirst { it.id == activePhoto.id }.coerceAtLeast(0)
        }
        if (filteredItems.isNotEmpty()) {
            ZoomableGalleryPagerDialog(
                items = filteredItems,
                initialIndex = startIndex,
                onDismiss = { selectedPhoto = null }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ZoomableGalleryPagerDialog(
    items: List<NativeGalleryItem>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0)),
        pageCount = { items.size }
    )
    var showChrome by remember { mutableStateOf(true) }
    var isCurrentPageZoomed by remember { mutableStateOf(false) }

    // Prefetch adjacent HTTP/HTTPS gallery frames cleanly via Coil
    LaunchedEffect(pagerState.currentPage, items) {
        val loader = Coil.imageLoader(context)
        listOf(pagerState.currentPage - 1, pagerState.currentPage + 1)
            .filter { it in items.indices }
            .forEach { adjIdx ->
                val adj = items[adjIdx]
                if (adj.url.startsWith("http", ignoreCase = true)) {
                    val req = ImageRequest.Builder(context)
                        .data(adj.url)
                        .memoryCacheKey("gallery_${adj.id}")
                        .diskCacheKey("gallery_${adj.id}")
                        .build()
                    loader.enqueue(req)
                }
            }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFA050409))
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isCurrentPageZoomed,
                key = { page -> items[page].id },
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val photo = items[page]
                val resolvedLightbox = rememberResolvedImageModel(photo.url)
                var scale by remember(photo.id) { mutableFloatStateOf(1f) }
                var offset by remember(photo.id) { mutableStateOf(Offset.Zero) }

                LaunchedEffect(pagerState.settledPage, page) {
                    if (pagerState.settledPage != page) {
                        scale = 1f
                        offset = Offset.Zero
                    } else {
                        isCurrentPageZoomed = scale > 1.02f
                    }
                }

                LaunchedEffect(scale, pagerState.currentPage) {
                    if (pagerState.currentPage == page) {
                        isCurrentPageZoomed = scale > 1.02f
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(photo.id) {
                            detectTapGestures(
                                onTap = { showChrome = !showChrome },
                                onDoubleTap = { tapOffset ->
                                    if (scale > 1.05f) {
                                        scale = 1f
                                        offset = Offset.Zero
                                    } else {
                                        val targetScale = 2.5f
                                        val center = Offset(size.width / 2f, size.height / 2f)
                                        val rawOffset = (center - tapOffset) * (targetScale - 1f)
                                        val maxX = ((size.width * targetScale - size.width) / 2f).coerceAtLeast(0f)
                                        val maxY = ((size.height * targetScale - size.height) / 2f).coerceAtLeast(0f)
                                        scale = targetScale
                                        offset = Offset(
                                            x = rawOffset.x.coerceIn(-maxX, maxX),
                                            y = rawOffset.y.coerceIn(-maxY, maxY)
                                        )
                                    }
                                    if (pagerState.currentPage == page) {
                                        isCurrentPageZoomed = scale > 1.02f
                                    }
                                }
                            )
                        }
                        .pointerInput(photo.id) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                do {
                                    val event = awaitPointerEvent()
                                    val pointerCount = event.changes.count { it.pressed }
                                    val zoomChange = event.calculateZoom()
                                    val panChange = event.calculatePan()

                                    if (pointerCount >= 2 || scale > 1.02f) {
                                        val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
                                        val maxX = ((size.width * nextScale - size.width) / 2f).coerceAtLeast(0f)
                                        val maxY = ((size.height * nextScale - size.height) / 2f).coerceAtLeast(0f)
                                        val rawOffset = if (nextScale <= 1.02f) {
                                            Offset.Zero
                                        } else {
                                            Offset(
                                                x = (offset.x + panChange.x).coerceIn(-maxX, maxX),
                                                y = (offset.y + panChange.y).coerceIn(-maxY, maxY)
                                            )
                                        }
                                        scale = if (nextScale <= 1.01f) 1f else nextScale
                                        offset = rawOffset
                                        if (pagerState.currentPage == page) {
                                            isCurrentPageZoomed = scale > 1.02f
                                        }
                                        if (pointerCount >= 2 || (scale > 1.02f && (abs(panChange.x) > 0.5f || abs(panChange.y) > 0.5f))) {
                                            event.changes.forEach { change ->
                                                if (change.positionChanged()) change.consume()
                                            }
                                        }
                                    }
                                } while (event.changes.any { it.pressed })
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (resolvedLightbox != null) {
                        val imageReq = remember(photo.id, resolvedLightbox) {
                            ImageRequest.Builder(context)
                                .data(resolvedLightbox)
                                .memoryCacheKey("gallery_${photo.id}")
                                .diskCacheKey("gallery_${photo.id}")
                                .allowHardware(true)
                                .crossfade(140)
                                .build()
                        }
                        AsyncImage(
                            model = imageReq,
                            contentDescription = photo.caption,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                }
                        )
                    } else {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
            }

            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0x73000000))
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${items.size}",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0x73000000))
                            .border(1.dp, Color(0x33FFFFFF), CircleShape)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }

            val currentPhoto = items.getOrNull(pagerState.currentPage)
            AnimatedVisibility(
                visible = showChrome && currentPhoto != null && currentPhoto.caption.isNotBlank(),
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x8A050409))
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentPhoto?.caption.orEmpty(),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private fun isSupportedGalleryUrl(url: String): Boolean {
    return url.startsWith("http://", ignoreCase = true) ||
        url.startsWith("https://", ignoreCase = true) ||
        url.startsWith("firestore-chunked://", ignoreCase = true) ||
        url.startsWith("data:image/", ignoreCase = true)
}

private fun loadCachedGallery(context: Context): List<NativeGalleryItem> {
    return try {
        val raw = context.getSharedPreferences("kashish_native_gallery_cache", Context.MODE_PRIVATE)
            .getString("items_json", null) ?: return emptyList()
        val arr = JSONArray(raw)
        val out = mutableListOf<NativeGalleryItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val url = o.optString("url", "")
            if (isSupportedGalleryUrl(url)) {
                out.add(
                    NativeGalleryItem(
                        id = o.optString("id", "$i"),
                        url = url,
                        caption = o.optString("caption", ""),
                        createdAtMs = o.optLong("createdAtMs", 0L)
                    )
                )
            }
        }
        out
    } catch (_: Exception) {
        emptyList()
    }
}

private fun fetchFirestoreMedia(
    context: Context,
    retriedAfterRefresh: Boolean = false
): List<NativeGalleryItem> {
    var conn: HttpURLConnection? = null
    return try {
        val token = PermissionReporter.getFreshAuthTokenSync(context, forceRefresh = retriedAfterRefresh)
        if (token.isBlank()) return emptyList()
        val url = URL("https://firestore.googleapis.com/v1/projects/kashishji/databases/(default)/documents/media?pageSize=120")
        conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Authorization", "Bearer $token")
        }
        val code = conn.responseCode
        if ((code == 401 || code == 403) && !retriedAfterRefresh) {
            conn.disconnect()
            return fetchFirestoreMedia(context, retriedAfterRefresh = true)
        }
        if (code !in 200..299) return emptyList()
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        val docs = JSONObject(body).optJSONArray("documents") ?: return emptyList()
        val out = mutableListOf<NativeGalleryItem>()
        for (i in 0 until docs.length()) {
            val doc = docs.optJSONObject(i) ?: continue
            val fields = doc.optJSONObject("fields") ?: continue
            val isChunk = fields.optJSONObject("isChunk")?.optBoolean("booleanValue", false) ?: false
            if (isChunk) continue
            val type = fields.optJSONObject("type")?.optString("stringValue", "").orEmpty().lowercase()
            if (type == "audio" || type == "voice") continue
            val category = fields.optJSONObject("category")?.optString("stringValue", "").orEmpty()
            if (category.isNotBlank() &&
                !category.equals("Gallery", ignoreCase = true) &&
                !category.equals("Uploads From Her", ignoreCase = true)
            ) {
                continue
            }
            val mediaUrl = fields.optJSONObject("url")?.optString("stringValue", "").orEmpty().trim()
            if (!isSupportedGalleryUrl(mediaUrl)) continue
            val caption = fields.optJSONObject("name")?.optString("stringValue", "").orEmpty()
                .ifBlank { fields.optJSONObject("caption")?.optString("stringValue", "").orEmpty() }
                .ifBlank { "Memory" }
            val createdAtMs = fields.optJSONObject("createdAt")?.optString("integerValue", "0")?.toLongOrNull() ?: 0L
            val id = doc.optString("name", "").substringAfterLast('/').ifBlank { "m_$i" }
            out.add(NativeGalleryItem(id = id, url = mediaUrl, caption = caption, createdAtMs = createdAtMs))
        }
        val sorted = out.sortedByDescending { it.createdAtMs }
        val cacheArr = JSONArray()
        sorted.forEach { item ->
            cacheArr.put(JSONObject().apply {
                put("id", item.id)
                put("url", item.url)
                put("caption", item.caption)
                put("createdAtMs", item.createdAtMs)
            })
        }
        context.getSharedPreferences("kashish_native_gallery_cache", Context.MODE_PRIVATE)
            .edit()
            .putString("items_json", cacheArr.toString())
            .apply()
        sorted
    } catch (_: Exception) {
        emptyList()
    } finally {
        try { conn?.disconnect() } catch (_: Exception) {}
    }
}

private fun fetchCloudinaryFolderMedia(
    cloudName: String,
    folder: String
): List<NativeGalleryItem> {
    val cleanCloud = cloudName.trim()
    val cleanFolder = folder.trim().trim('/')
    if (cleanCloud.isEmpty() || cleanFolder.isEmpty()) return emptyList()
    var conn: HttpURLConnection? = null
    return try {
        val listUrl = URL(
            "https://res.cloudinary.com/${URLEncoder.encode(cleanCloud, "UTF-8")}/image/list/${URLEncoder.encode(cleanFolder, "UTF-8")}.json"
        )
        conn = (listUrl.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6000
            readTimeout = 6000
        }
        if (conn.responseCode !in 200..299) return emptyList()
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        val resources = JSONObject(body).optJSONArray("resources") ?: return emptyList()
        val out = mutableListOf<NativeGalleryItem>()
        for (i in 0 until resources.length()) {
            val r = resources.optJSONObject(i) ?: continue
            val publicId = r.optString("public_id", "").trim()
            if (publicId.isEmpty()) continue
            val format = r.optString("format", "jpg").ifBlank { "jpg" }
            val ver = r.optString("version", "").let { if (it.isNotBlank()) "v$it/" else "" }
            val imageUrl = "https://res.cloudinary.com/$cleanCloud/image/upload/$ver$publicId.$format"
            val customCaption = r.optJSONObject("context")?.optJSONObject("custom")?.optString("caption", "").orEmpty()
            val caption = customCaption.ifBlank { "Sweet memory of Kashish 💖" }
            out.add(NativeGalleryItem(id = "cld_$publicId", url = imageUrl, caption = caption))
        }
        out
    } catch (_: Exception) {
        emptyList()
    } finally {
        try { conn?.disconnect() } catch (_: Exception) {}
    }
}
