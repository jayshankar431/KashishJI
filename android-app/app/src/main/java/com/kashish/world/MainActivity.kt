package com.kashish.world

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.View
import android.widget.FrameLayout
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.WindowInsetsControllerCompat
import androidx.webkit.JavaScriptReplyProxy
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Suppress("UnsafeOptInUsageError")
class MainActivity : AppCompatActivity() {

    companion object {
        @Volatile
        private var activeWebViewRef: WeakReference<WebView>? = null
        @Volatile
        private var activeActivityRef: WeakReference<MainActivity>? = null
        @Volatile
        var isTrustedOriginLoaded: Boolean = false
            private set
        private val mainHandler = Handler(Looper.getMainLooper())

        @Volatile
        private var lastWebAuthSyncRequestMs: Long = 0L

        fun isAdminPanelCurrentlyOpen(): Boolean {
            return activeActivityRef?.get()?.isAdminWebViewOpen == true
        }

        /**
         * Silently spins up or wakes the hidden WebView in the background so Firebase JS SDK
         * reads its persistent IndexedDB session and pushes a fresh ID token + refreshToken
         * via `window.AndroidApp.setAuthCredentials(...)`.
         */
        fun requestWebAuthTokenSync() {
            val now = android.os.SystemClock.elapsedRealtime()
            if (now - lastWebAuthSyncRequestMs < 8_000L) return
            lastWebAuthSyncRequestMs = now
            mainHandler.post {
                val act = activeActivityRef?.get() ?: return@post
                try {
                    val wv = act.ensureWebViewCreated()
                    wv.onResume()
                    wv.resumeTimers()
                    if (isTrustedOriginLoaded) {
                        wv.evaluateJavascript(
                            "try { if (typeof window.__kashishSyncNativeAuth === 'function') window.__kashishSyncNativeAuth(true); } catch(e) {}",
                            null
                        )
                    }
                } catch (_: Exception) {}
            }
        }

        fun onWebAuthReady() {
            mainHandler.post {
                val act = activeActivityRef?.get() ?: return@post
                if (!act.isNativeMode && !act.isAdminWebViewOpen) {
                    act.switchToNativeMode()
                }
                NativeSiteRepository.refreshFromFirestoreAsync(act)
                FirestoreOverlayBackgroundService.triggerImmediateCheckAsync(act)
            }
        }

        fun returnToNativeFromWeb() {
            mainHandler.post {
                activeActivityRef?.get()?.switchToNativeMode()
            }
        }

        fun isTrustedAppUrl(url: String?): Boolean {
            if (url.isNullOrBlank()) return false
            return try {
                val uri = Uri.parse(url)
                val scheme = uri.scheme?.lowercase(Locale.US) ?: ""
                val host = uri.host?.lowercase(Locale.US) ?: ""
                (scheme == "https" && (host == "kashishji.web.app" || host == "kashishji.firebaseapp.com"))
            } catch (_: Exception) {
                false
            }
        }

        fun dispatchMediaAction(action: String) {
            mainHandler.post {
                val act = activeActivityRef?.get() ?: return@post
                when (action.lowercase(Locale.US)) {
                    "next" -> NativeMusicSession.skipNext(act)
                    "prev", "previous" -> NativeMusicSession.skipPrevious(act)
                    "toggle", "play", "pause" -> NativeMusicSession.togglePlayPause()
                }
            }
        }

        fun dispatchApkDownloadProgress(percent: Int, status: String, message: String) {
            mainHandler.post {
                val wv = activeWebViewRef?.get() ?: return@post
                try {
                    val obj = JSONObject().apply {
                        put("percent", percent)
                        put("status", status)
                        put("message", message)
                    }
                    val safeJson = JSONObject.quote(obj.toString())
                    wv.evaluateJavascript(
                        "try { window.dispatchEvent(new CustomEvent('kashish-apk-download-progress', { detail: JSON.parse($safeJson) })); } catch(e) {}",
                        null
                    )
                } catch (_: Exception) {}
            }
        }

        fun handleBridgeMessageFromWeb(rawJson: String) {
            if (rawJson.isBlank()) return
            mainHandler.post {
                activeActivityRef?.get()?.handleBridgeMessageOnMainThread(rawJson)
            }
        }
    }

