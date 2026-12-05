package com.kashish.world

import android.app.KeyguardManager
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Truecaller-Style System Overlay ForegroundService & Window Renderer (SYSTEM_ALERT_WINDOW):
 * Displays a romantic popup card directly over other apps (Instagram, WhatsApp, YouTube, Home Screen)
 * or wakes the lockscreen via FullScreenIntent even when the app is in the background or device is locked.
 *
 * Runs as an Android 14 `specialUse` ForegroundService returning `START_STICKY` so high-priority FCM
 * deliveries can reliably launch overlays from background/locked state without OS restrictions.
 */
class UrgentOverlayWindowService : Service() {

    companion object {
        private const val TAG = "UrgentOverlayWindow"
        private const val PREFS_NAME = "kashish_app_prefs"
        private const val KEY_PENDING_STICKY_OVERLAY = "pending_sticky_overlay_payload"
        private val ioExecutor = Executors.newSingleThreadExecutor()
        private val mainHandler = Handler(Looper.getMainLooper())

        @Volatile
        private var activeWindowManager: WindowManager? = null

        @Volatile
        private var activeOverlayRootView: View? = null

        @Volatile
        private var currentOverlayDocId: String = ""

        /**
         * Launches UrgentOverlayWindowService as an Android 14 ForegroundService (`specialUse`)
         * with a sticky intent so the overlay displays even when the app is backgrounded or the
         * device is locked. Strictly checks targetUserEmail against the logged-in user first.
         */
        fun startOverlayForegroundService(
            context: Context,
            overlayDocId: String = "",
            title: String,
            message: String,
            imageUrl: String = "",
            theme: String = "velvet-rose",
            fontStyle: String = "romantic-serif",
            soundUrl: String = "",
            buttonItemsJson: String = "",
            buttonsJson: String = "",
            phoneNumber: String = "",
            channelId: String = SoundCacheManager.OVERLAY_CHANNEL_ID,
            notificationId: Int = CallAndOverlayHelper.URGENT_NOTIFICATION_ID,
            targetUserUid: String = "",
            targetUserEmail: String = "",
            targetUser: String = ""
        ) {
            val appCtx = context.applicationContext

            val effectiveTargetEmail = when {
                targetUserEmail.trim().isNotBlank() -> targetUserEmail.trim()
                targetUser.trim().contains("@") -> targetUser.trim()
                else -> ""
            }
            if (effectiveTargetEmail.isNotBlank()) {
                val loggedInEmail = PermissionReporter.getSavedUserEmail(appCtx).trim()
                if (loggedInEmail.isBlank() || !loggedInEmail.equals(effectiveTargetEmail, ignoreCase = true)) {
                    Log.d(
                        TAG,
                        "Skipping ForegroundService overlay: targetUserEmail mismatch (target=$effectiveTargetEmail, loggedIn=$loggedInEmail)"
                    )
                    return
                }
            }

            if (!PermissionReporter.isTargetedToCurrentUser(
                    context = appCtx,
                    targetUserUid = targetUserUid,
                    targetUserEmail = targetUserEmail,
                    targetUser = targetUser
                )
            ) {
                Log.d(TAG, "Skipping ForegroundService overlay: not targeted to current user")
                return
            }

            val serviceIntent = Intent(appCtx, UrgentOverlayWindowService::class.java).apply {
                putExtra("overlayDocId", overlayDocId)
                putExtra("title", title)
                putExtra("message", message)
                putExtra("imageUrl", imageUrl)
                putExtra("theme", theme)
                putExtra("popupColor", theme)
                putExtra("fontStyle", fontStyle)
                putExtra("soundUrl", soundUrl)
                putExtra("phoneNumber", phoneNumber)
                putExtra("buttonItems", buttonItemsJson)
                putExtra("buttons", buttonsJson)
                putExtra("channelId", channelId)
                putExtra("notificationId", notificationId)
                putExtra("targetUserUid", targetUserUid)
                putExtra("targetUserEmail", targetUserEmail)
                putExtra("targetUser", targetUser)
            }

            try {
                ContextCompat.startForegroundService(appCtx, serviceIntent)
            } catch (e: Exception) {
                Log.w(TAG, "startForegroundService blocked (${e.javaClass.simpleName}: ${e.message}); falling back to direct trigger")
                CallAndOverlayHelper.triggerTruecallerOverlay(
                    context = appCtx,
                    overlayDocId = overlayDocId,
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
                    targetUserEmail = targetUserEmail,
                    targetUser = targetUser
                )
            }
        }

        private fun savePendingOverlayPayload(
            context: Context,
            overlayDocId: String,
            title: String,
            message: String,
            imageUrl: String,
            theme: String,
            fontStyle: String,
            soundUrl: String,
            phoneNumber: String,
            buttonItemsJson: String,
            buttonsJson: String,
            channelId: String,
            notificationId: Int,
            targetUserUid: String,
            targetUserEmail: String,
            targetUser: String
        ) {
            try {
                val obj = JSONObject().apply {
                    put("overlayDocId", overlayDocId)
                    put("title", title)
                    put("message", message)
                    put("imageUrl", imageUrl)
                    put("theme", theme)
                    put("fontStyle", fontStyle)
                    put("soundUrl", soundUrl)
                    put("phoneNumber", phoneNumber)
                    put("buttonItems", buttonItemsJson)
                    put("buttons", buttonsJson)
                    put("channelId", channelId)
                    put("notificationId", notificationId)
                    put("targetUserUid", targetUserUid)
                    put("targetUserEmail", targetUserEmail)
                    put("targetUser", targetUser)
                    put("savedAt", System.currentTimeMillis())
                }
                context.applicationContext
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_PENDING_STICKY_OVERLAY, obj.toString())
                    .apply()
            } catch (_: Exception) {}
        }

