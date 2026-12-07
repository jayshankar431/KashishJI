package com.kashish.world

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.Coil
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

enum class NativeRepeatMode { OFF, ALL, ONE }

@Immutable
data class NativeSongItem(
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnail: String,
    val durationText: String = ""
)

@Immutable
data class NativeEqState(
    val preset: String = "Flat",
    val bassDb: Int = 0,
    val midDb: Int = 0,
    val trebleDb: Int = 0
)

@Immutable
data class NativeUserPlaylist(
    val id: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val tracks: List<NativeSongItem> = emptyList()
)

private data class EqPresetSpec(
    val name: String,
    val bass: Int,
    val mid: Int,
    val treble: Int
)

private val EQ_PRESETS = listOf(
    EqPresetSpec("Flat", 0, 0, 0),
    EqPresetSpec("Bass Boost", 6, 0, 2),
    EqPresetSpec("Vocal", -1, 4, 3),
    EqPresetSpec("Romantic", 3, 2, 1),
    EqPresetSpec("Crystal", 1, 1, 5)
)

private val MELODIES_MOODS = listOf(
    "All" to "Bollywood romantic hits Hindi songs",
    "Romantic" to "Romantic Bollywood love songs Arijit Singh",
    "Relax" to "Chill Hindi acoustic soothing songs",
    "Sad" to "Emotional heartbreak Bollywood songs",
    "Lo-Fi" to "Bollywood slow reverb lofi chill",
    "Punjabi" to "Latest Punjabi romantic hits AP Dhillon Diljit",
    "Party" to "Bollywood upbeat dance party songs",
    "Workout" to "High energy Hindi Punjabi workout songs",
    "Focus" to "Peaceful instrumental study piano music"
)

private const val QUICK_PICKS_TARGET_COUNT = 36

/**
 * Shared singleton session controller for native Melodies playback, queue, Quick Picks cache,
 * and Equalizer persistence so switching tabs never drops playback, queue, or EQ state,
 * and lock-screen / notification media actions ("next", "prev", "toggle") work seamlessly.
 */
object NativeMusicSession {
    private const val EQ_PREFS = "kashish_native_eq_v3"
    private const val PLAYLISTS_PREFS = "kashish_native_playlists_v1"
    private val sessionScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _queue = MutableStateFlow<List<NativeSongItem>>(emptyList())
    val queue: StateFlow<List<NativeSongItem>> = _queue.asStateFlow()

    private val _upNextRecommendations = MutableStateFlow<List<NativeSongItem>>(emptyList())
    val upNextRecommendations: StateFlow<List<NativeSongItem>> = _upNextRecommendations.asStateFlow()

    private val _upNextFilter = MutableStateFlow("All")
    val upNextFilter: StateFlow<String> = _upNextFilter.asStateFlow()

    private val _quickPicks = MutableStateFlow<List<NativeSongItem>>(emptyList())
    val quickPicks: StateFlow<List<NativeSongItem>> = _quickPicks.asStateFlow()

    private val _quickPicksSeedLabel = MutableStateFlow("Personalized for you")
    val quickPicksSeedLabel: StateFlow<String> = _quickPicksSeedLabel.asStateFlow()

    private val _isQuickPicksLoading = MutableStateFlow(false)
    val isQuickPicksLoading: StateFlow<Boolean> = _isQuickPicksLoading.asStateFlow()

    private val _eqState = MutableStateFlow(NativeEqState())
    val eqState: StateFlow<NativeEqState> = _eqState.asStateFlow()

    private val _shuffleEnabled = MutableStateFlow(false)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(NativeRepeatMode.OFF)
    val repeatMode: StateFlow<NativeRepeatMode> = _repeatMode.asStateFlow()

    private val _lastSkipDirection = MutableStateFlow(1)
    val lastSkipDirection: StateFlow<Int> = _lastSkipDirection.asStateFlow()

    private val _sleepTimerSecLeft = MutableStateFlow(0)
    val sleepTimerSecLeft: StateFlow<Int> = _sleepTimerSecLeft.asStateFlow()

    private val _sleepAtEndOfTrack = MutableStateFlow(false)
    val sleepAtEndOfTrack: StateFlow<Boolean> = _sleepAtEndOfTrack.asStateFlow()

    private val _playlists = MutableStateFlow<List<NativeUserPlaylist>>(emptyList())
    val playlists: StateFlow<List<NativeUserPlaylist>> = _playlists.asStateFlow()

    private val queueLock = Any()
    private val navigationGeneration = AtomicLong(0L)
    private var sleepTimerJob: Job? = null
    @Volatile
    private var relatedQueueJob: Job? = null
    private val playHistory = ArrayDeque<NativeSongItem>()
    @Volatile
    private var currentActiveSong: NativeSongItem? = null
    @Volatile
    private var currentQueueIndex: Int = -1
    private val _isUpNextLoading = MutableStateFlow(false)
    val isUpNextLoading: StateFlow<Boolean> = _isUpNextLoading.asStateFlow()
    @Volatile
    private var sessionAppContext: Context? = null

    private val attemptedQuickPickKeys = HashSet<String>()
    @Volatile
    private var eqInitialized = false
    @Volatile
    private var playlistsLoaded = false

