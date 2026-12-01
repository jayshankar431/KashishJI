package com.kashish.admin

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import java.io.File

/**
 * Main Entry Activity for K Admin (`com.kashishhh.admin`).
 * Pure Jetpack Compose + Biometric Fingerprint Lock + FCM/Live Inbox Watcher + Deep Link Tab Routing.
 */
class AdminMainActivity : AppCompatActivity() {

    companion object {
        @Volatile
        private var suppressLockNextResume: Boolean = false

        fun suppressNextBiometricLockOnce() {
            suppressLockNextResume = true
        }
    }

    private var isAuthenticated by mutableStateOf(false)
    private var isUnlocked by mutableStateOf(false)
    private var biometricErrorMessage by mutableStateOf<String?>(null)
    private var pendingOpenTab by mutableStateOf<String?>(null)
    private var wasBackgrounded: Boolean = false

    private val notifPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            if (isAuthenticated && AdminAuthStore.isInboxWatcherEnabled(this)) {
                KAdminInboxWatcherService.startSafely(this)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        KAdminThemeStore.init(this)
        KAdminNotificationHelper.ensureChannels(this)
        configureHighRefreshRate()
        configureCoilImageLoader()

        isAuthenticated = AdminAuthStore.hasAuthorizedAdminSession(this)
        isUnlocked = !isAuthenticated || !AdminAuthStore.isBiometricLockEnabled(this)
        pendingOpenTab = intent?.getStringExtra("open_tab")?.takeIf { it.isNotBlank() }

        if (isAuthenticated) {
            AdminAuthStore.syncAdminFcmTokenAsync(this)
            ensureNotificationPermissionAndWatcher()
        }

        setContent {
            val isDark by KAdminThemeStore.isDark.collectAsState()

            LaunchedEffect(isDark) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }

            KAdminTheme(isDark = isDark) {
                when {
                    !isAuthenticated -> {
                        KAdminLoginScreen(
                            onSignedIn = {
                                isAuthenticated = true
                                isUnlocked = true
                                biometricErrorMessage = null
                                ensureNotificationPermissionAndWatcher()
                            }
                        )
                    }

                    !isUnlocked -> {
                        KAdminBiometricLockScreen(
                            errorMessage = biometricErrorMessage,
                            onRequestBiometric = { promptBiometricUnlock() },
                            onSignOut = { handleSignOut() }
                        )
                    }

                    else -> {
                        KAdminMainShell(
                            requestedTab = pendingOpenTab,
                            onConsumedRequestedTab = { pendingOpenTab = null },
                            onSignOut = { handleSignOut() }
                        )
                    }
                }
            }
        }

        if (isAuthenticated && !isUnlocked) {
            window.decorView.post { promptBiometricUnlock() }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val tab = intent.getStringExtra("open_tab")
        if (!tab.isNullOrBlank()) {
            pendingOpenTab = tab
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            wasBackgrounded = true
        }
    }

    override fun onStart() {
        super.onStart()
        if (wasBackgrounded) {
            wasBackgrounded = false
            if (suppressLockNextResume) {
                suppressLockNextResume = false
                return
            }
            if (isAuthenticated && AdminAuthStore.isBiometricLockEnabled(this)) {
                isUnlocked = false
                biometricErrorMessage = null
                window.decorView.post { promptBiometricUnlock() }
            }
        }
    }

    private fun handleSignOut() {
        KAdminInboxWatcherService.stopSafely(this)
        AdminAuthStore.signOut(this)
        isAuthenticated = false
        isUnlocked = false
        biometricErrorMessage = null
    }

    private fun ensureNotificationPermissionAndWatcher() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        if (AdminAuthStore.isInboxWatcherEnabled(this)) {
            KAdminInboxWatcherService.startSafely(this)
        }
    }

    @Suppress("DEPRECATION")
    private fun promptBiometricUnlock() {
        if (!isAuthenticated || isUnlocked) return

        val bm = BiometricManager.from(this)
        val authenticators = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        }

        val canAuth = bm.canAuthenticate(authenticators)
        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            // Device has no biometric or lock-screen PIN enrolled; do not trap the verified admin.
            isUnlocked = true
            biometricErrorMessage = null
            return
        }

        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    isUnlocked = true
                    biometricErrorMessage = null
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    biometricErrorMessage = errString.toString().ifBlank { "Biometric authentication canceled." }
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    biometricErrorMessage = "Fingerprint not recognized. Try again."
                }
            }
        )

        val infoBuilder = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock K Admin")
            .setSubtitle("Verify fingerprint or device lock to continue")
            .setConfirmationRequired(false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            infoBuilder.setAllowedAuthenticators(authenticators)
        } else {
            infoBuilder.setDeviceCredentialAllowed(true)
        }

        try {
            prompt.authenticate(infoBuilder.build())
        } catch (e: Exception) {
            biometricErrorMessage = e.message ?: "Unable to open biometric prompt."
        }
    }

    @Suppress("DEPRECATION")
    private fun configureHighRefreshRate() {
        try {
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                windowManager.defaultDisplay
            } ?: return
            val bestMode = display.supportedModes.maxByOrNull { it.refreshRate } ?: return
            if (bestMode.refreshRate > 60f) {
                val attrs = window.attributes
                attrs.preferredDisplayModeId = bestMode.modeId
                window.attributes = attrs
            }
            window.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)
        } catch (_: Exception) {}
    }

    private fun configureCoilImageLoader() {
        try {
            val loader = ImageLoader.Builder(applicationContext)
                .crossfade(180)
                .allowHardware(true)
                .bitmapConfig(Bitmap.Config.ARGB_8888)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCache {
                    MemoryCache.Builder(applicationContext)
                        .maxSizePercent(0.22)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(File(cacheDir, "k_admin_img_cache"))
                        .maxSizeBytes(120L * 1024L * 1024L)
                        .build()
                }
                .build()
            Coil.setImageLoader(loader)
        } catch (_: Exception) {}
    }
}