        private fun loadPendingOverlayPayload(context: Context): JSONObject? {
            return try {
                val raw = context.applicationContext
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getString(KEY_PENDING_STICKY_OVERLAY, "")
                    .orEmpty()
                if (raw.isBlank()) return null
                val obj = JSONObject(raw)
                val savedAt = obj.optLong("savedAt", 0L)
                // Expire stale sticky payloads older than 15 minutes
                if (savedAt > 0L && (System.currentTimeMillis() - savedAt) > 15 * 60 * 1000L) {
                    clearPendingOverlayPayload(context)
                    return null
                }
                obj
            } catch (_: Exception) {
                null
            }
        }

        fun clearPendingOverlayPayload(context: Context) {
            try {
                context.applicationContext
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .remove(KEY_PENDING_STICKY_OVERLAY)
                    .apply()
            } catch (_: Exception) {}
        }

        fun dismissActiveOverlay() {
            val removeAction = Runnable {
                removeActiveOverlayViewOnMain()
                currentOverlayDocId = ""
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                removeAction.run()
            } else {
                mainHandler.post(removeAction)
            }
        }

        /**
         * Renders the TYPE_APPLICATION_OVERLAY popup directly on the application's WindowManager
         * on the main thread without requiring `startService()` (which Android 12+ blocks from background).
         * Returns true if attached or posted successfully, or false if SYSTEM_ALERT_WINDOW is unavailable.
         * Respects user targeting via targetUserUid (empty = broadcast to all).
         */
        fun showOverlayDirectly(
            context: Context,
            overlayDocId: String,
            title: String,
            message: String,
            imageUrl: String,
            theme: String,
            fontStyle: String,
            phoneNumber: String,
            buttonItemsJson: String,
            buttonsJson: String,
            notificationId: Int,
            targetUserUid: String = "",
            targetUserEmail: String = "",
            targetUser: String = "",
            onAttached: (() -> Unit)? = null,
            onBlockedByOem: (() -> Unit)? = null
        ): Boolean {
            val appCtx = context.applicationContext

            // Check strict user targeting (UID + Email + Username) before showing
            if (!PermissionReporter.isTargetedToCurrentUser(
                    context = appCtx,
                    targetUserUid = targetUserUid,
                    targetUserEmail = targetUserEmail,
                    targetUser = targetUser
                )
            ) {
                Log.d(TAG, "Overlay not for this user (targetUid=$targetUserUid, targetEmail=$targetUserEmail), skipping")
                return false
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(appCtx)) {
                return false
            }
            if (phoneNumber.isNotBlank()) {
                CallAndOverlayHelper.saveCachedPhoneNumber(appCtx, phoneNumber)
            }
            val buttons = CallAndOverlayHelper.parseButtonSpecs(buttonItemsJson, buttonsJson)

            val renderTask = Runnable {
                val attached = attachOverlayOnMain(
                    appCtx = appCtx,
                    overlayDocId = overlayDocId,
                    title = title,
                    message = message,
                    imageUrl = imageUrl,
                    theme = theme,
                    fontStyle = fontStyle,
                    phoneNumber = phoneNumber,
                    buttonItemsJson = buttonItemsJson,
                    buttonsJson = buttonsJson,
                    buttons = buttons,
                    notificationId = notificationId,
                    targetUserUid = targetUserUid,
                    targetUserEmail = targetUserEmail,
                    targetUser = targetUser
                )
                if (attached) {
                    onAttached?.invoke()
                } else {
                    onBlockedByOem?.invoke()
                }
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                renderTask.run()
            } else {
                mainHandler.post(renderTask)
            }
            return true
        }

