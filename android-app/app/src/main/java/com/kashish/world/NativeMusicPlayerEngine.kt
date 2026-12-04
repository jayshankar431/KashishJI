package com.kashish.world

import android.content.Context
import android.content.Intent
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.Immutable
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Pure Native Media3 ExoPlayer Audio Engine:
 * - Zero WebView bridge dependency; drives playback directly via Media3 `ExoPlayer` + `KashishMediaSessionService`
 * - Delegates all disk caching, LRU eviction, `StatFs` storage coordination, and offline reading to `Media3CacheManager`
 * - Dynamic per-stream `User-Agent` matching via `ResolvingDataSource` (prevents HTTP 403 CDN mismatches)
 * - 4-tier bulletproof stream resolver: InnerTube multi-client race -> Piped public mirrors -> Invidious mirrors -> offline SimpleCache fallback
 * - Real per-session hardware Equalizer + BassBoost + LoudnessEnhancer attached to `exoPlayer.audioSessionId`
 */
@Immutable
data class NativePlaybackState(
    val videoId: String = "",
    val title: String = "",
    val artist: String = "",
    val thumbnail: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPosSec: Double = 0.0,
    val durationSec: Double = 0.0,
    val bufferedPosSec: Double = 0.0
)

@androidx.annotation.OptIn(markerClass = [UnstableApi::class])
@Suppress("UnsafeOptInUsageError")
object NativeMusicPlayerEngine {
    private val _playbackStateFlow = MutableStateFlow(NativePlaybackState())
    val playbackStateFlow: StateFlow<NativePlaybackState> = _playbackStateFlow.asStateFlow()

    private const val TAG = "NativeMusicEngine"
    private const val STREAM_URL_TTL_MS = 30L * 60L * 1000L // 30 minutes
    private const val DEFAULT_STREAM_UA =
        "com.google.android.apps.youtube.vr.oculus/1.61.48 (Linux; U; Android 14; en_US; Quest 3; Build/UP1A.231005.007.A1; Cronet/132.0.6808.3)"
    private const val BROWSER_UA =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

    private data class CachedStream(
        val videoId: String,
        val url: String,
        val mimeType: String,
        val bitrate: Int,
        val userAgent: String,
        val expiresAtMs: Long
    )

    private val mainHandler = Handler(Looper.getMainLooper())
    private val playExecutor = Executors.newCachedThreadPool()
    private val preloadExecutor = Executors.newFixedThreadPool(4)
    private val streamCache = ConcurrentHashMap<String, CachedStream>()
    private val cacheKeyUserAgents = ConcurrentHashMap<String, String>()
    private val cacheKeyReferers = ConcurrentHashMap<String, String>()
    private val preloadInFlight = ConcurrentHashMap.newKeySet<String>()
    private val playTokenCounter = AtomicLong(0L)

    @Volatile
    private var cachedVisitorData: String = ""

    @Volatile
    private var cachedVisitorDataExpiresAtMs: Long = 0L

    @Volatile
    private var lastWinningClientIndex: Int = 0

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var exoPlayer: ExoPlayer? = null

    @Volatile
    private var sessionEqualizer: Equalizer? = null

    @Volatile
    private var sessionBassBoost: BassBoost? = null

    @Volatile
    private var sessionLoudness: LoudnessEnhancer? = null

    @Volatile
    private var attachedAudioSessionId: Int = C.AUDIO_SESSION_ID_UNSET

    @Volatile
    private var appliedEqSignature: String = ""

    @Volatile
    private var lastLoggedPlayVideoId: String = ""

    @Volatile
    private var currentVideoId: String = ""

    @Volatile
    private var recoveryAttemptedVideoId: String = ""

    @Volatile
    private var recoveryAttemptCount: Int = 0

    @Volatile
    private var lastKnownProgressMs: Long = 0L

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
    private var bufferingWatchdogRunnable: Runnable? = null

    fun getCurrentPositionSec(): Double =
        (lastKnownProgressMs.toDouble() / 1000.0).coerceAtLeast(0.0)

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

