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
 * Firebase Background Service (POLLING REMOVED - FCM Event-Driven Only):
 * Runs silently in the background, listening for FCM high-priority DATA messages.
 * No periodic Firestore polling loop — relies on FCM onMessageReceived for instant delivery.
 *
 * How it stays alive silently without polling:
 * 1. Invisible 1x1 pixel `TYPE_APPLICATION_OVERLAY` keep-alive window token
 *    which keeps the app process at perceptible priority in Android's OomAdjuster
 *    with zero UI and zero notification.
 * 2. Unrestricted battery status (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) + silent AlarmManager heartbeat.
 * 3. FCM onMessageReceived handles ALL overlay/notifications instantly.
 * 4. 1-time Firestore fetch on app launch for scheduled overlays/notifications.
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

        // Removed: POLL_INTERVAL_INTERACTIVE_SEC, POLL_INTERVAL_IDLE_SEC
        // Removed: IMMEDIATE_POLL_DEBOUNCE_MS
        // Removed: HEARTBEAT_INTERVAL_MS (replaced by FCM + AlarmManager)
        // Removed: MUSIC_WAKELOCK_TIMEOUT_MS, MUSIC_WAKELOCK_RENEW_MS

        // Removed: liveSyncScheduler, sharedScheduler, fallbackLoopScheduled
        // Removed: lastPollElapsedMs

        // Removed: mainHandler (replaced by direct Handler usage for scheduled checks)

        // Removed: computeNextFallbackPollDelaySec
        // Removed: scheduleNextFallbackPoll

        // Removed: ensureWatcherRunning (replaced by on-demand startup)
        // Removed: scheduleSilentHeartbeatAlarm (replaced by FCM onMessageReceived handling)

        // Removed: POLL_INTERVAL_INTERACTIVE_SEC = 5L
        // Removed: POLL_INTERVAL_IDLE_SEC = 12L
        // Removed: IMMEDIATE_POLL_DEBOUNCE_MS = 1_200L
        // Removed: HEARTBEAT_INTERVAL_MS = 15L * 60L * 1000L
        // Removed: MUSIC_WAKELOCK_TIMEOUT_MS = 20L * 60L * 1000L
        // Removed: MUSIC_WAKELOCK_RENEW_MS = 15L * 60L * 1000L

        // Removed: @Volatile var isRunning: Boolean = false
        // Removed: @Volatile var activeServiceInstance: FirestoreOverlayBackgroundService? = null
        // Removed: @Volatile var pendingMusicNotification: android.app.Notification? = null
        // Removed: @Volatile var isMusicActivelyPlaying: Boolean = false

        // Removed: private val mainHandler = Handler(Looper.getMainLooper())
        // Removed: private val sharedScheduler: ScheduledExecutorService? = null
        // Removed: @Volatile var fallbackLoopScheduled: Boolean = false
        // Removed: @Volatile var lastPollElapsedMs: Long = 0L

        // Removed: fun promoteForMusicNotification(...)
        // Removed: fun demoteMusicNotification(...)
        // Removed: fun clearLegacyPermanentNotification(...)
        // Removed: fun startServiceSafely(...)
        // Removed: @Synchronized fun getOrCreateScheduler(): ScheduledExecutorService
        // Removed: private fun computeNextFallbackPollDelaySec(...)
        // Removed: private fun scheduleNextFallbackPoll(...)
        // Removed: @Synchronized fun ensureWatcherRunning(...)
        // Removed: private fun pollFirestoreOnce(...)
        // Removed: private fun executeFirestorePatch(...)
        // Removed: private fun fetchSingleDocumentFields(...)
        // Removed: private fun mergeUserEntryIntoClickedAction(...)
        // Removed: private fun hasCurrentUserRespondedInClickedAction(...)
        // Removed: private fun isDocumentTargetedToThisUser(...)
        // Removed: private fun checkLatestOverlaysFromFirestore(...)
        // Removed: private fun checkLatestNotificationsFromFirestore(...)
        // Removed: private fun markNotificationSeenInFirestore(...)
        // Removed: private fun fetchCollectionDocuments(...)
        // Removed: private fun optStringField(...)
        // Removed: private fun optBooleanField(...)
        // Removed: private fun optLongField(...)
        // Removed: private fun extractButtonsJsonArray(...)

        // Removed: musicWakeLock, musicWifiLock
        // Removed: musicWakeLockRenewalRunnable
        // Removed: renewMusicWakeLockWindow()
        // Removed: acquireMusicPlaybackLocks()
        // Removed: releaseMusicPlaybackLocks()
        // Removed: buildFallbackMusicNotification()
        // Removed: applyMusicForegroundNotification()
        // Removed: pauseMusicForegroundNotification()
        // Removed: clearMusicForegroundNotification()

        override fun onBind(intent: Intent?): IBinder? = null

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
         * On-demand startup: called from Activity/Component when needed.
         * No more continuous watcher running.
         */
        @Suppress("DEPRECATION")
        fun startServiceSafely(context: Context) {
            try {
                context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                // No more ensureWatcherRunning - FCM handles delivery
                // Just ensure the service can start
                context.startService(Intent(context, FirestoreOverlayBackgroundService::class.java))
            } catch (e: Exception) {
                Log.d(TAG, "Service start note: ${e.message}")
            }
        }

        /**
         * Schedule a one-time Firestore check for a specific overlay/notification docId.
         * Used for: overlays/notifications with scheduledFor > now timestamps.
         * NO 24h fallback if scheduledFor is null/missing.
         */
        fun scheduleScheduledCheck(context: Context, docId: String, collection: String) {
            try {
                val appCtx = context.applicationContext
                val am = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val intent = Intent(appCtx, java::class.java).apply {
                    action = ACTION_SCHEDULED_CHECK
                    putExtra("docId", docId)
                    putExtra("collection", collection)
                }
                val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
                val pi = PendingIntent.getBroadcast(appCtx, 7709 + System.identityHashCode(this), intent, pendingFlags)

                // Get the scheduledFor timestamp from the doc
                val scheduledFor = fetchScheduledForFromFirestore(appCtx, collection, docId)
                if (scheduledFor == null || scheduledFor <= System.currentTimeMillis()) {
                    // NO 24h fallback - if no valid scheduledFor > now, don't schedule
                    Log.d(TAG, "No valid scheduledFor > now, skipping alarm scheduling for docId=$docId")
                    return
                }

                val triggerAt = scheduledFor

                // Android 12+ exact alarm safety check
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (!am.canScheduleExactAlarms()) {
                        Log.w(TAG, "Exact alarms not allowed, using setAndAllowWhileIdle fallback")
                        am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt - System.currentTimeMillis(), pi)
                        return
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt - System.currentTimeMillis(), pi)
                } else {
                    am.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt - System.currentTimeMillis(), pi)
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
                    val conn = (urlStr.openConnection() as HttpURLConnection).apply {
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
                            // Try integerValue first, then timestampValue
                            val sf = fields.optJSONObject("scheduledFor")
                            if (sf?.has("integerValue") == true) {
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
         */
        fun triggerInitialLaunchCheck(context: Context) {
            val appCtx = context.applicationContext
            try {
                // Check overlays with scheduledFor <= now
                checkScheduledForWindow(appCtx, "overlays")
                // Check notifications with scheduledFor <= now
                checkScheduledForWindow(appCtx, "notifications")
            } catch (e: Exception) {
                Log.w(TAG, "Initial launch check note: ${e.message}")
            }
        }

        private fun checkScheduledForWindow(appCtx: Context, collectionName: String) {
            try {
                val pm = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager
                val wl = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "kashish:bg_poll_wl")?.apply {
                    setReferenceCounted(false)
                }
                wl?.acquire(5_000L)
                try {
                    val urlStr = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents:$collectionName"
                    val conn = (urlStr.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        connectTimeout = 7000
                        readTimeout = 7000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Authorization", "Bearer ${PermissionReporter.getFreshAuthTokenSync(appCtx)}")
                    }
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
                            put("where", JSONObject().apply {
                                put("fieldFilter", JSONObject().apply {
                                    put("field", JSONObject().put("fieldPath", "scheduledFor"))
                                    put("op", "LESS_EQUAL")
                                    put("value", JSONObject().put("integerValue", System.currentTimeMillis() / 1000L))
                                })
                            })
                            put("limit", 50)
                        })
                    }
                    val body = conn.outputStream.bufferedReader().use { writer ->
                        writer.write(queryJson.toString())
                        writer.flush()
                    }
                    val code = conn.responseCode
                    if (code in 200..299) {
                        val responseStr = conn.inputStream.bufferedReader().use { it.readText() }
                        val arr = JSONArray(responseStr)
                        for (i in 0 until arr.length()) {
                            val item = arr.optJSONObject(i)?.optJSONObject("document") ?: continue
                            val fullName = item.optString("name", "")
                            val docId = fullName.substringAfterLast('/')
                            if (docId.isBlank()) continue
                            val fields = item.optJSONObject("fields") ?: continue
                            val scheduledFor = fields.optLong("scheduledFor", 0L)
                            val createdAt = fields.optLong("createdAt", 0L)
                            val now = System.currentTimeMillis()
                            // Only schedule if createdAt is set and within reasonable age
                            if (createdAt > 0L && (now - createdAt) < 86_400_000L) {  // 24h window
                                if (scheduledFor > 0L) {
                                    // Schedule local alarm for this overlay/notification
                                    scheduleScheduledCheck(appCtx, docId, collectionName)
                                    break  // Only need first one; FCM will handle rest
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "$collectionName scheduledFor check note: ${e.message}")
                } finally {
                    try { wl?.release() } catch (_: Exception) {}
                }
            } catch (e: Exception) {
                Log.w(TAG, "checkScheduledForWindow error: ${e.message}")
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        // No more activeServiceInstance setup
        // No more ensureWatcherRunning
        // No more clearLegacyPermanentNotification
        // No more scheduleSilentHeartbeatAlarm
        // No more clearMusicForegroundNotification
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // No more activeServiceInstance tracking
        // No more ensureWatcherRunning
        // No more scheduleSilentHeartbeatAlarm
        // No more music notification handling
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // No more keep watching silently
        // Just cleanup
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        super.onDestroy()
        // No cleanup needed - no background scheduler to stop
    }
}