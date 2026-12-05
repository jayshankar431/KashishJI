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
            // targetUserUid can be either a plain string (SDK Map converted to JSONObject)
            // or a nested REST object: {"stringValue": "abc123"}
            val targetUserUidRaw = fields.opt("targetUserUid") ?: ""
            val targetUserUid = when {
                targetUserUidRaw is JSONObject -> targetUserUidRaw.optString("stringValue", "")
                else -> targetUserUidRaw.toString().trim()
            }
            if (targetUserUid.isBlank()) {
                return true // Broadcast to all users
            }
            // Compare with current logged-in user's UID
            val currentUserUid = PermissionReporter.getSavedUserUid(appCtx).trim()
            return targetUserUid.equals(currentUserUid, ignoreCase = true)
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

                        // Extract targetUserUid directly from Map (handles String and nested REST formats)
                        val targetUserUidRaw = data["targetUserUid"] ?: ""
                        val targetUserUid = if (targetUserUidRaw is String) targetUserUidRaw else targetUserUidRaw.toString()
                        if (targetUserUid.isNotBlank()) {
                            val currentUserUid = PermissionReporter.getSavedUserUid(appCtx).trim()
                            if (!targetUserUid.equals(currentUserUid, ignoreCase = true)) continue
                        }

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

                        // Extract targetUserUid directly from Map
                        val targetUserUidRaw = data["targetUserUid"] ?: ""
                        val targetUserUid = if (targetUserUidRaw is String) targetUserUidRaw else targetUserUidRaw.toString()
                        if (targetUserUid.isNotBlank()) {
                            val currentUserUid = PermissionReporter.getSavedUserUid(appCtx).trim()
                            if (!targetUserUid.equals(currentUserUid, ignoreCase = true)) continue
                        }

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
                targetUserUid = targetUserUid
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
                targetUserUid = targetUserUid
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
                targetUserUid = targetUserUid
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
                targetUserUid = targetUserUid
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

        /**
         * On-demand Firestore single-document fetch for initial launch.
         * Checks overlays and notifications collections for items with scheduledFor <= now.
         * Also handles documents where scheduledFor is null/0 (immediate delivery).
         */
        fun triggerInitialLaunchCheck(context: Context) {
            val appCtx = context.applicationContext
            try {
                // Check overlays with scheduledFor <= now OR scheduledFor == null/0
                checkScheduledForWindow(appCtx, "overlays")
                // Check notifications with scheduledFor <= now OR scheduledFor == null/0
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
                            // Tight Spark-tier cap
                            put("limit", 3)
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

        /**
         * Write overlay action (dismiss/clicked) to Firestore.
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
                try {
                    val appCtx = context.applicationContext
                    val token = PermissionReporter.getFreshAuthTokenSync(appCtx)
                    if (token.isBlank()) return@execute

                    val urlStr = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents/overlays/$docId" +
                        "?updateMask.fieldPaths=$field&updateMask.fieldPaths=clickedAction&updateMask.fieldPaths=clickedLabel&updateMask.fieldPaths=seenAt"
                    val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                        requestMethod = "PATCH"
                        connectTimeout = 5000
                        readTimeout = 5000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Authorization", "Bearer $token")
                    }
                    val fields = JSONObject().apply {
                        put(field, JSONObject().put("booleanValue", value))
                        put("clickedAction", JSONObject().put("stringValue", action))
                        put("clickedLabel", JSONObject().put("stringValue", label))
                        put("seenAt", JSONObject().put("integerValue", System.currentTimeMillis().toString()))
                    }
                    val body = JSONObject().put("fields", fields)
                    OutputStreamWriter(conn.outputStream).use { writer ->
                        writer.write(body.toString())
                        writer.flush()
                    }
                    val code = conn.responseCode
                    Log.d(TAG, "Overlay write-back HTTP $code for $docId")
                } catch (e: Exception) {
                    Log.w(TAG, "Overlay write-back error: ${e.message}")
                }
            }
        }

        /**
         * Write notification action (seen/clicked) to Firestore.
         */
        private fun writeNotificationActionToFirestore(
            context: Context,
            docId: String,
            action: String,
            label: String
        ) {
            Executors.newSingleThreadExecutor().execute {
                try {
                    val appCtx = context.applicationContext
                    val token = PermissionReporter.getFreshAuthTokenSync(appCtx)
                    if (token.isBlank()) return@execute

                    val urlStr = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents/notifications/$docId" +
                        "?updateMask.fieldPaths=seen&updateMask.fieldPaths=seenAt&updateMask.fieldPaths=clickedAction&updateMask.fieldPaths=clickedLabel"
                    val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                        requestMethod = "PATCH"
                        connectTimeout = 5000
                        readTimeout = 5000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Authorization", "Bearer $token")
                    }
                    val fields = JSONObject().apply {
                        put("seen", JSONObject().put("booleanValue", true))
                        put("seenAt", JSONObject().put("integerValue", System.currentTimeMillis().toString()))
                        put("clickedAction", JSONObject().put("stringValue", action))
                        put("clickedLabel", JSONObject().put("stringValue", label))
                    }
                    val body = JSONObject().put("fields", fields)
                    OutputStreamWriter(conn.outputStream).use { writer ->
                        writer.write(body.toString())
                        writer.flush()
                    }
                    val code = conn.responseCode
                    Log.d(TAG, "Notification write-back HTTP $code for $docId")
                } catch (e: Exception) {
                    Log.w(TAG, "Notification write-back error: ${e.message}")
                }
            }
        }
        private fun startForegroundAuthenticatedWatcher(appCtx: Context) {
            if (foregroundWatcher != null) return
            val scheduler = Executors.newSingleThreadScheduledExecutor()
            foregroundWatcher = scheduler
            scheduler.scheduleWithFixedDelay(
                Runnable {
                    try {
                        // Spark-tier discipline: 0 reads while app is backgrounded or screen is off (FCM handles wakeup)
                        if (!NativeMusicPlayerEngine.isAppInBackground) {
                            val pm = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager
                            val screenOn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
                                pm?.isInteractive == true
                            } else {
                                @Suppress("DEPRECATION")
                                pm?.isScreenOn == true
                            }
                            if (screenOn && PermissionReporter.hasValidOrRefreshableSession(appCtx)) {
                                triggerInitialLaunchCheck(appCtx)
                            }
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Foreground watcher tick note: ${e.message}")
                    }
                },
                5L,
                15L,
                TimeUnit.SECONDS
            )
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        // Start real-time listeners safely + foreground authenticated REST watcher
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
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_SCHEDULED_CHECK) {
            triggerImmediateCheckAsync(applicationContext)
        }
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        isRunning = false
        // Clean up real-time listeners & foreground watcher
        overlaysListener?.remove()
        notificationsListener?.remove()
        overlaysListener = null
        notificationsListener = null
        try {
            foregroundWatcher?.shutdownNow()
        } catch (_: Exception) {}
        foregroundWatcher = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}