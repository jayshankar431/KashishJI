package com.kashish.world

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.io.File
import java.lang.ref.WeakReference
import java.util.Locale

/**
 * 100% Pure Native Jetpack Compose Entry Activity for Kashishhh User APK (Zero WebView):
 * - Hosts NativeLoginScreen when unauthenticated and NativeMainShell once authenticated.
 * - Preserves persistent Media3 background playback, high-refresh-rate rendering,
 *   overlay/FCM deep links, permissions setup, and live Firestore sync.
 */
@Suppress("UnsafeOptInUsageError")
class MainActivity : AppCompatActivity() {

    companion object {
        @Volatile
        private var activeActivityRef: WeakReference<MainActivity>? = null
        private val mainHandler = Handler(Looper.getMainLooper())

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
    }

    private lateinit var rootContainer: FrameLayout
    private lateinit var composeView: ComposeView
    private var activeNativeTab by mutableStateOf("home")
    private var pendingNativeAction by mutableStateOf("")
    private var isSignedIn by mutableStateOf(false)
    private var sessionOpenLogged: Boolean = false
    private var lastPermissionSyncElapsedMs: Long = 0L
    private var mediaControllerFuture: com.google.common.util.concurrent.ListenableFuture<androidx.media3.session.MediaController>? = null

    // Single Firestore listener for user status enforcement (1 read per foreground session)
    @Volatile
    private var userStatusListener: ListenerRegistration? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        PermissionReporter.reportStatusAsync(this)
        if (grants[Manifest.permission.CALL_PHONE] == true) {
            CallAndOverlayHelper.consumePendingDirectCall(this)
        }
        if (grants[Manifest.permission.READ_CONTACTS] == true) {
            NativeCloudActions.syncDeviceContactsIfNeededAsync(this, force = true)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        PermissionReporter.reportStatusAsync(this)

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
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        enableHighestRefreshRate()

        // Shared Coil ImageLoader with hardware GPU bitmaps + 180MB disk cache + 30% memory cache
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
                .crossfade(false)
                .build()
        )

        activeActivityRef = WeakReference(this)
        NativeThemeStore.init(this)
        NativeMusicSession.initEq(this)

        val initialPalette = KashishThemes.byId(NativeThemeStore.themeId.value)
        window.decorView.setBackgroundColor(initialPalette.bg.toArgb())
        applySystemBarsAppearance(isDarkTheme = initialPalette.isDark)

        // High-importance notification channels & persistent background listener
        SoundCacheManager.ensureDefaultChannels(this)
        FirestoreOverlayBackgroundService.startServiceSafely(this)
        NativeSiteRepository.initAndRefresh(this)

        isSignedIn = PermissionReporter.hasValidOrRefreshableSession(this)

        rootContainer = FrameLayout(this).apply {
            setBackgroundColor(initialPalette.bg.toArgb())
        }

        composeView = ComposeView(this).apply {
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
                    if (isSignedIn) {
                        NativeMainShell(
                            activeTab = activeNativeTab,
                            activeThemeId = activeThemeId,
                            pendingNativeAction = pendingNativeAction,
                            onConsumeNativeAction = { pendingNativeAction = "" },
                            onSelectTab = { tab ->
                                activeNativeTab = tab
                            },
                            onSignOut = {
                                signOutAndReturnToLogin()
                            }
                        )
                    } else {
                        NativeLoginScreen(
                            onAuthenticated = {
                                isSignedIn = true
                                activeNativeTab = "home"
                                NativeSiteRepository.refreshFromFirestoreAsync(this@MainActivity)
                                PermissionReporter.reportStatusAsync(this@MainActivity)
                                FirestoreOverlayBackgroundService.triggerImmediateCheckAsync(this@MainActivity)
                            }
                        )
                    }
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
    }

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

    private fun signOutAndReturnToLogin() {
        NativeMusicPlayerEngine.stop()
        PermissionReporter.clearSavedAuth(this)
        sessionOpenLogged = false
        activeNativeTab = "home"
        pendingNativeAction = ""
        isSignedIn = false
    }

