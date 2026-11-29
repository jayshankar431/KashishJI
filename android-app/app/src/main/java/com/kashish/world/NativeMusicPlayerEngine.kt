package com.kashish.world

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Native Media3 ExoPlayer Audio Engine:
 * - Plays YouTube Music audio natively via Android AudioTrack / MediaCodec (100% immune to WebView throttling)
 * - 150MB LRU disk cache (`SimpleCache`) + instant-start anti-stutter RAM buffer (`DefaultLoadControl`)
 * - Real per-session hardware Equalizer + BassBoost + LoudnessEnhancer attached to `exoPlayer.audioSessionId`
 * - Parallel-racing multi-client InnerTube stream resolver with 18-min URL cache + chunk pre-warming
 * - Zero JS bridge chatter while app is backgrounded to eliminate CPU usage during heavy multitasking
 */
data class NativePlaybackState(
    val videoId: String = "",
    val title: String = "",
    val artist: String = "",
    val thumbnail: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPosSec: Double = 0.0,
    val durationSec: Double = 0.0
)

@androidx.annotation.OptIn(markerClass = [UnstableApi::class])
@Suppress("UnsafeOptInUsageError")
object NativeMusicPlayerEngine {
    private val _playbackStateFlow = MutableStateFlow(NativePlaybackState())
    val playbackStateFlow: StateFlow<NativePlaybackState> = _playbackStateFlow.asStateFlow()
    private const val TAG = "NativeMusicEngine"
    private const val AUDIO_CACHE_MAX_BYTES = 150L * 1024L * 1024L // 150 MB native audio disk cache
    private const val STREAM_URL_TTL_MS = 30L * 60L * 1000L // 30 minutes
    private const val PRELOAD_WARM_BYTES = 256L * 1024L // Pre-warm initial ~256KB (~32s of 64kbps audio) into SimpleCache

    private data class CachedStream(
        val videoId: String,
        val url: String,
        val mimeType: String,
        val bitrate: Int,
        val expiresAtMs: Long
    )

    private val mainHandler = Handler(Looper.getMainLooper())
    // Dedicated high-priority pool for active user play requests (never blocked by background preloads)
    private val playExecutor = Executors.newCachedThreadPool()
    // Separate bounded pool for background stream URL resolution & cache pre-warming
    private val preloadExecutor = Executors.newFixedThreadPool(2)
    private val streamCache = ConcurrentHashMap<String, CachedStream>()
    // Prevent repeated UI preload requests from queuing duplicate resolver work.
    private val preloadInFlight = ConcurrentHashMap.newKeySet<String>()
    private val playTokenCounter = AtomicLong(0L)
    @Volatile
    private var lastWinningClientIndex: Int = 0

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var exoPlayer: ExoPlayer? = null

    @Volatile
    private var simpleCache: SimpleCache? = null

    @Volatile
    private var sessionEqualizer: Equalizer? = null

    @Volatile
    private var sessionBassBoost: BassBoost? = null

    @Volatile
    private var sessionLoudness: LoudnessEnhancer? = null

    @Volatile
    private var attachedAudioSessionId: Int = C.AUDIO_SESSION_ID_UNSET

    @Volatile
    private var currentVideoId: String = ""

    @Volatile
    private var recoveryAttemptedVideoId: String = ""

    private var lastEmittedState: String = ""
    private var lastEmittedVideoId: String = ""
    private var lastEmittedTimeMs: Long = 0L

    private var lastNotifIsPlaying: Boolean? = null
    private var lastNotifVideoId: String = ""
    private var lastNotifTimeMs: Long = 0L

    @Volatile
    private var currentTitle: String = ""

    @Volatile
    private var currentArtist: String = ""

    @Volatile
    private var currentThumbnail: String = ""

    @Volatile
    private var currentVolume: Float = 0.9f

    @Volatile
    private var eqBassDb: Int = 0

    @Volatile
    private var eqMidDb: Int = 0

    @Volatile
    private var eqTrebleDb: Int = 0

    @Volatile
    private var eqPresetName: String = "Flat"

    @Volatile
    var isAppInBackground: Boolean = false

    @Volatile
    var isMediaSessionServiceActive: Boolean = false

    @Volatile
    var onTrackEndedListener: (() -> Unit)? = null

    @Volatile
    var onSkipNextListener: (() -> Unit)? = null

    @Volatile
    var onSkipPreviousListener: (() -> Unit)? = null

    private var positionSyncRunnable: Runnable? = null

