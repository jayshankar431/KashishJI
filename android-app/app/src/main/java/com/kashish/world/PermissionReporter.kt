package com.kashish.world

import android.Manifest
import android.app.ActivityManager
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

data class PermissionStatusSnapshot(
    val notifications: Boolean,
    val overlay: Boolean,
    val overlaySupported: Boolean,
    val fullScreenIntent: Boolean,
    val callPhone: Boolean,
    val camera: Boolean,
    val microphone: Boolean,
    val contacts: Boolean,
    val batteryUnrestricted: Boolean,
    val autostartConfigured: Boolean,
    val backgroundServiceRunning: Boolean,
    val deviceModel: String
) {
    val allRequiredGranted: Boolean
        get() = (overlay || !overlaySupported) &&
            fullScreenIntent &&
            notifications &&
            callPhone &&
            camera &&
            microphone &&
            contacts &&
            batteryUnrestricted
}

object PermissionReporter {
    private const val TAG = "PermissionReporter"
    private const val PREFS_NAME = "kashish_app_prefs"
    private const val KEY_AUTOSTART_OPENED = "autostart_settings_opened"
    private const val KEY_SETUP_COMPLETED = "first_launch_setup_completed"
    private const val KEY_FCM_TOKEN = "cached_fcm_token"
    private const val KEY_AUTH_TOKEN = "cached_firebase_auth_token"
    private const val KEY_REFRESH_TOKEN = "cached_firebase_refresh_token"
    private const val KEY_FIREBASE_API_KEY = "cached_firebase_api_key"
    private const val KEY_USER_UID = "cached_user_uid"
    private const val KEY_USER_NAME = "cached_user_name"
    private const val KEY_USER_EMAIL = "cached_user_email"
    private const val KEY_BASE_URL = "cached_web_base_url"
    private const val FIREBASE_PROJECT_ID = "kashishji"
    private const val DEFAULT_FIREBASE_API_KEY = "AIzaSyAKgj9SY8sz6ESJWKr1SnKhp9CmaB_ls3o"
    const val DEFAULT_WEB_URL = "https://kashishji.web.app"

    private val executor = Executors.newSingleThreadExecutor()
    private val tokenRefreshLock = Any()

    private val _isAdminFlow = MutableStateFlow(false)
    val isAdminFlow: StateFlow<Boolean> = _isAdminFlow.asStateFlow()

    fun refreshAdminState(context: Context): Boolean {
        val authorized = isAuthorizedAdmin(context.applicationContext)
        _isAdminFlow.value = authorized
        return authorized
    }

    fun isFirstLaunchSetupCompleted(context: Context): Boolean {
        val snap = collectSnapshot(context)
        return snap.allRequiredGranted
    }

    fun allRequiredPermissionsGranted(context: Context): Boolean {
        return collectSnapshot(context).allRequiredGranted
    }

