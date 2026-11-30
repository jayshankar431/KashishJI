package com.kashish.world

import android.content.Context
import android.media.MediaDataSource
import android.net.Uri
import android.os.StatFs
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSink
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File
import java.io.IOException

/**
 * Centralized Media3 Disk Cache Coordinator:
 * - Owns the single process-wide `SimpleCache` backed by `LeastRecentlyUsedCacheEvictor`
 *   and `StandaloneDatabaseProvider` (preventing concurrent SimpleCache lock crashes).
 * - Dynamically adjusts cache ceiling and evicts least-recently-used tracks via `StatFs`
 *   based on real-time internal storage availability.
 * - Provides `CacheDataSource.Factory` for zero-stutter cache-first ExoPlayer playback
 *   and a custom `android.media.MediaDataSource` for persistent offline reading of cached tracks.
 */
@androidx.annotation.OptIn(markerClass = [UnstableApi::class])
@Suppress("UnsafeOptInUsageError")
object Media3CacheManager {
    private const val TAG = "Media3CacheManager"
    private const val CACHE_DIR_NAME = "kashish_audio_cache"
    private const val HARD_MAX_CACHE_BYTES = 300L * 1024L * 1024L // 300 MB upper bound
    private const val PRELOAD_WARM_BYTES = 320L * 1024L // ~320KB initial chunk (~40s at 64kbps)
    private const val MIN_OFFLINE_PLAYABLE_BYTES = 64L * 1024L

    @Volatile
    private var simpleCache: SimpleCache? = null

    fun cacheKeyFor(videoId: String): String = "yt_audio_${videoId.trim()}"