    internal fun obtainOrCreatePlayerOnMain(ctx: Context): ExoPlayer {
        check(Looper.myLooper() == Looper.getMainLooper()) {
            "Media3 ExoPlayer must be accessed on the application main looper"
        }
        return ensurePlayerOnMain(ctx)
    }

    fun dispatchSkipNext(context: Context) {
        val listener = onSkipNextListener
        if (listener != null) {
            listener.invoke()
        } else {
            NativeMusicSession.skipNext(context.applicationContext)
        }
    }

    fun dispatchSkipPrevious(context: Context) {
        val listener = onSkipPreviousListener
        if (listener != null) {
            listener.invoke()
        } else {
            NativeMusicSession.skipPrevious(context.applicationContext)
        }
    }

    @Synchronized
    private fun getOrCreateSimpleCache(ctx: Context): SimpleCache? {
        simpleCache?.let { return it }
        return try {
            val cacheDir = File(ctx.cacheDir, "kashish_audio_cache").apply { mkdirs() }
            val evictor = LeastRecentlyUsedCacheEvictor(AUDIO_CACHE_MAX_BYTES)
            val dbProvider = StandaloneDatabaseProvider(ctx)
            SimpleCache(cacheDir, evictor, dbProvider).also { simpleCache = it }
        } catch (e: Exception) {
            Log.w(TAG, "SimpleCache init note: ${e.message}")
            null
        }
    }

    private fun ensurePlayerOnMain(ctx: Context): ExoPlayer {
        appContext = ctx.applicationContext
        exoPlayer?.let { return it }

        val appCtx = ctx.applicationContext
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 14; en_US; Quest 3)")
            .setConnectTimeoutMs(5_000)
            .setReadTimeoutMs(8_000)
            .setAllowCrossProtocolRedirects(true)

