package com.kashish.world

import android.content.Context
import android.os.PowerManager
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Receives FCM HTTP v1 high-priority DATA messages even when the app is closed.
 * Parses `targetUserEmail` from the FCM `data` payload and compares it against the
 * signed-in FirebaseAuth user's email in SharedPreferences/local state before launching
 * the Android 14 ForegroundService (`UrgentOverlayWindowService`) for overlays.
 */
class KashishFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "KashishFCMService"
        private const val PREFS_NAME = "kashish_app_prefs"
        private const val KEY_USER_EMAIL = "cached_user_email"
    }

    /**
     * Reads the currently signed-in FirebaseAuth user's email from SharedPreferences
     * (`kashish_app_prefs` -> `cached_user_email`), falling back to the cached Firebase Auth
     * JWT `email` claim via `PermissionReporter.getSavedUserEmail`.
     */
    private fun getCurrentLoggedInUserEmail(): String {
        val prefsEmail = applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USER_EMAIL, "")
            ?.trim()
            .orEmpty()
        if (prefsEmail.isNotBlank()) return prefsEmail
        return PermissionReporter.getSavedUserEmail(applicationContext).trim()
    }

    /**
     * Normalizes an incoming target email value, treating blank or broadcast/null sentinels
     * (`ALL`, `All Users`, `null`, `undefined`) as "no specific targetUserEmail".
     */
    private fun normalizeTargetEmail(raw: String?): String {
        val cleaned = raw?.trim().orEmpty()
        if (cleaned.isBlank() ||
            cleaned.equals("ALL", ignoreCase = true) ||
            cleaned.equals("All Users", ignoreCase = true) ||
            cleaned.equals("null", ignoreCase = true) ||
            cleaned.equals("undefined", ignoreCase = true)
        ) {
            return ""
        }
        return cleaned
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
            val buttonItemsJson = data["buttonItems"]
                ?: data["buttonItemsJson"]
                ?: ""
            val buttonsJson = data["buttons"]
                ?: data["buttonsJson"]
                ?: ""
            val scheduledForStr = data["scheduledFor"] ?: ""
            // Targeting: AdminPanel sends targetUserUid + targetUserEmail + targetUser in FCM payload
            val targetUserUid = (data["targetUserUid"] ?: "").trim()
            val targetUserEmail = normalizeTargetEmail(data["targetUserEmail"])
            val targetUser = (data["targetUser"] ?: "").trim()
            val targetUserName = (data["targetUserName"] ?: "").trim()

            if (phoneNumber.isNotBlank()) {
                CallAndOverlayHelper.saveCachedPhoneNumber(applicationContext, phoneNumber)
            }

            // Explicit targetUserEmail gate: if payload specifies targetUserEmail (or an email in targetUser),
            // only proceed when it matches the currently signed-in FirebaseAuth user's email in SharedPreferences.
            // If no targetUserEmail is present, allow broadcast (still verified by isTargetedToCurrentUser below).
            val effectiveTargetEmail = when {
                targetUserEmail.isNotBlank() -> targetUserEmail
                targetUser.contains("@") -> normalizeTargetEmail(targetUser)
                else -> ""
            }
            if (effectiveTargetEmail.isNotBlank()) {
                val loggedInEmail = getCurrentLoggedInUserEmail()
                if (loggedInEmail.isBlank() || !loggedInEmail.equals(effectiveTargetEmail, ignoreCase = true)) {
                    Log.d(
                        TAG,
                        "FCM targetUserEmail mismatch (target=$effectiveTargetEmail, loggedIn=$loggedInEmail), skipping ForegroundService launch"
                    )
                    return
                }
            }

            // Full strict user targeting (UID + Email + Username + ALL broadcast) BEFORE displaying
            if (!PermissionReporter.isTargetedToCurrentUser(
                    context = applicationContext,
                    targetUserUid = targetUserUid,
                    targetUserEmail = effectiveTargetEmail,
                    targetUser = targetUser,
                    targetUserName = targetUserName
                )
            ) {
                Log.d(TAG, "FCM message not for this user (targetUid=$targetUserUid, targetEmail=$effectiveTargetEmail, targetUser=$targetUser), skipping")
                return
            }

            // Parse scheduledFor if present (milliseconds)
            val scheduledFor = if (scheduledForStr.isNotBlank()) {
                try { scheduledForStr.toLong() } catch (_: Exception) { null }
            } else {
                null
            }
            val now = System.currentTimeMillis()

            // If scheduledFor > now, schedule locally instead of displaying immediately (0 extra Firestore reads)
            if (scheduledFor != null && scheduledFor > now) {
                FirestoreOverlayBackgroundService.scheduleScheduledCheck(
                    context = applicationContext,
                    docId = docId,
                    collection = if (type == "overlay") "overlays" else "notifications",
                    scheduledForMs = scheduledFor
                )
                Log.d(TAG, "Scheduled overlay/notification for future: docId=$docId, scheduledFor=$scheduledFor")
            } else {
                // === EVENT-DRIVEN HANDLING (ZERO EXTRA FIRESTORE READS) ===

                // Mark as seen locally to prevent duplicate display
                if (docId.isNotBlank()) {
                    if (type == "overlay") {
                        FirestoreOverlayBackgroundService.markOverlaySeenLocally(applicationContext, docId)
                    } else {
                        FirestoreOverlayBackgroundService.markNotificationSeenLocally(applicationContext, docId)
                    }
                }

                // 1. Handle overlay type via Android 14 ForegroundService (specialUse + START_STICKY)
                if (type == "overlay") {
                    val cachedSoundFile = SoundCacheManager.getOrDownloadSoundFile(applicationContext, soundUrl)
                    val channelId = if (soundUrl.isBlank()) {
                        SoundCacheManager.ensureDefaultChannels(applicationContext)
                        SoundCacheManager.OVERLAY_CHANNEL_ID
                    } else {
                        SoundCacheManager.getChannelForSound(applicationContext, soundUrl, cachedSoundFile)
                    }

                    // Launch UrgentOverlayWindowService as a sticky ForegroundService so overlays launch
                    // reliably on Android 14 even when the app is backgrounded or the device is locked.
                    UrgentOverlayWindowService.startOverlayForegroundService(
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
                        targetUserUid = targetUserUid,
                        targetUserEmail = effectiveTargetEmail,
                        targetUser = targetUser
                    )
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
                        targetUserUid = targetUserUid,
                        targetUserEmail = effectiveTargetEmail,
                        targetUser = targetUser
                    )
                }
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