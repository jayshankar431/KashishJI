package com.kashish.world

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

/**
 * Native AndroidX Media3 [MediaSessionService]:
 * - Hosts the single shared ExoPlayer instance on the main application looper (zero duplicate players).
 * - Preserves seamless background playback across Compose navigation, Activity recreation, and screen lock.
 * - Exposes rich lock-screen, notification-shade, Bluetooth, and wired headset transport controls
 *   (including Next / Previous routing into [NativeMusicSession] queue via [ForwardingPlayer]).
 */
@OptIn(markerClass = [UnstableApi::class])
@Suppress("UnsafeOptInUsageError")
class KashishMediaSessionService : MediaSessionService() {

    companion object {
        private const val TAG = "KashishMediaSessionSvc"

        /**
         * Ensures the Media3 service is started cleanly before playback begins.
         * Uses regular startService so Android 12-14 never throws ForegroundServiceDidNotStartInTimeException
         * while stream resolution is still in progress; Media3 promotes to foreground automatically once playing.
         */
        fun ensureStarted(context: Context) {
            if (NativeMusicPlayerEngine.isMediaSessionServiceActive) return
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, KashishMediaSessionService::class.java)
            try {
                appCtx.startService(intent)
            } catch (e: Exception) {
                Log.w(TAG, "Unable to start KashishMediaSessionService directly: ${e.message}")
            }
        }

        /**
         * Asynchronously binds a Media3 [MediaController] to this service without blocking the main thread,
         * keeping the MediaSession lifecycle attached across UI navigation.
         */
        fun connectControllerAsync(context: Context): ListenableFuture<MediaController> {
            val appCtx = context.applicationContext
            val sessionToken = SessionToken(appCtx, ComponentName(appCtx, KashishMediaSessionService::class.java))
            return MediaController.Builder(appCtx, sessionToken).buildAsync()
        }
    }

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        // Media3 strictly requires ExoPlayer & MediaSession creation on the application main looper.
        val appCtx = applicationContext
        val exoPlayer = NativeMusicPlayerEngine.obtainOrCreatePlayerOnMain(appCtx)

        // Wrap ExoPlayer in a ForwardingPlayer so lock-screen / Bluetooth Next & Previous controls
        // stay enabled and delegate cleanly to NativeMusicSession's dynamic queue even while Activity is closed.
        val queueAwarePlayer = object : ForwardingPlayer(exoPlayer) {
            override fun getAvailableCommands(): Player.Commands {
                return super.getAvailableCommands()
                    .buildUpon()
                    .add(Player.COMMAND_SEEK_TO_NEXT)
                    .add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
                    .add(Player.COMMAND_SEEK_TO_PREVIOUS)
                    .add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
                    .build()
            }

            override fun isCommandAvailable(command: Int): Boolean {
                return when (command) {
                    Player.COMMAND_SEEK_TO_NEXT,
                    Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
                    Player.COMMAND_SEEK_TO_PREVIOUS,
                    Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> true
                    else -> super.isCommandAvailable(command)
                }
            }

            override fun hasNextMediaItem(): Boolean = true

            override fun hasPreviousMediaItem(): Boolean = true

            override fun seekToNext() {
                NativeMusicPlayerEngine.dispatchSkipNext(appCtx)
            }

            override fun seekToNextMediaItem() {
                NativeMusicPlayerEngine.dispatchSkipNext(appCtx)
            }

            override fun seekToPrevious() {
                NativeMusicPlayerEngine.dispatchSkipPrevious(appCtx)
            }

            override fun seekToPreviousMediaItem() {
                NativeMusicPlayerEngine.dispatchSkipPrevious(appCtx)
            }
        }

        val openMusicIntent = Intent(appCtx, MainActivity::class.java).apply {
            putExtra("open_section", "music")
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val sessionActivityPi = PendingIntent.getActivity(
            appCtx,
            4011,
            openMusicIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, queueAwarePlayer)
            .setId("kashish_media3_session")
            .setSessionActivity(sessionActivityPi)
            .build()

        NativeMusicPlayerEngine.isMediaSessionServiceActive = true
        // Dismiss any legacy manual notification so Media3's MediaNotificationProvider owns lock-screen controls cleanly
        CallAndOverlayHelper.dismissMusicNotification(appCtx)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        val keepAlive = player != null && (
            player.isPlaying ||
                player.playWhenReady ||
                player.playbackState == Player.STATE_BUFFERING ||
                NativeMusicPlayerEngine.hasActivePlaybackSession()
            )
        if (!keepAlive) {
            stopSelf()
            super.onTaskRemoved(rootIntent)
        }
        // When keepAlive is true, intentionally do NOT call super.onTaskRemoved(rootIntent)
        // or stopSelf(), keeping the foreground media playback service completely independent
        // of Activity / Recent Apps task removal.
    }

    override fun onDestroy() {
        NativeMusicPlayerEngine.isMediaSessionServiceActive = false
        try {
            mediaSession?.release()
        } catch (_: Exception) {}
        mediaSession = null
        NativeMusicPlayerEngine.releaseIfIdle(fromService = true)
        super.onDestroy()
    }
}
