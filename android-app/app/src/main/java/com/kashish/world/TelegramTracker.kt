package com.kashish.world

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * 100% Firestore-free Native Telegram Bot Activity Tracker for Admin.
 * Sends section movement, song playback, hug, call, pic, and voice events directly to Telegram.
 */
object TelegramTracker {
    private const val TAG = "TelegramTracker"
    private const val DEFAULT_BOT_TOKEN = "9059563686:AAFWk4GSwXAQNaPeLxyDGik280CKqth7Iz8"
    private const val DEFAULT_CHAT_ID = "1281439462"

    private val executor = Executors.newSingleThreadExecutor()

    fun sendTrackingAlertAsync(context: Context, eventText: String) {
        val cleanText = eventText.trim()
        if (cleanText.isEmpty()) return
        val userName = PermissionReporter.getSavedUserName(context.applicationContext).ifBlank { "Kashish" }
        val fullMessage = "[$userName] $cleanText"

        executor.execute {
            postTelegramMessage(DEFAULT_BOT_TOKEN, DEFAULT_CHAT_ID, fullMessage)
        }
    }

    private fun postTelegramMessage(botToken: String, chatId: String, text: String) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL("https://api.telegram.org/bot$botToken/sendMessage")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8_000
                readTimeout = 8_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            val payload = JSONObject().apply {
                put("chat_id", chatId)
                put("text", text)
            }
            conn.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
            }
            conn.responseCode
        } catch (e: Exception) {
            Log.w(TAG, "Failed to send Telegram alert: ${e.message}")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }
}
