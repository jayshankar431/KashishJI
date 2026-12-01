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
import androidx.media3.datasource.FileDataSource
import androidx.media3.datasource.cache.CacheDataSink
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheKeyFactory
import androidx.media3.datasource.cache.CacheWriter
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

/**
 * Centralized Media3 Disk Cache Coordinator:
 * - Owns the single process-wide `SimpleCache` backed by `LeastRecentlyUsedCacheEvictor`
 *   and `StandaloneDatabaseProvider` (preventing concurrent SimpleCache lock crashes).
 * - Scopes cache keys per stream variant (`videoId` + normalized stream host/path hash) so a
 *   320KB–512KB prewarmed JioSaavn MP4 chunk can never collide at byte offset with an InnerTube
 *   WebM/MP4 stream (eliminating 15–20s playback stalls & decoder errors).
 * - Dynamically adjusts cache ceiling and evicts least-recently-used tracks via `StatFs`.
 * - Provides `CacheDataSource.Factory` for zero-stutter cache-first ExoPlayer playback
 *   and a custom `android.media.MediaDataSource` for persistent offline reading of cached tracks.
 */
@androidx.annotation.OptIn(markerClass = [UnstableApi::class])
@Suppress("UnsafeOptInUsageError")
object Media3CacheManager {
    private const val TAG = "Media3CacheManager"
    private const val CACHE_DIR_NAME = "kashish_audio_cache"
    private const val PREFS_KEY_MAP = "kashish_cache_variant_keys"
    private const val HARD_MAX_CACHE_BYTES = 350L * 1024L * 1024L // 350 MB persistent cache ceiling
    private const val CACHE_FRAGMENT_SIZE_BYTES = 1L * 1024L * 1024L // 1 MB aligned spans for smooth progressive reads
    private const val PRELOAD_WARM_BYTES = 1024L * 1024L // 1 MB initial chunk (~50-65s of AAC audio, well past 15-20s mark)
    private const val MIN_OFFLINE_PLAYABLE_BYTES = 64L * 1024L
    private const val EVICTION_INTERVAL_MS = 3L * 60L * 1000L

    private val VOLATILE_QUERY_PARAMS = setOf(
        "expire", "lmt", "rn", "rbuf", "ip", "sig", "s", "n", "token", "auth", "cver", "ei", "mh", "mm", "mn", "ms", "mv", "mvi", "pl"
    )

    /**
     * Persistent cache key factory for all streaming assets:
     * honors explicit `dataSpec.key` first, and otherwise strips ephemeral/signed URL query parameters
     * so refreshed URLs for the same streaming asset reuse persistent cached bytes seamlessly.
     */
    private val persistentCacheKeyFactory = CacheKeyFactory { dataSpec: DataSpec ->
        val explicitKey = dataSpec.key
        if (!explicitKey.isNullOrBlank()) {
            explicitKey
        } else {
            buildStableAssetCacheKey(dataSpec.uri)
        }
    }

    private fun buildStableAssetCacheKey(uri: Uri): String {
        val raw = uri.toString()
        return try {
            val host = uri.host.orEmpty().lowercase()
            val path = uri.encodedPath.orEmpty()
            val stableParams = uri.queryParameterNames
                .filterNot { it.lowercase() in VOLATILE_QUERY_PARAMS }
                .sorted()
                .mapNotNull { name ->
                    val value = uri.getQueryParameter(name)
                    if (value != null) "$name=$value" else null
                }
                .joinToString("&")
            val canonical = if (stableParams.isNotEmpty()) "$host$path?$stableParams" else "$host$path"
            "asset_${Integer.toHexString(canonical.hashCode())}"
        } catch (_: Exception) {
            "asset_${Integer.toHexString(raw.substringBefore("?").hashCode())}"
        }
    }

