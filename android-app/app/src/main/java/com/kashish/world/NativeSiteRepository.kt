package com.kashish.world

import android.content.Context
import android.util.Base64
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

@Immutable
data class NativeDynamicSlotItem(
    val id: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val content: String,
    val imageUrl: String,
    val galleryUrls: List<String> = emptyList(),
    val author: String = "",
    val actionType: String = "",
    val actionTarget: String = "",
    val buttonLabel: String = "Open",
    val targetDate: String = "",
    val colorScheme: String = "default",
    val iconName: String = "",
    val order: Int = 0,
    val enabled: Boolean = true
)

@Immutable
data class NativeCustomTab(
    val id: String,
    val label: String,
    val subtitle: String,
    val emoji: String
)

@Immutable
data class NativeAppFeatures(
    val prepareExam: Boolean = true,
    val games: Boolean = true,
    val gallery: Boolean = true,
    val secretLetter: Boolean = true,
    val nameGame: Boolean = true,
    val theme: Boolean = true,
    val music: Boolean = true,
    val countdown: Boolean = true,
    val galleryUpload: Boolean = true,
    val hug: Boolean = true,
    val call: Boolean = true,
    val voiceNote: Boolean = true
)

@Immutable
data class NativeNameMeaning(
    val char: String,
    val title: String,
    val desc: String
)

@Immutable
data class NativeSiteConfig(
    val name: String = "Kashish",
    val birthday: String = "2026-12-17",
    val favouriteSong: String = "",
    val favouriteColour: String = "",
    val homeMessage: String = "A private sanctuary crafted for every smile, memory, and quiet moment.",
    val personalMessage: String = "My dearest Kashish, every moment with you is a treasure I hold close to my heart.",
    val lockPhotoUrl: String = "",
    val passwordHint: String = "your day",
    val entryLockHint: String = "",
    val entryPlaceholder: String = "",
    val entryLockHash: String = "",
    val entryPassword: String = "",
    val hideDefaultGallery: Boolean = false,
    val musicUrl: String = "",
    val musicVolume: Double = 0.9,
    val musicEnabled: Boolean = false,
    val musicSessionId: String = "",
    val secretLetterMusicUrl: String = "",
    val callPhoneNumber: String = "9817905531",
    val cloudinaryCloudName: String = "dsfcu9y1h",
    val cloudinaryUploadPreset: String = "",
    val cloudinaryGalleryFolder: String = "kashish-memories",
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "Currently updating your special world. Please check back soon or install the latest update below!",
    val maintenanceLinkUrl: String = "",
    val maintenanceLinkLabel: String = "Download Updated App 💖",
    val forceLock: Boolean = false,
    val apkUpdateRequired: Boolean = false,
    val apkLatestVersion: String = "3.2.0",
    val apkDownloadUrl: String = "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk",
    val apkUpdateTitle: String = "New Update Available for Kashishhh 💖",
    val apkUpdateNotes: String = "A smoother, faster version of your app is ready! Tap below to download & install.",
    val features: NativeAppFeatures = NativeAppFeatures(),
    val dynamicSlots: Map<String, List<NativeDynamicSlotItem>> = emptyMap(),
    val customTabs: List<NativeCustomTab> = emptyList(),
    val compliments: List<String> = DEFAULT_COMPLIMENTS,
    val nameMeanings: List<NativeNameMeaning> = DEFAULT_NAME_MEANINGS,
    val lastSyncedAtMs: Long = 0L
)

private val DEFAULT_COMPLIMENTS = listOf(
    "Your smile lights up even the quietest days.",
    "You make ordinary moments feel unforgettable.",
    "Your kindness makes everyone around you feel special.",
    "Every conversation with you is my favorite part of the day.",
    "You have the warmest heart and the brightest soul."
)

