package com.kashish.admin

import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.DataOutputStream
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Immutable
data class AdminStatsData(
    val appOpens: Long = 0L,
    val hugs: Long = 0L,
    val lastActiveScreen: String = "home",
    val lastOpenedAt: Long = 0L,
    val lastUpdatedAt: Long = 0L
)

@Immutable
data class AdminDeviceStatusData(
    val deviceModel: String = "Not reported yet",
    val appVersion: String = "-",
    val appVersionCode: Int = 0,
    val notifications: Boolean = false,
    val overlay: Boolean = false,
    val fullScreenIntent: Boolean = false,
    val callPhone: Boolean = false,
    val camera: Boolean = false,
    val microphone: Boolean = false,
    val contacts: Boolean = false,
    val batteryUnrestricted: Boolean = false,
    val backgroundServiceRunning: Boolean = false,
    val fcmToken: String = "",
    val updatedAt: Long = 0L
)

@Immutable
data class AdminUserItem(
    val id: String,
    val name: String,
    val email: String,
    val approved: Boolean,
    val status: String,
    val createdAt: Long
)

@Immutable
data class AdminActivityItem(
    val id: String,
    val description: String,
    val type: String,
    val timestamp: Long,
    val deviceName: String,
    val userEmail: String
)

@Immutable
data class AdminMediaItem(
    val id: String,
    val name: String,
    val url: String,
    val category: String,
    val mediaType: String,
    val createdAt: Long
)

@Immutable
data class AdminInboxItem(
    val id: String,
    val type: String, // "hug" | "photo" | "voice" | "message"
    val caption: String,
    val mediaUrl: String,
    val durationSec: Long,
    val read: Boolean,
    val createdAt: Long,
    val senderEmail: String
)

@Immutable
data class AdminNotificationRecord(
    val id: String,
    val title: String,
    val message: String,
    val imageUrl: String,
    val soundUrl: String,
    val phoneNumber: String,
    val seen: Boolean,
    val createdAt: Long
)

@Immutable
data class AdminOverlayRecord(
    val id: String,
    val title: String,
    val message: String,
    val theme: String,
    val fontStyle: String,
    val imageUrl: String,
    val soundUrl: String,
    val phoneNumber: String,
    val active: Boolean,
    val dismissed: Boolean,
    val createdAt: Long
)

@Immutable
data class AdminContactItem(
    val id: String,
    val name: String,
    val phone: String,
    val deviceName: String
)

@Immutable
data class AdminContentConfig(
    val name: String = "Kashish",
    val birthday: String = "2026-12-17",
    val favouriteSong: String = "",
    val favouriteColour: String = "",
    val homeMessage: String = "",
    val personalMessage: String = "",
    val lockPhotoUrl: String = "",
    val passwordHint: String = "your day",
    val entryPassword: String = "",
    val secretLetterMusicUrl: String = "",
    val callPhoneNumber: String = "9817905531"
)

@Immutable
data class AdminAppControlConfig(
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
    val voiceNote: Boolean = true,
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "Currently updating your special world. Please check back soon!",
    val maintenanceLinkUrl: String = "",
    val forceLock: Boolean = false,
    val musicEnabled: Boolean = false,
    val musicUrl: String = "",
    val musicVolume: Double = 0.9,
    val musicSessionId: String = "",
    val apkUpdateRequired: Boolean = false,
    val apkLatestVersion: String = "3.2.0",
    val apkDownloadUrl: String = "",
    val apkUpdateTitle: String = "New Update Available for Kashishhh 💖",
    val apkUpdateNotes: String = "A smoother, faster version of your app is ready!",
    val cloudinaryCloudName: String = "dsfcu9y1h",
    val cloudinaryUploadPreset: String = "",
    val cloudinaryGalleryFolder: String = "kashish-memories"
)

@Immutable
data class AdminDashboardSnapshot(
    val stats: AdminStatsData = AdminStatsData(),
    val deviceStatus: AdminDeviceStatusData = AdminDeviceStatusData(),
    val users: List<AdminUserItem> = emptyList(),
    val activities: List<AdminActivityItem> = emptyList(),
    val media: List<AdminMediaItem> = emptyList(),
    val inbox: List<AdminInboxItem> = emptyList(),
    val notifications: List<AdminNotificationRecord> = emptyList(),
    val overlays: List<AdminOverlayRecord> = emptyList(),
    val contacts: List<AdminContactItem> = emptyList(),
    val content: AdminContentConfig = AdminContentConfig(),
    val control: AdminAppControlConfig = AdminAppControlConfig(),
    val isRefreshing: Boolean = false,
    val lastSyncedAtMs: Long = 0L,
    val lastError: String? = null
)

object AdminCloudRepository {
    private const val TAG = "AdminCloudRepo"
    private const val PROJECT_ID = AdminAuthStore.FIREBASE_PROJECT_ID
    private const val BASE_DOCS = "https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/(default)/documents"

    private val _snapshot = MutableStateFlow(AdminDashboardSnapshot())
    val snapshot: StateFlow<AdminDashboardSnapshot> = _snapshot.asStateFlow()