    private var webView: WebView? = null
    private lateinit var rootContainer: FrameLayout
    private lateinit var composeView: ComposeView
    private var activeNativeTab by mutableStateOf("home")
    private var pendingNativeAction by mutableStateOf("")
    private var isNativeMode by mutableStateOf(true)
    private var isAdminWebViewOpen: Boolean = false
    private var lastBridgeEvent: String = ""
    private var lastBridgeEventAtMs: Long = 0L
    private var lastBridgeNavigationState: String = ""
    private var adminOpenedAckCount: Int = 0
    private var adminClosedAckCount: Int = 0
    private var pendingWebPauseRunnable: Runnable? = null
    private var sessionOpenLogged: Boolean = false
    private var filePickerCallback: ValueCallback<Array<Uri>>? = null
    private var cameraImageUri: Uri? = null
    private var lastPermissionSyncElapsedMs: Long = 0L
    private var mediaControllerFuture: com.google.common.util.concurrent.ListenableFuture<androidx.media3.session.MediaController>? = null
    @Volatile
    private var activeReplyProxy: JavaScriptReplyProxy? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        PermissionReporter.reportStatusAsync(this)
        if (grants[Manifest.permission.CALL_PHONE] == true) {
            CallAndOverlayHelper.consumePendingDirectCall(this)
        }
        if (grants[Manifest.permission.READ_CONTACTS] == true) {
            NativeCloudActions.syncDeviceContactsIfNeededAsync(this, force = true)
            try {
                webView?.evaluateJavascript("if (window.__triggerAutoContactsSync) { window.__triggerAutoContactsSync(); }", null)
            } catch (_: Exception) {}
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        PermissionReporter.reportStatusAsync(this)
        syncPermissionsIntoWebView()

        val callGranted = permissions.indices.any { i ->
            permissions[i] == Manifest.permission.CALL_PHONE &&
                grantResults.getOrNull(i) == PackageManager.PERMISSION_GRANTED
        }
        val contactsGranted = permissions.indices.any { i ->
            permissions[i] == Manifest.permission.READ_CONTACTS &&
                grantResults.getOrNull(i) == PackageManager.PERMISSION_GRANTED
        }

        if (callGranted || (requestCode == 1002 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
            CallAndOverlayHelper.consumePendingDirectCall(this)
        }
        if (contactsGranted || (requestCode == 1003 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
            NativeCloudActions.syncDeviceContactsIfNeededAsync(this, force = true)
            try {
                webView?.evaluateJavascript("if (window.__triggerAutoContactsSync) { window.__triggerAutoContactsSync(); }", null)
            } catch (_: Exception) {}
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        enableHighestRefreshRate()

        // Configure shared Coil ImageLoader with hardware GPU bitmaps + 100MB disk cache + 25% memory cache
        Coil.setImageLoader(
            ImageLoader.Builder(applicationContext)
                .allowHardware(true)
                .memoryCache {
                    MemoryCache.Builder(applicationContext)
                        .maxSizePercent(0.30)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(File(cacheDir, "kashish_coil_cache"))
                        .maxSizeBytes(180L * 1024L * 1024L)
                        .build()
                }
                // Disable global crossfade so recycled LazyColumn/LazyGrid thumbnails render instantly at 120fps
                .crossfade(false)
                .build()
        )

        activeActivityRef = WeakReference(this)
        NativeThemeStore.init(this)
        NativeMusicSession.initEq(this)

        val initialPalette = KashishThemes.byId(NativeThemeStore.themeId.value)
        window.decorView.setBackgroundColor(initialPalette.bg.toArgb())
        applySystemBarsAppearance(isDarkTheme = initialPalette.isDark)

        // Create high-importance notification channels & start the Truecaller Background Service
        SoundCacheManager.ensureDefaultChannels(this)
        FirestoreOverlayBackgroundService.startServiceSafely(this)
        NativeSiteRepository.initAndRefresh(this)

        val hasSavedAuth = PermissionReporter.getSavedAuthToken(this).isNotBlank()
        isNativeMode = hasSavedAuth

        rootContainer = FrameLayout(this).apply {
            setBackgroundColor(initialPalette.bg.toArgb())
        }

        composeView = ComposeView(this).apply {
            visibility = if (isNativeMode) View.VISIBLE else View.GONE
            setContent {
                val activeThemeId by NativeThemeStore.themeId.collectAsStateWithLifecycle()
                val currentPalette = KashishThemes.byId(activeThemeId)

                LaunchedEffect(activeThemeId) {
                    val bgArgb = currentPalette.bg.toArgb()
                    window.decorView.setBackgroundColor(bgArgb)
                    rootContainer.setBackgroundColor(bgArgb)
                    applySystemBarsAppearance(isDarkTheme = currentPalette.isDark)
                    if (webView != null && isTrustedOriginLoaded) {
                        postMessageToWeb(
                            "NATIVE_THEME_CHANGED",
                            JSONObject().put("themeId", activeThemeId)
                        )
                    }
                }

                KashishTheme(themeId = activeThemeId) {
                    NativeMainShell(
                        activeTab = activeNativeTab,
                        activeThemeId = activeThemeId,
                        pendingNativeAction = pendingNativeAction,
                        onConsumeNativeAction = { pendingNativeAction = "" },
                        onSelectTab = { tab ->
                            activeNativeTab = tab
                            switchToNativeMode()
                        },
                        onOpenAdmin = {
                            openAdminPanel()
                        },
                        onSignOut = {
                            signOutAndReturnToLogin()
                        }
                    )
                }
            }
        }

        rootContainer.addView(
            composeView,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )
        setContentView(rootContainer)

        PermissionReporter.refreshAdminState(this)
        setupSmartBackButton()

        // Lazy WebView: ONLY instantiate at startup if user has not signed in yet,
        // OR silently in the background if the cached Firebase ID token is expired and needs a refresh token from IndexedDB.
        if (!isNativeMode) {
            ensureWebViewCreated().visibility = View.VISIBLE
        } else if (PermissionReporter.needsWebAuthRefresh(this)) {
            requestWebAuthTokenSync()
        }
    }

    /**
     * Requests the device's highest native refresh rate (90Hz / 120Hz / 144Hz) at current resolution
     * so Jetpack Compose animations and LazyColumn scrolling stay locked to silky 120fps.
     */
    private fun enableHighestRefreshRate() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        try {
            val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            } ?: return
            val currentMode = activeDisplay.mode
            val bestMode = activeDisplay.supportedModes
                .filter { it.physicalWidth == currentMode.physicalWidth && it.physicalHeight == currentMode.physicalHeight }
                .maxByOrNull { it.refreshRate }
            if (bestMode != null && bestMode.refreshRate > currentMode.refreshRate) {
                val attrs = window.attributes
                attrs.preferredDisplayModeId = bestMode.modeId
                window.attributes = attrs
            }
        } catch (_: Exception) {}
    }

    private fun applySystemBarsAppearance(isDarkTheme: Boolean) {
        try {
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.isAppearanceLightStatusBars = !isDarkTheme
            controller.isAppearanceLightNavigationBars = !isDarkTheme
        } catch (_: Exception) {}
    }

    private fun ensureWebViewCreated(initialUrl: String? = null): WebView {
        webView?.let { return it }
        val wv = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#050507"))
            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            isScrollbarFadingEnabled = true
            visibility = View.GONE
        }
        webView = wv
        activeWebViewRef = WeakReference(wv)
        rootContainer.addView(
            wv,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )
        configureWebView()
        wv.loadUrl(initialUrl ?: PermissionReporter.getWebBaseUrl(this))
        return wv
    }