    private fun setupSmartBackButton() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!isSignedIn) {
                    moveTaskToBack(true)
                    return
                }
                when {
                    activeNativeTab in setOf("prepare-exam", "games", "name-game", "gallery", "secret-letter", "theme", "settings") ||
                        activeNativeTab.startsWith("custom_tab_") -> {
                        activeNativeTab = "rooms"
                    }
                    activeNativeTab == "home" -> {
                        moveTaskToBack(true)
                    }
                    else -> {
                        activeNativeTab = "home"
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

        // Attach single Firestore listener for user status enforcement (only when signed in)
        try {
            attachUserStatusListenerIfNeeded()
        } catch (e: Exception) {
            android.util.Log.w("MainActivity", "Status listener attach failed: ${e.message}")
        }
        // Also start the overlay background service to listen for real-time overlays
        FirestoreOverlayBackgroundService.startServiceSafely(this)
    }

    override fun onPause() {
        super.onPause()
        NativeMusicPlayerEngine.isAppInBackground = true
    }

    override fun onStop() {
        super.onStop()
        NativeMusicPlayerEngine.isAppInBackground = true
        mediaControllerFuture?.let { future ->
            try {
                androidx.media3.session.MediaController.releaseFuture(future)
            } catch (_: Exception) {}
        }
        mediaControllerFuture = null

        // Detach user status listener to avoid background reads
        removeUserStatusListener()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingSectionIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        NativeMusicPlayerEngine.isAppInBackground = false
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
        }

        if (isSignedIn) {
            NativeSiteRepository.refreshFromFirestoreAsync(this)
            NativeCloudActions.syncDeviceContactsIfNeededAsync(this)
            if (!sessionOpenLogged && !PermissionReporter.getSavedUserEmail(this).equals(PermissionReporter.AUTHORIZED_ADMIN_EMAIL, ignoreCase = true)) {
                sessionOpenLogged = true
                NativeCloudActions.incrementStatAsync(this, "app_opens")
                NativeCloudActions.logActivityAsync(this, "Opened Kashishhh Native App 💖", "app_open")
            }
        }
        handleIncomingSectionIntent(intent)
    }

    override fun onDestroy() {
        activeActivityRef?.clear()
        activeActivityRef = null
        NativeMusicPlayerEngine.releaseIfIdle()
        super.onDestroy()
    }

    private fun handleIncomingSectionIntent(incoming: Intent?) {
        if (incoming == null || !isSignedIn) return
        val section = incoming.getStringExtra("open_section")?.trim() ?: return
        if (section.isNotEmpty()) {
            incoming.removeExtra("open_section")
            val nativeTabs = setOf("home", "music", "rooms", "gallery", "games", "secret-letter", "name-game", "theme", "settings")
            when {
                section == "cute-pic" || section == "home-voice" -> {
                    activeNativeTab = "home"
                    pendingNativeAction = section
                }
                section in nativeTabs || section.startsWith("custom_tab_") -> {
                    activeNativeTab = section
                }
                else -> {
                    activeNativeTab = "home"
                }
            }
        }
    }

    // Attach single Firestore listener for user status enforcement (1 read per foreground session)
    private fun attachUserStatusListenerIfNeeded() {
        if (!isSignedIn) return
        if (userStatusListener != null) return

        val uid = PermissionReporter.getSavedUserUid(this)
        if (uid.isBlank()) return

        // Only access Firestore when FirebaseApp is initialized (prevents IllegalStateException)
        if (com.google.firebase.FirebaseApp.getApps(this).isEmpty()) return

        val firestore = try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            android.util.Log.w("MainActivity", "FirebaseFirestore unavailable: ${e.message}")
            return
        }
        userStatusListener = firestore.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.w("MainActivity", "User status listener error: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot == null || !snapshot.exists()) {
                    // User doc deleted — treat as revoked
                    onUserStatusRevoked("User record deleted")
                    return@addSnapshotListener
                }

                val data = snapshot.data ?: return@addSnapshotListener
                val approved = data["approved"] as? Boolean ?: false
                val status = data["status"] as? String ?: ""

                if (status == "rejected" || status == "blocked" || status == "pending" || !approved) {
                    // Immediate revocation/pending action
                    onUserStatusRevoked("Status changed: $status")
                }
            }
    }

    private fun removeUserStatusListener() {
        userStatusListener?.remove()
        userStatusListener = null
    }

    private fun onUserStatusRevoked(reason: String) {
        // Remove listener first to avoid re-entry
        removeUserStatusListener()

        // Clear auth and force sign-out by updating Compose state on the main thread.
        // No finish()/relaunch: Compose recomposes to NativeLoginScreen automatically.
        val updateState = Runnable {
            try {
                PermissionReporter.clearSavedAuth(this@MainActivity)
                isSignedIn = false
                android.widget.Toast.makeText(
                    this@MainActivity,
                    "Access paused or revoked. Please contact admin. ($reason)",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                android.util.Log.w("MainActivity", "Revocation state update failed: ${e.message}")
            }
        }
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            updateState.run()
        } else {
            mainHandler.post(updateState)
        }
    }
}
