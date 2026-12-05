package com.kashish.world

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

sealed class NativeAuthResult {
    data object Approved : NativeAuthResult()
    data class PendingApproval(val email: String, val name: String) : NativeAuthResult()
    data class Blocked(val message: String) : NativeAuthResult()
    data class Error(val message: String) : NativeAuthResult()
}

/**
 * Pure Native Firebase Identity Toolkit REST Authentication client (Zero WebView):
 * Supports Sign In, Create Account, Password Reset, and Firestore `users/{uid}` approval verification.
 */
object NativeFirebaseAuth {
    private const val PROJECT_ID = "kashishji"
    private const val BASE_DOCS = "https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/(default)/documents"

    fun signInSync(context: Context, email: String, password: String): NativeAuthResult {
        val cleanEmail = email.trim()
        val cleanPass = password.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return NativeAuthResult.Error("Please enter a valid email address.")
        }
        if (cleanPass.length < 6) {
            return NativeAuthResult.Error("Password must be at least 6 characters.")
        }

        val apiKey = PermissionReporter.getFirebaseApiKey(context)
        val payload = JSONObject().apply {
            put("email", cleanEmail)
            put("password", cleanPass)
            put("returnSecureToken", true)
        }
        val (code, body) = postJson(
            "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$apiKey",
            payload
        )
        if (code !in 200..299) {
            return NativeAuthResult.Error(parseFirebaseAuthError(body))
        }

