package com.kashish.world

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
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
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Truecaller-Style System Overlay Renderer & Service (SYSTEM_ALERT_WINDOW):
 * Displays a romantic popup card directly over other apps (Instagram, WhatsApp, YouTube, Home Screen)
 * even when Kashish's World is closed or in the background.
 *
 * Uses a direct Application-Context WindowManager renderer (`showOverlayDirectly`) so Android 12-14
 * NEVER blocks overlay popups with `BackgroundServiceStartNotAllowedException` when the app is backgrounded.
 */
class UrgentOverlayWindowService : Service() {

    companion object {
        private const val TAG = "UrgentOverlayWindow"
        private val ioExecutor = Executors.newSingleThreadExecutor()
        private val mainHandler = Handler(Looper.getMainLooper())

        @Volatile
        private var activeWindowManager: WindowManager? = null

        @Volatile
        private var activeOverlayRootView: View? = null

        @Volatile
        private var currentOverlayDocId: String = ""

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
            onAttached: (() -> Unit)? = null,
            onBlockedByOem: (() -> Unit)? = null
        ): Boolean {
            val appCtx = context.applicationContext

            // Check user targeting before showing
            if (targetUserUid.isNotBlank()) {
                val currentUserUid = PermissionReporter.getSavedUserUid(appCtx).trim()
                if (!targetUserUid.equals(currentUserUid, ignoreCase = true)) {
                    Log.d(TAG, "Overlay not for this user (target=$targetUserUid, current=$currentUserUid), skipping")
                    return false
                }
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
                    targetUserUid = targetUserUid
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
            targetUserUid: String = ""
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

            val kickerView = TextView(appCtx).apply {
                text = "♥ A SPECIAL NOTE FOR KASHISH ♥"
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
                    targetUserUid = targetUserUid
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
                    targetUserUid = targetUserUid
                )
                false
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        CallAndOverlayHelper.wakeUpScreenImmediately(this, 18_000L)

        val overlayDocId = intent.getStringExtra("overlayDocId") ?: ""
        val title = intent.getStringExtra("title") ?: "Thinking of You 💖"
        val message = intent.getStringExtra("message") ?: "Jay sent you a special note right now!"
        val imageUrl = intent.getStringExtra("imageUrl") ?: ""
        val theme = intent.getStringExtra("theme")
            ?: intent.getStringExtra("popupColor")
            ?: "velvet-rose"
        val fontStyle = intent.getStringExtra("fontStyle") ?: "romantic-serif"
        val phoneNumber = intent.getStringExtra("phoneNumber") ?: ""
        val buttonItemsJson = intent.getStringExtra("buttonItems")
            ?: intent.getStringExtra("buttonItemsJson")
            ?: ""
        val buttonsJson = intent.getStringExtra("buttons")
            ?: intent.getStringExtra("buttonsJson")
            ?: ""
        val notificationId = intent.getIntExtra("notificationId", CallAndOverlayHelper.URGENT_NOTIFICATION_ID)
        val targetUserUid = intent.getStringExtra("targetUserUid") ?: ""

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
            onBlockedByOem = { stopSelf() }
        )

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        dismissActiveOverlay()
        super.onDestroy()
    }
}