        private data class NativeOverlayPalette(
            val cardColors: IntArray,
            val borderColor: Int,
            val kickerColor: Int,
            val titleColor: Int,
            val bodyColor: Int,
            val quoteBgColor: Int,
            val primaryBtnColors: IntArray,
            val secondaryBtnBg: Int,
            val secondaryBtnText: Int,
            val badgeBgColor: Int
        )

        private fun resolvePalette(themeKey: String): NativeOverlayPalette {
            return when (themeKey.lowercase()) {
                "golden-letter", "amber" -> NativeOverlayPalette(
                    cardColors = intArrayOf(Color.parseColor("#261509"), Color.parseColor("#160B04"), Color.parseColor("#2B1708")),
                    borderColor = Color.parseColor("#66FBBF24"),
                    kickerColor = Color.parseColor("#FCD34D"),
                    titleColor = Color.parseColor("#FFFBEB"),
                    bodyColor = Color.parseColor("#FEF3C7"),
                    quoteBgColor = Color.parseColor("#1AFBBF24"),
                    primaryBtnColors = intArrayOf(Color.parseColor("#F59E0B"), Color.parseColor("#D97706")),
                    secondaryBtnBg = Color.parseColor("#22FBBF24"),
                    secondaryBtnText = Color.parseColor("#FEF3C7"),
                    badgeBgColor = Color.parseColor("#33F59E0B")
                )
                "soft-blush" -> NativeOverlayPalette(
                    cardColors = intArrayOf(Color.parseColor("#FFF5F8"), Color.parseColor("#FFE6F0"), Color.parseColor("#FFF0F5")),
                    borderColor = Color.parseColor("#55D6336C"),
                    kickerColor = Color.parseColor("#BE185D"),
                    titleColor = Color.parseColor("#4A0E27"),
                    bodyColor = Color.parseColor("#5C1634"),
                    quoteBgColor = Color.parseColor("#15D6336C"),
                    primaryBtnColors = intArrayOf(Color.parseColor("#E11D48"), Color.parseColor("#BE185D")),
                    secondaryBtnBg = Color.parseColor("#1AD6336C"),
                    secondaryBtnText = Color.parseColor("#4A0E27"),
                    badgeBgColor = Color.parseColor("#24E11D48")
                )
                "starlight-night", "indigo", "purple" -> NativeOverlayPalette(
                    cardColors = intArrayOf(Color.parseColor("#111827"), Color.parseColor("#1E1B4B"), Color.parseColor("#191332")),
                    borderColor = Color.parseColor("#59C4B5FD"),
                    kickerColor = Color.parseColor("#C4B5FD"),
                    titleColor = Color.parseColor("#F5F3FF"),
                    bodyColor = Color.parseColor("#EDE9FE"),
                    quoteBgColor = Color.parseColor("#1AC4B5FD"),
                    primaryBtnColors = intArrayOf(Color.parseColor("#8B5CF6"), Color.parseColor("#EC4899")),
                    secondaryBtnBg = Color.parseColor("#1FFFFFFF"),
                    secondaryBtnText = Color.parseColor("#EDE9FE"),
                    badgeBgColor = Color.parseColor("#338B5CF6")
                )
                else -> NativeOverlayPalette( // "velvet-rose" default
                    cardColors = intArrayOf(Color.parseColor("#260E36"), Color.parseColor("#150722"), Color.parseColor("#2B0F2E")),
                    borderColor = Color.parseColor("#66F472B6"),
                    kickerColor = Color.parseColor("#F9A8D4"),
                    titleColor = Color.parseColor("#FFF1F2"),
                    bodyColor = Color.parseColor("#FCE7F3"),
                    quoteBgColor = Color.parseColor("#14FFFFFF"),
                    primaryBtnColors = intArrayOf(Color.parseColor("#F43F5E"), Color.parseColor("#DB2777")),
                    secondaryBtnBg = Color.parseColor("#1FFFFFFF"),
                    secondaryBtnText = Color.parseColor("#FCE7F3"),
                    badgeBgColor = Color.parseColor("#33F43F5E")
                )
            }
        }