    fun ensurePlaylistsLoaded(context: Context) {
        if (playlistsLoaded) return
        val appCtx = context.applicationContext
        synchronized(queueLock) {
            if (playlistsLoaded) return
            playlistsLoaded = true
            val prefs = appCtx.getSharedPreferences(PLAYLISTS_PREFS, Context.MODE_PRIVATE)
            val raw = prefs.getString("playlists_json", null)
            if (raw.isNullOrBlank()) {
                _playlists.value = emptyList()
                return
            }
            val parsed = mutableListOf<NativeUserPlaylist>()
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim()
                    val name = obj.optString("name", "").trim()
                    if (id.isEmpty() || name.isEmpty()) continue
                    val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    val tracksArr = obj.optJSONArray("tracks")
                    val tracks = mutableListOf<NativeSongItem>()
                    if (tracksArr != null) {
                        for (j in 0 until tracksArr.length()) {
                            val tObj = tracksArr.optJSONObject(j) ?: continue
                            val vid = tObj.optString("videoId", "").trim()
                            if (vid.isEmpty()) continue
                            tracks.add(
                                NativeSongItem(
                                    videoId = vid,
                                    title = tObj.optString("title", "Unknown Song"),
                                    artist = tObj.optString("artist", "Music Artist"),
                                    thumbnail = tObj.optString("thumbnail", ""),
                                    durationText = tObj.optString("durationText", "")
                                )
                            )
                        }
                    }
                    parsed.add(
                        NativeUserPlaylist(
                            id = id,
                            name = name,
                            createdAt = createdAt,
                            tracks = tracks
                        )
                    )
                }
            } catch (_: Exception) {
            }
            _playlists.value = parsed
        }
    }

    private fun persistPlaylistsLocked(context: Context, list: List<NativeUserPlaylist>) {
        val arr = JSONArray()
        list.forEach { pl ->
            val tracksArr = JSONArray()
            pl.tracks.forEach { tr ->
                tracksArr.put(
                    JSONObject().apply {
                        put("videoId", tr.videoId)
                        put("title", tr.title)
                        put("artist", tr.artist)
                        put("thumbnail", tr.thumbnail)
                        put("durationText", tr.durationText)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("id", pl.id)
                    put("name", pl.name)
                    put("createdAt", pl.createdAt)
                    put("tracks", tracksArr)
                }
            )
        }
        context.applicationContext
            .getSharedPreferences(PLAYLISTS_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("playlists_json", arr.toString())
            .apply()
    }

    fun createPlaylist(
        context: Context,
        rawName: String,
        initialTrack: NativeSongItem? = null
    ): NativeUserPlaylist? {
        val cleanName = rawName.trim()
        if (cleanName.isEmpty()) return null
        ensurePlaylistsLoaded(context)
        val created = NativeUserPlaylist(
            id = "pl_${System.currentTimeMillis()}_${(1000..9999).random()}",
            name = cleanName,
            createdAt = System.currentTimeMillis(),
            tracks = if (initialTrack != null && initialTrack.videoId.isNotBlank()) listOf(initialTrack) else emptyList()
        )
        synchronized(queueLock) {
            val next = listOf(created) + _playlists.value
            _playlists.value = next
            persistPlaylistsLocked(context, next)
        }
        return created
    }

    fun toggleTrackInPlaylist(
        context: Context,
        playlistId: String,
        song: NativeSongItem
    ): Boolean {
        if (song.videoId.isBlank()) return false
        ensurePlaylistsLoaded(context)
        var added = false
        synchronized(queueLock) {
            val next = _playlists.value.map { pl ->
                if (pl.id != playlistId) {
                    pl
                } else {
                    val exists = pl.tracks.any { it.videoId == song.videoId }
                    if (exists) {
                        added = false
                        pl.copy(tracks = pl.tracks.filterNot { it.videoId == song.videoId })
                    } else {
                        added = true
                        pl.copy(tracks = listOf(song) + pl.tracks)
                    }
                }
            }
            _playlists.value = next
            persistPlaylistsLocked(context, next)
        }
        return added
    }

    fun removeTrackFromPlaylist(context: Context, playlistId: String, videoId: String) {
        ensurePlaylistsLoaded(context)
        synchronized(queueLock) {
            val next = _playlists.value.map { pl ->
                if (pl.id != playlistId) pl else pl.copy(tracks = pl.tracks.filterNot { it.videoId == videoId })
            }
            _playlists.value = next
            persistPlaylistsLocked(context, next)
        }
    }

    fun deletePlaylist(context: Context, playlistId: String) {
        ensurePlaylistsLoaded(context)
        synchronized(queueLock) {
            val next = _playlists.value.filterNot { it.id == playlistId }
            _playlists.value = next
            persistPlaylistsLocked(context, next)
        }
    }

    fun initEq(context: Context) {
        val appCtx = context.applicationContext
        sessionAppContext = appCtx
        ensurePlaylistsLoaded(appCtx)
        NativeMusicPlayerEngine.onTrackEndedListener = {
            handleTrackEnded(appCtx)
        }
        NativeMusicPlayerEngine.onSkipNextListener = {
            skipNext(appCtx)
        }
        NativeMusicPlayerEngine.onSkipPreviousListener = {
            skipPrevious(appCtx)
        }
        if (eqInitialized) return
        eqInitialized = true
        val prefs = appCtx.getSharedPreferences(EQ_PREFS, Context.MODE_PRIVATE)
        val bass = prefs.getInt("bass", 0).coerceIn(-12, 12)
        val mid = prefs.getInt("mid", 0).coerceIn(-12, 12)
        val treble = prefs.getInt("treble", 0).coerceIn(-12, 12)
        val isFlat = bass == 0 && mid == 0 && treble == 0
        val savedPreset = prefs.getString("preset", "Flat") ?: "Flat"
        val resolvedPreset = if (isFlat) "Flat" else savedPreset
        _eqState.value = NativeEqState(resolvedPreset, bass, mid, treble)
        NativeMusicPlayerEngine.applyEqualizer(
            appCtx,
            bass,
            mid,
            treble,
            resolvedPreset
        )
    }

    fun toggleShuffle() {
        _shuffleEnabled.value = !_shuffleEnabled.value
    }

    fun cycleRepeatMode() {
        _repeatMode.value = when (_repeatMode.value) {
            NativeRepeatMode.OFF -> NativeRepeatMode.ALL
            NativeRepeatMode.ALL -> NativeRepeatMode.ONE
            NativeRepeatMode.ONE -> NativeRepeatMode.OFF
        }
    }

    fun setSleepTimerMinutes(minutes: Int) {
        sleepTimerJob?.cancel()
        _sleepAtEndOfTrack.value = false
        if (minutes <= 0) {
            _sleepTimerSecLeft.value = 0
            return
        }
        val totalSec = minutes * 60
        _sleepTimerSecLeft.value = totalSec
        sleepTimerJob = sessionScope.launch {
            var remaining = totalSec
            while (remaining > 0) {
                delay(1_000L)
                remaining--
                _sleepTimerSecLeft.value = remaining
            }
            NativeMusicPlayerEngine.pause()
        }
    }

    fun setSleepAtEndOfTrack() {
        sleepTimerJob?.cancel()
        _sleepTimerSecLeft.value = 0
        _sleepAtEndOfTrack.value = true
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        _sleepTimerSecLeft.value = 0
        _sleepAtEndOfTrack.value = false
    }

    private fun handleTrackEnded(context: Context) {
        if (_sleepAtEndOfTrack.value) {
            _sleepAtEndOfTrack.value = false
            NativeMusicPlayerEngine.pause()
            return
        }
        when (_repeatMode.value) {
            NativeRepeatMode.ONE -> {
                NativeMusicPlayerEngine.seekTo(0.0)
                NativeMusicPlayerEngine.resume()
                return
            }
            NativeRepeatMode.OFF -> {
                val (list, idx) = synchronized(queueLock) {
                    val activeList = _queue.value.ifEmpty { _quickPicks.value }
                    val curId = currentActiveSong?.videoId ?: NativeMusicPlayerEngine.playbackStateFlow.value.videoId
                    val resolvedIdx = if (currentQueueIndex in activeList.indices && activeList[currentQueueIndex].videoId == curId) {
                        currentQueueIndex
                    } else {
                        activeList.indexOfFirst { it.videoId == curId }
                    }
                    activeList to resolvedIdx
                }
                if (list.isEmpty()) return
                if (!_shuffleEnabled.value && (idx < 0 || idx >= list.lastIndex)) {
                    return
                }
                skipNext(context)
            }
            NativeRepeatMode.ALL -> {
                skipNext(context)
            }
        }
    }

    fun updateEq(context: Context, bassDb: Int, midDb: Int, trebleDb: Int, presetName: String) {
        val b = bassDb.coerceIn(-12, 12)
        val m = midDb.coerceIn(-12, 12)
        val tr = trebleDb.coerceIn(-12, 12)
        val isFlat = b == 0 && m == 0 && tr == 0
        val finalPreset = if (isFlat) "Flat" else presetName.ifBlank { "Custom" }
        _eqState.value = NativeEqState(finalPreset, b, m, tr)
        context.applicationContext.getSharedPreferences(EQ_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("preset", finalPreset)
            .putInt("bass", b)
            .putInt("mid", m)
            .putInt("treble", tr)
            .apply()
        NativeMusicPlayerEngine.applyEqualizer(context.applicationContext, b, m, tr, finalPreset)
    }

    fun playSong(
        context: Context,
        song: NativeSongItem,
        sourceList: List<NativeSongItem> = emptyList(),
        recordHistory: Boolean = true,
        preserveQueueOrder: Boolean = false,
        skipDirection: Int = 1
    ) {
        val appCtx = context.applicationContext
        initEq(appCtx)
        _lastSkipDirection.value = if (skipDirection < 0) -1 else 1

        val gen: Long
        val updatedQueue: List<NativeSongItem>
        val activeIdx: Int

        synchronized(queueLock) {
            gen = navigationGeneration.incrementAndGet()
            relatedQueueJob?.cancel()
            relatedQueueJob = null

            val prevActive = currentActiveSong
            if (recordHistory && prevActive != null && prevActive.videoId != song.videoId) {
                if (playHistory.lastOrNull()?.videoId != prevActive.videoId) {
                    playHistory.addLast(prevActive)
                    if (playHistory.size > 50) {
                        playHistory.removeFirst()
                    }
                }
            }
            currentActiveSong = song

            val baseSource = if (sourceList.isNotEmpty()) sourceList else _queue.value
            val existingIdx = baseSource.indexOfFirst { it.videoId == song.videoId }
            updatedQueue = when {
                preserveQueueOrder && existingIdx >= 0 -> baseSource
                existingIdx >= 0 && sourceList.isNotEmpty() -> baseSource
                else -> listOf(song) + baseSource.filter { it.videoId != song.videoId }
            }
            activeIdx = updatedQueue.indexOfFirst { it.videoId == song.videoId }.coerceAtLeast(0)
            currentQueueIndex = activeIdx
            _queue.value = updatedQueue
        }

        NativeMusicPlayerEngine.playTrack(
            context = appCtx,
            videoId = song.videoId,
            title = song.title,
            artist = song.artist,
            thumbnail = song.thumbnail,
            startSeconds = 0.0
        )

        // Preload immediate next candidate in queue
        val immediateNext = updatedQueue.getOrNull(activeIdx + 1)
            ?: if (updatedQueue.size > 1) updatedQueue.firstOrNull() else null
        if (immediateNext != null && immediateNext.videoId != song.videoId) {
            NativeMusicPlayerEngine.preloadTrack(immediateNext.videoId, immediateNext.title, immediateNext.artist)
        }

        // Only expand Up Next radio recommendations when starting a fresh pick or near the tail of the queue,
        // and strictly guard updates with the monotonic navigationGeneration token so rapid taps never scramble indices.
        val shouldFetchRadio = !preserveQueueOrder || (updatedQueue.size - 1 - activeIdx) <= 2
        if (shouldFetchRadio) {
            relatedQueueJob = sessionScope.launch {
                _isUpNextLoading.value = true
                try {
                    val rawRelated = NativeMediaDataService.fetchRelatedUpNextSongsSync(
                        context = appCtx,
                        videoId = song.videoId,
                        title = song.title,
                        artist = song.artist,
                        moodFilter = _upNextFilter.value
                    )
                    if (gen != navigationGeneration.get()) return@launch
                    val relatedSongs = parseNativeSongsJson(rawRelated)
                    if (relatedSongs.isNotEmpty()) {
                        _upNextRecommendations.value = relatedSongs
                    }
                    if (relatedSongs.isNotEmpty() && gen == navigationGeneration.get()) {
                        var firstUpNext: NativeSongItem? = null
                        synchronized(queueLock) {
                            if (gen != navigationGeneration.get() || currentActiveSong?.videoId != song.videoId) {
                                return@synchronized
                            }
                            val currentQ = _queue.value
                            val idx = currentQ.indexOfFirst { it.videoId == song.videoId }
                            if (idx < 0) return@synchronized

                            val prefix = currentQ.subList(0, idx + 1)
                            val existingTail = currentQ.subList(idx + 1, currentQ.size)
                            val merged = LinkedHashMap<String, NativeSongItem>()
                            for (item in prefix) {
                                merged[item.videoId] = item
                            }
                            if (preserveQueueOrder) {
                                // Keep existing queue order intact ahead of new recommendations
                                for (item in existingTail) {
                                    if (!merged.containsKey(item.videoId) && merged.size < 40) {
                                        merged[item.videoId] = item
                                    }
                                }
                                for (rel in relatedSongs) {
                                    if (!merged.containsKey(rel.videoId) && merged.size < 40) {
                                        merged[rel.videoId] = rel
                                    }
                                }
                            } else {
                                for (rel in relatedSongs) {
                                    if (!merged.containsKey(rel.videoId) && merged.size < 40) {
                                        merged[rel.videoId] = rel
                                    }
                                }
                                for (item in existingTail) {
                                    if (!merged.containsKey(item.videoId) && merged.size < 40) {
                                        merged[item.videoId] = item
                                    }
                                }
                            }
                            val finalQueue = merged.values.toList()
                            _queue.value = finalQueue
                            currentQueueIndex = idx
                            firstUpNext = finalQueue.getOrNull(idx + 1)
                        }
                        if (gen == navigationGeneration.get()) {
                            firstUpNext?.let { upNext ->
                                NativeMusicPlayerEngine.preloadTrack(
                                    upNext.videoId,
                                    upNext.title,
                                    upNext.artist
                                )
                            }
                        }
                    }
                } catch (_: Exception) {
                } finally {
                    if (gen == navigationGeneration.get()) {
                        _isUpNextLoading.value = false
                    }
                }
            }
        } else {
            _isUpNextLoading.value = false
        }

        sessionScope.launch {
            try {
                NativeAppDatabase.getInstance(appCtx).dao().upsertRecentTrack(
                    RecentTrackEntity(
                        videoId = song.videoId,
                        title = song.title,
                        artist = song.artist,
                        thumbnail = song.thumbnail,
                        durationText = song.durationText,
                        playedAtMs = System.currentTimeMillis()
                    )
                )
            } catch (_: Exception) {}
        }
    }

    fun togglePlayPause() {
        val st = NativeMusicPlayerEngine.playbackStateFlow.value
        if (st.videoId.isEmpty()) return
        if (st.isPlaying) {
            NativeMusicPlayerEngine.pause()
        } else {
            NativeMusicPlayerEngine.resume()
        }
    }

    fun skipNext(context: Context) {
        val (nextSong, listSnapshot) = synchronized(queueLock) {
            val list = _queue.value.ifEmpty { _quickPicks.value }
            if (list.isEmpty()) return
            val currentId = currentActiveSong?.videoId
                ?: NativeMusicPlayerEngine.playbackStateFlow.value.videoId
            val next = if (_shuffleEnabled.value && list.size > 1) {
                val candidates = list.filter { it.videoId != currentId }
                candidates.randomOrNull() ?: list.first()
            } else {
                val idx = if (currentQueueIndex in list.indices && list[currentQueueIndex].videoId == currentId) {
                    currentQueueIndex
                } else {
                    list.indexOfFirst { it.videoId == currentId }
                }
                val nextIdx = if (idx >= 0) (idx + 1) % list.size else 0
                list[nextIdx]
            }
            next to list
        }
        playSong(
            context = context,
            song = nextSong,
            sourceList = listSnapshot,
            recordHistory = true,
            preserveQueueOrder = true,
            skipDirection = 1
        )
    }

    fun skipPrevious(context: Context) {
        if (NativeMusicPlayerEngine.getCurrentPositionSec() > 4.0) {
            NativeMusicPlayerEngine.seekTo(0.0)
            return
        }
        val (prevSong, listSnapshot) = synchronized(queueLock) {
            val list = _queue.value.ifEmpty { _quickPicks.value }
            val currentId = currentActiveSong?.videoId
                ?: NativeMusicPlayerEngine.playbackStateFlow.value.videoId
            while (playHistory.isNotEmpty()) {
                val candidate = playHistory.removeLast()
                if (candidate.videoId != currentId) {
                    return@synchronized candidate to list
                }
            }
            if (list.isEmpty()) return
            val idx = if (currentQueueIndex in list.indices && list[currentQueueIndex].videoId == currentId) {
                currentQueueIndex
            } else {
                list.indexOfFirst { it.videoId == currentId }
            }
            val prevIdx = if (idx > 0) idx - 1 else list.lastIndex
            list[prevIdx] to list
        }
        playSong(
            context = context,
            song = prevSong,
            sourceList = listSnapshot,
            recordHistory = false,
            preserveQueueOrder = true,
            skipDirection = -1
        )
    }

    fun toggleFavorite(context: Context, song: NativeSongItem) {
        val appCtx = context.applicationContext
        sessionScope.launch {
            try {
                val dao = NativeAppDatabase.getInstance(appCtx).dao()
                if (dao.isFavorite(song.videoId)) {
                    dao.deleteFavorite(song.videoId)
                } else {
                    dao.insertFavorite(
                        FavoriteTrackEntity(
                            videoId = song.videoId,
                            title = song.title,
                            artist = song.artist,
                            thumbnail = song.thumbnail,
                            durationText = song.durationText,
                            addedAtMs = System.currentTimeMillis()
                        )
                    )
                }
            } catch (_: Exception) {}
        }
    }

    fun addToQueue(song: NativeSongItem) {
        synchronized(queueLock) {
            val current = _queue.value
            if (current.none { it.videoId == song.videoId }) {
                _queue.value = current + song
            }
        }
    }

    fun playNext(song: NativeSongItem) {
        synchronized(queueLock) {
            val current = _queue.value
            val activeId = currentActiveSong?.videoId ?: NativeMusicPlayerEngine.playbackStateFlow.value.videoId
            val activeIdx = current.indexOfFirst { it.videoId == activeId }
            val withoutSong = current.filter { it.videoId != song.videoId }
            if (activeIdx >= 0) {
                val list = withoutSong.toMutableList()
                val newActiveIdx = list.indexOfFirst { it.videoId == activeId }.coerceAtLeast(0)
                val targetIdx = (newActiveIdx + 1).coerceAtMost(list.size)
                list.add(targetIdx, song)
                _queue.value = list
                currentQueueIndex = newActiveIdx
            } else {
                _queue.value = listOf(song) + withoutSong
                currentQueueIndex = 0
            }
        }
    }

    fun removeFromQueue(song: NativeSongItem) {
        synchronized(queueLock) {
            val updated = _queue.value.filter { it.videoId != song.videoId }
            _queue.value = updated
            val activeId = currentActiveSong?.videoId
            if (activeId != null) {
                currentQueueIndex = updated.indexOfFirst { it.videoId == activeId }
            }
        }
    }

    fun clearQueueExceptCurrent() {
        synchronized(queueLock) {
            val current = _queue.value
            val activeId = currentActiveSong?.videoId ?: NativeMusicPlayerEngine.playbackStateFlow.value.videoId
            val activeSong = current.firstOrNull { it.videoId == activeId } ?: currentActiveSong
            if (activeSong != null) {
                _queue.value = listOf(activeSong)
                currentQueueIndex = 0
            }
        }
    }

    fun startQuickPicksRadio(context: Context) {
        val picks = _quickPicks.value
        if (picks.isNotEmpty()) {
            playSong(context, picks.first(), picks)
        }
    }

    fun setFilterAndReloadUpNext(context: Context, filter: String) {
        val song = currentActiveSong ?: return
        val appCtx = context.applicationContext
        _upNextFilter.value = filter
        val gen = navigationGeneration.get()
        relatedQueueJob?.cancel()
        relatedQueueJob = sessionScope.launch {
            _isUpNextLoading.value = true
            try {
                val rawRelated = NativeMediaDataService.fetchRelatedUpNextSongsSync(
                    context = appCtx,
                    videoId = song.videoId,
                    title = song.title,
                    artist = song.artist,
                    moodFilter = filter
                )
                if (gen != navigationGeneration.get()) return@launch
                val relatedSongs = parseNativeSongsJson(rawRelated)
                if (relatedSongs.isNotEmpty()) {
                    _upNextRecommendations.value = relatedSongs
                }
            } catch (_: Exception) {
            } finally {
                if (gen == navigationGeneration.get()) {
                    _isUpNextLoading.value = false
                }
            }
        }
    }

    /**
     * Loads 36 deduplicated Quick Picks related to the last 5 played tracks (or active mood),
     * pulling YouTube Music's official Automix Radio recommendations for authentic similarity.
     */
    fun ensureQuickPicksLoaded(
        context: Context,
        mood: String,
        recentTracks: List<RecentTrackEntity>,
        forceRefresh: Boolean = false
    ) {
        val last5 = recentTracks.take(5)
        val seedKey = if (mood == "All" && last5.isNotEmpty()) {
            "all::" + last5.joinToString("|") { it.videoId }
        } else {
            "mood::$mood"
        }

        if (!forceRefresh && attemptedQuickPickKeys.contains(seedKey) && _quickPicks.value.isNotEmpty()) {
            return
        }
        if (!forceRefresh && attemptedQuickPickKeys.contains(seedKey)) {
            return
        }
        attemptedQuickPickKeys.add(seedKey)

        val appCtx = context.applicationContext
        sessionScope.launch {
            _isQuickPicksLoading.value = true
            try {
                val collected = LinkedHashMap<String, NativeSongItem>()
                val recentIds = last5.map { it.videoId }.toSet()

                if (mood == "All" && last5.isNotEmpty()) {
                    val firstTrack = last5.first()
                    _quickPicksSeedLabel.value = "Similar to ${firstTrack.title}"
                    // 1. YouTube Music Automix Radio recommendations for top recent songs
                    for (track in last5.take(3)) {
                        if (collected.size >= QUICK_PICKS_TARGET_COUNT) break
                        try {
                            val rawAutomix = NativeMediaDataService.fetchRelatedUpNextSongsSync(
                                context = appCtx,
                                videoId = track.videoId,
                                title = track.title,
                                artist = track.artist
                            )
                            val automixSongs = parseNativeSongsJson(rawAutomix)
                            for (song in automixSongs) {
                                if (song.videoId.length == 11 &&
                                    !collected.containsKey(song.videoId) &&
                                    !recentIds.contains(song.videoId)
                                ) {
                                    collected[song.videoId] = song
                                    if (collected.size >= QUICK_PICKS_TARGET_COUNT) break
                                }
                            }
                        } catch (_: Exception) {}
                    }
                } else if (mood != "All") {
                    val moodQuery = MELODIES_MOODS.firstOrNull { it.first == mood }?.second
                        ?: "Bollywood romantic hits Hindi songs"
                    _quickPicksSeedLabel.value = "$mood vibe recommendations"
                    val rawSearch = NativeMediaDataService.searchYouTubeMusicSongsSync(appCtx, moodQuery)
                    val parsed = parseNativeSongsJson(rawSearch)
                    for (song in parsed) {
                        if (song.videoId.length == 11 && !collected.containsKey(song.videoId)) {
                            collected[song.videoId] = song
                        }
                    }
                    parsed.firstOrNull()?.let { topMoodSong ->
                        try {
                            val automix = NativeMediaDataService.fetchRelatedUpNextSongsSync(
                                context = appCtx,
                                videoId = topMoodSong.videoId,
                                title = topMoodSong.title,
                                artist = topMoodSong.artist,
                                moodFilter = mood
                            )
                            for (s in parseNativeSongsJson(automix)) {
                                if (!collected.containsKey(s.videoId)) {
                                    collected[s.videoId] = s
                                    if (collected.size >= QUICK_PICKS_TARGET_COUNT) break
                                }
                            }
                        } catch (_: Exception) {}
                    }
                } else {
                    _quickPicksSeedLabel.value = "Personalized for you"
                }

                // 2. Supplement if fewer than target count
                if (collected.size < QUICK_PICKS_TARGET_COUNT) {
                    val queries = mutableListOf<String>()
                    if (mood == "All" && last5.isNotEmpty()) {
                        last5.take(2).forEach { t ->
                            val art = t.artist.split(",", "&").firstOrNull()?.trim().orEmpty()
                            if (art.isNotBlank() && !art.equals("Music Artist", true)) {
                                queries.add("${t.title} $art similar songs")
                            }
                        }
                        queries.add("Bollywood trending romantic hits Hindi songs")
                    } else if (mood != "All") {
                        val moodQuery = MELODIES_MOODS.firstOrNull { it.first == mood }?.second
                            ?: "Bollywood romantic hits Hindi songs"
                        queries.add("$moodQuery top songs")
                    } else {
                        queries.add("Bollywood trending romantic hits Hindi songs")
                        queries.add("Top romantic love songs Hindi Arijit Singh")
                    }

                    for (q in queries) {
                        if (collected.size >= QUICK_PICKS_TARGET_COUNT) break
                        val rawJson = NativeMediaDataService.searchYouTubeMusicSongsSync(appCtx, q)
                        for (song in parseNativeSongsJson(rawJson)) {
                            if (song.videoId.length == 11 &&
                                !collected.containsKey(song.videoId) &&
                                (!recentIds.contains(song.videoId) || collected.size >= 24)
                            ) {
                                collected[song.videoId] = song
                                if (collected.size >= QUICK_PICKS_TARGET_COUNT) break
                            }
                        }
                    }
                }

                // 3. Fallback backfill
                if (collected.size < QUICK_PICKS_TARGET_COUNT) {
                    val fallbackJson = NativeMediaDataService.searchYouTubeMusicSongsSync(
                        appCtx,
                        "Arijit Singh Shreya Ghoshal Bollywood love songs"
                    )
                    for (song in parseNativeSongsJson(fallbackJson)) {
                        if (!collected.containsKey(song.videoId)) {
                            collected[song.videoId] = song
                            if (collected.size >= QUICK_PICKS_TARGET_COUNT) break
                        }
                    }
                }

                val finalList = collected.values.take(QUICK_PICKS_TARGET_COUNT)
                if (finalList.isNotEmpty()) {
                    _quickPicks.value = finalList
                    if (_queue.value.isEmpty()) {
                        _queue.value = finalList
                    }
                }
            } catch (_: Exception) {
                // Keep any existing quick picks gracefully
            } finally {
                _isQuickPicksLoading.value = false
            }
        }
    }
}

private fun parseNativeSongsJson(raw: String): List<NativeSongItem> {
    if (raw.isBlank() || raw == "[]") return emptyList()
    return try {
        val arr = JSONArray(raw)
        val out = ArrayList<NativeSongItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val vid = o.optString("videoId", o.optString("id", "")).trim()
            if (vid.length != 11) continue
            out.add(
                NativeSongItem(
                    videoId = vid,
                    title = o.optString("title", "Untitled Song"),
                    artist = o.optString("artist", "Music Artist"),
                    thumbnail = o.optString("thumbnail", "https://i.ytimg.com/vi/$vid/hqdefault.jpg"),
                    durationText = o.optString("durationText", "")
                )
            )
        }
        out
    } catch (_: Exception) {
        emptyList()
    }
}

private fun formatDurationMmSs(seconds: Double): String {
    val total = seconds.toInt().coerceAtLeast(0)
    val m = total / 60
    val s = total % 60
    return "$m:${s.toString().padStart(2, '0')}"
}

@Composable
fun NativeMusicPlayerScreen(
    initialSearchQuery: String,
    bottomInsetDp: Int,
    onConsumeInitialQuery: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenLibrary: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val keyboard = LocalSoftwareKeyboardController.current
    val t = LocalKashishTheme.current

    val dao = remember(context) { NativeAppDatabase.getInstance(context).dao() }
    val recentTracks by dao.observeRecentTracks().collectAsStateWithLifecycle(initialValue = emptyList())
    val favorites by dao.observeFavorites().collectAsStateWithLifecycle(initialValue = emptyList())
    val favoriteIds = remember(favorites) { favorites.map { it.videoId }.toSet() }

    // Observe ONLY activeVideoId (not 1s position ticks) so LazyColumn scrolling stays locked at 120fps during playback!
    val activeVideoId by remember {
        NativeMusicPlayerEngine.playbackStateFlow
            .map { it.videoId }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = NativeMusicPlayerEngine.playbackStateFlow.value.videoId)
    val quickPicks by NativeMusicSession.quickPicks.collectAsStateWithLifecycle()
    val seedLabel by NativeMusicSession.quickPicksSeedLabel.collectAsStateWithLifecycle()
    val isQuickPicksLoading by NativeMusicSession.isQuickPicksLoading.collectAsStateWithLifecycle()
    val eqState by NativeMusicSession.eqState.collectAsStateWithLifecycle()

    var selectedMood by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var isFullSearchOpen by remember { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<NativeSongItem>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        NativeMusicSession.initEq(context)
    }

    LaunchedEffect(selectedMood, recentTracks.take(5).map { it.videoId }) {
        NativeMusicSession.ensureQuickPicksLoaded(
            context = context,
            mood = selectedMood,
            recentTracks = recentTracks
        )
    }

    fun performSearch(q: String) {
        val clean = q.trim()
        if (clean.isEmpty()) {
            searchResults = emptyList()
            return
        }
        keyboard?.hide()
        scope.launch {
            isSearching = true
            val found = withContext(Dispatchers.IO) {
                parseNativeSongsJson(NativeMediaDataService.searchYouTubeMusicSongsSync(context, clean))
            }
            searchResults = found
            isSearching = false
        }
    }

    LaunchedEffect(initialSearchQuery) {
        if (initialSearchQuery.isNotBlank()) {
            searchQuery = initialSearchQuery
            performSearch(initialSearchQuery)
            onConsumeInitialQuery()
        }
    }

    val isEqActive = eqState.bassDb != 0 || eqState.midDb != 0 || eqState.trebleDb != 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 10.dp,
            bottom = (bottomInsetDp + 24).dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Web-Style Pill Search Trigger Bar + Equalizer + Library Header Row
        item(key = "melodies_search_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.inputBg)
                        .border(1.dp, t.ytmBorder, RoundedCornerShape(999.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isFullSearchOpen = true
                        }
                        .padding(start = 14.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = t.ytmAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = searchQuery.trim().ifBlank { "Search songs, artists, albums..." },
                        color = if (searchQuery.isNotBlank()) t.ytmText else t.ytmTextMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (searchQuery.isNotBlank()) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                searchQuery = ""
                                searchResults = emptyList()
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = t.ytmTextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Equalizer Button with active non-Flat indicator dot
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(if (isEqActive) t.ytmAccentSoft else t.ytmSurface)
                        .border(
                            1.dp,
                            if (isEqActive) t.ytmAccent else t.ytmBorder,
                            CircleShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenEqualizer()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Equalizer,
                        contentDescription = "Equalizer",
                        tint = if (isEqActive) t.ytmAccent else t.ytmText,
                        modifier = Modifier.size(21.dp)
                    )
                    if (isEqActive) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(9.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(t.ytmAccent)
                        )
                    }
                }

                // Library Button
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(t.ytmSurface)
                        .border(1.dp, t.ytmBorder, CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenLibrary()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = "Library",
                        tint = t.ytmText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 1B. Subtle Signature Badge — Music Player Header
        item(key = "melodies_signature_badge") {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.ytmSurface)
                        .border(1.dp, t.ytmBorder, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Crafted with",
                        color = t.ytmTextMuted,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(Color(0x33F43F5E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Love",
                            tint = Color(0xFFF43F5E),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                    Text(
                        text = "by Jay",
                        color = t.ytmText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2. Mood Chips Row
        item(key = "melodies_mood_chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(MELODIES_MOODS, key = { it.first }) { (mood, _) ->
                    val active = selectedMood == mood && searchResults.isEmpty()
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) t.ytmChipActiveBg else t.ytmChipBg)
                            .border(
                                1.dp,
                                if (active) t.ytmChipActiveBg else t.ytmBorder,
                                RoundedCornerShape(999.dp)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                searchQuery = ""
                                searchResults = emptyList()
                                selectedMood = mood
                            }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = mood,
                            color = if (active) t.ytmChipActiveText else t.ytmChipText,
                            fontSize = 12.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 3. Search Results View (when searching)
        if (isSearching) {
            item(key = "melodies_searching") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = t.ytmAccent)
                }
            }
        } else if (searchResults.isNotEmpty()) {
            item(key = "search_results_title") {
                Text(
                    text = "Search Results (${searchResults.size})",
                    color = t.ytmText,
                    fontSize = 17.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }
            items(searchResults, key = { "sr_${it.videoId}" }, contentType = { "song_row" }) { song ->
                SongListRowCard(
                    song = song,
                    isActive = activeVideoId == song.videoId,
                    isFavorite = favoriteIds.contains(song.videoId),
                    onPlay = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        NativeMusicSession.playSong(context, song, searchResults)
                        onOpenNowPlaying()
                    },
                    onToggleFavorite = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        NativeMusicSession.toggleFavorite(context, song)
                    }
                )
            }
        } else {
            // 4. "Listen again" Horizontal Row (from Room recent_tracks, 1:1 square covers)
            if (recentTracks.isNotEmpty()) {
                item(key = "listen_again_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Listen again",
                                color = t.ytmText,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Recent ${recentTracks.size}",
                                color = t.ytmTextMuted,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(recentTracks.take(12), key = { "rec_${it.videoId}" }) { rec ->
                                val song = NativeSongItem(
                                    videoId = rec.videoId,
                                    title = rec.title,
                                    artist = rec.artist,
                                    thumbnail = rec.thumbnail,
                                    durationText = rec.durationText
                                )
                                val isCurrent = activeVideoId == song.videoId
                                Column(
                                    modifier = Modifier
                                        .width(108.dp)
                                        .kashishTouchClickable(pressedScale = 0.95f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val recList = recentTracks.map {
                                                NativeSongItem(it.videoId, it.title, it.artist, it.thumbnail, it.durationText)
                                            }
                                            NativeMusicSession.playSong(context, song, recList)
                                        }
                                        .padding(bottom = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(t.ytmSurfaceElevated)
                                            .border(
                                                if (isCurrent) 2.dp else 1.dp,
                                                if (isCurrent) t.ytmAccent else t.ytmBorder,
                                                RoundedCornerShape(14.dp)
                                            )
                                    ) {
                                        AsyncImage(
                                            model = song.thumbnail,
                                            contentDescription = song.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = song.title,
                                        color = if (isCurrent) t.ytmAccent else t.ytmText,
                                        fontSize = 12.sp,
                                        lineHeight = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                    Text(
                                        text = song.artist,
                                        color = t.ytmTextMuted,
                                        fontSize = 10.5.sp,
                                        lineHeight = 13.5.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. "Quick picks" 3-Column Grid (36 deduplicated tracks related to last 5 played songs)
            item(key = "quick_picks_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Quick picks",
                            color = t.ytmText,
                            fontSize = 19.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = seedLabel,
                            color = t.ytmTextMuted,
                            fontSize = 11.5.sp
                        )
                    }
                    if (quickPicks.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(t.ytmSurfaceElevated)
                                .border(1.dp, t.ytmBorder, RoundedCornerShape(999.dp))
                                .kashishLiquidPress(pressedScale = 0.94f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    NativeMusicSession.startQuickPicksRadio(context)
                                    onOpenNowPlaying()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Start Radio",
                                tint = t.ytmAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Start Radio",
                                color = t.ytmText,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (isQuickPicksLoading && quickPicks.isEmpty()) {
                item(key = "quick_picks_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = t.ytmAccent)
                    }
                }
            } else {
                val rows = quickPicks.chunked(3)
                itemsIndexed(rows, key = { rowIdx, rowSongs ->
                    "qp_row_${rowIdx}_${rowSongs.firstOrNull()?.videoId.orEmpty()}"
                }) { _, rowSongs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowSongs.forEach { song ->
                            val isCurrent = activeVideoId == song.videoId
                            QuickPickSquareTile(
                                song = song,
                                isActive = isCurrent,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    NativeMusicSession.playSong(context, song, quickPicks)
                                }
                            )
                        }
                        repeat(3 - rowSongs.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (isFullSearchOpen) {
        NativeMusicSearchOverlay(
            initialQuery = searchQuery,
            activeVideoId = activeVideoId,
            favoriteIds = favoriteIds,
            onClose = { isFullSearchOpen = false },
            onSelectSong = { song, queue, committedQuery ->
                searchQuery = committedQuery
                NativeMusicSession.playSong(context, song, queue)
            },
            onExpandMiniPlayer = {
                isFullSearchOpen = false
                onOpenNowPlaying()
            },
            onToggleFavorite = { song ->
                NativeMusicSession.toggleFavorite(context, song)
            }
        )
    }
}

@Composable
private fun NativeMusicSearchOverlay(
    initialQuery: String,
    activeVideoId: String,
    favoriteIds: Set<String>,
    onClose: () -> Unit,
    onSelectSong: (NativeSongItem, List<NativeSongItem>, String) -> Unit,
    onExpandMiniPlayer: () -> Unit,
    onToggleFavorite: (NativeSongItem) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val t = LocalKashishTheme.current
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    val prefs = remember(context) {
        context.getSharedPreferences("kashish_native_music", android.content.Context.MODE_PRIVATE)
    }
    var recentSearches by remember {
        mutableStateOf(
            try {
                val arr = JSONArray(prefs.getString("recent_searches_json", "[]") ?: "[]")
                List(arr.length()) { i -> arr.optString(i, "") }.filter { it.isNotBlank() }
            } catch (_: Exception) {
                emptyList()
            }
        )
    }

    fun persistRecent(list: List<String>) {
        recentSearches = list
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString("recent_searches_json", arr.toString()).apply()
    }

    fun addRecent(q: String) {
        val clean = q.trim()
        if (clean.isEmpty()) return
        val next = (listOf(clean) + recentSearches.filterNot { it.equals(clean, ignoreCase = true) }).take(12)
        persistRecent(next)
    }

    var query by remember { mutableStateOf(initialQuery) }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var liveTopMatches by remember { mutableStateOf<List<NativeSongItem>>(emptyList()) }
    var results by remember { mutableStateOf<List<NativeSongItem>>(emptyList()) }
    var isLoadingResults by remember { mutableStateOf(false) }
    var hasSubmitted by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") }

    fun executeSearch(target: String) {
        val clean = target.trim()
        if (clean.isEmpty()) return
        query = clean
        hasSubmitted = true
        isLoadingResults = true
        selectedFilter = "All"
        addRecent(clean)
        scope.launch {
            val found = withContext(Dispatchers.IO) {
                parseNativeSongsJson(NativeMediaDataService.searchYouTubeMusicSongsSync(context, clean))
            }
            results = found
            isLoadingResults = false
            val loader = Coil.imageLoader(context)
            found.take(10).forEach { s ->
                if (s.thumbnail.isNotBlank()) {
                    loader.enqueue(ImageRequest.Builder(context).data(s.thumbnail).build())
                }
            }
            found.take(2).forEach { s ->
                NativeMusicPlayerEngine.preloadTrack(s.videoId, s.title, s.artist)
            }
        }
    }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(50L)
        try { focusRequester.requestFocus() } catch (_: Exception) {}
        if (initialQuery.isNotBlank()) {
            executeSearch(initialQuery)
        }
    }

    LaunchedEffect(query, hasSubmitted) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            suggestions = emptyList()
            liveTopMatches = emptyList()
            hasSubmitted = false
            results = emptyList()
            return@LaunchedEffect
        }
        if (!hasSubmitted) {
            kotlinx.coroutines.delay(120L)
            val (fetchedSugs, fetchedTop) = withContext(Dispatchers.IO) {
                coroutineScope {
                    val sugsDeferred = async { NativeMediaDataService.fetchMusicSuggestionsSync(context, trimmed) }
                    val topsDeferred = async {
                        if (trimmed.length >= 2) {
                            parseNativeSongsJson(NativeMediaDataService.searchYouTubeMusicSongsSync(context, trimmed)).take(5)
                        } else {
                            emptyList()
                        }
                    }
                    sugsDeferred.await() to topsDeferred.await()
                }
            }
            suggestions = fetchedSugs
            liveTopMatches = fetchedTop
            val loader = Coil.imageLoader(context)
            fetchedTop.forEach { s ->
                if (s.thumbnail.isNotBlank()) {
                    loader.enqueue(ImageRequest.Builder(context).data(s.thumbnail).build())
                }
            }
            fetchedTop.firstOrNull()?.let { top ->
                NativeMusicPlayerEngine.preloadTrack(top.videoId, top.title, top.artist)
            }
        }
    }

    val topResult = results.firstOrNull()
    val videoMatches = remember(results) {
        results.filter {
            val lower = it.title.lowercase()
            lower.contains("video") || lower.contains("lyric") || lower.contains("live") ||
                lower.contains("slowed") || lower.contains("reverb") || lower.contains("version")
        }
    }
    val songMatches = remember(results) { results }
    val artistMatches = remember(results) {
        results.mapNotNull { song ->
            val primary = song.artist.split(",", "&", "•", "|").firstOrNull()?.trim().orEmpty()
            if (primary.isNotBlank() && !primary.equals("Music Artist", ignoreCase = true)) {
                primary to song.thumbnail
            } else {
                null
            }
        }.distinctBy { it.first.lowercase() }.take(6)
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(t.ytmBg)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Search Bar ("Artists, Songs, Lyrics & More" + Back + Clear)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(t.navBg)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = t.ytmText
                        )
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            hasSubmitted = false
                        },
                        placeholder = {
                            Text(
                                text = "Artists, Songs, Lyrics & More",
                                color = t.ytmTextMuted,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = {
                                    query = ""
                                    hasSubmitted = false
                                    results = emptyList()
                                    liveTopMatches = emptyList()
                                    suggestions = emptyList()
                                }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        tint = t.ytmTextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { executeSearch(query) }),
                        shape = RoundedCornerShape(999.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = t.inputBg,
                            unfocusedContainerColor = t.inputBg,
                            focusedBorderColor = t.ytmBorder,
                            unfocusedBorderColor = t.ytmBorder,
                            focusedTextColor = t.ytmText,
                            unfocusedTextColor = t.ytmText,
                            cursorColor = t.ytmAccent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                    )
                }

                // Filter Chips Row in Stage 3 (All, Songs, Videos, Artists, Playlists)
                if (hasSubmitted && !isLoadingResults && results.isNotEmpty()) {
                    val filters = listOf("All", "Songs", "Videos", "Artists", "Playlists")
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(t.navBg)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filters) { f ->
                            val active = selectedFilter == f
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (active) t.ytmText else t.ytmChipBg)
                                    .border(1.dp, if (active) t.ytmText else t.ytmBorder, RoundedCornerShape(999.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedFilter = f
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (active) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = t.ytmBg,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = f,
                                    color = if (active) t.ytmBg else t.ytmChipText,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(t.ytmBorder)
                )

                val bottomInset = if (activeVideoId.isNotEmpty()) 96.dp else 16.dp
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomInset),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        // Stage 3: Categorized Search Results (All / Songs / Videos / Artists / Playlists)
                        hasSubmitted -> {
                            if (isLoadingResults) {
                                item(key = "overlay_loading") {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().height(180.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = t.ytmAccent)
                                    }
                                }
                            } else if (results.isEmpty()) {
                                item(key = "overlay_empty") {
                                    Text(
                                        text = "No results found for \"$query\".",
                                        color = t.ytmTextMuted,
                                        fontSize = 13.5.sp,
                                        modifier = Modifier.padding(vertical = 24.dp)
                                    )
                                }
                            } else {
                                if ((selectedFilter == "All") && topResult != null) {
                                    item(key = "cat_top_result_hdr") {
                                        Text(
                                            text = "TOP RESULT",
                                            color = t.ytmTextMuted,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                    }
                                    item(key = "cat_top_result_card") {
                                        SongListRowCard(
                                            song = topResult,
                                            isActive = activeVideoId == topResult.videoId,
                                            isFavorite = favoriteIds.contains(topResult.videoId),
                                            onPlay = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectSong(topResult, results, query)
                                            },
                                            onToggleFavorite = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onToggleFavorite(topResult)
                                            }
                                        )
                                    }
                                }

                                if (selectedFilter == "All" || selectedFilter == "Songs") {
                                    val listToShow = if (selectedFilter == "All") songMatches.take(6) else songMatches
                                    item(key = "cat_songs_hdr") {
                                        Text(
                                            text = "SONGS",
                                            color = t.ytmTextMuted,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                    items(listToShow, key = { "ov_song_${it.videoId}" }) { song ->
                                        SongListRowCard(
                                            song = song,
                                            isActive = activeVideoId == song.videoId,
                                            isFavorite = favoriteIds.contains(song.videoId),
                                            onPlay = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectSong(song, results, query)
                                            },
                                            onToggleFavorite = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onToggleFavorite(song)
                                            }
                                        )
                                    }
                                }

                                if (selectedFilter == "All" || selectedFilter == "Videos") {
                                    val vids = if (videoMatches.isNotEmpty()) videoMatches else results.drop(1).take(4)
                                    item(key = "cat_videos_hdr") {
                                        Text(
                                            text = "VIDEOS",
                                            color = t.ytmTextMuted,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                    items(vids.take(if (selectedFilter == "All") 3 else 10), key = { "ov_vid_${it.videoId}" }) { vid ->
                                        SongListRowCard(
                                            song = vid,
                                            isActive = activeVideoId == vid.videoId,
                                            isFavorite = favoriteIds.contains(vid.videoId),
                                            onPlay = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectSong(vid, results, query)
                                            },
                                            onToggleFavorite = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onToggleFavorite(vid)
                                            }
                                        )
                                    }
                                }

                                if ((selectedFilter == "All" || selectedFilter == "Artists") && artistMatches.isNotEmpty()) {
                                    item(key = "cat_artists_hdr") {
                                        Text(
                                            text = "ARTISTS",
                                            color = t.ytmTextMuted,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                    items(artistMatches, key = { "ov_art_${it.first}" }) { (artistName, thumb) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(t.ytmSurface)
                                                .border(1.dp, t.ytmBorder, RoundedCornerShape(14.dp))
                                                .clickable { executeSearch(artistName) }
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            AsyncImage(
                                                model = thumb,
                                                contentDescription = artistName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(46.dp).clip(CircleShape).background(t.ytmSurfaceElevated)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(artistName, color = t.ytmText, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("Artist", color = t.ytmTextMuted, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }

                                if (selectedFilter == "All" || selectedFilter == "Playlists") {
                                    val mixQueries = listOf(
                                        "$query Mix" to "Auto Mix • ${results.size} songs",
                                        "$query Romantic Vibes" to "Kashishhh Mix • Top picks",
                                        "$query Lo-Fi & Slowed" to "Chill Mix • Late night"
                                    )
                                    item(key = "cat_playlists_hdr") {
                                        Text(
                                            text = "PLAYLISTS",
                                            color = t.ytmTextMuted,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                    items(mixQueries, key = { "ov_pl_${it.first}" }) { (plTitle, plSub) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(t.ytmSurface)
                                                .border(1.dp, t.ytmBorder, RoundedCornerShape(14.dp))
                                                .clickable { executeSearch(plTitle) }
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            AsyncImage(
                                                model = topResult?.thumbnail.orEmpty(),
                                                contentDescription = plTitle,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(10.dp)).background(t.ytmSurfaceElevated)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(plTitle, color = t.ytmText, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(plSub, color = t.ytmTextMuted, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Stage 2: Live Typing (History matches + Internet suggestions + Live "Top result")
                        query.trim().isNotEmpty() -> {
                            val trimmedLower = query.trim().lowercase()
                            val historyMatches = recentSearches.filter {
                                it.lowercase().contains(trimmedLower)
                            }.take(4)
                            if (historyMatches.isNotEmpty()) {
                                items(historyMatches, key = { "hist_sug_$it" }) { hItem ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { executeSearch(hItem) }
                                            .padding(horizontal = 8.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = t.ytmAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = hItem,
                                            color = t.ytmText,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { query = hItem }, modifier = Modifier.size(30.dp)) {
                                            Icon(
                                                imageVector = Icons.Rounded.NorthWest,
                                                contentDescription = "Fill",
                                                tint = t.ytmTextMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (suggestions.isNotEmpty()) {
                                val filteredInternet = suggestions.filterNot { s ->
                                    historyMatches.any { it.equals(s, ignoreCase = true) }
                                }
                                items(filteredInternet, key = { "sug_$it" }) { sug ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { executeSearch(sug) }
                                            .padding(horizontal = 8.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = t.ytmTextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = sug,
                                            color = t.ytmText,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { query = sug }, modifier = Modifier.size(30.dp)) {
                                            Icon(
                                                imageVector = Icons.Rounded.NorthWest,
                                                contentDescription = "Fill",
                                                tint = t.ytmTextMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (liveTopMatches.isNotEmpty()) {
                                item(key = "live_top_result_hdr") {
                                    Text(
                                        text = "Top result",
                                        color = t.ytmText,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                items(liveTopMatches, key = { "live_${it.videoId}" }) { song ->
                                    SongListRowCard(
                                        song = song,
                                        isActive = activeVideoId == song.videoId,
                                        isFavorite = favoriteIds.contains(song.videoId),
                                        onPlay = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            addRecent(query)
                                            onSelectSong(song, liveTopMatches, query)
                                        },
                                        onToggleFavorite = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleFavorite(song)
                                        }
                                    )
                                }
                            }
                        }

                        // Stage 1: Search History (with Remove X + Fill Arrow)
                        else -> {
                            if (recentSearches.isNotEmpty()) {
                                item(key = "recent_header") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Search history",
                                            color = t.ytmAccent,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Clear all",
                                            color = t.ytmTextMuted,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.clickable { persistRecent(emptyList()) }
                                        )
                                    }
                                }
                                items(recentSearches, key = { "rec_$it" }) { itemQuery ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(t.ytmSurface)
                                            .clickable { executeSearch(itemQuery) }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = t.ytmTextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = itemQuery,
                                            color = t.ytmText,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { persistRecent(recentSearches.filterNot { it == itemQuery }) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove",
                                                tint = t.ytmTextMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { query = itemQuery },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NorthWest,
                                                contentDescription = "Fill",
                                                tint = t.ytmTextMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "trending_searches_header") {
                                Text(
                                    text = "Quick Searches",
                                    color = t.ytmText,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            item(key = "trending_searches_chips") {
                                val quickQueries = listOf(
                                    "Arijit Singh",
                                    "Romantic Hindi",
                                    "Lo-fi Bollywood",
                                    "Pritam",
                                    "Diljit Dosanjh",
                                    "Atif Aslam"
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(quickQueries) { qItem ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(t.ytmChipBg)
                                                .border(1.dp, t.ytmBorder, RoundedCornerShape(999.dp))
                                                .clickable { executeSearch(qItem) }
                                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = qItem,
                                                color = t.ytmChipText,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Docked Mini-Player inside Search (so playing a search result plays in Mini Player!)
            if (activeVideoId.isNotEmpty()) {
                NativeMiniPlayerBar(
                    onExpand = onExpandMiniPlayer,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickPickSquareTile(
    song: NativeSongItem,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val t = LocalKashishTheme.current
    Column(
        modifier = modifier
            .kashishLiquidPress(pressedScale = 0.94f, onClick = onClick)
            .padding(bottom = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(t.ytmSurfaceElevated)
                .border(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) t.ytmAccent else t.ytmBorder,
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            AsyncImage(
                model = song.thumbnail,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (isActive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(t.ytmAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = "Playing",
                        tint = t.ytmChipActiveText,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = song.title,
            color = if (isActive) t.ytmAccent else t.ytmText,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Text(
            text = song.artist,
            color = t.ytmTextMuted,
            fontSize = 10.5.sp,
            lineHeight = 13.5.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun SongListRowCard(
    song: NativeSongItem,
    isActive: Boolean,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val t = LocalKashishTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isActive) t.ytmAccentSoft else t.ytmSurface)
            .border(
                1.dp,
                if (isActive) t.ytmAccent else t.ytmBorder,
                RoundedCornerShape(16.dp)
            )
            .kashishLiquidPress(pressedScale = 0.94f, onClick = onPlay)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = song.thumbnail,
            contentDescription = song.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(t.ytmSurfaceElevated)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                color = if (isActive) t.ytmAccent else t.ytmText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (song.durationText.isNotBlank()) "${song.artist} • ${song.durationText}" else song.artist,
                color = t.ytmTextMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFavorite) t.ytmAccent else t.ytmTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Floating Sticky Mini-Player docked above the fixed bottom navigation bar.
 * Isolated progress bar prevents parent recomposition on 1s position updates.
 */
@Composable
fun NativeMiniPlayerBar(
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val t = LocalKashishTheme.current
    val playback by NativeMusicPlayerEngine.playbackStateFlow.collectAsStateWithLifecycle()
    if (playback.videoId.isEmpty()) return

    val viewConfig = androidx.compose.ui.platform.LocalViewConfiguration.current
    val dragOffsetY = remember { Animatable(0f) }
    val dragOffsetX = remember { Animatable(0f) }
    val dismissThresholdPx = remember(density) { with(density) { 18.dp.toPx() } }
    val horizontalThresholdPx = remember(density) { with(density) { 18.dp.toPx() } }
    val touchSlopPx = remember(viewConfig) { viewConfig.touchSlop.coerceAtLeast(8f) }
    val maxSlidePx = remember(density) { with(density) { 88.dp.toPx() } }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .graphicsLayer {
                val y = dragOffsetY.value.coerceAtLeast(0f)
                val x = dragOffsetX.value
                translationY = y
                translationX = x
                alpha = (1f - (y / maxSlidePx) * 0.72f).coerceIn(0.25f, 1f)
            }
            .clip(RoundedCornerShape(18.dp))
            .background(t.ytmSheetBg)
            .border(1.dp, t.ytmBorder, RoundedCornerShape(18.dp))
            .pointerInput(Unit) {
                val velocityTracker = VelocityTracker()
                var gestureAxis = 0 // 0 = undecided, 1 = horizontal skip, 2 = vertical expand/dismiss
                var totalDx = 0f
                var totalDy = 0f
                detectDragGestures(
                    onDragStart = {
                        velocityTracker.resetTracking()
                        gestureAxis = 0
                        totalDx = 0f
                        totalDy = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        totalDx += dragAmount.x
                        totalDy += dragAmount.y
                        velocityTracker.addPosition(change.uptimeMillis, Offset(totalDx, totalDy))
                        if (gestureAxis == 0) {
                            if (kotlin.math.abs(totalDx) >= touchSlopPx || kotlin.math.abs(totalDy) >= touchSlopPx) {
                                gestureAxis = if (kotlin.math.abs(totalDy) >= kotlin.math.abs(totalDx) * 0.9f) 2 else 1
                            }
                        }
                        if (gestureAxis == 2) {
                            val nextY = (dragOffsetY.value + dragAmount.y).coerceIn(-maxSlidePx, maxSlidePx)
                            scope.launch { dragOffsetY.snapTo(nextY) }
                        } else if (gestureAxis == 1) {
                            val nextX = (dragOffsetX.value + dragAmount.x).coerceIn(-180f, 180f)
                            scope.launch { dragOffsetX.snapTo(nextX) }
                        }
                    },
                    onDragEnd = {
                        val v = velocityTracker.calculateVelocity()
                        val vx = v.x
                        val vy = v.y
                        if (gestureAxis == 2) {
                            val curY = dragOffsetY.value
                            when {
                                curY <= -dismissThresholdPx || vy <= -220f -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onExpand()
                                }
                                curY >= dismissThresholdPx || vy >= 220f -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    NativeMusicPlayerEngine.stopAndClear(context)
                                }
                            }
                        } else if (gestureAxis == 1) {
                            val curX = dragOffsetX.value
                            when {
                                curX <= -horizontalThresholdPx || vx <= -240f -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    NativeMusicSession.skipNext(context)
                                }
                                curX >= horizontalThresholdPx || vx >= 240f -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    NativeMusicSession.skipPrevious(context)
                                }
                            }
                        }
                        scope.launch {
                            dragOffsetY.animateTo(0f, tween(durationMillis = 110))
                        }
                        scope.launch {
                            dragOffsetX.animateTo(0f, tween(durationMillis = 110))
                        }
                        gestureAxis = 0
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetY.animateTo(0f, tween(durationMillis = 110))
                        }
                        scope.launch {
                            dragOffsetX.animateTo(0f, tween(durationMillis = 110))
                        }
                        gestureAxis = 0
                    }
                )
            }
            .clickable(onClick = onExpand)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = playback.thumbnail,
                contentDescription = playback.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(t.ytmSurfaceElevated)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playback.title,
                    color = t.ytmText,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (playback.isBuffering) "Buffering..." else playback.artist,
                    color = t.ytmTextMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { NativeMusicSession.togglePlayPause() },
                modifier = Modifier.size(38.dp)
            ) {
                if (playback.isBuffering) {
                    CircularProgressIndicator(
                        color = t.ytmAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playback.isPlaying) "Pause" else "Play",
                        tint = t.ytmText,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            IconButton(
                onClick = { NativeMusicSession.skipNext(context) },
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = t.ytmText,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        val progress = if (playback.durationSec > 0.5) {
            (playback.currentPosSec / playback.durationSec).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }
        val bufferedProgress = if (playback.durationSec > 0.5) {
            (playback.bufferedPosSec / playback.durationSec).toFloat().coerceIn(progress, 1f)
        } else {
            0f
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(t.ytmBorder.copy(alpha = 0.35f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(bufferedProgress)
                    .height(3.dp)
                    .background(t.ytmTextMuted.copy(alpha = 0.38f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(3.dp)
                    .background(t.ytmAccent)
            )
        }
    }
}

/**
 * Full-Screen Now Playing Sheet:
 * - Opaque dark gradient dynamically matched to the song's cover (`#07060B` base + cover RGB)
 * - 1:1 square album art, isolated scrubber, Play/Pause/Prev/Next/Download/EQ/Favorite controls
 * - Integrated Up Next & Lyrics tabs (`NativeMediaDataService.fetchLyricsSync` on `Dispatchers.IO`)
 */
@Composable
fun NativeFullNowPlayingSheet(
    onDismiss: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenLibrary: () -> Unit = {}
) {
    NativeUnifiedMusicPlayerSheet(
        isExpanded = true,
        onExpandChange = { expanded -> if (!expanded) onDismiss() },
        onOpenEqualizer = onOpenEqualizer,
        onOpenLibrary = onOpenLibrary
    )
}

/**
 * Combined Unified Mini-Player <-> Full-Screen Music Player Morphing Surface:
 * - Single persistent surface that smoothly morphs between the docked 64.dp Mini Player pill
 *   (`expandFraction = 0f`) and the edge-to-edge Full-Screen Now Playing Sheet (`expandFraction = 1f`).
 * - Supports 1:1 real-time finger drag UP from Mini Player to expand, DOWN from Full Player to collapse,
 *   instant direction reversal mid-gesture, and DOWN from Mini Player to stop & dismiss playback.
 */
@Immutable
private data class NativePlaybackHeaderState(
    val videoId: String = "",
    val title: String = "",
    val artist: String = "",
    val thumbnail: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false
)

@Immutable
private data class NativePlaybackProgressState(
    val currentPosSec: Double = 0.0,
    val durationSec: Double = 0.0,
    val bufferedPosSec: Double = 0.0
)

@Composable
private fun NativeMiniPlayerProgressStrip(
    accentColor: Color,
    bufferedColor: Color,
    trackColor: Color
) {
    val progressFlow = remember {
        NativeMusicPlayerEngine.playbackStateFlow
            .map { NativePlaybackProgressState(it.currentPosSec, it.durationSec, it.bufferedPosSec) }
            .distinctUntilChanged()
    }
    val progressState by progressFlow.collectAsStateWithLifecycle(initialValue = NativePlaybackProgressState())
    val progress = if (progressState.durationSec > 0.5) {
        (progressState.currentPosSec / progressState.durationSec).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val bufferedProgress = if (progressState.durationSec > 0.5) {
        (progressState.bufferedPosSec / progressState.durationSec).toFloat().coerceIn(progress, 1f)
    } else {
        0f
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(bufferedProgress)
                .height(3.dp)
                .background(bufferedColor)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(3.dp)
                .background(accentColor)
        )
    }
}

@Composable
fun NativeUnifiedMusicPlayerSheet(
    isExpanded: Boolean,
    onExpandChange: (Boolean) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenLibrary: () -> Unit = {},
    expandFraction: Animatable<Float, AnimationVector1D> = remember { Animatable(if (isExpanded) 1f else 0f) }
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val t = LocalKashishTheme.current
    val headerFlow = remember {
        NativeMusicPlayerEngine.playbackStateFlow
            .map {
                NativePlaybackHeaderState(
                    videoId = it.videoId,
                    title = it.title,
                    artist = it.artist,
                    thumbnail = it.thumbnail,
                    isPlaying = it.isPlaying,
                    isBuffering = it.isBuffering
                )
            }
            .distinctUntilChanged()
    }
    val playback by headerFlow.collectAsStateWithLifecycle(initialValue = NativePlaybackHeaderState())
    val queue by NativeMusicSession.queue.collectAsStateWithLifecycle()
    val upNextRecs by NativeMusicSession.upNextRecommendations.collectAsStateWithLifecycle()
    val upNextFilter by NativeMusicSession.upNextFilter.collectAsStateWithLifecycle()
    val isUpNextLoading by NativeMusicSession.isUpNextLoading.collectAsStateWithLifecycle()
    val eqState by NativeMusicSession.eqState.collectAsStateWithLifecycle()
    val shuffleEnabled by NativeMusicSession.shuffleEnabled.collectAsStateWithLifecycle()
    val repeatMode by NativeMusicSession.repeatMode.collectAsStateWithLifecycle()
    val lastSkipDirection by NativeMusicSession.lastSkipDirection.collectAsStateWithLifecycle()
    val sleepSecLeft by NativeMusicSession.sleepTimerSecLeft.collectAsStateWithLifecycle()
    val sleepAtEnd by NativeMusicSession.sleepAtEndOfTrack.collectAsStateWithLifecycle()
    val userPlaylists by NativeMusicSession.playlists.collectAsStateWithLifecycle()
    val dao = remember(context) { NativeAppDatabase.getInstance(context).dao() }
    val favorites by dao.observeFavorites().collectAsStateWithLifecycle(initialValue = emptyList())
    val favoriteIdsSet = remember(favorites) { favorites.map { it.videoId }.toSet() }
    val isFav = favoriteIdsSet.contains(playback.videoId)
    val isInAnyPlaylist = remember(userPlaylists, playback.videoId) {
        playback.videoId.isNotEmpty() && userPlaylists.any { pl -> pl.tracks.any { it.videoId == playback.videoId } }
    }

    LaunchedEffect(Unit) {
        NativeMusicSession.ensurePlaylistsLoaded(context)
    }

    var activeBottomTab by remember { mutableStateOf("player") } // "player" | "upnext"
    var showArtworkLyrics by remember(playback.videoId) { mutableStateOf(false) }
    var showSearchInPlayer by remember { mutableStateOf(false) }
    var showLibraryInPlayer by remember { mutableStateOf(false) }
    var showSaveToPlaylistModal by remember { mutableStateOf(false) }
    var selectedArtistForProfile by remember { mutableStateOf<String?>(null) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var lyricsText by remember(playback.videoId) { mutableStateOf<String?>(null) }
    var isLoadingLyrics by remember(playback.videoId) { mutableStateOf(false) }

    // Prefetch adjacent queue artwork via Coil so horizontal swipes render immediately with zero UI-thread stall
    LaunchedEffect(playback.videoId, queue) {
        if (playback.videoId.isBlank() || queue.isEmpty()) return@LaunchedEffect
        val idx = queue.indexOfFirst { it.videoId == playback.videoId }
        val candidates = if (idx >= 0) {
            listOfNotNull(
                queue.getOrNull(idx + 1),
                queue.getOrNull(idx + 2),
                if (idx > 0) queue.getOrNull(idx - 1) else queue.lastOrNull()
            )
        } else {
            queue.take(2)
        }
        val loader = Coil.imageLoader(context)
        candidates.forEach { song ->
            if (song.thumbnail.startsWith("http", ignoreCase = true)) {
                val req = ImageRequest.Builder(context)
                    .data(song.thumbnail)
                    .memoryCacheKey("art_${song.videoId}")
                    .diskCacheKey("art_${song.videoId}")
                    .build()
                loader.enqueue(req)
            }
        }
    }

    LaunchedEffect(showArtworkLyrics, playback.videoId) {
        if (showArtworkLyrics && lyricsText == null && playback.title.isNotBlank()) {
            isLoadingLyrics = true
            val raw = withContext(Dispatchers.IO) {
                NativeMediaDataService.fetchLyricsSync(context, playback.title, playback.artist)
            }
            lyricsText = try {
                val obj = JSONObject(raw)
                val plain = obj.optString("plainLyrics", "").trim()
                val synced = obj.optString("syncedLyrics", "").trim()
                when {
                    plain.isNotEmpty() -> plain
                    synced.isNotEmpty() -> synced.replace(Regex("\\[\\d{2}:\\d{2}\\.\\d{2,3}\\]\\s*"), "")
                    else -> "Lyrics are not available for this track yet."
                }
            } catch (_: Exception) {
                "Lyrics are not available for this track yet."
            }
            isLoadingLyrics = false
        }
    }

    val (ambientTop, ambientMid) = remember(playback.videoId) {
        coverAmbientPalette(playback.videoId)
    }

    val density = LocalDensity.current
    val viewConfig = androidx.compose.ui.platform.LocalViewConfiguration.current
    val sheetScope = rememberCoroutineScope()
    val miniDismissThresholdPx = remember(density) { with(density) { 18.dp.toPx() } }
    val maxMiniSlidePx = remember(density) { with(density) { 88.dp.toPx() } }
    val upNextThresholdPx = remember(density) { with(density) { 20.dp.toPx() } }
    val quickCollapseDragPx = remember(density) { with(density) { 36.dp.toPx() } }
    val quickExpandDragPx = remember(density) { with(density) { 28.dp.toPx() } }

    val miniDismissOffsetPx = remember { Animatable(0f) }
    val upNextPullOffsetPx = remember { Animatable(0f) }
    var internalDrivenTarget by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(playback.videoId) {
        miniDismissOffsetPx.snapTo(0f)
    }

    LaunchedEffect(isExpanded) {
        if (!isExpanded) {
            activeBottomTab = "player"
        }
        // Do not cancel an already-running velocity-carrying gesture spring initiated by collapseToMiniPlayer / expandToFullPlayer
        if (internalDrivenTarget == isExpanded) {
            internalDrivenTarget = null
            return@LaunchedEffect
        }
        internalDrivenTarget = null
        expandFraction.animateTo(
            targetValue = if (isExpanded) 1f else 0f,
            animationSpec = KashishMotion.LivingFlowSheetSpring
        )
    }

    fun collapseToMiniPlayer(initialVelocity: Float = 0f) {
        activeBottomTab = "player"
        if (isExpanded) {
            internalDrivenTarget = false
            onExpandChange(false)
        }
        sheetScope.launch {
            expandFraction.animateTo(
                targetValue = 0f,
                animationSpec = KashishMotion.LivingFlowSheetSpring,
                initialVelocity = initialVelocity
            )
        }
    }

    fun expandToFullPlayer(initialVelocity: Float = 0f) {
        if (!isExpanded) {
            internalDrivenTarget = true
            onExpandChange(true)
        }
        sheetScope.launch {
            miniDismissOffsetPx.snapTo(0f)
            expandFraction.animateTo(
                targetValue = 1f,
                animationSpec = KashishMotion.LivingFlowSheetSpring,
                initialVelocity = initialVelocity
            )
        }
    }

    BackHandler(enabled = isExpanded) {
        when {
            showSaveToPlaylistModal -> showSaveToPlaylistModal = false
            showSleepTimerSheet -> showSleepTimerSheet = false
            showLibraryInPlayer -> showLibraryInPlayer = false
            showSearchInPlayer -> showSearchInPlayer = false
            selectedArtistForProfile != null -> selectedArtistForProfile = null
            activeBottomTab == "upnext" -> activeBottomTab = "player"
            else -> collapseToMiniPlayer()
        }
    }

    AnimatedVisibility(
        visible = playback.videoId.isNotEmpty(),
        enter = slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = KashishMotion.IntOffsetSpring
        ) + fadeIn(tween(135)),
        exit = slideOutVertically(
            targetOffsetY = { it / 3 },
            animationSpec = tween(120)
        ) + fadeOut(tween(105))
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val fullWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val fullHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            val navBarBottomInsetPx = WindowInsets.navigationBars.getBottom(density).toFloat()
            val miniHeightPx = with(density) { 64.dp.toPx() }
            val miniBottomOffsetPx = with(density) { 69.dp.toPx() } + navBarBottomInsetPx
            val miniTopPx = (fullHeightPx - miniBottomOffsetPx - miniHeightPx).coerceAtLeast(0f)
            val miniSidePadPx = with(density) { 10.dp.toPx() }
            val travelPx = miniTopPx.coerceAtLeast(1f)

            val sharedVelocityTracker = remember { VelocityTracker() }
            var sharedDragMode by remember { mutableIntStateOf(0) } // 0 = undecided, 1 = morph, 2 = mini dismiss, 3 = upnext pull
            var sharedTotalDragDy by remember { mutableFloatStateOf(0f) }
            var sharedDragStartFraction by remember { mutableFloatStateOf(0f) }

            fun beginSheetVerticalDrag() {
                sharedVelocityTracker.resetTracking()
                sharedDragMode = 0
                sharedTotalDragDy = 0f
                sharedDragStartFraction = expandFraction.value
            }

            fun stepSheetVerticalDrag(uptimeMillis: Long, dragAmount: Float) {
                sharedTotalDragDy += dragAmount
                // Feed cumulative displacement in screen space so layout/translationY changes never cancel VelocityTracker!
                sharedVelocityTracker.addPosition(uptimeMillis, Offset(0f, sharedTotalDragDy))
                val curP = expandFraction.value
                if (sharedDragMode == 0) {
                    sharedDragMode = when {
                        curP >= 0.95f && activeBottomTab == "upnext" -> 3
                        curP >= 0.98f && activeBottomTab == "player" && dragAmount < 0f && upNextPullOffsetPx.value <= 0f -> 3
                        curP <= 0.02f && dragAmount > 0f && miniDismissOffsetPx.value >= 0f -> 2
                        else -> 1
                    }
                }
                when (sharedDragMode) {
                    1 -> {
                        val deltaP = (-dragAmount * 1.45f) / travelPx
                        val nextP = (expandFraction.value + deltaP).coerceIn(0f, 1f)
                        sheetScope.launch {
                            if (miniDismissOffsetPx.value != 0f) {
                                miniDismissOffsetPx.snapTo(0f)
                            }
                            expandFraction.snapTo(nextP)
                        }
                    }
                    2 -> {
                        val rawNext = miniDismissOffsetPx.value + dragAmount
                        if (rawNext < 0f) {
                            sharedDragMode = 1
                            val nextP = ((-rawNext * 1.45f) / travelPx).coerceIn(0f, 1f)
                            sheetScope.launch {
                                miniDismissOffsetPx.snapTo(0f)
                                expandFraction.snapTo(nextP)
                            }
                        } else {
                            val clamped = rawNext.coerceIn(0f, maxMiniSlidePx)
                            sheetScope.launch { miniDismissOffsetPx.snapTo(clamped) }
                        }
                    }
                    3 -> {
                        val minPull = if (activeBottomTab == "player") -upNextThresholdPx * 1.5f else 0f
                        val maxPull = if (activeBottomTab == "upnext") upNextThresholdPx * 1.8f else 0f
                        val rawPull = upNextPullOffsetPx.value + dragAmount
                        if (activeBottomTab == "player" && rawPull > 0f) {
                            sharedDragMode = 1
                            val nextP = (1f - ((rawPull * 1.45f) / travelPx)).coerceIn(0f, 1f)
                            sheetScope.launch {
                                upNextPullOffsetPx.snapTo(0f)
                                expandFraction.snapTo(nextP)
                            }
                        } else {
                            sheetScope.launch {
                                upNextPullOffsetPx.snapTo(rawPull.coerceIn(minPull, maxPull))
                            }
                        }
                    }
                }
            }

            fun finishSheetVerticalDrag() {
                val vy = sharedVelocityTracker.calculateVelocity().y
                when (sharedDragMode) {
                    1 -> {
                        val curP = expandFraction.value
                        val vProgress = (-vy * 1.25f) / travelPx
                        val shouldExpand = when {
                            vy <= -200f && sharedTotalDragDy < 0f -> true
                            vy >= 200f && sharedTotalDragDy > 0f -> false
                            sharedTotalDragDy >= quickCollapseDragPx -> false
                            sharedTotalDragDy <= -quickExpandDragPx -> true
                            sharedDragStartFraction >= 0.5f -> curP > 0.88f
                            else -> curP >= 0.12f
                        }
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (shouldExpand) {
                            expandToFullPlayer(initialVelocity = vProgress)
                        } else {
                            collapseToMiniPlayer(initialVelocity = vProgress)
                        }
                    }
                    2 -> {
                        val curY = miniDismissOffsetPx.value
                        if (curY >= miniDismissThresholdPx || (curY >= miniDismissThresholdPx * 0.35f && vy >= 160f)) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            NativeMusicPlayerEngine.stopAndClear(context)
                        } else {
                            sheetScope.launch {
                                miniDismissOffsetPx.animateTo(0f, KashishMotion.LivingFlowElasticSpring)
                            }
                        }
                    }
                    3 -> {
                        val curPull = upNextPullOffsetPx.value
                        if (activeBottomTab == "upnext") {
                            if (curPull >= upNextThresholdPx || (curPull > 6f && vy >= 150f)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeBottomTab = "player"
                            }
                        } else {
                            if (curPull <= -upNextThresholdPx || (curPull <= -8f && vy <= -150f)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeBottomTab = "upnext"
                            }
                        }
                        sheetScope.launch {
                            upNextPullOffsetPx.animateTo(0f, KashishMotion.LivingFlowSheetSpring)
                        }
                    }
                }
                sharedDragMode = 0
                sharedTotalDragDy = 0f
            }

            fun cancelSheetVerticalDrag() {
                val shouldExpand = when {
                    sharedTotalDragDy <= -quickExpandDragPx -> true
                    sharedTotalDragDy >= quickCollapseDragPx -> false
                    sharedDragStartFraction >= 0.5f -> expandFraction.value >= 0.88f
                    else -> expandFraction.value >= 0.12f
                }
                if (shouldExpand) {
                    expandToFullPlayer()
                } else {
                    collapseToMiniPlayer()
                }
                sheetScope.launch {
                    miniDismissOffsetPx.animateTo(0f, KashishMotion.LivingFlowElasticSpring)
                    upNextPullOffsetPx.animateTo(0f, KashishMotion.LivingFlowSheetSpring)
                }
                sharedDragMode = 0
                sharedTotalDragDy = 0f
            }

            fun attachVerticalSheetGesture(mod: Modifier): Modifier = mod.pointerInput(activeBottomTab, travelPx) {
                detectVerticalDragGestures(
                    onDragStart = { beginSheetVerticalDrag() },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        stepSheetVerticalDrag(change.uptimeMillis, dragAmount)
                    },
                    onDragEnd = { finishSheetVerticalDrag() },
                    onDragCancel = { cancelSheetVerticalDrag() }
                )
            }

            // Full-screen backdrop scrim (evaluated strictly in Layout/Draw phase so 0 recompositions occur)
            Box(
                modifier = Modifier
                    .layout { measurable, constraints ->
                        val p = expandFraction.value.coerceIn(0f, 1f)
                        val placeable = measurable.measure(constraints)
                        layout(placeable.width, placeable.height) {
                            if (p > 0.01f) {
                                placeable.placeRelative(0, 0)
                            } else {
                                placeable.placeRelative(placeable.width * 2, placeable.height * 2)
                            }
                        }
                    }
                    .fillMaxSize()
                    .drawBehind {
                        val p = expandFraction.value.coerceIn(0f, 1f)
                        if (p > 0.005f) {
                            drawRect(Color.Black.copy(alpha = (if (t.isDark) 0.58f else 0.32f) * p))
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (expandFraction.value > 0.15f) {
                            collapseToMiniPlayer()
                        }
                    }
            )

            // Single unified morphing container surface (themed dynamically with LocalKashishTheme):
            // Computes size & position in Layout phase and clip/gradient/border in Draw phase (ZERO recomposition per frame)
            val fullSheetTopColor = if (t.isDark) {
                lerp(t.ytmSheetBg, ambientTop, 0.34f)
            } else {
                lerp(t.ytmSheetBg, ambientTop, 0.14f)
            }
            val fullSheetMidColor = if (t.isDark) {
                lerp(t.ytmBg, ambientMid, 0.22f)
            } else {
                lerp(t.ytmBg, ambientMid, 0.08f)
            }
            val fullSheetBottomColor = t.ytmBg

            val surfaceModifier = Modifier
                .layout { measurable, _ ->
                    val p = expandFraction.value.coerceIn(0f, 1f)
                    val dismissY = miniDismissOffsetPx.value.coerceAtLeast(0f) * (1f - p)
                    val curTopPx = (miniTopPx * (1f - p) + dismissY).coerceIn(0f, fullHeightPx)
                    val curBottomPadPx = (miniBottomOffsetPx * (1f - p) - dismissY).coerceAtLeast(0f)
                    val curHeightPx = (fullHeightPx - curTopPx - curBottomPadPx).coerceAtLeast(miniHeightPx)
                    val curSidePadPx = miniSidePadPx * (1f - p)
                    val curWidthPx = (fullWidthPx - 2f * curSidePadPx).coerceAtLeast(1f)
                    val wInt = curWidthPx.roundToInt().coerceAtLeast(1)
                    val hInt = curHeightPx.roundToInt().coerceAtLeast(1)
                    val placeable = measurable.measure(Constraints.fixed(wInt, hInt))
                    layout(fullWidthPx.roundToInt(), fullHeightPx.roundToInt()) {
                        placeable.placeRelative(curSidePadPx.roundToInt(), curTopPx.roundToInt())
                    }
                }
                .graphicsLayer {
                    val p = expandFraction.value.coerceIn(0f, 1f)
                    val dismissY = miniDismissOffsetPx.value.coerceAtLeast(0f) * (1f - p)
                    alpha = (1f - (dismissY / maxMiniSlidePx) * 0.72f).coerceIn(0.25f, 1f)
                    val cornerDp = (18f * (1f - p)).coerceAtLeast(0f).dp
                    shape = RoundedCornerShape(cornerDp)
                    clip = true
                }
                .drawBehind {
                    val p = expandFraction.value.coerceIn(0f, 1f)
                    val topColor = lerp(t.ytmSheetBg, fullSheetTopColor, p)
                    val midColor = lerp(t.ytmSheetBg, fullSheetMidColor, p)
                    val bottomColor = lerp(t.ytmSheetBg, fullSheetBottomColor, p)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(topColor, midColor, bottomColor)
                        )
                    )
                    if (p > 0.01f) {
                        val radialAlpha = if (t.isDark) 0.45f else 0.14f
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(t.ytmAccent.copy(alpha = radialAlpha * p), Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.24f),
                                radius = (size.width * 0.9f).coerceAtLeast(1f)
                            )
                        )
                    }
                    val cornerPx = (18f * (1f - p)).coerceAtLeast(0f).dp.toPx()
                    val strokeAlpha = (1f - p * 0.85f).coerceIn(0.15f, 1f)
                    drawRoundRect(
                        color = t.ytmBorder.copy(alpha = strokeAlpha),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                .then(
                    if (activeBottomTab == "player") {
                        attachVerticalSheetGesture(Modifier)
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (expandFraction.value < 0.15f) {
                        expandToFullPlayer()
                    }
                }

            Box(modifier = surfaceModifier) {
                // Full-Player Content Layer: stays permanently composed & pre-measured while song is loaded
                // so frame 1 of expand/collapse never triggers a composition hitch.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val p = expandFraction.value.coerceIn(0f, 1f)
                            alpha = ((p - 0.08f) / 0.92f).coerceIn(0f, 1f)
                            translationY = -(1f - p) * 18.dp.toPx()
                        }
                        .layout { measurable, _ ->
                            val p = expandFraction.value.coerceIn(0f, 1f)
                            val fullW = fullWidthPx.roundToInt().coerceAtLeast(1)
                            val fullH = fullHeightPx.roundToInt().coerceAtLeast(1)
                            val placeable = measurable.measure(Constraints.fixed(fullW, fullH))
                            layout(placeable.width, placeable.height) {
                                if (p > 0.01f) {
                                    placeable.placeRelative(0, 0)
                                } else {
                                    // Park offscreen when collapsed so Mini Player buttons receive all taps
                                    placeable.placeRelative(fullW * 2, fullH * 2)
                                }
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                            // Top Sheet Grab Handle + Header (always supports swipe down even inside Up Next without conflicting with LazyColumn!)
                            Column(
                                modifier = attachVerticalSheetGesture(Modifier.fillMaxWidth()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp, bottom = 4.dp)
                                        .size(width = 40.dp, height = 4.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(t.ytmTextMuted.copy(alpha = 0.45f))
                                )
                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(
                                        onClick = { collapseToMiniPlayer() },
                                        modifier = Modifier.align(Alignment.CenterStart)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = "Minimize",
                                            tint = t.ytmText,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.align(Alignment.Center),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "NOW PLAYING",
                                            color = t.ytmTextMuted,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 2.2.sp
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(t.ytmSurface.copy(alpha = 0.72f))
                                                .border(1.dp, t.ytmBorder, RoundedCornerShape(999.dp))
                                                .padding(horizontal = 10.dp, vertical = 2.5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Crafted with",
                                                color = t.ytmTextMuted,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Favorite,
                                                contentDescription = "Love",
                                                tint = Color(0xFFF43F5E),
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Text(
                                                text = "by Jay",
                                                color = t.ytmText,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.align(Alignment.CenterEnd),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(onClick = { showSleepTimerSheet = true }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Timer,
                                                contentDescription = "Sleep Timer",
                                                tint = if (sleepSecLeft > 0 || sleepAtEnd) t.ytmAccent else t.ytmText,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        IconButton(onClick = onOpenEqualizer) {
                                            Icon(
                                                imageVector = Icons.Rounded.Equalizer,
                                                contentDescription = "Equalizer",
                                                tint = if (eqState.preset != "Flat") t.ytmAccent else t.ytmText,
                                                modifier = Modifier.size(23.dp)
                                            )
                                        }
                                    }
                                }
                            }

            AnimatedContent(
                targetState = activeBottomTab,
                transitionSpec = {
                    if (targetState == "upnext") {
                        (slideInVertically(
                            initialOffsetY = { it / 4 },
                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f)
                        ) + fadeIn(tween(180))) togetherWith
                            (slideOutVertically(
                                targetOffsetY = { -it / 6 },
                                animationSpec = tween(140)
                            ) + fadeOut(tween(120)))
                    } else {
                        (slideInVertically(
                            initialOffsetY = { -it / 6 },
                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f)
                        ) + fadeIn(tween(180))) togetherWith
                            (slideOutVertically(
                                targetOffsetY = { it / 4 },
                                animationSpec = tween(140)
                            ) + fadeOut(tween(120)))
                    }
                },
                modifier = Modifier.weight(1f).fillMaxWidth(),
                label = "now_playing_mode_liquid"
            ) { currentMode ->
            if (currentMode == "player") {
                Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(8.dp))

                // Large 1:1 Square Album Artwork (Tap for Lyrics, Swipe Left/Right for Next/Previous, Swipe Down/Up for Sheet Morph!)
                val horizontalSwipeThresholdPx = remember(density) { with(density) { 26.dp.toPx() } }
                val touchSlopPx = remember(viewConfig) { viewConfig.touchSlop.coerceAtLeast(8f) }
                val artworkDragX = remember { Animatable(0f) }
                val screenHeightDp = LocalConfiguration.current.screenHeightDp
                val artworkSizeDp = remember(screenHeightDp) { (screenHeightDp * 0.34f).coerceIn(196f, 290f).dp }
                Box(
                    modifier = Modifier
                        .size(artworkSizeDp)
                        .align(Alignment.CenterHorizontally)
                        .graphicsLayer {
                            translationX = artworkDragX.value
                            val absX = abs(artworkDragX.value)
                            alpha = (1f - (absX / 600f)).coerceIn(0.65f, 1f)
                            val elasticScale = (1f - (absX / 2400f)).coerceIn(0.95f, 1f)
                            scaleX = elasticScale
                            scaleY = elasticScale
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .background(t.ytmSurfaceElevated)
                        .border(1.dp, t.ytmBorder, RoundedCornerShape(24.dp))
                        .pointerInput(activeBottomTab, travelPx) {
                            val artworkVelocityTracker = VelocityTracker()
                            var gestureAxis = 0 // 0 = undecided, 1 = horizontal track skip, 2 = vertical sheet morph
                            var totalDx = 0f
                            var totalDy = 0f
                            detectDragGestures(
                                onDragStart = {
                                    artworkVelocityTracker.resetTracking()
                                    gestureAxis = 0
                                    totalDx = 0f
                                    totalDy = 0f
                                    beginSheetVerticalDrag()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    totalDx += dragAmount.x
                                    totalDy += dragAmount.y
                                    artworkVelocityTracker.addPosition(change.uptimeMillis, Offset(totalDx, totalDy))
                                    if (gestureAxis == 0) {
                                        if (abs(totalDx) >= touchSlopPx || abs(totalDy) >= touchSlopPx) {
                                            gestureAxis = if (abs(totalDy) >= abs(totalDx) * 0.9f) 2 else 1
                                        }
                                    }
                                    if (gestureAxis == 2) {
                                        stepSheetVerticalDrag(change.uptimeMillis, dragAmount.y)
                                    } else if (gestureAxis == 1) {
                                        val nextX = (artworkDragX.value + dragAmount.x).coerceIn(-220f, 220f)
                                        sheetScope.launch { artworkDragX.snapTo(nextX) }
                                    }
                                },
                                onDragEnd = {
                                    if (gestureAxis == 2) {
                                        finishSheetVerticalDrag()
                                    } else {
                                        val vx = artworkVelocityTracker.calculateVelocity().x
                                        val curX = artworkDragX.value
                                        if ((curX <= -horizontalSwipeThresholdPx || (vx <= -180f && curX < 0f))) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            NativeMusicSession.skipNext(context)
                                        } else if ((curX >= horizontalSwipeThresholdPx || (vx >= 180f && curX > 0f))) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            NativeMusicSession.skipPrevious(context)
                                        }
                                        sheetScope.launch {
                                            artworkDragX.animateTo(0f, KashishMotion.LivingFlowElasticSpring)
                                        }
                                    }
                                    gestureAxis = 0
                                },
                                onDragCancel = {
                                    if (gestureAxis == 2) {
                                        cancelSheetVerticalDrag()
                                    } else {
                                        sheetScope.launch {
                                            artworkDragX.animateTo(0f, KashishMotion.LivingFlowElasticSpring)
                                        }
                                    }
                                    gestureAxis = 0
                                }
                            )
                        }
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showArtworkLyrics = !showArtworkLyrics
                        }
                ) {
                    AnimatedContent(
                        targetState = Triple(playback.videoId, playback.thumbnail, playback.title),
                        transitionSpec = {
                            val dir = if (lastSkipDirection < 0) -1 else 1
                            (slideInHorizontally(
                                initialOffsetX = { w -> dir * (w / 3) },
                                animationSpec = spring(dampingRatio = 0.88f, stiffness = 460f)
                            ) + fadeIn(tween(150))) togetherWith
                                (slideOutHorizontally(
                                    targetOffsetX = { w -> -dir * (w / 4) },
                                    animationSpec = tween(130)
                                ) + fadeOut(tween(110)))
                        },
                        label = "artwork_swipe_transition",
                        modifier = Modifier.fillMaxSize()
                    ) { (vid, thumb, title) ->
                        val artworkRequest = remember(vid, thumb) {
                            ImageRequest.Builder(context)
                                .data(thumb)
                                .memoryCacheKey("art_$vid")
                                .diskCacheKey("art_$vid")
                                .allowHardware(true)
                                .crossfade(120)
                                .build()
                        }
                        AsyncImage(
                            model = artworkRequest,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showArtworkLyrics,
                        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.96f),
                        exit = fadeOut(tween(140))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(t.ytmSheetBg.copy(alpha = 0.94f))
                                .padding(18.dp)
                        ) {
                            when {
                                isLoadingLyrics -> {
                                    CircularProgressIndicator(
                                        color = t.ytmAccent,
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                                else -> {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "LYRICS",
                                                color = t.ytmAccent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.6.sp
                                            )
                                            Text(
                                                text = "Tap to close",
                                                color = t.ytmTextMuted,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        LazyColumn(modifier = Modifier.weight(1f)) {
                                            item(key = "art_lyrics_text") {
                                                Text(
                                                    text = lyricsText ?: "",
                                                    color = t.ytmText,
                                                    fontSize = 15.sp,
                                                    lineHeight = 24.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4 CENTERED ROUND LABELED ACTION BUTTONS BETWEEN THUMBNAIL AND SONG TITLE:
                // 1. Lyrics | 2. Save to Playlist | 3. Equalizer | 4. Sleep
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top
                ) {
                    // 1. Lyrics Round Button
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .kashishTouchClickable(pressedScale = 0.90f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showArtworkLyrics = !showArtworkLyrics
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(if (showArtworkLyrics) t.ytmAccentSoft else t.ytmSurface)
                                .border(
                                    1.dp,
                                    if (showArtworkLyrics) t.ytmAccent else t.ytmBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Lyrics",
                                tint = t.ytmAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Lyrics",
                            color = if (showArtworkLyrics) t.ytmAccent else t.ytmText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // 2. Save to Playlist Round Button
                    Column(
                        modifier = Modifier
                            .weight(1.15f)
                            .kashishTouchClickable(pressedScale = 0.90f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (playback.videoId.isNotEmpty()) {
                                    showSaveToPlaylistModal = true
                                } else {
                                    showLibraryInPlayer = true
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(if (isInAnyPlaylist) t.ytmAccentSoft else t.ytmSurface)
                                .border(
                                    1.dp,
                                    if (isInAnyPlaylist) t.ytmAccent else t.ytmBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isInAnyPlaylist) Icons.Rounded.Check else Icons.Rounded.QueueMusic,
                                contentDescription = "Save to Playlist",
                                tint = t.ytmAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Save to Playlist",
                            color = if (isInAnyPlaylist) t.ytmAccent else t.ytmText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // 3. Equalizer Round Button
                    val eqActive = eqState.preset != "Flat" || eqState.bassDb != 0 || eqState.midDb != 0 || eqState.trebleDb != 0
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .kashishTouchClickable(pressedScale = 0.90f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenEqualizer()
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(if (eqActive) t.ytmAccentSoft else t.ytmSurface)
                                .border(
                                    1.dp,
                                    if (eqActive) t.ytmAccent else t.ytmBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Equalizer,
                                contentDescription = "Equalizer",
                                tint = t.ytmAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Equalizer",
                            color = if (eqActive) t.ytmAccent else t.ytmText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // 4. Sleep Timer Round Button
                    val sleepActive = sleepSecLeft > 0 || sleepAtEnd
                    val sleepShortLabel = when {
                        sleepSecLeft > 0 -> "Sleep (${(sleepSecLeft + 59) / 60}m)"
                        sleepAtEnd -> "Sleep (End)"
                        else -> "Sleep"
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .kashishTouchClickable(pressedScale = 0.90f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showSleepTimerSheet = true
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(if (sleepActive) t.ytmAccentSoft else t.ytmSurface)
                                .border(
                                    1.dp,
                                    if (sleepActive) t.ytmAccent else t.ytmBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "Sleep",
                                tint = t.ytmAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = sleepShortLabel,
                            color = if (sleepActive) t.ytmAccent else t.ytmText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Track Title, Clickable Separate Artists & Favorite Heart
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = playback.title.ifBlank { "Melodies for Kashish" },
                            color = t.ytmText,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val rawArtists = playback.artist.ifBlank { "Music Artist" }
                        val splitArtists = remember(rawArtists) {
                            rawArtists
                                .split(Regex("\\s*(?:,|&|•|\\||/|\\bfeat\\.?\\b|\\bft\\.?\\b|\\band\\b|\\bx\\b)\\s*", RegexOption.IGNORE_CASE))
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                                .distinct()
                                .ifEmpty { listOf(rawArtists) }
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            itemsIndexed(splitArtists) { idx, artistName ->
                                Text(
                                    text = artistName,
                                    color = t.ytmTextMuted,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .kashishTouchClickable(pressedScale = 0.94f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedArtistForProfile = artistName
                                        }
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(t.ytmSurface.copy(alpha = 0.65f))
                                        .border(0.5.dp, t.ytmBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.5.dp)
                                )
                                if (idx < splitArtists.lastIndex) {
                                    Text(
                                        text = "•",
                                        color = t.ytmTextMuted.copy(alpha = 0.65f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            if (playback.videoId.isNotEmpty()) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                NativeMusicSession.toggleFavorite(
                                    context,
                                    NativeSongItem(
                                        playback.videoId,
                                        playback.title,
                                        playback.artist,
                                        playback.thumbnail
                                    )
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFav) t.ytmAccent else t.ytmText,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    var downloadingVideoId by remember { mutableStateOf("") }
                    var downloadProgress by remember { mutableStateOf(-1f) }
                    var downloadedVideoId by remember { mutableStateOf("") }
                    LaunchedEffect(downloadedVideoId) {
                        if (downloadedVideoId.isNotEmpty()) {
                            kotlinx.coroutines.delay(2500L)
                            downloadedVideoId = ""
                        }
                    }
                    val isThisDownloading = downloadingVideoId == playback.videoId && playback.videoId.isNotEmpty()
                    val isThisDownloaded = downloadedVideoId == playback.videoId && playback.videoId.isNotEmpty()
                    IconButton(
                        enabled = !isThisDownloading,
                        onClick = {
                            val targetId = playback.videoId
                            if (targetId.isNotEmpty() && downloadingVideoId != targetId) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                downloadingVideoId = targetId
                                downloadProgress = -1f
                                Toast.makeText(context, "Downloading with metadata...", Toast.LENGTH_SHORT).show()
                                NativeMusicPlayerEngine.downloadTrackToPublicDownloads(
                                    context = context,
                                    videoId = targetId,
                                    title = playback.title,
                                    artist = playback.artist,
                                    onProgress = { p -> downloadProgress = p }
                                ) { ok, msg ->
                                    if (downloadingVideoId == targetId) {
                                        downloadingVideoId = ""
                                    }
                                    if (ok) {
                                        downloadedVideoId = targetId
                                    }
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    ) {
                        when {
                            isThisDownloading -> {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(26.dp)) {
                                    if (downloadProgress in 0.01f..1f) {
                                        CircularProgressIndicator(
                                            progress = { downloadProgress },
                                            color = t.ytmAccent,
                                            trackColor = t.ytmBorder,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    } else {
                                        CircularProgressIndicator(
                                            color = t.ytmAccent,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = "Downloading",
                                        tint = t.ytmText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            isThisDownloaded -> {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Downloaded",
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Download",
                                    tint = t.ytmText.copy(alpha = 0.85f),
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }
                    }
                }

                // Push Seek Bar & Play/Pause controls lower down into the comfortable bottom thumb zone
                Spacer(modifier = Modifier.weight(1f).heightIn(min = 18.dp))

                // Isolated Scrubber Composable (1Hz updates isolated purely to this leaf!)
                NativeIsolatedPlaybackScrubber()

                Spacer(modifier = Modifier.height(8.dp))

                // Primary Playback Controls (Shuffle / Prev / Play-Pause / Next / Repeat)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            NativeMusicSession.toggleShuffle()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (shuffleEnabled) t.ytmAccent else t.ytmTextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            NativeMusicSession.skipPrevious(context)
                        },
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                            tint = t.ytmText,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .kashishTouchClickable(pressedScale = 0.92f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                NativeMusicSession.togglePlayPause()
                            }
                            .clip(CircleShape)
                            .background(t.ytmText),
                        contentAlignment = Alignment.Center
                    ) {
                        if (playback.isBuffering) {
                            CircularProgressIndicator(
                                color = t.ytmBg,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playback.isPlaying) "Pause" else "Play",
                                tint = t.ytmBg,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            NativeMusicSession.skipNext(context)
                        },
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = t.ytmText,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            NativeMusicSession.cycleRepeatMode()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (repeatMode == NativeRepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Repeat",
                            tint = if (repeatMode != NativeRepeatMode.OFF) t.ytmAccent else t.ytmTextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (sleepSecLeft > 0 || sleepAtEnd) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val sleepLabel = if (sleepAtEnd) {
                        "Sleep timer: pausing at end of track"
                    } else {
                        val m = sleepSecLeft / 60
                        val s = sleepSecLeft % 60
                        "Sleep timer: ${m}:${s.toString().padStart(2, '0')} remaining"
                    }
                    Text(
                        text = sleepLabel,
                        color = t.ytmAccent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSleepTimerSheet = true }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Up Next (${queue.size})",
                        color = t.ytmText,
                        fontSize = 17.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (queue.size > 1) {
                            Text(
                                text = "Clear",
                                color = t.ytmAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        NativeMusicSession.clearQueueExceptCurrent()
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "Swipe down for Player",
                            color = t.ytmTextMuted,
                            fontSize = 11.5.sp
                        )
                    }
                }

                // YouTube Music Filter Chips Row (All, Familiar, Discover, Romantic, Chill, Party, Lo-Fi)
                val upNextFilterChips = listOf("All", "Familiar", "Discover", "Romantic", "Chill", "Party", "Lo-Fi")
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(upNextFilterChips) { chip ->
                        val active = upNextFilter == chip
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) t.ytmChipActiveBg else t.ytmChipBg)
                                .border(
                                    1.dp,
                                    if (active) t.ytmChipActiveBg else t.ytmBorder,
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    NativeMusicSession.setFilterAndReloadUpNext(context, chip)
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = chip,
                                color = if (active) t.ytmChipActiveText else t.ytmChipText,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                val upNextListState = rememberLazyListState()
                val upNextNestedScroll = remember(upNextListState) {
                    object : NestedScrollConnection {
                        override fun onPostScroll(
                            consumed: Offset,
                            available: Offset,
                            source: NestedScrollSource
                        ): Offset {
                            if (source == NestedScrollSource.Drag &&
                                available.y > 26f &&
                                upNextListState.firstVisibleItemIndex == 0 &&
                                upNextListState.firstVisibleItemScrollOffset == 0
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeBottomTab = "player"
                                return available
                            }
                            return Offset.Zero
                        }

                        override suspend fun onPreFling(available: Velocity): Velocity {
                            if (available.y > 600f &&
                                upNextListState.firstVisibleItemIndex == 0 &&
                                upNextListState.firstVisibleItemScrollOffset == 0
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeBottomTab = "player"
                                return available
                            }
                            return Velocity.Zero
                        }
                    }
                }

                val currentQueueIds = remember(queue) { queue.map { it.videoId }.toSet() }
                val recommendedCandidates = remember(upNextRecs, currentQueueIds) {
                    upNextRecs.filter { !currentQueueIds.contains(it.videoId) }
                }

                LazyColumn(
                    state = upNextListState,
                    modifier = Modifier
                        .weight(1f)
                        .nestedScroll(upNextNestedScroll),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Active queue items
                    items(queue, key = { "q_${it.videoId}" }) { item ->
                        val active = item.videoId == playback.videoId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) t.ytmAccentSoft else t.ytmSurface)
                                .border(
                                    1.dp,
                                    if (active) t.ytmAccent else t.ytmBorder,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    NativeMusicSession.playSong(context, item, queue, preserveQueueOrder = true)
                                }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = item.thumbnail,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(t.ytmSurfaceElevated)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.title,
                                        color = if (active) t.ytmAccent else t.ytmText,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (active) {
                                        Icon(
                                            imageVector = Icons.Rounded.Equalizer,
                                            contentDescription = "Playing",
                                            tint = t.ytmAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (active) "Playing Now • ${item.artist}" else item.artist,
                                    color = t.ytmTextMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!active) {
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        NativeMusicSession.removeFromQueue(item)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove",
                                        tint = t.ytmTextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // YouTube Music Recommendations Section (Autoplay & Similar tracks)
                    if (recommendedCandidates.isNotEmpty() || isUpNextLoading) {
                        item(key = "upnext_rec_section_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = t.ytmAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Similar songs & Autoplay",
                                        color = t.ytmText,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (isUpNextLoading) {
                                    CircularProgressIndicator(
                                        color = t.ytmAccent,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${recommendedCandidates.size} recommendations",
                                        color = t.ytmTextMuted,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }

                        items(recommendedCandidates, key = { "rec_${it.videoId}" }) { rec ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(t.ytmSurface)
                                    .border(1.dp, t.ytmBorder, RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        NativeMusicSession.playSong(context, rec, queue)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = rec.thumbnail,
                                    contentDescription = rec.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(t.ytmSurfaceElevated)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rec.title,
                                        color = t.ytmText,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = rec.artist,
                                        color = t.ytmTextMuted,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        NativeMusicSession.addToQueue(rec)
                                        Toast.makeText(context, "Added to Up Next ✨", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add to Up Next",
                                        tint = t.ytmAccent,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
            }

            // Bottom Action Bar: Left = Up Next | Center = Search | Right = Library
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(t.ytmChipBg)
                    .border(1.dp, t.ytmBorder, RoundedCornerShape(999.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val upNextSelected = activeBottomTab == "upnext"
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (upNextSelected) t.ytmSurfaceElevated else Color.Transparent)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeBottomTab = if (upNextSelected) "player" else "upnext"
                        }
                        .padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = if (upNextSelected) t.ytmText else t.ytmTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (upNextSelected) "Player" else "Up Next",
                        color = if (upNextSelected) t.ytmText else t.ytmTextMuted,
                        fontSize = 12.5.sp,
                        fontWeight = if (upNextSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.ytmAccentSoft)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showSearchInPlayer = true
                        }
                        .padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = t.ytmAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Search",
                        color = t.ytmText,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showLibraryInPlayer = true
                        }
                        .padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = "Library",
                        tint = t.ytmTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Library",
                        color = t.ytmTextMuted,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
                        }
                    }

                // Mini-Player Header Row inside the same unified morphing surface (permanently composed, cross-fades on RenderThread)
                Column(
                    modifier = Modifier
                        .layout { measurable, constraints ->
                            val p = expandFraction.value.coerceIn(0f, 1f)
                            val placeable = measurable.measure(constraints)
                            layout(placeable.width, placeable.height) {
                                if (p < 0.42f) {
                                    placeable.placeRelative(0, 0)
                                } else {
                                    // Park offscreen when expanded so Full Player header receives all taps
                                    placeable.placeRelative(placeable.width * 2, 0)
                                }
                            }
                        }
                        .fillMaxWidth()
                        .height(64.dp)
                        .graphicsLayer {
                            val p = expandFraction.value.coerceIn(0f, 1f)
                            alpha = (1f - (p / 0.36f)).coerceIn(0f, 1f)
                            translationY = -p * 16.dp.toPx()
                        },
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val miniHoriThresholdPx = remember(density) { with(density) { 18.dp.toPx() } }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .pointerInput(Unit) {
                                        val miniRowVelTracker = VelocityTracker()
                                        var totalX = 0f
                                        detectHorizontalDragGestures(
                                            onDragStart = {
                                                miniRowVelTracker.resetTracking()
                                                totalX = 0f
                                            },
                                            onHorizontalDrag = { change, dragAmount ->
                                                change.consume()
                                                totalX += dragAmount
                                                miniRowVelTracker.addPosition(change.uptimeMillis, Offset(totalX, 0f))
                                            },
                                            onDragEnd = {
                                                val vx = miniRowVelTracker.calculateVelocity().x
                                                if (totalX <= -miniHoriThresholdPx || (vx <= -150f && totalX < 0f)) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    NativeMusicSession.skipNext(context)
                                                } else if (totalX >= miniHoriThresholdPx || (vx >= 150f && totalX > 0f)) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    NativeMusicSession.skipPrevious(context)
                                                }
                                                totalX = 0f
                                            },
                                            onDragCancel = {
                                                totalX = 0f
                                            }
                                        )
                                    }
                                    .clickable { expandToFullPlayer() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val miniArtReq = remember(playback.videoId, playback.thumbnail) {
                                    ImageRequest.Builder(context)
                                        .data(playback.thumbnail)
                                        .memoryCacheKey("art_${playback.videoId}")
                                        .diskCacheKey("art_${playback.videoId}")
                                        .allowHardware(true)
                                        .build()
                                }
                                AsyncImage(
                                    model = miniArtReq,
                                    contentDescription = playback.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(t.ytmSurfaceElevated)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = playback.title,
                                        color = t.ytmText,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (playback.isBuffering) "Buffering..." else playback.artist,
                                        color = t.ytmTextMuted,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = { NativeMusicSession.togglePlayPause() },
                                modifier = Modifier.size(44.dp)
                            ) {
                                if (playback.isBuffering) {
                                    CircularProgressIndicator(
                                        color = t.ytmAccent,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playback.isPlaying) "Pause" else "Play",
                                        tint = t.ytmText,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { NativeMusicSession.skipNext(context) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Next",
                                    tint = t.ytmText,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        NativeMiniPlayerProgressStrip(
                            accentColor = t.ytmAccent,
                            bufferedColor = t.ytmTextMuted.copy(alpha = 0.38f),
                            trackColor = t.ytmBorder.copy(alpha = 0.35f)
                        )
                    }
            }
        }
    }

    if (showSearchInPlayer) {
        NativeMusicSearchOverlay(
            initialQuery = "",
            activeVideoId = playback.videoId,
            favoriteIds = favoriteIdsSet,
            onClose = { showSearchInPlayer = false },
            onSelectSong = { song, q, _ ->
                showSearchInPlayer = false
                NativeMusicSession.playSong(context, song, q)
            },
            onExpandMiniPlayer = { showSearchInPlayer = false },
            onToggleFavorite = { song -> NativeMusicSession.toggleFavorite(context, song) }
        )
    }

    if (showLibraryInPlayer) {
        NativeMusicLibrarySheet(
            onDismiss = { showLibraryInPlayer = false },
            onOpenNowPlaying = { showLibraryInPlayer = false }
        )
    }

    if (showSaveToPlaylistModal && playback.videoId.isNotEmpty()) {
        NativeSaveToPlaylistDialog(
            song = NativeSongItem(
                videoId = playback.videoId,
                title = playback.title,
                artist = playback.artist,
                thumbnail = playback.thumbnail
            ),
            playlists = userPlaylists,
            isLiked = isFav,
            onToggleLiked = {
                NativeMusicSession.toggleFavorite(
                    context,
                    NativeSongItem(
                        videoId = playback.videoId,
                        title = playback.title,
                        artist = playback.artist,
                        thumbnail = playback.thumbnail
                    )
                )
            },
            onDismiss = { showSaveToPlaylistModal = false }
        )
    }

    selectedArtistForProfile?.let { artistName ->
        NativeArtistProfileSheet(
            artistName = artistName,
            fallbackThumbnail = playback.thumbnail,
            activeVideoId = playback.videoId,
            favoriteIds = favoriteIdsSet,
            onDismiss = { selectedArtistForProfile = null },
            onPlaySong = { song, list ->
                selectedArtistForProfile = null
                NativeMusicSession.playSong(context, song, list)
            },
            onToggleFavorite = { song -> NativeMusicSession.toggleFavorite(context, song) }
        )
    }

    if (showSleepTimerSheet) {
        Dialog(
            onDismissRequest = { showSleepTimerSheet = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable { showSleepTimerSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                KashishSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    containerColor = t.ytmSheetBg,
                    borderColor = t.ytmBorder
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Sleep Timer",
                                color = t.ytmText,
                                fontSize = 19.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { showSleepTimerSheet = false }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = t.ytmText)
                            }
                        }
                        listOf(
                            0 to "Off (Cancel Timer)",
                            -1 to "End of current track",
                            10 to "10 minutes",
                            15 to "15 minutes",
                            30 to "30 minutes",
                            45 to "45 minutes",
                            60 to "60 minutes"
                        ).forEach { (mins, label) ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(t.ytmSurface)
                                    .border(1.dp, t.ytmBorder, RoundedCornerShape(14.dp))
                                    .clickable {
                                        when (mins) {
                                            0 -> NativeMusicSession.cancelSleepTimer()
                                            -1 -> NativeMusicSession.setSleepAtEndOfTrack()
                                            else -> NativeMusicSession.setSleepTimerMinutes(mins)
                                        }
                                        Toast.makeText(context, "Sleep timer: $label", Toast.LENGTH_SHORT).show()
                                        showSleepTimerSheet = false
                                    }
                                    .padding(horizontal = 16.dp, vertical = 13.dp)
                            ) {
                                Text(label, color = t.ytmText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeIsolatedPlaybackScrubber() {
    val t = LocalKashishTheme.current
    val progressFlow = remember {
        NativeMusicPlayerEngine.playbackStateFlow
            .map { NativePlaybackProgressState(it.currentPosSec, it.durationSec, it.bufferedPosSec) }
            .distinctUntilChanged()
    }
    val progressState by progressFlow.collectAsStateWithLifecycle(initialValue = NativePlaybackProgressState())
    val currentPosSec = progressState.currentPosSec
    val durationSec = progressState.durationSec
    val bufferedPosSec = progressState.bufferedPosSec

    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val safeDuration = durationSec.coerceAtLeast(1.0)
    val liveFraction = (currentPosSec / safeDuration).toFloat().coerceIn(0f, 1f)
    val bufferedFraction = (bufferedPosSec / safeDuration).toFloat().coerceIn(liveFraction, 1f)
    val displayedFraction = if (dragging) dragFraction else liveFraction
    val displayedPosSec = if (dragging) dragFraction * safeDuration else currentPosSec

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            // Layered track showing how much of the song is loaded/buffered
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(t.ytmBorder.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(bufferedFraction)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.ytmTextMuted.copy(alpha = 0.42f))
                )
            }
            Slider(
                value = displayedFraction,
                onValueChange = { next ->
                    dragging = true
                    dragFraction = next
                },
                onValueChangeFinished = {
                    val targetSec = dragFraction * safeDuration
                    dragging = false
                    NativeMusicPlayerEngine.seekTo(targetSec)
                },
                colors = SliderDefaults.colors(
                    thumbColor = t.ytmAccent,
                    activeTrackColor = t.ytmAccent,
                    inactiveTrackColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDurationMmSs(displayedPosSec),
                color = t.ytmTextMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = formatDurationMmSs(durationSec),
                color = t.ytmTextMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Studio 3-Band Equalizer Modal:
 * Defaults strictly to "Flat" (0/0/0), persists user adjustments across launches,
 * and drives real Media3 per-session hardware Equalizer/BassBoost/LoudnessEnhancer.
 */
@Composable
fun NativeEqualizerModal(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val t = LocalKashishTheme.current
    val eq by NativeMusicSession.eqState.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            KashishSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                containerColor = t.ytmSheetBg,
                borderColor = t.ytmBorder
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Studio Equalizer",
                                color = t.ytmText,
                                fontSize = 19.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Active preset: ${eq.preset}",
                                color = t.ytmAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = t.ytmText)
                        }
                    }

                    // Preset Pills
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EQ_PRESETS, key = { it.name }) { preset ->
                            val selected = eq.preset.equals(preset.name, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) t.ytmChipActiveBg else t.ytmChipBg)
                                    .border(
                                        1.dp,
                                        if (selected) t.ytmChipActiveBg else t.ytmBorder,
                                        RoundedCornerShape(999.dp)
                                    )
                                    .clickable {
                                        NativeMusicSession.updateEq(
                                            context,
                                            preset.bass,
                                            preset.mid,
                                            preset.treble,
                                            preset.name
                                        )
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = preset.name,
                                    color = if (selected) t.ytmChipActiveText else t.ytmChipText,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    EqBandSlider(
                        label = "Bass (60Hz – 250Hz)",
                        valueDb = eq.bassDb,
                        onValueChange = { next ->
                            NativeMusicSession.updateEq(context, next, eq.midDb, eq.trebleDb, "Custom")
                        }
                    )
                    EqBandSlider(
                        label = "Mid (500Hz – 2kHz)",
                        valueDb = eq.midDb,
                        onValueChange = { next ->
                            NativeMusicSession.updateEq(context, eq.bassDb, next, eq.trebleDb, "Custom")
                        }
                    )
                    EqBandSlider(
                        label = "Treble (4kHz – 16kHz)",
                        valueDb = eq.trebleDb,
                        onValueChange = { next ->
                            NativeMusicSession.updateEq(context, eq.bassDb, eq.midDb, next, "Custom")
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                NativeMusicSession.updateEq(context, 0, 0, 0, "Flat")
                            },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = t.ytmChipBg,
                                contentColor = t.ytmText
                            ),
                            border = BorderStroke(1.dp, t.ytmBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset Flat", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = t.ytmAccent,
                                contentColor = t.ytmChipActiveText
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Done", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EqBandSlider(
    label: String,
    valueDb: Int,
    onValueChange: (Int) -> Unit
) {
    val t = LocalKashishTheme.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = t.ytmText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = if (valueDb > 0) "+$valueDb dB" else "$valueDb dB",
                color = if (valueDb != 0) t.ytmAccent else t.ytmTextMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = valueDb.toFloat(),
            onValueChange = { onValueChange(it.toInt().coerceIn(-12, 12)) },
            valueRange = -12f..12f,
            steps = 23,
            colors = SliderDefaults.colors(
                thumbColor = t.ytmAccent,
                activeTrackColor = t.ytmAccent,
                inactiveTrackColor = t.ytmBorder
            )
        )
    }
}

/**
 * Music Library Sheet: Custom Playlists (with Create Playlist), Liked Songs (Room), and Play History (Room).
 */
@Composable
fun NativeMusicLibrarySheet(
    onDismiss: () -> Unit,
    onOpenNowPlaying: () -> Unit
) {
    val context = LocalContext.current
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val dao = remember(context) { NativeAppDatabase.getInstance(context).dao() }
    val favorites by dao.observeFavorites().collectAsStateWithLifecycle(initialValue = emptyList())
    val recent by dao.observeRecentTracks().collectAsStateWithLifecycle(initialValue = emptyList())
    val playlists by NativeMusicSession.playlists.collectAsStateWithLifecycle()
    val activeVideoIdFlow = remember {
        NativeMusicPlayerEngine.playbackStateFlow.map { it.videoId }.distinctUntilChanged()
    }
    val activeVideoId by activeVideoIdFlow.collectAsStateWithLifecycle(initialValue = "")
    val favIds = remember(favorites) { favorites.map { it.videoId }.toSet() }

    LaunchedEffect(Unit) {
        NativeMusicSession.ensurePlaylistsLoaded(context)
    }

    var activeTab by remember { mutableIntStateOf(0) } // 0=Playlists, 1=Liked, 2=History
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    val selectedPlaylist = remember(playlists, selectedPlaylistId) {
        playlists.firstOrNull { it.id == selectedPlaylistId }
    }
    val libraryListState = rememberLazyListState()
    val density = LocalDensity.current
    val dismissThresholdPx = remember(density) { with(density) { 56.dp.toPx() } }
    val sheetDragOffsetY = remember { Animatable(0f) }

    fun releaseSheetDrag(velocityY: Float) {
        if (sheetDragOffsetY.value >= dismissThresholdPx || (sheetDragOffsetY.value > 0f && velocityY >= 240f)) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onDismiss()
        } else {
            scope.launch {
                sheetDragOffsetY.animateTo(0f, KashishMotion.LivingFlowSheetSpring)
            }
        }
    }

    val librarySwipeConnection = remember(libraryListState, dismissThresholdPx, onDismiss) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val curY = sheetDragOffsetY.value
                if (available.y < 0f && curY > 0f) {
                    val consumedY = (-curY).coerceAtLeast(available.y)
                    scope.launch {
                        sheetDragOffsetY.snapTo((curY + consumedY).coerceAtLeast(0f))
                    }
                    return Offset(0f, consumedY)
                }
                val listIsAtTop = libraryListState.firstVisibleItemIndex == 0 &&
                    libraryListState.firstVisibleItemScrollOffset == 0
                if (source == NestedScrollSource.Drag && available.y > 0f && listIsAtTop) {
                    scope.launch {
                        sheetDragOffsetY.snapTo((sheetDragOffsetY.value + available.y).coerceAtLeast(0f))
                    }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val listIsAtTop = libraryListState.firstVisibleItemIndex == 0 &&
                    libraryListState.firstVisibleItemScrollOffset == 0
                if (source == NestedScrollSource.Drag && available.y > 0f && listIsAtTop) {
                    scope.launch {
                        sheetDragOffsetY.snapTo((sheetDragOffsetY.value + available.y).coerceAtLeast(0f))
                    }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (sheetDragOffsetY.value > 0f) {
                    if (sheetDragOffsetY.value >= dismissThresholdPx || available.y >= 240f) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                    } else {
                        sheetDragOffsetY.animateTo(0f, KashishMotion.LivingFlowSheetSpring)
                    }
                    return available
                }
                return Velocity.Zero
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
                .background(Color(0x99000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            KashishSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.86f)
                    .nestedScroll(librarySwipeConnection)
                    .graphicsLayer { translationY = sheetDragOffsetY.value }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {},
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                containerColor = t.ytmSheetBg,
                borderColor = t.ytmBorder
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    // Top Drag Handle + Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(dismissThresholdPx) {
                                val velocityTracker = VelocityTracker()
                                var totalDy = 0f
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        velocityTracker.resetTracking()
                                        totalDy = 0f
                                    },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        totalDy += dragAmount
                                        velocityTracker.addPosition(change.uptimeMillis, Offset(0f, totalDy))
                                        val nextY = (sheetDragOffsetY.value + dragAmount).coerceAtLeast(0f)
                                        scope.launch { sheetDragOffsetY.snapTo(nextY) }
                                    },
                                    onDragEnd = {
                                        val vy = velocityTracker.calculateVelocity().y
                                        releaseSheetDrag(vy)
                                    },
                                    onDragCancel = {
                                        releaseSheetDrag(0f)
                                    }
                                )
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp, bottom = 8.dp)
                                .size(width = 44.dp, height = 4.5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(t.ytmTextMuted.copy(alpha = 0.45f))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (selectedPlaylist != null && activeTab == 0) {
                                    IconButton(
                                        onClick = { selectedPlaylistId = null },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Back",
                                            tint = t.ytmText
                                        )
                                    }
                                } else {
                                    Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = t.ytmAccent)
                                }
                                Text(
                                    text = if (selectedPlaylist != null && activeTab == 0) selectedPlaylist.name else "Your Music Library",
                                    color = t.ytmText,
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .kashishTouchClickable(pressedScale = 0.94f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showCreatePlaylistDialog = true
                                        }
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(t.ytmAccent)
                                        .padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "New Playlist",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Playlist",
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = t.ytmText)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3 Tabs: Playlists | Liked | History
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Playlists (${playlists.size})",
                            "Liked (${favorites.size})",
                            "History (${recent.size})"
                        ).forEachIndexed { idx, label ->
                            val selected = activeTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 40.dp)
                                    .kashishTouchClickable(pressedScale = 0.95f) {
                                        activeTab = idx
                                        if (idx != 0) selectedPlaylistId = null
                                    }
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) t.ytmChipActiveBg else t.ytmChipBg)
                                    .border(
                                        1.dp,
                                        if (selected) t.ytmChipActiveBg else t.ytmBorder,
                                        RoundedCornerShape(999.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) t.ytmChipActiveText else t.ytmChipText,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    when (activeTab) {
                        0 -> {
                            if (selectedPlaylist != null) {
                                // Selected Playlist Detail View
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${selectedPlaylist.tracks.size} song${if (selectedPlaylist.tracks.size == 1) "" else "s"}",
                                        color = t.ytmTextMuted,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (selectedPlaylist.tracks.isNotEmpty()) {
                                            Row(
                                                modifier = Modifier
                                                    .kashishTouchClickable(pressedScale = 0.94f) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        NativeMusicSession.playSong(
                                                            context,
                                                            selectedPlaylist.tracks.first(),
                                                            selectedPlaylist.tracks
                                                        )
                                                        onDismiss()
                                                        onOpenNowPlaying()
                                                    }
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(t.ytmAccent)
                                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = "Play All",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Play All",
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                NativeMusicSession.deletePlaylist(context, selectedPlaylist.id)
                                                selectedPlaylistId = null
                                                Toast.makeText(context, "Playlist deleted", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "Delete Playlist",
                                                tint = t.ytmTextMuted,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                if (selectedPlaylist.tracks.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "This playlist is empty.\nTap \"Save to Playlist\" on any song to add it here.",
                                            color = t.ytmTextMuted,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(24.dp)
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        state = libraryListState,
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(
                                            selectedPlaylist.tracks,
                                            key = { "pl_tr_${selectedPlaylist.id}_${it.videoId}" }
                                        ) { song ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Box(modifier = Modifier.weight(1f)) {
                                                    SongListRowCard(
                                                        song = song,
                                                        isActive = activeVideoId == song.videoId,
                                                        isFavorite = favIds.contains(song.videoId),
                                                        onPlay = {
                                                            NativeMusicSession.playSong(context, song, selectedPlaylist.tracks)
                                                            onDismiss()
                                                            onOpenNowPlaying()
                                                        },
                                                        onToggleFavorite = {
                                                            NativeMusicSession.toggleFavorite(context, song)
                                                        }
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        NativeMusicSession.removeTrackFromPlaylist(
                                                            context,
                                                            selectedPlaylist.id,
                                                            song.videoId
                                                        )
                                                    },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Remove from playlist",
                                                        tint = t.ytmTextMuted,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else if (playlists.isEmpty()) {
                                // Empty Playlists State with prominent Create Playlist CTA
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(CircleShape)
                                            .background(t.ytmAccentSoft)
                                            .border(1.dp, t.ytmAccent.copy(alpha = 0.45f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.QueueMusic,
                                            contentDescription = null,
                                            tint = t.ytmAccent,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "No playlists yet",
                                        color = t.ytmText,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Create your own custom playlists for late-night drives, romantic moods, or daily favorites.",
                                        color = t.ytmTextMuted,
                                        fontSize = 12.5.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showCreatePlaylistDialog = true
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = t.ytmAccent,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(999.dp),
                                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Create New Playlist",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    state = libraryListState,
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(playlists, key = { "user_pl_${it.id}" }) { pl ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .kashishTouchClickable(pressedScale = 0.97f) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    selectedPlaylistId = pl.id
                                                }
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(t.ytmSurface)
                                                .border(1.dp, t.ytmBorder, RoundedCornerShape(18.dp))
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            val cover = pl.tracks.firstOrNull()?.thumbnail.orEmpty()
                                            Box(
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(t.ytmAccentSoft),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (cover.startsWith("http", ignoreCase = true)) {
                                                    AsyncImage(
                                                        model = cover,
                                                        contentDescription = pl.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.MusicNote,
                                                        contentDescription = null,
                                                        tint = t.ytmAccent,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = pl.name,
                                                    color = t.ytmText,
                                                    fontSize = 14.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "${pl.tracks.size} song${if (pl.tracks.size == 1) "" else "s"}",
                                                    color = t.ytmTextMuted,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            if (pl.tracks.isNotEmpty()) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .kashishTouchClickable(pressedScale = 0.90f) {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            NativeMusicSession.playSong(context, pl.tracks.first(), pl.tracks)
                                                            onDismiss()
                                                            onOpenNowPlaying()
                                                        }
                                                        .clip(CircleShape)
                                                        .background(t.ytmAccent),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.PlayArrow,
                                                        contentDescription = "Play Playlist",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    NativeMusicSession.deletePlaylist(context, pl.id)
                                                    Toast.makeText(context, "Deleted \"${pl.name}\"", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Delete,
                                                    contentDescription = "Delete",
                                                    tint = t.ytmTextMuted,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            val displayedSongs = remember(activeTab, favorites, recent) {
                                when (activeTab) {
                                    1 -> favorites.map { NativeSongItem(it.videoId, it.title, it.artist, it.thumbnail, it.durationText) }
                                    else -> recent.map { NativeSongItem(it.videoId, it.title, it.artist, it.thumbnail, it.durationText) }
                                }
                            }

                            if (displayedSongs.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .pointerInput(dismissThresholdPx) {
                                            val velocityTracker = VelocityTracker()
                                            var totalDy = 0f
                                            detectVerticalDragGestures(
                                                onDragStart = {
                                                    velocityTracker.resetTracking()
                                                    totalDy = 0f
                                                },
                                                onVerticalDrag = { change, dragAmount ->
                                                    change.consume()
                                                    totalDy += dragAmount
                                                    velocityTracker.addPosition(change.uptimeMillis, Offset(0f, totalDy))
                                                    val nextY = (sheetDragOffsetY.value + dragAmount).coerceAtLeast(0f)
                                                    scope.launch { sheetDragOffsetY.snapTo(nextY) }
                                                },
                                                onDragEnd = {
                                                    releaseSheetDrag(velocityTracker.calculateVelocity().y)
                                                },
                                                onDragCancel = {
                                                    releaseSheetDrag(0f)
                                                }
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (activeTab) {
                                            1 -> "Tap the heart on any song to build your Liked collection 💖"
                                            else -> "Songs you play will appear here automatically 🎵"
                                        },
                                        color = t.ytmTextMuted,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(24.dp)
                                    )
                                }
                            } else {
                                LazyColumn(
                                    state = libraryListState,
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(displayedSongs, key = { "lib_${activeTab}_${it.videoId}" }) { song ->
                                        SongListRowCard(
                                            song = song,
                                            isActive = activeVideoId == song.videoId,
                                            isFavorite = favIds.contains(song.videoId),
                                            onPlay = {
                                                NativeMusicSession.playSong(context, song, displayedSongs)
                                                onDismiss()
                                                onOpenNowPlaying()
                                            },
                                            onToggleFavorite = {
                                                NativeMusicSession.toggleFavorite(context, song)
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

    if (showCreatePlaylistDialog) {
        NativeCreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
            onCreated = { created ->
                showCreatePlaylistDialog = false
                activeTab = 0
                selectedPlaylistId = created.id
                Toast.makeText(context, "Playlist \"${created.name}\" created", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun NativeCreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreated: (NativeUserPlaylist) -> Unit
) {
    val context = LocalContext.current
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current
    var nameInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        KashishSurfaceCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            containerColor = t.ytmSheetBg,
            borderColor = t.ytmBorder
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "New Playlist",
                        color = t.ytmText,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = t.ytmTextMuted)
                    }
                }

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 50) nameInput = it },
                    placeholder = {
                        Text(
                            text = "e.g., Late Night Vibes",
                            color = t.ytmTextMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = t.ytmText,
                        unfocusedTextColor = t.ytmText,
                        focusedBorderColor = t.ytmAccent,
                        unfocusedBorderColor = t.ytmBorder,
                        cursorColor = t.ytmAccent
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val created = NativeMusicSession.createPlaylist(context, nameInput)
                            if (created != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCreated(created)
                            }
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        enabled = nameInput.trim().isNotEmpty(),
                        onClick = {
                            val created = NativeMusicSession.createPlaylist(context, nameInput)
                            if (created != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCreated(created)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = t.ytmAccent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Create Playlist",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeSaveToPlaylistDialog(
    song: NativeSongItem,
    playlists: List<NativeUserPlaylist>,
    isLiked: Boolean,
    onToggleLiked: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current
    var newPlaylistName by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            KashishSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {},
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                containerColor = t.ytmSheetBg,
                borderColor = t.ytmBorder
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(width = 44.dp, height = 4.5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.ytmTextMuted.copy(alpha = 0.45f))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Save to Playlist",
                                color = t.ytmText,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = song.title.ifBlank { "Current Track" },
                                color = t.ytmTextMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = t.ytmText)
                        }
                    }

                    // Quick Create & Add inline row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newPlaylistName,
                            onValueChange = { if (it.length <= 50) newPlaylistName = it },
                            placeholder = {
                                Text(
                                    text = "New playlist name...",
                                    color = t.ytmTextMuted,
                                    fontSize = 13.sp
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = t.ytmText,
                                unfocusedTextColor = t.ytmText,
                                focusedBorderColor = t.ytmAccent,
                                unfocusedBorderColor = t.ytmBorder,
                                cursorColor = t.ytmAccent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            enabled = newPlaylistName.trim().isNotEmpty(),
                            onClick = {
                                val created = NativeMusicSession.createPlaylist(context, newPlaylistName, song)
                                if (created != null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    newPlaylistName = ""
                                    Toast.makeText(
                                        context,
                                        "Saved to \"${created.name}\"",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = t.ytmAccent,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Create and add",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Liked Songs shortcut row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .kashishTouchClickable(pressedScale = 0.97f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleLiked()
                            }
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isLiked) t.ytmAccentSoft else t.ytmSurface)
                            .border(
                                1.dp,
                                if (isLiked) t.ytmAccent else t.ytmBorder,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(t.ytmAccentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = t.ytmAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Liked Songs",
                                color = t.ytmText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isLiked) "Saved in Liked Songs" else "Tap to add to Liked Songs",
                                color = t.ytmTextMuted,
                                fontSize = 11.5.sp
                            )
                        }
                        if (isLiked) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Liked",
                                tint = t.ytmAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (playlists.isEmpty()) {
                        Text(
                            text = "Create your first playlist above to organize songs your way.",
                            color = t.ytmTextMuted,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(playlists, key = { "save_pl_${it.id}" }) { pl ->
                                val alreadyAdded = pl.tracks.any { it.videoId == song.videoId }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .kashishTouchClickable(pressedScale = 0.97f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            val added = NativeMusicSession.toggleTrackInPlaylist(context, pl.id, song)
                                            Toast.makeText(
                                                context,
                                                if (added) "Added to \"${pl.name}\"" else "Removed from \"${pl.name}\"",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (alreadyAdded) t.ytmAccentSoft else t.ytmSurface)
                                        .border(
                                            1.dp,
                                            if (alreadyAdded) t.ytmAccent else t.ytmBorder,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(t.ytmSurfaceElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.QueueMusic,
                                            contentDescription = null,
                                            tint = t.ytmAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pl.name,
                                            color = t.ytmText,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${pl.tracks.size} song${if (pl.tracks.size == 1) "" else "s"}",
                                            color = t.ytmTextMuted,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = if (alreadyAdded) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                        contentDescription = if (alreadyAdded) "In playlist" else "Add to playlist",
                                        tint = if (alreadyAdded) t.ytmAccent else t.ytmTextMuted,
                                        modifier = Modifier.size(22.dp)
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

@Composable
private fun NativeArtistProfileSheet(
    artistName: String,
    fallbackThumbnail: String,
    activeVideoId: String,
    favoriteIds: Set<String>,
    onDismiss: () -> Unit,
    onPlaySong: (NativeSongItem, List<NativeSongItem>) -> Unit,
    onToggleFavorite: (NativeSongItem) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val t = LocalKashishTheme.current

    var tracks by remember(artistName) { mutableStateOf<List<NativeSongItem>>(emptyList()) }
    var isLoading by remember(artistName) { mutableStateOf(true) }

    LaunchedEffect(artistName) {
        isLoading = true
        val fetched = withContext(Dispatchers.IO) {
            parseNativeSongsJson(
                NativeMediaDataService.searchYouTubeMusicSongsSync(context, "$artistName songs")
            )
        }
        tracks = fetched
        isLoading = false
    }

    val heroArt = tracks.firstOrNull()?.thumbnail?.takeIf { it.isNotBlank() } ?: fallbackThumbnail

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        KashishThemedBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(t.navBg)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = t.ytmText
                    )
                }
                AsyncImage(
                    model = heroArt,
                    contentDescription = artistName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(t.ytmSurfaceElevated)
                        .border(1.5.dp, t.ytmAccent, CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = artistName,
                        color = t.ytmText,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isLoading) "Loading artist tracks..." else "${tracks.size} top songs",
                        color = t.ytmTextMuted,
                        fontSize = 12.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(t.ytmBorder)
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = t.ytmAccent)
                }
            } else if (tracks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No songs found for $artistName.",
                        color = t.ytmTextMuted,
                        fontSize = 13.5.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tracks, key = { "art_${artistName}_${it.videoId}" }) { song ->
                        SongListRowCard(
                            song = song,
                            isActive = activeVideoId == song.videoId,
                            isFavorite = favoriteIds.contains(song.videoId),
                            onPlay = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPlaySong(song, tracks)
                            },
                            onToggleFavorite = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFavorite(song)
                            }
                        )
                    }
                }
            }
        }
        }
    }
}
