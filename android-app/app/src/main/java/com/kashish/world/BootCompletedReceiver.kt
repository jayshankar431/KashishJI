package com.kashish.world

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import java.util.concurrent.Executors

/**
 * Automatically wakes the silent Truecaller-style Firebase Overlay Background Watcher
 * whenever the phone boots up, the app is updated, or the silent heartbeat alarm fires.
 * Uses goAsync() to run the overlay/notification check directly so Android 12-14 background
 * service restrictions never block background overlay delivery.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    companion object {
        private val receiverExecutor = Executors.newSingleThreadExecutor()
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == "com.htc.intent.action.QUICKBOOT_POWERON" ||
            action == FirestoreOverlayBackgroundService.ACTION_SILENT_HEARTBEAT
        ) {
            Log.d("BootCompletedReceiver", "Waking overlay background check on $action")
            val appCtx = context.applicationContext
            val hasFcm = FirestoreOverlayBackgroundService.hasActiveFcmPush(appCtx)
            if (!hasFcm) {
                FirestoreOverlayBackgroundService.scheduleSilentHeartbeat(appCtx)
            }
            FirestoreOverlayBackgroundService.startServiceSafely(appCtx)
            if (hasFcm && action == FirestoreOverlayBackgroundService.ACTION_SILENT_HEARTBEAT) {
                return
            }
            val pendingResult = goAsync()
            receiverExecutor.execute {
                try {
                    if (PermissionReporter.hasValidOrRefreshableSession(appCtx)) {
                        FirestoreOverlayBackgroundService.triggerInitialLaunchCheck(appCtx, respectCooldown = true)
                    }
                } catch (e: Exception) {
                    Log.w("BootCompletedReceiver", "Heartbeat check note: ${e.message}")
                } finally {
                    try {
                        pendingResult.finish()
                    } catch (_: Exception) {}
                }
            }
        }
    }
}
