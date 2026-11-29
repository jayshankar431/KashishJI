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

/**
 * Standard lifecycle-respecting WebView:
 * Audio playback runs natively in NativeMusicPlayerEngine (ExoPlayer foreground service),
 * so Chromium can safely pause background compositor/animation work when backgrounded or locked.
 */
class KeepAliveWebView(context: Context) : WebView(context)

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

        fun onWebAuthReady() {
            mainHandler.post {
                val act = activeActivityRef?.get() ?: return@post
                if (!act.isNativeMode && !act.isExplicitWebSubRoom) {
                    act.switchToNativeMode()
                }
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
                val act = activeActivityRef?.get()
                if (act != null && act.isNativeMode) {
                    when (action.lowercase(Locale.US)) {
                        "next" -> NativeMusicSession.skipNext(act)
                        "prev", "previous" -> NativeMusicSession.skipPrevious(act)
                        "toggle", "play", "pause" -> NativeMusicSession.togglePlayPause()
                    }
                    return@post
                }
                val wv = activeWebViewRef?.get() ?: return@post
                try {
                    wv.onResume()
                    wv.resumeTimers()
                    val safeAction = JSONObject.quote(action)
                    wv.evaluateJavascript(
                        "window.dispatchEvent(new CustomEvent('kashish-native-media-action', { detail: $safeAction }));",
                        null
                    )
                } catch (_: Exception) {}
            }
        }

        fun dispatchNativeAudioState(jsonPayload: String) {
            mainHandler.post {
                val wv = activeWebViewRef?.get() ?: return@post
                try {
                    val safeJson = JSONObject.quote(jsonPayload)
                    wv.evaluateJavascript(
                        "try { window.dispatchEvent(new CustomEvent('kashish-native-audio-state', { detail: JSON.parse($safeJson) })); } catch(e) {}",
                        null
                    )
                } catch (_: Exception) {}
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

        fun resolveNativeAsyncCallback(reqId: String, jsonPayload: String) {
            mainHandler.post {
                val wv = activeWebViewRef?.get() ?: return@post
                try {
                    val safeId = JSONObject.quote(reqId)
                    val safePayload = JSONObject.quote(jsonPayload)
                    wv.evaluateJavascript(
                        "try { if (window.__kashishResolveNativeReq) { window.__kashishResolveNativeReq($safeId, $safePayload); } } catch(e) {}",
                        null
                    )
                } catch (_: Exception) {}
            }
        }
    }

    private var webView: WebView? = null
    private lateinit var rootContainer: FrameLayout
    private lateinit var composeView: ComposeView
    private var activeNativeTab by mutableStateOf("home")
    private var pendingNativeAction by mutableStateOf("")
    private var isNativeMode by mutableStateOf(true)
    private var isExplicitWebSubRoom: Boolean = false
    private var sessionOpenLogged: Boolean = false
    private var filePickerCallback: ValueCallback<Array<Uri>>? = null
    private var cameraImageUri: Uri? = null
    private var lastPermissionSyncElapsedMs: Long = 0L
    private var mediaControllerFuture: com.google.common.util.concurrent.ListenableFuture<androidx.media3.session.MediaController>? = null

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
                        .maxSizePercent(0.25)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(File(cacheDir, "kashish_coil_cache"))
                        .maxSizeBytes(100L * 1024L * 1024L)
                        .build()
                }
                .crossfade(160)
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
                            openWebSection("admin")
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

        setupSmartBackButton()

        // Lazy WebView: ONLY instantiate at startup if user has not signed in yet.
        // Signed-in users run 100% native Compose with ZERO Chromium RAM/CPU overhead!
        if (!isNativeMode) {
            ensureWebViewCreated().visibility = View.VISIBLE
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

    private fun ensureWebViewCreated(): WebView {
        webView?.let { return it }
        val wv = KeepAliveWebView(this).apply {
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
        wv.loadUrl(PermissionReporter.getWebBaseUrl(this))
        return wv
    }

    private fun switchToNativeMode() {
        isExplicitWebSubRoom = false
        isNativeMode = true
        composeView.visibility = View.VISIBLE
        webView?.visibility = View.GONE
        val palette = KashishThemes.byId(NativeThemeStore.themeId.value)
        applySystemBarsAppearance(isDarkTheme = palette.isDark)
        NativeSiteRepository.refreshFromFirestoreAsync(this)
    }

    private fun openWebSection(sectionId: String) {
        // Strict Admin-Only WebView Policy: ONLY the authorized administrator email may open Admin Panel.
        if (sectionId == "admin" && !PermissionReporter.isAuthorizedAdmin(this)) {
            android.widget.Toast.makeText(this, "Admin Panel is restricted to authorized administrator only.", android.widget.Toast.LENGTH_SHORT).show()
            switchToNativeMode()
            return
        }
        isExplicitWebSubRoom = true
        isNativeMode = false
        composeView.visibility = View.GONE
        val wv = ensureWebViewCreated()
        wv.onResume()
        wv.resumeTimers()
        wv.visibility = View.VISIBLE
        try {
            if (sectionId == "admin") {
                wv.evaluateJavascript(
                    "window.dispatchEvent(new CustomEvent('kashish-open-admin'));",
                    null
                )
            } else {
                wv.evaluateJavascript(
                    "window.dispatchEvent(new CustomEvent('kashish-open-section', { detail: ${JSONObject.quote(sectionId)} }));",
                    null
                )
            }
        } catch (_: Exception) {}
    }

    private fun signOutAndReturnToLogin() {
        NativeMusicPlayerEngine.stop()
        PermissionReporter.clearSavedAuth(this)
        try {
            android.webkit.CookieManager.getInstance().removeAllCookies(null)
            android.webkit.CookieManager.getInstance().flush()
            android.webkit.WebStorage.getInstance().deleteAllData()
        } catch (_: Exception) {}
        isExplicitWebSubRoom = false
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
        if (!FirestoreOverlayBackgroundService.isRunning) {
            FirestoreOverlayBackgroundService.startServiceSafely(this)
        }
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
        filePickerCallback?.onReceiveValue(null)
        filePickerCallback = null
        activeWebViewRef?.clear()
        activeWebViewRef = null
        activeActivityRef?.clear()
        activeActivityRef = null
        isTrustedOriginLoaded = false
        try {
            webView?.let { wv ->
                wv.stopLoading()
                wv.removeJavascriptInterface("AndroidApp")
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
                    section == "admin" && PermissionReporter.isAuthorizedAdmin(this) -> openWebSection("admin")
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
                return
            }
            try {
                webView?.evaluateJavascript(
                    "window.dispatchEvent(new CustomEvent('kashish-open-section', { detail: ${JSONObject.quote(section)} }));",
                    null
                )
            } catch (_: Exception) {}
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
                isTrustedOriginLoaded = isTrustedAppUrl(url)
                if (isTrustedOriginLoaded) {
                    injectBackgroundAudioKeepAlive(view)
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                isTrustedOriginLoaded = isTrustedAppUrl(url)
                if (!isTrustedOriginLoaded) return
                injectBackgroundAudioKeepAlive(view)
                syncPermissionsIntoWebView()
                handleIncomingSectionIntent(intent)
                try {
                    wv.evaluateJavascript("if (window.__triggerAutoContactsSync) { window.__triggerAutoContactsSync(); }", null)
                } catch (_: Exception) {}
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

    private fun injectBackgroundAudioKeepAlive(targetView: WebView? = webView) {
        try {
            val js = """
                (function() {
                  window.isNativeApp = true;
                  if (window.__kashishBgKeepAliveInjected) return;
                  window.__kashishBgKeepAliveInjected = true;
                  try {
                    Object.defineProperty(document, 'hidden', { configurable: true, get: function() { return false; } });
                    Object.defineProperty(document, 'visibilityState', { configurable: true, get: function() { return 'visible'; } });
                    Object.defineProperty(document, 'webkitHidden', { configurable: true, get: function() { return false; } });
                    document.addEventListener('visibilitychange', function(e) {
                      e.stopImmediatePropagation();
                    }, true);
                  } catch(e) {}
                })();
            """.trimIndent()
            targetView?.evaluateJavascript(js, null)
        } catch (_: Exception) {}
    }

    private fun syncPermissionsIntoWebView() {
        try {
            val statusJson = PermissionReporter.toJson(this).toString()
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
