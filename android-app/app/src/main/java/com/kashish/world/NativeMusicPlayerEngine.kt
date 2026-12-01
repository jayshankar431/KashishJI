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
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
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
        val expiresAtMs: Long,
        val sourceTag: String = ""
    )

    /**
     * Immutable atomic track identity bound directly to every ExoPlayer `MediaItem.tag`
     * and every async resolution/recovery job so title, artist, thumbnail, and actual playing
     * audio can NEVER drift out of sync under rapid Next/Previous or queue updates.
     */
    private data class ActiveTrackSnapshot(
        val playToken: Long,
        val videoId: String,
        val title: String,
        val artist: String,
        val thumbnail: String,
        val isRemoteAdmin: Boolean = false
    )

    private class InFlightResolution {
        val latch = CountDownLatch(1)
        @Volatile
        var result: CachedStream? = null
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val playExecutor = Executors.newCachedThreadPool()
    // Single low-priority background thread for preloading so prewarm never steals bandwidth/CPU from active playback
    private val preloadExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "KashishAudioPreload").apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY
        }
    }
    private val streamCache = ConcurrentHashMap<String, CachedStream>()
    private val inFlightResolutions = ConcurrentHashMap<String, InFlightResolution>()
    private val cacheKeyUserAgents = ConcurrentHashMap<String, String>()
    private val cacheKeyReferers = ConcurrentHashMap<String, String>()
    private val preloadInFlight = ConcurrentHashMap.newKeySet<String>()
    private val playTokenCounter = AtomicLong(0L)
    private val activeTrackRef = AtomicReference<ActiveTrackSnapshot?>(null)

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
    private var lastUsedSourceTag: String = ""

    @Volatile
    private var stablePlaybackStartElapsedMs: Long = 0L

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

    fun hasActivePlaybackSession(): Boolean {
        val snap = activeTrackRef.get() ?: return false
        if (snap.videoId.isBlank()) return false
        val p = exoPlayer ?: return false
        return p.isPlaying || p.playWhenReady || p.playbackState == Player.STATE_BUFFERING
    }

    fun isRemoteAdminSession(): Boolean = activeTrackRef.get()?.isRemoteAdmin == true

    /**
     * Called when MainActivity enters foreground (including reopening after Recent Apps dismissal).
     * Reconnects UI StateFlow and position ticker to the existing ExoPlayer without recreating,
     * stopping, resetting, or interrupting active playback.
     */
    fun onActivityForegrounded(context: Context) {
        val appCtx = context.applicationContext
        appContext = appCtx
        isAppInBackground = false
        mainHandler.post {
            val p = exoPlayer ?: return@post
            val snap = activeTrackRef.get() ?: (p.currentMediaItem?.localConfiguration?.tag as? ActiveTrackSnapshot)
            if (snap != null && snap.videoId.isNotBlank()) {
                if (activeTrackRef.get() == null) {
                    activeTrackRef.set(snap)
                    currentVideoId = snap.videoId
                    currentTitle = snap.title
                    currentArtist = snap.artist
                    currentThumbnail = snap.thumbnail
                }
                val pos = p.currentPosition
                if (pos >= 0L) lastKnownProgressMs = pos
                val stateLabel = when {
                    p.isPlaying -> "playing"
                    p.playbackState == Player.STATE_BUFFERING -> "buffering"
                    p.playbackState == Player.STATE_READY -> "paused"
                    else -> "idle"
                }
                emitPlaybackState(stateLabel, snap)
                if (p.isPlaying) {
                    startForegroundPositionTicker()
                }
            }
        }
    }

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
        // Fail fast on expired/rejected CDN URLs (HTTP 403/404/410) so position-preserving URL refresh kicks in immediately;
        // retry transient socket/timeout errors up to 4 times without cutting playback.
        val smartErrorPolicy = object : DefaultLoadErrorHandlingPolicy(4) {
            override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo): Long {
                val err = loadErrorInfo.exception
                if (err is HttpDataSource.InvalidResponseCodeException) {
                    if (err.responseCode == 403 || err.responseCode == 404 || err.responseCode == 410 || err.responseCode == 416) {
                        return C.TIME_UNSET
                    }
                }
                return super.getRetryDelayMsFor(loadErrorInfo)
            }
        }
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            .setLoadErrorHandlingPolicy(smartErrorPolicy)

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
            private fun verifiedActiveSnapshot(): ActiveTrackSnapshot? {
                val active = activeTrackRef.get() ?: return null
                if (active.playToken != playTokenCounter.get()) return null
                val item = player.currentMediaItem ?: return null
                val tag = item.localConfiguration?.tag as? ActiveTrackSnapshot
                if (tag != null) {
                    return if (tag.playToken == active.playToken && tag.videoId == active.videoId) tag else null
                }
                return if (item.mediaId == active.videoId) active else null
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val tag = mediaItem?.localConfiguration?.tag as? ActiveTrackSnapshot ?: return
                if (tag.playToken == playTokenCounter.get()) {
                    activeTrackRef.set(tag)
                    currentVideoId = tag.videoId
                    currentTitle = tag.title
                    currentArtist = tag.artist
                    currentThumbnail = tag.thumbnail
                    emitPlaybackState(if (player.isPlaying) "playing" else "buffering", tag)
                }
            }

            override fun onPlaybackSuppressionReasonChanged(playbackSuppressionReason: Int) {
                if (playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_TRANSIENT_AUDIO_FOCUS_LOSS) {
                    // Transient focus loss (notification chime, nav prompt): pause watchdog cleanly, never treat as stream error
                    cancelBufferingStallWatchdog()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val verified = verifiedActiveSnapshot() ?: return
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        val pos = player.currentPosition
                        if (pos > 0L) lastKnownProgressMs = pos
                        // Cancel competing background prewarms so the active track gets full network bandwidth
                        Media3CacheManager.cancelAllPrewarms()
                        emitPlaybackState("buffering", verified)
                        if (player.playWhenReady && player.playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_NONE) {
                            scheduleBufferingStallWatchdog(appCtx, verified, player.bufferedPosition)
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
                            if (stablePlaybackStartElapsedMs == 0L) {
                                stablePlaybackStartElapsedMs = android.os.SystemClock.elapsedRealtime()
                            }
                            emitPlaybackState("playing", verified)
                            updateNativeNotification(appCtx, true, verified)
                            startForegroundPositionTicker()
                        } else {
                            emitPlaybackState("paused", verified)
                            updateNativeNotification(appCtx, false, verified)
                        }
                    }
                    Player.STATE_ENDED -> {
                        cancelBufferingStallWatchdog()
                        stopForegroundPositionTicker()
                        val durMs = player.duration
                        val posMs = maxOf(player.currentPosition, lastKnownProgressMs)
                        // Guard against premature mid-stream EOF / truncated cache/HTTP response:
                        // If track claims ENDED >6s before known duration after playing >3s, recover seamlessly from exact timestamp!
                        val looksPrematureCutoff = durMs != C.TIME_UNSET &&
                            durMs > 15_000L &&
                            posMs > 3_000L &&
                            posMs < (durMs - 6_000L)
                        if (looksPrematureCutoff) {
                            val resumeSec = (posMs.toDouble() / 1000.0).coerceAtLeast(0.0)
                            Log.w(TAG, "Premature STATE_ENDED detected for ${verified.videoId} at ${resumeSec}s / ${durMs / 1000L}s — recovering")
                            if (attemptStreamRecoveryOnMain(appCtx, verified, resumeSec)) {
                                return
                            }
                        }
                        emitPlaybackState("ended", verified)
                        onTrackEndedListener?.invoke()
                    }
                    Player.STATE_IDLE -> {
                        cancelBufferingStallWatchdog()
                        stopForegroundPositionTicker()
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                val verified = verifiedActiveSnapshot() ?: return
                if (isPlaying) {
                    cancelBufferingStallWatchdog()
                    if (stablePlaybackStartElapsedMs == 0L) {
                        stablePlaybackStartElapsedMs = android.os.SystemClock.elapsedRealtime()
                    }
                    attachEqualizerToSession(player.audioSessionId)
                    emitPlaybackState("playing", verified)
                    updateNativeNotification(appCtx, true, verified)
                    startForegroundPositionTicker()
                } else if (player.playbackState == Player.STATE_READY) {
                    cancelBufferingStallWatchdog()
                    stopForegroundPositionTicker()
                    emitPlaybackState("paused", verified)
                    updateNativeNotification(appCtx, false, verified)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val verified = verifiedActiveSnapshot() ?: activeTrackRef.get()
                if (verified == null || verified.playToken != playTokenCounter.get()) return
                Log.w(TAG, "ExoPlayer error for ${verified.videoId}: ${error.errorCodeName} ${error.message}")
                cancelBufferingStallWatchdog()
                stopForegroundPositionTicker()
                val resumeSec = (maxOf(player.currentPosition, lastKnownProgressMs).toDouble() / 1000.0)
                    .coerceAtLeast(0.0)
                if (verified.videoId.isNotEmpty() && attemptStreamRecoveryOnMain(appCtx, verified, resumeSec)) {
                    return
                }
                emitPlaybackState("error", verified)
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

    /**
     * Progress-aware buffering stall watchdog:
     * Only triggers recovery if bufferedPosition failed to advance by >=1s over 15 seconds,
     * avoiding false teardown on slower cellular networks where bytes are actively trickling in.
     */
    private fun scheduleBufferingStallWatchdog(
        appCtx: Context,
        snapshot: ActiveTrackSnapshot,
        bufferedAtStartMs: Long
    ) {
        cancelBufferingStallWatchdog()
        val runnable = Runnable {
            val p = exoPlayer ?: return@Runnable
            val active = activeTrackRef.get() ?: return@Runnable
            if (snapshot.playToken != playTokenCounter.get() || active.videoId != snapshot.videoId) return@Runnable
            if (p.playbackState == Player.STATE_BUFFERING &&
                p.playWhenReady &&
                p.playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_NONE
            ) {
                val nowBuffered = p.bufferedPosition
                if (nowBuffered > bufferedAtStartMs + 1_000L) {
                    // Stream IS making forward progress; re-arm check rather than cutting it off
                    scheduleBufferingStallWatchdog(appCtx, snapshot, nowBuffered)
                    return@Runnable
                }
                val resumeSec = (maxOf(p.currentPosition, lastKnownProgressMs).toDouble() / 1000.0)
                    .coerceAtLeast(0.0)
                Log.w(TAG, "Buffering stall watchdog triggered for ${snapshot.videoId} at ${resumeSec}s")
                attemptStreamRecoveryOnMain(appCtx, snapshot, resumeSec)
            }
        }
        bufferingWatchdogRunnable = runnable
        mainHandler.postDelayed(runnable, 15_000L)
    }

    private fun cancelBufferingStallWatchdog() {
        bufferingWatchdogRunnable?.let { mainHandler.removeCallbacks(it) }
        bufferingWatchdogRunnable = null
    }

    private fun attemptStreamRecoveryOnMain(
        appCtx: Context,
        snapshot: ActiveTrackSnapshot,
        resumeSec: Double
    ): Boolean {
        val failedId = snapshot.videoId
        if (failedId.isEmpty() || snapshot.playToken != playTokenCounter.get()) return false
        if (recoveryAttemptedVideoId != failedId) {
            recoveryAttemptedVideoId = failedId
            recoveryAttemptCount = 0
        }
        if (recoveryAttemptCount >= 3) return false
        recoveryAttemptCount += 1
        val attemptIdx = recoveryAttemptCount
        val failedSourceTag = lastUsedSourceTag
        streamCache.remove(failedId)

        // Release active Media3 DataSource / cache span lock cleanly before purging corrupt spans on IO
        try {
            exoPlayer?.stop()
        } catch (_: Exception) {}

        emitPlaybackState("buffering", snapshot)
        playExecutor.execute {
            if (snapshot.playToken != playTokenCounter.get()) return@execute
            // Purge potentially truncated/corrupt cache spans OFF the Main Thread
            Media3CacheManager.cancelPrewarm(failedId)
            Media3CacheManager.removeCachedTrack(appCtx, failedId)

            if (attemptIdx == 3) {
                // Brief backoff on final recovery attempt for transient cellular handoffs
                try {
                    Thread.sleep(1_200L)
                } catch (_: InterruptedException) {
                    return@execute
                }
                if (snapshot.playToken != playTokenCounter.get()) return@execute
            }

            val refreshed = resolveAudioStreamSync(
                ctx = appCtx,
                videoId = failedId,
                titleHint = snapshot.title,
                artistHint = snapshot.artist,
                forceRefresh = true,
                avoidSourceTag = failedSourceTag,
                preferFullClientSweep = (attemptIdx >= 2)
            )
            if (snapshot.playToken != playTokenCounter.get()) return@execute
            mainHandler.post {
                if (snapshot.playToken != playTokenCounter.get()) return@post
                if (refreshed != null && refreshed.url.isNotBlank()) {
                    startPreparedMediaOnMain(
                        appCtx = appCtx,
                        snapshot = snapshot,
                        streamUrl = refreshed.url,
                        mimeType = refreshed.mimeType,
                        userAgent = refreshed.userAgent,
                        sourceTag = refreshed.sourceTag,
                        startSeconds = resumeSec
                    )
                } else {
                    emitPlaybackState("error", snapshot)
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
                val active = activeTrackRef.get() ?: return
                if (active.playToken != playTokenCounter.get()) return
                val item = p.currentMediaItem
                val itemTag = item?.localConfiguration?.tag as? ActiveTrackSnapshot
                val matchesActive = itemTag?.playToken == active.playToken || item?.mediaId == active.videoId
                if (p.isPlaying && active.videoId.isNotEmpty() && matchesActive) {
                    val pos = p.currentPosition
                    if (pos >= 0L) lastKnownProgressMs = pos
                    // Reset recovery budget after 12s of clean uninterrupted playback so later network drops can still recover
                    if (stablePlaybackStartElapsedMs > 0L &&
                        recoveryAttemptCount > 0 &&
                        (android.os.SystemClock.elapsedRealtime() - stablePlaybackStartElapsedMs) >= 12_000L
                    ) {
                        recoveryAttemptCount = 0
                    }
                    if (!isAppInBackground) {
                        emitPlaybackState("playing", active)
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

    private fun updateNativeNotification(ctx: Context, isPlaying: Boolean, snapshot: ActiveTrackSnapshot? = activeTrackRef.get()) {
        if (isMediaSessionServiceActive) return
        val title = snapshot?.title ?: currentTitle
        val artist = snapshot?.artist ?: currentArtist
        val thumb = snapshot?.thumbnail ?: currentThumbnail
        val vid = snapshot?.videoId ?: currentVideoId
        if (title.isBlank()) return
        val now = android.os.SystemClock.elapsedRealtime()
        if (lastNotifIsPlaying == isPlaying && lastNotifVideoId == vid && (now - lastNotifTimeMs) < 350L) {
            return
        }
        lastNotifIsPlaying = isPlaying
        lastNotifVideoId = vid
        lastNotifTimeMs = now
        val p = exoPlayer
        val posSec = ((p?.currentPosition ?: 0L) / 1000L).coerceAtLeast(0L)
        val durMs = p?.duration ?: C.TIME_UNSET
        val durSec = if (durMs > 0L && durMs != C.TIME_UNSET) durMs / 1000L else 0L
        CallAndOverlayHelper.updateMusicNotification(
            context = ctx,
            title = title,
            artist = artist,
            thumbnailUrl = thumb,
            isPlaying = isPlaying,
            positionSec = posSec,
            durationSec = durSec
        )
    }

    private fun emitPlaybackState(state: String, snapshot: ActiveTrackSnapshot? = activeTrackRef.get()) {
        val active = snapshot ?: return
        if (active.playToken != playTokenCounter.get()) return
        val p = exoPlayer
        val item = p?.currentMediaItem
        val itemTag = item?.localConfiguration?.tag as? ActiveTrackSnapshot
        val itemMatches = itemTag?.playToken == active.playToken || (itemTag == null && item?.mediaId == active.videoId)

        val posSec = if (itemMatches) {
            ((p?.currentPosition ?: lastKnownProgressMs).toDouble() / 1000.0).coerceAtLeast(0.0)
        } else {
            (lastKnownProgressMs.toDouble() / 1000.0).coerceAtLeast(0.0)
        }
        val durMs = if (itemMatches) (p?.duration ?: C.TIME_UNSET) else C.TIME_UNSET
        val durSec = if (durMs > 0L && durMs != C.TIME_UNSET) durMs.toDouble() / 1000.0 else 0.0
        val bufSec = if (itemMatches) {
            ((p?.bufferedPosition ?: 0L).toDouble() / 1000.0).coerceAtLeast(0.0)
        } else {
            0.0
        }
        _playbackStateFlow.value = NativePlaybackState(
            videoId = active.videoId,
            title = active.title,
            artist = active.artist,
            thumbnail = active.thumbnail,
            isPlaying = itemMatches && p?.isPlaying == true,
            isBuffering = state == "buffering" || (itemMatches && p?.playbackState == Player.STATE_BUFFERING),
            currentPosSec = posSec,
            durationSec = durSec,
            bufferedPosSec = bufSec
        )
    }

    private fun startPreparedMediaOnMain(
        appCtx: Context,
        snapshot: ActiveTrackSnapshot,
        streamUrl: String,
        mimeType: String,
        userAgent: String,
        sourceTag: String,
        startSeconds: Double
    ) {
        if (snapshot.playToken != playTokenCounter.get()) return
        try {
            lastUsedSourceTag = sourceTag
            stablePlaybackStartElapsedMs = 0L
            val cleanId = snapshot.videoId
            val cacheKey = Media3CacheManager.cacheKeyFor(cleanId, streamUrl, appCtx)
            cacheKeyUserAgents[cacheKey] = userAgent.ifBlank { DEFAULT_STREAM_UA }
            if (streamUrl.contains("web.saavncdn.com", ignoreCase = true)) {
                cacheKeyReferers[cacheKey] = "https://www.jiosaavn.com/"
            } else {
                cacheKeyReferers.remove(cacheKey)
            }

            val player = ensurePlayerOnMain(appCtx)
            val metadataBuilder = MediaMetadata.Builder()
                .setTitle(snapshot.title.ifBlank { "Melodies for Kashish" })
                .setArtist(snapshot.artist.ifBlank { "Music Artist" })
            if (snapshot.thumbnail.startsWith("http://", ignoreCase = true) ||
                snapshot.thumbnail.startsWith("https://", ignoreCase = true)
            ) {
                try {
                    metadataBuilder.setArtworkUri(Uri.parse(snapshot.thumbnail))
                } catch (_: Exception) {}
            }
            val mediaItemBuilder = MediaItem.Builder()
                .setUri(streamUrl)
                .setMediaId(cleanId)
                .setTag(snapshot)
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
            emitPlaybackState("error", snapshot)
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

    /**
     * Extracts the real signed expiration timestamp from YouTube `googlevideo.com` URLs (`expire=`)
     * with a 120-second safety margin so expired URLs are never reused or allowed to 403 mid-song.
     */
    private fun computeStreamExpiryMs(streamUrl: String): Long {
        val now = System.currentTimeMillis()
        val defaultExpiry = now + STREAM_URL_TTL_MS
        return try {
            val expSec = Uri.parse(streamUrl).getQueryParameter("expire")?.toLongOrNull()
            if (expSec != null && expSec > 1_600_000_000L) {
                val safeExpiry = (expSec * 1000L) - 120_000L
                safeExpiry.coerceAtMost(defaultExpiry).coerceAtLeast(now + 60_000L)
            } else {
                defaultExpiry
            }
        } catch (_: Exception) {
            defaultExpiry
        }
    }

    fun playTrack(
        context: Context,
        videoId: String,
        title: String,
        artist: String,
        thumbnail: String,
        startSeconds: Double = 0.0,
        isRemoteAdmin: Boolean = false
    ) {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return

        val appCtx = context.applicationContext
        appContext = appCtx
        KashishMediaSessionService.ensureStarted(appCtx)
        // Cancel any competing background prewarm for this track immediately so SimpleCache has zero span lock contention
        Media3CacheManager.cancelPrewarm(cleanId)

        val token = playTokenCounter.incrementAndGet()
        val resolvedTitle = title.ifBlank { "Melodies for Kashish" }
        val resolvedArtist = artist.ifBlank { "Music Artist" }
        val resolvedThumb = thumbnail.trim()
        val snapshot = ActiveTrackSnapshot(
            playToken = token,
            videoId = cleanId,
            title = resolvedTitle,
            artist = resolvedArtist,
            thumbnail = resolvedThumb,
            isRemoteAdmin = isRemoteAdmin
        )
        activeTrackRef.set(snapshot)

        currentVideoId = cleanId
        recoveryAttemptedVideoId = ""
        recoveryAttemptCount = 0
        stablePlaybackStartElapsedMs = 0L
        lastKnownProgressMs = (startSeconds * 1000.0).toLong().coerceAtLeast(0L)
        currentTitle = resolvedTitle
        currentArtist = resolvedArtist
        currentThumbnail = resolvedThumb

        // Emit immediate deterministic transition state atomically from snapshot
        _playbackStateFlow.value = NativePlaybackState(
            videoId = snapshot.videoId,
            title = snapshot.title,
            artist = snapshot.artist,
            thumbnail = snapshot.thumbnail,
            isPlaying = false,
            isBuffering = true,
            currentPosSec = startSeconds.coerceAtLeast(0.0),
            durationSec = 0.0,
            bufferedPosSec = 0.0
        )

        if (lastLoggedPlayVideoId != cleanId) {
            lastLoggedPlayVideoId = cleanId
            NativeCloudActions.logActivityAsync(
                appCtx,
                "Playing song: ${snapshot.title} — ${snapshot.artist} 🎵",
                "music"
            )
        }

        // 1. Zero-hop fast path: valid non-expired cached stream URL
        val cached = streamCache[cleanId]
        if (cached != null && System.currentTimeMillis() < cached.expiresAtMs && cached.url.isNotBlank()) {
            mainHandler.post {
                startPreparedMediaOnMain(
                    appCtx = appCtx,
                    snapshot = snapshot,
                    streamUrl = cached.url,
                    mimeType = cached.mimeType,
                    userAgent = cached.userAgent,
                    sourceTag = cached.sourceTag,
                    startSeconds = startSeconds
                )
            }
            return
        }

        mainHandler.post {
            if (snapshot.playToken != playTokenCounter.get()) return@post
            val player = ensurePlayerOnMain(appCtx)
            cancelBufferingStallWatchdog()
            stopForegroundPositionTicker()
            player.playWhenReady = false
            player.stop()
            emitPlaybackState("buffering", snapshot)
        }

        playExecutor.execute {
            if (snapshot.playToken != playTokenCounter.get()) return@execute
            Media3CacheManager.coordinateStorageEviction(appCtx)
            val resolved = resolveAudioStreamSync(
                ctx = appCtx,
                videoId = cleanId,
                titleHint = snapshot.title,
                artistHint = snapshot.artist,
                forceRefresh = false
            )
            if (snapshot.playToken != playTokenCounter.get()) return@execute

            if (resolved != null && resolved.url.isNotBlank()) {
                mainHandler.post {
                    startPreparedMediaOnMain(
                        appCtx = appCtx,
                        snapshot = snapshot,
                        streamUrl = resolved.url,
                        mimeType = resolved.mimeType,
                        userAgent = resolved.userAgent,
                        sourceTag = resolved.sourceTag,
                        startSeconds = startSeconds
                    )
                }
                return@execute
            }

            // 2. Offline cache-first fallback: play directly from SimpleCache even with 0 network!
            if (Media3CacheManager.isTrackCached(appCtx, cleanId)) {
                val offlineKey = Media3CacheManager.cacheKeyFor(cleanId)
                val offlineUri = "https://kashish-offline.local/cache/$offlineKey"
                mainHandler.post {
                    startPreparedMediaOnMain(
                        appCtx = appCtx,
                        snapshot = snapshot,
                        streamUrl = offlineUri,
                        mimeType = MimeTypes.AUDIO_MP4,
                        userAgent = DEFAULT_STREAM_UA,
                        sourceTag = "offline_cache",
                        startSeconds = startSeconds
                    )
                }
                return@execute
            }

            mainHandler.post {
                if (snapshot.playToken == playTokenCounter.get()) {
                    emitPlaybackState("error", snapshot)
                    Toast.makeText(appCtx, "Could not load song stream — check internet connection", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun preloadTrack(videoId: String, titleHint: String = "", artistHint: String = "") {
        val cleanId = videoId.trim()
        if (cleanId.length != 11) return
        if (cleanId == currentVideoId) return

        val cached = streamCache[cleanId]
        val hasValidUrl = cached != null && System.currentTimeMillis() < cached.expiresAtMs
        if (!preloadInFlight.add(cleanId)) return

        try {
            preloadExecutor.execute {
                try {
                    // Defer prewarm slightly if active track is currently buffering so active audio gets full bandwidth
                    if (_playbackStateFlow.value.isBuffering) {
                        try { Thread.sleep(1_400L) } catch (_: InterruptedException) { return@execute }
                    }
                    if (cleanId == currentVideoId) return@execute
                    val stream = if (hasValidUrl) {
                        cached
                    } else {
                        resolveAudioStreamSync(appContext, cleanId, titleHint, artistHint, forceRefresh = false)
                    }
                    val ctx = appContext
                    if (ctx != null && stream != null && stream.url.isNotBlank() && cleanId != currentVideoId) {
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
                val snap = activeTrackRef.get()
                if (p == null || p.playbackState == Player.STATE_IDLE || p.mediaItemCount == 0) {
                    val ctx = appContext
                    val vid = snap?.videoId ?: currentVideoId
                    if (ctx != null && vid.isNotEmpty()) {
                        val resumePos = _playbackStateFlow.value.currentPosSec.coerceAtLeast(0.0)
                        playTrack(
                            context = ctx,
                            videoId = vid,
                            title = snap?.title ?: currentTitle,
                            artist = snap?.artist ?: currentArtist,
                            thumbnail = snap?.thumbnail ?: currentThumbnail,
                            startSeconds = resumePos,
                            isRemoteAdmin = snap?.isRemoteAdmin == true
                        )
                    }
                    return@post
                }
                // If user paused for a long time and the signed stream URL expired, refresh seamlessly at current position
                val vid = snap?.videoId ?: currentVideoId
                val cached = streamCache[vid]
                if (vid.length == 11 && cached != null && System.currentTimeMillis() >= cached.expiresAtMs) {
                    val ctx = appContext
                    if (ctx != null && snap != null) {
                        val resumePos = (maxOf(p.currentPosition, lastKnownProgressMs).toDouble() / 1000.0).coerceAtLeast(0.0)
                        streamCache.remove(vid)
                        playTrack(ctx, snap.videoId, snap.title, snap.artist, snap.thumbnail, resumePos, snap.isRemoteAdmin)
                        return@post
                    }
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
                cancelBufferingStallWatchdog()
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
        activeTrackRef.set(null)
        currentVideoId = ""
        currentTitle = ""
        currentArtist = ""
        currentThumbnail = ""
        recoveryAttemptedVideoId = ""
        recoveryAttemptCount = 0
        stablePlaybackStartElapsedMs = 0L
        lastNotifIsPlaying = null
        lastNotifVideoId = ""
        mainHandler.post {
            try {
                cancelBufferingStallWatchdog()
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
                // Keep ExoPlayer completely independent of Activity lifecycle whenever MediaSessionService
                // or an active playback session exists.
                if (!fromService && (isMediaSessionServiceActive || hasActivePlaybackSession())) return@post
                val p = exoPlayer ?: return@post
                if (p.isPlaying || p.playWhenReady || p.playbackState == Player.STATE_BUFFERING) return@post
                if (!fromService && activeTrackRef.get()?.videoId?.isNotEmpty() == true && p.playbackState == Player.STATE_READY) {
                    return@post
                }
                cancelBufferingStallWatchdog()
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
        avoidSourceTag: String = "",
        preferFullClientSweep: Boolean = false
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
                expiresAtMs = System.currentTimeMillis() + STREAM_URL_TTL_MS,
                sourceTag = "direct_http"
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
                    expiresAtMs = System.currentTimeMillis() + STREAM_URL_TTL_MS,
                    sourceTag = "firestore_chunked"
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
            // Single-flight deduplication: if preloadTrack/playTrack is already resolving this exact videoId,
            // wait on its latch instead of launching duplicate parallel HTTP requests!
            val existingFlight = inFlightResolutions[clean]
            if (existingFlight != null) {
                try {
                    existingFlight.latch.await(5_000L, TimeUnit.MILLISECONDS)
                } catch (_: InterruptedException) {}
                val sharedResult = existingFlight.result ?: streamCache[clean]
                if (sharedResult != null && System.currentTimeMillis() < sharedResult.expiresAtMs) {
                    return sharedResult
                }
            }
        }

        val myFlight = InFlightResolution()
        val registeredFlight = if (!forceRefresh) inFlightResolutions.putIfAbsent(clean, myFlight) == null else false
        try {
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

            // CRITICAL: Never fall back to global `currentTitle`/`currentArtist` here — that causes
            // background preloads of track B to resolve track A's audio and cache it under track B's videoId!
            val effectiveTitle = titleHint.trim()
            val effectiveArtist = artistHint.trim()

            val fastVisitorData = if (forceRefresh || cachedVisitorData.isBlank() || System.currentTimeMillis() >= cachedVisitorDataExpiresAtMs) {
                if (forceRefresh) {
                    cachedVisitorData = ""
                    cachedVisitorDataExpiresAtMs = 0L
                    fetchYouTubeVisitorData()
                } else {
                    playExecutor.execute {
                        try { fetchYouTubeVisitorData() } catch (_: Exception) {}
                    }
                    cachedVisitorData
                }
            } else {
                cachedVisitorData
            }

            // Order InnerTube clients with lastWinningClientIndex first, moving avoidSourceTag to the back
            val orderedIndices = allClients.indices.sortedBy { idx ->
                val clientTag = "yt_${allClients[idx].first}"
                when {
                    clientTag == avoidSourceTag -> 100 + idx
                    idx == lastWinningClientIndex -> 0
                    else -> 10 + idx
                }
            }

            val primaryIndices = if (preferFullClientSweep) orderedIndices else orderedIndices.take(2)
            val fallbackIndices = if (preferFullClientSweep) emptyList() else orderedIndices.drop(2)
            val allowSaavn = avoidSourceTag != "saavn" && effectiveTitle.isNotBlank()

            fun raceTier(indices: List<Int>, includeSaavn: Boolean): CachedStream? {
                val saavnResult = AtomicReference<CachedStream?>(null)
                val innerTubeWinner = AtomicReference<CachedStream?>(null)
                val workerCount = indices.size + (if (includeSaavn) 1 else 0)
                if (workerCount == 0) return null
                val totalWorkers = AtomicInteger(workerCount)
                val saavnDoneLatch = CountDownLatch(if (includeSaavn) 1 else 0)
                val anyWinnerLatch = CountDownLatch(1)

                if (includeSaavn) {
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
                }

                for (idx in indices) {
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
                    anyWinnerLatch.await(4_200L, TimeUnit.MILLISECONDS)
                } catch (_: InterruptedException) {}

                var chosen = saavnResult.get()
                if (!fastResultValid(chosen) && fastResultValid(innerTubeWinner.get())) {
                    if (includeSaavn) {
                        try {
                            saavnDoneLatch.await(320L, TimeUnit.MILLISECONDS)
                        } catch (_: InterruptedException) {}
                    }
                    chosen = saavnResult.get() ?: innerTubeWinner.get()
                }
                return if (fastResultValid(chosen)) chosen else null
            }

            // Tier 1: Low-contention fast race (top 2 InnerTube clients + high-confidence verified JioSaavn)
            var chosen = raceTier(primaryIndices, includeSaavn = allowSaavn)
            // Tier 2: Only hit remaining InnerTube clients if Tier 1 produced no valid stream
            if (!fastResultValid(chosen) && fallbackIndices.isNotEmpty()) {
                chosen = raceTier(fallbackIndices, includeSaavn = false)
            }
            if (fastResultValid(chosen)) {
                streamCache[clean] = chosen!!
                myFlight.result = chosen
                return chosen
            }
            return null
        } finally {
            if (registeredFlight) {
                myFlight.latch.countDown()
                inFlightResolutions.remove(clean, myFlight)
            }
        }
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
            // Verify InnerTube response videoDetails matches requested videoId (prevents wrong-audio response)
            val returnedVideoId = data.optJSONObject("videoDetails")?.optString("videoId", "").orEmpty().trim()
            if (returnedVideoId.isNotEmpty() && returnedVideoId != videoId) {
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
                    expiresAtMs = computeStreamExpiryMs(bestUrl),
                    sourceTag = "yt_$clientName"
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

                // Pick ONLY a verified high-confidence song match so JioSaavn NEVER substitutes a different song's audio!
                var bestEnc = ""
                var bestIs320 = false
                var bestMatchScore = Int.MIN_VALUE
                val variantTags = listOf("lofi", "lo-fi", "remix", "slowed", "reverb", "instrumental", "cover", "mashup", "unplugged", "karaoke", "ringtone")
                val cleanTitleLower = cleanedTitle.lowercase(java.util.Locale.US)

                for (i in 0 until results.length()) {
                    val song = results.optJSONObject(i) ?: continue
                    val moreInfo = song.optJSONObject("more_info") ?: continue
                    val encUrl = moreInfo.optString("encrypted_media_url", "").trim()
                    if (encUrl.isBlank()) continue

                    val candTitleRaw = unescapeHtmlEntities(song.optString("title", ""))
                    val candTitle = candTitleRaw.lowercase(java.util.Locale.US)
                    val candSubtitle = unescapeHtmlEntities(song.optString("subtitle", "")).lowercase(java.util.Locale.US)
                    val candTitleTokens = cleanSongSearchTitle(candTitleRaw).lowercase(java.util.Locale.US)
                        .split(Regex("[^a-z0-9]+"))
                        .filter { it.length >= 2 }
                        .toSet()

                    if (titleTokens.isEmpty()) continue

                    val matchedTitleTokens = titleTokens.count { tok ->
                        candTitleTokens.contains(tok) || candTitle.contains(tok)
                    }
                    val titleOverlap = matchedTitleTokens.toFloat() / titleTokens.size.toFloat()
                    // Strict gate: reject any candidate that doesn't strongly match the requested song title
                    if (matchedTitleTokens == 0 || titleOverlap < 0.72f) continue

                    val matchedArtistTokens = artistTokens.count { tok ->
                        candSubtitle.contains(tok) || candTitle.contains(tok)
                    }
                    // For short/generic titles (1-2 words), require artist match when artist metadata is known
                    if (titleTokens.size <= 2 && artistTokens.isNotEmpty() && matchedArtistTokens == 0) {
                        continue
                    }

                    // Reject variant mismatches (e.g. returning Remix/Slowed/Cover/Instrumental for an original track)
                    var variantMismatch = false
                    for (tag in variantTags) {
                        val candHas = candTitle.contains(tag)
                        val reqHas = cleanTitleLower.contains(tag)
                        if (candHas != reqHas) {
                            variantMismatch = true
                            break
                        }
                    }
                    if (variantMismatch) continue

                    // Penalize candidates with many extra unrelated words in the title (e.g. medley/mashup compilations)
                    val extraTitleTokens = (candTitleTokens - titleTokens).size
                    if (extraTitleTokens > titleTokens.size + 3) continue

                    var score = (matchedTitleTokens * 30) + (matchedArtistTokens * 18) + (results.length() - i) * 4
                    if (candTitleTokens == titleTokens) score += 40
                    score -= extraTitleTokens * 6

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
                        expiresAtMs = System.currentTimeMillis() + STREAM_URL_TTL_MS,
                        sourceTag = "saavn"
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
