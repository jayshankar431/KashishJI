package com.kashish.world

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class NativeTrack(
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnail: String,
    val durationText: String
)

private val MOOD_QUERIES = listOf(
    "Romantic Hindi" to "romantic hindi songs",
    "Lo-fi" to "hindi lofi chill songs",
    "Arijit Singh" to "arijit singh best songs",
    "Acoustic" to "hindi acoustic love songs",
    "90s Hits" to "90s bollywood romantic hits"
)

private val EQ_PRESETS = listOf(
    "Flat" to Triple(0, 0, 0),
    "Bass Boost" to Triple(7, 1, 2),
    "Romantic" to Triple(4, 3, 2),
    "Crystal" to Triple(2, 3, 6)
)

@Composable
fun NativeMusicPlayerScreen(
    initialSearchQuery: String = "",
    onClearInitialQuery: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedMood by remember { mutableStateOf(MOOD_QUERIES.first().first) }
    var searchText by remember { mutableStateOf(initialSearchQuery) }
    var tracks by remember { mutableStateOf<List<NativeTrack>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    val playbackState by NativeMusicPlayerEngine.playbackStateFlow.collectAsStateWithLifecycle()
    val activeVideoId = playbackState.videoId
    val activeTitle = playbackState.title
    val activeArtist = playbackState.artist
    val activeThumb = playbackState.thumbnail
    val isPlaying = playbackState.isPlaying
    val isBuffering = playbackState.isBuffering
    val currentPosSec = playbackState.currentPosSec
    val durationSec = playbackState.durationSec
    var selectedEqIdx by remember { mutableIntStateOf(0) }
    var showEqBar by remember { mutableStateOf(false) }

    fun loadTracks(query: String) {
        scope.launch {
            isLoading = true
            val fetched = withContext(Dispatchers.IO) {
                parseTracksJson(NativeMediaDataService.searchYouTubeMusicSongsSync(context, query))
            }
            tracks = fetched
            isLoading = false
            fetched.take(3).forEach { t ->
                NativeMusicPlayerEngine.preloadTrack(t.videoId)
            }
        }
    }

    fun playTrackAt(index: Int) {
        val list = tracks
        if (index !in list.indices) return
        val t = list[index]
        NativeMusicPlayerEngine.playTrack(
            context = context,
            videoId = t.videoId,
            title = t.title,
            artist = t.artist,
            thumbnail = t.thumbnail,
            startSeconds = 0.0
        )
        list.getOrNull(index + 1)?.let { NativeMusicPlayerEngine.preloadTrack(it.videoId) }
    }

    LaunchedEffect(Unit) {
        val q = if (initialSearchQuery.isNotBlank()) initialSearchQuery else MOOD_QUERIES.first().second
        if (initialSearchQuery.isNotBlank()) {
            onClearInitialQuery()
        }
        loadTracks(q)
    }

    LaunchedEffect(initialSearchQuery) {
        if (initialSearchQuery.isNotBlank()) {
            searchText = initialSearchQuery
            onClearInitialQuery()
            loadTracks(initialSearchQuery)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0810))
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            placeholder = { Text("Search songs, artists...", color = Color(0xFF94A3B8), fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFFF472B6)) },
            trailingIcon = {
                Row {
                    if (searchText.isNotBlank()) {
                        IconButton(onClick = { searchText = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = Color(0xFFCBD5E1))
                        }
                    }
                    IconButton(onClick = { showEqBar = !showEqBar }) {
                        Icon(
                            Icons.Rounded.Equalizer,
                            contentDescription = "Equalizer",
                            tint = if (selectedEqIdx != 0 || showEqBar) Color(0xFFEC4899) else Color(0xFFCBD5E1)
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (searchText.isNotBlank()) loadTracks(searchText.trim())
            }),
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color(0xFF161221),
                unfocusedContainerColor = Color(0xFF161221),
                focusedBorderColor = Color(0xFFEC4899),
                unfocusedBorderColor = Color(0x2EFFFFFF)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (showEqBar) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(EQ_PRESETS) { idx, (name, bands) ->
                    FilterChip(
                        selected = selectedEqIdx == idx,
                        onClick = {
                            selectedEqIdx = idx
                            NativeMusicPlayerEngine.applyEqualizer(
                                context,
                                bands.first,
                                bands.second,
                                bands.third,
                                name
                            )
                        },
                        label = { Text(name, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFEC4899),
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF191426),
                            labelColor = Color(0xFFE2E8F0)
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Mood Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MOOD_QUERIES, key = { it.first }) { (label, query) ->
                FilterChip(
                    selected = selectedMood == label,
                    onClick = {
                        selectedMood = label
                        loadTracks(query)
                    },
                    label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0x33EC4899),
                        selectedLabelColor = Color(0xFFF9A8D4),
                        containerColor = Color(0xFF161221),
                        labelColor = Color(0xFFCBD5E1)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Track List (100% Native LazyColumn — 60/120fps scrolling)
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (isLoading && tracks.isEmpty()) {
                CircularProgressIndicator(
                    color = Color(0xFFEC4899),
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(tracks, key = { idx, t -> "${t.videoId}_$idx" }) { idx, track ->
                        val isCurrent = track.videoId == activeVideoId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isCurrent) Color(0x28EC4899) else Color(0xFF13101C))
                                .clickable { playTrackAt(idx) }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = track.thumbnail,
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF221B32))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    color = if (isCurrent) Color(0xFFF9A8D4) else Color(0xFFF8FAFC),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (track.durationText.isNotBlank()) {
                                Text(
                                    text = track.durationText,
                                    color = Color(0xFF64748B),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                            IconButton(onClick = {
                                android.widget.Toast.makeText(context, "Downloading ${track.title}...", android.widget.Toast.LENGTH_SHORT).show()
                                NativeMusicPlayerEngine.downloadTrackToPublicDownloads(
                                    context = context,
                                    videoId = track.videoId,
                                    title = track.title,
                                    artist = track.artist
                                ) { _, msg ->
                                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Download offline",
                                    tint = Color(0xFFF472B6)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Native Now Playing Mini-Bar
        if (activeVideoId.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E172C)),
                border = BorderStroke(1.dp, Color(0x44F472B6))
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = activeThumb,
                            contentDescription = activeTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeTitle.ifBlank { "Playing..." },
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeArtist.ifBlank { "Native ExoPlayer" },
                                color = Color(0xFFF9A8D4),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = {
                            val idx = tracks.indexOfFirst { it.videoId == activeVideoId }
                            if (idx > 0) playTrackAt(idx - 1)
                        }) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White)
                        }
                        IconButton(
                            onClick = {
                                if (isPlaying) NativeMusicPlayerEngine.pause() else NativeMusicPlayerEngine.resume()
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEC4899))
                        ) {
                            if (isBuffering) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play or Pause",
                                    tint = Color.White
                                )
                            }
                        }
                        IconButton(onClick = {
                            val idx = tracks.indexOfFirst { it.videoId == activeVideoId }
                            if (idx >= 0 && idx + 1 < tracks.size) playTrackAt(idx + 1)
                        }) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White)
                        }
                    }

                    if (durationSec > 1.0) {
                        Slider(
                            value = (currentPosSec / durationSec).toFloat().coerceIn(0f, 1f),
                            onValueChange = { ratio ->
                                NativeMusicPlayerEngine.seekTo(ratio * durationSec)
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFF472B6),
                                activeTrackColor = Color(0xFFEC4899),
                                inactiveTrackColor = Color(0x33FFFFFF)
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun parseTracksJson(raw: String): List<NativeTrack> {
    return try {
        val arr = JSONArray(raw)
        val out = mutableListOf<NativeTrack>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val vid = obj.optString("videoId", "").trim()
            if (vid.isEmpty()) continue
            out.add(
                NativeTrack(
                    videoId = vid,
                    title = obj.optString("title", "Unknown Song"),
                    artist = obj.optString("artist", "Unknown Artist"),
                    thumbnail = obj.optString("thumbnail", ""),
                    durationText = obj.optString("durationText", "")
                )
            )
        }
        out
    } catch (_: Exception) {
        emptyList()
    }
}
