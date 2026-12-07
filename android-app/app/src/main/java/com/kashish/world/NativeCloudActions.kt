package com.kashish.world

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.Executors
import kotlin.math.roundToInt

/**
 * 100% Native Kotlin Bidirectional Cloud Engine (Zero WebView needed):
 * Writes Hugs, Cute Pics, Voice Notes, Activity Logs, Stats, and Phone Contacts Backup
 * directly to the exact same Firebase Firestore (`kashishji`) & Cloudinary endpoints
 * that the Web Admin Panel reads in real time.
 */
object NativeCloudActions {
    private const val TAG = "NativeCloudActions"
    private const val PROJECT_ID = "kashishji"
    private const val BASE_DOCS = "https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/(default)/documents"
    private const val CHUNK_SIZE = 550_000
    private const val PREFS_CONTACTS_SYNC = "kashish_native_contacts_sync"
    private const val KEY_LAST_CONTACTS_SYNC_MS = "last_contacts_sync_ms"

    private val cloudExecutor = Executors.newFixedThreadPool(3)
    @Volatile
    private var cachedAppContext: Context? = null

    private fun nowIsoUtc(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    private fun sVal(v: String) = JSONObject().put("stringValue", v)
    private fun iVal(v: Long) = JSONObject().put("integerValue", v.toString())
    private fun bVal(v: Boolean) = JSONObject().put("booleanValue", v)

    private fun postFirestoreDocDetailed(
        context: Context,
        collection: String,
        fields: JSONObject,
        retriedAfterRefresh: Boolean = false
    ): Pair<Boolean, String> {
        var conn: HttpURLConnection? = null
        return try {
            val token = PermissionReporter.getFreshAuthTokenSync(context, forceRefresh = retriedAfterRefresh)
            if (token.isBlank()) {
                return false to "Please sign in first to send to Cloud"
            }
            conn = (URL("$BASE_DOCS/$collection").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 9_000
                readTimeout = 12_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $token")
            }
            val payload = JSONObject().put("fields", fields).toString()
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(payload)
                it.flush()
            }
            val code = conn.responseCode
            if ((code == 401 || code == 403) && !retriedAfterRefresh) {
                conn.disconnect()
                return postFirestoreDocDetailed(context, collection, fields, retriedAfterRefresh = true)
            }
            if (code in 200..299) {
                true to "OK"
            } else {
                val errBody = try {
                    conn.errorStream?.bufferedReader()?.use { it.readText() }?.take(220).orEmpty()
                } catch (_: Exception) {
                    ""
                }
                Log.w(TAG, "postFirestoreDoc($collection) HTTP $code: $errBody")
                val hint = when (code) {
                    401 -> "Session expired — please sign in again in Settings"
                    403 -> "Permission denied — please sign in again"
                    else -> "Cloud error (HTTP $code)"
                }
                false to hint
            }
        } catch (e: Exception) {
            Log.w(TAG, "postFirestoreDoc($collection) note: ${e.message}")
            false to (e.message ?: "Network error")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun postFirestoreDoc(
        context: Context,
        collection: String,
        fields: JSONObject
    ): Boolean = postFirestoreDocDetailed(context, collection, fields).first

    private fun commitFirestoreWrites(
        context: Context,
        writes: JSONArray,
        retriedAfterRefresh: Boolean = false
    ): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            val token = PermissionReporter.getFreshAuthTokenSync(context, forceRefresh = retriedAfterRefresh)
            if (token.isBlank()) return false
            conn = (URL("$BASE_DOCS:commit").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 15_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $token")
            }
            val body = JSONObject().put("writes", writes).toString()
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(body)
                it.flush()
            }
            val code = conn.responseCode
            if ((code == 401 || code == 403) && !retriedAfterRefresh) {
                conn.disconnect()
                return commitFirestoreWrites(context, writes, retriedAfterRefresh = true)
            }
            code in 200..299
        } catch (e: Exception) {
            Log.w(TAG, "commitFirestoreWrites note: ${e.message}")
            false
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    /**
     * Atomically increments a counter field in `settings/stats` (matches web `incrementStat`).
     */
    fun incrementStatAsync(context: Context, statName: String) {
        val appCtx = context.applicationContext
        cachedAppContext = appCtx
        cloudExecutor.execute {
            incrementStatSync(appCtx, statName)
        }
    }

    private fun incrementStatSync(context: Context, statName: String) {
        val nowMs = System.currentTimeMillis()
        val nowIso = nowIsoUtc()
        val docName = "projects/$PROJECT_ID/databases/(default)/documents/settings/stats"

        val updateFields = JSONObject().apply {
            put("lastUpdatedAt", iVal(nowMs))
            put("lastUpdatedIso", sVal(nowIso))
            if (statName == "app_opens" || statName == "unlocks") {
                put("lastOpenedAt", iVal(nowMs))
                put("lastOpenedIso", sVal(nowIso))
            }
            if (statName.startsWith("visit_")) {
                put("lastActiveScreen", sVal(statName.removePrefix("visit_")))
            }
        }
        val maskPaths = JSONArray().apply {
            put("lastUpdatedAt")
            put("lastUpdatedIso")
            if (statName == "app_opens" || statName == "unlocks") {
                put("lastOpenedAt")
                put("lastOpenedIso")
            }
            if (statName.startsWith("visit_")) {
                put("lastActiveScreen")
            }
        }

        val writes = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("update", JSONObject().apply {
                        put("name", docName)
                        put("fields", updateFields)
                    })
                    put("updateMask", JSONObject().put("fieldPaths", maskPaths))
                    put("updateTransforms", JSONArray().put(
                        JSONObject().apply {
                            put("fieldPath", statName)
                            put("increment", iVal(1L))
                        }
                    ))
                }
            )
        }
        commitFirestoreWrites(context, writes)
    }

    /**
     * Logs a user action into Firestore `activity` (visible live in Admin Panel Activity Log).
     */
    fun logActivityAsync(context: Context, description: String, type: String = "general") {
        val appCtx = context.applicationContext
        cachedAppContext = appCtx
        TelegramTracker.sendTrackingAlertAsync(appCtx, "[$type] $description")
        cloudExecutor.execute {
            logActivitySync(appCtx, description, type)
        }
    }

    fun logActivity(description: String, type: String = "general") {
        val appCtx = cachedAppContext ?: return
        logActivityAsync(appCtx, description, type)
    }

    private fun logActivitySync(context: Context, description: String, type: String) {
        val nowMs = System.currentTimeMillis()
        val nowIso = nowIsoUtc()
        val email = PermissionReporter.getSavedUserEmail(context).ifBlank { "kashish" }
        val deviceName = DeviceNameResolver.getFriendlyDeviceName(context)
        val fields = JSONObject().apply {
            put("description", sVal(description))
            put("rawHtml", sVal(description))
            put("type", sVal(type))
            put("timestamp", iVal(nowMs))
            put("dateIso", sVal(nowIso))
            put("dateDay", sVal(nowIso.take(10)))
            put("userEmail", sVal(email))
            put("deviceName", sVal(deviceName))
        }
        postFirestoreDoc(context, "activity", fields)
    }

    /**
     * Sends a warm hug to Admin Panel Inbox + increments `hugs` stat + logs activity.
     */
    fun sendHugAsync(context: Context) {
        val appCtx = context.applicationContext
        cloudExecutor.execute {
            val nowMs = System.currentTimeMillis()
            val nowIso = nowIsoUtc()
            val email = PermissionReporter.getSavedUserEmail(appCtx).ifBlank { "kashish" }
            val uid = PermissionReporter.getSavedUserUid(appCtx)

            incrementStatSync(appCtx, "hugs")
            postFirestoreDoc(
                appCtx,
                "inbox",
                JSONObject().apply {
                    put("type", sVal("hug"))
                    put("caption", sVal("Sent a warm hug!"))
                    put("mediaUrl", sVal(""))
                    put("createdAt", iVal(nowMs))
                    put("dateIso", sVal(nowIso))
                    put("read", bVal(false))
                    put("senderEmail", sVal(email))
                    put("senderUid", sVal(uid))
                }
            )
            logActivitySync(appCtx, "Sent a warm virtual hug 💖", "hug")
        }
    }

    /**
     * Compresses a selected/captured photo cleanly off the UI thread, uploads to Cloudinary
     * (when unsigned preset is configured in Admin Panel) or falls back to Firestore chunked media
     * (`firestore-chunked://`), and writes exact `inbox` + `media` docs for Admin Panel.
     */
    fun uploadCutePicSync(
        context: Context,
        imageUri: Uri,
        caption: String,
        onProgress: (Int) -> Unit
    ): Pair<Boolean, String> {
        return try {
            onProgress(10)
            // Ensure auth token is fresh before uploading chunks/documents
            val freshToken = PermissionReporter.getFreshAuthTokenSync(context)
            val uid = PermissionReporter.getSavedUserUid(context)
            if (freshToken.isBlank() || uid.isBlank()) {
                return false to "Session expired — please sign in again in Settings"
            }

            val jpegBytes = compressImageUriToJpeg(context, imageUri, maxDim = 880, quality = 74)
                ?: return false to "Could not read selected image"
            onProgress(30)

            val site = NativeSiteRepository.siteConfig.value
            val (uploadedUrl, storagePath) = uploadBytesToCloudOrChunks(
                context = context,
                bytes = jpegBytes,
                mimeType = "image/jpeg",
                fileName = "cute_pic_${System.currentTimeMillis()}.jpg",
                resourceType = "image",
                cloudName = site.cloudinaryCloudName,
                uploadPreset = site.cloudinaryUploadPreset,
                folder = "uploads_from_her",
                onProgress = onProgress
            ) ?: return false to "Photo upload failed — check internet or sign in again"

            onProgress(88)
            val nowMs = System.currentTimeMillis()
            val nowIso = nowIsoUtc()
            val cleanCaption = caption.trim().ifBlank { "Sent a cute photo 💖" }
            val email = PermissionReporter.getSavedUserEmail(context).ifBlank { "kashish" }

            val (inboxOk, inboxErr) = postFirestoreDocDetailed(
                context,
                "inbox",
                JSONObject().apply {
                    put("type", sVal("photo"))
                    put("caption", sVal(cleanCaption))
                    put("mediaUrl", sVal(uploadedUrl))
                    put("storagePath", sVal(storagePath))
                    put("createdAt", iVal(nowMs))
                    put("dateIso", sVal(nowIso))
                    put("read", bVal(false))
                    put("senderEmail", sVal(email))
                    put("senderUid", sVal(uid))
                }
            )
            postFirestoreDoc(
                context,
                "media",
                JSONObject().apply {
                    put("name", sVal(cleanCaption))
                    put("url", sVal(uploadedUrl))
                    put("storagePath", sVal(storagePath))
                    put("type", sVal("image"))
                    put("category", sVal("Uploads From Her"))
                    put("uploadedBy", sVal("her"))
                    put("views", iVal(0L))
                    put("createdAt", iVal(nowMs))
                    put("dateIso", sVal(nowIso))
                }
            )
            incrementStatSync(context, "photos_received")
            logActivitySync(context, "Sent a cute photo: $cleanCaption 📸", "photo")
            onProgress(100)

            if (inboxOk) true to "Cute pic sent! 💖" else false to inboxErr
        } catch (e: Exception) {
            false to (e.message ?: "Photo upload failed")
        }
    }

    /**
     * Uploads a photo or video URI from Precious Frames directly to Cloudinary/Firestore `media`.
     */
    fun uploadGalleryMediaSync(
        context: Context,
        mediaUri: Uri,
        caption: String,
        onProgress: (Int) -> Unit
    ): Pair<Boolean, String> {
        return try {
            onProgress(10)
            val freshToken = PermissionReporter.getFreshAuthTokenSync(context)
            val uid = PermissionReporter.getSavedUserUid(context)
            if (freshToken.isBlank() || uid.isBlank()) {
                return false to "Session expired — please sign in again in Settings"
            }

            val rawMime = context.contentResolver.getType(mediaUri)?.lowercase().orEmpty()
            val isVideo = rawMime.startsWith("video/")
            val bytes = if (isVideo) {
                context.contentResolver.openInputStream(mediaUri)?.use { it.readBytes() }
                    ?: return false to "Could not read selected video"
            } else {
                compressImageUriToJpeg(context, mediaUri, maxDim = 1080, quality = 80)
                    ?: return false to "Could not read selected photo"
            }
            onProgress(30)

            val site = NativeSiteRepository.siteConfig.value
            val ext = if (isVideo) "mp4" else "jpg"
            val mimeType = if (isVideo) (rawMime.ifBlank { "video/mp4" }) else "image/jpeg"
            val resourceType = if (isVideo) "video" else "image"
            val targetFolder = site.cloudinaryGalleryFolder.ifBlank { "uploads_from_her" }
            val (uploadedUrl, storagePath) = uploadBytesToCloudOrChunks(
                context = context,
                bytes = bytes,
                mimeType = mimeType,
                fileName = "frame_${System.currentTimeMillis()}.$ext",
                resourceType = resourceType,
                cloudName = site.cloudinaryCloudName,
                uploadPreset = site.cloudinaryUploadPreset,
                folder = targetFolder,
                onProgress = onProgress
            ) ?: return false to "Upload failed — check internet or sign in again"

            onProgress(88)
            val nowMs = System.currentTimeMillis()
            val nowIso = nowIsoUtc()
            val cleanCaption = caption.trim().ifBlank { "Precious Frame 📸" }
            val ok = postFirestoreDoc(
                context,
                "media",
                JSONObject().apply {
                    put("name", sVal(cleanCaption))
                    put("url", sVal(uploadedUrl))
                    put("storagePath", sVal(storagePath))
                    put("type", sVal(if (isVideo) "video" else "image"))
                    put("category", sVal("Precious Frames"))
                    put("uploadedBy", sVal("her"))
                    put("views", iVal(0L))
                    put("createdAt", iVal(nowMs))
                    put("dateIso", sVal(nowIso))
                }
            )
            onProgress(100)
            if (ok) true to "Uploaded! 📸" else false to "Failed to save media record"
        } catch (e: Exception) {
            false to (e.message ?: "Upload failed")
        }
    }

    /**
     * Uploads a natively recorded AAC/M4A voice note to Cloudinary or Firestore chunks
     * and creates the exact `inbox` voice record read by Admin Panel.
     */
    fun uploadVoiceNoteSync(
        context: Context,
        audioFile: File,
        caption: String,
        onProgress: (Int) -> Unit
    ): Pair<Boolean, String> {
        return try {
            if (!audioFile.exists() || audioFile.length() < 256L) {
                return false to "Recording was too short"
            }
            onProgress(15)
            val bytes = audioFile.readBytes()
            val site = NativeSiteRepository.siteConfig.value
            val (uploadedUrl, storagePath) = uploadBytesToCloudOrChunks(
                context = context,
                bytes = bytes,
                mimeType = "audio/mp4",
                fileName = "voice_note_${System.currentTimeMillis()}.m4a",
                resourceType = "video",
                cloudName = site.cloudinaryCloudName,
                uploadPreset = site.cloudinaryUploadPreset,
                folder = "uploads_from_her",
                onProgress = onProgress
            ) ?: return false to "Voice upload failed — check internet connection"

            onProgress(90)
            val nowMs = System.currentTimeMillis()
            val nowIso = nowIsoUtc()
            val cleanCaption = caption.trim().ifBlank { "Voice Note 🎙️" }
            val email = PermissionReporter.getSavedUserEmail(context).ifBlank { "kashish" }
            val freshToken = PermissionReporter.getFreshAuthTokenSync(context)
            val uid = PermissionReporter.getSavedUserUid(context)
            if (freshToken.isBlank() || uid.isBlank()) {
                return false to "Session expired — please sign in again in Settings"
            }

            val (inboxOk, inboxErr) = postFirestoreDocDetailed(
                context,
                "inbox",
                JSONObject().apply {
                    put("type", sVal("voice"))
                    put("caption", sVal(cleanCaption))
                    put("mediaUrl", sVal(uploadedUrl))
                    put("storagePath", sVal(storagePath))
                    put("createdAt", iVal(nowMs))
                    put("dateIso", sVal(nowIso))
                    put("read", bVal(false))
                    put("senderEmail", sVal(email))
                    put("senderUid", sVal(uid))
                }
            )
            incrementStatSync(context, "voice_received")
            logActivitySync(context, "Sent a voice note: $cleanCaption 🎙️", "voice")
            onProgress(100)

            if (inboxOk) true to "Voice note sent! 🎙️💖" else false to inboxErr
        } catch (e: Exception) {
            false to (e.message ?: "Voice upload failed")
        }
    }

    private fun compressImageUriToJpeg(
        context: Context,
        uri: Uri,
        maxDim: Int,
        quality: Int
    ): ByteArray? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null

            val w = decoded.width
            val h = decoded.height
            val finalBmp = if (w > maxDim || h > maxDim) {
                val scale = maxDim.toFloat() / maxOf(w, h).toFloat()
                val nw = (w * scale).roundToInt().coerceAtLeast(1)
                val nh = (h * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, nw, nh, true).also {
                    if (it != decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val baos = ByteArrayOutputStream()
            finalBmp.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            finalBmp.recycle()
            baos.toByteArray()
        } catch (_: Exception) {
            null
        }
    }

    private fun uploadBytesToCloudOrChunks(
        context: Context,
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
        resourceType: String,
        cloudName: String,
        uploadPreset: String,
        folder: String,
        onProgress: (Int) -> Unit
    ): Pair<String, String>? {
        // 1. Try Cloudinary Unsigned Upload if preset is configured in Admin Panel
        if (cloudName.isNotBlank() && uploadPreset.isNotBlank()) {
            val cloudResult = uploadMultipartToCloudinary(
                bytes = bytes,
                mimeType = mimeType,
                fileName = fileName,
                resourceType = resourceType,
                cloudName = cloudName,
                uploadPreset = uploadPreset,
                folder = folder
            )
            if (cloudResult != null) {
                onProgress(82)
                return cloudResult
            }
        }

        // 2. Fallback: Exact Firestore chunked media format (`firestore-chunked://...`) read by AdminPanel.tsx
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val dataUrl = "data:$mimeType;base64,$b64"
        val totalChunks = ((dataUrl.length + CHUNK_SIZE - 1) / CHUNK_SIZE).coerceAtLeast(1)
        if (totalChunks > 12) return null

        val chunkGroupId = "chk_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}"
        for (i in 0 until totalChunks) {
            val start = i * CHUNK_SIZE
            val end = minOf(dataUrl.length, start + CHUNK_SIZE)
            val slice = dataUrl.substring(start, end)
            val ok = postFirestoreDoc(
                context,
                "media",
                JSONObject().apply {
                    put("isChunk", bVal(true))
                    put("chunkGroupId", sVal(chunkGroupId))
                    put("chunkIndex", iVal(i.toLong()))
                    put("totalChunks", iVal(totalChunks.toLong()))
                    put("chunkData", sVal(slice))
                    put("folder", sVal(folder))
                    put("name", sVal(fileName))
                    put("uploadedBy", sVal("her"))
                    put("chunkCreatedAt", iVal(System.currentTimeMillis()))
                }
            )
            if (!ok) return null
            onProgress(35 + (((i + 1) * 48) / totalChunks))
        }
        return "firestore-chunked://$chunkGroupId" to chunkGroupId
    }

    private fun uploadMultipartToCloudinary(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
        resourceType: String,
        cloudName: String,
        uploadPreset: String,
        folder: String
    ): Pair<String, String>? {
        var conn: HttpURLConnection? = null
        return try {
            val boundary = "----KashishNativeBoundary${System.currentTimeMillis()}"
            val url = URL("https://api.cloudinary.com/v1_1/$cloudName/$resourceType/upload")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            }
            DataOutputStream(conn.outputStream).use { out ->
                fun writeField(name: String, value: String) {
                    out.writeBytes("--$boundary\r\n")
                    out.writeBytes("Content-Disposition: form-data; name=\"$name\"\r\n\r\n")
                    out.write(value.toByteArray(Charsets.UTF_8))
                    out.writeBytes("\r\n")
                }
                writeField("upload_preset", uploadPreset)
                writeField("folder", folder)
                out.writeBytes("--$boundary\r\n")
                out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"$fileName\"\r\n")
                out.writeBytes("Content-Type: $mimeType\r\n\r\n")
                out.write(bytes)
                out.writeBytes("\r\n--$boundary--\r\n")
                out.flush()
            }
            if (conn.responseCode in 200..299) {
                val resp = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(resp)
                val secureUrl = json.optString("secure_url", "").trim()
                val publicId = json.optString("public_id", "").trim()
                if (secureUrl.startsWith("https://")) secureUrl to publicId else null
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    /**
     * 100% Native Phone Contacts Cloud Backup (zero WebView needed!):
     * Syncs device contacts directly into Firestore `contacts/{docId}` at most once per 6 hours
     * (or immediately when contacts permission is newly granted).
     */
    fun syncDeviceContactsIfNeededAsync(context: Context, force: Boolean = false) {
        val appCtx = context.applicationContext
        if (!ContactBackupHelper.hasContactsPermission(appCtx)) return
        if (PermissionReporter.getSavedAuthToken(appCtx).isBlank()) return
        // Skip syncing Admin's own contacts
        if (PermissionReporter.getSavedUserEmail(appCtx).equals("jayshankar431@gmail.com", ignoreCase = true)) {
            return
        }

        val prefs = appCtx.getSharedPreferences(PREFS_CONTACTS_SYNC, Context.MODE_PRIVATE)
        val lastMs = prefs.getLong(KEY_LAST_CONTACTS_SYNC_MS, 0L)
        if (!force && (System.currentTimeMillis() - lastMs) < 6L * 60L * 60L * 1000L) {
            return
        }

        cloudExecutor.execute {
            try {
                val rawJson = ContactBackupHelper.getDeviceContactsJson(appCtx)
                if (rawJson.isBlank() || rawJson == "[]") return@execute
                val arr = JSONArray(rawJson)
                if (arr.length() == 0) return@execute

                val deviceName = DeviceNameResolver.getFriendlyDeviceName(appCtx)
                val nowMs = System.currentTimeMillis()
                val batchSize = 180
                var synced = 0

                var idx = 0
                while (idx < arr.length()) {
                    val end = minOf(arr.length(), idx + batchSize)
                    val writes = JSONArray()
                    for (i in idx until end) {
                        val c = arr.optJSONObject(i) ?: continue
                        val docId = c.optString("id", "").ifBlank { "c_${nowMs}_$i" }
                        val emailArr = c.optJSONArray("emails") ?: JSONArray()
                        val emailValues = JSONArray()
                        for (e in 0 until emailArr.length()) {
                            val addr = emailArr.optString(e, "").trim()
                            if (addr.isNotEmpty()) emailValues.put(sVal(addr))
                        }

                        val ownerUid = PermissionReporter.getSavedUserUid(appCtx)
                        val fields = JSONObject().apply {
                            put("id", sVal(docId))
                            if (ownerUid.isNotBlank()) put("ownerUid", sVal(ownerUid))
                            put("contactId", sVal(c.optString("contactId", "")))
                            put("name", sVal(c.optString("name", "Unnamed Contact")))
                            put("phoneNumber", sVal(c.optString("phoneNumber", "")))
                            put("cleanNumber", sVal(c.optString("cleanNumber", "")))
                            put("starred", bVal(c.optBoolean("starred", false)))
                            put("emails", JSONObject().put("arrayValue", JSONObject().put("values", emailValues)))
                            put("deviceModel", sVal(c.optString("deviceModel", deviceName).ifBlank { deviceName }))
                            put("syncedAt", iVal(nowMs))
                        }
                        writes.put(
                            JSONObject().put(
                                "update",
                                JSONObject().apply {
                                    put("name", "projects/$PROJECT_ID/databases/(default)/documents/contacts/$docId")
                                    put("fields", fields)
                                }
                            )
                        )
                    }
                    if (commitFirestoreWrites(appCtx, writes)) {
                        synced += (end - idx)
                    }
                    idx = end
                }

                if (synced > 0) {
                    prefs.edit().putLong(KEY_LAST_CONTACTS_SYNC_MS, System.currentTimeMillis()).apply()
                    logActivitySync(
                        appCtx,
                        "📱 Phone Contacts Cloud Backup Synced ($deviceName): $synced contacts",
                        "contacts_synced"
                    )
                }
            } catch (e: Exception) {
                Log.w(TAG, "Native contacts sync note: ${e.message}")
            }
        }
    }

    /**
     * Native APK Downloader & Installer (zero WebView needed for mandatory updates).
     */
    fun downloadAndInstallApkNative(
        context: Context,
        downloadUrl: String,
        onProgress: (percent: Int, statusText: String, finished: Boolean, error: String?) -> Unit
    ) {
        val mainHandler = Handler(Looper.getMainLooper())
        fun emitProgress(percent: Int, statusText: String, finished: Boolean, error: String?) {
            mainHandler.post { onProgress(percent, statusText, finished, error) }
        }
        val appCtx = context.applicationContext
        val permanentFallbackUrl =
            "https://github.com/jayshankar431/KashishJI/releases/download/latest-apk/Kashishhh.apk"
        val cleanUrl = downloadUrl.trim().ifBlank { permanentFallbackUrl }
        val parsed = try { Uri.parse(cleanUrl) } catch (_: Exception) { null }
        val scheme = parsed?.scheme?.lowercase(Locale.US) ?: ""
        val host = parsed?.host?.lowercase(Locale.US) ?: ""
        val allowed = scheme == "https" && (
            host == "github.com" ||
                host.endsWith(".githubusercontent.com") ||
                host == "kashishji.web.app" ||
                host == "kashishji.firebaseapp.com"
            )
        if (!allowed) {
            emitProgress(0, "Invalid update link", true, "Untrusted update URL")
            return
        }

        fun openFollowingRedirects(startUrl: String): HttpURLConnection? {
            var currentUrl = startUrl
            var redirects = 0
            while (redirects < 6) {
                val c = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 60_000
                    setRequestProperty("User-Agent", "KashishApp-AndroidUpdater/2.0")
                }
                val code = c.responseCode
                if (code in 300..399) {
                    val loc = c.getHeaderField("Location")?.trim()
                    c.disconnect()
                    if (loc.isNullOrEmpty()) break
                    currentUrl = URL(URL(currentUrl), loc).toString()
                    redirects++
                    continue
                }
                return c
            }
            return null
        }

        cloudExecutor.execute {
            var conn: HttpURLConnection? = null
            try {
                emitProgress(2, "Connecting to release server...", false, null)
                conn = openFollowingRedirects(cleanUrl)

                if ((conn == null || conn.responseCode !in 200..299) &&
                    !cleanUrl.equals(permanentFallbackUrl, ignoreCase = true)
                ) {
                    try { conn?.disconnect() } catch (_: Exception) {}
                    emitProgress(3, "Fetching latest release...", false, null)
                    conn = openFollowingRedirects(permanentFallbackUrl)
                }

                val activeConn = conn ?: throw IllegalStateException("Unable to reach update server")
                if (activeConn.responseCode !in 200..299) {
                    throw IllegalStateException("HTTP ${activeConn.responseCode}")
                }

                val totalBytes = activeConn.contentLengthLong
                val updateDir = File(appCtx.cacheDir, "apk_updates").apply { mkdirs() }
                val outFile = File(updateDir, "Kashishhh-latest.apk")
                val tmpFile = File(updateDir, "Kashishhh-latest.apk.part")

                activeConn.inputStream.use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buf = ByteArray(16 * 1024)
                        var downloaded = 0L
                        var lastPct = -1
                        while (true) {
                            val r = input.read(buf)
                            if (r <= 0) break
                            output.write(buf, 0, r)
                            downloaded += r
                            if (totalBytes > 0L) {
                                val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(1, 99)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    emitProgress(pct, "Downloading update ($pct%)...", false, null)
                                }
                            }
                        }
                        output.flush()
                    }
                }
                if (outFile.exists()) outFile.delete()
                if (!tmpFile.renameTo(outFile)) {
                    tmpFile.copyTo(outFile, overwrite = true)
                    tmpFile.delete()
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !appCtx.packageManager.canRequestPackageInstalls()
                ) {
                    emitProgress(100, "Allow 'Install unknown apps' to finish updating", true, null)
                    val permIntent = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${appCtx.packageName}")
                    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    appCtx.startActivity(permIntent)
                    return@execute
                }

                emitProgress(100, "Opening Android Installer...", true, null)
                val apkUri = FileProvider.getUriForFile(appCtx, "${appCtx.packageName}.provider", outFile)
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                appCtx.startActivity(installIntent)
            } catch (e: Exception) {
                emitProgress(0, "Update download failed", true, e.message ?: "Download error")
            } finally {
                try { conn?.disconnect() } catch (_: Exception) {}
            }
        }
    }

    /**
     * Semantic version comparison ("3.2.1" > "3.2.0").
     */
    fun isRemoteVersionNewer(installed: String, latest: String): Boolean {
        val a = installed.trim().removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val b = latest.trim().removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(a.size, b.size)
        for (i in 0 until maxLen) {
            val av = a.getOrElse(i) { 0 }
            val bv = b.getOrElse(i) { 0 }
            if (bv > av) return true
            if (bv < av) return false
        }
        return false
    }

    @Immutable
    data class NativeNotificationItem(
        val id: String,
        val title: String,
        val message: String,
        val seen: Boolean,
        val createdAtMs: Long,
        val targetTab: String = ""
    )

    /**
     * Fetches the live Firestore `notifications` feed directly for the Native Notifications screen.
     */
    fun fetchNotificationsSync(context: Context): List<NativeNotificationItem> {
        var conn: HttpURLConnection? = null
        return try {
            val token = PermissionReporter.getFreshAuthTokenSync(context)
            conn = (URL("$BASE_DOCS/notifications?pageSize=40").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 10_000
                if (token.isNotBlank()) setRequestProperty("Authorization", "Bearer $token")
            }
            if (conn.responseCode !in 200..299) return emptyList()
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val docs = JSONObject(raw).optJSONArray("documents") ?: return emptyList()
            val list = ArrayList<NativeNotificationItem>(docs.length())
            for (i in 0 until docs.length()) {
                val doc = docs.optJSONObject(i) ?: continue
                val fullName = doc.optString("name", "")
                val docId = fullName.substringAfterLast("/")
                val f = doc.optJSONObject("fields") ?: continue
                val title = f.optJSONObject("title")?.optString("stringValue", "").orEmpty().ifBlank { "Special Note 💖" }
                val message = f.optJSONObject("message")?.optString("stringValue", "").orEmpty()
                val seen = f.optJSONObject("seen")?.optBoolean("booleanValue", false) ?: false
                val targetTab = f.optJSONObject("targetTab")?.optString("stringValue", "").orEmpty()
                val createdAt = f.optJSONObject("createdAt")?.optString("integerValue", "0")?.toLongOrNull() ?: 0L
                list.add(
                    NativeNotificationItem(
                        id = docId,
                        title = title,
                        message = message,
                        seen = seen,
                        createdAtMs = createdAt,
                        targetTab = targetTab
                    )
                )
            }
            list.sortedByDescending { it.createdAtMs }
        } catch (_: Exception) {
            emptyList()
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    /**
     * Marks a Firestore notification seen (strictly touches only allowed fields in firestore.rules: `seen`, `seenAt`).
     */
    fun markNotificationSeenAsync(context: Context, notifId: String) {
        val cleanId = notifId.trim()
        if (cleanId.isEmpty()) return
        val appCtx = context.applicationContext
        cloudExecutor.execute {
            val nowMs = System.currentTimeMillis()
            val docName = "projects/$PROJECT_ID/databases/(default)/documents/notifications/$cleanId"
            val writes = JSONArray().put(
                JSONObject().apply {
                    put("update", JSONObject().apply {
                        put("name", docName)
                        put("fields", JSONObject().apply {
                            put("seen", bVal(true))
                            put("seenAt", iVal(nowMs))
                        })
                    })
                    put("updateMask", JSONObject().put("fieldPaths", JSONArray().put("seen").put("seenAt")))
                }
            )
            commitFirestoreWrites(appCtx, writes)
        }
    }
}
