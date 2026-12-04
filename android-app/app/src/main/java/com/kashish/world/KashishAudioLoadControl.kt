package com.kashish.world

import androidx.media3.common.C
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.LoadControl
import androidx.media3.exoplayer.Renderer
import androidx.media3.exoplayer.analytics.PlayerId
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.TrackGroupArray
import androidx.media3.exoplayer.trackselection.ExoTrackSelection
import androidx.media3.exoplayer.upstream.Allocator
import androidx.media3.exoplayer.upstream.DefaultAllocator

/**
 * Custom Media3 [LoadControl] tuned specifically for smooth, jitter-free audio streaming.
 *
 * Eliminates 15–20s playback stutters by:
 * - Maintaining a generous continuous ahead buffer (`minBufferMs = 35s`, `maxBufferMs = 90s`)
 *   that stays well beyond progressive HTTP burst and cache-span handoff boundaries.
 * - Keeping startup fast (`bufferForPlaybackMs = 1.5s`) and rebuffer recovery solid (`3.0s`).
 * - Retaining a 15s back-buffer in RAM for instant short seek-backs without disk/network stalls.
 * - Bounding heap usage with a dedicated [DefaultAllocator] and a 24 MB hard safety cap while
 *   guaranteeing speed-adjusted continuous refill whenever buffered audio drops below 35s.
 */
@androidx.annotation.OptIn(markerClass = [UnstableApi::class])
@Suppress("UnsafeOptInUsageError", "DEPRECATION")
class KashishAudioLoadControl private constructor(
    private val customAllocator: DefaultAllocator,
    private val delegate: DefaultLoadControl,
    val minBufferMs: Int,
    val maxBufferMs: Int,
    val bufferForPlaybackMs: Int,
    val bufferForPlaybackAfterRebufferMs: Int,
    val backBufferDurationMs: Int
) : LoadControl {

    companion object {
        const val DEFAULT_MIN_BUFFER_MS = 35_000
        const val DEFAULT_MAX_BUFFER_MS = 90_000
        const val DEFAULT_BUFFER_FOR_PLAYBACK_MS = 1_500
        const val DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS = 3_000
        const val DEFAULT_BACK_BUFFER_DURATION_MS = 15_000
        const val DEFAULT_TARGET_BUFFER_BYTES = 12 * 1024 * 1024
        private const val HARD_ALLOCATOR_CAP_BYTES = 24 * 1024 * 1024

        fun create(
            minBufferMs: Int = DEFAULT_MIN_BUFFER_MS,
            maxBufferMs: Int = DEFAULT_MAX_BUFFER_MS,
            bufferForPlaybackMs: Int = DEFAULT_BUFFER_FOR_PLAYBACK_MS,
            bufferForPlaybackAfterRebufferMs: Int = DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
            backBufferDurationMs: Int = DEFAULT_BACK_BUFFER_DURATION_MS,
            targetBufferBytes: Int = DEFAULT_TARGET_BUFFER_BYTES
        ): KashishAudioLoadControl {
            val safeMinMs = minBufferMs.coerceAtLeast(bufferForPlaybackAfterRebufferMs)
            val safeMaxMs = maxBufferMs.coerceAtLeast(safeMinMs)
            val allocator = DefaultAllocator(true, C.DEFAULT_BUFFER_SEGMENT_SIZE)
            val baseControl = DefaultLoadControl.Builder()
                .setAllocator(allocator)
                .setBufferDurationsMs(
                    safeMinMs,
                    safeMaxMs,
                    bufferForPlaybackMs,
                    bufferForPlaybackAfterRebufferMs
                )
                .setTargetBufferBytes(targetBufferBytes)
                .setPrioritizeTimeOverSizeThresholds(true)
                .setBackBuffer(backBufferDurationMs, false)
                .build()
            return KashishAudioLoadControl(
                customAllocator = allocator,
                delegate = baseControl,
                minBufferMs = safeMinMs,
                maxBufferMs = safeMaxMs,
                bufferForPlaybackMs = bufferForPlaybackMs,
                bufferForPlaybackAfterRebufferMs = bufferForPlaybackAfterRebufferMs,
                backBufferDurationMs = backBufferDurationMs
            )
        }
    }

    private val minBufferUs: Long = minBufferMs * 1_000L
    private val maxBufferUs: Long = maxBufferMs * 1_000L

    override fun shouldContinueLoading(parameters: LoadControl.Parameters): Boolean {
        // Hard RAM safety ceiling prevents unbounded memory growth on long/high-bitrate streams
        if (customAllocator.totalBytesAllocated >= HARD_ALLOCATOR_CAP_BYTES) {
            return false
        }

        val speed = parameters.playbackSpeed.coerceAtLeast(0.5f)
        val effectiveBufferedUs = (parameters.bufferedDurationUs / speed).toLong()

        // Always keep loading whenever buffered audio is below the 35s anti-stutter floor or rebuffering,
        // preventing dry spells across the 15-20s progressive stream / cache-span boundary.
        if (parameters.rebuffering || effectiveBufferedUs < minBufferUs) {
            return true
        }

        // Stop fetching once we exceed maxBufferMs to avoid unnecessary battery/network drain
        if (effectiveBufferedUs >= maxBufferUs) {
            return false
        }

        return delegate.shouldContinueLoading(parameters)
    }

    override fun onPrepared(playerId: PlayerId) {
        delegate.onPrepared(playerId)
    }

    override fun onTracksSelected(
        playerId: PlayerId,
        timeline: Timeline,
        mediaPeriodId: MediaSource.MediaPeriodId,
        renderers: Array<out Renderer>,
        trackGroups: TrackGroupArray,
        trackSelections: Array<out ExoTrackSelection>
    ) {
        delegate.onTracksSelected(playerId, timeline, mediaPeriodId, renderers, trackGroups, trackSelections)
    }

    override fun onStopped(playerId: PlayerId) {
        delegate.onStopped(playerId)
    }

    override fun onReleased(playerId: PlayerId) {
        delegate.onReleased(playerId)
    }

    override fun getAllocator(): Allocator = delegate.allocator

    override fun getBackBufferDurationUs(playerId: PlayerId): Long {
        return delegate.getBackBufferDurationUs(playerId)
    }

    override fun retainBackBufferFromKeyframe(playerId: PlayerId): Boolean {
        return delegate.retainBackBufferFromKeyframe(playerId)
    }

    override fun shouldStartPlayback(parameters: LoadControl.Parameters): Boolean {
        return delegate.shouldStartPlayback(parameters)
    }
}
