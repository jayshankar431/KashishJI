package com.kashish.world

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.random.Random

@Immutable
data class NativeNeetSubjectSpec(
    val id: String,
    val title: String,
    val totalQuestions: Int,
    val maxMarks: Int,
    val subtitle: String,
    val icon: ImageVector,
    val gradient: List<Color>,
    val batchSubjects: List<String>
)

@Immutable
data class NativeNeetQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val subjectTag: String
)

@Immutable
data class NativeNeetScoreSnapshot(
    val subjectId: String,
    val attempted: Int,
    val skipped: Int,
    val correct: Int,
    val wrong: Int,
    val score: Int,
    val maxMarks: Int,
    val totalQuestions: Int,
    val completedAt: Long
)

data class NativeNeetAttemptState(
    val subjectId: String,
    val currentIndex: Int,
    val answers: Map<Int, Int>
)

private class GeminiApiBatchException(
    message: String,
    val isInvalidKey: Boolean = false
) : Exception(message)

private const val NEET_BATCH_SIZE = 15
private const val PREFS_NAME = "kashish_neet_exam_secure_prefs"
private const val KEY_API_CIPHER = "gemini_api_key_cipher_v1"
private const val KEY_API_PLAIN_FALLBACK = "gemini_api_key_plain_v1"
private const val KEYSTORE_ALIAS = "KashishNeetGeminiKeyAliasV1"
private const val PREFIX_CACHE = "neet_qcache_v1_"
private const val PREFIX_ATTEMPT = "neet_attempt_v1_"
private const val PREFIX_SCORE = "neet_score_v1_"

val NATIVE_NEET_SUBJECTS: List<NativeNeetSubjectSpec> = listOf(
    NativeNeetSubjectSpec(
        id = "physics",
        title = "Physics",
        totalQuestions = 45,
        maxMarks = 180,
        subtitle = "Class 11 & 12 NCERT Mechanics, Electrodynamics, Optics & Modern Physics",
        icon = Icons.Rounded.AutoAwesome,
        gradient = listOf(Color(0xFF3B82F6), Color(0xFF2563EB)),
        batchSubjects = listOf("Physics", "Physics", "Physics")
    ),
    NativeNeetSubjectSpec(
        id = "chemistry",
        title = "Chemistry",
        totalQuestions = 45,
        maxMarks = 180,
        subtitle = "Physical, Organic & Inorganic Chemistry strictly from rationalised NCERT",
        icon = Icons.Rounded.Science,
        gradient = listOf(Color(0xFFF59E0B), Color(0xFFD97706)),
        batchSubjects = listOf(
            "Physical Chemistry (NCERT Class 11 & 12)",
            "Organic Chemistry (NCERT Class 11 & 12)",
            "Inorganic Chemistry (NCERT Class 11 & 12)"
        )
    ),
    NativeNeetSubjectSpec(
        id = "botany",
        title = "Botany",
        totalQuestions = 45,
        maxMarks = 180,
        subtitle = "Plant Diversity, Cell Biology, Plant Physiology, Genetics & Ecology",
        icon = Icons.Rounded.Eco,
        gradient = listOf(Color(0xFF10B981), Color(0xFF059669)),
        batchSubjects = listOf("Botany", "Botany", "Botany")
    ),
    NativeNeetSubjectSpec(
        id = "zoology",
        title = "Zoology",
        totalQuestions = 45,
        maxMarks = 180,
        subtitle = "Animal Kingdom, Human Physiology, Reproduction, Evolution & Biotechnology",
        icon = Icons.Rounded.Favorite,
        gradient = listOf(Color(0xFFEC4899), Color(0xFFE11D48)),
        batchSubjects = listOf("Zoology", "Zoology", "Zoology")
    ),
    NativeNeetSubjectSpec(
        id = "complete_biology",
        title = "Complete Biology",
        totalQuestions = 90,
        maxMarks = 360,
        subtitle = "Full 90-question NEET Biology paper combining Botany (45) & Zoology (45)",
        icon = Icons.Rounded.Biotech,
        gradient = listOf(Color(0xFF8B5CF6), Color(0xFF6366F1)),
        batchSubjects = listOf("Botany", "Botany", "Botany", "Zoology", "Zoology", "Zoology")
    ),
    NativeNeetSubjectSpec(
        id = "full_mock",
        title = "Full NEET Mock Test",
        totalQuestions = 180,
        maxMarks = 720,
        subtitle = "Complete NTA pattern: Physics (45), Chemistry (45), Botany (45) & Zoology (45)",
        icon = Icons.Rounded.School,
        gradient = listOf(Color(0xFFF43F5E), Color(0xFFD946EF)),
        batchSubjects = listOf(
            "Physics", "Physics", "Physics",
            "Chemistry", "Chemistry", "Chemistry",
            "Botany", "Botany", "Botany",
            "Zoology", "Zoology", "Zoology"
        )
    )
)

/**
 * Local storage manager for Android:
 * - Encrypts the user's Gemini API key with Android Keystore AES/GCM/NoPadding in SharedPreferences
 *   (with transparent fallback to SharedPreferences if Keystore fails on older devices).
 * - Caches per-subject NEET question banks, active quiz attempts, and latest score snapshots.
 */
