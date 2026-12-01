package com.kashish.admin

import android.content.Context
import android.os.Build
import android.util.Base64
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

/**
 * Strict Admin-Only Authentication, Token Refresh, Biometric Preference & Admin FCM Status Store.
 * Only allows the exact configured verified administrator email (`AUTHORIZED_ADMIN_EMAIL`).
 */
object AdminAuthStore {
    private const val TAG = "AdminAuthStore"
    private const val PREFS_NAME = "k_admin_auth_prefs"
    private const val KEY_ID_TOKEN = "admin_id_token"
    private const val KEY_REFRESH_TOKEN = "admin_refresh_token"
    private const val KEY_EMAIL = "admin_email"
    private const val KEY_UID = "admin_uid"
    private const val KEY_BIOMETRIC_ENABLED = "admin_biometric_lock_enabled"
    private const val KEY_WATCHER_ENABLED = "admin_inbox_watcher_enabled"
    private const val KEY_FCM_TOKEN = "admin_fcm_token"

    const val FIREBASE_PROJECT_ID = "kashishji"
    const val AUTHORIZED_ADMIN_EMAIL = "jayshankar431@gmail.com"
    const val FIREBASE_API_KEY = "AIzaSyAKgj9SY8sz6ESJWKr1SnKhp9CmaB_ls3o"

    private val refreshLock = Any()
    private val syncExecutor = Executors.newSingleThreadExecutor()