    fun markFirstLaunchSetupCompleted(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SETUP_COMPLETED, true)
            .putBoolean(KEY_AUTOSTART_OPENED, true)
            .apply()
    }

    fun isAutostartConfigured(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTOSTART_OPENED, true)
    }

    fun markAutostartConfigured(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTOSTART_OPENED, true)
            .apply()
    }

    fun saveFcmToken(context: Context, token: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FCM_TOKEN, token)
            .apply()
    }

    fun getSavedFcmToken(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FCM_TOKEN, "") ?: ""
    }

    private fun decodeJwtClaims(token: String): JSONObject? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null
            val decoded = android.util.Base64.decode(
                parts[1],
                android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
            )
            JSONObject(String(decoded, Charsets.UTF_8))
        } catch (_: Exception) {
            null
        }
    }

    fun saveAuthToken(context: Context, token: String) {
        val cleanToken = token.trim()
        if (cleanToken.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit().putString(KEY_AUTH_TOKEN, cleanToken)
        decodeJwtClaims(cleanToken)?.let { claims ->
            val jwtUid = claims.optString("user_id", "").ifBlank { claims.optString("sub", "") }.trim()
            val jwtEmail = claims.optString("email", "").trim()
            val jwtName = claims.optString("name", "").ifBlank { jwtEmail.substringBefore("@") }.trim()
            if (jwtUid.isNotBlank()) editor.putString(KEY_USER_UID, jwtUid)
            if (jwtEmail.isNotBlank()) editor.putString(KEY_USER_EMAIL, jwtEmail)
            if (jwtName.isNotBlank() && prefs.getString(KEY_USER_NAME, "").isNullOrBlank()) {
                editor.putString(KEY_USER_NAME, jwtName)
            }
        }
        editor.apply()
        refreshAdminState(context)
    }

    fun saveAuthCredentials(context: Context, idToken: String, refreshToken: String, apiKey: String) {
        if (idToken.isNotBlank()) saveAuthToken(context, idToken)
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        if (refreshToken.isNotBlank()) editor.putString(KEY_REFRESH_TOKEN, refreshToken.trim())
        if (apiKey.isNotBlank()) editor.putString(KEY_FIREBASE_API_KEY, apiKey.trim())
        editor.apply()
        refreshAdminState(context)
    }

    fun getSavedAuthToken(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_AUTH_TOKEN, "") ?: ""
    }

    fun isAuthTokenExpired(token: String): Boolean {
        if (token.isBlank()) return true
        val claims = decodeJwtClaims(token) ?: return false
        val expSec = claims.optLong("exp", 0L)
        if (expSec <= 0L) return false
        val nowSec = System.currentTimeMillis() / 1000L
        return nowSec >= (expSec - 90L)
    }

    fun getSavedRefreshToken(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_REFRESH_TOKEN, "")?.trim().orEmpty()
    }

    fun getFirebaseApiKey(context: Context): String {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FIREBASE_API_KEY, "")
            ?.trim()
            .takeUnless { it.isNullOrBlank() } ?: DEFAULT_FIREBASE_API_KEY
    }

    fun hasValidOrRefreshableSession(context: Context): Boolean {
        val token = getSavedAuthToken(context)
        if (token.isBlank()) return false
        if (!isAuthTokenExpired(token)) return true
        return getSavedRefreshToken(context).isNotBlank()
    }

    /**
     * Returns a fresh Firebase ID token, automatically exchanging the stored refresh token
     * against Firebase Secure Token API whenever the cached 1-hour ID token is near/past expiry.
     * Must be called from a background IO thread.
     */
    fun getFreshAuthTokenSync(context: Context, forceRefresh: Boolean = false): String {
        val appCtx = context.applicationContext
        val current = getSavedAuthToken(appCtx)
        if (!forceRefresh && current.isNotBlank() && !isAuthTokenExpired(current)) {
            return current
        }
        synchronized(tokenRefreshLock) {
            val latest = getSavedAuthToken(appCtx)
            val latestExpired = isAuthTokenExpired(latest)
            if (!forceRefresh && latest.isNotBlank() && !latestExpired) {
                return latest
            }
            val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, "")?.trim().orEmpty()
            val apiKey = getFirebaseApiKey(appCtx)
            if (refreshToken.isBlank()) {
                return if (latestExpired) "" else latest
            }
            var conn: HttpURLConnection? = null
            return try {
                val url = URL("https://securetoken.googleapis.com/v1/token?key=$apiKey")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8_000
                    readTimeout = 10_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                }
                val encodedRefresh = java.net.URLEncoder.encode(refreshToken, "UTF-8")
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                    it.write("grant_type=refresh_token&refresh_token=$encodedRefresh")
                    it.flush()
                }
                if (conn.responseCode in 200..299) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    val newIdToken = json.optString("id_token", "").trim()
                    val newRefresh = json.optString("refresh_token", "").trim()
                    if (newIdToken.isNotBlank()) {
                        saveAuthCredentials(appCtx, newIdToken, newRefresh.ifBlank { refreshToken }, apiKey)
                        return newIdToken
                    }
                }
                if (latestExpired) "" else latest
            } catch (e: Exception) {
                Log.w(TAG, "Token refresh note: ${e.message}")
                if (latestExpired) "" else latest
            } finally {
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }
    }

    fun saveUserInfo(context: Context, uid: String, name: String, email: String) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        if (uid.isNotBlank()) editor.putString(KEY_USER_UID, uid.trim())
        if (name.isNotBlank()) editor.putString(KEY_USER_NAME, name.trim())
        if (email.isNotBlank()) editor.putString(KEY_USER_EMAIL, email.trim())
        editor.apply()
        refreshAdminState(context)
    }

    fun getSavedUserUid(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_USER_UID, "")?.trim().orEmpty()
        if (saved.isNotBlank()) return saved
        val token = getSavedAuthToken(context)
        val jwtUid = decodeJwtClaims(token)?.let {
            it.optString("user_id", "").ifBlank { it.optString("sub", "") }.trim()
        }.orEmpty()
        if (jwtUid.isNotBlank()) {
            prefs.edit().putString(KEY_USER_UID, jwtUid).apply()
        }
        return jwtUid
    }

    fun getSavedUserEmail(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_USER_EMAIL, "")?.trim().orEmpty()
        if (saved.isNotBlank()) return saved
        val token = getSavedAuthToken(context)
        return decodeJwtClaims(token)?.optString("email", "")?.trim().orEmpty()
    }

    const val AUTHORIZED_ADMIN_EMAIL = "jayshankar431@gmail.com"

    /**
     * Verifies that the signed-in session belongs to the exact configured Admin email
     * AND holds an active auth token whose JWT claims (when parseable) confirm the
     * verified admin email. Enforces client-side admin gating alongside Firestore Rules.
     */
    fun isAuthorizedAdmin(context: Context): Boolean {
        val email = getSavedUserEmail(context)
        val token = getSavedAuthToken(context)
        if (!email.equals(AUTHORIZED_ADMIN_EMAIL, ignoreCase = true) || token.isBlank()) {
            return false
        }
        val claims = decodeJwtClaims(token) ?: return false
        val jwtEmail = claims.optString("email", "").trim()
        val emailVerified = claims.optBoolean("email_verified", false)
        return jwtEmail.equals(AUTHORIZED_ADMIN_EMAIL, ignoreCase = true) && emailVerified
    }

    fun clearSavedAuth(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_AUTH_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_UID)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_NAME)
            .apply()
        _isAdminFlow.value = false
    }

    fun getSavedUserName(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val explicitName = prefs.getString(KEY_USER_NAME, "")?.trim() ?: ""
        if (explicitName.isNotBlank()) return explicitName
        val email = getSavedUserEmail(context)
        val token = getSavedAuthToken(context)
        val jwtName = decodeJwtClaims(token)?.optString("name", "")?.trim().orEmpty()
        if (jwtName.isNotBlank()) return jwtName
        if (email.isNotBlank()) return email.substringBefore("@")
        return "User"
    }

    /**
     * Returns a clean display identity for response write-backs (e.g. "Archana (archana@gmail.com)")
     * so Admin Panel always shows the actual user who tapped a button instead of defaulting to "Kashish".
     */
    fun getResponderDisplayIdentity(context: Context): String {
        val name = getSavedUserName(context).replace(Regex("[\\]\\n\\r]"), "").trim()
        val email = getSavedUserEmail(context).replace(Regex("[\\]\\n\\r]"), "").trim()
        return when {
            name.isNotBlank() && email.isNotBlank() && !name.equals(email, ignoreCase = true) && !name.equals("User", ignoreCase = true) ->
                "$name ($email)"
            email.isNotBlank() -> email
            name.isNotBlank() -> name
            else -> "User"
        }
    }

    /**
     * Strict targeting matcher for overlays and notifications.
     * - Returns true for ALL / broadcast messages (no target UID, email, or specific username).
     * - When targeted to a specific email, UID, or username, ONLY returns true on that exact user's account.
     */
    fun isTargetedToCurrentUser(
        context: Context,
        targetUserUid: String = "",
        targetUserEmail: String = "",
        targetUser: String = "",
        targetUserName: String = ""
    ): Boolean {
        val cleanUid = targetUserUid.trim()
        val cleanEmail = targetUserEmail.trim()
        val cleanTarget = targetUser.trim()
        val cleanName = targetUserName.trim()

        val targetIsAll = cleanTarget.isBlank() ||
            cleanTarget.equals("ALL", ignoreCase = true) ||
            cleanTarget.equals("All Users", ignoreCase = true)
        val nameIsAll = cleanName.isBlank() ||
            cleanName.equals("ALL", ignoreCase = true) ||
            cleanName.equals("All Users", ignoreCase = true)

        if (cleanUid.isBlank() && cleanEmail.isBlank() && targetIsAll && nameIsAll) {
            return true
        }

        val currentUid = getSavedUserUid(context).trim()
        val currentEmail = getSavedUserEmail(context).trim()
        val currentName = getSavedUserName(context).trim()
        val currentPrefix = currentEmail.substringBefore("@").trim()

        val effectiveTargetEmail = when {
            cleanEmail.isNotBlank() -> cleanEmail
            cleanTarget.contains("@") -> cleanTarget
            else -> ""
        }

        if (effectiveTargetEmail.isNotBlank()) {
            if (currentEmail.isNotBlank()) {
                return currentEmail.equals(effectiveTargetEmail, ignoreCase = true)
            }
            if (cleanUid.isNotBlank() && currentUid.isNotBlank()) {
                return currentUid.equals(cleanUid, ignoreCase = true)
            }
            return false
        }

        if (cleanUid.isNotBlank()) {
            return currentUid.isNotBlank() && currentUid.equals(cleanUid, ignoreCase = true)
        }

        val specificName = if (!targetIsAll) cleanTarget else cleanName
        if (specificName.isNotBlank()) {
            return (currentName.isNotBlank() && currentName.equals(specificName, ignoreCase = true)) ||
                (currentPrefix.isNotBlank() && currentPrefix.equals(specificName, ignoreCase = true)) ||
                (currentEmail.isNotBlank() && currentEmail.equals(specificName, ignoreCase = true))
        }

        return false
    }

    fun getWebBaseUrl(context: Context): String {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BASE_URL, DEFAULT_WEB_URL) ?: DEFAULT_WEB_URL
        if (raw.contains("kashishhji.web.app")) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_BASE_URL, DEFAULT_WEB_URL)
                .apply()
            return DEFAULT_WEB_URL
        }
        return raw
    }

    fun collectSnapshot(context: Context): PermissionStatusSnapshot {
        val notificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

        val overlaySupported = isOverlaySupportedByDevice(context)

        val overlayGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }

        val fullScreenGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.canUseFullScreenIntent() ?: true
        } else {
            true
        }

        val callPhoneGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED

        val cameraGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        val microphoneGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        val contactsGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        val batteryUnrestricted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        } else {
            true
        }

        val autostart = isAutostartConfigured(context)
        val model = DeviceNameResolver.getFriendlyDeviceName(context)

        return PermissionStatusSnapshot(
            notifications = notificationsGranted,
            overlay = overlayGranted,
            overlaySupported = overlaySupported,
            fullScreenIntent = fullScreenGranted,
            callPhone = callPhoneGranted,
            camera = cameraGranted,
            microphone = microphoneGranted,
            contacts = contactsGranted,
            batteryUnrestricted = batteryUnrestricted,
            autostartConfigured = autostart,
            backgroundServiceRunning = FirestoreOverlayBackgroundService.isRunning,
            deviceModel = model
        )
    }

    /**
     * Android Go / low-RAM devices (Android 8.1+) disable SYSTEM_ALERT_WINDOW at the OS level
     * ("Feature not available because it slows down your phone"). Detect this cleanly so the
     * app falls back to high-priority full-screen notifications instead of blocking setup forever.
     */
    fun isOverlaySupportedByDevice(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                if (am != null && am.isLowRamDevice) {
                    return false
                }
            }
            true
        } catch (_: Exception) {
            true
        }
    }

    fun getInstalledVersionName(context: Context): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "3.1.0"
        } catch (_: Exception) {
            "3.1.0"
        }
    }

    fun getInstalledVersionCode(context: Context): Int {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
        } catch (_: Exception) {
            2000
        }
    }

    fun toJson(context: Context): JSONObject {
        val snap = collectSnapshot(context)
        return JSONObject().apply {
            put("notifications", snap.notifications)
            put("overlay", snap.overlay)
            put("overlaySupported", snap.overlaySupported)
            put("fullScreenIntent", snap.fullScreenIntent)
            put("callPhone", snap.callPhone)
            put("camera", snap.camera)
            put("microphone", snap.microphone)
            put("contacts", snap.contacts)
            put("batteryUnrestricted", snap.batteryUnrestricted)
            put("autostartConfigured", snap.autostartConfigured)
            put("backgroundServiceRunning", snap.backgroundServiceRunning)
            put("allRequiredGranted", snap.allRequiredGranted)
            put("deviceModel", snap.deviceModel)
            put("rawDeviceModel", DeviceNameResolver.getRawHardwareModel())
            put("appVersion", getInstalledVersionName(context))
            put("appVersionCode", getInstalledVersionCode(context))
            val fcm = getSavedFcmToken(context)
            if (fcm.isNotBlank()) {
                put("fcmToken", fcm)
            }
        }
    }

    fun reportStatusAsync(context: Context, fcmTokenOverride: String? = null) {
        val appContext = context.applicationContext
        try {
            if (com.google.firebase.FirebaseApp.getApps(appContext).isEmpty()) {
                syncStatusToFirestore(appContext, fcmTokenOverride ?: getSavedFcmToken(appContext))
                return
            }
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                val resolvedToken = if (task.isSuccessful) {
                    val t = task.result ?: ""
                    if (t.isNotBlank()) saveFcmToken(appContext, t)
                    t
                } else {
                    fcmTokenOverride ?: getSavedFcmToken(appContext)
                }
                syncStatusToFirestore(appContext, resolvedToken)
            }
        } catch (_: Exception) {
            syncStatusToFirestore(appContext, fcmTokenOverride ?: getSavedFcmToken(appContext))
        }
    }

    private fun syncStatusToFirestore(context: Context, token: String, retriedAfterRefresh: Boolean = false) {
        executor.execute {
            var conn: HttpURLConnection? = null
            try {
                val authToken = getFreshAuthTokenSync(context, forceRefresh = retriedAfterRefresh)
                if (authToken.isBlank()) return@execute
                val snap = collectSnapshot(context)
                val cleanToken = token.trim().ifBlank { getSavedFcmToken(context).trim() }
                val fieldPaths = mutableListOf(
                    "overlay",
                    "fullScreenIntent",
                    "notifications",
                    "callPhone",
                    "camera",
                    "microphone",
                    "contacts",
                    "batteryUnrestricted",
                    "autostartConfigured",
                    "backgroundServiceRunning",
                    "deviceModel",
                    "rawDeviceModel",
                    "appVersion",
                    "appVersionCode",
                    "updatedAt"
                )
                if (cleanToken.isNotBlank()) {
                    fieldPaths.add("fcmToken")
                }
                val maskQuery = fieldPaths.joinToString("&") { "updateMask.fieldPaths=$it" }
                val urlStr = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents/settings/device_status?$maskQuery"
                conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "PATCH"
                    connectTimeout = 8000
                    readTimeout = 8000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Authorization", "Bearer $authToken")
                }
                val fields = JSONObject().apply {
                    put("overlay", JSONObject().put("booleanValue", snap.overlay))
                    put("fullScreenIntent", JSONObject().put("booleanValue", snap.fullScreenIntent))
                    put("notifications", JSONObject().put("booleanValue", snap.notifications))
                    put("callPhone", JSONObject().put("booleanValue", snap.callPhone))
                    put("camera", JSONObject().put("booleanValue", snap.camera))
                    put("microphone", JSONObject().put("booleanValue", snap.microphone))
                    put("contacts", JSONObject().put("booleanValue", snap.contacts))
                    put("batteryUnrestricted", JSONObject().put("booleanValue", snap.batteryUnrestricted))
                    put("autostartConfigured", JSONObject().put("booleanValue", snap.autostartConfigured))
                    put("backgroundServiceRunning", JSONObject().put("booleanValue", snap.backgroundServiceRunning))
                    put("deviceModel", JSONObject().put("stringValue", snap.deviceModel))
                    put("rawDeviceModel", JSONObject().put("stringValue", DeviceNameResolver.getRawHardwareModel()))
                    put("appVersion", JSONObject().put("stringValue", getInstalledVersionName(context)))
                    put("appVersionCode", JSONObject().put("integerValue", getInstalledVersionCode(context).toString()))
                    put("updatedAt", JSONObject().put("integerValue", System.currentTimeMillis().toString()))
                    if (cleanToken.isNotBlank()) {
                        put("fcmToken", JSONObject().put("stringValue", cleanToken))
                    }
                }
                val body = JSONObject().put("fields", fields)
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(body.toString())
                    writer.flush()
                }
                val code = conn.responseCode
                Log.d(TAG, "Synced device_status to Firestore (HTTP $code)")
                conn.disconnect()
                conn = null
                if ((code == 401 || code == 403) && !retriedAfterRefresh) {
                    syncStatusToFirestore(context, cleanToken, retriedAfterRefresh = true)
                    return@execute
                }

                // Also persist fcmToken on users/{uid} so Admin Panel and Cloudflare Worker can target this user directly
                val uid = getSavedUserUid(context).trim()
                if (cleanToken.isNotBlank() && uid.isNotBlank()) {
                    var userConn: HttpURLConnection? = null
                    try {
                        val userUrl = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents/users/$uid" +
                            "?updateMask.fieldPaths=fcmToken&updateMask.fieldPaths=fcmTokenUpdatedAt"
                        userConn = (URL(userUrl).openConnection() as HttpURLConnection).apply {
                            requestMethod = "PATCH"
                            connectTimeout = 8000
                            readTimeout = 8000
                            doOutput = true
                            setRequestProperty("Content-Type", "application/json")
                            setRequestProperty("Authorization", "Bearer $authToken")
                        }
                        val userFields = JSONObject().apply {
                            put("fcmToken", JSONObject().put("stringValue", cleanToken))
                            put("fcmTokenUpdatedAt", JSONObject().put("integerValue", System.currentTimeMillis().toString()))
                        }
                        OutputStreamWriter(userConn.outputStream, Charsets.UTF_8).use { writer ->
                            writer.write(JSONObject().put("fields", userFields).toString())
                            writer.flush()
                        }
                        val userCode = userConn.responseCode
                        Log.d(TAG, "Synced fcmToken to users/$uid (HTTP $userCode)")
                    } catch (ue: Exception) {
                        Log.w(TAG, "User fcmToken sync note: ${ue.message}")
                    } finally {
                        try { userConn?.disconnect() } catch (_: Exception) {}
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Device status Firestore sync note: ${e.message}")
            } finally {
                try {
                    conn?.disconnect()
                } catch (_: Exception) {}
            }
        }
    }
}