private val DEFAULT_NAME_MEANINGS = listOf(
    NativeNameMeaning("K", "Kindness", "The quiet grace and empathy with which you treat every living soul around you."),
    NativeNameMeaning("A", "Adorable", "The effortless charm in your smile and the sweet way your laugh rings out."),
    NativeNameMeaning("S", "Sunshine", "Warmth that chases away every cloud and turns ordinary days into gold."),
    NativeNameMeaning("H", "Heartwarming", "Every moment with you feels like coming home to a safe, gentle place."),
    NativeNameMeaning("I", "Irreplaceable", "One of a kind in every thought, word, and memory we share."),
    NativeNameMeaning("S", "Serene", "A calm, peaceful presence that makes the whole world slow down."),
    NativeNameMeaning("H", "Happiness", "Simply knowing you brings endless joy and quiet gratitude.")
)

object NativeSiteRepository {
    private const val PREFS_NAME = "kashish_native_site_cache"
    private const val KEY_CONFIG_JSON = "cached_site_config_json"
    private const val KEY_CONTENT_JSON = "cached_content_main_json"
    private const val KEY_SETTINGS_JSON = "cached_settings_config_json"
    private const val PROJECT_ID = "kashishji"
    private const val BASE_DOCS = "https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/(default)/documents"

    private val ioExecutor = Executors.newSingleThreadExecutor()
    private var liveSyncScheduler: ScheduledExecutorService? = null
    private val _siteConfig = MutableStateFlow(NativeSiteConfig())
    val siteConfig: StateFlow<NativeSiteConfig> = _siteConfig.asStateFlow()
    private val chunkedMediaBytesCache = ConcurrentHashMap<String, ByteArray>()

    @Volatile
    private var initialized = false

    fun initAndRefresh(context: Context) {
        val appCtx = context.applicationContext
        if (!initialized) {
            initialized = true
            loadCachedSync(appCtx)
            startLiveForegroundSync(appCtx)
        }
        refreshFromFirestoreAsync(appCtx)
    }

    @Synchronized
    private fun startLiveForegroundSync(appCtx: Context) {
        if (liveSyncScheduler != null) return
        val scheduler = Executors.newSingleThreadScheduledExecutor()
        liveSyncScheduler = scheduler
        // Sync Admin Panel config/toggles every 3s while the app is in foreground
        scheduler.scheduleWithFixedDelay(
            {
                try {
                    if (!NativeMusicPlayerEngine.isAppInBackground) {
                        refreshFromFirestoreAsync(appCtx)
                    }
                } catch (_: Exception) {}
            },
            3L,
            3L,
            TimeUnit.SECONDS
        )
    }

    /**
     * Applies config changes pushed directly over the WebView -> Native postMessage bridge
     * (`SYNC_NATIVE_CONFIG`) in 0ms on the device, while also persisting to SharedPreferences.
     */
    fun applyDirectBridgeConfig(context: Context, patchObj: JSONObject?) {
        if (patchObj == null || patchObj.length() == 0) return
        val appCtx = context.applicationContext
        try {
            val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existingRaw = prefs.getString(KEY_CONFIG_JSON, null)
            val merged = if (!existingRaw.isNullOrBlank()) {
                try { JSONObject(existingRaw) } catch (_: Exception) { JSONObject() }
            } else {
                JSONObject()
            }
            copyFields(patchObj, merged)
            merged.put("lastSyncedAtMs", System.currentTimeMillis())
            prefs.edit().putString(KEY_CONFIG_JSON, merged.toString()).apply()
            val parsedConfig = parseMergedConfigJson(merged)
            _siteConfig.value = parsedConfig
            if (parsedConfig.callPhoneNumber.isNotBlank()) {
                CallAndOverlayHelper.saveCachedPhoneNumber(appCtx, parsedConfig.callPhoneNumber)
            }
        } catch (_: Exception) {}
    }

