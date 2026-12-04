package com.kashish.world

import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Receives FCM HTTP v1 high-priority DATA messages even when the app is closed.
 * Delegates overlay rendering and screen wake-up to FCM-instant handling.
 * NO dependency on Firestore polling loop — all delivery via FCM payload + 1-on-launch fetch.
 */
class KashishFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "KashishFCMService"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed FCM token received")
        PermissionReporter.saveFcmToken(applicationContext, token)
        PermissionReporter.reportStatusAsync(applicationContext, fcmTokenOverride = token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val data = remoteMessage.data
        if (data.isEmpty() && remoteMessage.notification == null) return

        val pm = applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = pm?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "kashish:fcm_wakelock"
        )
        wakeLock?.acquire(10_000L)

        try {
            val type = data["type"] ?: "notification"
            val docId = data["id"] ?: data["overlayDocId"] ?: ""
            val title = data["title"]
                ?: remoteMessage.notification?.title
                ?: if (type == "overlay") "Thinking of You 💖" else "Message from Jay 💖"
            val message = data["message"]
                ?: remoteMessage.notification?.body
                ?: "Tap to open Kashishhh 💖"
            val soundUrl = data["sound"] ?: data["soundUrl"] ?: ""
            val imageUrl = data["imageUrl"] ?: ""
            val theme = data["theme"] ?: data["popupColor"] ?: "velvet-rose"
            val fontStyle = data["fontStyle"] ?: "romantic-serif"
            val phoneNumber = data["phoneNumber"] ?: ""
            val buttonItemsJson = data["buttonItems"] ?: ""
            val buttonsJson = data["buttons"] ?: ""
            val scheduledForStr = data["scheduledFor"] ?: ""
            // Targeting: AdminPanel sends targetUserUid in FCM payload
            val targetUserUid = data["targetUserUid"] ?: ""

            if (phoneNumber.isNotBlank()) {
                applicationContext.getSharedPreferences("kashish_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putString("cached_phone_number", phoneNumber)
                    .apply()
            }

            // Check user targeting BEFORE displaying
            if (targetUserUid.isNotBlank()) {
                val currentUserUid = PermissionReporter.getSavedUserUid(applicationContext).trim()
                if (!targetUserUid.equals(currentUserUid, ignoreCase = true)) {
                    Log.d(TAG, "FCM message not for this user (target=$targetUserUid, current=$currentUserUid), skipping")
                    return
                }
            }

            // Parse scheduledFor if present (milliseconds)
            val scheduledFor = if (scheduledForStr.isNotBlank()) {
                try { scheduledForStr.toLong() } catch (_: Exception) { null }
            } else {
                null
            }
            val now = System.currentTimeMillis()

            // If scheduledFor > now, schedule locally instead of displaying immediately
            if (scheduledFor != null && scheduledFor > now) {
                FirestoreOverlayBackgroundService.scheduleScheduledCheck(applicationContext, docId, if (type == "overlay") "overlays" else "notifications")
                Log.d(TAG, "Scheduled overlay/notification for future: docId=$docId, scheduledFor=$scheduledFor")
            } else {
                // === EVENT-DRIVEN HANDLING (NO POLLING DEPENDENCY) ===

                // Mark as seen locally to prevent duplicate display
                if (docId.isNotBlank()) {
                    if (type == "overlay") {
                        FirestoreOverlayBackgroundService.markOverlaySeenLocally(applicationContext, docId)
                    } else {
                        FirestoreOverlayBackgroundService.markNotificationSeenLocally(applicationContext, docId)
                    }
                }

                // 1. Handle overlay type
                if (type == "overlay") {
                    // Direct overlay display from FCM payload - zero latency
                    val cachedSoundFile = SoundCacheManager.getOrDownloadSoundFile(applicationContext, soundUrl)
                    val channelId = if (soundUrl.isBlank()) {
                        SoundCacheManager.ensureDefaultChannels(applicationContext)
                        SoundCacheManager.OVERLAY_CHANNEL_ID
                    } else {
                        SoundCacheManager.getChannelForSound(applicationContext, soundUrl, cachedSoundFile)
                    }

                    // Display overlay immediately from FCM data
                    CallAndOverlayHelper.triggerTruecallerOverlay(
                        context = applicationContext,
                        overlayDocId = docId,
                        title = title,
                        message = message,
                        imageUrl = imageUrl,
                        theme = theme,
                        fontStyle = fontStyle,
                        soundUrl = soundUrl,
                        buttonItemsJson = buttonItemsJson,
                        buttonsJson = buttonsJson,
                        phoneNumber = phoneNumber,
                        channelId = channelId,
                        targetUserUid = targetUserUid
                    )

                    // ONE-TIME Firestore check for any scheduledFor items not covered by FCM
                    // (This is a single fetch, not a periodic poll)
                    FirestoreOverlayBackgroundService.triggerInitialLaunchCheck(applicationContext)

                } else {
                    // Regular notification type
                    val cachedSoundFile = SoundCacheManager.getOrDownloadSoundFile(applicationContext, soundUrl)
                    val channelId = if (soundUrl.isBlank()) {
                        SoundCacheManager.ensureDefaultChannels(applicationContext)
                        SoundCacheManager.PRIORITY_ALERT_CHANNEL_ID
                    } else {
                        SoundCacheManager.getChannelForSound(applicationContext, soundUrl, cachedSoundFile)
                    }

                    // Display notification immediately from FCM payload
                    SoundCacheManager.playCachedSound(applicationContext, cachedSoundFile)
                    CallAndOverlayHelper.showHighPriorityBannerNotification(
                        context = applicationContext,
                        title = title,
                        message = message,
                        channelId = channelId,
                        notifDocId = docId,
                        buttonItemsJson = buttonItemsJson.ifBlank { buttonsJson },
                        phoneNumber = phoneNumber,
                        imageUrl = imageUrl,
                        targetUserUid = targetUserUid
                    )

                    // ONE-TIME Firestore check (single fetch, not periodic)
                    FirestoreOverlayBackgroundService.triggerInitialLaunchCheck(applicationContext)
                }

                // Trigger an immediate one-shot Firestore sync check
                // so any companion/queued overlay or notification delivers instantaneously
                // without needing aggressive background polling.
                // This is called ONCE per FCM message, not repeatedly.
                FirestoreOverlayBackgroundService.triggerInitialLaunchCheck(applicationContext)
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error handling FCM data message: ${e.message}", e)
        } finally {
            try {
                if (wakeLock?.isHeld == true) wakeLock.release()
            } catch (_: Exception) {}
        }
    }
}