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

@Immutable
data class NativeGalleryItem(
    val id: String,
    val url: String,
    val caption: String
)

@Composable
fun NativeGalleryScreen(
    site: NativeSiteConfig,
    bottomInsetDp: Int
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val t = LocalKashishTheme.current

    var items by remember { mutableStateOf(loadCachedGallery(context)) }
    var isLoading by remember { mutableStateOf(false) }
    var selectedPhoto by remember { mutableStateOf<NativeGalleryItem?>(null) }

    fun refreshGallery() {
        scope.launch {
            isLoading = true
            val fetched = withContext(Dispatchers.IO) { fetchFirestoreMedia(context) }
            if (fetched.isNotEmpty()) {
                items = fetched
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        refreshGallery()
    }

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
                            text = if (items.isNotEmpty()) "${items.size} cherished moments" else "Tap refresh to sync memories",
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

        if (isLoading && items.isEmpty()) {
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
        } else if (items.isEmpty()) {
            item(key = "gallery_empty", span = { GridItemSpan(2) }) {
                KashishSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text(
                        text = "No photos synced yet. Upload from Admin Panel & tap Refresh ✨",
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
            items(items, key = { it.id }, contentType = { "gallery_photo" }) { photo ->
                KashishSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .kashishTouchClickable(pressedScale = 0.96f) { selectedPhoto = photo },
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column {
                        AsyncImage(
                            model = photo.url,
                            contentDescription = photo.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .background(t.cardSubtle)
                        )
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
    }

    selectedPhoto?.let { photo ->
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
                AsyncImage(
                    model = photo.url,
                    contentDescription = photo.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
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

private fun loadCachedGallery(context: Context): List<NativeGalleryItem> {
    return try {
        val raw = context.getSharedPreferences("kashish_native_gallery_cache", Context.MODE_PRIVATE)
            .getString("items_json", null) ?: return emptyList()
        val arr = JSONArray(raw)
        val out = mutableListOf<NativeGalleryItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val url = o.optString("url", "")
            if (url.startsWith("http")) {
                out.add(NativeGalleryItem(o.optString("id", "$i"), url, o.optString("caption", "")))
            }
        }
        out
    } catch (_: Exception) {
        emptyList()
    }
}

private fun fetchFirestoreMedia(context: Context): List<NativeGalleryItem> {
    var conn: HttpURLConnection? = null
    return try {
        val token = PermissionReporter.getSavedAuthToken(context)
        if (token.isBlank()) return emptyList()
        val url = URL("https://firestore.googleapis.com/v1/projects/kashishji/databases/(default)/documents/media?pageSize=100")
        conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Authorization", "Bearer $token")
        }
        if (conn.responseCode !in 200..299) return emptyList()
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        val docs = JSONObject(body).optJSONArray("documents") ?: return emptyList()
        val out = mutableListOf<NativeGalleryItem>()
        val cacheArr = JSONArray()
        for (i in 0 until docs.length()) {
            val doc = docs.optJSONObject(i) ?: continue
            val fields = doc.optJSONObject("fields") ?: continue
            val mediaUrl = fields.optJSONObject("url")?.optString("stringValue", "") ?: ""
            if (!mediaUrl.startsWith("http")) continue
            val caption = fields.optJSONObject("caption")?.optString("stringValue", "") ?: ""
            val id = doc.optString("name", "").substringAfterLast('/').ifBlank { "m_$i" }
            out.add(NativeGalleryItem(id, mediaUrl, caption))
            cacheArr.put(JSONObject().apply {
                put("id", id)
                put("url", mediaUrl)
                put("caption", caption)
            })
        }
        context.getSharedPreferences("kashish_native_gallery_cache", Context.MODE_PRIVATE)
            .edit()
            .putString("items_json", cacheArr.toString())
            .apply()
        out
    } catch (_: Exception) {
        emptyList()
    } finally {
        try { conn?.disconnect() } catch (_: Exception) {}
    }
}