    private fun loadCachedSync(context: Context) {
        try {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_CONFIG_JSON, null) ?: return
            val parsed = JSONObject(raw)
            _siteConfig.value = parseMergedConfigJson(parsed)
        } catch (_: Exception) {}
    }

    fun refreshFromFirestoreAsync(context: Context) {
        val appCtx = context.applicationContext
        ioExecutor.execute {
            try {
                val token = PermissionReporter.getFreshAuthTokenSync(appCtx)
                if (token.isBlank()) return@execute

                val contentFields = fetchFirestoreDocFields(appCtx, "content/main")
                val settingsFields = fetchFirestoreDocFields(appCtx, "settings/config")
                if (contentFields == null && settingsFields == null) return@execute

                val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val editor = prefs.edit()

                val baseContent = if (contentFields != null) {
                    editor.putString(KEY_CONTENT_JSON, contentFields.toString())
                    contentFields
                } else {
                    try {
                        prefs.getString(KEY_CONTENT_JSON, null)?.let { JSONObject(it) } ?: JSONObject()
                    } catch (_: Exception) {
                        JSONObject()
                    }
                }

                val baseSettings = if (settingsFields != null) {
                    editor.putString(KEY_SETTINGS_JSON, settingsFields.toString())
                    settingsFields
                } else {
                    try {
                        prefs.getString(KEY_SETTINGS_JSON, null)?.let { JSONObject(it) } ?: JSONObject()
                    } catch (_: Exception) {
                        JSONObject()
                    }
                }

                val merged = JSONObject()
                copyFields(baseContent, merged)
                copyFields(baseSettings, merged)
                mergeLatestApkMetadataIfNewer(merged)
                merged.put("lastSyncedAtMs", System.currentTimeMillis())

                editor.putString(KEY_CONFIG_JSON, merged.toString()).apply()

                try {
                    val dao = NativeAppDatabase.getInstance(appCtx).dao()
                    kotlinx.coroutines.runBlocking {
                        dao.upsertConfig(
                            CachedSiteConfigEntity(
                                configKey = KEY_CONFIG_JSON,
                                jsonPayload = merged.toString(),
                                updatedAtMs = System.currentTimeMillis()
                            )
                        )
                    }
                } catch (_: Exception) {}

                val parsedConfig = parseMergedConfigJson(merged)
                _siteConfig.value = parsedConfig
                if (parsedConfig.callPhoneNumber.isNotBlank()) {
                    CallAndOverlayHelper.saveCachedPhoneNumber(appCtx, parsedConfig.callPhoneNumber)
                }
            } catch (_: Exception) {}
        }
    }

    private fun mergeLatestApkMetadataIfNewer(merged: JSONObject) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL("https://kashishji.web.app/latest-apk.json?t=${System.currentTimeMillis()}")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("Cache-Control", "no-cache")
            }
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val remoteVersion = json.optString("version", "").trim()
                val remoteUrl = json.optString("apkUrl", "").trim()
                val currentLatest = merged.optString("apkLatestVersion", "").trim()
                if (remoteVersion.isNotBlank() &&
                    remoteUrl.startsWith("https://", ignoreCase = true) &&
                    (currentLatest.isBlank() || NativeCloudActions.isRemoteVersionNewer(currentLatest, remoteVersion)) &&
                    isApkUrlLive(remoteUrl)
                ) {
                    merged.put("apkLatestVersion", remoteVersion)
                    merged.put("apkDownloadUrl", remoteUrl)
                }
            }
        } catch (_: Exception) {
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    /**
     * Ensures we never show an update popup while GitHub Actions is still building the APK
     * (Firebase Hosting deploys `latest-apk.json` in ~30s while Gradle APK build takes ~2.5m).
     */
    private fun isApkUrlLive(apkUrl: String): Boolean {
        var currentUrl = apkUrl
        var redirects = 0
        while (redirects < 6) {
            var c: HttpURLConnection? = null
            try {
                c = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "HEAD"
                    instanceFollowRedirects = false
                    connectTimeout = 4000
                    readTimeout = 4000
                    setRequestProperty("User-Agent", "KashishApp-AndroidUpdater/2.0")
                }
                val code = c.responseCode
                if (code in 300..399) {
                    val loc = c.getHeaderField("Location")?.trim()
                    c.disconnect()
                    if (loc.isNullOrEmpty()) return false
                    currentUrl = URL(URL(currentUrl), loc).toString()
                    redirects++
                    continue
                }
                return code in 200..299
            } catch (_: Exception) {
                return false
            } finally {
                try { c?.disconnect() } catch (_: Exception) {}
            }
        }
        return false
    }

    private fun fetchFirestoreDocFields(
        context: Context,
        docPath: String,
        retriedAfterRefresh: Boolean = false
    ): JSONObject? {
        var conn: HttpURLConnection? = null
        return try {
            val token = PermissionReporter.getFreshAuthTokenSync(context, forceRefresh = retriedAfterRefresh)
            if (token.isBlank()) return null
            val url = URL("$BASE_DOCS/$docPath")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("Authorization", "Bearer $token")
            }
            val code = conn.responseCode
            if ((code == 401 || code == 403) && !retriedAfterRefresh) {
                conn.disconnect()
                return fetchFirestoreDocFields(context, docPath, retriedAfterRefresh = true)
            }
            if (code in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val docJson = JSONObject(body)
                val fields = docJson.optJSONObject("fields") ?: return JSONObject()
                firestoreMapToPlainJson(fields)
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
     * Resolves `data:image/...;base64,...` or `firestore-chunked://<chunkGroupId>` into decoded ByteArray
     * so Coil AsyncImage renders chunked Firestore images identically to Web's AdminPanel/Gallery.
     */
    fun resolveChunkedImageBytesSync(
        context: Context,
        rawUrl: String,
        retriedAfterRefresh: Boolean = false
    ): ByteArray? {
        val ref = rawUrl.trim()
        if (ref.isEmpty()) return null
        chunkedMediaBytesCache[ref]?.let { return it }

        if (ref.startsWith("data:image/", ignoreCase = true) || ref.startsWith("data:application/octet-stream", ignoreCase = true)) {
            return decodeDataUrlBytes(ref)?.also {
                if (chunkedMediaBytesCache.size > 48) chunkedMediaBytesCache.clear()
                chunkedMediaBytesCache[ref] = it
            }
        }
        if (!ref.startsWith("firestore-chunked://")) return null

        val chunkGroupId = ref.removePrefix("firestore-chunked://").trim()
        if (chunkGroupId.isEmpty()) return null

        var conn: HttpURLConnection? = null
        return try {
            val token = PermissionReporter.getFreshAuthTokenSync(context, forceRefresh = retriedAfterRefresh)
            if (token.isBlank()) return null

            val structuredQuery = JSONObject().apply {
                put("structuredQuery", JSONObject().apply {
                    put("from", JSONArray().put(JSONObject().put("collectionId", "media")))
                    put("where", JSONObject().apply {
                        put("fieldFilter", JSONObject().apply {
                            put("field", JSONObject().put("fieldPath", "chunkGroupId"))
                            put("op", "EQUAL")
                            put("value", JSONObject().put("stringValue", chunkGroupId))
                        })
                    })
                    put("limit", 40)
                })
            }

            conn = (URL("$BASE_DOCS:runQuery").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 9000
                readTimeout = 12000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $token")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(structuredQuery.toString())
                it.flush()
            }
            val code = conn.responseCode
            if ((code == 401 || code == 403) && !retriedAfterRefresh) {
                conn.disconnect()
                return resolveChunkedImageBytesSync(context, ref, retriedAfterRefresh = true)
            }
            if (code !in 200..299) return null

            val respText = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONArray(respText)
            val chunks = mutableListOf<Pair<Int, String>>()
            for (i in 0 until arr.length()) {
                val doc = arr.optJSONObject(i)?.optJSONObject("document") ?: continue
                val fields = doc.optJSONObject("fields") ?: continue
                val isChunk = fields.optJSONObject("isChunk")?.optBoolean("booleanValue", false) ?: false
                val chunkData = fields.optJSONObject("chunkData")?.optString("stringValue", "").orEmpty()
                if (!isChunk || chunkData.isEmpty()) continue
                val idx = fields.optJSONObject("chunkIndex")?.optString("integerValue", "0")?.toIntOrNull() ?: 0
                chunks.add(idx to chunkData)
            }
            if (chunks.isEmpty()) return null
            val fullDataUrl = chunks.sortedBy { it.first }.joinToString("") { it.second }
            val decoded = decodeDataUrlBytes(fullDataUrl) ?: return null
            if (chunkedMediaBytesCache.size > 48) chunkedMediaBytesCache.clear()
            chunkedMediaBytesCache[ref] = decoded
            decoded
        } catch (_: Exception) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun decodeDataUrlBytes(dataUrl: String): ByteArray? {
        return try {
            val commaIdx = dataUrl.indexOf(',')
            val b64Part = if (commaIdx >= 0) dataUrl.substring(commaIdx + 1) else dataUrl
            if (b64Part.isBlank()) return null
            Base64.decode(b64Part, Base64.DEFAULT)
        } catch (_: Exception) {
            null
        }
    }

    private fun copyFields(src: JSONObject, dst: JSONObject) {
        val keys = src.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            dst.put(k, src.get(k))
        }
    }

    private fun firestoreValueToPlain(v: JSONObject?): Any? {
        if (v == null) return null
        return when {
            v.has("stringValue") -> v.optString("stringValue", "")
            v.has("booleanValue") -> v.optBoolean("booleanValue", false)
            v.has("integerValue") -> v.optString("integerValue", "0").toLongOrNull() ?: 0L
            v.has("doubleValue") -> v.optDouble("doubleValue", 0.0)
            v.has("nullValue") -> JSONObject.NULL
            v.has("mapValue") -> firestoreMapToPlainJson(v.optJSONObject("mapValue")?.optJSONObject("fields"))
            v.has("arrayValue") -> {
                val arr = JSONArray()
                val values = v.optJSONObject("arrayValue")?.optJSONArray("values")
                if (values != null) {
                    for (i in 0 until values.length()) {
                        arr.put(firestoreValueToPlain(values.optJSONObject(i)) ?: JSONObject.NULL)
                    }
                }
                arr
            }
            else -> null
        }
    }

    private fun firestoreMapToPlainJson(fields: JSONObject?): JSONObject {
        val out = JSONObject()
        if (fields == null) return out
        val keys = fields.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val plain = firestoreValueToPlain(fields.optJSONObject(k))
            if (plain != null) out.put(k, plain)
        }
        return out
    }

    private fun parseMergedConfigJson(obj: JSONObject): NativeSiteConfig {
        val featuresObj = obj.optJSONObject("features")
        val hideDefGallery = obj.optBoolean("hideDefaultGallery", false)
        val features = NativeAppFeatures(
            prepareExam = featuresObj?.optBoolean("prepareExam", true) ?: true,
            games = featuresObj?.optBoolean("games", true) ?: true,
            gallery = (featuresObj?.optBoolean("gallery", true) ?: true) && !hideDefGallery,
            secretLetter = featuresObj?.optBoolean("secretLetter", true) ?: true,
            nameGame = featuresObj?.optBoolean("nameGame", true) ?: true,
            theme = featuresObj?.optBoolean("theme", true) ?: true,
            music = featuresObj?.optBoolean("music", true) ?: true,
            countdown = featuresObj?.optBoolean("countdown", true) ?: true,
            galleryUpload = featuresObj?.optBoolean("galleryUpload", true) ?: true,
            hug = featuresObj?.optBoolean("hug", true) ?: true,
            call = featuresObj?.optBoolean("call", true) ?: true,
            voiceNote = featuresObj?.optBoolean("voiceNote", true) ?: true
        )

        val slotsMap = mutableMapOf<String, List<NativeDynamicSlotItem>>()
        val slotsObj = obj.optJSONObject("dynamicSlots")
        if (slotsObj != null) {
            val slotKeys = slotsObj.keys()
            while (slotKeys.hasNext()) {
                val slotId = slotKeys.next()
                val arr = slotsObj.optJSONArray(slotId) ?: continue
                val list = mutableListOf<NativeDynamicSlotItem>()
                for (i in 0 until arr.length()) {
                    val itemObj = arr.optJSONObject(i) ?: continue
                    val enabled = itemObj.optBoolean("enabled", true) && itemObj.optBoolean("visible", true)
                    if (!enabled) continue

                    val parsedGallery = mutableListOf<String>()
                    val gArr = itemObj.optJSONArray("galleryUrls")
                    if (gArr != null) {
                        for (j in 0 until gArr.length()) {
                            val u = gArr.optString(j, "").trim()
                            if (u.isNotEmpty()) parsedGallery.add(u)
                        }
                    }

                    val mediaOrImg = itemObj.optString("mediaUrl", "").ifBlank {
                        itemObj.optString("imageUrl", "")
                    }.trim()
                    val payloadOrTarget = itemObj.optString("actionPayload", "").ifBlank {
                        itemObj.optString("actionTarget", "")
                    }.trim()

                    list.add(
                        NativeDynamicSlotItem(
                            id = itemObj.optString("id", "${slotId}_$i"),
                            type = itemObj.optString("type", "card").lowercase(),
                            title = itemObj.optString("title", ""),
                            subtitle = itemObj.optString("subtitle", ""),
                            content = itemObj.optString("content", ""),
                            imageUrl = mediaOrImg,
                            galleryUrls = parsedGallery,
                            author = itemObj.optString("author", "").trim(),
                            actionType = itemObj.optString("actionType", "").trim(),
                            actionTarget = payloadOrTarget,
                            buttonLabel = itemObj.optString("buttonLabel", "Open"),
                            targetDate = itemObj.optString("targetDate", "").trim(),
                            colorScheme = itemObj.optString("colorScheme", "default").lowercase().ifBlank { "default" },
                            iconName = itemObj.optString("iconName", "").trim(),
                            order = itemObj.optInt("order", i),
                            enabled = enabled
                        )
                    )
                }
                if (list.isNotEmpty()) {
                    slotsMap[slotId] = list.sortedBy { it.order }
                }
            }
        }

        val tabs = mutableListOf<NativeCustomTab>()
        val tabsArr = obj.optJSONArray("customTabs")
        if (tabsArr != null) {
            for (i in 0 until tabsArr.length()) {
                val t = tabsArr.optJSONObject(i) ?: continue
                if (!t.optBoolean("visible", true)) continue
                val id = t.optString("id", "")
                val label = t.optString("label", "")
                if (id.isNotBlank() && label.isNotBlank()) {
                    tabs.add(
                        NativeCustomTab(
                            id = id,
                            label = label,
                            subtitle = t.optString("subtitle", ""),
                            emoji = t.optString("emoji", "✨")
                        )
                    )
                }
            }
        }

        val parsedCompliments = mutableListOf<String>()
        val compArr = obj.optJSONArray("compliments")
        if (compArr != null) {
            for (i in 0 until compArr.length()) {
                val s = compArr.optString(i, "").trim()
                if (s.isNotEmpty()) parsedCompliments.add(s)
            }
        }

        val parsedMeanings = mutableListOf<NativeNameMeaning>()
        val meanArr = obj.optJSONArray("nameMeanings")
        if (meanArr != null) {
            for (i in 0 until meanArr.length()) {
                val m = meanArr.optJSONObject(i) ?: continue
                val ch = m.optString("char", "").trim()
                val title = m.optString("title", "").trim()
                val desc = m.optString("desc", "").trim()
                if (ch.isNotEmpty() && title.isNotEmpty()) {
                    parsedMeanings.add(NativeNameMeaning(ch, title, desc))
                }
            }
        }

        val rawPreset = obj.optString("cloudinaryUploadPreset", "").trim()
        val cleanPreset = if (rawPreset == "Unsigned Upload Preset Name") "" else rawPreset
        val rawMusicVol = obj.optDouble("musicVolume", 0.9)
        val cleanMusicVol = if (rawMusicVol.isNaN()) 0.9 else rawMusicVol.coerceIn(0.0, 1.0)
        val rawSessionId = obj.opt("musicSessionId")?.toString()?.trim().orEmpty()
            .let { if (it == "0" || it.equals("null", ignoreCase = true)) "" else it }

        return NativeSiteConfig(
            name = obj.optString("name", "Kashish").ifBlank { "Kashish" },
            birthday = obj.optString("birthday", "2026-12-17")
                .takeIf { it.isNotBlank() && it != "2006-11-11" } ?: "2026-12-17",
            favouriteSong = obj.optString("favouriteSong", "").trim(),
            favouriteColour = obj.optString("favouriteColour", "").trim(),
            homeMessage = obj.optString(
                "homeMessage",
                "A private sanctuary crafted for every smile, memory, and quiet moment."
            ).ifBlank { "A private sanctuary crafted for every smile, memory, and quiet moment." },
            personalMessage = obj.optString(
                "personalMessage",
                "My dearest Kashish, every moment with you is a treasure I hold close to my heart."
            ).ifBlank { "My dearest Kashish, every moment with you is a treasure I hold close to my heart." },
            lockPhotoUrl = obj.optString("lockPhotoUrl", "").trim(),
            passwordHint = obj.optString(
                "passwordHint",
                "your day"
            ).ifBlank { "your day" },
            entryLockHint = obj.optString("entryLockHint", "").trim(),
            entryPlaceholder = obj.optString("entryPlaceholder", "").trim(),
            entryLockHash = obj.optString("entryLockHash", "").trim(),
            entryPassword = obj.optString("entryPassword", "").trim(),
            hideDefaultGallery = obj.optBoolean("hideDefaultGallery", false),
            musicUrl = obj.optString("musicUrl", "").trim(),
            musicVolume = cleanMusicVol,
            musicEnabled = obj.optBoolean("musicEnabled", false),
            musicSessionId = rawSessionId,
            secretLetterMusicUrl = obj.optString("secretLetterMusicUrl", "").trim(),
            callPhoneNumber = obj.optString("callPhoneNumber", "9817905531").ifBlank { "9817905531" },
            cloudinaryCloudName = obj.optString("cloudinaryCloudName", "dsfcu9y1h").ifBlank { "dsfcu9y1h" },
            cloudinaryUploadPreset = cleanPreset,
            cloudinaryGalleryFolder = obj.optString("cloudinaryGalleryFolder", "kashish-memories").ifBlank { "kashish-memories" },
            maintenanceMode = obj.optBoolean("maintenanceMode", false),
            maintenanceMessage = obj.optString(
                "maintenanceMessage",
                "Currently updating your special world. Please check back soon or install the latest update below!"
            ).ifBlank { "Currently updating your special world. Please check back soon!" },
            maintenanceLinkUrl = obj.optString("maintenanceLinkUrl", "").trim(),
            maintenanceLinkLabel = obj.optString("maintenanceLinkLabel", "Download Updated App 💖").ifBlank { "Download Updated App 💖" },
            forceLock = obj.optBoolean("forceLock", false),
            apkUpdateRequired = obj.optBoolean("apkUpdateRequired", false),
            apkLatestVersion = obj.optString("apkLatestVersion", "3.2.0").ifBlank { "3.2.0" },
            apkDownloadUrl = obj.optString(
                "apkDownloadUrl",
                "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk"
            ).ifBlank { "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk" },
            apkUpdateTitle = obj.optString("apkUpdateTitle", "New Update Available for Kashishhh 💖").ifBlank { "New Update Available 💖" },
            apkUpdateNotes = obj.optString(
                "apkUpdateNotes",
                "A smoother, faster version of your app is ready! Tap below to download & install."
            ).ifBlank { "A new version of your app is ready!" },
            features = features,
            dynamicSlots = slotsMap,
            customTabs = tabs,
            compliments = if (parsedCompliments.isNotEmpty()) parsedCompliments else DEFAULT_COMPLIMENTS,
            nameMeanings = if (parsedMeanings.isNotEmpty()) parsedMeanings else DEFAULT_NAME_MEANINGS,
            lastSyncedAtMs = obj.optLong("lastSyncedAtMs", 0L)
        )
    }
}
