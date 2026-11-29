package com.kashish.world

import android.content.Context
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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
                        .padding(horizontal = 16.dp, vertical = 14.dp),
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Memories of ${site.name}",
                            color = t.text,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (displayItems.isNotEmpty()) "${displayItems.size} cherished moments" else "Tap refresh to sync memories",
                            color = t.textSoft,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(
                        onClick = { refreshGallery() },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(t.cardSubtle)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh",
                            tint = t.accent,
                            modifier = Modifier.size(19.dp)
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
        } else if (displayItems.isEmpty()) {
            item(key = "gallery_empty", span = { GridItemSpan(2) }) {
                KashishSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text(
                        text = "No photos synced yet. Upload from Admin Panel or Send Pic & tap Refresh ✨",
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
            items(displayItems, key = { it.id }, contentType = { "gallery_photo" }) { photo ->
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

    selectedPhoto?.let { photo ->
        val resolvedLightbox = rememberResolvedImageModel(photo.url)
        Dialog(
            onDismissRequest = { selectedPhoto = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF5050409))
                    .clickable { selectedPhoto = null }
            ) {
                if (resolvedLightbox != null) {
                    AsyncImage(
                        model = resolvedLightbox,
                        contentDescription = photo.caption,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }
                IconButton(
                    onClick = { selectedPhoto = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .clip(CircleShape)
                        .background(Color(0x66FFFFFF))
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
                if (photo.caption.isNotBlank()) {
                    Text(
                        text = photo.caption,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(24.dp)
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