    /**
     * Resolves a persistent cache directory (`noBackupFilesDir`, falling back to `filesDir` / `cacheDir`)
     * so cached streaming assets survive app restarts and OS temporary cache sweeps.
     */
    private fun resolveCacheDir(context: Context): File {
        val appCtx = context.applicationContext
        val baseDir = try {
            appCtx.noBackupFilesDir ?: appCtx.filesDir ?: appCtx.cacheDir
        } catch (_: Exception) {
            appCtx.filesDir ?: appCtx.cacheDir
        }
        return File(baseDir, CACHE_DIR_NAME).apply { mkdirs() }
    }

    @Volatile
    private var simpleCache: SimpleCache? = null

    @Volatile
    private var lastEvictionElapsedMs: Long = 0L

    private val activeKeyByVideoId = ConcurrentHashMap<String, String>()
    private val activePrewarmWriters = ConcurrentHashMap<String, CacheWriter>()

    /**
     * Cancels any in-flight background prewarm for [videoId] so ExoPlayer acquires the
     * SimpleCache span immediately without blocking on a CacheWriter lock.
     */
    fun cancelPrewarm(videoId: String) {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return
        activePrewarmWriters.remove(cleanId)?.let { writer ->
            try {
                writer.cancel()
            } catch (_: Exception) {}
        }
    }

    /**
     * Cancels all active background prewarms (e.g. when active track is buffering and needs full bandwidth).
     */
    fun cancelAllPrewarms() {
        val keys = activePrewarmWriters.keys.toList()
        for (k in keys) {
            cancelPrewarm(k)
        }
    }

    fun cacheKeyFor(videoId: String): String {
        val cleanId = videoId.trim()
        return activeKeyByVideoId[cleanId] ?: "yt_audio_$cleanId"
    }

    /**
     * Produces a source-variant-aware cache key so streams from different CDNs or encodings
     * for the same videoId never mix partial byte ranges in `SimpleCache`.
     */
    fun cacheKeyFor(videoId: String, streamUrl: String, context: Context? = null): String {
        val cleanId = videoId.trim()
        val variantTag = streamVariantSignature(streamUrl)
        val key = if (variantTag.isNotEmpty()) {
            "yt_audio_${cleanId}_$variantTag"
        } else {
            "yt_audio_$cleanId"
        }
        activeKeyByVideoId[cleanId] = key
        context?.applicationContext
            ?.getSharedPreferences(PREFS_KEY_MAP, Context.MODE_PRIVATE)
            ?.edit()
            ?.putString(cleanId, key)
            ?.apply()
        return key
    }

    private fun streamVariantSignature(streamUrl: String): String {
        if (streamUrl.isBlank()) return ""
        return try {
            val uri = Uri.parse(streamUrl)
            val host = uri.host.orEmpty().lowercase()
            val itag = uri.getQueryParameter("itag").orEmpty()
            val mime = uri.getQueryParameter("mime").orEmpty()
            val pathLeaf = uri.lastPathSegment.orEmpty()
            val stableDescriptor = when {
                host.contains("saavncdn.com") -> "saavn:$host:${uri.encodedPath.orEmpty()}"
                host.contains("googlevideo.com") -> "yt:$itag:$mime"
                else -> "$host:$pathLeaf"
            }
            Integer.toHexString(stableDescriptor.hashCode())
        } catch (_: Exception) {
            Integer.toHexString(streamUrl.substringBefore("?").hashCode())
        }
    }

