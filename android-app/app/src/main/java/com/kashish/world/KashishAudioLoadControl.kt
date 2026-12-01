package com.kashish.world

import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.upstream.DefaultAllocator

/**
 * Tuned Media3 [DefaultLoadControl] factory for smooth, jitter-free audio streaming.
 *
 * Eliminates 15–20s playback stutters by:
 * - Maintaining a generous continuous ahead buffer (`minBufferMs = 35s`, `maxBufferMs = 90s`)
 *   that stays well beyond progressive HTTP burst and cache-span handoff boundaries.
 * - Keeping startup fast (`bufferForPlaybackMs = 1.5s`) and rebuffer recovery solid (`3.0s`).
 * - Retaining a 15s back-buffer in RAM for instant short seek-backs without disk/network stalls.
 * - Bounding heap usage with a dedicated [DefaultAllocator] and a 12 MB target buffer budget
 *   while prioritizing time thresholds so audio stays smoothly buffered.
 *
 * Note: Returns [DefaultLoadControl] directly (never via Kotlin `LoadControl by delegate`),
 * because Kotlin class delegation does not forward Java 8 `default` interface methods in
 * Media3 1.4.1 `LoadControl` (such as `getBackBufferDurationUs(PlayerId)` and `onPrepared(PlayerId)`),
 * which otherwise throws `IllegalStateException` immediately when `ExoPlayer.Builder.build()` runs.
 */
@androidx.annotation.OptIn(markerClass = [UnstableApi::class])
@Suppress("UnsafeOptInUsageError")
object KashishAudioLoadControl {
    const val DEFAULT_MIN_BUFFER_MS = 35_000
    const val DEFAULT_MAX_BUFFER_MS = 90_000
    const val DEFAULT_BUFFER_FOR_PLAYBACK_MS = 1_500
    const val DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS = 3_000
    const val DEFAULT_BACK_BUFFER_DURATION_MS = 15_000
    const val DEFAULT_TARGET_BUFFER_BYTES = 12 * 1024 * 1024

    fun create(
        minBufferMs: Int = DEFAULT_MIN_BUFFER_MS,
        maxBufferMs: Int = DEFAULT_MAX_BUFFER_MS,
        bufferForPlaybackMs: Int = DEFAULT_BUFFER_FOR_PLAYBACK_MS,
        bufferForPlaybackAfterRebufferMs: Int = DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
        backBufferDurationMs: Int = DEFAULT_BACK_BUFFER_DURATION_MS,
        targetBufferBytes: Int = DEFAULT_TARGET_BUFFER_BYTES
    ): DefaultLoadControl {
        val safePlaybackMs = bufferForPlaybackMs.coerceAtLeast(0)
        val safeRebufferMs = bufferForPlaybackAfterRebufferMs.coerceAtLeast(0)
        val safeMinMs = minBufferMs.coerceAtLeast(maxOf(safePlaybackMs, safeRebufferMs))
        val safeMaxMs = maxBufferMs.coerceAtLeast(safeMinMs)
        val safeBackBufferMs = backBufferDurationMs.coerceAtLeast(0)
        val allocator = DefaultAllocator(true, C.DEFAULT_BUFFER_SEGMENT_SIZE)

        return DefaultLoadControl.Builder()
            .setAllocator(allocator)
            .setBufferDurationsMs(
                safeMinMs,
                safeMaxMs,
                safePlaybackMs,
                safeRebufferMs
            )
            .setTargetBufferBytes(targetBufferBytes)
            .setPrioritizeTimeOverSizeThresholds(true)
            .setBackBuffer(safeBackBufferMs, false)
            .build()
    }
}
