package com.kashish.admin

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

object KAdminNotificationHelper {
    const val CHANNEL_INBOX_ALERTS = "kadmin_inbox_alerts"
    const val CHANNEL_WATCHER_SILENT = "kadmin_watcher_silent"
    private const val WATCHER_NOTIF_ID = 7101

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val alertChannel = NotificationChannel(
            CHANNEL_INBOX_ALERTS,
            "Kashish Inbox & Activity Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Instant push alerts when Kashish sends a hug, cute pic, or voice note"
            enableVibration(true)
            enableLights(true)
        }
        nm.createNotificationChannel(alertChannel)

        val watcherChannel = NotificationChannel(
            CHANNEL_WATCHER_SILENT,
            "K Admin Live Sync",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = "Keeps K Admin inbox alerts active in the background"
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
        }
        nm.createNotificationChannel(watcherChannel)
    }

    fun buildWatcherForegroundNotification(context: Context): Notification {
        ensureChannels(context)
        val openIntent = Intent(context, AdminMainActivity::class.java).apply {
            putExtra("open_tab", "inbox")
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pi = PendingIntent.getActivity(
            context,
            7100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, CHANNEL_WATCHER_SILENT)
            .setSmallIcon(R.drawable.ic_admin_notif)
            .setContentTitle("K Admin Live Alerts Active")
            .setContentText("Listening for hugs, cute pics & voice notes")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setContentIntent(pi)
            .build()
    }

    fun showInboxAlert(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        targetTab: String = "inbox"
    ) {
        ensureChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val openIntent = Intent(context, AdminMainActivity::class.java).apply {
            putExtra("open_tab", targetTab)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pi = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, CHANNEL_INBOX_ALERTS)
            .setSmallIcon(R.drawable.ic_admin_notif)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pi)
            .build()
        try {
            nm.notify(notificationId, notif)
        } catch (_: Exception) {}
    }

    const val WATCHER_FOREGROUND_ID = WATCHER_NOTIF_ID
}

/**
 * FCM Push Service for K Admin (`com.kashishhh.admin`).
 * Receives remote FCM alerts even when K Admin is closed and syncs the admin FCM token to Firestore.
 */
class KAdminMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        AdminAuthStore.saveFcmToken(applicationContext, token)
        AdminAuthStore.syncAdminFcmTokenAsync(applicationContext, tokenOverride = token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val title = data["title"] ?: message.notification?.title ?: "New Update from Kashish 💖"
        val body = data["body"] ?: data["message"] ?: message.notification?.body ?: "Tap to open K Admin Inbox"
        val tab = data["tab"] ?: "inbox"
        val id = (data["id"] ?: System.currentTimeMillis().toString()).hashCode()
        KAdminNotificationHelper.showInboxAlert(applicationContext, id, title, body, tab)
    }
}

/**
 * Lightweight background Firestore Inbox watcher for K Admin:
 * Immediately triggers high-priority Android notifications whenever Kashish sends a new
 * hug, cute pic, or voice note into Firestore `inbox`, deduplicated locally.
 */
class KAdminInboxWatcherService : Service() {
    companion object {
        private const val TAG = "KAdminWatcher"
        private const val PREFS = "k_admin_watcher_seen"
        private const val KEY_SEEN_IDS = "seen_inbox_ids"
        private const val KEY_BASELINE_MS = "baseline_ms"

        @Volatile
        var isRunning: Boolean = false
            private set

        fun startSafely(context: Context) {
            val appCtx = context.applicationContext
            if (!AdminAuthStore.hasAuthorizedAdminSession(appCtx) || !AdminAuthStore.isInboxWatcherEnabled(appCtx)) {
                return
            }
            if (isRunning) return
            val intent = Intent(appCtx, KAdminInboxWatcherService::class.java)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ContextCompat.startForegroundService(appCtx, intent)
                } else {
                    appCtx.startService(intent)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Unable to start watcher service: ${e.message}")
            }
        }

        fun stopSafely(context: Context) {
            try {
                context.applicationContext.stopService(Intent(context.applicationContext, KAdminInboxWatcherService::class.java))
            } catch (_: Exception) {}
        }
    }

    private var scheduler: ScheduledExecutorService? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        val notif = KAdminNotificationHelper.buildWatcherForegroundNotification(applicationContext)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    KAdminNotificationHelper.WATCHER_FOREGROUND_ID,
                    notif,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(KAdminNotificationHelper.WATCHER_FOREGROUND_ID, notif)
            }
        } catch (e: Exception) {
            Log.w(TAG, "startForeground note: ${e.message}")
        }

        val prefs = applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getLong(KEY_BASELINE_MS, 0L) == 0L) {
            prefs.edit().putLong(KEY_BASELINE_MS, System.currentTimeMillis()).apply()
        }

        val exec = Executors.newSingleThreadScheduledExecutor()
        scheduler = exec
        exec.scheduleWithFixedDelay(
            { pollInboxForAlerts() },
            8L,
            25L,
            TimeUnit.SECONDS
        )
    }

    private fun pollInboxForAlerts() {
        try {
            val appCtx = applicationContext
            if (!AdminAuthStore.hasAuthorizedAdminSession(appCtx) || !AdminAuthStore.isInboxWatcherEnabled(appCtx)) {
                stopSelf()
                return
            }
            val prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val baselineMs = prefs.getLong(KEY_BASELINE_MS, 0L)
            val seen = prefs.getStringSet(KEY_SEEN_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
            val items = AdminCloudRepository.fetchLatestInboxSync(appCtx, limit = 12)
            var changed = false

            for (item in items) {
                if (item.id in seen) continue
                seen.add(item.id)
                changed = true
                if (item.createdAt > baselineMs && !item.read) {
                    val (title, body) = when (item.type) {
                        "hug" -> "Warm Hug from Kashish 💖" to (item.caption.ifBlank { "Kashish sent you a warm hug!" })
                        "photo" -> "New Cute Pic from Kashish 📸" to (item.caption.ifBlank { "Tap to view her photo in K Admin Inbox" })
                        "voice" -> "New Voice Note from Kashish 🎙️" to (item.caption.ifBlank { "Tap to listen (${item.durationSec}s)" })
                        else -> "New Inbox Message from Kashish ✨" to (item.caption.ifBlank { "Tap to open K Admin Inbox" })
                    }
                    KAdminNotificationHelper.showInboxAlert(
                        context = appCtx,
                        notificationId = item.id.hashCode(),
                        title = title,
                        body = body,
                        targetTab = "inbox"
                    )
                }
            }

            if (changed) {
                val trimmed = if (seen.size > 150) seen.toList().takeLast(150).toSet() else seen
                prefs.edit().putStringSet(KEY_SEEN_IDS, trimmed).apply()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Inbox poll note: ${e.message}")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        isRunning = false
        try { scheduler?.shutdownNow() } catch (_: Exception) {}
        scheduler = null
        super.onDestroy()
    }
}