object NativeNeetExamStore {

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun getOrCreateAesKey(): SecretKey? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return null
        return try {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val existing = ks.getEntry(KEYSTORE_ALIAS, null) as? KeyStore.SecretKeyEntry
            if (existing != null) return existing.secretKey

            val keyGen = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            )
            val spec = KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            keyGen.init(spec)
            keyGen.generateKey()
        } catch (_: Exception) {
            null
        }
    }

    fun getApiKey(context: Context): String {
        val sp = prefs(context)
        val cipherPayload = sp.getString(KEY_API_CIPHER, null)
        if (!cipherPayload.isNullOrBlank() && cipherPayload.contains(":")) {
            try {
                val secretKey = getOrCreateAesKey()
                if (secretKey != null) {
                    val parts = cipherPayload.split(":", limit = 2)
                    val iv = Base64.decode(parts[0], Base64.NO_WRAP)
                    val enc = Base64.decode(parts[1], Base64.NO_WRAP)
                    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                    cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
                    val plain = String(cipher.doFinal(enc), Charsets.UTF_8).trim()
                    if (plain.isNotEmpty()) return plain
                }
            } catch (_: Exception) {}
        }
        return sp.getString(KEY_API_PLAIN_FALLBACK, "")?.trim().orEmpty()
    }

    fun saveApiKey(context: Context, rawKey: String) {
        val trimmed = rawKey.trim()
        val editor = prefs(context).edit()
        if (trimmed.isEmpty()) {
            editor.remove(KEY_API_CIPHER).remove(KEY_API_PLAIN_FALLBACK).apply()
            return
        }
        var storedEncrypted = false
        try {
            val secretKey = getOrCreateAesKey()
            if (secretKey != null) {
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.ENCRYPT_MODE, secretKey)
                val ivB64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
                val encB64 = Base64.encodeToString(
                    cipher.doFinal(trimmed.toByteArray(Charsets.UTF_8)),
                    Base64.NO_WRAP
                )
                editor.putString(KEY_API_CIPHER, "$ivB64:$encB64")
                editor.remove(KEY_API_PLAIN_FALLBACK)
                storedEncrypted = true
            }
        } catch (_: Exception) {}

        if (!storedEncrypted) {
            editor.putString(KEY_API_PLAIN_FALLBACK, trimmed)
        }
        editor.apply()
    }

    fun loadCachedQuestions(context: Context, subjectId: String): List<NativeNeetQuestion> {
        val raw = prefs(context).getString("$PREFIX_CACHE$subjectId", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<NativeNeetQuestion>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val qText = obj.optString("question", "").trim()
                val optsArr = obj.optJSONArray("options") ?: continue
                if (qText.isEmpty() || optsArr.length() < 4) continue
                val opts = listOf(
                    optsArr.optString(0, ""),
                    optsArr.optString(1, ""),
                    optsArr.optString(2, ""),
                    optsArr.optString(3, "")
                )
                list.add(
                    NativeNeetQuestion(
                        id = obj.optInt("id", i + 1),
                        question = qText,
                        options = opts,
                        correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                        explanation = obj.optString(
                            "explanation",
                            "Based on NCERT Class 11 & 12 rationalised syllabus."
                        ),
                        subjectTag = obj.optString("subjectTag", "")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCachedQuestions(
        context: Context,
        subjectId: String,
        questions: List<NativeNeetQuestion>
    ) {
        try {
            val arr = JSONArray()
            for (q in questions) {
                val obj = JSONObject()
                obj.put("id", q.id)
                obj.put("question", q.question)
                val optsArr = JSONArray()
                q.options.forEach { optsArr.put(it) }
                obj.put("options", optsArr)
                obj.put("correctIndex", q.correctIndex)
                obj.put("explanation", q.explanation)
                obj.put("subjectTag", q.subjectTag)
                arr.put(obj)
            }
            prefs(context).edit().putString("$PREFIX_CACHE$subjectId", arr.toString()).apply()
        } catch (_: Exception) {}
    }

    fun clearCache(context: Context, subjectId: String? = null) {
        val editor = prefs(context).edit()
        if (subjectId != null) {
            editor.remove("$PREFIX_CACHE$subjectId")
            editor.remove("$PREFIX_ATTEMPT$subjectId")
        } else {
            NATIVE_NEET_SUBJECTS.forEach { s ->
                editor.remove("$PREFIX_CACHE${s.id}")
                editor.remove("$PREFIX_ATTEMPT${s.id}")
            }
        }
        editor.apply()
    }

    fun loadAttempt(context: Context, subjectId: String): NativeNeetAttemptState? {
        val raw = prefs(context).getString("$PREFIX_ATTEMPT$subjectId", null) ?: return null
        return try {
            val obj = JSONObject(raw)
            val curIdx = obj.optInt("currentIndex", 0).coerceAtLeast(0)
            val ansObj = obj.optJSONObject("answers") ?: JSONObject()
            val map = HashMap<Int, Int>()
            val keys = ansObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val qId = k.toIntOrNull() ?: continue
                map[qId] = ansObj.optInt(k, 0).coerceIn(0, 3)
            }
            NativeNeetAttemptState(subjectId = subjectId, currentIndex = curIdx, answers = map)
        } catch (_: Exception) {
            null
        }
    }

    fun saveAttempt(
        context: Context,
        subjectId: String,
        currentIndex: Int,
        answers: Map<Int, Int>
    ) {
        try {
            val obj = JSONObject()
            obj.put("currentIndex", currentIndex)
            val ansObj = JSONObject()
            answers.forEach { (qId, choice) ->
                ansObj.put(qId.toString(), choice)
            }
            obj.put("answers", ansObj)
            prefs(context).edit().putString("$PREFIX_ATTEMPT$subjectId", obj.toString()).apply()
        } catch (_: Exception) {}
    }

    fun clearAttempt(context: Context, subjectId: String) {
        prefs(context).edit().remove("$PREFIX_ATTEMPT$subjectId").apply()
    }

    fun loadLatestScore(context: Context, subjectId: String): NativeNeetScoreSnapshot? {
        val raw = prefs(context).getString("$PREFIX_SCORE$subjectId", null) ?: return null
        return try {
            val obj = JSONObject(raw)
            NativeNeetScoreSnapshot(
                subjectId = subjectId,
                attempted = obj.optInt("attempted", 0),
                skipped = obj.optInt("skipped", 0),
                correct = obj.optInt("correct", 0),
                wrong = obj.optInt("wrong", 0),
                score = obj.optInt("score", 0),
                maxMarks = obj.optInt("maxMarks", 180),
                totalQuestions = obj.optInt("totalQuestions", 45),
                completedAt = obj.optLong("completedAt", 0L)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun saveLatestScore(context: Context, snapshot: NativeNeetScoreSnapshot) {
        try {
            val obj = JSONObject()
            obj.put("attempted", snapshot.attempted)
            obj.put("skipped", snapshot.skipped)
            obj.put("correct", snapshot.correct)
            obj.put("wrong", snapshot.wrong)
            obj.put("score", snapshot.score)
            obj.put("maxMarks", snapshot.maxMarks)
            obj.put("totalQuestions", snapshot.totalQuestions)
            obj.put("completedAt", snapshot.completedAt)
            prefs(context).edit().putString("$PREFIX_SCORE${snapshot.subjectId}", obj.toString()).apply()
        } catch (_: Exception) {}
    }
}

private fun sanitizeGeminiApiKey(rawKey: String): String {
    return rawKey
        .replace(Regex("[\\r\\n\\t]+"), "")
        .trim()
        .replace(Regex("^['\"`]+|['\"`]+$"), "")
        .replace(Regex("^Bearer\\s+", RegexOption.IGNORE_CASE), "")
        .trim()
}

private fun buildNeetSystemPrompt(subjectLabel: String): String {
    return "You are an official NTA NEET UG paper setter. Generate strictly NEET-UG level MCQs for $subjectLabel strictly from NCERT Class 11 & 12 rationalised syllabus. Zero out-of-syllabus or non-NEET questions. Use plain Unicode symbols (like Δ, θ, λ, α, β, γ, μ, Ω, π, →, ×, ÷, ², ³, ⁻¹) instead of LaTeX backslash commands. Return ONLY a valid JSON array: [{\"id\": 1, \"question\": \"\", \"options\": [\"\", \"\", \"\", \"\"], \"correctIndex\": 0, \"explanation\": \"\"}]"
}

private fun sanitizeRawGeminiJsonText(rawText: String): String {
    var cleaned = rawText.trim()
    if (cleaned.startsWith("```")) {
        cleaned = cleaned
            .replace(Regex("^```(?:json)?", RegexOption.IGNORE_CASE), "")
            .replace(Regex("```$"), "")
            .trim()
    }

    val firstBracket = cleaned.indexOf('[')
    val lastBracket = cleaned.lastIndexOf(']')
    if (firstBracket != -1 && lastBracket > firstBracket) {
        cleaned = cleaned.substring(firstBracket, lastBracket + 1)
    } else if (firstBracket != -1) {
        val sub = cleaned.substring(firstBracket)
        val lastBrace = sub.lastIndexOf('}')
        if (lastBrace != -1) {
            cleaned = sub.substring(0, lastBrace + 1) + "]"
        }
    }

    // Replace common LaTeX commands before JSON parsing so \f, \t, \b, \r or invalid escapes never corrupt JSONArray
    cleaned = cleaned
        .replace("\\\\", "\\")
        .replace(Regex("\\\\frac\\s*\\{([^{}]+)\\}\\s*\\{([^{}]+)\\}"), "($1)/($2)")
        .replace(Regex("\\\\sqrt\\s*\\{([^{}]+)\\}"), "√($1)")
        .replace(Regex("\\\\text\\s*\\{([^{}]+)\\}"), "$1")
        .replace(Regex("\\\\mathrm\\s*\\{([^{}]+)\\}"), "$1")
        .replace(Regex("\\\\mathbf\\s*\\{([^{}]+)\\}"), "$1")
        .replace(Regex("\\\\vec\\s*\\{([^{}]+)\\}"), "$1")
        .replace(Regex("\\\\hat\\s*\\{([^{}]+)\\}"), "$1")
        .replace(Regex("\\\\bar\\s*\\{([^{}]+)\\}"), "$1")
        .replace("\\rightarrow", "→")
        .replace("\\leftarrow", "←")
        .replace("\\rightleftharpoons", "⇌")
        .replace("\\times", "×")
        .replace("\\div", "÷")
        .replace("\\pm", "±")
        .replace("\\cdot", "·")
        .replace("\\leq", "≤")
        .replace("\\geq", "≥")
        .replace("\\neq", "≠")
        .replace("\\approx", "≈")
        .replace("\\infty", "∞")
        .replace("\\propto", "∝")
        .replace("\\partial", "∂")
        .replace("\\Delta", "Δ")
        .replace("\\delta", "δ")
        .replace("\\theta", "θ")
        .replace("\\Theta", "Θ")
        .replace("\\lambda", "λ")
        .replace("\\Lambda", "Λ")
        .replace("\\alpha", "α")
        .replace("\\beta", "β")
        .replace("\\gamma", "γ")
        .replace("\\Gamma", "Γ")
        .replace("\\sigma", "σ")
        .replace("\\Sigma", "Σ")
        .replace("\\omega", "ω")
        .replace("\\Omega", "Ω")
        .replace("\\mu", "μ")
        .replace("\\nu", "ν")
        .replace("\\pi", "π")
        .replace("\\rho", "ρ")
        .replace("\\tau", "τ")
        .replace("\\phi", "φ")
        .replace("\\Phi", "Φ")
        .replace("\\psi", "ψ")
        .replace("\\epsilon", "ε")
        .replace("\\varepsilon", "ε")
        .replace("\\eta", "η")
        .replace("\\degree", "°")
        .replace("\\circ", "°")

    // Escape any remaining invalid JSON backslash sequences
    val sb = StringBuilder(cleaned.length + 32)
    var i = 0
    while (i < cleaned.length) {
        val c = cleaned[i]
        if (c == '\\' && i + 1 < cleaned.length) {
            val next = cleaned[i + 1]
            val validHex = next == 'u' && i + 5 < cleaned.length &&
                cleaned.substring(i + 2, i + 6).all { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' }
            if (next == '"' || next == '\\' || next == '/' || next == 'n' || validHex) {
                sb.append(c).append(next)
                i += 2
                continue
            } else {
                // Skip stray backslash before letter/symbol so JSONArray doesn't throw JSONException
                i += 1
                continue
            }
        }
        sb.append(c)
        i += 1
    }

    return sb.toString().replace(Regex(",\\s*([}\\]])"), "$1")
}

private fun parseGeminiNeetQuestionsJson(
    rawText: String,
    startId: Int,
    subjectTag: String
): List<NativeNeetQuestion> {
    val cleaned = sanitizeRawGeminiJsonText(rawText)
    val arr: JSONArray = try {
        JSONArray(cleaned)
    } catch (firstErr: Exception) {
        val firstBracket = cleaned.indexOf('[')
        val lastBrace = cleaned.lastIndexOf('}')
        if (firstBracket != -1 && lastBrace > firstBracket) {
            JSONArray(cleaned.substring(firstBracket, lastBrace + 1) + "]")
        } else {
            throw firstErr
        }
    }

    val result = ArrayList<NativeNeetQuestion>(arr.length())
    val optionPrefixRegex = Regex("^[A-D][).:\\-\\s]+", RegexOption.IGNORE_CASE)

    for (i in 0 until arr.length()) {
        val item = arr.optJSONObject(i) ?: continue
        val qText = item.optString("question", "").trim()
        val optsArr = item.optJSONArray("options") ?: continue
        if (qText.isEmpty() || optsArr.length() < 4) continue

        val opts = listOf(
            optsArr.optString(0, "").trim().replace(optionPrefixRegex, ""),
            optsArr.optString(1, "").trim().replace(optionPrefixRegex, ""),
            optsArr.optString(2, "").trim().replace(optionPrefixRegex, ""),
            optsArr.optString(3, "").trim().replace(optionPrefixRegex, "")
        )
        val cIdx = item.optInt("correctIndex", 0).coerceIn(0, 3)
        val exp = item.optString(
            "explanation",
            "Based on NCERT Class 11 & 12 rationalised syllabus."
        ).trim().ifEmpty { "Based on NCERT Class 11 & 12 rationalised syllabus." }

        result.add(
            NativeNeetQuestion(
                id = startId + result.size,
                question = qText,
                options = opts,
                correctIndex = cIdx,
                explanation = exp,
                subjectTag = subjectTag
            )
        )
    }

    if (result.isEmpty()) {
        throw Exception("No valid NEET MCQs returned from Gemini.")
    }
    return result
}

private val GEMINI_MODEL_CANDIDATES = listOf(
    "gemini-2.5-flash",
    "gemini-2.5-flash-lite",
    "gemini-4-hydrogen",
    "gemini-3.1-flash-lite"
)

private fun buildNeetResponseSchema(): JSONObject {
    return JSONObject().apply {
        put("type", "ARRAY")
        put(
            "items",
            JSONObject().apply {
                put("type", "OBJECT")
                put(
                    "properties",
                    JSONObject().apply {
                        put("id", JSONObject().apply { put("type", "INTEGER") })
                        put("question", JSONObject().apply { put("type", "STRING") })
                        put(
                            "options",
                            JSONObject().apply {
                                put("type", "ARRAY")
                                put("items", JSONObject().apply { put("type", "STRING") })
                            }
                        )
                        put("correctIndex", JSONObject().apply { put("type", "INTEGER") })
                        put("explanation", JSONObject().apply { put("type", "STRING") })
                    }
                )
                put(
                    "required",
                    JSONArray().apply {
                        put("id")
                        put("question")
                        put("options")
                        put("correctIndex")
                        put("explanation")
                    }
                )
            }
        )
    }
}

private fun buildGenerationConfigForModel(modelName: String, minimalOnly: Boolean): JSONObject {
    if (minimalOnly) {
        return JSONObject().apply {
            put("responseMimeType", "application/json")
        }
    }
    val lower = modelName.lowercase()
    return JSONObject().apply {
        put("responseMimeType", "application/json")
        put("responseSchema", buildNeetResponseSchema())
        when {
            lower.startsWith("gemini-4") -> {
                put("thinkingConfig", JSONObject().apply { put("thinkingLevel", "LOW") })
            }
            lower.startsWith("gemini-3") -> {
                put("thinkingConfig", JSONObject().apply { put("thinkingLevel", "MINIMAL") })
            }
            lower.startsWith("gemini-2.5") -> {
                put("temperature", 0.35)
                put("maxOutputTokens", 8192)
                put("thinkingConfig", JSONObject().apply { put("thinkingBudget", 0) })
            }
        }
    }
}

private fun discoverAvailableGeminiModelsRest(
    cleanKey: String,
    alreadyTried: Set<String>
): List<String> {
    var conn: HttpURLConnection? = null
    return try {
        val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
        val url = "https://generativelanguage.googleapis.com/v1beta/models?key=$encodedKey"
        conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
        }
        if (conn.responseCode !in 200..299) return emptyList()
        val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
        val modelsArr = JSONObject(body).optJSONArray("models") ?: return emptyList()
        val excludedTokens = listOf(
            "embedding", "imagen", "veo", "tts", "live", "audio", "transcribe",
            "image", "aqa", "robotics", "computer-use", "deep-research",
            "decision", "lyria", "genie", "gemma", "1.0", "1.5", "2.0"
        )
        val discovered = mutableListOf<String>()
        for (i in 0 until modelsArr.length()) {
            val obj = modelsArr.optJSONObject(i) ?: continue
            val methods = obj.optJSONArray("supportedGenerationMethods") ?: continue
            var supportsGenerate = false
            for (m in 0 until methods.length()) {
                if (methods.optString(m) == "generateContent") {
                    supportsGenerate = true
                    break
                }
            }
            if (!supportsGenerate) continue
            val name = obj.optString("name", "").removePrefix("models/").trim()
            if (name.isEmpty() || alreadyTried.contains(name)) continue
            val lower = name.lowercase()
            if (!lower.startsWith("gemini-")) continue
            if (excludedTokens.any { lower.contains(it) }) continue
            discovered.add(name)
        }
        discovered.sortedBy { name ->
            val l = name.lowercase()
            when {
                l.contains("flash") && !l.contains("lite") -> 0
                l.contains("hydrogen") -> 1
                l.contains("lite") -> 2
                else -> 3
            }
        }.take(3)
    } catch (_: Exception) {
        emptyList()
    } finally {
        conn?.disconnect()
    }
}

private fun isGenuineApiKeyError(status: Int, errStatus: String, errMsg: String): Boolean {
    val lower = errMsg.lowercase()
    if (status == 401 || status == 403 || errStatus == "PERMISSION_DENIED" || errStatus == "UNAUTHENTICATED") {
        return true
    }
    if (lower.contains("api key not valid") ||
        lower.contains("api_key_invalid") ||
        lower.contains("invalid api key") ||
        lower.contains("key expired") ||
        lower.contains("pass a valid api key") ||
        lower.contains("api key is missing") ||
        lower.contains("unregistered callers")
    ) {
        return true
    }
    return false
}

private suspend fun fetchNeetBatchFromGeminiRest(
    apiKey: String,
    subjectLabel: String,
    batchIndex: Int,
    totalBatches: Int,
    count: Int,
    startId: Int,
    avoidSamples: List<String>
): List<NativeNeetQuestion> = withContext(Dispatchers.IO) {
    val cleanKey = sanitizeGeminiApiKey(apiKey)
    if (cleanKey.isEmpty()) {
        throw GeminiApiBatchException(
            "Please enter a valid Gemini API key.",
            isInvalidKey = true
        )
    }

    val systemPrompt = buildNeetSystemPrompt(subjectLabel)
    val avoidText = if (avoidSamples.isNotEmpty()) {
        "\nDo NOT repeat any of these previously generated questions:\n- " +
            avoidSamples.takeLast(14).joinToString("\n- ")
    } else ""

    val userPrompt =
        "Generate batch ${batchIndex + 1} of $totalBatches containing exactly $count unique, high-yield NTA NEET UG compulsory MCQs for $subjectLabel strictly from NCERT Class 11 & 12 rationalised syllabus. " +
            "Include conceptual, statement-based, assertion-reason, and numerical questions matching the latest NTA NEET UG difficulty. " +
            "Use plain Unicode characters (Δ, θ, λ, α, β, μ, Ω, π, →, ×, ², ³) instead of LaTeX backslashes. " +
            "Start question \"id\" from $startId. Each item MUST have exactly 4 clear options (without A/B/C/D prefixes), a 0-based \"correctIndex\" (0, 1, 2, or 3), and a concise 1-2 sentence NCERT reference \"explanation\"." +
            avoidText

    val modelsQueue = GEMINI_MODEL_CANDIDATES.toMutableList()
    val triedModels = mutableSetOf<String>()
    var discoveredAlready = false
    var meaningfulException: Exception? = null
    var meaningfulWasQuota = false
    var lastException: Exception? = null

    var mIdx = 0
    while (mIdx < modelsQueue.size) {
        val modelName = modelsQueue[mIdx]
        mIdx += 1
        if (triedModels.contains(modelName)) continue
        triedModels.add(modelName)

        val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$encodedKey"

        for (attempt in 0..1) {
            val minimalOnly = attempt == 1
            val payload = JSONObject().apply {
                put(
                    "systemInstruction",
                    JSONObject().apply {
                        put(
                            "parts",
                            JSONArray().apply {
                                put(JSONObject().apply { put("text", systemPrompt) })
                            }
                        )
                    }
                )
                put(
                    "contents",
                    JSONArray().apply {
                        put(
                            JSONObject().apply {
                                put("role", "user")
                                put(
                                    "parts",
                                    JSONArray().apply {
                                        put(JSONObject().apply { put("text", userPrompt) })
                                    }
                                )
                            }
                        )
                    }
                )
                put("generationConfig", buildGenerationConfigForModel(modelName, minimalOnly))
            }

            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 25_000
                readTimeout = 45_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            try {
                conn.outputStream.use { os ->
                    os.write(payload.toString().toByteArray(Charsets.UTF_8))
                }

                val status = conn.responseCode
                val stream = if (status in 200..299) conn.inputStream else conn.errorStream
                val bodyText = stream?.let { s ->
                    BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
                }.orEmpty()

                if (status !in 200..299) {
                    var errMsg = "Gemini API error ($status)"
                    var errStatus = ""
                    try {
                        val errJson = JSONObject(bodyText).optJSONObject("error")
                        if (errJson != null) {
                            errMsg = errJson.optString("message", errMsg)
                            errStatus = errJson.optString("status", "")
                        }
                    } catch (_: Exception) {}

                    val isInvalidKey = isGenuineApiKeyError(status, errStatus, errMsg)
                    if (isInvalidKey) {
                        throw GeminiApiBatchException(errMsg, isInvalidKey = true)
                    }

                    // On HTTP 400 (unsupported config parameter), retry same model once with minimal JSON config
                    if (status == 400 && !minimalOnly) {
                        continue
                    }

                    val batchErr = GeminiApiBatchException(errMsg, isInvalidKey = false)
                    if (status != 404 && meaningfulException == null) {
                        meaningfulException = batchErr
                        if (status == 429) meaningfulWasQuota = true
                    }
                    lastException = batchErr

                    if (status == 429 || status == 503) {
                        delay(900L)
                    }
                    break
                }

                val root = JSONObject(bodyText)
                val candidates = root.optJSONArray("candidates")
                val firstCandidate = candidates?.optJSONObject(0)
                val parts = firstCandidate?.optJSONObject("content")?.optJSONArray("parts")
                val sb = StringBuilder()
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val partObj = parts.optJSONObject(i) ?: continue
                        if (partObj.optBoolean("thought", false)) continue
                        sb.append(partObj.optString("text", ""))
                    }
                }
                val rawJsonOut = sb.toString()
                if (rawJsonOut.isBlank()) {
                    val emptyErr = Exception("Empty response received from $modelName.")
                    if (meaningfulException == null) meaningfulException = emptyErr
                    lastException = emptyErr
                    break
                }
                return@withContext parseGeminiNeetQuestionsJson(rawJsonOut, startId, subjectLabel)
            } catch (keyErr: GeminiApiBatchException) {
                if (keyErr.isInvalidKey) {
                    throw keyErr
                }
                if (meaningfulException == null) meaningfulException = keyErr
                lastException = keyErr
                break
            } catch (e: Exception) {
                if (meaningfulException == null) meaningfulException = e
                lastException = e
                break
            } finally {
                conn.disconnect()
            }
        }

        if (mIdx >= modelsQueue.size && !discoveredAlready) {
            discoveredAlready = true
            val discovered = discoverAvailableGeminiModelsRest(cleanKey, triedModels)
            if (discovered.isNotEmpty()) {
                modelsQueue.addAll(discovered)
            }
        }
    }

    if (meaningfulWasQuota) {
        throw GeminiApiBatchException(
            "Gemini API rate limit / quota exceeded (429). Please wait 30 seconds and tap Try Again, or switch to another API key.",
            isInvalidKey = false
        )
    }

    throw (meaningfulException ?: lastException ?: Exception("Unable to fetch NEET questions from Gemini API."))
}

private enum class NativeExamViewMode {
    SUBJECTS,
    QUIZ,
    RESULT
}

@Composable
fun NativePrepareExamScreen(
    bottomInsetDp: Int,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var viewMode by remember { mutableStateOf(NativeExamViewMode.SUBJECTS) }
    var apiKey by remember { mutableStateOf(NativeNeetExamStore.getApiKey(context)) }
    var showKeyModal by remember { mutableStateOf(false) }
    var keyInput by remember { mutableStateOf(apiKey) }
    var showKeyPlain by remember { mutableStateOf(false) }
    var keyModalError by remember { mutableStateOf("") }

    var pendingSubject by remember { mutableStateOf<NativeNeetSubjectSpec?>(null) }
    var activeSubject by remember { mutableStateOf<NativeNeetSubjectSpec?>(null) }

    var questions by remember { mutableStateOf<List<NativeNeetQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var answers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var justLockedOption by remember { mutableStateOf<Int?>(null) }
    var slideForward by remember { mutableStateOf(true) }

    var isFetchingInitial by remember { mutableStateOf(false) }
    var isFetchingBackground by remember { mutableStateOf(false) }
    var fetchErrorMsg by remember { mutableStateOf<String?>(null) }
    var fetchErrorInvalidKey by remember { mutableStateOf(false) }

    var refreshTick by remember { mutableIntStateOf(0) }

    // 3-Digit Math Lock state
    var showMathLockModal by remember { mutableStateOf(false) }
    var mathFactorA by remember { mutableIntStateOf(418) }
    var mathFactorB by remember { mutableIntStateOf(673) }
    var mathInput by remember { mutableStateOf("") }
    var answersUnlocked by remember { mutableStateOf(false) }
    var mathLockNotice by remember { mutableStateOf("") }

    var activeFetchJob by remember { mutableStateOf<Job?>(null) }
    var autoAdvanceJob by remember { mutableStateOf<Job?>(null) }

    fun cancelJobs() {
        activeFetchJob?.cancel()
        activeFetchJob = null
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
    }

    DisposableEffect(Unit) {
        onDispose {
            cancelJobs()
        }
    }

    // Intercept Android Back button inside Quiz / Result views before returning to Rooms
    BackHandler(enabled = viewMode != NativeExamViewMode.SUBJECTS) {
        cancelJobs()
        viewMode = NativeExamViewMode.SUBJECTS
        refreshTick += 1
    }

    fun startSubjectQuizFlow(
        subject: NativeNeetSubjectSpec,
        keyToUse: String,
        forceRefresh: Boolean
    ) {
        cancelJobs()
        activeSubject = subject
        pendingSubject = subject
        fetchErrorMsg = null
        fetchErrorInvalidKey = false
        answersUnlocked = false
        mathLockNotice = ""
        justLockedOption = null

        if (forceRefresh) {
            NativeNeetExamStore.clearCache(context, subject.id)
            refreshTick += 1
        }

        val cached = if (!forceRefresh) {
            NativeNeetExamStore.loadCachedQuestions(context, subject.id)
        } else emptyList()

        val savedAttempt = if (!forceRefresh) {
            NativeNeetExamStore.loadAttempt(context, subject.id)
        } else null

        if (cached.isNotEmpty()) {
            questions = cached
            val restoredAnswers = savedAttempt?.answers ?: emptyMap()
            val maxIdx = (cached.size - 1).coerceAtLeast(0)
            val restoredIdx = savedAttempt?.currentIndex?.coerceIn(0, maxIdx) ?: 0
            answers = restoredAnswers
            currentIndex = restoredIdx
            slideForward = true
            viewMode = NativeExamViewMode.QUIZ
            isFetchingInitial = false

            if (cached.size < subject.totalQuestions) {
                val totalBatches =
                    (subject.totalQuestions + NEET_BATCH_SIZE - 1) / NEET_BATCH_SIZE
                val startBatch = cached.size / NEET_BATCH_SIZE
                isFetchingBackground = true
                activeFetchJob = scope.launch {
                    var accumulated = cached.toMutableList()
                    try {
                        for (b in startBatch until totalBatches) {
                            ensureActive()
                            if (b > startBatch) {
                                delay(1400L)
                            }
                            ensureActive()
                            val remaining = subject.totalQuestions - accumulated.size
                            if (remaining <= 0) break
                            val count = minOf(NEET_BATCH_SIZE, remaining)
                            val batchTopic =
                                subject.batchSubjects.getOrElse(b) { subject.title }
                            val batchQs = fetchNeetBatchFromGeminiRest(
                                apiKey = keyToUse,
                                subjectLabel = batchTopic,
                                batchIndex = b,
                                totalBatches = totalBatches,
                                count = count,
                                startId = accumulated.size + 1,
                                avoidSamples = accumulated.map { it.question }
                            )
                            ensureActive()
                            accumulated.addAll(batchQs)
                            if (accumulated.size > subject.totalQuestions) {
                                accumulated =
                                    accumulated.take(subject.totalQuestions).toMutableList()
                            }
                            questions = accumulated.toList()
                            NativeNeetExamStore.saveCachedQuestions(
                                context,
                                subject.id,
                                questions
                            )
                            refreshTick += 1
                        }
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (_: Exception) {
                        // Keep already cached batch playable
                    } finally {
                        isFetchingBackground = false
                    }
                }
            }
            return
        }

        // Fresh Batch 1 of 15 fetch
        questions = emptyList()
        answers = emptyMap()
        currentIndex = 0
        slideForward = true
        viewMode = NativeExamViewMode.QUIZ
        isFetchingInitial = true
        isFetchingBackground = false

        val totalBatches =
            (subject.totalQuestions + NEET_BATCH_SIZE - 1) / NEET_BATCH_SIZE
        val firstTopic = subject.batchSubjects.firstOrNull() ?: subject.title

        activeFetchJob = scope.launch {
            try {
                val firstBatch = fetchNeetBatchFromGeminiRest(
                    apiKey = keyToUse,
                    subjectLabel = firstTopic,
                    batchIndex = 0,
                    totalBatches = totalBatches,
                    count = minOf(NEET_BATCH_SIZE, subject.totalQuestions),
                    startId = 1,
                    avoidSamples = emptyList()
                )
                ensureActive()

                var accumulated = firstBatch.take(subject.totalQuestions).toMutableList()
                questions = accumulated.toList()
                currentIndex = 0
                isFetchingInitial = false
                NativeNeetExamStore.saveCachedQuestions(context, subject.id, questions)
                NativeNeetExamStore.saveAttempt(context, subject.id, 0, emptyMap())
                refreshTick += 1
                NativeCloudActions.logActivityAsync(
                    context,
                    "Started NEET ${subject.title} preparation 📚",
                    "game"
                )

                if (accumulated.size < subject.totalQuestions && totalBatches > 1) {
                    isFetchingBackground = true
                    try {
                        for (b in 1 until totalBatches) {
                            ensureActive()
                            delay(1400L)
                            ensureActive()
                            val remaining = subject.totalQuestions - accumulated.size
                            if (remaining <= 0) break
                            val count = minOf(NEET_BATCH_SIZE, remaining)
                            val batchTopic =
                                subject.batchSubjects.getOrElse(b) { subject.title }
                            val nextBatch = fetchNeetBatchFromGeminiRest(
                                apiKey = keyToUse,
                                subjectLabel = batchTopic,
                                batchIndex = b,
                                totalBatches = totalBatches,
                                count = count,
                                startId = accumulated.size + 1,
                                avoidSamples = accumulated.map { it.question }
                            )
                            ensureActive()
                            accumulated.addAll(nextBatch)
                            if (accumulated.size > subject.totalQuestions) {
                                accumulated =
                                    accumulated.take(subject.totalQuestions).toMutableList()
                            }
                            questions = accumulated.toList()
                            NativeNeetExamStore.saveCachedQuestions(
                                context,
                                subject.id,
                                questions
                            )
                            refreshTick += 1
                        }
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (_: Exception) {
                        // Keep Batch 1+ playable even if a subsequent background batch hits rate limit
                    } finally {
                        isFetchingBackground = false
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: GeminiApiBatchException) {
                isFetchingInitial = false
                isFetchingBackground = false
                fetchErrorInvalidKey = e.isInvalidKey
                fetchErrorMsg = if (e.isInvalidKey) {
                    e.message ?: "Invalid or unauthorized Gemini API key (400/403). Please update your API key."
                } else {
                    e.message ?: "Unable to fetch NEET questions."
                }
            } catch (e: Exception) {
                isFetchingInitial = false
                isFetchingBackground = false
                fetchErrorInvalidKey = false
                fetchErrorMsg =
                    e.message ?: "Network error while fetching NEET questions. Please try again."
            }
        }
    }

    fun finishAndShowResults(finalAnswers: Map<Int, Int> = answers) {
        val subj = activeSubject ?: return
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null

        var correct = 0
        var wrong = 0
        questions.forEach { q ->
            val chosen = finalAnswers[q.id]
            if (chosen != null) {
                if (chosen == q.correctIndex) correct += 1 else wrong += 1
            }
        }
        val attempted = correct + wrong
        val totalTarget = maxOf(subj.totalQuestions, questions.size)
        val skipped = (totalTarget - attempted).coerceAtLeast(0)
        val finalScore = (correct * 4) - (wrong * 1)

        val snapshot = NativeNeetScoreSnapshot(
            subjectId = subj.id,
            attempted = attempted,
            skipped = skipped,
            correct = correct,
            wrong = wrong,
            score = finalScore,
            maxMarks = subj.maxMarks,
            totalQuestions = subj.totalQuestions,
            completedAt = System.currentTimeMillis()
        )
        NativeNeetExamStore.saveLatestScore(context, snapshot)
        NativeNeetExamStore.clearAttempt(context, subj.id)
        answersUnlocked = false
        mathLockNotice = ""
        showMathLockModal = false
        viewMode = NativeExamViewMode.RESULT
        refreshTick += 1
        NativeCloudActions.logActivityAsync(
            context,
            "Completed NEET ${subj.title}: $finalScore/${subj.maxMarks} 🎯",
            "game"
        )
    }

    fun navigateToQuestion(targetIndex: Int, forward: Boolean) {
        val subj = activeSubject ?: return
        if (targetIndex !in 0 until subj.totalQuestions) return
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
        justLockedOption = null
        slideForward = forward
        currentIndex = targetIndex
        NativeNeetExamStore.saveAttempt(context, subj.id, targetIndex, answers)
    }

    fun handleSelectOption(optIdx: Int) {
        val subj = activeSubject ?: return
        val q = questions.getOrNull(currentIndex) ?: return
        if (answers.containsKey(q.id)) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            return
        }
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val updated = answers.toMutableMap().apply { put(q.id, optIdx) }
        answers = updated
        justLockedOption = optIdx

        val nextIdx = currentIndex + 1
        val isLastTarget = nextIdx >= subj.totalQuestions
        NativeNeetExamStore.saveAttempt(
            context,
            subj.id,
            if (isLastTarget) currentIndex else nextIdx,
            updated
        )

        autoAdvanceJob?.cancel()
        autoAdvanceJob = scope.launch {
            delay(250L)
            justLockedOption = null
            if (isLastTarget) {
                finishAndShowResults(updated)
            } else {
                slideForward = true
                currentIndex = nextIdx
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isCompactScreen = maxWidth < 360.dp
        val horizontalPad = if (isCompactScreen) 10.dp else 14.dp

        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(
                    start = horizontalPad,
                    end = horizontalPad,
                    top = 10.dp,
                    bottom = (bottomInsetDp + 10).dp
                )
        ) {
            when (viewMode) {
                // ==================== 1. SUBJECT SELECTION SCREEN ====================
                NativeExamViewMode.SUBJECTS -> {
                    // Top Bar: Back, Title "Choose Your Subject", Settings (⚙️), Refresh (🔄)
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(t.cardSubtle)
                                        .border(1.dp, t.cardBorder, RoundedCornerShape(13.dp))
                                        .kashishTouchClickable(pressedScale = 0.94f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onBack()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to Rooms",
                                        tint = t.text,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Choose Your Subject",
                                        color = t.text,
                                        fontSize = if (isCompactScreen) 16.sp else 18.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "NTA NEET UG · NCERT Class 11 & 12 · +4 / -1",
                                        color = t.textSoft,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Settings Icon (⚙️)
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(t.cardSubtle)
                                        .border(
                                            1.dp,
                                            if (apiKey.isNotEmpty()) t.cardBorder else t.accent,
                                            RoundedCornerShape(13.dp)
                                        )
                                        .kashishTouchClickable(pressedScale = 0.94f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            keyInput = NativeNeetExamStore.getApiKey(context)
                                            keyModalError = ""
                                            showKeyModal = true
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Gemini API Key Settings",
                                        tint = if (apiKey.isNotEmpty()) t.text else t.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Refresh Icon (🔄)
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(t.cardSubtle)
                                        .border(1.dp, t.cardBorder, RoundedCornerShape(13.dp))
                                        .kashishTouchClickable(pressedScale = 0.94f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            NativeNeetExamStore.clearCache(context)
                                            refreshTick += 1
                                            Toast.makeText(
                                                context,
                                                "Cleared cached NEET questions! Tap any subject to fetch fresh MCQs.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Clear Cache and Refresh",
                                        tint = t.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Subtle API Key status bar
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = null,
                                    tint = if (apiKey.isNotEmpty()) Color(0xFF10B981) else t.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (apiKey.isNotEmpty()) {
                                        "Gemini API Key saved on device · Instant NCERT fetch active"
                                    } else {
                                        "Tap any subject below to enter your Gemini API Key & start"
                                    },
                                    color = t.textSoft,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = if (apiKey.isNotEmpty()) "Edit Key" else "Add Key",
                                color = t.accent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .kashishTouchClickable(pressedScale = 0.95f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        keyInput = NativeNeetExamStore.getApiKey(context)
                                        keyModalError = ""
                                        showKeyModal = true
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // NTA Subject List
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(
                            items = NATIVE_NEET_SUBJECTS,
                            key = { "${it.id}_$refreshTick" }
                        ) { subject ->
                            val cachedCount = remember(subject.id, refreshTick) {
                                NativeNeetExamStore.loadCachedQuestions(context, subject.id).size
                            }
                            val attemptState = remember(subject.id, refreshTick) {
                                NativeNeetExamStore.loadAttempt(context, subject.id)
                            }
                            val latestScore = remember(subject.id, refreshTick) {
                                NativeNeetExamStore.loadLatestScore(context, subject.id)
                            }
                            val brush = remember(subject.gradient) {
                                Brush.linearGradient(subject.gradient)
                            }

                            KashishSurfaceCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .kashishTouchClickable(pressedScale = 0.98f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val savedKey = NativeNeetExamStore.getApiKey(context)
                                        if (savedKey.isEmpty()) {
                                            pendingSubject = subject
                                            keyInput = ""
                                            keyModalError = ""
                                            showKeyModal = true
                                        } else {
                                            apiKey = savedKey
                                            startSubjectQuizFlow(
                                                subject = subject,
                                                keyToUse = savedKey,
                                                forceRefresh = false
                                            )
                                        }
                                    },
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(brush),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = subject.icon,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(13.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = subject.title,
                                            color = t.text,
                                            fontSize = 16.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${subject.totalQuestions} Questions | ${subject.maxMarks} Marks",
                                            color = t.accent,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = subject.subtitle,
                                            color = t.textSoft,
                                            fontSize = 11.5.sp,
                                            lineHeight = 15.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        val activeAnswered = attemptState?.answers?.size ?: 0
                                        if (activeAnswered > 0 || cachedCount > 0 || latestScore != null) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            val metaParts = buildList {
                                                if (activeAnswered > 0) {
                                                    add("Resume: $activeAnswered/${subject.totalQuestions}")
                                                }
                                                if (cachedCount > 0) {
                                                    add("Cached: $cachedCount/${subject.totalQuestions} Qs")
                                                }
                                                if (latestScore != null) {
                                                    add("Last Score: ${latestScore.score}/${latestScore.maxMarks}")
                                                }
                                            }
                                            Text(
                                                text = metaParts.joinToString(" · "),
                                                color = if (activeAnswered > 0) Color(0xFF10B981) else t.textSoft,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Start ${subject.title}",
                                        tint = t.textSoft,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // ==================== 2. QUIZ SCREEN (RIGHT-TO-LEFT SLIDE) ====================
                NativeExamViewMode.QUIZ -> {
                    val subj = activeSubject ?: NATIVE_NEET_SUBJECTS.first()
                    val totalTarget = subj.totalQuestions
                    val currentQ = questions.getOrNull(currentIndex)

                    // Top Bar: Back, Counter (12 / 45), Subject Refresh (🔄), Finish / View Result
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(t.cardSubtle)
                                        .border(1.dp, t.cardBorder, RoundedCornerShape(13.dp))
                                        .kashishTouchClickable(pressedScale = 0.94f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            cancelJobs()
                                            viewMode = NativeExamViewMode.SUBJECTS
                                            refreshTick += 1
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to Subjects",
                                        tint = t.text,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${(currentIndex + 1).coerceAtMost(totalTarget)} / $totalTarget",
                                            color = t.text,
                                            fontSize = 15.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (isFetchingBackground) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(13.dp),
                                                strokeWidth = 2.dp,
                                                color = t.accent
                                            )
                                        }
                                    }
                                    Text(
                                        text = subj.title,
                                        color = t.textSoft,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Subject Refresh icon (🔄)
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(t.cardSubtle)
                                        .border(1.dp, t.cardBorder, RoundedCornerShape(13.dp))
                                        .kashishTouchClickable(pressedScale = 0.94f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            val savedKey = NativeNeetExamStore.getApiKey(context)
                                            if (savedKey.isEmpty()) {
                                                pendingSubject = subj
                                                keyInput = ""
                                                keyModalError = ""
                                                showKeyModal = true
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    "Fetching fresh ${subj.title} NEET questions...",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                startSubjectQuizFlow(subj, savedKey, forceRefresh = true)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Refresh Subject Questions",
                                        tint = t.accent,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }

                                // Finish / View Result button
                                Box(
                                    modifier = Modifier
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(t.accent)
                                        .kashishTouchClickable(pressedScale = 0.95f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            finishAndShowResults()
                                        }
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Finish / View Result",
                                        color = t.accentText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Progress bar strip
                    val progressFraction =
                        ((currentIndex + 1).toFloat() / totalTarget.toFloat()).coerceIn(0.03f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.cardSubtle)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(t.accent)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Body: Error state / Initial or Batch Loading / Single Question with Right-to-Left Slide
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .pointerInput(currentIndex, totalTarget) {
                                var totalDragX = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { totalDragX = 0f },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        totalDragX += dragAmount
                                    },
                                    onDragEnd = {
                                        if (totalDragX <= -110f && currentIndex + 1 < totalTarget) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            navigateToQuestion(currentIndex + 1, forward = true)
                                        } else if (totalDragX >= 110f && currentIndex > 0) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            navigateToQuestion(currentIndex - 1, forward = false)
                                        }
                                        totalDragX = 0f
                                    }
                                )
                            }
                    ) {
                        if (fetchErrorMsg != null && questions.isEmpty()) {
                            KashishSurfaceCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.Center),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color(0xFFEF4444).copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = Color(0xFFEF4444),
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = if (fetchErrorInvalidKey) {
                                            "Gemini API Key Error"
                                        } else {
                                            "Could Not Load NEET Questions"
                                        },
                                        color = t.text,
                                        fontSize = 18.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = fetchErrorMsg.orEmpty(),
                                        color = t.textSoft,
                                        fontSize = 12.5.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(t.accent)
                                                .kashishTouchClickable(pressedScale = 0.96f) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    pendingSubject = subj
                                                    keyInput = apiKey
                                                    keyModalError = ""
                                                    showKeyModal = true
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Update API Key",
                                                color = t.accentText,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(t.cardSubtle)
                                                .border(1.dp, t.cardBorder, RoundedCornerShape(14.dp))
                                                .kashishTouchClickable(pressedScale = 0.96f) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    val savedKey = NativeNeetExamStore.getApiKey(context)
                                                    if (savedKey.isEmpty()) {
                                                        pendingSubject = subj
                                                        showKeyModal = true
                                                    } else {
                                                        startSubjectQuizFlow(subj, savedKey, forceRefresh = true)
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Try Again",
                                                color = t.text,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (isFetchingInitial || currentQ == null) {
                            KashishSurfaceCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.Center),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(26.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = t.accent,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "Preparing ${subj.title} Paper...",
                                        color = t.text,
                                        fontSize = 17.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (questions.isNotEmpty()) {
                                            "Loading batch for Question ${currentIndex + 1} (${questions.size}/$totalTarget ready)..."
                                        } else {
                                            "Generating first 15 strict NCERT Class 11 & 12 MCQs with Gemini 2.5 Flash..."
                                        },
                                        color = t.textSoft,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        } else {
                            // Smooth Right-to-Left AnimatedContent slide for single question
                            AnimatedContent(
                                targetState = currentIndex,
                                transitionSpec = {
                                    if (slideForward) {
                                        (slideInHorizontally(
                                            animationSpec = tween(230),
                                            initialOffsetX = { fullWidth -> fullWidth / 3 }
                                        ) + fadeIn(tween(200))) togetherWith
                                            (slideOutHorizontally(
                                                animationSpec = tween(200),
                                                targetOffsetX = { fullWidth -> -fullWidth / 3 }
                                            ) + fadeOut(tween(150)))
                                    } else {
                                        (slideInHorizontally(
                                            animationSpec = tween(230),
                                            initialOffsetX = { fullWidth -> -fullWidth / 3 }
                                        ) + fadeIn(tween(200))) togetherWith
                                            (slideOutHorizontally(
                                                animationSpec = tween(200),
                                                targetOffsetX = { fullWidth -> fullWidth / 3 }
                                            ) + fadeOut(tween(150)))
                                    }
                                },
                                label = "neet_question_rtl_slide"
                            ) { idx ->
                                val q = questions.getOrNull(idx) ?: currentQ
                                val scrollState = rememberScrollState()

                                KashishSurfaceCard(
                                    modifier = Modifier.fillMaxSize(),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // Scrollable Question + 4 Options Area
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                                .verticalScroll(scrollState)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = buildString {
                                                        append("Question ${idx + 1}")
                                                        if (q.subjectTag.isNotBlank()) {
                                                            append(" · ${q.subjectTag}")
                                                        }
                                                    },
                                                    color = t.accent,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "+4 Correct · -1 Wrong",
                                                    color = t.textSoft,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Text(
                                                text = q.question,
                                                color = t.text,
                                                fontSize = 15.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                lineHeight = 23.sp
                                            )

                                            Spacer(modifier = Modifier.height(16.dp))

                                            val letters = listOf("A", "B", "C", "D")
                                            val lockedChoice = answers[q.id]
                                            val isLocked = lockedChoice != null

                                            q.options.forEachIndexed { optIdx, optText ->
                                                val isSelected =
                                                    lockedChoice == optIdx || justLockedOption == optIdx
                                                val bgCol = if (isSelected) t.accent else t.cardSubtle
                                                val borderCol = if (isSelected) t.accent else t.cardBorder
                                                val txtCol = if (isSelected) t.accentText else t.text

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 5.dp)
                                                        .heightIn(min = 52.dp)
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(bgCol)
                                                        .border(1.dp, borderCol, RoundedCornerShape(16.dp))
                                                        .kashishTouchClickable(pressedScale = 0.98f) {
                                                            handleSelectOption(optIdx)
                                                        }
                                                        .padding(horizontal = 13.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(
                                                                if (isSelected) {
                                                                    Color.White.copy(alpha = 0.22f)
                                                                } else {
                                                                    t.card
                                                                }
                                                            )
                                                            .border(
                                                                1.dp,
                                                                if (isSelected) {
                                                                    Color.White.copy(alpha = 0.4f)
                                                                } else {
                                                                    t.cardBorder
                                                                },
                                                                RoundedCornerShape(8.dp)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = letters.getOrElse(optIdx) { "A" },
                                                            color = if (isSelected) t.accentText else t.accent,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.width(12.dp))

                                                    Text(
                                                        text = optText,
                                                        color = if (isLocked && !isSelected) {
                                                            txtCol.copy(alpha = 0.68f)
                                                        } else {
                                                            txtCol
                                                        },
                                                        fontSize = 14.5.sp,
                                                        lineHeight = 20.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        modifier = Modifier.weight(1f)
                                                    )

                                                    if (isSelected) {
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Icon(
                                                            imageVector = Icons.Rounded.Lock,
                                                            contentDescription = "Locked option",
                                                            tint = t.accentText,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Bottom Prev / Next bar
                                        Column {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val canGoPrev = idx > 0
                                                Box(
                                                    modifier = Modifier
                                                        .height(44.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(t.cardSubtle)
                                                        .border(1.dp, t.cardBorder, RoundedCornerShape(12.dp))
                                                        .kashishTouchClickable(pressedScale = 0.95f) {
                                                            if (canGoPrev) {
                                                                haptic.performHapticFeedback(
                                                                    HapticFeedbackType.TextHandleMove
                                                                )
                                                                navigateToQuestion(idx - 1, forward = false)
                                                            }
                                                        }
                                                        .padding(horizontal = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                                            contentDescription = "Previous Question",
                                                            tint = if (canGoPrev) t.text else t.textSoft.copy(alpha = 0.4f),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(
                                                            text = "Prev",
                                                            color = if (canGoPrev) t.text else t.textSoft.copy(alpha = 0.4f),
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                }

                                                Text(
                                                    text = "${answers.size} attempted · Swipe or tap",
                                                    color = t.textSoft,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium
                                                )

                                                val canGoNext = idx + 1 < totalTarget
                                                Box(
                                                    modifier = Modifier
                                                        .height(44.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(t.cardSubtle)
                                                        .border(1.dp, t.cardBorder, RoundedCornerShape(12.dp))
                                                        .kashishTouchClickable(pressedScale = 0.95f) {
                                                            if (canGoNext) {
                                                                haptic.performHapticFeedback(
                                                                    HapticFeedbackType.TextHandleMove
                                                                )
                                                                navigateToQuestion(idx + 1, forward = true)
                                                            }
                                                        }
                                                        .padding(horizontal = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = "Next",
                                                            color = if (canGoNext) t.text else t.textSoft.copy(alpha = 0.4f),
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                            contentDescription = "Next Question",
                                                            tint = if (canGoNext) t.text else t.textSoft.copy(alpha = 0.4f),
                                                            modifier = Modifier.size(18.dp)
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

                // ==================== 3. RESULT & NEGATIVE MARKING SCREEN ====================
                NativeExamViewMode.RESULT -> {
                    val subj = activeSubject ?: NATIVE_NEET_SUBJECTS.first()
                    val totalTarget = maxOf(subj.totalQuestions, questions.size)
                    var correctCount = 0
                    var wrongCount = 0
                    questions.forEach { q ->
                        val chosen = answers[q.id]
                        if (chosen != null) {
                            if (chosen == q.correctIndex) correctCount += 1 else wrongCount += 1
                        }
                    }
                    val attemptedCount = correctCount + wrongCount
                    val skippedCount = (totalTarget - attemptedCount).coerceAtLeast(0)
                    val finalScore = (correctCount * 4) - (wrongCount * 1)

                    // Top bar
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(t.cardSubtle)
                                        .border(1.dp, t.cardBorder, RoundedCornerShape(13.dp))
                                        .kashishTouchClickable(pressedScale = 0.94f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            viewMode = NativeExamViewMode.SUBJECTS
                                            refreshTick += 1
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to Subjects",
                                        tint = t.text,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${subj.title} Result",
                                        color = t.text,
                                        fontSize = 17.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "NTA NEET UG Official Marking (+4 / -1 / 0)",
                                        color = t.textSoft,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(t.cardSubtle)
                                    .border(1.dp, t.cardBorder, RoundedCornerShape(13.dp))
                                    .kashishTouchClickable(pressedScale = 0.94f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        val savedKey = NativeNeetExamStore.getApiKey(context)
                                        if (savedKey.isNotEmpty()) {
                                            startSubjectQuizFlow(subj, savedKey, forceRefresh = true)
                                        } else {
                                            pendingSubject = subj
                                            showKeyModal = true
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Fetch Fresh Paper",
                                    tint = t.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item(key = "scorecard_summary") {
                            KashishSurfaceCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(t.cardSubtle)
                                            .border(1.dp, t.cardBorder, RoundedCornerShape(15.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = t.accent,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "Final NEET Score",
                                        color = t.textSoft,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = "$finalScore",
                                            color = t.text,
                                            fontSize = 38.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "/ ${subj.maxMarks}",
                                            color = t.textSoft,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 5.dp)
                                        )
                                    }

                                    Text(
                                        text = "($correctCount × 4) − ($wrongCount × 1) = $finalScore Marks",
                                        color = t.textSoft,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // 2x2 Breakdown Grid
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(t.cardSubtle)
                                                .border(1.dp, t.cardBorder, RoundedCornerShape(16.dp))
                                                .padding(12.dp)
                                        ) {
                                            Text(
                                                text = "Attempted",
                                                color = t.textSoft,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "$attemptedCount / $totalTarget",
                                                color = t.text,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(t.cardSubtle)
                                                .border(1.dp, t.cardBorder, RoundedCornerShape(16.dp))
                                                .padding(12.dp)
                                        ) {
                                            Text(
                                                text = "Skipped (0 Marks)",
                                                color = t.textSoft,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "$skippedCount",
                                                color = t.text,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Correct (+4 each)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(t.cardSubtle)
                                                .border(1.dp, t.cardBorder, RoundedCornerShape(16.dp))
                                                .padding(12.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color(0xFF10B981),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Correct (+4 each)",
                                                    color = Color(0xFF10B981),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "$correctCount (+${correctCount * 4})",
                                                color = Color(0xFF10B981),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        // Wrong (-1 negative marking each, shown in red)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                                                .border(
                                                    1.dp,
                                                    Color(0xFFEF4444).copy(alpha = 0.45f),
                                                    RoundedCornerShape(16.dp)
                                                )
                                                .padding(12.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Cancel,
                                                    contentDescription = null,
                                                    tint = Color(0xFFEF4444),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Wrong (-1 each)",
                                                    color = Color(0xFFEF4444),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "$wrongCount (−$wrongCount)",
                                                color = Color(0xFFEF4444),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // View Answers Button (with 3-Digit Math Lock)
                                    if (!answersUnlocked) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(t.accent)
                                                .kashishTouchClickable(pressedScale = 0.97f) {
                                                    haptic.performHapticFeedback(
                                                        HapticFeedbackType.TextHandleMove
                                                    )
                                                    mathFactorA = Random.nextInt(100, 1000)
                                                    mathFactorB = Random.nextInt(100, 1000)
                                                    mathInput = ""
                                                    mathLockNotice = ""
                                                    showMathLockModal = true
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = null,
                                                    tint = t.accentText,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "View Answers",
                                                    color = t.accentText,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color(0xFF10B981).copy(alpha = 0.15f))
                                                .border(
                                                    1.dp,
                                                    Color(0xFF10B981).copy(alpha = 0.4f),
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .padding(vertical = 10.dp, horizontal = 12.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LockOpen,
                                                contentDescription = null,
                                                tint = Color(0xFF10B981),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Answer Key & NCERT Explanations Unlocked Below",
                                                color = Color(0xFF10B981),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    if (mathLockNotice.isNotEmpty() && !answersUnlocked) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFF59E0B).copy(alpha = 0.16f))
                                                .border(
                                                    1.dp,
                                                    Color(0xFFF59E0B).copy(alpha = 0.45f),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .padding(vertical = 9.dp, horizontal = 12.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = Color(0xFFF59E0B),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = mathLockNotice,
                                                color = Color(0xFFF59E0B),
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .clip(RoundedCornerShape(13.dp))
                                                .background(t.cardSubtle)
                                                .border(1.dp, t.cardBorder, RoundedCornerShape(13.dp))
                                                .kashishTouchClickable(pressedScale = 0.96f) {
                                                    haptic.performHapticFeedback(
                                                        HapticFeedbackType.TextHandleMove
                                                    )
                                                    viewMode = NativeExamViewMode.SUBJECTS
                                                    refreshTick += 1
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Choose Subject",
                                                color = t.text,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .clip(RoundedCornerShape(13.dp))
                                                .background(t.cardSubtle)
                                                .border(1.dp, t.cardBorder, RoundedCornerShape(13.dp))
                                                .kashishTouchClickable(pressedScale = 0.96f) {
                                                    haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                    )
                                                    val savedKey = NativeNeetExamStore.getApiKey(context)
                                                    if (savedKey.isNotEmpty()) {
                                                        startSubjectQuizFlow(
                                                            subj,
                                                            savedKey,
                                                            forceRefresh = true
                                                        )
                                                    } else {
                                                        pendingSubject = subj
                                                        showKeyModal = true
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Fresh Paper (🔄)",
                                                color = t.accent,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Unlocked Answer Key Items
                        if (answersUnlocked) {
                            itemsIndexed(
                                items = questions,
                                key = { _, q -> "ans_${q.id}" }
                            ) { idx, q ->
                                val userChoice = answers[q.id]
                                val isAttempted = userChoice != null
                                val isCorrect = isAttempted && userChoice == q.correctIndex
                                val letters = listOf("A", "B", "C", "D")

                                KashishSurfaceCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = buildString {
                                                    append("Q${idx + 1}")
                                                    if (q.subjectTag.isNotBlank()) {
                                                        append(" · ${q.subjectTag}")
                                                    }
                                                },
                                                color = t.accent,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            when {
                                                !isAttempted -> Text(
                                                    text = "Skipped (0)",
                                                    color = t.textSoft,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                isCorrect -> Text(
                                                    text = "✓ Correct (+4)",
                                                    color = Color(0xFF10B981),
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                else -> Text(
                                                    text = "✗ Wrong (-1)",
                                                    color = Color(0xFFEF4444),
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = q.question,
                                            color = t.text,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 20.sp
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        q.options.forEachIndexed { oIdx, optText ->
                                            val isRightOpt = oIdx == q.correctIndex
                                            val isUserWrongOpt =
                                                isAttempted && userChoice == oIdx && !isRightOpt

                                            val rowBg = when {
                                                isRightOpt -> Color(0xFF10B981).copy(alpha = 0.14f)
                                                isUserWrongOpt -> Color(0xFFEF4444).copy(alpha = 0.14f)
                                                else -> t.cardSubtle
                                            }
                                            val rowBorder = when {
                                                isRightOpt -> Color(0xFF10B981).copy(alpha = 0.45f)
                                                isUserWrongOpt -> Color(0xFFEF4444).copy(alpha = 0.45f)
                                                else -> t.cardBorder
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(rowBg)
                                                    .border(1.dp, rowBorder, RoundedCornerShape(11.dp))
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${letters.getOrElse(oIdx) { "A" }}.",
                                                    color = t.text,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = optText,
                                                    color = t.text,
                                                    fontSize = 12.5.sp,
                                                    lineHeight = 17.sp,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isRightOpt) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "✓ Correct",
                                                        color = Color(0xFF10B981),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                } else if (isUserWrongOpt) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "✗ Yours",
                                                        color = Color(0xFFEF4444),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(t.cardSubtle)
                                                .border(1.dp, t.cardBorder, RoundedCornerShape(12.dp))
                                                .padding(10.dp)
                                        ) {
                                            Text(
                                                text = "NCERT Explanation: ${q.explanation}",
                                                color = t.textSoft,
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp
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

    // ==================== 4. ON-DEMAND GEMINI API KEY MODAL ====================
    if (showKeyModal) {
        Dialog(
            onDismissRequest = { showKeyModal = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            KashishSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 420.dp)
                    .imePadding(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(t.cardSubtle)
                                .border(1.dp, t.cardBorder, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = t.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Enter Gemini API Key",
                                color = t.text,
                                fontSize = 17.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = pendingSubject?.let {
                                    "Required to fetch ${it.title} (${it.totalQuestions} NEET MCQs)"
                                } ?: "Encrypted & saved locally on your device",
                                color = t.textSoft,
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = {
                            keyInput = it
                            if (keyModalError.isNotEmpty()) keyModalError = ""
                        },
                        placeholder = {
                            Text("AIzaSy...", color = t.textSoft.copy(alpha = 0.6f))
                        },
                        singleLine = true,
                        visualTransformation = if (showKeyPlain) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { showKeyPlain = !showKeyPlain }) {
                                Icon(
                                    imageVector = if (showKeyPlain) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = "Toggle key visibility",
                                    tint = t.textSoft
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = t.text,
                            unfocusedTextColor = t.text,
                            focusedBorderColor = t.accent,
                            unfocusedBorderColor = t.cardBorder,
                            focusedContainerColor = t.inputBg,
                            unfocusedContainerColor = t.inputBg
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (keyModalError.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = keyModalError,
                            color = Color(0xFFEF4444),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Your key is encrypted with Android Keystore on this device and calls gemini-2.5-flash directly for NCERT Class 11 & 12 NEET questions.",
                        color = t.textSoft,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(t.cardSubtle)
                                .border(1.dp, t.cardBorder, RoundedCornerShape(13.dp))
                                .kashishTouchClickable(pressedScale = 0.95f) {
                                    showKeyModal = false
                                }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cancel",
                                color = t.text,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(t.accent)
                                .kashishTouchClickable(pressedScale = 0.95f) {
                                    val cleaned = sanitizeGeminiApiKey(keyInput)
                                    if (cleaned.isEmpty()) {
                                        keyModalError = "Please enter a valid Gemini API key."
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    } else {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        NativeNeetExamStore.saveApiKey(context, cleaned)
                                        apiKey = cleaned
                                        keyInput = cleaned
                                        keyModalError = ""
                                        showKeyModal = false
                                        val target = pendingSubject ?: activeSubject
                                        if (target != null) {
                                            startSubjectQuizFlow(
                                                subject = target,
                                                keyToUse = cleaned,
                                                forceRefresh = questions.isEmpty()
                                            )
                                        }
                                    }
                                }
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Save & Fetch",
                                color = t.accentText,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    // ==================== 5. 3-DIGIT MATH LOCK MODAL ("VIEW ANSWERS") ====================
    if (showMathLockModal) {
        fun dismissAsLocked() {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            showMathLockModal = false
            answersUnlocked = false
            mathLockNotice = "Try by yourself"
            Toast.makeText(context, "Try by yourself", Toast.LENGTH_SHORT).show()
        }

        fun verifyProduct() {
            val expected = mathFactorA * mathFactorB
            val entered = mathInput.trim().replace(",", "").toIntOrNull()
            if (entered != null && entered == expected) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                showMathLockModal = false
                answersUnlocked = true
                mathLockNotice = ""
                Toast.makeText(
                    context,
                    "Answers Unlocked! Reviewing NCERT explanations",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                dismissAsLocked()
            }
        }

        Dialog(
            onDismissRequest = { dismissAsLocked() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            KashishSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .widthIn(max = 380.dp)
                    .imePadding(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(t.cardSubtle)
                            .border(1.dp, t.cardBorder, RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = t.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Unlock Answer Key",
                        color = t.text,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Solve this 3-digit multiplication to view NCERT answers:",
                        color = t.textSoft,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(t.cardSubtle)
                            .border(1.dp, t.cardBorder, RoundedCornerShape(16.dp))
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$mathFactorA × $mathFactorB = ?",
                            color = t.text,
                            fontSize = 22.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = mathInput,
                        onValueChange = { mathInput = it },
                        placeholder = {
                            Text("Enter exact product", color = t.textSoft.copy(alpha = 0.6f))
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { verifyProduct() }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = t.text,
                            unfocusedTextColor = t.text,
                            focusedBorderColor = t.accent,
                            unfocusedBorderColor = t.cardBorder,
                            focusedContainerColor = t.inputBg,
                            unfocusedContainerColor = t.inputBg
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(t.cardSubtle)
                                .border(1.dp, t.cardBorder, RoundedCornerShape(13.dp))
                                .kashishTouchClickable(pressedScale = 0.96f) {
                                    dismissAsLocked()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cancel",
                                color = t.text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(t.accent)
                                .kashishTouchClickable(pressedScale = 0.96f) {
                                    verifyProduct()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Unlock Answers",
                                color = t.accentText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
