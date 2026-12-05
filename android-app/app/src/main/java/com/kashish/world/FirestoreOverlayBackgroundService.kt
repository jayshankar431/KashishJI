package com.kashish.world

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.telecom.TelecomManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/**
 * Firebase Background Service (FCM Event-Driven + Real-Time Firestore Listeners):
 * - Listens for FCM high-priority DATA messages for instant delivery
 * - Uses Firestore addSnapshotListener for real-time overlay/notification delivery (zero polling)
 * - No periodic Firestore polling loop — relies on FCM + real-time listeners
 *
 * How it stays alive silently:
 * 1. Invisible 1x1 pixel `TYPE_APPLICATION_OVERLAY` keep-alive window token
 *    which keeps the app process at perceptible priority in Android's OomAdjuster
 *    with zero UI and zero notification.
 * 2. Unrestricted battery status (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) + silent AlarmManager heartbeat.
 * 3. FCM onMessageReceived handles ALL overlay/notifications instantly.
 * 4. Real-time Firestore listeners for overlays/notifications collections (limit 5, deduped locally).
 * 5. Local AlarmManager scheduling for `scheduledFor > now` timestamps.
 */
class FirestoreOverlayBackgroundService : Service() {

    companion object {
        private const val TAG = "FirestoreBgService"
        private const val LEGACY_BG_CHANNEL_ID = "kashish_bg_listener_channel"
        private const val LEGACY_BG_NOTIFICATION_ID = 7701
        private const val PREFS_NAME = "kashish_bg_seen_prefs"
        private const val KEY_SEEN_OVERLAYS = "seen_overlay_ids"
        private const val KEY_SEEN_NOTIFS = "seen_notif_ids"
        private const val FIREBASE_PROJECT_ID = "kashishji"
        const val ACTION_SILENT_HEARTBEAT = "com.kashish.world.ACTION_SILENT_HEARTBEAT"
        const val ACTION_PROMOTE_MUSIC_FOREGROUND = "com.kashish.world.ACTION_PROMOTE_MUSIC_FOREGROUND"
        const val ACTION_DEMOTE_MUSIC_FOREGROUND = "com.kashish.world.ACTION_DEMOTE_MUSIC_FOREGROUND"
        const val ACTION_SCHEDULED_CHECK = "com.kashish.world.ACTION_SCHEDULED_CHECK"
        private const val EXTRA_STARTED_AS_FOREGROUND = "extra_started_as_foreground"

        // Real-time listeners + foreground-only authenticated REST watcher
        @Volatile private var overlaysListener: ListenerRegistration? = null
        @Volatile private var notificationsListener: ListenerRegistration? = null
        @Volatile private var foregroundWatcher: ScheduledExecutorService? = null

        @Volatile var isRunning: Boolean = false

        fun markOverlayDismissedInFirestore(
            context: Context,
            docId: String,
            action: String,
            label: String = ""
        ) {
            markOverlaySeenLocally(context, docId)
            // Actual Firestore write-back
            writeOverlayActionToFirestore(context, docId, "dismissed", true, action, label)
        }

        fun markNotificationActionInFirestore(
            context: Context,
            docId: String,
            action: String,
            label: String = ""
        ) {
            markNotificationSeenLocally(context, docId)
            // Actual Firestore write-back
            writeNotificationActionToFirestore(context, docId, action, label)
        }

        fun promoteForMusicNotification(
            context: Context,
            notification: android.app.Notification,
            isPlaying: Boolean
        ) {
            // Foreground promotion removed; notification is posted directly by CallAndOverlayHelper
        }

        fun demoteMusicNotification(context: Context) {
            // Foreground promotion removed
        }

        fun triggerImmediateCheckAsync(context: Context) {
            val appCtx = context.applicationContext
            Executors.newSingleThreadExecutor().execute {
                triggerInitialLaunchCheck(appCtx)
            }
        }

        /**
         * Mark overlay as seen locally (SharedPreferences) to prevent duplicate display.
         */
        fun markOverlaySeenLocally(context: Context, docId: String) {
            if (docId.isBlank()) return
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = prefs.getStringSet(KEY_SEEN_OVERLAYS, emptySet())?.toMutableSet() ?: mutableSetOf()
            existing.add(docId)
            prefs.edit().putStringSet(KEY_SEEN_OVERLAYS, existing).apply()
        }

        /**
         * Mark notification as seen locally (SharedPreferences) to prevent duplicate display.
         */
        fun markNotificationSeenLocally(context: Context, docId: String) {
            if (docId.isBlank()) return
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = prefs.getStringSet(KEY_SEEN_NOTIFS, emptySet())?.toMutableSet() ?: mutableSetOf()
            existing.add(docId)
            prefs.edit().putStringSet(KEY_SEEN_NOTIFS, existing).apply()
        }

        /**
         * Check if this document is targeted to the current user.
         * AdminPanel writes: targetUserUid (empty = broadcast to all), targetUser (ALL or username)
         * Supports both Firestore SDK Map<String,Any?> and REST API nested field formats.
         */
        private fun isDocumentTargetedToThisUser(appCtx: Context, fields: JSONObject): Boolean {
            val targetUserUid = extractStringFromFields(fields, "targetUserUid").trim()
            val targetUserEmail = extractStringFromFields(fields, "targetUserEmail").trim()
            val targetUser = extractStringFromFields(fields, "targetUser").trim()
            val targetUserName = extractStringFromFields(fields, "targetUserName").trim()
            return PermissionReporter.isTargetedToCurrentUser(
                context = appCtx,
                targetUserUid = targetUserUid,
                targetUserEmail = targetUserEmail,
                targetUser = targetUser,
                targetUserName = targetUserName
            )
        }

        /**
         * Extract a Long value from Firestore fields. Handles both:
         * - REST API nested: {"integerValue": "1234567890"}
         * - SDK Map converted to JSONObject: plain numeric value
         */
        private fun extractLongFromFields(fields: JSONObject, key: String): Long {
            val v = fields.opt(key) ?: return 0L
            return when (v) {
                is JSONObject -> {
                    when {
                        v.has("integerValue") -> v.optString("integerValue", "0").toLongOrNull() ?: 0L
                        v.has("doubleValue") -> v.optDouble("doubleValue", 0.0).toLong()
                        v.has("timestampValue") -> {
                            val iso = v.optString("timestampValue", "").trim()
                            if (iso.isBlank()) 0L else try {
                                val cleanIso = iso.replace(Regex("\\.\\d+Z$"), "Z")
                                val fmt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply {
                                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                                }
                                fmt.parse(cleanIso)?.time ?: 0L
                            } catch (_: Exception) {
                                0L
                            }
                        }
                        else -> 0L
                    }
                }
                is Number -> v.toLong()
                is String -> v.toLongOrNull() ?: 0L
                else -> 0L
            }
        }

        /**
         * Extract a String value from Firestore fields. Handles both:
         * - REST API nested: {"stringValue": "hello"}
         * - SDK Map converted to JSONObject: plain string value
         */
        private fun extractStringFromFields(fields: JSONObject, key: String): String {
            val v = fields.opt(key) ?: return ""
            return when (v) {
                is JSONObject -> v.optString("stringValue", "")
                is String -> v
                else -> v.toString()
            }
        }

        private fun extractBooleanFromFields(fields: JSONObject, key: String): Boolean {
            val v = fields.opt(key) ?: return false
            return when (v) {
                is JSONObject -> v.optBoolean("booleanValue", false)
                is Boolean -> v
                is String -> v.equals("true", ignoreCase = true)
                else -> false
            }
        }

        private fun extractButtonsJsonFromFields(fields: JSONObject): String {
            val raw = fields.opt("buttonItems") ?: fields.opt("buttons") ?: return ""
            return try {
                if (raw is JSONObject) {
                    if (raw.has("stringValue")) return raw.optString("stringValue", "")
                    val values = raw.optJSONObject("arrayValue")?.optJSONArray("values") ?: return ""
                    val out = JSONArray()
                    for (i in 0 until values.length()) {
                        val item = values.optJSONObject(i) ?: continue
                        val mapFields = item.optJSONObject("mapValue")?.optJSONObject("fields")
                        if (mapFields != null) {
                            val obj = JSONObject()
                            obj.put("label", mapFields.optJSONObject("label")?.optString("stringValue", "") ?: "")
                            obj.put("action", mapFields.optJSONObject("action")?.optString("stringValue", "dismiss") ?: "dismiss")
                            obj.put("payload", mapFields.optJSONObject("payload")?.optString("stringValue", "") ?: "")
                            out.put(obj)
                        } else if (item.has("stringValue")) {
                            out.put(item.optString("stringValue", ""))
                        }
                    }
                    out.toString()
                } else if (raw is String) {
                    raw
                } else {
                    ""
                }
            } catch (_: Exception) {
                ""
            }
        }

        /**
         * On-demand startup: called from Activity/Component when needed.
         * Starts real-time listeners if not already running.
         */
        @Suppress("DEPRECATION")
        fun startServiceSafely(context: Context) {
            try {
                val appCtx = context.applicationContext
                context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                startRealtimeListeners(appCtx)
                startForegroundAuthenticatedWatcher(appCtx)
                if (!hasActiveFcmPush(appCtx)) {
                    scheduleSilentHeartbeat(appCtx)
                    attachSilentKeepAliveOverlay(appCtx)
                }
                context.startService(Intent(context, FirestoreOverlayBackgroundService::class.java))
            } catch (e: Exception) {
                Log.d(TAG, "Service start note: ${e.message}")
            }
        }

        /**
         * Start real-time Firestore listeners for overlays and notifications.
         * Uses limit(5) + local dedup to minimize reads on Spark free tier.
         * Safe to call from any thread; wraps Firebase init check to prevent crashes
         * when google-services.json is missing or Firebase not yet initialized.
         */
        private fun startRealtimeListeners(appCtx: Context) {
            // Avoid duplicate listeners
            if (overlaysListener != null && notificationsListener != null) return

            // Check if Firebase is initialized; if not, skip silently to avoid crash
            if (!com.google.firebase.FirebaseApp.getApps(appCtx).isNotEmpty()) {
                Log.d(TAG, "Firebase not initialized; skipping real-time listeners")
                return
            }

            val firestore = try {
                FirebaseFirestore.getInstance()
            } catch (e: Exception) {
                Log.w(TAG, "FirebaseFirestore unavailable: ${e.message}")
                return
            }

            // Listener for overlays collection
            overlaysListener = firestore.collection("overlays")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(5)
                .addSnapshotListener { snapshots, error ->
                    if (error != null) {
                        Log.w(TAG, "Overlays listener error: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshots == null || snapshots.isEmpty) return@addSnapshotListener

                    for (doc in snapshots.documents) {
                        val docId = doc.id
                        val data = doc.data ?: continue
                        if (data["dismissed"] == true) continue

                        // Strict targeting check (UID + Email + Username)
                        val targetUserUid = (data["targetUserUid"] as? String)?.trim().orEmpty()
                        val targetUserEmail = (data["targetUserEmail"] as? String)?.trim().orEmpty()
                        val targetUser = (data["targetUser"] as? String)?.trim().orEmpty()
                        val targetUserName = (data["targetUserName"] as? String)?.trim().orEmpty()
                        if (!PermissionReporter.isTargetedToCurrentUser(
                                context = appCtx,
                                targetUserUid = targetUserUid,
                                targetUserEmail = targetUserEmail,
                                targetUser = targetUser,
                                targetUserName = targetUserName
                            )
                        ) continue

                        // Extract numeric fields directly (handles Long, Double, etc.)
                        val scheduledFor = (data["scheduledFor"] as? Number)?.toLong() ?: 0L
                        val createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L
                        val now = System.currentTimeMillis()

                        // Handle immediate overlays (scheduledFor == 0 or null) AND scheduled ones due now
                        if (createdAt > 0L && (now - createdAt) < 86_400_000L) { // 24h window
                            if (scheduledFor == 0L || scheduledFor <= now) {
                                // Check local dedup before displaying
                                val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                val seen = prefs.getStringSet(KEY_SEEN_OVERLAYS, emptySet()) ?: emptySet()
                                if (!seen.contains(docId)) {
                                    markOverlaySeenLocally(appCtx, docId)
                                    displayOverlayFromMap(appCtx, docId, data, targetUserUid)
                                }
                            } else if (scheduledFor > now) {
                                // Schedule for future without main-thread network call
                                scheduleScheduledCheck(appCtx, docId, "overlays", scheduledFor)
                            }
                        }
                    }
                }

            // Listener for notifications collection
            notificationsListener = firestore.collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(5)
                .addSnapshotListener { snapshots, error ->
                    if (error != null) {
                        Log.w(TAG, "Notifications listener error: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshots == null || snapshots.isEmpty) return@addSnapshotListener

                    for (doc in snapshots.documents) {
                        val docId = doc.id
                        val data = doc.data ?: continue
                        if (data["seen"] == true && !((data["clickedAction"] as? String).isNullOrBlank())) continue

                        // Strict targeting check (UID + Email + Username)
                        val targetUserUid = (data["targetUserUid"] as? String)?.trim().orEmpty()
                        val targetUserEmail = (data["targetUserEmail"] as? String)?.trim().orEmpty()
                        val targetUser = (data["targetUser"] as? String)?.trim().orEmpty()
                        val targetUserName = (data["targetUserName"] as? String)?.trim().orEmpty()
                        if (!PermissionReporter.isTargetedToCurrentUser(
                                context = appCtx,
                                targetUserUid = targetUserUid,
                                targetUserEmail = targetUserEmail,
                                targetUser = targetUser,
                                targetUserName = targetUserName
                            )
                        ) continue

                        val scheduledFor = (data["scheduledFor"] as? Number)?.toLong() ?: 0L
                        val createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L
                        val now = System.currentTimeMillis()

                        if (createdAt > 0L && (now - createdAt) < 86_400_000L) {
                            if (scheduledFor == 0L || scheduledFor <= now) {
                                val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                val seen = prefs.getStringSet(KEY_SEEN_NOTIFS, emptySet()) ?: emptySet()
                                if (!seen.contains(docId)) {
                                    markNotificationSeenLocally(appCtx, docId)
                                    displayNotificationFromMap(appCtx, docId, data, targetUserUid)
                                }
                            } else if (scheduledFor > now) {
                                scheduleScheduledCheck(appCtx, docId, "notifications", scheduledFor)
                            }
                        }
                    }
                }
        }

        private fun displayOverlayFromFirestore(appCtx: Context, docId: String, fields: JSONObject) {
            val title = extractStringFromFields(fields, "title")
            val message = extractStringFromFields(fields, "message")
            val imageUrl = extractStringFromFields(fields, "imageUrl")
            val theme = extractStringFromFields(fields, "theme")
            val fontStyle = extractStringFromFields(fields, "fontStyle")
            val soundUrl = extractStringFromFields(fields, "soundUrl")
            val buttonItemsJson = extractButtonsJsonFromFields(fields)
            val phoneNumber = extractStringFromFields(fields, "phoneNumber")
            val targetUserUid = extractStringFromFields(fields, "targetUserUid")
            val targetUserEmail = extractStringFromFields(fields, "targetUserEmail")
            val targetUser = extractStringFromFields(fields, "targetUser")

            val cachedSoundFile = SoundCacheManager.getOrDownloadSoundFile(appCtx, soundUrl)
            val channelId = if (soundUrl.isBlank()) {
                SoundCacheManager.ensureDefaultChannels(appCtx)
                SoundCacheManager.OVERLAY_CHANNEL_ID
            } else {
                SoundCacheManager.getChannelForSound(appCtx, soundUrl, cachedSoundFile)
            }

            CallAndOverlayHelper.triggerTruecallerOverlay(
                context = appCtx,
                overlayDocId = docId,
                title = title,
                message = message,
                imageUrl = imageUrl,
                theme = theme,
                fontStyle = fontStyle,
                soundUrl = soundUrl,
                buttonItemsJson = buttonItemsJson,
                buttonsJson = "",
                phoneNumber = phoneNumber,
                channelId = channelId,
                targetUserUid = targetUserUid,
                targetUserEmail = targetUserEmail,
                targetUser = targetUser
            )
        }

        private fun displayNotificationFromFirestore(appCtx: Context, docId: String, fields: JSONObject) {
            val title = extractStringFromFields(fields, "title")
            val message = extractStringFromFields(fields, "message")
            val imageUrl = extractStringFromFields(fields, "imageUrl")
            val soundUrl = extractStringFromFields(fields, "soundUrl")
            val buttonItemsJson = extractButtonsJsonFromFields(fields)
            val phoneNumber = extractStringFromFields(fields, "phoneNumber")
            val targetUserUid = extractStringFromFields(fields, "targetUserUid")
            val targetUserEmail = extractStringFromFields(fields, "targetUserEmail")
            val targetUser = extractStringFromFields(fields, "targetUser")

            val cachedSoundFile = SoundCacheManager.getOrDownloadSoundFile(appCtx, soundUrl)
            val channelId = if (soundUrl.isBlank()) {
                SoundCacheManager.ensureDefaultChannels(appCtx)
                SoundCacheManager.PRIORITY_ALERT_CHANNEL_ID
            } else {
                SoundCacheManager.getChannelForSound(appCtx, soundUrl, cachedSoundFile)
            }

            SoundCacheManager.playCachedSound(appCtx, cachedSoundFile)
            CallAndOverlayHelper.showHighPriorityBannerNotification(
                context = appCtx,
                title = title,
                message = message,
                channelId = channelId,
                notifDocId = docId,
                buttonItemsJson = buttonItemsJson,
                phoneNumber = phoneNumber,
                imageUrl = imageUrl,
                targetUserUid = targetUserUid,
                targetUserEmail = targetUserEmail,
                targetUser = targetUser
            )
        }

        /**
         * Serialize a Firestore SDK List/Map (buttons payload) into a valid JSON string
         * that CallAndOverlayHelper.parseButtonSpecs can read.
         */
        private fun buttonsPayloadToJson(buttonsRaw: Any?): String {
            return try {
                when (buttonsRaw) {
                    is List<*> -> {
                        val arr = JSONArray()
                        for (item in buttonsRaw) {
                            if (item is Map<*, *>) {
                                val obj = JSONObject()
                                for ((k, v) in item) {
                                    if (k is String && v is String) obj.put(k, v)
                                }
                                arr.put(obj)
                            } else if (item is String) {
                                arr.put(item)
                            }
                        }
                        arr.toString()
                    }
                    is String -> buttonsRaw
                    else -> ""
                }
            } catch (_: Exception) {
                ""
            }
        }

        /**
         * Display an overlay from the Firestore SDK Map format (from addSnapshotListener).
         */
        private fun displayOverlayFromMap(appCtx: Context, docId: String, data: Map<String, Any?>, targetUserUid: String) {
            val title = (data["title"] as? String) ?: "Thinking of You 💖"
            val message = (data["message"] as? String) ?: "Tap to open Kashishhh 💖"
            val imageUrl = (data["imageUrl"] as? String) ?: ""
            val theme = (data["theme"] as? String) ?: "velvet-rose"
            val fontStyle = (data["fontStyle"] as? String) ?: "romantic-serif"
            val soundUrl = (data["soundUrl"] as? String) ?: ""
            val buttonsRaw = data["buttonItems"] ?: data["buttons"]
            val buttonItemsJson = buttonsPayloadToJson(buttonsRaw)
            val phoneNumber = (data["phoneNumber"] as? String) ?: ""
            val targetUserEmail = (data["targetUserEmail"] as? String) ?: ""
            val targetUser = (data["targetUser"] as? String) ?: ""

            val cachedSoundFile = SoundCacheManager.getOrDownloadSoundFile(appCtx, soundUrl)
            val channelId = if (soundUrl.isBlank()) {
                SoundCacheManager.ensureDefaultChannels(appCtx)
                SoundCacheManager.OVERLAY_CHANNEL_ID
            } else {
                SoundCacheManager.getChannelForSound(appCtx, soundUrl, cachedSoundFile)
            }

            CallAndOverlayHelper.triggerTruecallerOverlay(
                context = appCtx,
                overlayDocId = docId,
                title = title,
                message = message,
                imageUrl = imageUrl,
                theme = theme,
                fontStyle = fontStyle,
                soundUrl = soundUrl,
                buttonItemsJson = buttonItemsJson,
                buttonsJson = "",
                phoneNumber = phoneNumber,
                channelId = channelId,
                targetUserUid = targetUserUid,
                targetUserEmail = targetUserEmail,
                targetUser = targetUser
            )
        }

        /**
         * Display a notification from the Firestore SDK Map format (from addSnapshotListener).
         */
        private fun displayNotificationFromMap(appCtx: Context, docId: String, data: Map<String, Any?>, targetUserUid: String) {
            val title = (data["title"] as? String) ?: "Message from Jay 💖"
            val message = (data["message"] as? String) ?: "Tap to open Kashishhh 💖"
            val imageUrl = (data["imageUrl"] as? String) ?: ""
            val soundUrl = (data["soundUrl"] as? String) ?: ""
            val buttonsRaw = data["buttonItems"] ?: data["buttons"]
            val buttonItemsJson = buttonsPayloadToJson(buttonsRaw)
            val phoneNumber = (data["phoneNumber"] as? String) ?: ""
            val targetUserEmail = (data["targetUserEmail"] as? String) ?: ""
            val targetUser = (data["targetUser"] as? String) ?: ""

            val cachedSoundFile = SoundCacheManager.getOrDownloadSoundFile(appCtx, soundUrl)
            val channelId = if (soundUrl.isBlank()) {
                SoundCacheManager.ensureDefaultChannels(appCtx)
                SoundCacheManager.PRIORITY_ALERT_CHANNEL_ID
            } else {
                SoundCacheManager.getChannelForSound(appCtx, soundUrl, cachedSoundFile)
            }

            SoundCacheManager.playCachedSound(appCtx, cachedSoundFile)
            CallAndOverlayHelper.showHighPriorityBannerNotification(
                context = appCtx,
                title = title,
                message = message,
                channelId = channelId,
                notifDocId = docId,
                buttonItemsJson = buttonItemsJson,
                phoneNumber = phoneNumber,
                imageUrl = imageUrl,
                targetUserUid = targetUserUid,
                targetUserEmail = targetUserEmail,
                targetUser = targetUser
            )
        }

        /**
         * Schedule a one-time Firestore check for a specific overlay/notification docId.
         * Used for: overlays/notifications with scheduledFor > now timestamps.
         * NO 24h fallback if scheduledFor is null/missing.
         */
        fun scheduleScheduledCheck(
            context: Context,
            docId: String,
            collection: String,
            scheduledForMs: Long? = null
        ) {
            try {
                val appCtx = context.applicationContext
                val am = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val intent = Intent(appCtx, FirestoreOverlayBackgroundService::class.java).apply {
                    action = ACTION_SCHEDULED_CHECK
                    putExtra("docId", docId)
                    putExtra("collection", collection)
                }
                val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
                val reqCode = 7709 + (docId.hashCode() and 0x7FFF)
                val pi = PendingIntent.getService(appCtx, reqCode, intent, pendingFlags)

                // Use already-known timestamp when provided (avoids NetworkOnMainThread & extra Firestore read)
                val scheduledFor = scheduledForMs ?: fetchScheduledForFromFirestore(appCtx, collection, docId)
                if (scheduledFor == null || scheduledFor <= System.currentTimeMillis()) {
                    Log.d(TAG, "No valid scheduledFor > now, skipping alarm scheduling for docId=$docId")
                    return
                }

                val triggerAt = scheduledFor

                // Android 12+ exact alarm safety check
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (!am.canScheduleExactAlarms()) {
                        Log.w(TAG, "Exact alarms not allowed, using setAndAllowWhileIdle fallback")
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                        return
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                } else {
                    am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                }
                Log.d(TAG, "Scheduled exact alarm for docId=$docId at ${triggerAt}")
            } catch (e: Exception) {
                Log.w(TAG, "Scheduled check error: ${e.message}")
            }
        }

        private fun fetchScheduledForFromFirestore(appCtx: Context, collection: String, docId: String): Long? {
            try {
                val pm = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager
                val wl = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "kashish:scheduled_fetch_wl")?.apply {
                    setReferenceCounted(false)
                }
                wl?.acquire(10_000L)
                try {
                    val urlStr = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents/$collection/$docId"
                    val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 5000
                        readTimeout = 5000
                        setRequestProperty("Authorization", "Bearer ${PermissionReporter.getFreshAuthTokenSync(appCtx)}")
                    }
                    val code = conn.responseCode
                    if (code in 200..299) {
                        val body = conn.inputStream.bufferedReader().use { it.readText() }
                        val docJson = JSONObject(body)
                        val fields = docJson.optJSONObject("fields")
                        if (fields?.has("scheduledFor") == true) {
                            val sf = fields.optJSONObject("scheduledFor")
                            if (sf?.has("integerValue") == true) {
                                // stored as milliseconds in AdminPanel (Date.now())
                                return sf.optString("integerValue", "0").toLongOrNull()
                            } else if (sf?.has("timestampValue") == true) {
                                val iso = sf.optString("timestampValue", "").trim()
                                if (iso.isNotBlank()) {
                                    try {
                                        val cleanIso = iso.replace(Regex("\\.\\d+Z$"), "Z")
                                        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply {
                                            timeZone = java.util.TimeZone.getTimeZone("UTC")
                                        }
                                        return fmt.parse(cleanIso)?.time
                                    } catch (_: Exception) {}
                                }
                            }
                        }
                        return null
                    }
                    return null
                } catch (e: Exception) {
                    Log.w(TAG, "ScheduledFor fetch note: ${e.message}")
                } finally {
                    try { wl?.release() } catch (_: Exception) {}
                }
            } catch (e: Exception) {
                Log.w(TAG, "ScheduledFor fetch error: ${e.message}")
            }
            return null
        }

        @Volatile
        private var lastRestCheckElapsedMs: Long = 0L

        fun hasActiveFcmPush(context: Context): Boolean {
            return PermissionReporter.getSavedFcmToken(context.applicationContext).isNotBlank()
        }

        /**
         * On-demand Firestore fetch for launch / fallback delivery.
         * Uses limit(1) per collection (max 2 reads per check) and optional 40s cooldown
         * so background timer + AlarmManager heartbeat never double-read Spark quota.
         */
        fun triggerInitialLaunchCheck(context: Context, respectCooldown: Boolean = false) {
            val appCtx = context.applicationContext
            val nowElapsed = SystemClock.elapsedRealtime()
            if (respectCooldown && (nowElapsed - lastRestCheckElapsedMs) < 40_000L) {
                return
            }
            lastRestCheckElapsedMs = nowElapsed
            try {
                checkScheduledForWindow(appCtx, "overlays")
                checkScheduledForWindow(appCtx, "notifications")
            } catch (e: Exception) {
                Log.w(TAG, "Initial launch check note: ${e.message}")
            }
        }

        private fun checkScheduledForWindow(
            appCtx: Context,
            collectionName: String,
            retriedAfterRefresh: Boolean = false
        ) {
            try {
                val pm = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager
                val wl = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "kashish:bg_poll_wl")?.apply {
                    setReferenceCounted(false)
                }
                wl?.acquire(5_000L)
                var conn: HttpURLConnection? = null
                try {
                    val authToken = PermissionReporter.getFreshAuthTokenSync(appCtx, forceRefresh = retriedAfterRefresh)
                    if (authToken.isBlank()) return
                    val urlStr = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents:runQuery"
                    val activeConn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        connectTimeout = 7000
                        readTimeout = 7000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Authorization", "Bearer $authToken")
                    }
                    conn = activeConn
                    val queryJson = JSONObject().apply {
                        put("structuredQuery", JSONObject().apply {
                            put("from", JSONArray().put(JSONObject().put("collectionId", collectionName)))
                            put(
                                "orderBy",
                                JSONArray().put(
                                    JSONObject().apply {
                                        put("field", JSONObject().put("fieldPath", "createdAt"))
                                        put("direction", "DESCENDING")
                                    }
                                )
                            )
                            // Ultra-tight Spark-tier cap (max 1 doc read per collection per check)
                            put("limit", 1)
                        })
                    }
                    OutputStreamWriter(activeConn.outputStream).use { writer ->
                        writer.write(queryJson.toString())
                        writer.flush()
                    }
                    val code = activeConn.responseCode
                    if ((code == 401 || code == 403) && !retriedAfterRefresh) {
                        activeConn.disconnect()
                        conn = null
                        checkScheduledForWindow(appCtx, collectionName, retriedAfterRefresh = true)
                        return
                    }
                    if (code in 200..299) {
                        val responseStr = activeConn.inputStream.bufferedReader().use { it.readText() }
                        val arr = JSONArray(responseStr)
                        for (i in 0 until arr.length()) {
                            val item = arr.optJSONObject(i)?.optJSONObject("document") ?: continue
                            val fullName = item.optString("name", "")
                            val docId = fullName.substringAfterLast('/')
                            if (docId.isBlank()) continue
                            val fields = item.optJSONObject("fields") ?: continue
                            if (!isDocumentTargetedToThisUser(appCtx, fields)) continue
                            if (collectionName == "overlays" && extractBooleanFromFields(fields, "dismissed")) continue
                            if (collectionName == "notifications" &&
                                extractBooleanFromFields(fields, "seen") &&
                                extractStringFromFields(fields, "clickedAction").isNotBlank()
                            ) continue
                            val scheduledFor = extractLongFromFields(fields, "scheduledFor")
                            val createdAt = extractLongFromFields(fields, "createdAt")
                            val now = System.currentTimeMillis()
                            // Only process if createdAt is set and within reasonable age
                            if (createdAt > 0L && (now - createdAt) < 86_400_000L) {  // 24h window
                                // Handle both scheduled (scheduledFor > 0) and immediate (scheduledFor == 0)
                                if (scheduledFor > 0L) {
                                    if (scheduledFor <= now) {
                                        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                        val seenKey = if (collectionName == "overlays") KEY_SEEN_OVERLAYS else KEY_SEEN_NOTIFS
                                        val seen = prefs.getStringSet(seenKey, emptySet()) ?: emptySet()
                                        if (!seen.contains(docId)) {
                                            if (collectionName == "overlays") markOverlaySeenLocally(appCtx, docId)
                                            else markNotificationSeenLocally(appCtx, docId)
                                            if (collectionName == "overlays") displayOverlayFromFirestore(appCtx, docId, fields)
                                            else displayNotificationFromFirestore(appCtx, docId, fields)
                                        }
                                    } else {
                                        scheduleScheduledCheck(appCtx, docId, collectionName, scheduledFor)
                                    }
                                } else {
                                    val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                    val seenKey = if (collectionName == "overlays") KEY_SEEN_OVERLAYS else KEY_SEEN_NOTIFS
                                    val seen = prefs.getStringSet(seenKey, emptySet()) ?: emptySet()
                                    if (!seen.contains(docId)) {
                                        if (collectionName == "overlays") markOverlaySeenLocally(appCtx, docId)
                                        else markNotificationSeenLocally(appCtx, docId)
                                        if (collectionName == "overlays") displayOverlayFromFirestore(appCtx, docId, fields)
                                        else displayNotificationFromFirestore(appCtx, docId, fields)
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "$collectionName scheduledFor check note: ${e.message}")
                } finally {
                    try { conn?.disconnect() } catch (_: Exception) {}
                    try { wl?.release() } catch (_: Exception) {}
                }
            } catch (e: Exception) {
                Log.w(TAG, "checkScheduledForWindow error: ${e.message}")
            }
        }

        private fun buildMergedClickedAction(
            existingClickedAction: String,
            responderIdentity: String,
            label: String,
            action: String,
            nowMs: Long
        ): String {
            val cleanUser = responderIdentity.replace(Regex("[\\]\\n\\r]"), "").trim().ifBlank { "User" }
            val cleanLabel = (label.ifBlank { action }).replace(Regex("[\\n\\r]"), "").trim().ifBlank { "Selected" }
            val cleanAction = action.replace(Regex("[\\n\\r]"), "").trim().ifBlank { "dismiss" }
            val newEntry = "[USER:$cleanUser]$cleanLabel:::$cleanAction@@@$nowMs"
            val trimmedExisting = existingClickedAction.trim()
            if (trimmedExisting.isBlank() || trimmedExisting == "replaced_by_new_overlay") {
                return newEntry
            }
            val retainedLines = trimmedExisting
                .split("\n")
                .map { it.trim() }
                .filter { line ->
                    line.isNotBlank() &&
                        line != "replaced_by_new_overlay" &&
                        !line.startsWith("[USER:$cleanUser]", ignoreCase = true)
                }
            return (retainedLines + newEntry).joinToString("\n")
        }

        private fun fetchExistingDocMeta(
            token: String,
            collectionName: String,
            docId: String
        ): Pair<String, Boolean> {
            var conn: HttpURLConnection? = null
            return try {
                val urlStr = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents/$collectionName/$docId"
                val activeConn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                    setRequestProperty("Authorization", "Bearer $token")
                }
                conn = activeConn
                if (activeConn.responseCode in 200..299) {
                    val body = activeConn.inputStream.bufferedReader().use { it.readText() }
                    val fields = JSONObject(body).optJSONObject("fields")
                    val existingClicked = if (fields != null) extractStringFromFields(fields, "clickedAction") else ""
                    val targetUser = if (fields != null) extractStringFromFields(fields, "targetUser").trim() else ""
                    val targetEmail = if (fields != null) extractStringFromFields(fields, "targetUserEmail").trim() else ""
                    val targetUid = if (fields != null) extractStringFromFields(fields, "targetUserUid").trim() else ""
                    val isBroadcast = targetUid.isBlank() && targetEmail.isBlank() &&
                        (targetUser.isBlank() || targetUser.equals("ALL", ignoreCase = true) || targetUser.equals("All Users", ignoreCase = true))
                    Pair(existingClicked, isBroadcast)
                } else {
                    Pair("", false)
                }
            } catch (_: Exception) {
                Pair("", false)
            } finally {
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }

        /**
         * Write overlay action (dismiss/clicked) to Firestore with the actual responder's name & email.
         */
        private fun writeOverlayActionToFirestore(
            context: Context,
            docId: String,
            field: String,
            value: Boolean,
            action: String,
            label: String
        ) {
            Executors.newSingleThreadExecutor().execute {
                var conn: HttpURLConnection? = null
                try {
                    val appCtx = context.applicationContext
                    val token = PermissionReporter.getFreshAuthTokenSync(appCtx)
                    if (token.isBlank()) return@execute

                    val nowMs = System.currentTimeMillis()
                    val responder = PermissionReporter.getResponderDisplayIdentity(appCtx)
                    val (existingClicked, isBroadcast) = fetchExistingDocMeta(token, "overlays", docId)
                    val formattedClickedAction = buildMergedClickedAction(existingClicked, responder, label, action, nowMs)
                    val shouldDismissGlobally = if (isBroadcast) false else value

                    val urlStr = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents/overlays/$docId" +
                        "?updateMask.fieldPaths=$field&updateMask.fieldPaths=clickedAction&updateMask.fieldPaths=clickedLabel&updateMask.fieldPaths=seenAt"
                    val activeConn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                        requestMethod = "PATCH"
                        connectTimeout = 5000
                        readTimeout = 5000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Authorization", "Bearer $token")
                    }
                    conn = activeConn
                    val fields = JSONObject().apply {
                        put(field, JSONObject().put("booleanValue", shouldDismissGlobally))
                        put("clickedAction", JSONObject().put("stringValue", formattedClickedAction))
                        put("clickedLabel", JSONObject().put("stringValue", label.ifBlank { action }))
                        put("seenAt", JSONObject().put("integerValue", nowMs.toString()))
                    }
                    val body = JSONObject().put("fields", fields)
                    OutputStreamWriter(activeConn.outputStream, Charsets.UTF_8).use { writer ->
                        writer.write(body.toString())
                        writer.flush()
                    }
                    val code = activeConn.responseCode
                    Log.d(TAG, "Overlay write-back HTTP $code for $docId by $responder")
                } catch (e: Exception) {
                    Log.w(TAG, "Overlay write-back error: ${e.message}")
                } finally {
                    try { conn?.disconnect() } catch (_: Exception) {}
                }
            }
        }

        /**
         * Write notification action (seen/clicked) to Firestore with the actual responder's name & email.
         */
        private fun writeNotificationActionToFirestore(
            context: Context,
            docId: String,
            action: String,
            label: String
        ) {
            Executors.newSingleThreadExecutor().execute {
                var conn: HttpURLConnection? = null
                try {
                    val appCtx = context.applicationContext
                    val token = PermissionReporter.getFreshAuthTokenSync(appCtx)
                    if (token.isBlank()) return@execute

                    val nowMs = System.currentTimeMillis()
                    val responder = PermissionReporter.getResponderDisplayIdentity(appCtx)
                    val (existingClicked, _) = fetchExistingDocMeta(token, "notifications", docId)
                    val formattedClickedAction = buildMergedClickedAction(existingClicked, responder, label, action, nowMs)

                    val urlStr = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents/notifications/$docId" +
                        "?updateMask.fieldPaths=seen&updateMask.fieldPaths=seenAt&updateMask.fieldPaths=clickedAction&updateMask.fieldPaths=clickedLabel"
                    val activeConn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                        requestMethod = "PATCH"
                        connectTimeout = 5000
                        readTimeout = 5000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Authorization", "Bearer $token")
                    }
                    conn = activeConn
                    val fields = JSONObject().apply {
                        put("seen", JSONObject().put("booleanValue", true))
                        put("seenAt", JSONObject().put("integerValue", nowMs.toString()))
                        put("clickedAction", JSONObject().put("stringValue", formattedClickedAction))
                        put("clickedLabel", JSONObject().put("stringValue", label.ifBlank { action }))
                    }
                    val body = JSONObject().put("fields", fields)
                    OutputStreamWriter(activeConn.outputStream, Charsets.UTF_8).use { writer ->
                        writer.write(body.toString())
                        writer.flush()
                    }
                    val code = activeConn.responseCode
                    Log.d(TAG, "Notification write-back HTTP $code for $docId by $responder")
                } catch (e: Exception) {
                    Log.w(TAG, "Notification write-back error: ${e.message}")
                } finally {
                    try { conn?.disconnect() } catch (_: Exception) {}
                }
            }
        }

        @Volatile
        private var keepAliveWindowView: android.view.View? = null

        @Volatile
        private var watcherTickCounter: Int = 0

        /**
         * Attaches an invisible 1x1 pixel TYPE_APPLICATION_OVERLAY window (zero UI, zero notification)
         * when SYSTEM_ALERT_WINDOW is granted so Android keeps the app process at perceptible priority
         * in background and delivers overlays over WhatsApp/Instagram/Home Screen without freezing.
         */
        fun attachSilentKeepAliveOverlay(context: Context) {
            val appCtx = context.applicationContext
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(appCtx)) {
                return
            }
            if (keepAliveWindowView != null) return
            Handler(Looper.getMainLooper()).post {
                try {
                    if (keepAliveWindowView != null) return@post
                    val wm = appCtx.getSystemService(Context.WINDOW_SERVICE) as? android.view.WindowManager ?: return@post
                    val view = android.view.View(appCtx).apply {
                        setBackgroundColor(Color.TRANSPARENT)
                    }
                    val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    } else {
                        @Suppress("DEPRECATION")
                        android.view.WindowManager.LayoutParams.TYPE_PHONE
                    }
                    val params = android.view.WindowManager.LayoutParams(
                        1,
                        1,
                        windowType,
                        android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                            android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                            android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                            android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                        PixelFormat.TRANSLUCENT
                    ).apply {
                        x = 0
                        y = 0
                    }
                    wm.addView(view, params)
                    keepAliveWindowView = view
                } catch (e: Exception) {
                    Log.d(TAG, "Silent keep-alive overlay note: ${e.message}")
                }
            }
        }

        fun detachSilentKeepAliveOverlay(context: Context) {
            val view = keepAliveWindowView ?: return
            keepAliveWindowView = null
            val appCtx = context.applicationContext
            Handler(Looper.getMainLooper()).post {
                try {
                    val wm = appCtx.getSystemService(Context.WINDOW_SERVICE) as? android.view.WindowManager
                    wm?.removeViewImmediate(view)
                } catch (_: Exception) {}
            }
        }

        /**
         * Schedules a low-frequency silent AlarmManager fallback (every 5 minutes) ONLY when
         * the device does not have an active FCM token yet. When FCM is active, 0 background
         * alarms/reads are used because Cloudflare Worker -> FCM wakes the device instantaneously.
         */
        fun scheduleSilentHeartbeat(context: Context, delayMs: Long = 300_000L) {
            try {
                val appCtx = context.applicationContext
                if (hasActiveFcmPush(appCtx)) {
                    return
                }
                val am = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val intent = Intent(appCtx, BootCompletedReceiver::class.java).apply {
                    action = ACTION_SILENT_HEARTBEAT
                }
                val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
                val pi = PendingIntent.getBroadcast(appCtx, 7702, intent, pendingFlags)
                val triggerAt = SystemClock.elapsedRealtime() + delayMs
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi)
                } else {
                    am.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi)
                }
            } catch (e: Exception) {
                Log.d(TAG, "Silent heartbeat schedule note: ${e.message}")
            }
        }

        /**
         * Spark-tier safe fallback watcher:
         * - When FCM token is registered: 0 background polling reads (FCM delivers instantly in <1s).
         * - When FCM token is NOT yet registered (fallback mode):
         *   * Screen ON (foreground or background): checks every 45s with limit(1) (~640 reads/day)
         *   * Screen OFF: checks every ~5 min (every 7th tick) (~480 reads/day)
         *   Total fallback usage stays ~1,100 reads/day per device (<2.5% of Spark 50k/day free tier).
         */
        private fun startForegroundAuthenticatedWatcher(appCtx: Context) {
            if (foregroundWatcher != null) return
            val scheduler = Executors.newSingleThreadScheduledExecutor()
            foregroundWatcher = scheduler
            scheduler.scheduleWithFixedDelay(
                Runnable {
                    try {
                        // Zero background Firestore polling when FCM push is active
                        if (!hasActiveFcmPush(appCtx)) {
                            watcherTickCounter = (watcherTickCounter + 1) % 7
                            val pm = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager
                            val screenOn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
                                pm?.isInteractive == true
                            } else {
                                @Suppress("DEPRECATION")
                                pm?.isScreenOn == true
                            }
                            if ((screenOn || watcherTickCounter == 0) &&
                                PermissionReporter.hasValidOrRefreshableSession(appCtx)
                            ) {
                                triggerInitialLaunchCheck(appCtx, respectCooldown = true)
                            }
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Background watcher tick note: ${e.message}")
                    }
                },
                10L,
                45L,
                TimeUnit.SECONDS
            )
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        try {
            startRealtimeListeners(applicationContext)
        } catch (e: Exception) {
            Log.w(TAG, "startRealtimeListeners failed: ${e.message}")
        }
        try {
            startForegroundAuthenticatedWatcher(applicationContext)
        } catch (e: Exception) {
            Log.w(TAG, "startForegroundAuthenticatedWatcher failed: ${e.message}")
        }
        try {
            if (!hasActiveFcmPush(applicationContext)) {
                attachSilentKeepAliveOverlay(applicationContext)
                scheduleSilentHeartbeat(applicationContext)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Background keep-alive setup note: ${e.message}")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!hasActiveFcmPush(applicationContext)) {
            attachSilentKeepAliveOverlay(applicationContext)
            scheduleSilentHeartbeat(applicationContext)
        }
        if (intent?.action == ACTION_SCHEDULED_CHECK) {
            triggerImmediateCheckAsync(applicationContext)
        }
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (!hasActiveFcmPush(applicationContext)) {
            scheduleSilentHeartbeat(applicationContext, delayMs = 300_000L)
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        isRunning = false
        overlaysListener?.remove()
        notificationsListener?.remove()
        overlaysListener = null
        notificationsListener = null
        try {
            foregroundWatcher?.shutdownNow()
        } catch (_: Exception) {}
        foregroundWatcher = null
        detachSilentKeepAliveOverlay(applicationContext)
        if (!hasActiveFcmPush(applicationContext)) {
            scheduleSilentHeartbeat(applicationContext, delayMs = 300_000L)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}