    private fun decodeJwtClaims(token: String): JSONObject? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null
            val decoded = Base64.decode(
                parts[1],
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            )
            JSONObject(String(decoded, Charsets.UTF_8))
        } catch (_: Exception) {
            null
        }
    }

    fun isTokenExpired(token: String): Boolean {
        if (token.isBlank()) return true
        val claims = decodeJwtClaims(token) ?: return true
        val expSec = claims.optLong("exp", 0L)
        if (expSec <= 0L) return false
        return (System.currentTimeMillis() / 1000L) >= (expSec - 90L)
    }

    fun hasAuthorizedAdminSession(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val email = prefs.getString(KEY_EMAIL, "").orEmpty().trim()
        val token = prefs.getString(KEY_ID_TOKEN, "").orEmpty().trim()
        val refresh = prefs.getString(KEY_REFRESH_TOKEN, "").orEmpty().trim()
        if (!email.equals(AUTHORIZED_ADMIN_EMAIL, ignoreCase = true) || token.isBlank()) {
            return false
        }
        val claims = decodeJwtClaims(token) ?: return false
        val jwtEmail = claims.optString("email", "").trim()
        if (!jwtEmail.equals(AUTHORIZED_ADMIN_EMAIL, ignoreCase = true)) return false
        return !isTokenExpired(token) || refresh.isNotBlank()
    }

    fun getSavedEmail(context: Context): String =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EMAIL, "").orEmpty()

    fun isBiometricLockEnabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_BIOMETRIC_ENABLED, true)

    fun setBiometricLockEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun isInboxWatcherEnabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_WATCHER_ENABLED, true)

    fun setInboxWatcherEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_WATCHER_ENABLED, enabled).apply()
    }

    fun saveFcmToken(context: Context, token: String) {
        if (token.isBlank()) return
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_FCM_TOKEN, token.trim()).apply()
    }

    fun getSavedFcmToken(context: Context): String =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FCM_TOKEN, "").orEmpty()

    fun signOut(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_ID_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_EMAIL)
            .remove(KEY_UID)
            .apply()
    }

    /**
     * Authenticates administrator via Firebase Identity Toolkit REST API.
     * Immediately rejects any email other than [AUTHORIZED_ADMIN_EMAIL].
     */
    fun signInAdminSync(context: Context, email: String, password: String): Pair<Boolean, String> {
        val cleanEmail = email.trim()
        val cleanPass = password.trim()
        if (!cleanEmail.equals(AUTHORIZED_ADMIN_EMAIL, ignoreCase = true)) {
            return false to "Access restricted to authorized administrator account only."
        }
        if (cleanPass.length < 6) {
            return false to "Please enter your password."
        }

        var conn: HttpURLConnection? = null
        return try {
            val payload = JSONObject().apply {
                put("email", cleanEmail)
                put("password", cleanPass)
                put("returnSecureToken", true)
            }
            conn = (URL("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$FIREBASE_API_KEY")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 12_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(payload.toString())
                it.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                return false to parseAuthError(body)
            }

            val json = JSONObject(body)
            val idToken = json.optString("idToken", "").trim()
            val refreshToken = json.optString("refreshToken", "").trim()
            val uid = json.optString("localId", "").trim()
            val claims = decodeJwtClaims(idToken)
            val jwtEmail = claims?.optString("email", "").orEmpty().trim()
            if (!jwtEmail.equals(AUTHORIZED_ADMIN_EMAIL, ignoreCase = true)) {
                return false to "Verified admin email claim mismatch."
            }

            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ID_TOKEN, idToken)
                .putString(KEY_REFRESH_TOKEN, refreshToken)
                .putString(KEY_EMAIL, jwtEmail)
                .putString(KEY_UID, uid)
                .apply()

            syncAdminFcmTokenAsync(context)
            true to "Welcome back, Jay"
        } catch (e: Exception) {
            false to (e.message ?: "Network error while signing in.")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    fun sendPasswordResetSync(email: String): Pair<Boolean, String> {
        val cleanEmail = email.trim()
        if (!cleanEmail.equals(AUTHORIZED_ADMIN_EMAIL, ignoreCase = true)) {
            return false to "Enter the authorized administrator email first."
        }
        var conn: HttpURLConnection? = null
        return try {
            val payload = JSONObject().apply {
                put("requestType", "PASSWORD_RESET")
                put("email", cleanEmail)
            }
            conn = (URL("https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=$FIREBASE_API_KEY")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 10_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(payload.toString())
                it.flush()
            }
            if (conn.responseCode in 200..299) {
                true to "Password reset email sent to $cleanEmail"
            } else {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                false to parseAuthError(err)
            }
        } catch (e: Exception) {
            false to (e.message ?: "Network error")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    fun getFreshTokenSync(context: Context, forceRefresh: Boolean = false): String {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getString(KEY_ID_TOKEN, "").orEmpty().trim()
        if (!forceRefresh && current.isNotBlank() && !isTokenExpired(current)) {
            return current
        }
        synchronized(refreshLock) {
            val latest = prefs.getString(KEY_ID_TOKEN, "").orEmpty().trim()
            if (!forceRefresh && latest.isNotBlank() && !isTokenExpired(latest)) {
                return latest
            }
            val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, "").orEmpty().trim()
            if (refreshToken.isBlank()) return if (isTokenExpired(latest)) "" else latest

            var conn: HttpURLConnection? = null
            return try {
                conn = (URL("https://securetoken.googleapis.com/v1/token?key=$FIREBASE_API_KEY")
                    .openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8_000
                    readTimeout = 10_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                }
                val encoded = URLEncoder.encode(refreshToken, "UTF-8")
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                    it.write("grant_type=refresh_token&refresh_token=$encoded")
                    it.flush()
                }
                if (conn.responseCode in 200..299) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    val newIdToken = json.optString("id_token", "").trim()
                    val newRefresh = json.optString("refresh_token", "").trim()
                    if (newIdToken.isNotBlank()) {
                        prefs.edit()
                            .putString(KEY_ID_TOKEN, newIdToken)
                            .putString(KEY_REFRESH_TOKEN, newRefresh.ifBlank { refreshToken })
                            .apply()
                        return newIdToken
                    }
                }
                if (isTokenExpired(latest)) "" else latest
            } catch (e: Exception) {
                Log.w(TAG, "Admin token refresh note: ${e.message}")
                if (isTokenExpired(latest)) "" else latest
            } finally {
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }
    }

    fun syncAdminFcmTokenAsync(context: Context, tokenOverride: String? = null) {
        val appCtx = context.applicationContext
        if (!hasAuthorizedAdminSession(appCtx)) return
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                val resolved = if (task.isSuccessful && !task.result.isNullOrBlank()) {
                    task.result!!.also { saveFcmToken(appCtx, it) }
                } else {
                    tokenOverride ?: getSavedFcmToken(appCtx)
                }
                writeAdminDeviceStatus(appCtx, resolved)
            }
        } catch (_: Exception) {
            writeAdminDeviceStatus(appCtx, tokenOverride ?: getSavedFcmToken(appCtx))
        }
    }

    private fun writeAdminDeviceStatus(context: Context, fcmToken: String) {
        syncExecutor.execute {
            val token = getFreshTokenSync(context)
            if (token.isBlank()) return@execute
            var conn: HttpURLConnection? = null
            try {
                val url = "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/(default)/documents/settings/admin_device_status"
                conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "PATCH"
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Authorization", "Bearer $token")
                }
                val fields = JSONObject().apply {
                    put("adminEmail", JSONObject().put("stringValue", AUTHORIZED_ADMIN_EMAIL))
                    put("deviceModel", JSONObject().put("stringValue", "${Build.MANUFACTURER} ${Build.MODEL}".trim()))
                    put("appName", JSONObject().put("stringValue", "K Admin"))
                    put("updatedAt", JSONObject().put("integerValue", System.currentTimeMillis().toString()))
                    if (fcmToken.isNotBlank()) {
                        put("fcmToken", JSONObject().put("stringValue", fcmToken))
                    }
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                    it.write(JSONObject().put("fields", fields).toString())
                    it.flush()
                }
                conn.responseCode
            } catch (_: Exception) {
            } finally {
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }
    }

    private fun parseAuthError(body: String): String {
        val code = try {
            JSONObject(body).optJSONObject("error")?.optString("message", "").orEmpty()
        } catch (_: Exception) {
            body
        }
        return when {
            code.contains("INVALID_LOGIN_CREDENTIALS") ||
                code.contains("INVALID_PASSWORD") ||
                code.contains("EMAIL_NOT_FOUND") -> "Incorrect admin password."
            code.contains("TOO_MANY_ATTEMPTS") -> "Too many attempts. Try again shortly."
            code.isBlank() -> "Connection failed. Check internet."
            else -> code.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
        }
    }
}