    private fun resolveBestOfflineKey(context: Context, cleanId: String): String? {
        val cache = getOrCreateCache(context) ?: return null
        val prefix = "yt_audio_${cleanId}"
        val preferred = activeKeyByVideoId[cleanId]
            ?: context.applicationContext
                .getSharedPreferences(PREFS_KEY_MAP, Context.MODE_PRIVATE)
                .getString(cleanId, null)
        if (!preferred.isNullOrBlank()) {
            val bytes = try {
                cache.getCachedBytes(preferred, 0L, MIN_OFFLINE_PLAYABLE_BYTES)
            } catch (_: Exception) {
                0L
            }
            if (bytes >= MIN_OFFLINE_PLAYABLE_BYTES) return preferred
        }
        return try {
            cache.keys
                .filter { it == prefix || it.startsWith("${prefix}_") }
                .maxByOrNull { key ->
                    try {
                        cache.getCachedBytes(key, 0L, 64L * 1024L * 1024L)
                    } catch (_: Exception) {
                        0L
                    }
                }
        } catch (_: Exception) {
            null
        }
    }

    @Synchronized
    fun getOrCreateCache(context: Context): SimpleCache? {
        simpleCache?.let { return it }
        return try {
            val appCtx = context.applicationContext
            val cacheDir = resolveCacheDir(appCtx)
            // Clean up legacy volatile cacheDir copy if present so storage isn't double-counted
            try {
                val legacyDir = File(appCtx.cacheDir, CACHE_DIR_NAME)
                if (legacyDir.exists() && legacyDir.absolutePath != cacheDir.absolutePath) {
                    legacyDir.deleteRecursively()
                }
            } catch (_: Exception) {}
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
    fun coordinateStorageEviction(context: Context, force: Boolean = false) {
        val cache = simpleCache ?: return
        val now = android.os.SystemClock.elapsedRealtime()
        if (!force && lastEvictionElapsedMs > 0L && (now - lastEvictionElapsedMs) < EVICTION_INTERVAL_MS) {
            return
        }
        lastEvictionElapsedMs = now
        try {
            val cacheDir = resolveCacheDir(context)
            val stat = StatFs(cacheDir.absolutePath)
            val freeBytes = stat.availableBytes
            val targetCeilingBytes = when {
                freeBytes >= 2L * 1024L * 1024L * 1024L -> 250L * 1024L * 1024L // >= 2 GB free -> 250 MB
                freeBytes >= 800L * 1024L * 1024L -> 150L * 1024L * 1024L       // >= 800 MB free -> 150 MB
                freeBytes >= 300L * 1024L * 1024L -> 75L * 1024L * 1024L        // >= 300 MB free -> 75 MB
                else -> 30L * 1024L * 1024L                                     // Low storage -> 30 MB
            }
            if (cache.cacheSpace <= targetCeilingBytes) return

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
     * with direct `FileDataSource` cache reads, deterministic asset cache keys, 1 MB aligned
     * write fragments, and resilient error fallback (`FLAG_IGNORE_CACHE_ON_ERROR`).
     */
    fun buildCacheDataSourceFactory(
        context: Context,
        upstreamFactory: DataSource.Factory
    ): DataSource.Factory {
        val cache = getOrCreateCache(context) ?: return upstreamFactory
        val writeSinkFactory = CacheDataSink.Factory()
            .setCache(cache)
            .setFragmentSize(CACHE_FRAGMENT_SIZE_BYTES)
        return CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setCacheReadDataSourceFactory(FileDataSource.Factory())
            .setCacheWriteDataSinkFactory(writeSinkFactory)
            .setCacheKeyFactory(persistentCacheKeyFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    /**
     * Returns true when a track has enough cached bytes on disk to begin zero-stutter offline playback.
     */
    fun isTrackCached(context: Context, videoId: String): Boolean {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return false
        val cache = getOrCreateCache(context) ?: return false
        val key = resolveBestOfflineKey(context, cleanId) ?: return false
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
        activeKeyByVideoId.remove(cleanId)
        val cache = getOrCreateCache(context) ?: return
        val prefix = "yt_audio_$cleanId"
        try {
            val matchingKeys = cache.keys.filter { it == prefix || it.startsWith("${prefix}_") }
            for (k in matchingKeys) {
                try {
                    cache.removeResource(k)
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
    }

    fun getCachedBytes(context: Context, videoId: String): Long {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return 0L
        val cache = getOrCreateCache(context) ?: return 0L
        val key = resolveBestOfflineKey(context, cleanId) ?: return 0L
        return try {
            cache.getCachedBytes(key, 0L, 64L * 1024L * 1024L)
        } catch (_: Exception) {
            0L
        }
    }

    /**
     * Pre-warms the opening bytes of a queued track into `SimpleCache` on a background thread
     * so tapping Next starts audio immediately with zero rebuffering and consistent headers.
     */
    fun prewarmTrack(
        context: Context,
        videoId: String,
        streamUrl: String,
        userAgent: String,
        referer: String = ""
    ) {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty() || streamUrl.isBlank()) return
        val cache = getOrCreateCache(context) ?: return
        val key = cacheKeyFor(cleanId, streamUrl, context)
        try {
            if (cache.getCachedBytes(key, 0L, PRELOAD_WARM_BYTES) >= PRELOAD_WARM_BYTES / 2) {
                return
            }
            coordinateStorageEviction(context)
            val headers = HashMap<String, String>()
            if (referer.isNotBlank()) {
                headers["Referer"] = referer
            } else if (streamUrl.contains("web.saavncdn.com", ignoreCase = true)) {
                headers["Referer"] = "https://www.jiosaavn.com/"
            }
            val httpFactory = DefaultHttpDataSource.Factory()
                .setUserAgent(userAgent)
                .setConnectTimeoutMs(6_000)
                .setReadTimeoutMs(8_000)
                .setAllowCrossProtocolRedirects(true)
                .apply {
                    if (headers.isNotEmpty()) {
                        setDefaultRequestProperties(headers)
                    }
                }
            val writeSinkFactory = CacheDataSink.Factory()
                .setCache(cache)
                .setFragmentSize(CACHE_FRAGMENT_SIZE_BYTES)
            val cacheDataSource = CacheDataSource.Factory()
                .setCache(cache)
                .setUpstreamDataSourceFactory(httpFactory)
                .setCacheReadDataSourceFactory(FileDataSource.Factory())
                .setCacheWriteDataSinkFactory(writeSinkFactory)
                .setCacheKeyFactory(persistentCacheKeyFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
                .createDataSource()
            val dataSpec = DataSpec.Builder()
                .setUri(streamUrl)
                .setPosition(0L)
                .setLength(PRELOAD_WARM_BYTES)
                .setKey(key)
                .apply {
                    if (headers.isNotEmpty()) {
                        setHttpRequestHeaders(headers)
                    }
                }
                .build()
            val writer = CacheWriter(cacheDataSource, dataSpec, ByteArray(16 * 1024), null)
            activePrewarmWriters[cleanId] = writer
            try {
                writer.cache()
            } finally {
                activePrewarmWriters.remove(cleanId, writer)
            }
        } catch (_: Exception) {
            // If prewarm aborted or was cancelled cleanly, only remove truly tiny broken fragments
            try {
                if (cache.getCachedBytes(key, 0L, MIN_OFFLINE_PLAYABLE_BYTES) < MIN_OFFLINE_PLAYABLE_BYTES) {
                    cache.removeResource(key)
                }
            } catch (_: Exception) {}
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
        val key = resolveBestOfflineKey(context, cleanId) ?: return null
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
        val dir = resolveCacheDir(context)
        if (!dir.exists()) return 0.0
        var total = 0L
        dir.walkTopDown().forEach { if (it.isFile) total += it.length() }
        return total.toDouble() / (1024.0 * 1024.0)
    }

    @Synchronized
    fun evictAll(context: Context) {
        cancelAllPrewarms()
        activeKeyByVideoId.clear()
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
                resolveCacheDir(context).deleteRecursively()
            } catch (_: Exception) {}
        }
        try {
            File(context.applicationContext.cacheDir, CACHE_DIR_NAME).deleteRecursively()
        } catch (_: Exception) {}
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
