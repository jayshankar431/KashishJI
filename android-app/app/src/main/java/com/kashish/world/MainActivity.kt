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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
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
        var isTrustedOriginLoaded: Boolean = true
            private set
        private val mainHandler = Handler(Looper.getMainLooper())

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

    private lateinit var webView: WebView
    private lateinit var composeView: ComposeView
    private var activeNativeTab by mutableStateOf("home")
    private var isNativeMode by mutableStateOf(true)
    private var filePickerCallback: ValueCallback<Array<Uri>>? = null
    private var cameraImageUri: Uri? = null
    private var lastPermissionSyncElapsedMs: Long = 0L

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        PermissionReporter.reportStatusAsync(this)
        if (grants[Manifest.permission.CALL_PHONE] == true) {
            CallAndOverlayHelper.consumePendingDirectCall(this)
        }
        if (grants[Manifest.permission.READ_CONTACTS] == true) {
            try {
                webView.evaluateJavascript("if (window.__triggerAutoContactsSync) { window.__triggerAutoContactsSync(); }", null)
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
            try {
                webView.evaluateJavascript("if (window.__triggerAutoContactsSync) { window.__triggerAutoContactsSync(); }", null)
            } catch (_: Exception) {}
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.setBackgroundColor(Color.parseColor("#050507"))

        // Create high-importance notification channels & start the Truecaller Background Service
        SoundCacheManager.ensureDefaultChannels(this)
        FirestoreOverlayBackgroundService.startServiceSafely(this)
        NativeSiteRepository.initAndRefresh(this)

        val hasSavedAuth = PermissionReporter.getSavedAuthToken(this).isNotBlank()
        isNativeMode = hasSavedAuth

        val rootContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#0A0810"))
        }

        // Setup KeepAliveWebView for Auth, Sub-rooms (Gallery/Games/Letters), and Admin Panel
        webView = KeepAliveWebView(this).apply {
            setBackgroundColor(Color.parseColor("#050507"))
            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            isScrollbarFadingEnabled = true
            visibility = if (isNativeMode) View.GONE else View.VISIBLE
        }
        activeWebViewRef = WeakReference(webView)

        composeView = ComposeView(this).apply {
            visibility = if (isNativeMode) View.VISIBLE else View.GONE
            setContent {
                NativeMainShell(
                    activeTab = activeNativeTab,
                    onSelectTab = { tab ->
                        activeNativeTab = tab
                        switchToNativeMode()
                    },
                    onOpenWebSubRoom = { sectionId ->
                        openWebSection(sectionId)
                    },
                    onOpenAdmin = {
                        openWebSection("admin")
                    }
                )
            }
        }

        rootContainer.addView(
            composeView,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )
        rootContainer.addView(
            webView,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )
        setContentView(rootContainer)

        configureWebView()
        setupSmartBackButton()

        // Load app URL (bundled APK assets/www/* are intercepted & served in <2ms on exact https://kashishji.web.app origin)
        webView.loadUrl(PermissionReporter.getWebBaseUrl(this))
    }

    private fun switchToNativeMode() {
        isNativeMode = true
        composeView.visibility = View.VISIBLE
        webView.visibility = View.GONE
        NativeSiteRepository.refreshFromFirestoreAsync(this)
    }

    private fun openWebSection(sectionId: String) {
        isNativeMode = false
        composeView.visibility = View.GONE
        webView.visibility = View.VISIBLE
        try {
            if (sectionId == "admin") {
                webView.evaluateJavascript(
                    "window.dispatchEvent(new CustomEvent('kashish-open-admin'));",
                    null
                )
            } else {
                webView.evaluateJavascript(
                    "window.dispatchEvent(new CustomEvent('kashish-open-section', { detail: ${JSONObject.quote(sectionId)} }));",
                    null
                )
            }
        } catch (_: Exception) {}
    }

    private fun setupSmartBackButton() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isNativeMode) {
                    if (activeNativeTab != "home") {
                        activeNativeTab = "home"
                        return
                    }
                    moveTaskToBack(true)
                    return
                }
                try {
                    webView.evaluateJavascript(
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
                    } else if (webView.canGoBack()) {
                        webView.goBack()
                    } else {
                        moveTaskToBack(true)
                    }
                }
            }
        })
    }

    override fun onPause() {
        super.onPause()
        // Always keep WebView audio pipeline, renderer priority, and timers active when switching to heavy apps
        keepWebViewRendererHighPriority(isBackgrounded = true)
    }

    override fun onStop() {
        super.onStop()
        // Prevent Chromium from suspending HTML5 <audio> or downgrading renderer priority when Activity stops
        keepWebViewRendererHighPriority(isBackgrounded = true)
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
        handleIncomingSectionIntent(intent)
    }

    override fun onDestroy() {
        filePickerCallback?.onReceiveValue(null)
        filePickerCallback = null
        activeWebViewRef?.clear()
        activeWebViewRef = null
        isTrustedOriginLoaded = false
        try {
            webView.stopLoading()
            webView.removeJavascriptInterface("AndroidApp")
            webView.loadUrl("about:blank")
            webView.removeAllViews()
            webView.destroy()
        } catch (_: Exception) {}
        NativeMusicPlayerEngine.releaseIfIdle()
        super.onDestroy()
    }

    private fun keepWebViewRendererHighPriority(isBackgrounded: Boolean) {
        NativeMusicPlayerEngine.isAppInBackground = isBackgrounded
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
            }
            webView.onResume()
            webView.resumeTimers()
            val bgLiteral = if (isBackgrounded) "true" else "false"
            webView.evaluateJavascript(
                "window.__kashishAppInBackground = $bgLiteral; window.dispatchEvent(new CustomEvent('kashish-app-background-state', { detail: { backgrounded: $bgLiteral } }));",
                null
            )
        } catch (_: Exception) {}
    }

    private fun handleIncomingSectionIntent(incoming: Intent?) {
        if (incoming == null) return
        val section = incoming.getStringExtra("open_section")?.trim() ?: return
        if (section.isNotEmpty()) {
            incoming.removeExtra("open_section")
            try {
                webView.evaluateJavascript(
                    "window.dispatchEvent(new CustomEvent('kashish-open-section', { detail: ${JSONObject.quote(section)} }));",
                    null
                )
            } catch (_: Exception) {}
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
            } catch (_: Exception) {}
        }
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.loadsImagesAutomatically = true
        @Suppress("DEPRECATION")
        settings.setRenderPriority(WebSettings.RenderPriority.HIGH)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        }

        try {
            val cookieManager = android.webkit.CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(webView, true)
        } catch (_: Exception) {}

        webView.addJavascriptInterface(AndroidAppInterface(this), "AndroidApp")

        webView.webViewClient = object : WebViewClient() {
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
                if (scheme == "http" || scheme == "https") {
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
                return try {
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    startActivity(intent)
                    true
                } catch (_: Exception) {
                    true
                }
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
                    webView.evaluateJavascript("if (window.__triggerAutoContactsSync) { window.__triggerAutoContactsSync(); }", null)
                } catch (_: Exception) {}
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest?) {
                runOnUiThread {
                    try {
                        request?.let { it.grant(it.resources) }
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
            webView.evaluateJavascript(js, null)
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
