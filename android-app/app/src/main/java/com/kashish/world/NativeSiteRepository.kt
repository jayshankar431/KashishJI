package com.kashish.world

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

data class NativeDynamicSlotItem(
    val id: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val content: String,
    val imageUrl: String,
    val actionType: String,
    val actionTarget: String,
    val buttonLabel: String,
    val targetDate: String,
    val enabled: Boolean = true
)

data class NativeCustomTab(
    val id: String,
    val label: String,
    val subtitle: String,
    val emoji: String
)

data class NativeAppFeatures(
    val games: Boolean = true,
    val galleryUpload: Boolean = true,
    val hug: Boolean = true,
    val call: Boolean = true,
    val voiceNote: Boolean = true
)

data class NativeNameMeaning(
    val char: String,
    val title: String,
    val desc: String
)

data class NativeSiteConfig(
    val name: String = "Kashish",
    val birthday: String = "2006-11-11",
    val homeMessage: String = "A private sanctuary crafted for every smile, memory, and quiet moment.",
    val personalMessage: String = "My dearest Kashish, every moment with you is a treasure I hold close to my heart.",
    val lockPhotoUrl: String = "",
    val passwordHint: String = "Hint: Today's date in MMYYDD format",
    val callPhoneNumber: String = "9817905531",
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
    private const val PROJECT_ID = "kashishji"

    private val ioExecutor = Executors.newSingleThreadExecutor()
    private val _siteConfig = MutableStateFlow(NativeSiteConfig())
    val siteConfig: StateFlow<NativeSiteConfig> = _siteConfig.asStateFlow()

    @Volatile
    private var initialized = false

    fun initAndRefresh(context: Context) {
        val appCtx = context.applicationContext
        if (!initialized) {
            initialized = true
            loadCachedSync(appCtx)
        }
        refreshFromFirestoreAsync(appCtx)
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
                val token = PermissionReporter.getSavedAuthToken(appCtx)
                if (token.isBlank()) return@execute

                val contentFields = fetchFirestoreDocFields("content/main", token)
                val settingsFields = fetchFirestoreDocFields("settings/config", token)
                if (contentFields == null && settingsFields == null) return@execute

                val merged = JSONObject()
                // Start from existing cached JSON so partial updates preserve fields
                try {
                    val existing = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .getString(KEY_CONFIG_JSON, null)
                    if (!existing.isNullOrBlank()) {
                        val oldObj = JSONObject(existing)
                        val keys = oldObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            merged.put(k, oldObj.get(k))
                        }
                    }
                } catch (_: Exception) {}

                contentFields?.let { copyFields(it, merged) }
                settingsFields?.let { copyFields(it, merged) }
                merged.put("lastSyncedAtMs", System.currentTimeMillis())

                appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_CONFIG_JSON, merged.toString())
                    .apply()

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

                _siteConfig.value = parseMergedConfigJson(merged)
            } catch (_: Exception) {}
        }
    }

    private fun fetchFirestoreDocFields(docPath: String, authToken: String): JSONObject? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/(default)/documents/$docPath")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("Authorization", "Bearer $authToken")
            }
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val docJson = JSONObject(body)
                val fields = docJson.optJSONObject("fields") ?: return null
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
        val features = NativeAppFeatures(
            games = featuresObj?.optBoolean("games", true) ?: true,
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
                    list.add(
                        NativeDynamicSlotItem(
                            id = itemObj.optString("id", "${slotId}_$i"),
                            type = itemObj.optString("type", "card").lowercase(),
                            title = itemObj.optString("title", ""),
                            subtitle = itemObj.optString("subtitle", ""),
                            content = itemObj.optString("content", ""),
                            imageUrl = itemObj.optString("imageUrl", ""),
                            actionType = itemObj.optString("actionType", ""),
                            actionTarget = itemObj.optString("actionTarget", ""),
                            buttonLabel = itemObj.optString("buttonLabel", "Open"),
                            targetDate = itemObj.optString("targetDate", ""),
                            enabled = enabled
                        )
                    )
                }
                if (list.isNotEmpty()) {
                    slotsMap[slotId] = list
                }
            }
        }

        val tabs = mutableListOf<NativeCustomTab>()
        val tabsArr = obj.optJSONArray("customTabs")
        if (tabsArr != null) {
            for (i in 0 until tabsArr.length()) {
                val t = tabsArr.optJSONObject(i) ?: continue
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

        return NativeSiteConfig(
            name = obj.optString("name", "Kashish").ifBlank { "Kashish" },
            birthday = obj.optString("birthday", "2006-11-11").ifBlank { "2006-11-11" },
            homeMessage = obj.optString(
                "homeMessage",
                "A private sanctuary crafted for every smile, memory, and quiet moment."
            ).ifBlank { "A private sanctuary crafted for every smile, memory, and quiet moment." },
            personalMessage = obj.optString(
                "personalMessage",
                "My dearest Kashish, every moment with you is a treasure I hold close to my heart."
            ).ifBlank { "My dearest Kashish, every moment with you is a treasure I hold close to my heart." },
            lockPhotoUrl = obj.optString("lockPhotoUrl", ""),
            passwordHint = obj.optString(
                "passwordHint",
                "Hint: Today's date in MMYYDD format"
            ).ifBlank { "Hint: Today's date in MMYYDD format" },
            callPhoneNumber = obj.optString("callPhoneNumber", "9817905531").ifBlank { "9817905531" },
            features = features,
            dynamicSlots = slotsMap,
            customTabs = tabs,
            compliments = if (parsedCompliments.isNotEmpty()) parsedCompliments else DEFAULT_COMPLIMENTS,
            nameMeanings = if (parsedMeanings.isNotEmpty()) parsedMeanings else DEFAULT_NAME_MEANINGS,
            lastSyncedAtMs = obj.optLong("lastSyncedAtMs", 0L)
        )
    }
}