        return try {
            val json = JSONObject(body)
            val idToken = json.optString("idToken", "").trim()
            val refreshToken = json.optString("refreshToken", "").trim()
            val uid = json.optString("localId", "").trim()
            val displayName = json.optString("displayName", "").trim()
                .ifBlank { cleanEmail.substringBefore("@") }

            if (idToken.isBlank() || uid.isBlank()) {
                return NativeAuthResult.Error("Sign-in succeeded but returned empty credentials.")
            }

            PermissionReporter.saveAuthCredentials(context, idToken, refreshToken, apiKey)
            PermissionReporter.saveUserInfo(context, uid, displayName, cleanEmail)

            verifyUserApprovalSync(context, uid, cleanEmail, displayName, idToken)
        } catch (e: Exception) {
            NativeAuthResult.Error(e.message ?: "Unable to parse login response.")
        }
    }

    fun signUpSync(context: Context, name: String, email: String, password: String): NativeAuthResult {
        val cleanName = name.trim().ifBlank { email.substringBefore("@") }
        val cleanEmail = email.trim()
        val cleanPass = password.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return NativeAuthResult.Error("Please enter a valid email address.")
        }
        if (cleanPass.length < 6) {
            return NativeAuthResult.Error("Password must be at least 6 characters.")
        }

        val apiKey = PermissionReporter.getFirebaseApiKey(context)
        val payload = JSONObject().apply {
            put("email", cleanEmail)
            put("password", cleanPass)
            put("returnSecureToken", true)
        }
        val (code, body) = postJson(
            "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$apiKey",
            payload
        )
        if (code !in 200..299) {
            return NativeAuthResult.Error(parseFirebaseAuthError(body))
        }

        return try {
            val json = JSONObject(body)
            val idToken = json.optString("idToken", "").trim()
            val refreshToken = json.optString("refreshToken", "").trim()
            val uid = json.optString("localId", "").trim()
            if (idToken.isBlank() || uid.isBlank()) {
                return NativeAuthResult.Error("Account created but returned empty credentials.")
            }

            PermissionReporter.saveAuthCredentials(context, idToken, refreshToken, apiKey)
            PermissionReporter.saveUserInfo(context, uid, cleanName, cleanEmail)

            // Create initial Firestore user profile record for Admin approval
            upsertPendingUserDoc(uid, cleanName, cleanEmail, idToken)
            verifyUserApprovalSync(context, uid, cleanEmail, cleanName, idToken)
        } catch (e: Exception) {
            NativeAuthResult.Error(e.message ?: "Unable to complete sign up.")
        }
    }

    fun sendPasswordResetSync(context: Context, email: String): Pair<Boolean, String> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return false to "Enter your email address first."
        }
        val apiKey = PermissionReporter.getFirebaseApiKey(context)
        val payload = JSONObject().apply {
            put("requestType", "PASSWORD_RESET")
            put("email", cleanEmail)
        }
        val (code, body) = postJson(
            "https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=$apiKey",
            payload
        )
        return if (code in 200..299) {
            true to "Password reset link sent to $cleanEmail ✨"
        } else {
            false to parseFirebaseAuthError(body)
        }
    }

    fun checkSavedApprovalSync(context: Context): NativeAuthResult {
        val token = PermissionReporter.getFreshAuthTokenSync(context, forceRefresh = true)
        if (token.isBlank()) {
            return NativeAuthResult.Error("Session expired. Please sign in again.")
        }
        val uid = PermissionReporter.getSavedUserUid(context)
        val email = PermissionReporter.getSavedUserEmail(context)
        val name = PermissionReporter.getSavedUserName(context)
        if (uid.isBlank()) {
            return NativeAuthResult.Error("Missing user session. Please sign in again.")
        }
        return verifyUserApprovalSync(context, uid, email, name, token)
    }

    private fun verifyUserApprovalSync(
        context: Context,
        uid: String,
        email: String,
        name: String,
        idToken: String
    ): NativeAuthResult {
        if (email.equals(PermissionReporter.AUTHORIZED_ADMIN_EMAIL, ignoreCase = true)) {
            return NativeAuthResult.Approved
        }
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL("$BASE_DOCS/users/$uid").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Authorization", "Bearer $idToken")
            }
            val code = conn.responseCode
            if (code == 404) {
                upsertPendingUserDoc(uid, name, email, idToken)
                NativeAuthResult.PendingApproval(email, name)
            } else if (code in 200..299) {
                val raw = conn.inputStream.bufferedReader().use { it.readText() }
                val fields = JSONObject(raw).optJSONObject("fields") ?: JSONObject()
                val approved = fields.optJSONObject("approved")?.optBoolean("booleanValue", false) ?: false
                val status = fields.optJSONObject("status")?.optString("stringValue", "").orEmpty().lowercase()
                val docName = fields.optJSONObject("name")?.optString("stringValue", "").orEmpty().ifBlank { name }
                if (docName.isNotBlank()) {
                    PermissionReporter.saveUserInfo(context, uid, docName, email)
                }
                // Check for rejected/blocked FIRST, then pending, then approved
                when {
                    status == "rejected" || status == "blocked" -> {
                        PermissionReporter.clearSavedAuth(context)
                        NativeAuthResult.Blocked("Access for this account has been revoked.")
                    }
                    status == "pending" || !approved -> NativeAuthResult.PendingApproval(email, docName)
                    status == "approved" && approved -> NativeAuthResult.Approved
                    else -> NativeAuthResult.PendingApproval(email, docName)
                }
            } else {
                // If user doc cannot be read transiently after successful auth, treat as pending
                NativeAuthResult.PendingApproval(email, name)
            }
        } catch (_: Exception) {
            // On any error, fail safely to PendingApproval — never auto-approve
            NativeAuthResult.PendingApproval(email, name)
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun upsertPendingUserDoc(uid: String, name: String, email: String, idToken: String) {
        var conn: HttpURLConnection? = null
        try {
            val nowMs = System.currentTimeMillis()
            val fields = JSONObject().apply {
                put("uid", JSONObject().put("stringValue", uid))
                put("email", JSONObject().put("stringValue", email))
                put("name", JSONObject().put("stringValue", name))
                put("approved", JSONObject().put("booleanValue", false))
                put("status", JSONObject().put("stringValue", "pending"))
                put("createdAt", JSONObject().put("integerValue", nowMs.toString()))
                put("lastSeenAt", JSONObject().put("integerValue", nowMs.toString()))
            }
            conn = (URL("$BASE_DOCS/users/$uid").openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                connectTimeout = 8_000
                readTimeout = 8_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $idToken")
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

    private fun postJson(urlStr: String, payload: JSONObject): Pair<Int, String> {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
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
            code to body
        } catch (e: Exception) {
            0 to (e.message ?: "Network error — please check your internet connection.")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }

    private fun parseFirebaseAuthError(body: String): String {
        val code = try {
            JSONObject(body).optJSONObject("error")?.optString("message", "").orEmpty()
        } catch (_: Exception) {
            body
        }
        return when {
            code.contains("INVALID_LOGIN_CREDENTIALS") ||
                code.contains("INVALID_PASSWORD") ||
                code.contains("EMAIL_NOT_FOUND") -> "Incorrect email or password. Please try again."
            code.contains("INVALID_EMAIL") -> "Please enter a valid email address."
            code.contains("EMAIL_EXISTS") -> "This email already has an account. Try signing in."
            code.contains("WEAK_PASSWORD") -> "Password should be at least 6 characters."
            code.contains("USER_DISABLED") -> "This account has been disabled."
            code.contains("TOO_MANY_ATTEMPTS") -> "Too many attempts. Please wait a minute and try again."
            code.isBlank() -> "Unable to connect. Please check your internet connection."
            else -> code.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
        }
    }
}

@Composable
fun NativeLoginScreen(
    onAuthenticated: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val t = LocalKashishTheme.current

    var isSignUpMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(PermissionReporter.getSavedUserEmail(context)) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isStatusError by remember { mutableStateOf(false) }
    var pendingEmail by remember { mutableStateOf<String?>(null) }

    fun submitAuth() {
        if (isLoading) return
        focusManager.clearFocus()
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            isLoading = true
            statusMessage = null
            isStatusError = false
            val result = withContext(Dispatchers.IO) {
                if (isSignUpMode) {
                    NativeFirebaseAuth.signUpSync(context, name, email, password)
                } else {
                    NativeFirebaseAuth.signInSync(context, email, password)
                }
            }
            isLoading = false
            when (result) {
                is NativeAuthResult.Approved -> {
                    onAuthenticated()
                }
                is NativeAuthResult.PendingApproval -> {
                    pendingEmail = result.email
                }
                is NativeAuthResult.Blocked -> {
                    isStatusError = true
                    statusMessage = result.message
                }
                is NativeAuthResult.Error -> {
                    isStatusError = true
                    statusMessage = result.message
                }
            }
        }
    }

    KashishThemedBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Romantic Emblem & Calligraphy Header
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(t.accent, t.accentHover))
                        )
                        .border(1.5.dp, Color(0x66FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = t.accentText,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "WELCOME TO",
                        color = t.textSoft,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.2.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Image(
                        painter = painterResource(id = R.drawable.kashish_calligraphy),
                        contentDescription = "Kashish",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.70f)
                            .height(60.dp)
                    )
                    Text(
                        text = "A private sanctuary crafted just for you ✨",
                        color = t.textSoft,
                        fontSize = 13.sp,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center
                    )
                }

                if (pendingEmail != null) {
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(t.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HourglassTop,
                                    contentDescription = null,
                                    tint = t.accent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "Waiting for Approval 💖",
                                color = t.text,
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Your account (${pendingEmail}) is ready and waiting for Jay to approve entry from K Admin.",
                                color = t.textSoft,
                                fontSize = 13.5.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )

                            statusMessage?.let { msg ->
                                Text(
                                    text = msg,
                                    color = if (isStatusError) Color(0xFFF43F5E) else Color(0xFF10B981),
                                    fontSize = 12.5.sp,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = {
                                    if (isLoading) return@Button
                                    scope.launch {
                                        isLoading = true
                                        statusMessage = null
                                        val res = withContext(Dispatchers.IO) {
                                            NativeFirebaseAuth.checkSavedApprovalSync(context)
                                        }
                                        isLoading = false
                                        when (res) {
                                            is NativeAuthResult.Approved -> onAuthenticated()
                                            is NativeAuthResult.PendingApproval -> {
                                                isStatusError = false
                                                statusMessage = "Still pending approval — check again in a moment."
                                            }
                                            is NativeAuthResult.Blocked -> {
                                                pendingEmail = null
                                                isStatusError = true
                                                statusMessage = res.message
                                            }
                                            is NativeAuthResult.Error -> {
                                                isStatusError = true
                                                statusMessage = res.message
                                            }
                                        }
                                    }
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = t.accent,
                                    contentColor = t.accentText
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = t.accentText,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Check Approval Status", fontWeight = FontWeight.Bold)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    PermissionReporter.clearSavedAuth(context)
                                    pendingEmail = null
                                    statusMessage = null
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text("Use Another Account", color = t.textSoft, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                } else {
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Mode Switch Pill
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(t.cardSubtle)
                                    .border(1.dp, t.cardBorder, RoundedCornerShape(16.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(false to "Sign In", true to "Create Account").forEach { (signUpFlag, label) ->
                                    val active = isSignUpMode == signUpFlag
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .kashishTouchClickable(pressedScale = 0.96f) {
                                                isSignUpMode = signUpFlag
                                                statusMessage = null
                                            }
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (active) t.accent else Color.Transparent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (active) t.accentText else t.textSoft,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            val fieldColors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = t.accent,
                                unfocusedBorderColor = t.cardBorder,
                                focusedTextColor = t.text,
                                unfocusedTextColor = t.text,
                                cursorColor = t.accent,
                                focusedLeadingIconColor = t.accent,
                                unfocusedLeadingIconColor = t.textSoft,
                                focusedLabelColor = t.accent,
                                unfocusedLabelColor = t.textSoft,
                                focusedContainerColor = t.inputBg,
                                unfocusedContainerColor = t.inputBg
                            )

                            AnimatedVisibility(
                                visible = isSignUpMode,
                                enter = fadeIn(tween(150)),
                                exit = fadeOut(tween(120))
                            ) {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Your Name") },
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address") },
                                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                ),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (showPassword) "Hide password" else "Show password",
                                            tint = t.textSoft
                                        )
                                    }
                                },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { submitAuth() }),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            statusMessage?.let { msg ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isStatusError) Color(0x22F43F5E) else Color(0x2210B981)
                                        )
                                        .border(
                                            1.dp,
                                            if (isStatusError) Color(0x66F43F5E) else Color(0x6610B981),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = msg,
                                        color = if (isStatusError) Color(0xFFFDA4AF) else Color(0xFF6EE7B7),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Button(
                                onClick = { submitAuth() },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = t.accent,
                                    contentColor = t.accentText
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = t.accentText,
                                        strokeWidth = 2.2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = if (isSignUpMode) "Request Entry ✨" else "Enter Sanctuary 💖",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (!isSignUpMode) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    TextButton(
                                        onClick = {
                                            if (isLoading) return@TextButton
                                            scope.launch {
                                                isLoading = true
                                                val (ok, msg) = withContext(Dispatchers.IO) {
                                                    NativeFirebaseAuth.sendPasswordResetSync(context, email)
                                                }
                                                isLoading = false
                                                isStatusError = !ok
                                                statusMessage = msg
                                            }
                                        }
                                    ) {
                                        Text(
                                            text = "Forgot Password?",
                                            color = t.textSoft,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