    private val chunkedCache = ConcurrentHashMap<String, ByteArray>()

    fun isSafeHttpUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return true
        return trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("firestore-chunked://", ignoreCase = true)
    }

    private fun sVal(v: String) = JSONObject().put("stringValue", v)
    private fun iVal(v: Long) = JSONObject().put("integerValue", v.toString())
    private fun dVal(v: Double) = JSONObject().put("doubleValue", v)
    private fun bVal(v: Boolean) = JSONObject().put("booleanValue", v)

    private fun nowIsoUtc(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun refreshAllSync(context: Context): Pair<Boolean, String> {
        _snapshot.value = _snapshot.value.copy(isRefreshing = true, lastError = null)
        return try {
            val token = AdminAuthStore.getFreshTokenSync(context)
            if (token.isBlank()) {
                _snapshot.value = _snapshot.value.copy(isRefreshing = false, lastError = "Session expired — sign in again.")
                return false to "Session expired — sign in again."
            }

            val statsMap = fetchDocSync(context, "settings/stats")
            val deviceMap = fetchDocSync(context, "settings/device_status")
            val contentMap = fetchDocSync(context, "content/main")
            val configMap = fetchDocSync(context, "settings/config")
            val usersDocs = listCollectionSync(context, "users", 100)
            val activityDocs = queryCollectionOrderedSync(context, "activity", "timestamp", 100)
            val mediaDocs = queryCollectionOrderedSync(context, "media", "createdAt", 80)
            val inboxDocs = queryCollectionOrderedSync(context, "inbox", "createdAt", 80)
            val notifDocs = queryCollectionOrderedSync(context, "notifications", "createdAt", 60)
            val overlayDocs = queryCollectionOrderedSync(context, "overlays", "createdAt", 60)
            val contactDocs = listCollectionSync(context, "contacts", 300)

            val stats = AdminStatsData(
                appOpens = statsMap.optLong("app_opens", 0L),
                hugs = statsMap.optLong("hugs", 0L),
                lastActiveScreen = statsMap.optString("lastActiveScreen", "home").ifBlank { "home" },
                lastOpenedAt = statsMap.optLong("lastOpenedAt", 0L),
                lastUpdatedAt = statsMap.optLong("lastUpdatedAt", 0L)
            )

            val deviceStatus = AdminDeviceStatusData(
                deviceModel = deviceMap.optString("deviceModel", "Not reported yet").ifBlank { "Not reported yet" },
                appVersion = deviceMap.optString("appVersion", "-").ifBlank { "-" },
                appVersionCode = deviceMap.optInt("appVersionCode", 0),
                notifications = deviceMap.optBoolean("notifications", false),
                overlay = deviceMap.optBoolean("overlay", false),
                fullScreenIntent = deviceMap.optBoolean("fullScreenIntent", false),
                callPhone = deviceMap.optBoolean("callPhone", false),
                camera = deviceMap.optBoolean("camera", false),
                microphone = deviceMap.optBoolean("microphone", false),
                contacts = deviceMap.optBoolean("contacts", false),
                batteryUnrestricted = deviceMap.optBoolean("batteryUnrestricted", false),
                backgroundServiceRunning = deviceMap.optBoolean("backgroundServiceRunning", false),
                fcmToken = deviceMap.optString("fcmToken", ""),
                updatedAt = deviceMap.optLong("updatedAt", 0L)
            )

            val users = usersDocs.map { (id, m) ->
                AdminUserItem(
                    id = id,
                    name = m.optString("name", "").ifBlank { m.optString("email", id).substringBefore("@") },
                    email = m.optString("email", ""),
                    approved = m.optBoolean("approved", false),
                    status = m.optString("status", if (m.optBoolean("approved", false)) "approved" else "pending"),
                    createdAt = m.optLong("createdAt", 0L)
                )
            }.sortedByDescending { it.createdAt }

            val activities = activityDocs.map { (id, m) ->
                AdminActivityItem(
                    id = id,
                    description = m.optString("description", "").ifBlank { m.optString("rawHtml", "Activity") },
                    type = m.optString("type", "general"),
                    timestamp = m.optLong("timestamp", 0L),
                    deviceName = m.optString("deviceName", ""),
                    userEmail = m.optString("userEmail", "")
                )
            }

            val media = mediaDocs
                .filter { (_, m) -> m.optString("type", "") != "chunk" && m.optString("url", "").isNotBlank() }
                .map { (id, m) ->
                    AdminMediaItem(
                        id = id,
                        name = m.optString("name", "Memory"),
                        url = m.optString("url", ""),
                        category = m.optString("category", "Gallery"),
                        mediaType = m.optString("mediaType", "image"),
                        createdAt = m.optLong("createdAt", 0L)
                    )
                }

            val inbox = inboxDocs.map { (id, m) ->
                AdminInboxItem(
                    id = id,
                    type = m.optString("type", "message").lowercase(Locale.US),
                    caption = m.optString("caption", ""),
                    mediaUrl = m.optString("mediaUrl", ""),
                    durationSec = m.optLong("durationSec", 0L),
                    read = m.optBoolean("read", false),
                    createdAt = m.optLong("createdAt", 0L),
                    senderEmail = m.optString("userEmail", "Kashish")
                )
            }

            val notifications = notifDocs.map { (id, m) ->
                AdminNotificationRecord(
                    id = id,
                    title = m.optString("title", "Notification"),
                    message = m.optString("message", ""),
                    imageUrl = m.optString("imageUrl", ""),
                    soundUrl = m.optString("soundUrl", ""),
                    phoneNumber = m.optString("phoneNumber", ""),
                    seen = m.optBoolean("seen", false),
                    createdAt = m.optLong("createdAt", 0L)
                )
            }

            val overlays = overlayDocs.map { (id, m) ->
                AdminOverlayRecord(
                    id = id,
                    title = m.optString("title", "Urgent Overlay"),
                    message = m.optString("message", ""),
                    theme = m.optString("theme", "velvet-rose"),
                    fontStyle = m.optString("fontStyle", "romantic-serif"),
                    imageUrl = m.optString("imageUrl", ""),
                    soundUrl = m.optString("soundUrl", ""),
                    phoneNumber = m.optString("phoneNumber", ""),
                    active = m.optBoolean("active", false),
                    dismissed = m.optBoolean("dismissed", false),
                    createdAt = m.optLong("createdAt", 0L)
                )
            }

            val contacts = contactDocs.map { (id, m) ->
                AdminContactItem(
                    id = id,
                    name = m.optString("name", "Unknown"),
                    phone = m.optString("phone", "").ifBlank { m.optString("number", "") },
                    deviceName = m.optString("deviceName", "")
                )
            }.sortedBy { it.name.lowercase(Locale.US) }

            val content = AdminContentConfig(
                name = contentMap.optString("name", "Kashish").ifBlank { "Kashish" },
                birthday = contentMap.optString("birthday", "2026-12-17"),
                favouriteSong = contentMap.optString("favouriteSong", ""),
                favouriteColour = contentMap.optString("favouriteColour", ""),
                homeMessage = contentMap.optString("homeMessage", ""),
                personalMessage = contentMap.optString("personalMessage", ""),
                lockPhotoUrl = contentMap.optString("lockPhotoUrl", ""),
                passwordHint = contentMap.optString("passwordHint", "your day"),
                entryPassword = contentMap.optString("entryPassword", ""),
                secretLetterMusicUrl = contentMap.optString("secretLetterMusicUrl", ""),
                callPhoneNumber = contentMap.optString("callPhoneNumber", configMap.optString("callPhoneNumber", "9817905531"))
            )

            val featObj = configMap.optJSONObject("features") ?: JSONObject()
            val control = AdminAppControlConfig(
                games = featObj.optBoolean("games", true),
                gallery = featObj.optBoolean("gallery", true),
                secretLetter = featObj.optBoolean("secretLetter", true),
                nameGame = featObj.optBoolean("nameGame", true),
                theme = featObj.optBoolean("theme", true),
                music = featObj.optBoolean("music", true),
                countdown = featObj.optBoolean("countdown", true),
                galleryUpload = featObj.optBoolean("galleryUpload", true),
                hug = featObj.optBoolean("hug", true),
                call = featObj.optBoolean("call", true),
                voiceNote = featObj.optBoolean("voiceNote", true),
                maintenanceMode = configMap.optBoolean("maintenanceMode", false),
                maintenanceMessage = configMap.optString("maintenanceMessage", "Currently updating your special world. Please check back soon!"),
                maintenanceLinkUrl = configMap.optString("maintenanceLinkUrl", ""),
                forceLock = configMap.optBoolean("forceLock", false),
                musicEnabled = configMap.optBoolean("musicEnabled", false),
                musicUrl = configMap.optString("musicUrl", ""),
                musicVolume = configMap.optDouble("musicVolume", 0.9).coerceIn(0.0, 1.0),
                musicSessionId = configMap.optString("musicSessionId", ""),
                apkUpdateRequired = configMap.optBoolean("apkUpdateRequired", false),
                apkLatestVersion = configMap.optString("apkLatestVersion", "3.2.0"),
                apkDownloadUrl = configMap.optString("apkDownloadUrl", ""),
                apkUpdateTitle = configMap.optString("apkUpdateTitle", "New Update Available for Kashishhh 💖"),
                apkUpdateNotes = configMap.optString("apkUpdateNotes", "A smoother, faster version of your app is ready!"),
                cloudinaryCloudName = configMap.optString("cloudinaryCloudName", "dsfcu9y1h").ifBlank { "dsfcu9y1h" },
                cloudinaryUploadPreset = configMap.optString("cloudinaryUploadPreset", ""),
                cloudinaryGalleryFolder = configMap.optString("cloudinaryGalleryFolder", "kashish-memories").ifBlank { "kashish-memories" }
            )

            _snapshot.value = AdminDashboardSnapshot(
                stats = stats,
                deviceStatus = deviceStatus,
                users = users,
                activities = activities,
                media = media,
                inbox = inbox,
                notifications = notifications,
                overlays = overlays,
                contacts = contacts,
                content = content,
                control = control,
                isRefreshing = false,
                lastSyncedAtMs = System.currentTimeMillis(),
                lastError = null
            )
            true to "Synced"
        } catch (e: Exception) {
            Log.w(TAG, "refreshAllSync error: ${e.message}")
            _snapshot.value = _snapshot.value.copy(isRefreshing = false, lastError = e.message ?: "Sync failed")
            false to (e.message ?: "Sync failed")
        }
    }

    fun fetchLatestInboxSync(context: Context, limit: Int = 15): List<AdminInboxItem> {
        return queryCollectionOrderedSync(context, "inbox", "createdAt", limit).map { (id, m) ->
            AdminInboxItem(
                id = id,
                type = m.optString("type", "message").lowercase(Locale.US),
                caption = m.optString("caption", ""),
                mediaUrl = m.optString("mediaUrl", ""),
                durationSec = m.optLong("durationSec", 0L),
                read = m.optBoolean("read", false),
                createdAt = m.optLong("createdAt", 0L),
                senderEmail = m.optString("userEmail", "Kashish")
            )
        }
    }

    // ---- Mutations ----

    fun updateUserApprovalSync(context: Context, uid: String, approved: Boolean, status: String): Pair<Boolean, String> {
        val fields = JSONObject().apply {
            put("approved", bVal(approved))
            put("status", sVal(status))
            put("updatedAt", iVal(System.currentTimeMillis()))
        }
        return patchDocSync(context, "users/$uid", fields, listOf("approved", "status", "updatedAt"))
    }

    fun deleteDocSync(context: Context, docPath: String, retried: Boolean = false): Pair<Boolean, String> {
        var conn: HttpURLConnection? = null
        return try {
            val token = AdminAuthStore.getFreshTokenSync(context, forceRefresh = retried)
            if (token.isBlank()) return false to "Session expired"
            conn = (URL("$BASE_DOCS/$docPath").openConnection() as HttpURLConnection).apply {
                requestMethod = "DELETE"
                connectTimeout = 9_000
                readTimeout = 10_000
                setRequestProperty("Authorization", "Bearer $token")
            }
            val code = conn.responseCode
            if ((code == 401 || code == 403) && !retried) {
                conn.disconnect()
                return deleteDocSync(context, docPath, retried = true)
            }
            if (code in 200..299 || code == 404) true to "Deleted" else false to "HTTP $code"
        } catch (e: Exception) {
            false to (e.message ?: "Delete failed")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    fun markInboxReadSync(context: Context, inboxId: String, read: Boolean): Pair<Boolean, String> {
        val fields = JSONObject().put("read", bVal(read))
        return patchDocSync(context, "inbox/$inboxId", fields, listOf("read"))
    }

    fun sendNotificationSync(
        context: Context,
        title: String,
        message: String,
        imageUrl: String = "",
        soundUrl: String = "",
        phoneNumber: String = "",
        actionTarget: String = "home",
        actionLabel: String = ""
    ): Pair<Boolean, String> {
        if (title.isBlank() && message.isBlank()) return false to "Enter a title or message."
        if (!isSafeHttpUrl(imageUrl) || !isSafeHttpUrl(soundUrl)) return false to "Invalid image or sound URL."

        val nowMs = System.currentTimeMillis()
        val fields = JSONObject().apply {
            put("title", sVal(title.trim().ifBlank { "Message from Jay 💖" }))
            put("message", sVal(message.trim()))
            put("imageUrl", sVal(imageUrl.trim()))
            put("soundUrl", sVal(soundUrl.trim()))
            put("phoneNumber", sVal(phoneNumber.trim()))
            put("seen", bVal(false))
            put("delivered", bVal(false))
            put("createdAt", iVal(nowMs))
            put("dateIso", sVal(nowIsoUtc()))
            if (actionLabel.isNotBlank()) {
                val btnArr = JSONArray().put(
                    JSONObject().apply {
                        put("mapValue", JSONObject().put("fields", JSONObject().apply {
                            put("label", sVal(actionLabel.trim()))
                            put("action", sVal(actionTarget.trim()))
                        }))
                    }
                )
                put("buttonItems", JSONObject().put("arrayValue", JSONObject().put("values", btnArr)))
            }
        }
        return postDocSync(context, "notifications", fields)
    }

    fun sendOverlaySync(
        context: Context,
        title: String,
        message: String,
        theme: String,
        fontStyle: String,
        imageUrl: String = "",
        soundUrl: String = "",
        phoneNumber: String = "",
        includeCallButton: Boolean = true
    ): Pair<Boolean, String> {
        if (title.isBlank() && message.isBlank()) return false to "Enter an overlay title or message."
        if (!isSafeHttpUrl(imageUrl) || !isSafeHttpUrl(soundUrl)) return false to "Invalid image or sound URL."

        // Deactivate older active overlays first so Kashish sees the latest popup cleanly
        _snapshot.value.overlays.filter { it.active && !it.dismissed }.forEach { old ->
            patchDocSync(
                context,
                "overlays/${old.id}",
                JSONObject().put("active", bVal(false)).put("dismissed", bVal(true)),
                listOf("active", "dismissed")
            )
        }

        val nowMs = System.currentTimeMillis()
        val buttons = JSONArray().apply {
            if (includeCallButton && phoneNumber.isNotBlank()) {
                put(JSONObject().put("mapValue", JSONObject().put("fields", JSONObject().apply {
                    put("label", sVal("Call Right Now 📞"))
                    put("action", sVal("call"))
                })))
            }
            put(JSONObject().put("mapValue", JSONObject().put("fields", JSONObject().apply {
                put("label", sVal("Open App 💖"))
                put("action", sVal("open"))
            })))
        }

        val fields = JSONObject().apply {
            put("title", sVal(title.trim().ifBlank { "Thinking of You 💖" }))
            put("message", sVal(message.trim()))
            put("theme", sVal(theme))
            put("popupColor", sVal(theme))
            put("fontStyle", sVal(fontStyle))
            put("imageUrl", sVal(imageUrl.trim()))
            put("soundUrl", sVal(soundUrl.trim()))
            put("phoneNumber", sVal(phoneNumber.trim()))
            put("active", bVal(true))
            put("dismissed", bVal(false))
            put("createdAt", iVal(nowMs))
            put("dateIso", sVal(nowIsoUtc()))
            put("buttonItems", JSONObject().put("arrayValue", JSONObject().put("values", buttons)))
        }
        return postDocSync(context, "overlays", fields)
    }

    fun saveContentConfigSync(context: Context, content: AdminContentConfig): Pair<Boolean, String> {
        if (!isSafeHttpUrl(content.lockPhotoUrl) || !isSafeHttpUrl(content.secretLetterMusicUrl)) {
            return false to "URLs must start with https:// or http://"
        }
        val fields = JSONObject().apply {
            put("name", sVal(content.name.trim().ifBlank { "Kashish" }))
            put("birthday", sVal(content.birthday.trim()))
            put("favouriteSong", sVal(content.favouriteSong.trim()))
            put("favouriteColour", sVal(content.favouriteColour.trim()))
            put("homeMessage", sVal(content.homeMessage.trim()))
            put("personalMessage", sVal(content.personalMessage.trim()))
            put("lockPhotoUrl", sVal(content.lockPhotoUrl.trim()))
            put("passwordHint", sVal(content.passwordHint.trim()))
            put("entryPassword", sVal(content.entryPassword.trim()))
            put("secretLetterMusicUrl", sVal(content.secretLetterMusicUrl.trim()))
            put("callPhoneNumber", sVal(content.callPhoneNumber.trim()))
            put("updatedAt", iVal(System.currentTimeMillis()))
        }
        val mask = listOf(
            "name", "birthday", "favouriteSong", "favouriteColour",
            "homeMessage", "personalMessage", "lockPhotoUrl", "passwordHint",
            "entryPassword", "secretLetterMusicUrl", "callPhoneNumber", "updatedAt"
        )
        return patchDocSync(context, "content/main", fields, mask)
    }

    fun saveAppControlConfigSync(context: Context, control: AdminAppControlConfig): Pair<Boolean, String> {
        if (!isSafeHttpUrl(control.maintenanceLinkUrl) || !isSafeHttpUrl(control.apkDownloadUrl)) {
            return false to "Download/maintenance URLs must start with https://"
        }
        val featuresFields = JSONObject().apply {
            put("games", bVal(control.games))
            put("gallery", bVal(control.gallery))
            put("secretLetter", bVal(control.secretLetter))
            put("nameGame", bVal(control.nameGame))
            put("theme", bVal(control.theme))
            put("music", bVal(control.music))
            put("countdown", bVal(control.countdown))
            put("galleryUpload", bVal(control.galleryUpload))
            put("hug", bVal(control.hug))
            put("call", bVal(control.call))
            put("voiceNote", bVal(control.voiceNote))
        }
        val fields = JSONObject().apply {
            put("features", JSONObject().put("mapValue", JSONObject().put("fields", featuresFields)))
            put("maintenanceMode", bVal(control.maintenanceMode))
            put("maintenanceMessage", sVal(control.maintenanceMessage.trim()))
            put("maintenanceLinkUrl", sVal(control.maintenanceLinkUrl.trim()))
            put("forceLock", bVal(control.forceLock))
            put("musicEnabled", bVal(control.musicEnabled))
            put("musicUrl", sVal(control.musicUrl.trim()))
            put("musicVolume", dVal(control.musicVolume.coerceIn(0.0, 1.0)))
            put("musicSessionId", sVal(control.musicSessionId.trim()))
            put("apkUpdateRequired", bVal(control.apkUpdateRequired))
            put("apkLatestVersion", sVal(control.apkLatestVersion.trim()))
            put("apkDownloadUrl", sVal(control.apkDownloadUrl.trim()))
            put("apkUpdateTitle", sVal(control.apkUpdateTitle.trim()))
            put("apkUpdateNotes", sVal(control.apkUpdateNotes.trim()))
            put("cloudinaryCloudName", sVal(control.cloudinaryCloudName.trim()))
            put("cloudinaryUploadPreset", sVal(control.cloudinaryUploadPreset.trim()))
            put("cloudinaryGalleryFolder", sVal(control.cloudinaryGalleryFolder.trim()))
            put("updatedAt", iVal(System.currentTimeMillis()))
        }
        val mask = listOf(
            "features", "maintenanceMode", "maintenanceMessage", "maintenanceLinkUrl",
            "forceLock", "musicEnabled", "musicUrl", "musicVolume", "musicSessionId",
            "apkUpdateRequired", "apkLatestVersion", "apkDownloadUrl", "apkUpdateTitle",
            "apkUpdateNotes", "cloudinaryCloudName", "cloudinaryUploadPreset",
            "cloudinaryGalleryFolder", "updatedAt"
        )
        return patchDocSync(context, "settings/config", fields, mask)
    }

    fun addMediaByUrlSync(
        context: Context,
        name: String,
        url: String,
        category: String,
        setAsHomeLock: Boolean = false
    ): Pair<Boolean, String> {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank() || !isSafeHttpUrl(cleanUrl)) return false to "Please enter a valid https:// image URL."
        val fields = JSONObject().apply {
            put("name", sVal(name.trim().ifBlank { "Memory" }))
            put("url", sVal(cleanUrl))
            put("category", sVal(category))
            put("mediaType", sVal("image"))
            put("createdAt", iVal(System.currentTimeMillis()))
            put("uploadedBy", sVal(AdminAuthStore.AUTHORIZED_ADMIN_EMAIL))
        }
        val res = postDocSync(context, "media", fields)
        if (res.first && (setAsHomeLock || category == "Home photo")) {
            patchDocSync(context, "content/main", JSONObject().put("lockPhotoUrl", sVal(cleanUrl)), listOf("lockPhotoUrl"))
        }
        return res
    }

    fun uploadImageUriToCloudinaryAndSaveSync(
        context: Context,
        uri: Uri,
        name: String,
        category: String
    ): Pair<Boolean, String> {
        val bytes = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (_: Exception) {
            null
        } ?: return false to "Unable to read selected image."

        val ctrl = _snapshot.value.control
        val cloudName = ctrl.cloudinaryCloudName.ifBlank { "dsfcu9y1h" }
        val uploadPreset = ctrl.cloudinaryUploadPreset.trim()
        val folder = ctrl.cloudinaryGalleryFolder.ifBlank { "kashish-memories" }

        if (uploadPreset.isNotBlank()) {
            val uploadedUrl = uploadBytesToCloudinary(bytes, cloudName, uploadPreset, folder)
            if (uploadedUrl != null) {
                return addMediaByUrlSync(context, name, uploadedUrl, category, setAsHomeLock = category == "Home photo")
            }
        }
        return false to "Configure your Cloudinary unsigned upload preset in Settings & Rules (or add image by URL)."
    }

    fun updateMediaItemSync(context: Context, id: String, name: String, category: String, url: String): Pair<Boolean, String> {
        val fields = JSONObject().apply {
            put("name", sVal(name.trim()))
            put("category", sVal(category))
        }
        val res = patchDocSync(context, "media/$id", fields, listOf("name", "category"))
        if (res.first && category == "Home photo" && url.isNotBlank()) {
            patchDocSync(context, "content/main", JSONObject().put("lockPhotoUrl", sVal(url)), listOf("lockPhotoUrl"))
        }
        return res
    }

    fun setHomeLockPhotoSync(context: Context, url: String): Pair<Boolean, String> {
        if (!isSafeHttpUrl(url)) return false to "Invalid URL"
        return patchDocSync(context, "content/main", JSONObject().put("lockPhotoUrl", sVal(url.trim())), listOf("lockPhotoUrl"))
    }

    /**
     * Resolves `firestore-chunked://<chunkGroupId>` or `data:...;base64,...` assets stored by Kashishhh User APK
     * (used for Inbox photos & voice notes that used chunked Firestore fallback).
     */
    fun resolveChunkedAssetBytesSync(context: Context, rawUrl: String): ByteArray? {
        val ref = rawUrl.trim()
        if (ref.isEmpty()) return null
        chunkedCache[ref]?.let { return it }

        if (ref.startsWith("data:", ignoreCase = true) && ref.contains(";base64,")) {
            return try {
                val decoded = Base64.decode(ref.substringAfter(";base64,"), Base64.DEFAULT)
                if (chunkedCache.size > 32) chunkedCache.clear()
                chunkedCache[ref] = decoded
                decoded
            } catch (_: Exception) {
                null
            }
        }
        if (!ref.startsWith("firestore-chunked://")) return null

        val chunkGroupId = ref.removePrefix("firestore-chunked://").trim()
        if (chunkGroupId.isEmpty()) return null
        val token = AdminAuthStore.getFreshTokenSync(context)
        if (token.isBlank()) return null

        var conn: HttpURLConnection? = null
        return try {
            val query = JSONObject().put("structuredQuery", JSONObject().apply {
                put("from", JSONArray().put(JSONObject().put("collectionId", "media")))
                put("where", JSONObject().put("fieldFilter", JSONObject().apply {
                    put("field", JSONObject().put("fieldPath", "chunkGroupId"))
                    put("op", "EQUAL")
                    put("value", sVal(chunkGroupId))
                }))
                put("limit", 60)
            })
            conn = (URL("$BASE_DOCS:runQuery").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 15_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $token")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(query.toString())
                it.flush()
            }
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONArray(body)
            val chunks = mutableListOf<Pair<Int, String>>()
            for (i in 0 until arr.length()) {
                val doc = arr.optJSONObject(i)?.optJSONObject("document") ?: continue
                val fields = doc.optJSONObject("fields") ?: continue
                val idx = fields.optJSONObject("chunkIndex")?.optString("integerValue")?.toIntOrNull() ?: i
                val data = fields.optJSONObject("data")?.optString("stringValue", "").orEmpty()
                if (data.isNotEmpty()) chunks.add(idx to data)
            }
            if (chunks.isEmpty()) return null
            val joined = chunks.sortedBy { it.first }.joinToString("") { it.second }
            val payloadB64 = if (joined.contains(";base64,")) joined.substringAfter(";base64,") else joined
            val decoded = Base64.decode(payloadB64, Base64.DEFAULT)
            if (chunkedCache.size > 32) chunkedCache.clear()
            chunkedCache[ref] = decoded
            decoded
        } catch (_: Exception) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    // ---- Low-level Firestore REST Helpers ----

    private fun uploadBytesToCloudinary(
        bytes: ByteArray,
        cloudName: String,
        uploadPreset: String,
        folder: String
    ): String? {
        var conn: HttpURLConnection? = null
        return try {
            val boundary = "----KAdminBoundary${UUID.randomUUID().toString().replace("-", "")}"
            val url = URL("https://api.cloudinary.com/v1_1/$cloudName/image/upload")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            }
            DataOutputStream(conn.outputStream).use { out ->
                fun writeField(k: String, v: String) {
                    out.writeBytes("--$boundary\r\n")
                    out.writeBytes("Content-Disposition: form-data; name=\"$k\"\r\n\r\n")
                    out.write(v.toByteArray(Charsets.UTF_8))
                    out.writeBytes("\r\n")
                }
                writeField("upload_preset", uploadPreset)
                writeField("folder", folder)
                out.writeBytes("--$boundary\r\n")
                out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"upload.jpg\"\r\n")
                out.writeBytes("Content-Type: image/jpeg\r\n\r\n")
                out.write(bytes)
                out.writeBytes("\r\n--$boundary--\r\n")
                out.flush()
            }
            if (conn.responseCode in 200..299) {
                val resp = conn.inputStream.bufferedReader().use { it.readText() }
                JSONObject(resp).optString("secure_url", "").takeIf { it.isNotBlank() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun fetchDocSync(context: Context, docPath: String, retried: Boolean = false): JSONObject {
        var conn: HttpURLConnection? = null
        return try {
            val token = AdminAuthStore.getFreshTokenSync(context, forceRefresh = retried)
            if (token.isBlank()) return JSONObject()
            conn = (URL("$BASE_DOCS/$docPath").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Authorization", "Bearer $token")
            }
            val code = conn.responseCode
            if ((code == 401 || code == 403) && !retried) {
                conn.disconnect()
                return fetchDocSync(context, docPath, retried = true)
            }
            if (code in 200..299) {
                val raw = conn.inputStream.bufferedReader().use { it.readText() }
                val fields = JSONObject(raw).optJSONObject("fields") ?: return JSONObject()
                firestoreMapToPlain(fields)
            } else {
                JSONObject()
            }
        } catch (_: Exception) {
            JSONObject()
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun listCollectionSync(
        context: Context,
        collection: String,
        pageSize: Int,
        retried: Boolean = false
    ): List<Pair<String, JSONObject>> {
        var conn: HttpURLConnection? = null
        return try {
            val token = AdminAuthStore.getFreshTokenSync(context, forceRefresh = retried)
            if (token.isBlank()) return emptyList()
            conn = (URL("$BASE_DOCS/$collection?pageSize=$pageSize").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 9_000
                readTimeout = 10_000
                setRequestProperty("Authorization", "Bearer $token")
            }
            val code = conn.responseCode
            if ((code == 401 || code == 403) && !retried) {
                conn.disconnect()
                return listCollectionSync(context, collection, pageSize, retried = true)
            }
            if (code !in 200..299) return emptyList()
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val docs = JSONObject(raw).optJSONArray("documents") ?: return emptyList()
            val out = mutableListOf<Pair<String, JSONObject>>()
            for (i in 0 until docs.length()) {
                val doc = docs.optJSONObject(i) ?: continue
                val id = doc.optString("name", "").substringAfterLast('/')
                val fields = doc.optJSONObject("fields") ?: JSONObject()
                if (id.isNotBlank()) out.add(id to firestoreMapToPlain(fields))
            }
            out
        } catch (_: Exception) {
            emptyList()
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun queryCollectionOrderedSync(
        context: Context,
        collection: String,
        orderByField: String,
        limit: Int,
        retried: Boolean = false
    ): List<Pair<String, JSONObject>> {
        var conn: HttpURLConnection? = null
        return try {
            val token = AdminAuthStore.getFreshTokenSync(context, forceRefresh = retried)
            if (token.isBlank()) return emptyList()
            val query = JSONObject().put("structuredQuery", JSONObject().apply {
                put("from", JSONArray().put(JSONObject().put("collectionId", collection)))
                put("orderBy", JSONArray().put(JSONObject().apply {
                    put("field", JSONObject().put("fieldPath", orderByField))
                    put("direction", "DESCENDING")
                }))
                put("limit", limit)
            })
            conn = (URL("$BASE_DOCS:runQuery").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 9_000
                readTimeout = 10_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $token")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(query.toString())
                it.flush()
            }
            val code = conn.responseCode
            if ((code == 401 || code == 403) && !retried) {
                conn.disconnect()
                return queryCollectionOrderedSync(context, collection, orderByField, limit, retried = true)
            }
            if (code !in 200..299) {
                return listCollectionSync(context, collection, limit)
            }
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            val out = mutableListOf<Pair<String, JSONObject>>()
            for (i in 0 until arr.length()) {
                val doc = arr.optJSONObject(i)?.optJSONObject("document") ?: continue
                val id = doc.optString("name", "").substringAfterLast('/')
                val fields = doc.optJSONObject("fields") ?: JSONObject()
                if (id.isNotBlank()) out.add(id to firestoreMapToPlain(fields))
            }
            out
        } catch (_: Exception) {
            listCollectionSync(context, collection, limit)
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun postDocSync(
        context: Context,
        collection: String,
        fields: JSONObject,
        retried: Boolean = false
    ): Pair<Boolean, String> {
        var conn: HttpURLConnection? = null
        return try {
            val token = AdminAuthStore.getFreshTokenSync(context, forceRefresh = retried)
            if (token.isBlank()) return false to "Session expired"
            conn = (URL("$BASE_DOCS/$collection").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 9_000
                readTimeout = 12_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $token")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(JSONObject().put("fields", fields).toString())
                it.flush()
            }
            val code = conn.responseCode
            if ((code == 401 || code == 403) && !retried) {
                conn.disconnect()
                return postDocSync(context, collection, fields, retried = true)
            }
            if (code in 200..299) true to "Saved" else false to "HTTP $code"
        } catch (e: Exception) {
            false to (e.message ?: "Network error")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun patchDocSync(
        context: Context,
        docPath: String,
        fields: JSONObject,
        maskPaths: List<String>,
        retried: Boolean = false
    ): Pair<Boolean, String> {
        var conn: HttpURLConnection? = null
        return try {
            val token = AdminAuthStore.getFreshTokenSync(context, forceRefresh = retried)
            if (token.isBlank()) return false to "Session expired"
            val queryParams = maskPaths.joinToString("&") { "updateMask.fieldPaths=$it" }
            val fullUrl = if (queryParams.isNotEmpty()) "$BASE_DOCS/$docPath?$queryParams" else "$BASE_DOCS/$docPath"
            conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                connectTimeout = 9_000
                readTimeout = 12_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $token")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(JSONObject().put("fields", fields).toString())
                it.flush()
            }
            val code = conn.responseCode
            if ((code == 401 || code == 403) && !retried) {
                conn.disconnect()
                return patchDocSync(context, docPath, fields, maskPaths, retried = true)
            }
            if (code in 200..299) true to "Updated" else false to "HTTP $code"
        } catch (e: Exception) {
            false to (e.message ?: "Network error")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun firestoreMapToPlain(fields: JSONObject): JSONObject {
        val out = JSONObject()
        val keys = fields.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val vObj = fields.optJSONObject(k) ?: continue
            out.put(k, decodeFirestoreValue(vObj))
        }
        return out
    }

    private fun decodeFirestoreValue(v: JSONObject): Any {
        return when {
            v.has("stringValue") -> v.optString("stringValue", "")
            v.has("booleanValue") -> v.optBoolean("booleanValue", false)
            v.has("integerValue") -> v.optString("integerValue", "0").toLongOrNull() ?: 0L
            v.has("doubleValue") -> v.optDouble("doubleValue", 0.0)
            v.has("timestampValue") -> v.optString("timestampValue", "")
            v.has("mapValue") -> {
                val f = v.optJSONObject("mapValue")?.optJSONObject("fields") ?: JSONObject()
                firestoreMapToPlain(f)
            }
            v.has("arrayValue") -> {
                val vals = v.optJSONObject("arrayValue")?.optJSONArray("values") ?: JSONArray()
                val arr = JSONArray()
                for (i in 0 until vals.length()) {
                    vals.optJSONObject(i)?.let { arr.put(decodeFirestoreValue(it)) }
                }
                arr
            }
            else -> ""
        }
    }
}