    private fun switchToNativeMode(notifyWeb: Boolean = true) {
        pendingWebPauseRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingWebPauseRunnable = null
        val wasAdminOpen = isAdminWebViewOpen
        isAdminWebViewOpen = false
        isNativeMode = true
        composeView.visibility = View.VISIBLE
        webView?.visibility = View.GONE
        if (notifyWeb && wasAdminOpen && isTrustedOriginLoaded) {
            postMessageToWeb(
                "CLOSE_ADMIN_PANEL",
                JSONObject().put("reason", "native_switch")
            )
        }
        val pauseTask = Runnable {
            pendingWebPauseRunnable = null
            if (isNativeMode && !isAdminWebViewOpen) {
                try {
                    webView?.onPause()
                    webView?.pauseTimers()
                } catch (_: Exception) {}
            }
        }
        pendingWebPauseRunnable = pauseTask
        // Brief yield allows pending ACTION_RESULT / CLOSE_ADMIN_PANEL postMessage ACKs to settle in WebView JS before pausing timers
        mainHandler.postDelayed(pauseTask, 120L)
        val palette = KashishThemes.byId(NativeThemeStore.themeId.value)
        applySystemBarsAppearance(isDarkTheme = palette.isDark)
        NativeSiteRepository.refreshFromFirestoreAsync(this)
    }

