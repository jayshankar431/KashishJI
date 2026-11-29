package com.kashish.world

import android.content.Context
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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

data class NativeGalleryItem(
    val id: String,
    val url: String,
    val caption: String
)

@Composable
fun NativeGalleryScreen(
    site: NativeSiteConfig,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0810))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Icon(Icons.Rounded.Collections, contentDescription = null, tint = Color(0xFFF472B6))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Memories of ${site.name}",
                color = Color(0xFFFFF1F2),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { refreshGallery() }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Color(0xFFCBD5E1))
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (isLoading && items.isEmpty()) {
                CircularProgressIndicator(
                    color = Color(0xFFEC4899),
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (items.isEmpty()) {
                Text(
                    text = "No photos synced yet. Upload from Admin Panel & tap Refresh ✨",
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items, key = { it.id }) { photo ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedPhoto = photo },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF151220)),
                            border = BorderStroke(1.dp, Color(0x26FFFFFF))
                        ) {
                            Column {
                                AsyncImage(
                                    model = photo.url,
                                    contentDescription = photo.caption,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .background(Color(0xFF211B31))
                                )
                                if (photo.caption.isNotBlank()) {
                                    Text(
                                        text = photo.caption,
                                        color = Color(0xFFE2E8F0),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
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
                    .background(Color(0xF2050507))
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
                        .padding(16.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
                if (photo.caption.isNotBlank()) {
                    Text(
                        text = photo.caption,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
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