    private fun ensurePlayerOnMain(ctx: Context): ExoPlayer {
        appContext = ctx.applicationContext
        exoPlayer?.let { return it }

        val appCtx = ctx.applicationContext
        val baseHttpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(DEFAULT_STREAM_UA)
            .setConnectTimeoutMs(10_000)
            .setReadTimeoutMs(15_000)
            .setAllowCrossProtocolRedirects(true)

        // Inject exact per-stream User-Agent (and optional Referer) so CDNs never reject with HTTP 403
        val headerAwareHttpFactory = ResolvingDataSource.Factory(baseHttpFactory) { dataSpec: DataSpec ->
            val key = dataSpec.key ?: ""
            val matchedUa = cacheKeyUserAgents[key]
            val matchedReferer = cacheKeyReferers[key]
            if (!matchedUa.isNullOrBlank() || !matchedReferer.isNullOrBlank()) {
                val mergedHeaders = HashMap<String, String>(dataSpec.httpRequestHeaders)
                if (!matchedUa.isNullOrBlank()) {
                    mergedHeaders["User-Agent"] = matchedUa
                }
                if (!matchedReferer.isNullOrBlank()) {
                    mergedHeaders["Referer"] = matchedReferer
                }
                dataSpec.buildUpon().setHttpRequestHeaders(mergedHeaders).build()
            } else {
                dataSpec
            }
        }

        // Wrap HTTP factory in DefaultDataSource.Factory so local file:// (firestore-chunked://) & HTTP(S) both work seamlessly
        val upstreamFactory = DefaultDataSource.Factory(appCtx, headerAwareHttpFactory)
        val dataSourceFactory = Media3CacheManager.buildCacheDataSourceFactory(appCtx, upstreamFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            .setLoadErrorHandlingPolicy(DefaultLoadErrorHandlingPolicy(6))

        // Custom Media3 LoadControl tuned to eliminate 15–20s progressive-stream stutters:
        // - 35s minBufferMs / 90s maxBufferMs keeps ahead buffer well past cache-span & CDN burst boundaries
        // - 1.5s initial playback / 3.0s post-rebuffer thresholds + 15s back-buffer & 12MB target RAM budget
        val loadControl = KashishAudioLoadControl.create(
            minBufferMs = KashishAudioLoadControl.DEFAULT_MIN_BUFFER_MS,
            maxBufferMs = KashishAudioLoadControl.DEFAULT_MAX_BUFFER_MS,
            bufferForPlaybackMs = KashishAudioLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
            bufferForPlaybackAfterRebufferMs = KashishAudioLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
            backBufferDurationMs = KashishAudioLoadControl.DEFAULT_BACK_BUFFER_DURATION_MS,
            targetBufferBytes = KashishAudioLoadControl.DEFAULT_TARGET_BUFFER_BYTES
        )

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val player = ExoPlayer.Builder(appCtx)
            .setLooper(Looper.getMainLooper())
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        player.repeatMode = Player.REPEAT_MODE_OFF
        player.volume = currentVolume
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        val pos = player.currentPosition
                        if (pos > 0L) lastKnownProgressMs = pos
                        emitPlaybackState("buffering")
                        if (player.playWhenReady) {
                            scheduleBufferingStallWatchdog(appCtx)
                        } else {
                            cancelBufferingStallWatchdog()
                        }
                    }
                    Player.STATE_READY -> {
                        cancelBufferingStallWatchdog()
                        val pos = player.currentPosition
                        if (pos >= 0L) lastKnownProgressMs = pos
                        attachEqualizerToSession(player.audioSessionId)
                        if (player.isPlaying) {
                            emitPlaybackState("playing")
                            updateNativeNotification(appCtx, true)
                            startForegroundPositionTicker()
                        } else {
                            emitPlaybackState("paused")
                            updateNativeNotification(appCtx, false)
                        }
                    }
                    Player.STATE_ENDED -> {
                        cancelBufferingStallWatchdog()
                        stopForegroundPositionTicker()
                        emitPlaybackState("ended")
                        onTrackEndedListener?.invoke()
                    }
                    Player.STATE_IDLE -> {
                        cancelBufferingStallWatchdog()
                        stopForegroundPositionTicker()
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    cancelBufferingStallWatchdog()
                    attachEqualizerToSession(player.audioSessionId)
                    emitPlaybackState("playing")
                    updateNativeNotification(appCtx, true)
                    startForegroundPositionTicker()
                } else if (player.playbackState == Player.STATE_READY) {
                    cancelBufferingStallWatchdog()
                    stopForegroundPositionTicker()
                    emitPlaybackState("paused")
                    updateNativeNotification(appCtx, false)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.w(TAG, "ExoPlayer error for $currentVideoId: ${error.errorCodeName} ${error.message}")
                cancelBufferingStallWatchdog()
                stopForegroundPositionTicker()
                val failedId = currentVideoId
                val resumeSec = (maxOf(player.currentPosition, lastKnownProgressMs).toDouble() / 1000.0)
                    .coerceAtLeast(0.0)
                if (failedId.isNotEmpty() && attemptStreamRecoveryOnMain(appCtx, failedId, resumeSec)) {
                    return
                }
                emitPlaybackState("error")
                Toast.makeText(appCtx, "Audio stream unavailable — check internet connection", Toast.LENGTH_SHORT).show()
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

    private fun scheduleBufferingStallWatchdog(appCtx: Context) {
        cancelBufferingStallWatchdog()
        val stalledVideoId = currentVideoId
        val stalledToken = playTokenCounter.get()
        val runnable = Runnable {
            val p = exoPlayer ?: return@Runnable
            if (stalledToken != playTokenCounter.get() || stalledVideoId != currentVideoId) return@Runnable
            if (p.playbackState == Player.STATE_BUFFERING && p.playWhenReady && stalledVideoId.isNotEmpty()) {
                val resumeSec = (maxOf(p.currentPosition, lastKnownProgressMs).toDouble() / 1000.0)
                    .coerceAtLeast(0.0)
                Log.w(TAG, "Buffering stall watchdog triggered for $stalledVideoId at ${resumeSec}s")
                attemptStreamRecoveryOnMain(appCtx, stalledVideoId, resumeSec)
            }
        }
        bufferingWatchdogRunnable = runnable
        mainHandler.postDelayed(runnable, 11_000L)
    }

    private fun cancelBufferingStallWatchdog() {
        bufferingWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        bufferingWatchdogRunnable = null
    }

    private fun attemptStreamRecoveryOnMain(appCtx: Context, failedId: String, resumeSec: Double): Boolean {
        if (failedId.isEmpty()) return false
        if (recoveryAttemptedVideoId != failedId) {
            recoveryAttemptedVideoId = failedId
            recoveryAttemptCount = 0
        }
        if (recoveryAttemptCount >= 2) return false
        recoveryAttemptCount += 1
        val attemptIdx = recoveryAttemptCount
        val titleSnapshot = currentTitle
        val artistSnapshot = currentArtist
        streamCache.remove(failedId)
        Media3CacheManager.removeCachedTrack(appCtx, failedId)
        val token = playTokenCounter.get()
        emitPlaybackState("buffering")
        playExecutor.execute {
            val refreshed = resolveAudioStreamSync(
                ctx = appCtx,
                videoId = failedId,
                titleHint = titleSnapshot,
                artistHint = artistSnapshot,
                forceRefresh = true,
                skipPrimaryClient = (attemptIdx == 1)
            )
            if (token != playTokenCounter.get()) return@execute
            mainHandler.post {
                if (token != playTokenCounter.get()) return@post
                if (refreshed != null && refreshed.url.isNotBlank()) {
                    startPreparedMediaOnMain(
                        appCtx = appCtx,
                        cleanId = failedId,
                        streamUrl = refreshed.url,
                        mimeType = refreshed.mimeType,
                        userAgent = refreshed.userAgent,
                        startSeconds = resumeSec,
                        token = token
                    )
                } else {
                    emitPlaybackState("error")
                    Toast.makeText(appCtx, "Unable to play this song right now. Try another track.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        return true
    }

    private fun startForegroundPositionTicker() {
        stopForegroundPositionTicker()
        val runnable = object : Runnable {
            override fun run() {
                val p = exoPlayer ?: return
                if (p.isPlaying && currentVideoId.isNotEmpty()) {
                    val pos = p.currentPosition
                    if (pos >= 0L) lastKnownProgressMs = pos
                    if (!isAppInBackground) {
                        emitPlaybackState("playing")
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

    private fun emitPlaybackState(state: String) {
        val p = exoPlayer
        val posSec = ((p?.currentPosition ?: 0L).toDouble() / 1000.0).coerceAtLeast(0.0)
        val durMs = p?.duration ?: C.TIME_UNSET
        val durSec = if (durMs > 0L && durMs != C.TIME_UNSET) durMs.toDouble() / 1000.0 else 0.0
        val bufSec = ((p?.bufferedPosition ?: 0L).toDouble() / 1000.0).coerceAtLeast(0.0)
        _playbackStateFlow.value = NativePlaybackState(
            videoId = currentVideoId,
            title = currentTitle,
            artist = currentArtist,
            thumbnail = currentThumbnail,
            isPlaying = p?.isPlaying == true,
            isBuffering = state == "buffering" || p?.playbackState == Player.STATE_BUFFERING,
            currentPosSec = posSec,
            durationSec = durSec,
            bufferedPosSec = bufSec
        )
    }

    private fun startPreparedMediaOnMain(
        appCtx: Context,
        cleanId: String,
        streamUrl: String,
        mimeType: String,
        userAgent: String,
        startSeconds: Double,
        token: Long
    ) {
        if (token != playTokenCounter.get()) return
        try {
            val cacheKey = Media3CacheManager.cacheKeyFor(cleanId, streamUrl, appCtx)
            cacheKeyUserAgents[cacheKey] = userAgent.ifBlank { DEFAULT_STREAM_UA }
            if (streamUrl.contains("web.saavncdn.com", ignoreCase = true)) {
                cacheKeyReferers[cacheKey] = "https://www.jiosaavn.com/"
            } else {
                cacheKeyReferers.remove(cacheKey)
            }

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
            val mediaItemBuilder = MediaItem.Builder()
                .setUri(streamUrl)
                .setMediaId(cleanId)
                .setCustomCacheKey(cacheKey)
                .setMediaMetadata(metadataBuilder.build())
            // Only hint MIME type for manifest streams; let ExoPlayer's DefaultExtractorsFactory
            // auto-sniff progressive audio containers (MP4/M4A/AAC, WebM/Opus, MP3, Ogg) accurately.
            if (streamUrl.contains(".m3u8", ignoreCase = true)) {
                mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
            } else if (streamUrl.contains(".mpd", ignoreCase = true)) {
                mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
            }
            val mediaItem = mediaItemBuilder.build()

            val startMs = (startSeconds * 1000.0).toLong().coerceAtLeast(0L)
            if (startMs > 500L) {
                player.setMediaItem(mediaItem, startMs)
            } else {
                player.setMediaItem(mediaItem)
            }
            player.prepare()
            player.volume = currentVolume
            player.playWhenReady = true
            attachEqualizerToSession(player.audioSessionId)
        } catch (e: Exception) {
            Log.w(TAG, "ExoPlayer start failed: ${e.message}")
            emitPlaybackState("error")
        }
    }

    private fun normalizeAudioMimeType(rawMime: String, streamUrl: String): String {
        val m = rawMime.substringBefore(";").trim().lowercase(java.util.Locale.US)
        return when {
            m == "audio/mp4" || m == "audio/m4a" || m == "audio/aac" -> MimeTypes.AUDIO_MP4
            m == "audio/webm" || m == "audio/opus" -> MimeTypes.AUDIO_WEBM
            m == "audio/mpeg" || m == "audio/mp3" -> MimeTypes.AUDIO_MPEG
            m == "audio/ogg" -> MimeTypes.AUDIO_OGG
            streamUrl.contains(".mp3", ignoreCase = true) -> MimeTypes.AUDIO_MPEG
            streamUrl.contains("mime=audio%2Fwebm", ignoreCase = true) ||
                streamUrl.contains("mime=audio/webm", ignoreCase = true) -> MimeTypes.AUDIO_WEBM
            streamUrl.contains(".m4a", ignoreCase = true) ||
                streamUrl.contains(".mp4", ignoreCase = true) ||
                streamUrl.contains("mime=audio%2Fmp4", ignoreCase = true) ||
                streamUrl.contains("mime=audio/mp4", ignoreCase = true) -> MimeTypes.AUDIO_MP4
            else -> MimeTypes.AUDIO_MP4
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
        recoveryAttemptCount = 0
        lastKnownProgressMs = (startSeconds * 1000.0).toLong().coerceAtLeast(0L)
        currentTitle = title.ifBlank { "Melodies for Kashish" }
        currentArtist = artist.ifBlank { "Music Artist" }
        currentThumbnail = thumbnail.trim()

        // Emit immediate deterministic transition state so UI & rapid Next/Previous taps stay synchronized
        _playbackStateFlow.value = NativePlaybackState(
            videoId = cleanId,
            title = currentTitle,
            artist = currentArtist,
            thumbnail = currentThumbnail,
            isPlaying = false,
            isBuffering = true,
            currentPosSec = startSeconds.coerceAtLeast(0.0),
            durationSec = 0.0,
            bufferedPosSec = 0.0
        )

        val titleHint = currentTitle
        val artistHint = currentArtist
        if (lastLoggedPlayVideoId != cleanId) {
            lastLoggedPlayVideoId = cleanId
            NativeCloudActions.logActivityAsync(
                appCtx,
                "Playing song: $titleHint — $artistHint 🎵",
                "music"
            )
        }

        // 1. Zero-hop fast path: valid cached stream URL
        val cached = streamCache[cleanId]
        if (cached != null && System.currentTimeMillis() < cached.expiresAtMs && cached.url.isNotBlank()) {
            mainHandler.post {
                startPreparedMediaOnMain(appCtx, cleanId, cached.url, cached.mimeType, cached.userAgent, startSeconds, token)
            }
            return
        }

        mainHandler.post {
            if (token != playTokenCounter.get()) return@post
            val player = ensurePlayerOnMain(appCtx)
            cancelBufferingStallWatchdog()
            stopForegroundPositionTicker()
            player.playWhenReady = false
            player.stop()
            emitPlaybackState("buffering")
        }

        playExecutor.execute {
            if (token != playTokenCounter.get()) return@execute
            Media3CacheManager.coordinateStorageEviction(appCtx)
            val resolved = resolveAudioStreamSync(appCtx, cleanId, titleHint, artistHint, forceRefresh = false)
            if (token != playTokenCounter.get()) return@execute

            if (resolved != null && resolved.url.isNotBlank()) {
                mainHandler.post {
                    startPreparedMediaOnMain(appCtx, cleanId, resolved.url, resolved.mimeType, resolved.userAgent, startSeconds, token)
                }
                return@execute
            }

            // 2. Offline cache-first fallback: play directly from SimpleCache even with 0 network!
            if (Media3CacheManager.isTrackCached(appCtx, cleanId)) {
                val offlineKey = Media3CacheManager.cacheKeyFor(cleanId)
                val offlineUri = "https://kashish-offline.local/cache/$offlineKey"
                mainHandler.post {
                    startPreparedMediaOnMain(appCtx, cleanId, offlineUri, MimeTypes.AUDIO_MP4, DEFAULT_STREAM_UA, startSeconds, token)
                }
                return@execute
            }

            mainHandler.post {
                if (token == playTokenCounter.get()) {
                    emitPlaybackState("error")
                    Toast.makeText(appCtx, "Could not load song stream — check internet connection", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun preloadTrack(videoId: String, titleHint: String = "", artistHint: String = "") {
        val cleanId = videoId.trim()
        if (cleanId.length != 11) return

        val cached = streamCache[cleanId]
        val hasValidUrl = cached != null && System.currentTimeMillis() < cached.expiresAtMs
        if (!preloadInFlight.add(cleanId)) return

        try {
            preloadExecutor.execute {
                try {
                    val stream = if (hasValidUrl) {
                        cached
                    } else {
                        resolveAudioStreamSync(appContext, cleanId, titleHint, artistHint, forceRefresh = false)
                    }
                    val ctx = appContext
                    if (ctx != null && stream != null && stream.url.isNotBlank()) {
                        val ref = if (stream.url.contains("web.saavncdn.com", ignoreCase = true)) {
                            "https://www.jiosaavn.com/"
                        } else ""
                        Media3CacheManager.prewarmTrack(ctx, cleanId, stream.url, stream.userAgent, ref)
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
                val p = exoPlayer
                if (p == null || p.playbackState == Player.STATE_IDLE || p.mediaItemCount == 0) {
                    val ctx = appContext
                    val vid = currentVideoId
                    if (ctx != null && vid.isNotEmpty()) {
                        val resumePos = _playbackStateFlow.value.currentPosSec.coerceAtLeast(0.0)
                        playTrack(ctx, vid, currentTitle, currentArtist, currentThumbnail, resumePos)
                    }
                    return@post
                }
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

    /**
     * Stops active audio, clears player state & active track metadata so Mini-Player vanishes,
     * and tears down foreground media service & lock-screen notification (Mini-Player swipe-down).
     */
    fun stopAndClear(context: Context) {
        val appCtx = context.applicationContext
        playTokenCounter.incrementAndGet()
        currentVideoId = ""
        currentTitle = ""
        currentArtist = ""
        currentThumbnail = ""
        recoveryAttemptedVideoId = ""
        lastNotifIsPlaying = null
        lastNotifVideoId = ""
        mainHandler.post {
            try {
                stopForegroundPositionTicker()
                exoPlayer?.playWhenReady = false
                exoPlayer?.stop()
                exoPlayer?.clearMediaItems()
            } catch (_: Exception) {}
            _playbackStateFlow.value = NativePlaybackState()
            try {
                CallAndOverlayHelper.dismissMusicNotification(appCtx)
            } catch (_: Exception) {}
            try {
                appCtx.stopService(Intent(appCtx, KashishMediaSessionService::class.java))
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
                CallAndOverlayHelper.releaseGlobalEqualizer()
                attachEqualizerToSession(sessionId)
            } else {
                CallAndOverlayHelper.applyEqualizerSettings(context, eqBassDb, eqMidDb, eqTrebleDb, eqPresetName)
            }
        }
    }

    @Synchronized
    private fun attachEqualizerToSession(sessionId: Int) {
        if (sessionId == C.AUDIO_SESSION_ID_UNSET || sessionId <= 0) return

        val sig = "$sessionId:$eqBassDb:$eqMidDb:$eqTrebleDb"
        if (sig == appliedEqSignature) return

        val isFlat = eqBassDb == 0 && eqMidDb == 0 && eqTrebleDb == 0
        if (isFlat) {
            releaseSessionEffects()
            CallAndOverlayHelper.releaseGlobalEqualizer()
            appliedEqSignature = sig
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
                val boostMb = (maxOf(eqBassDb, eqMidDb, eqTrebleDb).coerceAtLeast(0) * 30).coerceIn(0, 350)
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
        appliedEqSignature = sig
    }

    @Synchronized
    private fun releaseSessionEffects() {
        appliedEqSignature = ""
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

    fun getAudioCacheSizeMb(context: Context): Double = Media3CacheManager.getCacheSizeMb(context)

    fun downloadTrackToPublicDownloads(
        context: Context,
        videoId: String,
        title: String,
        artist: String,
        onProgress: (Float) -> Unit = {},
        onComplete: (Boolean, String) -> Unit
    ) {
        val cleanId = videoId.trim()
        if (cleanId.length != 11) {
            mainHandler.post { onComplete(false, "Invalid track ID") }
            return
        }
        val appCtx = context.applicationContext
        playExecutor.execute {
            var conn: HttpURLConnection? = null
            var tempFile: File? = null
            try {
                mainHandler.post { onProgress(-1f) }
                val stream = resolveAudioStreamSync(appCtx, cleanId, title, artist, forceRefresh = false)
                if (stream == null || stream.url.isBlank()) {
                    mainHandler.post { onComplete(false, "Could not resolve audio stream") }
                    return@execute
                }
                val cleanTitle = title.ifBlank { "Melodies for Kashish" }.trim()
                val cleanArtist = artist.ifBlank { "Music Artist" }.trim()
                val safeTitle = cleanTitle.replace(Regex("[^a-zA-Z0-9 ._-]"), "_").trim().take(50)
                val safeArtist = cleanArtist.replace(Regex("[^a-zA-Z0-9 ._-]"), "_").trim().take(30)
                val ext = if (stream.mimeType.contains("mp4", true) || stream.mimeType.contains("m4a", true)) "m4a" else "webm"
                val fileName = "$safeTitle - $safeArtist.$ext"

                conn = (URL(stream.url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 12_000
                    readTimeout = 30_000
                    setRequestProperty("User-Agent", stream.userAgent)
                }
                if (conn.responseCode !in 200..299) {
                    mainHandler.post { onComplete(false, "Download failed (HTTP ${conn.responseCode})") }
                    return@execute
                }

                val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: -1L
                tempFile = File(appCtx.cacheDir, "dl_${cleanId}_${System.currentTimeMillis()}.$ext")
                conn.inputStream.use { input ->
                    tempFile.outputStream().use { out ->
                        val buf = ByteArray(16 * 1024)
                        var copied = 0L
                        var lastUiBytes = 0L
                        while (true) {
                            val read = input.read(buf)
                            if (read < 0) break
                            out.write(buf, 0, read)
                            copied += read
                            if (totalBytes > 0L && (copied - lastUiBytes >= 48 * 1024 || copied == totalBytes)) {
                                lastUiBytes = copied
                                val p = (copied.toFloat() / totalBytes.toFloat()).coerceIn(0.02f, 0.96f)
                                mainHandler.post { onProgress(p) }
                            }
                        }
                    }
                }

                if (ext == "m4a") {
                    val artworkBytes = fetchThumbnailBytesSync(cleanId)
                    embedM4aMetadataSafe(
                        file = tempFile,
                        title = cleanTitle,
                        artist = cleanArtist,
                        album = "Kashishhh",
                        artworkJpeg = artworkBytes
                    )
                }
                mainHandler.post { onProgress(0.98f) }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = android.content.ContentValues().apply {
                        put(android.provider.MediaStore.Audio.Media.DISPLAY_NAME, fileName)
                        put(android.provider.MediaStore.Audio.Media.TITLE, cleanTitle)
                        put(android.provider.MediaStore.Audio.Media.ARTIST, cleanArtist)
                        put(android.provider.MediaStore.Audio.Media.ALBUM, "Kashishhh")
                        put(android.provider.MediaStore.Audio.Media.MIME_TYPE, if (ext == "m4a") "audio/mp4" else "audio/webm")
                        put(android.provider.MediaStore.Audio.Media.IS_MUSIC, 1)
                        put(android.provider.MediaStore.Audio.Media.RELATIVE_PATH, "${android.os.Environment.DIRECTORY_MUSIC}/Kashishhh")
                        put(android.provider.MediaStore.Audio.Media.IS_PENDING, 1)
                    }
                    val resolver = appCtx.contentResolver
                    val uri = resolver.insert(android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("MediaStore insert failed")
                    resolver.openOutputStream(uri)?.use { out ->
                        tempFile.inputStream().use { input -> input.copyTo(out, 16 * 1024) }
                    }
                    values.clear()
                    values.put(android.provider.MediaStore.Audio.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                } else {
                    @Suppress("DEPRECATION")
                    val dir = File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_MUSIC), "Kashishhh").apply { mkdirs() }
                    val outFile = File(dir, fileName)
                    tempFile.inputStream().use { input ->
                        outFile.outputStream().use { out -> input.copyTo(out, 16 * 1024) }
                    }
                    android.media.MediaScannerConnection.scanFile(
                        appCtx,
                        arrayOf(outFile.absolutePath),
                        arrayOf(if (ext == "m4a") "audio/mp4" else "audio/webm"),
                        null
                    )
                }
                mainHandler.post {
                    onProgress(1f)
                    onComplete(true, "Saved to Music/Kashishhh/$fileName")
                }
            } catch (e: Exception) {
                mainHandler.post { onComplete(false, e.message ?: "Download failed") }
            } finally {
                try { tempFile?.delete() } catch (_: Exception) {}
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }
    }

    private fun fetchThumbnailBytesSync(videoId: String): ByteArray? {
        val candidates = listOf(
            "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            "https://i.ytimg.com/vi/$videoId/mqdefault.jpg"
        )
        for (thumbUrl in candidates) {
            var c: HttpURLConnection? = null
            try {
                c = (URL(thumbUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4_000
                    readTimeout = 4_000
                    setRequestProperty("User-Agent", BROWSER_UA)
                }
                if (c.responseCode in 200..299) {
                    val data = c.inputStream.use { it.readBytes() }
                    if (data.size > 512) return data
                }
            } catch (_: Exception) {
            } finally {
                try { c?.disconnect() } catch (_: Exception) {}
            }
        }
        return null
    }

    private fun embedM4aMetadataSafe(
        file: File,
        title: String,
        artist: String,
        album: String,
        artworkJpeg: ByteArray? = null
    ) {
        try {
            val bytes = file.readBytes()
            if (bytes.size < 32) return

            fun readU32(offset: Int): Long {
                return ((bytes[offset].toLong() and 0xFF) shl 24) or
                    ((bytes[offset + 1].toLong() and 0xFF) shl 16) or
                    ((bytes[offset + 2].toLong() and 0xFF) shl 8) or
                    (bytes[offset + 3].toLong() and 0xFF)
            }

            fun writeU32(arr: ByteArray, offset: Int, value: Int) {
                arr[offset] = ((value ushr 24) and 0xFF).toByte()
                arr[offset + 1] = ((value ushr 16) and 0xFF).toByte()
                arr[offset + 2] = ((value ushr 8) and 0xFF).toByte()
                arr[offset + 3] = (value and 0xFF).toByte()
            }

            fun box(type: String, payload: ByteArray): ByteArray {
                val out = ByteArray(8 + payload.size)
                writeU32(out, 0, out.size)
                val t = type.toByteArray(Charsets.ISO_8859_1)
                System.arraycopy(t, 0, out, 4, 4)
                System.arraycopy(payload, 0, out, 8, payload.size)
                return out
            }

            fun ilstTextItem(tag: String, value: String): ByteArray {
                val textBytes = value.toByteArray(Charsets.UTF_8)
                val dataPayload = ByteArray(8 + textBytes.size)
                writeU32(dataPayload, 0, 1) // UTF-8 type indicator
                writeU32(dataPayload, 4, 0) // locale
                System.arraycopy(textBytes, 0, dataPayload, 8, textBytes.size)
                val dataBox = box("data", dataPayload)
                return box(tag, dataBox)
            }

            // Locate top-level moov and mdat boxes
            var pos = 0
            var moovStart = -1
            var moovEnd = -1
            var mdatStart = -1
            while (pos + 8 <= bytes.size) {
                val size = readU32(pos).toInt()
                if (size < 8 || pos + size > bytes.size) break
                val type = String(bytes, pos + 4, 4, Charsets.ISO_8859_1)
                if (type == "moov") {
                    moovStart = pos
                    moovEnd = pos + size
                } else if (type == "mdat") {
                    mdatStart = pos
                }
                pos += size
            }
            if (moovStart < 0 || moovEnd <= moovStart + 8) return

            // Skip if moov already contains udta to avoid complex shrink/replace
            var sub = moovStart + 8
            while (sub + 8 <= moovEnd) {
                val sz = readU32(sub).toInt()
                if (sz < 8 || sub + sz > moovEnd) break
                val tp = String(bytes, sub + 4, 4, Charsets.ISO_8859_1)
                if (tp == "udta") return
                sub += sz
            }

            val hdlrPayload = ByteArray(25)
            "mdir".toByteArray(Charsets.ISO_8859_1).copyInto(hdlrPayload, 8)
            "appl".toByteArray(Charsets.ISO_8859_1).copyInto(hdlrPayload, 12)
            val hdlrBox = box("hdlr", hdlrPayload)

            val namBox = ilstTextItem("\u00A9nam", title)
            val artBox = ilstTextItem("\u00A9ART", artist)
            val albBox = ilstTextItem("\u00A9alb", album)
            val cmtBox = ilstTextItem("\u00A9cmt", "Kashishhh")
            val covrBox = if (artworkJpeg != null && artworkJpeg.isNotEmpty()) {
                val covrPayload = ByteArray(8 + artworkJpeg.size)
                writeU32(covrPayload, 0, 13) // 13 = JPEG image data type
                writeU32(covrPayload, 4, 0)
                System.arraycopy(artworkJpeg, 0, covrPayload, 8, artworkJpeg.size)
                box("covr", box("data", covrPayload))
            } else {
                ByteArray(0)
            }
            val ilstBox = box("ilst", namBox + artBox + albBox + cmtBox + covrBox)

            val metaPayload = ByteArray(4) + hdlrBox + ilstBox
            val metaBox = box("meta", metaPayload)
            val udtaBox = box("udta", metaBox)
            val delta = udtaBox.size

            val out = ByteArray(bytes.size + delta)
            System.arraycopy(bytes, 0, out, 0, moovEnd)
            System.arraycopy(udtaBox, 0, out, moovEnd, delta)
            if (moovEnd < bytes.size) {
                System.arraycopy(bytes, moovEnd, out, moovEnd + delta, bytes.size - moovEnd)
            }

            // Update moov box size
            val oldMoovSize = readU32(moovStart).toInt()
            writeU32(out, moovStart, oldMoovSize + delta)

            // If moov precedes mdat, shift all stco/co64 chunk offsets inside moov by +delta
            if (mdatStart > moovStart) {
                fun patchChunkOffsets(start: Int, end: Int) {
                    var p = start
                    while (p + 8 <= end) {
                        val sz = (((out[p].toInt() and 0xFF) shl 24) or
                            ((out[p + 1].toInt() and 0xFF) shl 16) or
                            ((out[p + 2].toInt() and 0xFF) shl 8) or
                            (out[p + 3].toInt() and 0xFF))
                        if (sz < 8 || p + sz > end) break
                        val tp = String(out, p + 4, 4, Charsets.ISO_8859_1)
                        when (tp) {
                            "trak", "mdia", "minf", "stbl" -> patchChunkOffsets(p + 8, p + sz)
                            "stco" -> if (sz >= 16) {
                                val count = (((out[p + 12].toInt() and 0xFF) shl 24) or
                                    ((out[p + 13].toInt() and 0xFF) shl 16) or
                                    ((out[p + 14].toInt() and 0xFF) shl 8) or
                                    (out[p + 15].toInt() and 0xFF))
                                for (i in 0 until count) {
                                    val offPos = p + 16 + i * 4
                                    if (offPos + 4 <= p + sz) {
                                        val cur = (((out[offPos].toInt() and 0xFF) shl 24) or
                                            ((out[offPos + 1].toInt() and 0xFF) shl 16) or
                                            ((out[offPos + 2].toInt() and 0xFF) shl 8) or
                                            (out[offPos + 3].toInt() and 0xFF))
                                        writeU32(out, offPos, cur + delta)
                                    }
                                }
                            }
                            "co64" -> if (sz >= 16) {
                                val count = (((out[p + 12].toInt() and 0xFF) shl 24) or
                                    ((out[p + 13].toInt() and 0xFF) shl 16) or
                                    ((out[p + 14].toInt() and 0xFF) shl 8) or
                                    (out[p + 15].toInt() and 0xFF))
                                for (i in 0 until count) {
                                    val offPos = p + 16 + i * 8
                                    if (offPos + 8 <= p + sz) {
                                        var cur = 0L
                                        for (b in 0..7) {
                                            cur = (cur shl 8) or (out[offPos + b].toLong() and 0xFF)
                                        }
                                        val updated = cur + delta
                                        for (b in 0..7) {
                                            out[offPos + b] = ((updated ushr ((7 - b) * 8)) and 0xFF).toByte()
                                        }
                                    }
                                }
                            }
                        }
                        p += sz
                    }
                }
                patchChunkOffsets(moovStart + 8, moovEnd)
            }

            file.writeBytes(out)
        } catch (_: Exception) {
            // Safe fallback: keep raw downloaded audio if metadata injection fails
        }
    }

    /**
     * Multi-Tier Bulletproof Audio Stream Resolver:
     * 0) Direct URL (`http(s)://`) & Firestore chunked media (`firestore-chunked://`) for Admin music
     * 1) Parallel InnerTube client race (ANDROID_VR, ANDROID, IOS, TVHTML5_SIMPLY_EMBEDDED_PLAYER, MWEB)
     * 2) Parallel public mirror race
     * 3) Secondary public mirror fallback
     * 4) Public catalog search fallback by track title + artist
     */
    private fun resolveAudioStreamSync(
        ctx: Context?,
        videoId: String,
        titleHint: String,
        artistHint: String,
        forceRefresh: Boolean,
        skipPrimaryClient: Boolean = false
    ): CachedStream? {
        val clean = videoId.trim()
        if (clean.isEmpty()) return null

        // Direct HTTP(S) audio URL (e.g. Admin Panel background music or dynamic slot music block)
        if (clean.startsWith("http://", ignoreCase = true) || clean.startsWith("https://", ignoreCase = true)) {
            return CachedStream(
                videoId = clean,
                url = clean,
                mimeType = normalizeAudioMimeType("", clean),
                bitrate = 128_000,
                userAgent = BROWSER_UA,
                expiresAtMs = System.currentTimeMillis() + STREAM_URL_TTL_MS
            )
        }

        // Firestore chunked audio (`firestore-chunked://chk_...`) uploaded via Admin Panel
        if (clean.startsWith("firestore-chunked://") && ctx != null) {
            val fileUrl = resolveFirestoreChunkedAudioFileSync(ctx, clean)
            if (fileUrl != null) {
                return CachedStream(
                    videoId = clean,
                    url = fileUrl,
                    mimeType = MimeTypes.AUDIO_MP4,
                    bitrate = 128_000,
                    userAgent = BROWSER_UA,
                    expiresAtMs = System.currentTimeMillis() + STREAM_URL_TTL_MS
                )
            }
        }

        if (clean.length != 11) {
            if (titleHint.isNotBlank()) {
                return querySaavnDirectStream(clean, titleHint, artistHint)
            }
            return null
        }

        if (!forceRefresh) {
            val cached = streamCache[clean]
            if (cached != null && System.currentTimeMillis() < cached.expiresAtMs) {
                return cached
            }
        }

        val allClients = listOf(
            Triple(
                "ANDROID_VR",
                "1.62.27",
                "com.google.android.apps.youtube.vr.oculus/1.62.27 (Linux; U; Android 14; en_US; Quest 3; Build/UP1A.231005.007.A1; Cronet/132.0.6808.3)"
            ),
            Triple(
                "ANDROID",
                "20.10.38",
                "com.google.android.youtube/20.10.38 (Linux; U; Android 14; en_US; Pixel 8; Build/UP1A.231005.007.A1) gzip"
            ),
            Triple(
                "IOS",
                "20.11.6",
                "com.google.ios.youtube/20.11.6 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)"
            ),
            Triple(
                "MWEB",
                "2.20250310.01.00",
                BROWSER_UA
            )
        )

        val effectiveTitle = titleHint.ifBlank { currentTitle }
        val effectiveArtist = artistHint.ifBlank { currentArtist }

        // If recovering from a failed primary stream (e.g. HTTP 403 on YouTube CDN), jump straight to Official JioSaavn Direct API!
        if (skipPrimaryClient) {
            val saavnRecovery = querySaavnDirectStream(clean, effectiveTitle, effectiveArtist)
            if (fastResultValid(saavnRecovery)) {
                streamCache[clean] = saavnRecovery!!
                return saavnRecovery
            }
        }

        // Tier 1: Zero-Delay First-Winner Race between Official JioSaavn Direct API and InnerTube clients,
        // giving JioSaavn a brief 450ms preference window if InnerTube wins first because progressive
        // aac.saavncdn.com MP4 streams never stall or 403 mid-track at 15-20 seconds.
        val saavnResult = AtomicReference<CachedStream?>(null)
        val innerTubeWinner = AtomicReference<CachedStream?>(null)
        val totalWorkers = AtomicInteger(allClients.size + 1)
        val saavnDoneLatch = CountDownLatch(1)
        val anyWinnerLatch = CountDownLatch(1)

        playExecutor.execute {
            try {
                val res = querySaavnDirectStream(clean, effectiveTitle, effectiveArtist)
                if (fastResultValid(res)) {
                    saavnResult.compareAndSet(null, res)
                    anyWinnerLatch.countDown()
                }
            } finally {
                saavnDoneLatch.countDown()
                if (totalWorkers.decrementAndGet() == 0) {
                    anyWinnerLatch.countDown()
                }
            }
        }

        val fastVisitorData = cachedVisitorData
        if (fastVisitorData.isBlank() || System.currentTimeMillis() >= cachedVisitorDataExpiresAtMs) {
            playExecutor.execute {
                try { fetchYouTubeVisitorData() } catch (_: Exception) {}
            }
        }

        for (idx in allClients.indices) {
            val (clientName, clientVersion, ua) = allClients[idx]
            playExecutor.execute {
                try {
                    val res = queryInnerTubePlayer(clean, clientName, clientVersion, ua, fastVisitorData)
                    if (fastResultValid(res) && innerTubeWinner.compareAndSet(null, res)) {
                        lastWinningClientIndex = idx
                        anyWinnerLatch.countDown()
                    }
                } finally {
                    if (totalWorkers.decrementAndGet() == 0) {
                        anyWinnerLatch.countDown()
                    }
                }
            }
        }

        try {
            anyWinnerLatch.await(4_500L, TimeUnit.MILLISECONDS)
        } catch (_: InterruptedException) {}

        var chosen = saavnResult.get()
        if (!fastResultValid(chosen) && fastResultValid(innerTubeWinner.get())) {
            try {
                saavnDoneLatch.await(450L, TimeUnit.MILLISECONDS)
            } catch (_: InterruptedException) {}
            chosen = saavnResult.get() ?: innerTubeWinner.get()
        }
        if (fastResultValid(chosen)) {
            streamCache[clean] = chosen!!
            return chosen
        }

        return null
    }

    private fun fastResultValid(stream: CachedStream?): Boolean =
        stream != null && stream.url.startsWith("http")

    private fun fetchYouTubeVisitorData(): String {
        val now = System.currentTimeMillis()
        if (cachedVisitorData.isNotBlank() && now < cachedVisitorDataExpiresAtMs) {
            return cachedVisitorData
        }
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://www.youtube.com/youtubei/v1/visitor_id?prettyPrint=false")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 2_000
                readTimeout = 2_500
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("User-Agent", BROWSER_UA)
            }
            val body = JSONObject().put(
                "context",
                JSONObject().put(
                    "client",
                    JSONObject().apply {
                        put("clientName", "WEB")
                        put("clientVersion", "2.20250310.01.00")
                        put("hl", "en")
                        put("gl", "IN")
                    }
                )
            )
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(body.toString())
                it.flush()
            }
            if (conn.responseCode in 200..299) {
                val raw = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                val vd = JSONObject(raw).optJSONObject("responseContext")?.optString("visitorData", "").orEmpty().trim()
                if (vd.isNotBlank()) {
                    cachedVisitorData = vd
                    cachedVisitorDataExpiresAtMs = now + 25L * 60L * 1000L
                    return vd
                }
            }
            ""
        } catch (_: Exception) {
            ""
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun queryInnerTubePlayer(
        videoId: String,
        clientName: String,
        clientVersion: String,
        userAgent: String,
        visitorData: String = ""
    ): CachedStream? {
        var conn: HttpURLConnection? = null
        return try {
            val clientHeaderId = when (clientName) {
                "MWEB" -> "2"
                "ANDROID" -> "3"
                "IOS" -> "5"
                "ANDROID_VR" -> "28"
                else -> "3"
            }
            val url = URL("https://www.youtube.com/youtubei/v1/player?prettyPrint=false")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 2_800
                readTimeout = 3_500
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("User-Agent", userAgent)
                setRequestProperty("X-Goog-Api-Format-Version", "2")
                setRequestProperty("X-YouTube-Client-Name", clientHeaderId)
                setRequestProperty("X-YouTube-Client-Version", clientVersion)
                if (visitorData.isNotBlank()) {
                    setRequestProperty("X-Goog-Visitor-Id", visitorData)
                }
                setRequestProperty("Origin", "https://www.youtube.com")
            }
            val clientObj = JSONObject().apply {
                put("clientName", clientName)
                put("clientVersion", clientVersion)
                put("hl", "en")
                put("gl", "IN")
                if (visitorData.isNotBlank()) {
                    put("visitorData", visitorData)
                }
                if (clientName.startsWith("ANDROID")) {
                    put("androidSdkVersion", 34)
                    put("osName", "Android")
                    put("osVersion", "14")
                } else if (clientName == "IOS") {
                    put("deviceMake", "Apple")
                    put("deviceModel", "iPhone16,2")
                    put("osName", "iPhone")
                    put("osVersion", "18.3.2")
                }
            }
            val contextObj = JSONObject().put("client", clientObj)
            val payload = JSONObject().apply {
                put("context", contextObj)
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
            val playability = data.optJSONObject("playabilityStatus")?.optString("status", "") ?: ""
            if (playability.isNotEmpty() && !playability.equals("OK", ignoreCase = true)) {
                return null
            }
            val streamingData = data.optJSONObject("streamingData") ?: return null

            var bestUrl = ""
            var bestMime = ""
            var bestBitrate = -1
            var bestScore = Int.MAX_VALUE

            fun inspectFormatArray(arr: JSONArray?, audioOnlyRequired: Boolean) {
                if (arr == null) return
                for (i in 0 until arr.length()) {
                    val fmt = arr.optJSONObject(i) ?: continue
                    val mime = fmt.optString("mimeType", "")
                    val streamUrl = fmt.optString("url", "")
                    if (!streamUrl.startsWith("http")) continue
                    if (streamUrl.contains(".m3u8", ignoreCase = true) || mime.contains("mpegurl", ignoreCase = true)) continue
                    if (audioOnlyRequired && !mime.startsWith("audio/")) continue
                    val isMp4 = mime.contains("mp4", ignoreCase = true)
                    val bitrate = fmt.optInt("bitrate", 64_000).coerceAtLeast(1)
                    val targetDelta = kotlin.math.abs(bitrate - 128_000)
                    val inSweetSpot = bitrate in 44_000..192_000
                    val score = (if (audioOnlyRequired) 0 else 5_000_000) +
                        (if (inSweetSpot) 0 else 1_000_000) +
                        (if (isMp4) 0 else 40_000) +
                        targetDelta
                    if (bestUrl.isEmpty() || score < bestScore) {
                        bestUrl = streamUrl
                        bestMime = mime.substringBefore(";").trim().ifBlank { "audio/mp4" }
                        bestBitrate = bitrate
                        bestScore = score
                    }
                }
            }

            inspectFormatArray(streamingData.optJSONArray("adaptiveFormats"), audioOnlyRequired = true)
            if (bestUrl.isEmpty()) {
                inspectFormatArray(streamingData.optJSONArray("formats"), audioOnlyRequired = false)
            }

            if (bestUrl.isNotEmpty()) {
                CachedStream(
                    videoId = videoId,
                    url = bestUrl,
                    mimeType = bestMime,
                    bitrate = bestBitrate,
                    userAgent = userAgent,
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

    /**
     * Fetches the real title + channel/artist name for a YouTube videoId via YouTube's public oEmbed endpoint
     * whenever titleHint is missing (e.g., direct videoId preloads or queue links).
     */
    private fun fetchYouTubeOEmbedMetadata(videoId: String): Pair<String, String>? {
        if (videoId.length != 11) return null
        var conn: HttpURLConnection? = null
        return try {
            val watchUrl = URLEncoder.encode("https://www.youtube.com/watch?v=$videoId", "UTF-8")
            val url = URL("https://www.youtube.com/oembed?url=$watchUrl&format=json")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 3_000
                readTimeout = 3_500
                setRequestProperty("User-Agent", BROWSER_UA)
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) return null
            val raw = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val json = JSONObject(raw)
            val t = json.optString("title", "").trim()
            val a = json.optString("author_name", "").trim()
            if (t.isNotBlank()) t to a else null
        } catch (_: Exception) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun unescapeHtmlEntities(input: String): String {
        return input
            .replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&#39;", "'")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .trim()
    }

    private fun cleanSongSearchTitle(rawTitle: String): String {
        return rawTitle
            .replace(Regex("\\([^)]*(official|video|audio|lyric|lyrical|full\\s*song|hd|4k|status|remix|slowed|reverb|feat\\.?|ft\\.?)[^)]*\\)", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("\\[[^\\]]*\\]"), " ")
            .replace(Regex("\\|.*$"), " ")
            .replace(Regex("\\b(official\\s+music\\s+video|official\\s+video|official\\s+audio|full\\s+video\\s+song|lyrical\\s+video|full\\s+song|music\\s+video)\\b", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("[–—•:/]+"), " ")
            .replace(Regex("\\s+-\\s+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim(' ', '-', '_', '.', ',', '!', '?')
    }

    private fun decryptSaavnEncryptedMediaUrl(encryptedUrl: String): String? {
        if (encryptedUrl.isBlank()) return null
        return try {
            val keyBytes = "38346591".toByteArray(Charsets.UTF_8)
            val cipher = Cipher.getInstance("DES/ECB/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "DES"))
            val decoded = Base64.decode(encryptedUrl.trim(), Base64.DEFAULT)
            val decrypted = String(cipher.doFinal(decoded), Charsets.UTF_8).trim()
            if (decrypted.startsWith("http://", ignoreCase = true) || decrypted.startsWith("https://", ignoreCase = true)) {
                decrypted.replace("http://", "https://")
            } else {
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "Local DES decrypt fallback note: ${e.message}")
            null
        }
    }

    private fun resolveSaavnViaGenerateAuthToken(encryptedUrl: String, bitrate: Int = 160): String? {
        var conn: HttpURLConnection? = null
        return try {
            val encParam = URLEncoder.encode(encryptedUrl.trim(), "UTF-8")
            val endpoint =
                "https://www.jiosaavn.com/api.php?__call=song.generateAuthToken&url=$encParam&bitrate=$bitrate&api_version=4&_format=json&ctx=web6dot0&_marker=0"
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 3_500
                readTimeout = 4_000
                setRequestProperty("User-Agent", BROWSER_UA)
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) return null
            val raw = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val authUrl = JSONObject(raw).optString("auth_url", "").trim()
            if (!authUrl.startsWith("http")) return null
            // Convert signed web.saavncdn.com URL to direct header-free aac.saavncdn.com URL when possible
            val cleanDirect = authUrl.substringBefore("?").replace("web.saavncdn.com", "aac.saavncdn.com")
            if (isStreamUrlReachable(cleanDirect)) cleanDirect else authUrl
        } catch (_: Exception) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun isStreamUrlReachable(streamUrl: String): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(streamUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 2_500
                readTimeout = 2_500
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", BROWSER_UA)
                setRequestProperty("Range", "bytes=0-63")
            }
            val code = conn.responseCode
            code == 200 || code == 206
        } catch (_: Exception) {
            false
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    /**
     * Official JioSaavn Direct API resolver:
     * 1) Uses title+artist (or fetches real YouTube title via oEmbed if hints are blank)
     * 2) Queries https://www.jiosaavn.com/api.php?__call=search.getResults
     * 3) Scores results by title & artist token match
     * 4) Decrypts encrypted_media_url locally via DES/ECB/PKCS5Padding (with song.generateAuthToken fallback)
     * 5) Upgrades to 160kbps aac.saavncdn.com MP4 (with automatic fallback to 96kbps)
     */
    private fun querySaavnDirectStream(videoId: String, titleHint: String, artistHint: String): CachedStream? {
        var resolvedTitle = titleHint.trim()
        var resolvedArtist = artistHint.trim()

        if (resolvedTitle.isBlank() || resolvedTitle.equals("Melodies for Kashish", ignoreCase = true)) {
            val oembed = fetchYouTubeOEmbedMetadata(videoId)
            if (oembed != null) {
                resolvedTitle = oembed.first
                if (resolvedArtist.isBlank() || resolvedArtist.equals("Music Artist", ignoreCase = true)) {
                    resolvedArtist = oembed.second
                }
            }
        }

        val cleanedTitle = cleanSongSearchTitle(resolvedTitle).ifBlank { resolvedTitle }
        val cleanArtist = resolvedArtist
            .replace("Music Artist", "", ignoreCase = true)
            .replace("Kashish Melodies", "", ignoreCase = true)
            .replace(" - Topic", "", ignoreCase = true)
            .replace("VEVO", "", ignoreCase = true)
            .replace("T-Series", "", ignoreCase = true)
            .replace("Sony Music India", "", ignoreCase = true)
            .replace("Zee Music Company", "", ignoreCase = true)
            .replace("YRF", "", ignoreCase = true)
            .trim()

        if (cleanedTitle.isBlank()) return null

        val queriesToTry = linkedSetOf<String>()
        val combined = "$cleanedTitle $cleanArtist".trim()
        if (combined.isNotBlank()) queriesToTry.add(combined)
        if (cleanedTitle.isNotBlank()) queriesToTry.add(cleanedTitle)
        if (resolvedTitle.isNotBlank() && resolvedTitle != cleanedTitle) queriesToTry.add(resolvedTitle)

        val titleTokens = cleanedTitle.lowercase(java.util.Locale.US)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 2 }
            .toSet()
        val artistTokens = cleanArtist.lowercase(java.util.Locale.US)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 2 }
            .toSet()

        for (query in queriesToTry) {
            var conn: HttpURLConnection? = null
            try {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val endpoint =
                    "https://www.jiosaavn.com/api.php?__call=search.getResults&_format=json&_marker=0&api_version=4&ctx=web6dot0&n=6&p=1&q=$encoded"
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4_000
                    readTimeout = 4_500
                    setRequestProperty("User-Agent", BROWSER_UA)
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode !in 200..299) continue
                val raw = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                val root = JSONObject(raw)
                val results = root.optJSONArray("results") ?: continue
                if (results.length() == 0) continue

                // Pick best-matching song with an encrypted_media_url
                var bestEnc = ""
                var bestIs320 = false
                var bestMatchScore = Int.MIN_VALUE

                for (i in 0 until results.length()) {
                    val song = results.optJSONObject(i) ?: continue
                    val moreInfo = song.optJSONObject("more_info") ?: continue
                    val encUrl = moreInfo.optString("encrypted_media_url", "").trim()
                    if (encUrl.isBlank()) continue

                    val candTitle = unescapeHtmlEntities(song.optString("title", "")).lowercase(java.util.Locale.US)
                    val candSubtitle = unescapeHtmlEntities(song.optString("subtitle", "")).lowercase(java.util.Locale.US)
                    var score = (results.length() - i) * 5 // slight rank bias for JioSaavn's own relevance order
                    for (tok in titleTokens) {
                        if (candTitle.contains(tok)) score += 20
                    }
                    for (tok in artistTokens) {
                        if (candSubtitle.contains(tok)) score += 12
                    }
                    if (candTitle.contains("lofi") && !cleanedTitle.contains("lofi", ignoreCase = true)) score -= 18
                    if (candTitle.contains("remix") && !cleanedTitle.contains("remix", ignoreCase = true)) score -= 18
                    if (candTitle.contains("slowed") && !cleanedTitle.contains("slowed", ignoreCase = true)) score -= 20
                    if (candTitle.contains("reverb") && !cleanedTitle.contains("reverb", ignoreCase = true)) score -= 20
                    if (candTitle.contains("instrumental") && !cleanedTitle.contains("instrumental", ignoreCase = true)) score -= 22

                    if (score > bestMatchScore) {
                        bestMatchScore = score
                        bestEnc = encUrl
                        bestIs320 = moreInfo.optString("320kbps", "false").equals("true", ignoreCase = true)
                    }
                }

                if (bestEnc.isBlank()) continue

                val decryptedBase = decryptSaavnEncryptedMediaUrl(bestEnc)
                var finalUrl = ""
                var finalBitrate = 160_000

                if (!decryptedBase.isNullOrBlank()) {
                    val url160 = decryptedBase.replace("_96.mp4", "_160.mp4")
                    val url320 = decryptedBase.replace("_96.mp4", "_320.mp4")
                    when {
                        bestIs320 && url320 != decryptedBase -> {
                            finalUrl = url320
                            finalBitrate = 320_000
                        }
                        url160 != decryptedBase -> {
                            finalUrl = url160
                            finalBitrate = 160_000
                        }
                        else -> {
                            finalUrl = decryptedBase
                            finalBitrate = 96_000
                        }
                    }
                }

                if (finalUrl.isBlank()) {
                    val authFallback = resolveSaavnViaGenerateAuthToken(bestEnc, 160)
                        ?: resolveSaavnViaGenerateAuthToken(bestEnc, 96)
                    if (!authFallback.isNullOrBlank()) {
                        finalUrl = authFallback
                        finalBitrate = 160_000
                    }
                }

                if (finalUrl.isNotBlank()) {
                    return CachedStream(
                        videoId = videoId,
                        url = finalUrl,
                        mimeType = MimeTypes.AUDIO_MP4,
                        bitrate = finalBitrate,
                        userAgent = BROWSER_UA,
                        expiresAtMs = System.currentTimeMillis() + STREAM_URL_TTL_MS
                    )
                }
            } catch (e: Exception) {
                Log.w(TAG, "JioSaavn query note ($query): ${e.message}")
            } finally {
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }
        return null
    }

    private fun resolveFirestoreChunkedAudioFileSync(context: Context, ref: String): String? {
        val chunkGroupId = ref.removePrefix("firestore-chunked://").trim()
        if (chunkGroupId.isEmpty()) return null
        var conn: HttpURLConnection? = null
        return try {
            val safeName = chunkGroupId.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val outDir = File(context.cacheDir, "chunked_audio").apply { mkdirs() }
            val cachedFile = File(outDir, "$safeName.audio")
            if (cachedFile.exists() && cachedFile.length() > 128L) {
                return Uri.fromFile(cachedFile).toString()
            }
            val token = PermissionReporter.getFreshAuthTokenSync(context)
            val endpoint = "https://firestore.googleapis.com/v1/projects/kashishji/databases/(default)/documents:runQuery"
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 6_000
                readTimeout = 10_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                if (token.isNotBlank()) {
                    setRequestProperty("Authorization", "Bearer $token")
                }
            }
            val queryJson = JSONObject().put(
                "structuredQuery",
                JSONObject().apply {
                    put("from", JSONArray().put(JSONObject().put("collectionId", "media")))
                    put(
                        "where",
                        JSONObject().put(
                            "fieldFilter",
                            JSONObject().apply {
                                put("field", JSONObject().put("fieldPath", "chunkGroupId"))
                                put("op", "EQUAL")
                                put("value", JSONObject().put("stringValue", chunkGroupId))
                            }
                        )
                    )
                }
            )
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(queryJson.toString())
                it.flush()
            }
            if (conn.responseCode !in 200..299) return null
            val raw = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val arr = JSONArray(raw)
            val parts = mutableListOf<Pair<Int, String>>()
            for (i in 0 until arr.length()) {
                val fields = arr.optJSONObject(i)?.optJSONObject("document")?.optJSONObject("fields") ?: continue
                val isChunk = fields.optJSONObject("isChunk")?.optBoolean("booleanValue", false) ?: false
                if (!isChunk) continue
                val idx = fields.optJSONObject("chunkIndex")?.optString("integerValue")?.toIntOrNull() ?: 0
                val dataStr = fields.optJSONObject("chunkData")?.optString("stringValue", "").orEmpty()
                if (dataStr.isNotEmpty()) parts.add(idx to dataStr)
            }
            if (parts.isEmpty()) return null
            val fullDataUrl = parts.sortedBy { it.first }.joinToString("") { it.second }
            val base64Part = fullDataUrl.substringAfter(",", fullDataUrl)
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            if (bytes.isEmpty()) return null
            FileOutputStream(cachedFile).use { it.write(bytes) }
            Uri.fromFile(cachedFile).toString()
        } catch (_: Exception) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }
}