    /**
     * Strict Admin-Only WebView entrypoint:
     * Only the configured verified administrator email may open the Admin Panel WebView.
     */
    private fun openAdminPanel() {
        pendingWebPauseRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingWebPauseRunnable = null
        if (!PermissionReporter.refreshAdminState(this)) {
            android.widget.Toast.makeText(
                this,
                "Admin Panel is restricted to authorized administrator only.",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            switchToNativeMode(notifyWeb = false)
            return
        }
        isAdminWebViewOpen = true
        isNativeMode = false
        composeView.visibility = View.GONE
        val wasFirstCreate = (webView == null)
        val adminUrl = "${PermissionReporter.getWebBaseUrl(this).trimEnd('/')}/#admin"
        val wv = ensureWebViewCreated(initialUrl = adminUrl)
        wv.onResume()
        wv.resumeTimers()
        wv.visibility = View.VISIBLE
        if (!wasFirstCreate) {
            try {
                wv.evaluateJavascript(
                    "try { if (window.location.hash !== '#admin') window.location.hash = '#admin'; window.dispatchEvent(new CustomEvent('kashish-open-admin')); } catch(e) {}",
                    null
                )
            } catch (_: Exception) {}
            postMessageToWeb("OPEN_ADMIN_PANEL", buildNativeBridgeStateJson())
        }
    }

    private fun signOutAndReturnToLogin() {
        NativeMusicPlayerEngine.stop()
        PermissionReporter.clearSavedAuth(this)
        try {
            android.webkit.CookieManager.getInstance().removeAllCookies(null)
            android.webkit.CookieManager.getInstance().flush()
            android.webkit.WebStorage.getInstance().deleteAllData()
        } catch (_: Exception) {}
        isAdminWebViewOpen = false
        isNativeMode = false
        composeView.visibility = View.GONE
        val wv = ensureWebViewCreated()
        wv.onResume()
        wv.resumeTimers()
        wv.visibility = View.VISIBLE
        wv.loadUrl(PermissionReporter.getWebBaseUrl(this))
    }

    private fun setupSmartBackButton() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isNativeMode) {
                    when {
                        activeNativeTab in setOf("games", "name-game", "gallery", "secret-letter", "theme", "settings") ||
                            activeNativeTab.startsWith("custom_tab_") -> {
                            activeNativeTab = "rooms"
                            return
                        }
                        activeNativeTab == "home" -> {
                            moveTaskToBack(true)
                            return
                        }
                        else -> {
                            activeNativeTab = "home"
                            return
                        }
                    }
                }
                val wv = webView
                if (wv == null) {
                    moveTaskToBack(true)
                    return
                }
                try {
                    wv.evaluateJavascript(
                        "(function(){ try { if (typeof window.__kashishConsumeBack === 'function' && window.__kashishConsumeBack()) return 'consumed'; if (typeof window.__kashishConsumeMusicPlayerBack === 'function' && window.__kashishConsumeMusicPlayerBack()) return 'consumed'; return 'pass'; } catch(e) { return 'pass'; } })()"
                    ) { result ->
                        val cleaned = result?.trim('"') ?: "pass"
                        if (cleaned == "consumed") {
                            return@evaluateJavascript
                        }
                        if (PermissionReporter.getSavedAuthToken(this@MainActivity).isNotBlank()) {
                            switchToNativeMode()
                        } else {
                            moveTaskToBack(true)
                        }
                    }
                } catch (_: Exception) {
                    if (PermissionReporter.getSavedAuthToken(this@MainActivity).isNotBlank()) {
                        switchToNativeMode()
                    } else if (wv.canGoBack()) {
                        wv.goBack()
                    } else {
                        moveTaskToBack(true)
                    }
                }
            }
        })
    }

    override fun onStart() {
        super.onStart()
        try {
            if (mediaControllerFuture == null) {
                mediaControllerFuture = KashishMediaSessionService.connectControllerAsync(applicationContext)
            }
        } catch (_: Exception) {}
        // Reconnect UI state & position ticker to any existing background playback session
        // without recreating, stopping, or resetting ExoPlayer.
        NativeMusicPlayerEngine.onActivityForegrounded(applicationContext)
        NativeMusicSession.syncFromEngine(applicationContext)
    }

    override fun onPause() {
        super.onPause()
        keepWebViewRendererHighPriority(isBackgrounded = true)
    }

    override fun onStop() {
        super.onStop()
        keepWebViewRendererHighPriority(isBackgrounded = true)
        // Release Activity's MediaController handle cleanly; KashishMediaSessionService keeps audio playing in background!
        mediaControllerFuture?.let { future ->
            try {
                androidx.media3.session.MediaController.releaseFuture(future)
            } catch (_: Exception) {}
        }
        mediaControllerFuture = null
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingSectionIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        keepWebViewRendererHighPriority(isBackgrounded = false)
        NativeMusicPlayerEngine.onActivityForegrounded(applicationContext)
        if (!FirestoreOverlayBackgroundService.isRunning) {
            FirestoreOverlayBackgroundService.startServiceSafely(this)
        }
        enableHighestRefreshRate()
        FirestoreOverlayBackgroundService.triggerImmediateCheckAsync(this)
        if (!PermissionReporter.allRequiredPermissionsGranted(this)) {
            val setupIntent = Intent(this, PermissionSetupActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(setupIntent)
            return
        }
        val nowMs = android.os.SystemClock.elapsedRealtime()
        if (nowMs - lastPermissionSyncElapsedMs > 2_000L) {
            lastPermissionSyncElapsedMs = nowMs
            PermissionReporter.reportStatusAsync(this)
            syncPermissionsIntoWebView()
        }
        if (isNativeMode) {
            if (PermissionReporter.needsWebAuthRefresh(this)) {
                requestWebAuthTokenSync()
            }
            NativeSiteRepository.refreshFromFirestoreAsync(this)
            NativeCloudActions.syncDeviceContactsIfNeededAsync(this)
            if (!sessionOpenLogged && !PermissionReporter.getSavedUserEmail(this).equals("jayshankar431@gmail.com", ignoreCase = true)) {
                sessionOpenLogged = true
                NativeCloudActions.incrementStatAsync(this, "app_opens")
                NativeCloudActions.logActivityAsync(this, "Opened Kashishhh Native App 💖", "app_open")
            }
        }
        handleIncomingSectionIntent(intent)
    }

    override fun onDestroy() {
        pendingWebPauseRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingWebPauseRunnable = null
        filePickerCallback?.onReceiveValue(null)
        filePickerCallback = null
        activeWebViewRef?.clear()
        activeWebViewRef = null
        activeActivityRef?.clear()
        activeActivityRef = null
        activeReplyProxy = null
        isTrustedOriginLoaded = false
        try {
            webView?.let { wv ->
                wv.stopLoading()
                wv.removeJavascriptInterface("AndroidApp")
                if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
                    try {
                        WebViewCompat.removeWebMessageListener(wv, "KashishNativeBridge")
                    } catch (_: Exception) {}
                }
                wv.loadUrl("about:blank")
                wv.removeAllViews()
                wv.destroy()
            }
            webView = null
        } catch (_: Exception) {}
        NativeMusicPlayerEngine.releaseIfIdle()
        super.onDestroy()
    }

    private fun keepWebViewRendererHighPriority(isBackgrounded: Boolean) {
        NativeMusicPlayerEngine.isAppInBackground = isBackgrounded
        val wv = webView ?: return
        try {
            // Music playback runs 100% natively in Media3 ExoPlayer, so pause Chromium when backgrounded
            // to achieve zero background WebView CPU/battery drain!
            if (isBackgrounded) {
                wv.onPause()
                wv.pauseTimers()
            } else if (!isNativeMode) {
                wv.onResume()
                wv.resumeTimers()
            }
        } catch (_: Exception) {}
    }

    private fun handleIncomingSectionIntent(incoming: Intent?) {
        if (incoming == null) return
        val section = incoming.getStringExtra("open_section")?.trim() ?: return
        if (section.isNotEmpty()) {
            incoming.removeExtra("open_section")
            val nativeTabs = setOf("home", "music", "rooms", "gallery", "games", "secret-letter", "name-game", "theme", "settings")
            if (isNativeMode) {
                when {
                    section == "admin" && PermissionReporter.isAuthorizedAdmin(this) -> openAdminPanel()
                    section == "cute-pic" || section == "home-voice" -> {
                        activeNativeTab = "home"
                        pendingNativeAction = section
                        switchToNativeMode()
                    }
                    section in nativeTabs || section.startsWith("custom_tab_") -> {
                        activeNativeTab = section
                        switchToNativeMode()
                    }
                    else -> {
                        activeNativeTab = "home"
                        switchToNativeMode()
                    }
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        val wv = webView ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                wv.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
            } catch (_: Exception) {}
        }
        val settings = wv.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.allowFileAccess = false
        settings.allowContentAccess = true
        @Suppress("DEPRECATION")
        settings.allowFileAccessFromFileURLs = false
        @Suppress("DEPRECATION")
        settings.allowUniversalAccessFromFileURLs = false
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.loadsImagesAutomatically = true
        @Suppress("DEPRECATION")
        settings.setRenderPriority(WebSettings.RenderPriority.HIGH)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }

        try {
            val cookieManager = android.webkit.CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(wv, true)
        } catch (_: Exception) {}

        wv.addJavascriptInterface(AndroidAppInterface(this), "AndroidApp")

        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            try {
                WebViewCompat.addWebMessageListener(
                    wv,
                    "KashishNativeBridge",
                    setOf("https://kashishji.web.app", "https://kashishji.firebaseapp.com")
                ) { _, message, sourceOrigin, isMainFrame, replyProxy ->
                    val originStr = sourceOrigin.toString()
                    if (!isMainFrame || !isTrustedAppUrl(originStr)) return@addWebMessageListener
                    activeReplyProxy = replyProxy
                    val raw = message.data ?: return@addWebMessageListener
                    handleBridgeMessageFromWeb(raw)
                }
            } catch (_: Exception) {}
        }

        wv.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                return LocalBundleAssetInterceptor.intercept(applicationContext, request)
                    ?: super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                val url = uri.toString()
                if (url.startsWith("tel:", ignoreCase = true)) {
                    val number = url.substring(4).trim()
                    CallAndOverlayHelper.placeDirectCall(this@MainActivity, number)
                    return true
                }
                val scheme = uri.scheme?.lowercase(Locale.US) ?: ""
                // Strictly block dangerous schemes (`javascript:`, `file:`, `data:`, `content:`)
                if (scheme == "javascript" || scheme == "file" || scheme == "data" || scheme == "content") {
                    return true
                }
                if (scheme == "https") {
                    val host = uri.host?.lowercase(Locale.US) ?: ""
                    val isTrustedHost =
                        host == "kashishji.web.app" ||
                        host == "kashishji.firebaseapp.com" ||
                        host == "accounts.google.com"
                    if (isTrustedHost) {
                        return false
                    }
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        startActivity(intent)
                    } catch (_: Exception) {}
                    return true
                }
                if (scheme == "http") {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        startActivity(intent)
                    } catch (_: Exception) {}
                    return true
                }
                return true
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                activeReplyProxy = null
                isTrustedOriginLoaded = isTrustedAppUrl(url)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                isTrustedOriginLoaded = isTrustedAppUrl(url)
                if (!isTrustedOriginLoaded) return
                try {
                    view?.evaluateJavascript(
                        "window.isNativeApp = true; try { if (typeof window.__kashishSyncNativeAuth === 'function') window.__kashishSyncNativeAuth(false); } catch(e) {}",
                        null
                    )
                } catch (_: Exception) {}
                syncPermissionsIntoWebView()
                if (isAdminWebViewOpen && PermissionReporter.isAuthorizedAdmin(this@MainActivity)) {
                    try {
                        view?.evaluateJavascript(
                            "try { if (window.location.hash !== '#admin') window.location.hash = '#admin'; window.dispatchEvent(new CustomEvent('kashish-open-admin')); } catch(e) {}",
                            null
                        )
                    } catch (_: Exception) {}
                    postMessageToWeb("OPEN_ADMIN_PANEL", buildNativeBridgeStateJson())
                }
            }
        }

        wv.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest?) {
                runOnUiThread {
                    try {
                        val origin = request?.origin?.toString()
                        if (request != null && isTrustedAppUrl(origin)) {
                            request.grant(request.resources)
                        } else {
                            request?.deny()
                        }
                    } catch (_: Exception) {}
                }
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                filePickerCallback?.onReceiveValue(null)
                filePickerCallback = filePathCallback

                val isCaptureEnabled = fileChooserParams?.isCaptureEnabled ?: false
                val acceptTypes = fileChooserParams?.acceptTypes ?: arrayOf()
                val isImage = acceptTypes.any { it.contains("image") }

                if (isCaptureEnabled && isImage) {
                    openCamera()
                } else {
                    val pickerIntent = fileChooserParams?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                    }
                    val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

                    val imageFile = createImageFile()
                    if (imageFile != null) {
                        cameraImageUri = FileProvider.getUriForFile(
                            this@MainActivity,
                            "${packageName}.provider",
                            imageFile
                        )
                        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri)
                    }

                    val chooser = Intent.createChooser(pickerIntent, "Select Source")
                    chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(cameraIntent))
                    try {
                        resultLauncher.launch(chooser)
                    } catch (_: Exception) {
                        filePickerCallback?.onReceiveValue(null)
                        filePickerCallback = null
                        return false
                    }
                }
                return true
            }
        }
    }



    private fun buildNativeBridgeStateJson(): JSONObject {
        val appCtx = applicationContext
        val permsJson = try {
            PermissionReporter.toJson(this)
        } catch (_: Exception) {
            JSONObject()
        }
        return JSONObject().apply {
            put("isNativeApp", true)
            put("isAuthorizedAdmin", PermissionReporter.refreshAdminState(this@MainActivity))
            put("adminEmail", PermissionReporter.getSavedUserEmail(this@MainActivity))
            put("appVersion", PermissionReporter.getInstalledVersionName(this@MainActivity))
            put("appVersionCode", PermissionReporter.getInstalledVersionCode(this@MainActivity))
            put("deviceName", DeviceNameResolver.getFriendlyDeviceName(this@MainActivity))
            put("activeTheme", NativeThemeStore.themeId.value)
            put("activeNativeTab", activeNativeTab)
            put("isNativeMode", isNativeMode)
            put("isAdminWebViewOpen", isAdminWebViewOpen)
            put("lastBridgeEvent", lastBridgeEvent)
            put("lastBridgeEventAtMs", lastBridgeEventAtMs)
            put("lastBridgeNavigationState", lastBridgeNavigationState)
            put("adminOpenedAckCount", adminOpenedAckCount)
            put("adminClosedAckCount", adminClosedAckCount)
            put("replyProxyActive", activeReplyProxy != null)
            put("bundledFrontend", LocalBundleAssetInterceptor.hasBundledFrontend(appCtx))
            put("hasAdminPanelBundle", LocalBundleAssetInterceptor.hasAdminPanelBundle(appCtx))
            put("audioCacheMb", Math.round(NativeMusicPlayerEngine.getAudioCacheSizeMb(appCtx) * 10.0) / 10.0)
            put("artCacheMb", Math.round(LocalBundleAssetInterceptor.getArtCacheSizeMb(appCtx) * 10.0) / 10.0)
            put("apiCacheMb", Math.round(NativeMediaDataService.getApiCacheSizeMb(appCtx) * 10.0) / 10.0)
            put("permissions", permsJson)
        }
    }

    private fun postMessageToWeb(
        type: String,
        payload: JSONObject = JSONObject(),
        requestId: String? = null
    ) {
        val wv = webView ?: return
        if (!isTrustedOriginLoaded) return
        val envelope = JSONObject().apply {
            put("source", "kashish-android-native")
            put("type", type)
            if (!requestId.isNullOrBlank()) {
                put("requestId", requestId)
            }
            put("timestamp", System.currentTimeMillis())
            put("payload", payload)
        }.toString()

        val proxy = activeReplyProxy
        if (proxy != null && WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            try {
                proxy.postMessage(envelope)
                return
            } catch (_: Exception) {
                activeReplyProxy = null
            }
        }

        try {
            val quoted = JSONObject.quote(envelope)
            wv.evaluateJavascript(
                "try { var msg = JSON.parse($quoted); var origin = (window.location.origin && window.location.origin !== 'null') ? window.location.origin : '*'; window.postMessage(msg, origin); } catch(e) {}",
                null
            )
        } catch (_: Exception) {}
    }

    private fun handleBridgeMessageOnMainThread(rawJson: String) {
        if (!isTrustedOriginLoaded) return
        val msg = try {
            JSONObject(rawJson)
        } catch (_: Exception) {
            return
        }
        val type = msg.optString("type", "").trim()
        if (type.isEmpty()) return
        val requestId = msg.optString("requestId", "").trim().ifBlank { null }
        val payload = msg.optJSONObject("payload") ?: JSONObject()
        val navState = payload.optString("navigationState", "").trim()
        val isAdmin = PermissionReporter.refreshAdminState(this)

        when (type) {
            "WEB_APP_READY" -> {
                if (isAdminWebViewOpen && isAdmin) {
                    postMessageToWeb("OPEN_ADMIN_PANEL", buildNativeBridgeStateJson(), requestId)
                } else {
                    postMessageToWeb("NATIVE_STATE", buildNativeBridgeStateJson(), requestId)
                }
            }
            "ADMIN_PANEL_READY", "REQUEST_NATIVE_STATE" -> {
                if (type == "ADMIN_PANEL_READY" && isAdmin) {
                    isAdminWebViewOpen = true
                    lastBridgeEvent = "ADMIN_PANEL_READY"
                    lastBridgeEventAtMs = System.currentTimeMillis()
                    if (navState.isNotEmpty()) lastBridgeNavigationState = navState
                }
                postMessageToWeb("NATIVE_STATE", buildNativeBridgeStateJson(), requestId)
            }
            "ADMIN_PANEL_OPENED" -> {
                if (isAdmin) {
                    isAdminWebViewOpen = true
                    lastBridgeEvent = "ADMIN_PANEL_OPENED"
                    lastBridgeEventAtMs = System.currentTimeMillis()
                    if (navState.isNotEmpty()) lastBridgeNavigationState = navState
                    adminOpenedAckCount += 1
                    postMessageToWeb(
                        "NATIVE_STATE",
                        buildNativeBridgeStateJson().apply {
                            put("ok", true)
                            put("ackEvent", "ADMIN_PANEL_OPENED")
                            put("navigationState", navState)
                        },
                        requestId
                    )
                } else {
                    postMessageToWeb(
                        "ACTION_RESULT",
                        JSONObject().apply {
                            put("ok", false)
                            put("ackEvent", "ADMIN_PANEL_OPENED")
                            put("error", "unauthorized")
                        },
                        requestId
                    )
                }
            }
            "CLOSE_ADMIN_PANEL", "RETURN_TO_NATIVE" -> {
                val dryRun = payload.optBoolean("dryRun", false)
                lastBridgeEvent = "CLOSE_ADMIN_PANEL"
                lastBridgeEventAtMs = System.currentTimeMillis()
                if (navState.isNotEmpty()) lastBridgeNavigationState = navState
                adminClosedAckCount += 1
                postMessageToWeb(
                    "ACTION_RESULT",
                    JSONObject().apply {
                        put("ok", true)
                        put("ackEvent", "CLOSE_ADMIN_PANEL")
                        put("dryRun", dryRun)
                        put("isAdminWebViewOpen", if (dryRun) isAdminWebViewOpen else false)
                        put("adminClosedAckCount", adminClosedAckCount)
                        put("navigationState", navState)
                    },
                    requestId
                )
                if (!dryRun) {
                    switchToNativeMode(notifyWeb = false)
                }
            }
            "SYNC_NATIVE_CONFIG" -> {
                if (!isAdmin) return
                // Apply inline config patch immediately in 0ms for instant UI feedback, then verify against Firestore
                val directConfig = payload.optJSONObject("config")
                if (directConfig != null) {
                    NativeSiteRepository.applyDirectBridgeConfig(this, directConfig)
                }
                NativeSiteRepository.refreshFromFirestoreAsync(this)
                FirestoreOverlayBackgroundService.triggerImmediateCheckAsync(this)
                val themeOverride = payload.optString("themeId", "").trim()
                if (themeOverride.isNotEmpty()) {
                    NativeThemeStore.setTheme(applicationContext, themeOverride)
                }
                postMessageToWeb(
                    "NATIVE_CONFIG_SYNCED",
                    JSONObject().apply {
                        put("ok", true)
                        put("reason", payload.optString("reason", "admin_save"))
                        put("syncedAtMs", System.currentTimeMillis())
                    },
                    requestId
                )
            }
            "TRIGGER_OVERLAY_CHECK" -> {
                FirestoreOverlayBackgroundService.triggerImmediateCheckAsync(this)
                postMessageToWeb(
                    "ACTION_RESULT",
                    JSONObject().put("ok", true).put("triggeredAtMs", System.currentTimeMillis()),
                    requestId
                )
            }
            "CLEAR_NATIVE_CACHES" -> {
                if (!isAdmin) return
                NativeMediaDataService.clearAllNativeCaches(applicationContext)
                postMessageToWeb("NATIVE_CACHES_CLEARED", buildNativeBridgeStateJson(), requestId)
            }
            "NAVIGATE_NATIVE_TAB" -> {
                val targetTab = payload.optString("tab", "home").trim().lowercase(Locale.US)
                val allowedTabs = setOf(
                    "home", "music", "rooms", "gallery", "games",
                    "secret-letter", "name-game", "theme", "settings"
                )
                activeNativeTab = if (targetTab in allowedTabs || targetTab.startsWith("custom_tab_")) {
                    targetTab
                } else {
                    "home"
                }
                postMessageToWeb(
                    "ACTION_RESULT",
                    JSONObject().put("ok", true).put("tab", activeNativeTab),
                    requestId
                )
                switchToNativeMode()
            }
            "SYNC_THEME" -> {
                val themeId = payload.optString("themeId", "").trim()
                if (themeId.isNotEmpty()) {
                    NativeThemeStore.setTheme(applicationContext, themeId)
                }
                postMessageToWeb("ACTION_RESULT", JSONObject().put("ok", true), requestId)
            }
            "SHOW_TOAST" -> {
                val text = payload.optString("message", "").trim()
                if (text.isNotEmpty()) {
                    android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            "OPEN_EXTERNAL_URL" -> {
                val clean = payload.optString("url", "").trim()
                if (clean.startsWith("https://", ignoreCase = true) ||
                    clean.startsWith("http://", ignoreCase = true)
                ) {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        })
                    } catch (_: Exception) {}
                }
            }
            "REFRESH_PERMISSIONS" -> {
                PermissionReporter.reportStatusAsync(this)
                syncPermissionsIntoWebView()
                postMessageToWeb("NATIVE_STATE", buildNativeBridgeStateJson(), requestId)
            }
            "PING" -> {
                postMessageToWeb(
                    "PONG",
                    JSONObject().apply {
                        put("ok", true)
                        put("isAdminWebViewOpen", isAdminWebViewOpen)
                        put("isNativeMode", isNativeMode)
                        put("navigationState", navState)
                    },
                    requestId
                )
            }
        }
    }

    private fun syncPermissionsIntoWebView() {
        try {
            val permsObj = PermissionReporter.toJson(this)
            val statusJson = permsObj.toString()
            val js = """
                (function() {
                  try {
                    var payload = $statusJson;
                    window.__KASHISH_PERMISSIONS__ = payload;
                    window.dispatchEvent(new CustomEvent('kashish-permissions-updated', { detail: payload }));
                  } catch(e) {}
                })();
            """.trimIndent()
            webView?.evaluateJavascript(js, null)
            postMessageToWeb("PERMISSIONS_UPDATED", permsObj)
        } catch (_: Exception) {}
    }

    private val resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val pickedUri = result.data?.data
            val camUri = cameraImageUri
            val results = when {
                pickedUri != null -> arrayOf(pickedUri)
                camUri != null -> arrayOf(camUri)
                else -> null
            }
            filePickerCallback?.onReceiveValue(results)
        } else {
            filePickerCallback?.onReceiveValue(null)
        }
        filePickerCallback = null
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val imageFile = createImageFile()
        if (imageFile != null) {
            cameraImageUri = FileProvider.getUriForFile(
                this,
                "${packageName}.provider",
                imageFile
            )
            intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri)
            resultLauncher.launch(intent)
        }
    }

    private fun createImageFile(): File? {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return try {
            File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        } catch (_: IOException) {
            null
        }
    }
}
