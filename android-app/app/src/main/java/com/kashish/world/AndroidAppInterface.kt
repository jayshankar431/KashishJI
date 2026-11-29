package com.kashish.world

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

@Suppress("UnsafeOptInUsageError")
class AndroidAppInterface(private val context: Context) {

    private fun isTrustedOrigin(): Boolean = MainActivity.isTrustedOriginLoaded

    @JavascriptInterface
    fun showToast(message: String) {
        if (!isTrustedOrigin()) return
        if (context is Activity) {
            context.runOnUiThread {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    @JavascriptInterface
    fun vibrate(durationMs: Long) {
        if (!isTrustedOrigin()) return
        val clampedMs = durationMs.coerceIn(1L, 1_500L)
        val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(clampedMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(clampedMs)
        }
    }

    @JavascriptInterface
    fun shareText(title: String, text: String) {
        if (!isTrustedOrigin()) return
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TITLE, title)
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(shareIntent)
    }

    @JavascriptInterface
    fun showNotification(title: String, message: String) {
        if (!isTrustedOrigin()) return
        CallAndOverlayHelper.showHighPriorityBannerNotification(
            context = context,
            title = title,
            message = message
        )
    }

    @JavascriptInterface
    fun showNotificationWithButtons(title: String, message: String, buttonsJson: String, notifDocId: String) {
        if (!isTrustedOrigin()) return
        val appCtx = context.applicationContext
        if (notifDocId.isNotBlank() && FirestoreOverlayBackgroundService.hasNotificationBeenSeenLocally(appCtx, notifDocId)) {
            return
        }
        FirestoreOverlayBackgroundService.markNotificationSeenLocally(appCtx, notifDocId)
        CallAndOverlayHelper.showHighPriorityBannerNotification(
            context = context,
            title = title,
            message = message,
            notifDocId = notifDocId,
            buttonItemsJson = buttonsJson,
            phoneNumber = CallAndOverlayHelper.getCachedPhoneNumber(context)
        )
    }

    /**
     * Triggers a Truecaller-style SYSTEM_ALERT_WINDOW + USE_FULL_SCREEN_INTENT + WakeLock
     * romantic popup card directly over any app or locked screen.
     */
    @JavascriptInterface
    fun showSystemOverlay(overlayJson: String) {
        if (!isTrustedOrigin()) return
        try {
            val appCtx = context.applicationContext
            val obj = JSONObject(overlayJson)
            val docId = obj.optString("id", "")
            if (docId.isNotBlank() && FirestoreOverlayBackgroundService.hasOverlayBeenSeenLocally(appCtx, docId)) {
                return
            }
            val title = obj.optString("title", "A Special Note For Kashish 💖")
            val message = obj.optString("message", "Thinking of you right now!")
            val imageUrl = obj.optString("imageUrl", "")
            val theme = obj.optString("theme", "velvet-rose")
            val fontStyle = obj.optString("fontStyle", "romantic-serif")
            val soundUrl = obj.optString("soundUrl", "")
            val phoneNumber = obj.optString("phoneNumber", CallAndOverlayHelper.getCachedPhoneNumber(context))
            val buttonsArr = obj.optJSONArray("buttons")?.toString() ?: ""

            val runPopup = Runnable {
                CallAndOverlayHelper.triggerTruecallerOverlay(
                    context = appCtx,
                    overlayDocId = docId,
                    title = title,
                    message = message,
                    imageUrl = imageUrl,
                    theme = theme,
                    fontStyle = fontStyle,
                    soundUrl = soundUrl,
                    buttonItemsJson = buttonsArr,
                    phoneNumber = phoneNumber
                )
            }
            if (context is Activity) {
                context.runOnUiThread(runPopup)
            } else {
                runPopup.run()
            }
        } catch (_: Exception) {}
    }

    @JavascriptInterface
    fun setAuthToken(token: String) {
        if (!isTrustedOrigin()) return
        if (token.isBlank()) {
            PermissionReporter.clearSavedAuth(context)
            return
        }
        PermissionReporter.saveAuthToken(context, token)
        PermissionReporter.reportStatusAsync(context)
        FirestoreOverlayBackgroundService.startServiceSafely(context)
        NativeSiteRepository.refreshFromFirestoreAsync(context)
        MainActivity.onWebAuthReady()
    }

    @JavascriptInterface
    fun syncNativeTheme(themeId: String) {
        if (!isTrustedOrigin()) return
        NativeThemeStore.setTheme(context.applicationContext, themeId)
    }

    @JavascriptInterface
    fun returnToNativeShell() {
        if (!isTrustedOrigin()) return
        MainActivity.returnToNativeFromWeb()
    }

    @JavascriptInterface
    fun setUserInfo(uid: String, name: String, email: String) {
        if (!isTrustedOrigin()) return
        PermissionReporter.saveUserInfo(context, uid, name, email)
    }

    @JavascriptInterface
    fun getDeviceName(): String {
        if (!isTrustedOrigin()) return ""
        return DeviceNameResolver.getFriendlyDeviceName(context)
    }

    @JavascriptInterface
    fun openSettings() {
        if (!isTrustedOrigin()) return
        openAppSettings()
    }

    @JavascriptInterface
    fun openAppSettings() {
        if (!isTrustedOrigin()) return
        try {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    @JavascriptInterface
    fun getPermissionStatusJson(): String {
        if (!isTrustedOrigin()) return "{}"
        return try {
            PermissionReporter.toJson(context).toString()
        } catch (_: Exception) {
            "{}"
        }
    }

    @JavascriptInterface
    fun canDrawOverlays(): Boolean {
        val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }
        PermissionReporter.reportStatusAsync(context)
        return granted
    }

    @JavascriptInterface
    fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)) {
            return
        }
        if (!PermissionReporter.isOverlaySupportedByDevice(context)) {
            showToast("This phone disables overlay windows (Android Go). Full-screen alert mode will be used instead.")
            return
        }
        val pkgUri = Uri.parse("package:${context.packageName}")
        val candidates = listOf(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkgUri).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
        for (intent in candidates) {
            try {
                context.startActivity(intent)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    showToast("If toggle is greyed out: Open App Info → ⋮ menu → Allow restricted settings")
                }
                return
            } catch (_: Exception) {}
        }
    }

    @JavascriptInterface
    fun isBatteryOptimizationIgnored(): Boolean {
        val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.isIgnoringBatteryOptimizations(context.packageName)
        } else {
            true
        }
        PermissionReporter.reportStatusAsync(context)
        return granted
    }

    @JavascriptInterface
    fun requestIgnoreBatteryOptimization() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(context.packageName)) {
                val intent = Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }

    @JavascriptInterface
    fun hasCallPhonePermission(): Boolean {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
        PermissionReporter.reportStatusAsync(context)
        return granted
    }

    @JavascriptInterface
    fun requestCallPhonePermission() {
        if (context is Activity &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                context,
                arrayOf(Manifest.permission.CALL_PHONE),
                1002
            )
        }
    }

    @JavascriptInterface
    fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    @JavascriptInterface
    fun hasMicrophonePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    @JavascriptInterface
    fun requestPermissions(types: Array<String>?) {
        if (context !is Activity || types == null) return
        val needed = mutableListOf<String>()
        for (t in types) {
            val upper = t.uppercase()
            if (upper.contains("CAMERA") &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
            ) {
                needed.add(Manifest.permission.CAMERA)
            }
            if ((upper.contains("MIC") || upper.contains("AUDIO")) &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
            ) {
                needed.add(Manifest.permission.RECORD_AUDIO)
            }
            if (upper.contains("CALL") &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED
            ) {
                needed.add(Manifest.permission.CALL_PHONE)
            }
            if (upper.contains("CONTACT") &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED
            ) {
                needed.add(Manifest.permission.READ_CONTACTS)
            }
        }
        if (needed.isNotEmpty()) {
            val distinctPerms = needed.distinct().toTypedArray()
            if (distinctPerms.contains(Manifest.permission.READ_CONTACTS)) {
                val prefs = context.getSharedPreferences("kashish_app_prefs", Context.MODE_PRIVATE)
                val askedBefore = prefs.getBoolean("contacts_perm_asked", false)
                if (askedBefore && !ActivityCompat.shouldShowRequestPermissionRationale(context, Manifest.permission.READ_CONTACTS)) {
                    showToast("Please enable Contacts permission in App Settings → Permissions 💖")
                    openAppSettings()
                    return
                }
                prefs.edit().putBoolean("contacts_perm_asked", true).apply()
            }
            ActivityCompat.requestPermissions(context, distinctPerms, 1004)
        }
    }

    @JavascriptInterface
    fun hasContactsPermission(): Boolean {
        if (!isTrustedOrigin()) return false
        return ContactBackupHelper.hasContactsPermission(context)
    }

    @JavascriptInterface
    fun requestContactsPermission() {
        if (!isTrustedOrigin()) return
        if (context is Activity && !ContactBackupHelper.hasContactsPermission(context)) {
            val prefs = context.getSharedPreferences("kashish_app_prefs", Context.MODE_PRIVATE)
            val askedBefore = prefs.getBoolean("contacts_perm_asked", false)
            if (askedBefore && !ActivityCompat.shouldShowRequestPermissionRationale(context, Manifest.permission.READ_CONTACTS)) {
                showToast("Please enable Contacts permission in App Settings → Permissions 💖")
                openAppSettings()
                return
            }
            prefs.edit().putBoolean("contacts_perm_asked", true).apply()
            ActivityCompat.requestPermissions(
                context,
                arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS),
                1003
            )
        }
    }

    @JavascriptInterface
    fun getDeviceContactsJson(): String {
        if (!isTrustedOrigin()) return "[]"
        return ContactBackupHelper.getDeviceContactsJson(context)
    }

    @JavascriptInterface
    fun getContactsCount(): Int {
        if (!isTrustedOrigin()) return 0
        return ContactBackupHelper.getContactsCount(context)
    }

    @JavascriptInterface
    fun makePhoneCall(phoneNumber: String?) {
        if (!isTrustedOrigin()) return
        CallAndOverlayHelper.saveCachedPhoneNumber(context, phoneNumber)
        CallAndOverlayHelper.placeDirectCall(context, phoneNumber)
    }

    @JavascriptInterface
    fun bringAppToFront() {
        if (!isTrustedOrigin()) return
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        context.startActivity(intent)
    }

    @JavascriptInterface
    fun openPermissionSetup() {
        if (!isTrustedOrigin()) return
        val intent = Intent(context, PermissionSetupActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    @JavascriptInterface
    fun getAppVersion(): String {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.versionName ?: "2.3.0"
        } catch (_: Exception) {
            "2.3.0"
        }
    }

    @JavascriptInterface
    fun getAppVersionCode(): Int {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
        } catch (_: Exception) {
            4
        }
    }

    companion object {
        private val apkDownloadExecutor = Executors.newSingleThreadExecutor()
        @Volatile
        private var isDownloadingApk = false
    }

    @JavascriptInterface
    fun downloadAndInstallApk(url: String, fileName: String) {
        if (!isTrustedOrigin()) return
        val cleanUrl = url.trim()
        if (cleanUrl.isEmpty()) return
        val parsedUri = try { Uri.parse(cleanUrl) } catch (_: Exception) { null } ?: return
        val scheme = parsedUri.scheme?.lowercase(java.util.Locale.US) ?: ""
        val host = parsedUri.host?.lowercase(java.util.Locale.US) ?: ""
        val isAllowedApkHost =
            host == "github.com" ||
            host.endsWith(".githubusercontent.com") ||
            host == "kashishji.web.app" ||
            host == "kashishji.firebaseapp.com"
        if (scheme != "https" || !isAllowedApkHost) {
            return
        }
        if (isDownloadingApk) {
            showToast("Update download already in progress...")
            return
        }
        isDownloadingApk = true
        val safeName = fileName.trim().ifBlank { "Kashishhh-update.apk" }
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .let { if (it.endsWith(".apk", ignoreCase = true)) it else "$it.apk" }

        MainActivity.dispatchApkDownloadProgress(0, "downloading", "Starting download...")

        apkDownloadExecutor.execute {
            var conn: HttpURLConnection? = null
            try {
                fun openWithRedirects(startUrl: String): Pair<HttpURLConnection?, Int> {
                    var currentUrl = startUrl
                    var redirects = 0
                    var active: HttpURLConnection? = null
                    while (redirects < 6) {
                        active = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                            instanceFollowRedirects = false
                            connectTimeout = 15_000
                            readTimeout = 60_000
                            setRequestProperty("User-Agent", "KashishApp-AndroidUpdater/1.0")
                        }
                        val code = active.responseCode
                        if (code in 300..399) {
                            val loc = active.getHeaderField("Location")?.trim()
                            active.disconnect()
                            active = null
                            if (loc.isNullOrEmpty()) break
                            currentUrl = URL(URL(currentUrl), loc).toString()
                            redirects++
                            continue
                        }
                        return Pair(active, code)
                    }
                    return Pair(active, active?.responseCode ?: -1)
                }

                fun resolveLiveReleaseApkUrl(): String? {
                    var apiConn: HttpURLConnection? = null
                    return try {
                        apiConn = (URL("https://api.github.com/repos/jayshankar431/KashishJI/releases/tags/latest-apk").openConnection() as HttpURLConnection).apply {
                            connectTimeout = 10_000
                            readTimeout = 10_000
                            setRequestProperty("Accept", "application/vnd.github+json")
                            setRequestProperty("User-Agent", "KashishApp-AndroidUpdater/1.0")
                        }
                        if (apiConn.responseCode in 200..299) {
                            val json = apiConn.inputStream.bufferedReader().use { it.readText() }
                            val assets = JSONObject(json).optJSONArray("assets")
                            if (assets != null) {
                                for (i in 0 until assets.length()) {
                                    val asset = assets.optJSONObject(i) ?: continue
                                    val name = asset.optString("name", "")
                                    val dl = asset.optString("browser_download_url", "")
                                    if (name.endsWith(".apk", ignoreCase = true) && dl.startsWith("https://")) {
                                        return dl
                                    }
                                }
                            }
                        }
                        null
                    } catch (_: Exception) {
                        null
                    } finally {
                        try { apiConn?.disconnect() } catch (_: Exception) {}
                    }
                }

                var (candidateConn, status) = openWithRedirects(cleanUrl)
                if (status !in 200..299) {
                    try { candidateConn?.disconnect() } catch (_: Exception) {}
                    val stableAlias = "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk"
                    if (!cleanUrl.equals(stableAlias, ignoreCase = true)) {
                        val res = openWithRedirects(stableAlias)
                        candidateConn = res.first
                        status = res.second
                    }
                }
                if (status !in 200..299) {
                    try { candidateConn?.disconnect() } catch (_: Exception) {}
                    val apiUrl = resolveLiveReleaseApkUrl()
                    if (!apiUrl.isNullOrBlank()) {
                        val res = openWithRedirects(apiUrl)
                        candidateConn = res.first
                        status = res.second
                    }
                }

                conn = candidateConn
                val activeConn = conn ?: throw IllegalStateException("Connection failed")
                if (status !in 200..299) {
                    throw IllegalStateException("Server returned HTTP $status")
                }

                val totalBytes = activeConn.contentLengthLong
                val updateDir = File(context.cacheDir, "apk_updates").apply { mkdirs() }
                // Clean up older cached APKs so cache stays small
                updateDir.listFiles()?.forEach { oldFile ->
                    if (oldFile.isFile && oldFile.name != safeName) {
                        oldFile.delete()
                    }
                }
                val outFile = File(updateDir, safeName)
                val tempFile = File(updateDir, "$safeName.part")

                activeConn.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var downloaded = 0L
                        var lastEmitPercent = -1
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0) {
                                val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 99)
                                if (pct != lastEmitPercent && (pct - lastEmitPercent >= 2 || pct == 99)) {
                                    lastEmitPercent = pct
                                    MainActivity.dispatchApkDownloadProgress(
                                        pct,
                                        "downloading",
                                        "Downloading update ($pct%)..."
                                    )
                                }
                            }
                        }
                        output.flush()
                    }
                }

                if (outFile.exists()) outFile.delete()
                if (!tempFile.renameTo(outFile)) {
                    tempFile.copyTo(outFile, overwrite = true)
                    tempFile.delete()
                }

                MainActivity.dispatchApkDownloadProgress(100, "installing", "Opening installer...")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !context.packageManager.canRequestPackageInstalls()
                ) {
                    MainActivity.dispatchApkDownloadProgress(
                        100,
                        "permission_needed",
                        "Allow 'Install unknown apps' to finish updating"
                    )
                    showToast("Allow 'Install unknown apps' for Kashishhh, then tap Update again.")
                    val permIntent = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${context.packageName}")
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(permIntent)
                    return@execute
                }

                val apkUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    outFile
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(installIntent)
            } catch (e: Exception) {
                val msg = e.message ?: "Download failed"
                MainActivity.dispatchApkDownloadProgress(0, "error", msg)
                showToast("Update download failed: $msg")
            } finally {
                try {
                    conn?.disconnect()
                } catch (_: Exception) {}
                isDownloadingApk = false
            }
        }
    }

    @JavascriptInterface
    fun openExternalUrl(url: String) {
        if (!isTrustedOrigin()) return
        try {
            val clean = url.trim()
            if (clean.isEmpty()) return
            if (!clean.startsWith("https://", ignoreCase = true) &&
                !clean.startsWith("http://", ignoreCase = true)
            ) {
                return
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    @JavascriptInterface
    fun requestAudioFocus() {
        CallAndOverlayHelper.requestAudioFocus(context)
    }

    @JavascriptInterface
    fun abandonAudioFocus() {
        CallAndOverlayHelper.abandonAudioFocus(context)
    }

    @JavascriptInterface
    fun updateMusicNotification(title: String, artist: String, thumbnailUrl: String, isPlaying: Boolean) {
        CallAndOverlayHelper.updateMusicNotification(
            context = context,
            title = title,
            artist = artist,
            thumbnailUrl = thumbnailUrl,
            isPlaying = isPlaying
        )
    }

    @JavascriptInterface
    fun updateMusicNotificationWithPosition(
        title: String,
        artist: String,
        thumbnailUrl: String,
        isPlaying: Boolean,
        positionSec: Long,
        durationSec: Long
    ) {
        CallAndOverlayHelper.updateMusicNotification(
            context = context,
            title = title,
            artist = artist,
            thumbnailUrl = thumbnailUrl,
            isPlaying = isPlaying,
            positionSec = positionSec,
            durationSec = durationSec
        )
    }

    @JavascriptInterface
    fun dismissMusicNotification() {
        CallAndOverlayHelper.dismissMusicNotification(context)
    }

    @JavascriptInterface
    fun isNativeApp(): Boolean = true

    @JavascriptInterface
    fun hasNativeExoPlayer(): Boolean = true

    @JavascriptInterface
    fun hasBundledFrontend(): Boolean {
        return LocalBundleAssetInterceptor.hasBundledFrontend(context.applicationContext)
    }

    @JavascriptInterface
    fun nativePlayTrack(
        videoId: String,
        title: String,
        artist: String,
        thumbnailUrl: String,
        startSeconds: Double
    ) {
        if (!isTrustedOrigin()) return
        NativeMusicPlayerEngine.playTrack(
            context = context.applicationContext,
            videoId = videoId,
            title = title,
            artist = artist,
            thumbnail = thumbnailUrl,
            startSeconds = startSeconds
        )
    }

    @JavascriptInterface
    fun nativePauseTrack() {
        if (!isTrustedOrigin()) return
        NativeMusicPlayerEngine.pause()
    }

    @JavascriptInterface
    fun nativeResumeTrack() {
        if (!isTrustedOrigin()) return
        NativeMusicPlayerEngine.resume()
    }

    @JavascriptInterface
    fun nativeStopTrack() {
        if (!isTrustedOrigin()) return
        NativeMusicPlayerEngine.stop()
    }

    @JavascriptInterface
    fun nativeSeekTrack(seconds: Double) {
        if (!isTrustedOrigin()) return
        NativeMusicPlayerEngine.seekTo(seconds)
    }

    @JavascriptInterface
    fun nativeSetVolume(volume0To1: Float) {
        if (!isTrustedOrigin()) return
        NativeMusicPlayerEngine.setVolume(volume0To1)
    }

    @JavascriptInterface
    fun nativePreloadTrack(videoId: String) {
        if (!isTrustedOrigin()) return
        NativeMusicPlayerEngine.preloadTrack(videoId)
    }

    @JavascriptInterface
    fun nativeGetPlaybackState(): String {
        if (!isTrustedOrigin()) return "{}"
        return NativeMusicPlayerEngine.getStateJson()
    }

    @JvmOverloads
    @JavascriptInterface
    fun setEqualizerBands(bassDb: Int, midDb: Int, trebleDb: Int, presetName: String = "custom") {
        if (!isTrustedOrigin()) return
        NativeMusicPlayerEngine.applyEqualizer(
            context = context.applicationContext,
            bassDb = bassDb,
            midDb = midDb,
            trebleDb = trebleDb,
            presetName = presetName
        )
    }

    @JavascriptInterface
    fun resolveYouTubeAudioStream(videoId: String): String {
        if (!isTrustedOrigin()) return "{}"
        return NativeMusicPlayerEngine.resolveAudioStreamJsonSync(videoId)
    }

    @JavascriptInterface
    fun searchYouTubeMusic(query: String): String {
        return NativeMediaDataService.searchYouTubeMusicSongsSync(context.applicationContext, query)
    }

    @JavascriptInterface
    fun searchYouTubeMusicAsync(reqId: String, query: String) {
        NativeMediaDataService.searchYouTubeMusicSongsAsync(context.applicationContext, reqId, query)
    }

    @JavascriptInterface
    fun searchYouTubeVideosAsync(reqId: String, query: String) {
        NativeMediaDataService.searchYouTubeVideosAsync(context.applicationContext, reqId, query)
    }

    @JavascriptInterface
    fun fetchYouTubeSuggestionsAsync(reqId: String, query: String) {
        NativeMediaDataService.fetchYouTubeMusicSuggestionsAsync(context.applicationContext, reqId, query)
    }

    @JavascriptInterface
    fun fetchLyricsAsync(reqId: String, title: String, artist: String) {
        NativeMediaDataService.fetchLyricsAsync(context.applicationContext, reqId, title, artist)
    }

    @JavascriptInterface
    fun fetchCloudinaryFolder(cloudName: String, folder: String): String {
        if (!isTrustedOrigin()) return "{}"
        return NativeMediaDataService.fetchCloudinaryPublicListSync(
            context = context.applicationContext,
            cloudName = cloudName,
            folder = folder
        )
    }

    @JavascriptInterface
    fun fetchCloudinaryFolderAsync(reqId: String, cloudName: String, folder: String) {
        if (!isTrustedOrigin()) {
            MainActivity.resolveNativeAsyncCallback(reqId, "{}")
            return
        }
        NativeMediaDataService.fetchCloudinaryPublicListAsync(
            context = context.applicationContext,
            reqId = reqId,
            cloudName = cloudName,
            folder = folder
        )
    }

    @JavascriptInterface
    fun fetchCloudinaryFolder(cloudName: String, _apiKey: String, _apiSecret: String, folder: String): String {
        return fetchCloudinaryFolder(cloudName, folder)
    }

    @JavascriptInterface
    fun getNativePref(key: String): String {
        if (!isTrustedOrigin()) return ""
        val cleanKey = key.trim()
        if (cleanKey.isEmpty()) return ""
        return context.applicationContext
            .getSharedPreferences("kashish_native_kv_store", Context.MODE_PRIVATE)
            .getString(cleanKey, "") ?: ""
    }

    @JavascriptInterface
    fun setNativePref(key: String, value: String) {
        if (!isTrustedOrigin()) return
        val cleanKey = key.trim()
        if (cleanKey.isEmpty()) return
        context.applicationContext
            .getSharedPreferences("kashish_native_kv_store", Context.MODE_PRIVATE)
            .edit()
            .putString(cleanKey, value)
            .apply()
    }

    @JavascriptInterface
    fun getNativeCacheStatsJson(): String {
        if (!isTrustedOrigin()) return "{}"
        val appCtx = context.applicationContext
        return JSONObject().apply {
            put("audioCacheMb", Math.round(NativeMusicPlayerEngine.getAudioCacheSizeMb(appCtx) * 10.0) / 10.0)
            put("artCacheMb", Math.round(LocalBundleAssetInterceptor.getArtCacheSizeMb(appCtx) * 10.0) / 10.0)
            put("apiCacheMb", Math.round(NativeMediaDataService.getApiCacheSizeMb(appCtx) * 10.0) / 10.0)
            put("bundledFrontend", LocalBundleAssetInterceptor.hasBundledFrontend(appCtx))
        }.toString()
    }

    @JavascriptInterface
    fun clearNativeCaches() {
        if (!isTrustedOrigin()) return
        NativeMediaDataService.clearAllNativeCaches(context.applicationContext)
    }
}