    @Synchronized
    fun getOrCreateCache(context: Context): SimpleCache? {
        simpleCache?.let { return it }
        return try {
            val appCtx = context.applicationContext
            val cacheDir = File(appCtx.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
            val evictor = LeastRecentlyUsedCacheEvictor(HARD_MAX_CACHE_BYTES)
            val dbProvider = StandaloneDatabaseProvider(appCtx)
            SimpleCache(cacheDir, evictor, dbProvider).also {
                simpleCache = it
                coordinateStorageEviction(appCtx)
            }
        } catch (e: Exception) {
            Log.w(TAG, "SimpleCache init note: ${e.message}")
            null
        }
    }

    /**
     * Evaluates available internal storage via `StatFs` and trims oldest cached tracks
     * whenever disk usage exceeds the storage-proportional target ceiling.
     */
    @Synchronized
    fun coordinateStorageEviction(context: Context) {
        val cache = simpleCache ?: return
        try {
            val cacheDir = File(context.applicationContext.cacheDir, CACHE_DIR_NAME)
            val stat = StatFs(cacheDir.absolutePath)
            val freeBytes = stat.availableBytes
            val targetCeilingBytes = when {
                freeBytes >= 2L * 1024L * 1024L * 1024L -> 200L * 1024L * 1024L // >= 2 GB free -> 200 MB
                freeBytes >= 800L * 1024L * 1024L -> 120L * 1024L * 1024L       // >= 800 MB free -> 120 MB
                freeBytes >= 300L * 1024L * 1024L -> 60L * 1024L * 1024L        // >= 300 MB free -> 60 MB
                else -> 25L * 1024L * 1024L                                     // Low storage -> 25 MB
            }
            if (cache.cacheSpace <= targetCeilingBytes) return

            // Sort cached resources by oldest touch timestamp (LRU order) and evict until below ceiling
            val keysByOldest = cache.keys.mapNotNull { key ->
                val spans = try { cache.getCachedSpans(key) } catch (_: Exception) { null }
                val oldestTouch = spans?.minOfOrNull { it.lastTouchTimestamp } ?: Long.MAX_VALUE
                key to oldestTouch
            }.sortedBy { it.second }

            for ((key, _) in keysByOldest) {
                if (cache.cacheSpace <= targetCeilingBytes) break
                try {
                    cache.removeResource(key)
                } catch (_: Exception) {}
            }
        } catch (e: Exception) {
            Log.w(TAG, "Storage eviction note: ${e.message}")
        }
    }

    /**
     * Builds a persistent `CacheDataSource.Factory` backed by the singleton `SimpleCache`
     * with cache-first reads and resilient error fallback (`FLAG_IGNORE_CACHE_ON_ERROR`).
     */
    fun buildCacheDataSourceFactory(
        context: Context,
        upstreamFactory: DataSource.Factory
    ): DataSource.Factory {
        val cache = getOrCreateCache(context) ?: return upstreamFactory
        val writeSinkFactory = CacheDataSink.Factory()
            .setCache(cache)
            .setFragmentSize(2L * 1024L * 1024L)
        return CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setCacheWriteDataSinkFactory(writeSinkFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    /**
     * Returns true when a track has enough cached bytes on disk to begin zero-stutter offline playback.
     */
    fun isTrackCached(context: Context, videoId: String): Boolean {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return false
        val cache = getOrCreateCache(context) ?: return false
        val key = cacheKeyFor(cleanId)
        return try {
            val cached = cache.getCachedBytes(key, 0L, MIN_OFFLINE_PLAYABLE_BYTES)
            cached >= MIN_OFFLINE_PLAYABLE_BYTES
        } catch (_: Exception) {
            false
        }
    }

    fun removeCachedTrack(context: Context, videoId: String) {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return
        val cache = getOrCreateCache(context) ?: return
        try {
            cache.removeResource(cacheKeyFor(cleanId))
        } catch (_: Exception) {}
    }

    fun getCachedBytes(context: Context, videoId: String): Long {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return 0L
        val cache = getOrCreateCache(context) ?: return 0L
        return try {
            cache.getCachedBytes(cacheKeyFor(cleanId), 0L, 64L * 1024L * 1024L)
        } catch (_: Exception) {
            0L
        }
    }

    /**
     * Pre-warms the opening bytes of a queued track into `SimpleCache` on a background thread
     * so tapping Next starts audio immediately with zero rebuffering.
     */
    fun prewarmTrack(
        context: Context,
        videoId: String,
        streamUrl: String,
        userAgent: String
    ) {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty() || streamUrl.isBlank()) return
        val cache = getOrCreateCache(context) ?: return
        val key = cacheKeyFor(cleanId)
        try {
            if (cache.getCachedBytes(key, 0L, PRELOAD_WARM_BYTES) >= PRELOAD_WARM_BYTES / 2) {
                return
            }
            coordinateStorageEviction(context)
            val httpFactory = DefaultHttpDataSource.Factory()
                .setUserAgent(userAgent)
                .setConnectTimeoutMs(4_000)
                .setReadTimeoutMs(5_000)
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
                .setKey(key)
                .build()
            val writer = CacheWriter(cacheDataSource, dataSpec, ByteArray(16 * 1024), null)
            writer.cache()
        } catch (_: Exception) {
            // Opportunistic pre-warming; normal playback still works seamlessly.
        }
    }

    /**
     * Creates a read-only `android.media.MediaDataSource` backed directly by Media3's `SimpleCache`
     * + `CacheDataSource` so cached tracks can be read directly offline with zero network calls.
     */
    fun createOfflineMediaDataSource(context: Context, videoId: String): MediaDataSource? {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return null
        val cache = getOrCreateCache(context) ?: return null
        val key = cacheKeyFor(cleanId)
        val totalSize = try {
            val contentLen = cache.getContentMetadata(key).get("exo_len", C.LENGTH_UNSET.toLong())
            if (contentLen > 0L) contentLen else cache.getCachedBytes(key, 0L, 64L * 1024L * 1024L)
        } catch (_: Exception) {
            0L
        }
        if (totalSize < MIN_OFFLINE_PLAYABLE_BYTES) return null

        val readOnlyFactory = CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(null)
            .setCacheWriteDataSinkFactory(null)
            .setFlags(CacheDataSource.FLAG_BLOCK_ON_CACHE)

        return SimpleCacheMediaDataSource(
            cacheDataSourceFactory = readOnlyFactory,
            cacheKey = key,
            totalLengthBytes = totalSize
        )
    }

    fun getCacheSizeMb(context: Context): Double {
        val activeSpace = simpleCache?.cacheSpace
        if (activeSpace != null && activeSpace >= 0L) {
            return activeSpace.toDouble() / (1024.0 * 1024.0)
        }
        val dir = File(context.applicationContext.cacheDir, CACHE_DIR_NAME)
        if (!dir.exists()) return 0.0
        var total = 0L
        dir.walkTopDown().forEach { if (it.isFile) total += it.length() }
        return total.toDouble() / (1024.0 * 1024.0)
    }

    @Synchronized
    fun evictAll(context: Context) {
        val cache = simpleCache
        if (cache != null) {
            try {
                val keys = cache.keys.toList()
                for (key in keys) {
                    try {
                        cache.removeResource(key)
                    } catch (_: Exception) {}
                }
            } catch (_: Exception) {}
        } else {
            try {
                File(context.applicationContext.cacheDir, CACHE_DIR_NAME).deleteRecursively()
            } catch (_: Exception) {}
        }
    }

    /**
     * `android.media.MediaDataSource` implementation reading random-access byte ranges directly
     * from Media3's `CacheDataSource` in read-only offline mode.
     */
    private class SimpleCacheMediaDataSource(
        private val cacheDataSourceFactory: CacheDataSource.Factory,
        private val cacheKey: String,
        private val totalLengthBytes: Long
    ) : MediaDataSource() {
        private var dataSource: CacheDataSource? = null
        private var currentOffset: Long = -1L

        @Synchronized
        @Throws(IOException::class)
        override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
            if (size == 0) return 0
            if (position >= totalLengthBytes) return -1
            val remaining = (totalLengthBytes - position).coerceAtMost(size.toLong()).toInt()
            if (remaining <= 0) return -1

            if (dataSource == null || currentOffset != position) {
                closeInternal()
                val ds = cacheDataSourceFactory.createDataSource()
                val spec = DataSpec.Builder()
                    .setUri(Uri.parse("kashish-cache://$cacheKey"))
                    .setKey(cacheKey)
                    .setPosition(position)
                    .setLength(C.LENGTH_UNSET.toLong())
                    .build()
                ds.open(spec)
                dataSource = ds
                currentOffset = position
            }

            val bytesRead = dataSource?.read(buffer, offset, remaining) ?: C.RESULT_END_OF_INPUT
            if (bytesRead == C.RESULT_END_OF_INPUT || bytesRead < 0) return -1
            currentOffset += bytesRead
            return bytesRead
        }

        override fun getSize(): Long = totalLengthBytes

        @Synchronized
        override fun close() {
            closeInternal()
        }

        private fun closeInternal() {
            try {
                dataSource?.close()
            } catch (_: Exception) {}
            dataSource = null
            currentOffset = -1L
        }
    }
}