        private fun resolveTypeface(fontStyle: String, isTitle: Boolean): Typeface {
            return when (fontStyle.lowercase()) {
                "romantic-serif" -> if (isTitle) Typeface.create(Typeface.SERIF, Typeface.BOLD) else Typeface.SANS_SERIF
                "handwriting", "calligraphy" -> Typeface.create("cursive", if (isTitle) Typeface.BOLD else Typeface.NORMAL)
                else -> if (isTitle) Typeface.DEFAULT_BOLD else Typeface.SANS_SERIF
            }
        }

        private fun dp(context: Context, value: Int): Int {
            return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value.toFloat(),
                context.resources.displayMetrics
            ).toInt()
        }

        private fun removeActiveOverlayViewOnMain() {
            val view = activeOverlayRootView
            activeOverlayRootView = null
            if (view != null) {
                try {
                    activeWindowManager?.removeViewImmediate(view)
                } catch (_: Exception) {
                    try {
                        activeWindowManager?.removeView(view)
                    } catch (_: Exception) {}
                }
            }
        }

        private fun attachOverlayOnMain(
            appCtx: Context,
            overlayDocId: String,
            title: String,
            message: String,
            imageUrl: String,
            theme: String,
            fontStyle: String,
            phoneNumber: String,
            buttonItemsJson: String,
            buttonsJson: String,
            buttons: List<OverlayButtonSpec>,
            notificationId: Int,
            targetUserUid: String = "",
            targetUserEmail: String = "",
            targetUser: String = ""
        ): Boolean {
            if (overlayDocId.isNotBlank() && currentOverlayDocId == overlayDocId && activeOverlayRootView != null) {
                return true
            }
            if (currentOverlayDocId.isNotBlank() && currentOverlayDocId != overlayDocId) {
                FirestoreOverlayBackgroundService.markOverlayDismissedInFirestore(
                    appCtx,
                    currentOverlayDocId,
                    "replaced_by_new_overlay"
                )
            }
            currentOverlayDocId = overlayDocId
            removeActiveOverlayViewOnMain()

            val wm = appCtx.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return false
            activeWindowManager = wm
            val palette = resolvePalette(theme)

            val backdrop = FrameLayout(appCtx).apply {
                setBackgroundColor(Color.parseColor("#CC0A0412"))
                setPadding(dp(appCtx, 20), dp(appCtx, 32), dp(appCtx, 20), dp(appCtx, 32))
                isClickable = true
                isFocusable = true
                isFocusableInTouchMode = true
                setOnClickListener {
                    // Compulsory response: tapping backdrop does not dismiss
                }
                setOnKeyListener { _, keyCode, event ->
                    if (keyCode == android.view.KeyEvent.KEYCODE_BACK) {
                        if (event.action == android.view.KeyEvent.ACTION_UP) {
                            android.widget.Toast.makeText(
                                appCtx,
                                "Please tap a button below to reply 💖",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                        true
                    } else {
                        false
                    }
                }
            }

            val cardBg = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                palette.cardColors
            ).apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(appCtx, 28).toFloat()
                setStroke(dp(appCtx, 2), palette.borderColor)
            }

            val scrollView = ScrollView(appCtx).apply {
                isFillViewport = false
                overScrollMode = View.OVER_SCROLL_NEVER
            }

            val cardWrapper = FrameLayout(appCtx).apply {
                background = cardBg
                setPadding(dp(appCtx, 22), dp(appCtx, 22), dp(appCtx, 22), dp(appCtx, 22))
            }

            val card = LinearLayout(appCtx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(appCtx, 4), dp(appCtx, 8), dp(appCtx, 4), dp(appCtx, 4))
            }

            val recipientLabel = PermissionReporter.getSavedUserName(appCtx)
                .takeIf { it.isNotBlank() && !it.equals("User", ignoreCase = true) }
                ?.uppercase()
                ?: "YOU"
            val kickerView = TextView(appCtx).apply {
                text = "♥ A SPECIAL NOTE FOR $recipientLabel ♥"
                setTextColor(palette.kickerColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                letterSpacing = 0.08f
            }
            card.addView(
                kickerView,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(appCtx, 12) }
            )

            val heartBadge = ImageView(appCtx).apply {
                setImageResource(R.drawable.ic_notification_large)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            card.addView(
                heartBadge,
                LinearLayout.LayoutParams(dp(appCtx, 72), dp(appCtx, 72)).apply { bottomMargin = dp(appCtx, 12) }
            )

            if (imageUrl.isNotBlank() && (imageUrl.startsWith("http://") || imageUrl.startsWith("https://"))) {
                val imageView = ImageView(appCtx).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    visibility = View.GONE
                }
                card.addView(
                    imageView,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(appCtx, 165)
                    ).apply { bottomMargin = dp(appCtx, 14) }
                )
                ioExecutor.execute {
                    try {
                        val conn = (URL(imageUrl).openConnection() as HttpURLConnection).apply {
                            connectTimeout = 7000
                            readTimeout = 7000
                        }
                        val bmp = conn.inputStream.use { BitmapFactory.decodeStream(it) }
                        if (bmp != null) {
                            mainHandler.post {
                                heartBadge.visibility = View.GONE
                                imageView.setImageBitmap(bmp)
                                imageView.visibility = View.VISIBLE
                            }
                        }
                    } catch (_: Exception) {}
                }
            }

            val titleView = TextView(appCtx).apply {
                text = title
                setTextColor(palette.titleColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 23f)
                typeface = resolveTypeface(fontStyle, isTitle = true)
                gravity = Gravity.CENTER
            }
            card.addView(
                titleView,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(appCtx, 12) }
            )

            val messageBg = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(appCtx, 18).toFloat()
                setColor(palette.quoteBgColor)
                setStroke(dp(appCtx, 1), palette.borderColor)
            }
            val messageView = TextView(appCtx).apply {
                text = message
                setTextColor(palette.bodyColor)
                setTextSize(
                    TypedValue.COMPLEX_UNIT_SP,
                    if (fontStyle.lowercase() == "handwriting") 18f else 15.5f
                )
                typeface = resolveTypeface(fontStyle, isTitle = false)
                gravity = Gravity.CENTER
                background = messageBg
                setPadding(dp(appCtx, 16), dp(appCtx, 14), dp(appCtx, 16), dp(appCtx, 14))
            }
            card.addView(
                messageView,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(appCtx, 18) }
            )

            buttons.forEachIndexed { idx, btnSpec ->
                val isPrimary = idx == 0 || btnSpec.action == "call_now"
                val btnDrawable = if (isPrimary) {
                    GradientDrawable(
                        GradientDrawable.Orientation.LEFT_RIGHT,
                        palette.primaryBtnColors
                    ).apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(appCtx, 14).toFloat()
                    }
                } else {
                    GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(appCtx, 14).toFloat()
                        setColor(palette.secondaryBtnBg)
                        setStroke(dp(appCtx, 1), palette.borderColor)
                    }
                }

                val btn = Button(appCtx).apply {
                    text = btnSpec.label
                    isAllCaps = false
                    setTextColor(if (isPrimary) Color.WHITE else palette.secondaryBtnText)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                    typeface = Typeface.DEFAULT_BOLD
                    background = btnDrawable
                    setPadding(dp(appCtx, 16), dp(appCtx, 12), dp(appCtx, 16), dp(appCtx, 12))
                    setOnClickListener {
                        currentOverlayDocId = ""
                        clearPendingOverlayPayload(appCtx)
                        removeActiveOverlayViewOnMain()
                        CallAndOverlayHelper.executeButtonSpec(
                            context = appCtx,
                            button = btnSpec,
                            defaultPhone = phoneNumber,
                            notificationId = notificationId,
                            overlayDocId = overlayDocId
                        )
                        try {
                            appCtx.stopService(Intent(appCtx, UrgentOverlayWindowService::class.java))
                        } catch (_: Exception) {}
                    }
                }

                card.addView(
                    btn,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(appCtx, 8) }
                )
            }

            cardWrapper.addView(
                card,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
                )
            )

            scrollView.addView(
                cardWrapper,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
            )

            backdrop.addView(
                scrollView,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
            )

            val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

            @Suppress("DEPRECATION")
            val layoutParams = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                windowType,
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }

            return try {
                wm.addView(backdrop, layoutParams)
                activeOverlayRootView = backdrop
                backdrop.requestFocus()
                true
            } catch (e: Exception) {
                Log.w(TAG, "Direct TYPE_APPLICATION_OVERLAY attach blocked: ${e.message}")
                currentOverlayDocId = ""
                val fallbackIntent = CallAndOverlayHelper.buildFallbackOverlayIntent(
                    context = appCtx,
                    overlayDocId = overlayDocId,
                    title = title,
                    message = message,
                    imageUrl = imageUrl,
                    theme = theme,
                    fontStyle = fontStyle,
                    phoneNumber = phoneNumber,
                    buttonItemsJson = buttonItemsJson,
                    buttonsJson = buttonsJson,
                    notificationId = notificationId,
                    targetUserUid = targetUserUid,
                    targetUserEmail = targetUserEmail,
                    targetUser = targetUser
                )
                try {
                    appCtx.startActivity(fallbackIntent)
                } catch (_: Exception) {}
                CallAndOverlayHelper.postOverlayFullScreenNotification(
                    context = appCtx,
                    overlayDocId = overlayDocId,
                    title = title,
                    message = message,
                    imageUrl = imageUrl,
                    theme = theme,
                    fontStyle = fontStyle,
                    phoneNumber = phoneNumber,
                    buttonItemsJson = buttonItemsJson,
                    buttonsJson = buttonsJson,
                    notificationId = notificationId,
                    targetUserUid = targetUserUid,
                    targetUserEmail = targetUserEmail,
                    targetUser = targetUser
                )
                false
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun promoteToForeground(
        overlayDocId: String,
        title: String,
        message: String,
        imageUrl: String,
        theme: String,
        fontStyle: String,
        phoneNumber: String,
        buttonItemsJson: String,
        buttonsJson: String,
        notificationId: Int,
        channelId: String,
        targetUserUid: String,
        targetUserEmail: String,
        targetUser: String
    ) {
        val fgNotification = CallAndOverlayHelper.buildOverlayFullScreenNotification(
            context = applicationContext,
            overlayDocId = overlayDocId,
            title = title,
            message = message,
            imageUrl = imageUrl,
            theme = theme,
            fontStyle = fontStyle,
            phoneNumber = phoneNumber,
            buttonItemsJson = buttonItemsJson,
            buttonsJson = buttonsJson,
            notificationId = notificationId,
            channelId = channelId,
            targetUserUid = targetUserUid,
            targetUserEmail = targetUserEmail,
            targetUser = targetUser
        )

        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }

        try {
            ServiceCompat.startForeground(this, notificationId, fgNotification, fgsType)
        } catch (e: Exception) {
            Log.e(TAG, "ServiceCompat.startForeground error: ${e.message}", e)
        }

        val cleanImageUrl = imageUrl.trim()
        if (cleanImageUrl.startsWith("http://") || cleanImageUrl.startsWith("https://")) {
            ioExecutor.execute {
                val downloadedAvatar = CallAndOverlayHelper.loadNotificationAvatarBitmap(applicationContext, cleanImageUrl)
                if (downloadedAvatar != null) {
                    mainHandler.post {
                        try {
                            val updatedNotification = CallAndOverlayHelper.buildOverlayFullScreenNotification(
                                context = applicationContext,
                                overlayDocId = overlayDocId,
                                title = title,
                                message = message,
                                imageUrl = imageUrl,
                                theme = theme,
                                fontStyle = fontStyle,
                                phoneNumber = phoneNumber,
                                buttonItemsJson = buttonItemsJson,
                                buttonsJson = buttonsJson,
                                notificationId = notificationId,
                                channelId = channelId,
                                targetUserUid = targetUserUid,
                                targetUserEmail = targetUserEmail,
                                targetUser = targetUser,
                                avatarOverride = downloadedAvatar
                            )
                            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                            nm?.notify(notificationId, updatedNotification)
                        } catch (_: Exception) {}
                    }
                }
            }
        }
    }

    private fun stopForegroundAndSelf() {
        try {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        } catch (_: Exception) {}
        stopSelf()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Restore sticky payload if Android restarted this START_STICKY service with a null intent
        val savedPayload = if (intent == null) loadPendingOverlayPayload(applicationContext) else null
        if (intent == null && savedPayload == null) {
            // Satisfy Android O+ foreground contract before stopping if started via startForegroundService
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                promoteToForeground(
                    overlayDocId = "",
                    title = "Kashishhh 💖",
                    message = "Alert dismissed",
                    imageUrl = "",
                    theme = "velvet-rose",
                    fontStyle = "romantic-serif",
                    phoneNumber = "",
                    buttonItemsJson = "",
                    buttonsJson = "",
                    notificationId = CallAndOverlayHelper.URGENT_NOTIFICATION_ID,
                    channelId = SoundCacheManager.OVERLAY_CHANNEL_ID,
                    targetUserUid = "",
                    targetUserEmail = "",
                    targetUser = ""
                )
            }
            stopForegroundAndSelf()
            return START_NOT_STICKY
        }

        val overlayDocId = intent?.getStringExtra("overlayDocId")
            ?: savedPayload?.optString("overlayDocId", "")
            ?: ""
        val title = intent?.getStringExtra("title")
            ?: savedPayload?.optString("title", "Thinking of You 💖")
            ?: "Thinking of You 💖"
        val message = intent?.getStringExtra("message")
            ?: savedPayload?.optString("message", "Jay sent you a special note right now!")
            ?: "Jay sent you a special note right now!"
        val imageUrl = intent?.getStringExtra("imageUrl")
            ?: savedPayload?.optString("imageUrl", "")
            ?: ""
        val theme = intent?.getStringExtra("theme")
            ?: intent?.getStringExtra("popupColor")
            ?: savedPayload?.optString("theme", "velvet-rose")
            ?: "velvet-rose"
        val fontStyle = intent?.getStringExtra("fontStyle")
            ?: savedPayload?.optString("fontStyle", "romantic-serif")
            ?: "romantic-serif"
        val soundUrl = intent?.getStringExtra("soundUrl")
            ?: savedPayload?.optString("soundUrl", "")
            ?: ""
        val phoneNumber = (intent?.getStringExtra("phoneNumber")
            ?: savedPayload?.optString("phoneNumber", "")
            ?: "").ifBlank { CallAndOverlayHelper.getCachedPhoneNumber(applicationContext) }
        val buttonItemsJson = intent?.getStringExtra("buttonItems")
            ?: intent?.getStringExtra("buttonItemsJson")
            ?: savedPayload?.optString("buttonItems", "")
            ?: ""
        val buttonsJson = intent?.getStringExtra("buttons")
            ?: intent?.getStringExtra("buttonsJson")
            ?: savedPayload?.optString("buttons", "")
            ?: ""
        val channelId = (intent?.getStringExtra("channelId")
            ?: savedPayload?.optString("channelId", "")
            ?: "").ifBlank { SoundCacheManager.OVERLAY_CHANNEL_ID }
        val notificationId = intent?.getIntExtra("notificationId", CallAndOverlayHelper.URGENT_NOTIFICATION_ID)
            ?: savedPayload?.optInt("notificationId", CallAndOverlayHelper.URGENT_NOTIFICATION_ID)
            ?: CallAndOverlayHelper.URGENT_NOTIFICATION_ID
        val targetUserUid = (intent?.getStringExtra("targetUserUid")
            ?: savedPayload?.optString("targetUserUid", "")
            ?: "").trim()
        val targetUserEmail = (intent?.getStringExtra("targetUserEmail")
            ?: savedPayload?.optString("targetUserEmail", "")
            ?: "").trim()
        val targetUser = (intent?.getStringExtra("targetUser")
            ?: savedPayload?.optString("targetUser", "")
            ?: "").trim()

        // Immediately promote to Android 14 specialUse ForegroundService (with FullScreenIntent notification)
        // BEFORE any early return to comply strictly with Android 14 foreground service start timing.
        promoteToForeground(
            overlayDocId = overlayDocId,
            title = title,
            message = message,
            imageUrl = imageUrl,
            theme = theme,
            fontStyle = fontStyle,
            phoneNumber = phoneNumber,
            buttonItemsJson = buttonItemsJson,
            buttonsJson = buttonsJson,
            notificationId = notificationId,
            channelId = channelId,
            targetUserUid = targetUserUid,
            targetUserEmail = targetUserEmail,
            targetUser = targetUser
        )

        // Strict targetUserEmail + multi-field recipient verification inside the ForegroundService
        val effectiveTargetEmail = when {
            targetUserEmail.isNotBlank() -> targetUserEmail
            targetUser.contains("@") -> targetUser
            else -> ""
        }
        val emailMismatch = effectiveTargetEmail.isNotBlank() && run {
            val loggedInEmail = PermissionReporter.getSavedUserEmail(applicationContext).trim()
            loggedInEmail.isBlank() || !loggedInEmail.equals(effectiveTargetEmail, ignoreCase = true)
        }
        if (emailMismatch || !PermissionReporter.isTargetedToCurrentUser(
                context = applicationContext,
                targetUserUid = targetUserUid,
                targetUserEmail = targetUserEmail,
                targetUser = targetUser
            )
        ) {
            Log.d(TAG, "ForegroundService overlay not for current user (targetEmail=$targetUserEmail, targetUid=$targetUserUid), stopping")
            clearPendingOverlayPayload(applicationContext)
            stopForegroundAndSelf()
            return START_NOT_STICKY
        }

        // Persist payload so START_STICKY can restore the overlay if Android reclaims the process before reply
        savePendingOverlayPayload(
            context = applicationContext,
            overlayDocId = overlayDocId,
            title = title,
            message = message,
            imageUrl = imageUrl,
            theme = theme,
            fontStyle = fontStyle,
            soundUrl = soundUrl,
            phoneNumber = phoneNumber,
            buttonItemsJson = buttonItemsJson,
            buttonsJson = buttonsJson,
            channelId = channelId,
            notificationId = notificationId,
            targetUserUid = targetUserUid,
            targetUserEmail = targetUserEmail,
            targetUser = targetUser
        )

        if (overlayDocId.isNotBlank()) {
            FirestoreOverlayBackgroundService.markOverlaySeenLocally(applicationContext, overlayDocId)
        }
        if (phoneNumber.isNotBlank()) {
            CallAndOverlayHelper.saveCachedPhoneNumber(applicationContext, phoneNumber)
        }

        // Wake the screen, vibrate, and play custom sound (if configured)
        CallAndOverlayHelper.wakeUpScreenImmediately(applicationContext, 25_000L)
        CallAndOverlayHelper.vibrateHeartbeat(applicationContext)
        if (soundUrl.isNotBlank() && soundUrl != "silent") {
            SoundCacheManager.playSoundUrlAsync(applicationContext, soundUrl, allowDefaultFallback = false)
        }

        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isScreenInteractive = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
                pm?.isInteractive == true
            } else {
                @Suppress("DEPRECATION")
                pm?.isScreenOn == true
            }
        } catch (_: Exception) {
            true
        }
        val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isKeyguardLocked = try {
            km?.isKeyguardLocked == true
        } catch (_: Exception) {
            false
        }
        val canDraw = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)

        if (canDraw && isScreenInteractive && !isKeyguardLocked) {
            UrgentOverlayFallbackActivity.finishActiveInstance()
            showOverlayDirectly(
                context = applicationContext,
                overlayDocId = overlayDocId,
                title = title,
                message = message,
                imageUrl = imageUrl,
                theme = theme,
                fontStyle = fontStyle,
                phoneNumber = phoneNumber,
                buttonItemsJson = buttonItemsJson,
                buttonsJson = buttonsJson,
                notificationId = notificationId,
                targetUserUid = targetUserUid,
                targetUserEmail = targetUserEmail,
                targetUser = targetUser
            )
        } else {
            // Device is locked, screen was off, or overlay permission unavailable:
            // The ForegroundService notification already carries FullScreenIntent (CATEGORY_CALL / PRIORITY_MAX),
            // and we also launch UrgentOverlayFallbackActivity directly to wake over the lockscreen.
            dismissActiveOverlay()
            val fallbackIntent = CallAndOverlayHelper.buildFallbackOverlayIntent(
                context = applicationContext,
                overlayDocId = overlayDocId,
                title = title,
                message = message,
                imageUrl = imageUrl,
                theme = theme,
                fontStyle = fontStyle,
                phoneNumber = phoneNumber,
                buttonItemsJson = buttonItemsJson,
                buttonsJson = buttonsJson,
                notificationId = notificationId,
                targetUserUid = targetUserUid,
                targetUserEmail = targetUserEmail,
                targetUser = targetUser
            )
            try {
                startActivity(fallbackIntent)
            } catch (e: Exception) {
                Log.w(TAG, "Lockscreen fallback startActivity note (FullScreenIntent active): ${e.message}")
            }
        }

        return START_STICKY
    }

    override fun onDestroy() {
        dismissActiveOverlay()
        try {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        } catch (_: Exception) {}
        super.onDestroy()
    }
}