        val cache = getOrCreateSimpleCache(appCtx)
        val dataSourceFactory: DataSource.Factory = if (cache != null) {
            CacheDataSource.Factory()
                .setCache(cache)
                .setUpstreamDataSourceFactory(httpFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        } else {
            httpFactory
        }

        // Ultra-fast-start anti-stutter buffer: starts audio in ~120ms while buffering up to 45s ahead
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                12_000, // minBufferMs
                45_000, // maxBufferMs
                120,    // bufferForPlaybackMs (~0.1s instant start on tap)
                500     // bufferForPlaybackAfterRebufferMs
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val player = ExoPlayer.Builder(appCtx)
            .setLooper(Looper.getMainLooper())
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        player.volume = currentVolume
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        emitStateToWebView("buffering")
                    }
                    Player.STATE_READY -> {
                        attachEqualizerToSession(player.audioSessionId)
                        if (player.isPlaying) {
                            emitStateToWebView("playing")
                            updateNativeNotification(appCtx, true)
                            startForegroundPositionTicker()
                        } else {
                            emitStateToWebView("paused")
                            updateNativeNotification(appCtx, false)
                        }
                    }
                    Player.STATE_ENDED -> {
                        stopForegroundPositionTicker()
                        emitStateToWebView("ended")
                        onTrackEndedListener?.invoke()
                    }
                    Player.STATE_IDLE -> {
                        stopForegroundPositionTicker()
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    attachEqualizerToSession(player.audioSessionId)
                    emitStateToWebView("playing")
                    updateNativeNotification(appCtx, true)
                    startForegroundPositionTicker()
                } else if (player.playbackState == Player.STATE_READY) {
                    stopForegroundPositionTicker()
                    emitStateToWebView("paused")
                    updateNativeNotification(appCtx, false)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.w(TAG, "ExoPlayer error for $currentVideoId: ${error.message}")
                stopForegroundPositionTicker()
                val failedId = currentVideoId
                val resumeSec = (player.currentPosition.toDouble() / 1000.0).coerceAtLeast(0.0)
                streamCache.remove(failedId)
                if (failedId.isNotEmpty() && recoveryAttemptedVideoId != failedId) {
                    recoveryAttemptedVideoId = failedId
                    val token = playTokenCounter.get()
                    emitStateToWebView("buffering")
                    playExecutor.execute {
                        val refreshed = resolveAudioStreamSync(failedId, forceRefresh = true)
                        if (token != playTokenCounter.get()) return@execute
                        mainHandler.post {
                            if (token != playTokenCounter.get()) return@post
                            if (refreshed != null && refreshed.url.isNotBlank()) {
                                startPreparedMediaOnMain(appCtx, failedId, refreshed.url, resumeSec, token)
                            } else {
                                emitStateToWebView("error", error.message ?: "Native stream playback failed")
                            }
                        }
                    }
                    return
                }
                emitStateToWebView("error", error.message ?: "Native stream playback failed")
            }
        })

        player.addAnalyticsListener(object : AnalyticsListener {
            override fun onAudioSessionIdChanged(
                eventTime: AnalyticsListener.EventTime,
                audioSessionId: Int
            ) {
                attachEqualizerToSession(audioSessionId)
            }
        })

        exoPlayer = player
        return player
    }

    private fun startForegroundPositionTicker() {
        stopForegroundPositionTicker()
        val runnable = object : Runnable {
            override fun run() {
                val p = exoPlayer ?: return
                if (p.isPlaying && currentVideoId.isNotEmpty()) {
                    if (!isAppInBackground) {
                        emitStateToWebView("playing")
                    }
                    mainHandler.postDelayed(this, 1000L)
                }
            }
        }
        positionSyncRunnable = runnable
        mainHandler.postDelayed(runnable, 1000L)
    }

    private fun stopForegroundPositionTicker() {
        positionSyncRunnable?.let { mainHandler.removeCallbacks(it) }
        positionSyncRunnable = null
    }

    private fun updateNativeNotification(ctx: Context, isPlaying: Boolean) {
        // When Media3 KashishMediaSessionService is active, its built-in MediaNotificationProvider
        // owns the system media notification & lock-screen controls (avoiding duplicate notifications).
        if (isMediaSessionServiceActive) return
        if (currentTitle.isBlank()) return
        val now = android.os.SystemClock.elapsedRealtime()
        if (lastNotifIsPlaying == isPlaying && lastNotifVideoId == currentVideoId && (now - lastNotifTimeMs) < 350L) {
            return
        }
        lastNotifIsPlaying = isPlaying
        lastNotifVideoId = currentVideoId
        lastNotifTimeMs = now
        val p = exoPlayer
        val posSec = ((p?.currentPosition ?: 0L) / 1000L).coerceAtLeast(0L)
        val durMs = p?.duration ?: C.TIME_UNSET
        val durSec = if (durMs > 0L && durMs != C.TIME_UNSET) durMs / 1000L else 0L
        CallAndOverlayHelper.updateMusicNotification(
            context = ctx,
            title = currentTitle,
            artist = currentArtist,
            thumbnailUrl = currentThumbnail,
            isPlaying = isPlaying,
            positionSec = posSec,
            durationSec = durSec
        )
    }

    private fun emitStateToWebView(state: String, errorMsg: String = "") {
        val p = exoPlayer
        val posSec = ((p?.currentPosition ?: 0L).toDouble() / 1000.0).coerceAtLeast(0.0)
        val durMs = p?.duration ?: C.TIME_UNSET
        val durSec = if (durMs > 0L && durMs != C.TIME_UNSET) durMs.toDouble() / 1000.0 else 0.0
        _playbackStateFlow.value = NativePlaybackState(
            videoId = currentVideoId,
            title = currentTitle,
            artist = currentArtist,
            thumbnail = currentThumbnail,
            isPlaying = p?.isPlaying == true,
            isBuffering = state == "buffering" || p?.playbackState == Player.STATE_BUFFERING,
            currentPosSec = posSec,
            durationSec = durSec
        )
        val now = android.os.SystemClock.elapsedRealtime()
        if (state != "playing" && errorMsg.isEmpty() && state == lastEmittedState && currentVideoId == lastEmittedVideoId && (now - lastEmittedTimeMs) < 250L) {
            return
        }
        lastEmittedState = state
        lastEmittedVideoId = currentVideoId
        lastEmittedTimeMs = now
        val payload = JSONObject().apply {
            put("videoId", currentVideoId)
            put("state", state)
            put("currentTime", posSec)
            put("duration", durSec)
            if (errorMsg.isNotEmpty()) put("error", errorMsg)
        }.toString()
        MainActivity.dispatchNativeAudioState(payload)
    }

    private fun startPreparedMediaOnMain(
        appCtx: Context,
        cleanId: String,
        streamUrl: String,
        startSeconds: Double,
        token: Long
    ) {
        if (token != playTokenCounter.get()) return
        try {
            val player = ensurePlayerOnMain(appCtx)
            val metadataBuilder = MediaMetadata.Builder()
                .setTitle(currentTitle.ifBlank { "Melodies for Kashish" })
                .setArtist(currentArtist.ifBlank { "Music Artist" })
            if (currentThumbnail.startsWith("http://", ignoreCase = true) ||
                currentThumbnail.startsWith("https://", ignoreCase = true)
            ) {
                try {
                    metadataBuilder.setArtworkUri(Uri.parse(currentThumbnail))
                } catch (_: Exception) {}
            }
            val mediaItem = MediaItem.Builder()
                .setUri(streamUrl)
                .setMediaId(cleanId)
                .setCustomCacheKey("yt_audio_$cleanId")
                .setMediaMetadata(metadataBuilder.build())
                .build()

            player.setMediaItem(mediaItem)
            player.prepare()
            if (startSeconds > 0.5) {
                player.seekTo((startSeconds * 1000.0).toLong())
            }
            player.volume = currentVolume
            player.playWhenReady = true
            attachEqualizerToSession(player.audioSessionId)
        } catch (e: Exception) {
            Log.w(TAG, "ExoPlayer start failed: ${e.message}")
            emitStateToWebView("error", e.message ?: "ExoPlayer failed")
        }
    }

    fun playTrack(
        context: Context,
        videoId: String,
        title: String,
        artist: String,
        thumbnail: String,
        startSeconds: Double = 0.0
    ) {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return

        val appCtx = context.applicationContext
        appContext = appCtx
        KashishMediaSessionService.ensureStarted(appCtx)
        val token = playTokenCounter.incrementAndGet()

        currentVideoId = cleanId
        recoveryAttemptedVideoId = ""
        currentTitle = title.ifBlank { "Melodies for Kashish" }
        currentArtist = artist.ifBlank { "Music Artist" }
        currentThumbnail = thumbnail.trim()

        // Zero-hop fast path: if stream URL is already cached/preloaded, start ExoPlayer directly on main looper
        val cached = streamCache[cleanId]
        if (cached != null && System.currentTimeMillis() < cached.expiresAtMs && cached.url.isNotBlank()) {
            mainHandler.post {
                startPreparedMediaOnMain(appCtx, cleanId, cached.url, startSeconds, token)
            }
            return
        }

        mainHandler.post {
            val player = ensurePlayerOnMain(appCtx)
            player.playWhenReady = false
            emitStateToWebView("buffering")
        }

        playExecutor.execute {
            val resolved = resolveAudioStreamSync(cleanId, forceRefresh = false)
            if (token != playTokenCounter.get()) return@execute

            if (resolved == null || resolved.url.isBlank()) {
                mainHandler.post {
                    if (token == playTokenCounter.get()) {
                        emitStateToWebView("error", "No direct audio stream available")
                    }
                }
                return@execute
            }

            mainHandler.post {
                startPreparedMediaOnMain(appCtx, cleanId, resolved.url, startSeconds, token)
            }
        }
    }

    fun preloadTrack(videoId: String) {
        val cleanId = videoId.trim()
        // YouTube video IDs are 11 characters; reject invalid values before
        // occupying one of the background preload threads.
        if (cleanId.length != 11) return

        val cached = streamCache[cleanId]
        val hasValidUrl = cached != null && System.currentTimeMillis() < cached.expiresAtMs

        // Keep only one preload job per video ID at a time.
        if (!preloadInFlight.add(cleanId)) return

        try {
            preloadExecutor.execute {
                try {
                    val stream = if (hasValidUrl) {
                        cached
                    } else {
                        resolveAudioStreamSync(cleanId, forceRefresh = false)
                    }
                    if (stream != null && stream.url.isNotBlank()) {
                        warmInitialAudioChunk(cleanId, stream.url)
                    }
                } finally {
                    preloadInFlight.remove(cleanId)
                }
            }
        } catch (e: java.util.concurrent.RejectedExecutionException) {
            preloadInFlight.remove(cleanId)
            Log.w(TAG, "Preload queue rejected for $cleanId: ${e.message}")
        }
    }

    private fun warmInitialAudioChunk(videoId: String, streamUrl: String) {
        val ctx = appContext ?: return
        val cache = getOrCreateSimpleCache(ctx) ?: return
        val cacheKey = "yt_audio_$videoId"
        try {
            // Skip if initial bytes are already cached on disk
            if (cache.getCachedBytes(cacheKey, 0L, PRELOAD_WARM_BYTES) >= PRELOAD_WARM_BYTES / 2) {
                return
            }
            val httpFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 14; en_US; Quest 3)")
                .setConnectTimeoutMs(3_500)
                .setReadTimeoutMs(4_000)
                .setAllowCrossProtocolRedirects(true)
            val cacheDataSource = CacheDataSource.Factory()
                .setCache(cache)
                .setUpstreamDataSourceFactory(httpFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
                .createDataSource()
            val dataSpec = DataSpec.Builder()
                .setUri(streamUrl)
                .setPosition(0L)
                .setLength(PRELOAD_WARM_BYTES)
                .setKey(cacheKey)
                .build()
            val writer = CacheWriter(cacheDataSource, dataSpec, ByteArray(16 * 1024), null)
            writer.cache()
        } catch (_: Exception) {
            // Pre-warming is purely opportunistic; playback will still stream normally
        }
    }

    fun pause() {
        mainHandler.post {
            try {
                exoPlayer?.pause()
            } catch (_: Exception) {}
        }
    }

    fun resume() {
        mainHandler.post {
            try {
                val p = exoPlayer ?: return@post
                if (p.playbackState == Player.STATE_ENDED) {
                    p.seekTo(0L)
                }
                p.play()
            } catch (_: Exception) {}
        }
    }

    fun stop() {
        playTokenCounter.incrementAndGet()
        mainHandler.post {
            try {
                stopForegroundPositionTicker()
                exoPlayer?.stop()
                exoPlayer?.clearMediaItems()
            } catch (_: Exception) {}
        }
    }

    fun releaseIfIdle(fromService: Boolean = false) {
        mainHandler.post {
            try {
                if (!fromService && isMediaSessionServiceActive) return@post
                val p = exoPlayer ?: return@post
                if (p.isPlaying || p.playWhenReady) return@post
                stopForegroundPositionTicker()
                releaseSessionEffects()
                p.release()
                exoPlayer = null
            } catch (_: Exception) {}
        }
    }

    fun seekTo(seconds: Double) {
        val ms = (seconds * 1000.0).toLong().coerceAtLeast(0L)
        mainHandler.post {
            try {
                exoPlayer?.seekTo(ms)
                appContext?.let { ctx ->
                    val p = exoPlayer
                    if (p != null) updateNativeNotification(ctx, p.isPlaying)
                }
            } catch (_: Exception) {}
        }
    }

    fun setVolume(volume0To1: Float) {
        val clamped = volume0To1.coerceIn(0f, 1f)
        currentVolume = clamped
        mainHandler.post {
            try {
                exoPlayer?.volume = clamped
            } catch (_: Exception) {}
        }
    }

    fun getStateJson(): String {
        var posSec = 0.0
        var durSec = 0.0
        var isPlaying = false
        var isBuffering = false

        // ExoPlayer is application-looper confined. Read it directly when already
        // on that looper; posting and waiting here would block the very thread
        // needed to run the posted task and return an empty/stale state.
        val readPlayerState = {
            val player = exoPlayer
            if (player != null) {
                posSec = (player.currentPosition.toDouble() / 1000.0).coerceAtLeast(0.0)
                val durationMs = player.duration
                durSec = if (durationMs > 0L && durationMs != C.TIME_UNSET) {
                    durationMs.toDouble() / 1000.0
                } else {
                    0.0
                }
                isPlaying = player.isPlaying
                isBuffering = player.playbackState == Player.STATE_BUFFERING
            }
        }

        try {
            if (Looper.myLooper() == mainHandler.looper) {
                readPlayerState()
            } else {
                val latch = java.util.concurrent.CountDownLatch(1)
                mainHandler.post {
                    try {
                        readPlayerState()
                    } catch (_: Exception) {
                        // Return the best state snapshot available.
                    } finally {
                        latch.countDown()
                    }
                }
                latch.await(150, java.util.concurrent.TimeUnit.MILLISECONDS)
            }
        } catch (_: Exception) {
            // Keep safe defaults if the player is being torn down.
        }

        return JSONObject().apply {
            put("videoId", currentVideoId)
            put("currentTime", posSec)
            put("duration", durSec)
            put("isPlaying", isPlaying)
            put("isBuffering", isBuffering)
        }.toString()
    }

    @Synchronized
    fun applyEqualizer(context: Context, bassDb: Int, midDb: Int, trebleDb: Int, presetName: String) {
        eqBassDb = bassDb.coerceIn(-12, 12)
        eqMidDb = midDb.coerceIn(-12, 12)
        eqTrebleDb = trebleDb.coerceIn(-12, 12)
        val isFlat = eqBassDb == 0 && eqMidDb == 0 && eqTrebleDb == 0
        eqPresetName = if (isFlat) "Flat" else presetName.ifBlank { "Custom" }

        mainHandler.post {
            val player = exoPlayer
            val sessionId = player?.audioSessionId ?: C.AUDIO_SESSION_ID_UNSET
            if (sessionId != C.AUDIO_SESSION_ID_UNSET && sessionId > 0) {
                // Release global session-0 DSP so ExoPlayer per-session EQ never stacks double BassBoost
                CallAndOverlayHelper.releaseGlobalEqualizer()
                attachEqualizerToSession(sessionId)
            } else {
                // WebView / YouTube IFrame mode: use global session-0 DSP (and release if Flat)
                CallAndOverlayHelper.applyEqualizerSettings(context, eqBassDb, eqMidDb, eqTrebleDb, eqPresetName)
            }
        }
    }

    @Synchronized
    private fun attachEqualizerToSession(sessionId: Int) {
        if (sessionId == C.AUDIO_SESSION_ID_UNSET || sessionId <= 0) return

        val isFlat = eqBassDb == 0 && eqMidDb == 0 && eqTrebleDb == 0
        if (isFlat) {
            releaseSessionEffects()
            CallAndOverlayHelper.releaseGlobalEqualizer()
            return
        }

        if (attachedAudioSessionId != sessionId) {
            releaseSessionEffects()
            attachedAudioSessionId = sessionId
            try {
                sessionEqualizer = Equalizer(100, sessionId)
            } catch (e: Exception) {
                Log.w(TAG, "Session Equalizer init note: ${e.message}")
            }
        }

        try {
            sessionEqualizer?.let { eq ->
                eq.enabled = true
                val numBands = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minMb = if (range != null && range.size >= 2) range[0].toInt() else -1200
                val maxMb = if (range != null && range.size >= 2) range[1].toInt() else 1200
                for (b in 0 until numBands) {
                    val bandShort = b.toShort()
                    val centerHz = eq.getCenterFreq(bandShort) / 1000
                    val targetDb = when {
                        centerHz <= 250 -> eqBassDb
                        centerHz >= 2500 -> eqTrebleDb
                        else -> eqMidDb
                    }
                    val targetMb = (targetDb * 100).coerceIn(minMb, maxMb).toShort()
                    eq.setBandLevel(bandShort, targetMb)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Session Equalizer apply note: ${e.message}")
        }

        try {
            if (eqBassDb > 0) {
                if (sessionBassBoost == null) {
                    sessionBassBoost = BassBoost(100, sessionId)
                }
                sessionBassBoost?.let { bb ->
                    if (bb.strengthSupported) {
                        bb.enabled = true
                        val strength = ((eqBassDb.toFloat() / 12f) * 1000f).toInt().coerceIn(0, 1000).toShort()
                        bb.setStrength(strength)
                    }
                }
            } else {
                try {
                    sessionBassBoost?.setStrength(0.toShort())
                    sessionBassBoost?.enabled = false
                    sessionBassBoost?.release()
                } catch (_: Exception) {}
                sessionBassBoost = null
            }
        } catch (_: Exception) {}

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                val boostMb = (maxOf(eqBassDb, eqMidDb, eqTrebleDb).coerceAtLeast(0) * 45).coerceIn(0, 600)
                if (boostMb > 0) {
                    if (sessionLoudness == null) {
                        sessionLoudness = LoudnessEnhancer(sessionId)
                    }
                    sessionLoudness?.setTargetGain(boostMb)
                    sessionLoudness?.enabled = true
                } else {
                    try {
                        sessionLoudness?.setTargetGain(0)
                        sessionLoudness?.enabled = false
                        sessionLoudness?.release()
                    } catch (_: Exception) {}
                    sessionLoudness = null
                }
            }
        } catch (_: Exception) {}
    }

    @Synchronized
    private fun releaseSessionEffects() {
        try {
            sessionEqualizer?.enabled = false
            sessionEqualizer?.release()
        } catch (_: Exception) {}
        try {
            sessionBassBoost?.setStrength(0.toShort())
            sessionBassBoost?.enabled = false
            sessionBassBoost?.release()
        } catch (_: Exception) {}
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                sessionLoudness?.setTargetGain(0)
                sessionLoudness?.enabled = false
                sessionLoudness?.release()
            }
        } catch (_: Exception) {}
        sessionEqualizer = null
        sessionBassBoost = null
        sessionLoudness = null
        attachedAudioSessionId = C.AUDIO_SESSION_ID_UNSET
    }

    fun getAudioCacheSizeMb(context: Context): Double {
        val dir = File(context.cacheDir, "kashish_audio_cache")
        if (!dir.exists()) return 0.0
        var total = 0L
        dir.walkTopDown().forEach { if (it.isFile) total += it.length() }
        return total.toDouble() / (1024.0 * 1024.0)
    }

    fun downloadTrackToPublicDownloads(
        context: Context,
        videoId: String,
        title: String,
        artist: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        val cleanId = videoId.trim()
        if (cleanId.length != 11) {
            mainHandler.post { onComplete(false, "Invalid track ID") }
            return
        }
        val appCtx = context.applicationContext
        playExecutor.execute {
            var conn: java.net.HttpURLConnection? = null
            try {
                val stream = resolveAudioStreamSync(cleanId, forceRefresh = false)
                if (stream == null || stream.url.isBlank()) {
                    mainHandler.post { onComplete(false, "Could not resolve audio stream") }
                    return@execute
                }
                val safeTitle = title.ifBlank { "Track" }.replace(Regex("[^a-zA-Z0-9 ._-]"), "_").trim().take(50)
                val safeArtist = artist.ifBlank { "Artist" }.replace(Regex("[^a-zA-Z0-9 ._-]"), "_").trim().take(30)
                val ext = if (stream.mimeType.contains("mp4", true) || stream.mimeType.contains("m4a", true)) "m4a" else "webm"
                val fileName = "$safeTitle - $safeArtist.$ext"

                conn = (java.net.URL(stream.url).openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 12_000
                    readTimeout = 30_000
                    setRequestProperty("User-Agent", "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 14; en_US; Quest 3)")
                }
                if (conn.responseCode !in 200..299) {
                    mainHandler.post { onComplete(false, "Download failed (HTTP ${conn.responseCode})") }
                    return@execute
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = android.content.ContentValues().apply {
                        put(android.provider.MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(android.provider.MediaStore.Downloads.MIME_TYPE, if (ext == "m4a") "audio/mp4" else "audio/webm")
                        put(android.provider.MediaStore.Downloads.RELATIVE_PATH, "${android.os.Environment.DIRECTORY_DOWNLOADS}/Kashishhh")
                        put(android.provider.MediaStore.Downloads.IS_PENDING, 1)
                    }
                    val resolver = appCtx.contentResolver
                    val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("MediaStore insert failed")
                    resolver.openOutputStream(uri)?.use { out ->
                        conn.inputStream.use { input -> input.copyTo(out, 16 * 1024) }
                    }
                    values.clear()
                    values.put(android.provider.MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                } else {
                    @Suppress("DEPRECATION")
                    val dir = File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS), "Kashishhh").apply { mkdirs() }
                    val outFile = File(dir, fileName)
                    outFile.outputStream().use { out ->
                        conn.inputStream.use { input -> input.copyTo(out, 16 * 1024) }
                    }
                }
                mainHandler.post { onComplete(true, "Saved to Downloads/Kashishhh/$fileName") }
            } catch (e: Exception) {
                mainHandler.post { onComplete(false, e.message ?: "Download failed") }
            } finally {
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }
    }

    fun resolveAudioStreamJsonSync(videoId: String): String {
        val stream = resolveAudioStreamSync(videoId.trim(), false) ?: return "{}"
        return JSONObject().apply {
            put("videoId", stream.videoId)
            put("url", stream.url)
            put("mimeType", stream.mimeType)
            put("bitrate", stream.bitrate)
        }.toString()
    }

    private fun resolveAudioStreamSync(videoId: String, forceRefresh: Boolean): CachedStream? {
        if (videoId.length != 11) return null
        if (!forceRefresh) {
            val cached = streamCache[videoId]
            if (cached != null && System.currentTimeMillis() < cached.expiresAtMs) {
                return cached
            }
        }

        val allClients = listOf(
            Triple(
                "ANDROID_VR",
                "1.60.19",
                "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 14; en_US; Quest 3; Build/UP1A.231005.007.A1; Cronet/132.0.6808.3)"
            ),
            Triple(
                "IOS",
                "19.45.4",
                "com.google.ios.youtube/19.45.4 (iPhone16,2; U; CPU iOS 18_1_0 like Mac OS X;)"
            ),
            Triple(
                "ANDROID",
                "19.44.38",
                "com.google.android.youtube/19.44.38 (Linux; U; Android 14) gzip"
            )
        )

        // Prioritize last known fastest working client and race top 2 clients in parallel
        // so a stalled client never adds a 6-12 second sequential delay.
        val preferredIdx = lastWinningClientIndex.coerceIn(0, allClients.lastIndex)
        val orderedIndices = mutableListOf(preferredIdx)
        for (i in allClients.indices) {
            if (i != preferredIdx) orderedIndices.add(i)
        }

        val raceIndices = orderedIndices.take(2)
        val winner = AtomicReference<CachedStream?>(null)
        val winnerIdx = AtomicInteger(-1)
        val remaining = AtomicInteger(raceIndices.size)
        val doneLatch = CountDownLatch(1)

        for (idx in raceIndices) {
            val (clientName, clientVersion, userAgent) = allClients[idx]
            playExecutor.execute {
                try {
                    val res = queryInnerTubePlayer(videoId, clientName, clientVersion, userAgent)
                    if (res != null && winner.compareAndSet(null, res)) {
                        winnerIdx.set(idx)
                        doneLatch.countDown()
                    }
                } finally {
                    if (remaining.decrementAndGet() == 0) {
                        doneLatch.countDown()
                    }
                }
            }
        }

        try {
            doneLatch.await(3_800L, TimeUnit.MILLISECONDS)
        } catch (_: InterruptedException) {}

        val fastResult = winner.get()
        if (fastResult != null) {
            val wIdx = winnerIdx.get()
            if (wIdx in allClients.indices) {
                lastWinningClientIndex = wIdx
            }
            streamCache[videoId] = fastResult
            return fastResult
        }

        // Fallback to 3rd client if the top 2 parallel clients didn't return a stream
        if (orderedIndices.size > 2) {
            val fallbackIdx = orderedIndices[2]
            val (clientName, clientVersion, userAgent) = allClients[fallbackIdx]
            val fallbackRes = queryInnerTubePlayer(videoId, clientName, clientVersion, userAgent)
            if (fallbackRes != null) {
                lastWinningClientIndex = fallbackIdx
                streamCache[videoId] = fallbackRes
                return fallbackRes
            }
        }

        return null
    }

    private fun queryInnerTubePlayer(
        videoId: String,
        clientName: String,
        clientVersion: String,
        userAgent: String
    ): CachedStream? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://www.youtube.com/youtubei/v1/player?prettyPrint=false")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 3200
                readTimeout = 3500
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("User-Agent", userAgent)
                setRequestProperty("X-Goog-Api-Format-Version", "2")
            }
            val clientObj = JSONObject().apply {
                put("clientName", clientName)
                put("clientVersion", clientVersion)
                put("hl", "en")
                put("gl", "IN")
                if (clientName.startsWith("ANDROID")) {
                    put("androidSdkVersion", 34)
                    put("osName", "Android")
                    put("osVersion", "14")
                } else if (clientName == "IOS") {
                    put("deviceMake", "Apple")
                    put("deviceModel", "iPhone16,2")
                    put("osName", "iPhone")
                    put("osVersion", "18.1.0")
                }
            }
            val payload = JSONObject().apply {
                put("context", JSONObject().put("client", clientObj))
                put("videoId", videoId)
                put("contentCheckOk", true)
                put("racyCheckOk", true)
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }
            if (conn.responseCode !in 200..299) return null
            val raw = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val data = JSONObject(raw)
            val streamingData = data.optJSONObject("streamingData") ?: return null
            val adaptive = streamingData.optJSONArray("adaptiveFormats") ?: return null

            var bestUrl = ""
            var bestMime = ""
            var bestBitrate = -1
            var bestScore = Int.MAX_VALUE

            // Prefer fast-start ~48-64 kbps audio stream (loads ~2-3x faster on 1 Mbps connections with zero stutter)
            for (i in 0 until adaptive.length()) {
                val fmt = adaptive.optJSONObject(i) ?: continue
                val mime = fmt.optString("mimeType", "")
                val streamUrl = fmt.optString("url", "")
                if (!mime.startsWith("audio/") || !streamUrl.startsWith("http")) continue
                val isMp4 = mime.contains("audio/mp4")
                val bitrate = fmt.optInt("bitrate", 0)
                if (bitrate <= 0) continue

                val targetDelta = kotlin.math.abs(bitrate - 64_000)
                val inFastBand = bitrate in 38_000..78_000
                // Lower score = better: fast-band ~64kbps MP4 beats everything, then fast-band WebM, then lowest >=38kbps
                val score = (if (inFastBand) 0 else 1_000_000) +
                    (if (isMp4) 0 else 50_000) +
                    targetDelta

                if (bestUrl.isEmpty() || score < bestScore) {
                    bestUrl = streamUrl
                    bestMime = mime.substringBefore(";").trim()
                    bestBitrate = bitrate
                    bestScore = score
                }
            }

            if (bestUrl.isNotEmpty()) {
                CachedStream(
                    videoId = videoId,
                    url = bestUrl,
                    mimeType = bestMime,
                    bitrate = bestBitrate,
                    expiresAtMs = System.currentTimeMillis() + STREAM_URL_TTL_MS
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }
}
