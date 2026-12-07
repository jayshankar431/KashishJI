package com.kashish.world

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.view.WindowManager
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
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
import androidx.compose.ui.window.DialogWindowProvider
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
data class NativeNeetSectionSlice(
    val label: String,
    val topicPrompt: String,
    val startSlot: Int, // 0-based inclusive
    val endSlot: Int    // 0-based exclusive
)

@Immutable
data class NativeNeetChapterSpec(
    val id: String,
    val classLevel: Int, // 11 or 12
    val unit: String,
    val title: String
)

@Immutable
data class NativeNeetSubjectSpec(
    val id: String,
    val title: String,
    val totalQuestions: Int,
    val maxMarks: Int,
    val subtitle: String,
    val icon: ImageVector,
    val gradient: List<Color>,
    val batchSubjects: List<String>,
    val sections: List<NativeNeetSectionSlice>,
    val supportsChapters: Boolean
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

private const val NEET_FIRST_BATCH_SIZE = 6
private const val NEET_PREFETCH_NEXT_SIZE = 5
private const val NEET_NEXT_BATCH_SIZE = 10
private const val PREFS_NAME = "kashish_neet_exam_secure_prefs"
private const val KEY_API_CIPHER = "gemini_api_key_cipher_v1"
private const val KEY_API_PLAIN_FALLBACK = "gemini_api_key_plain_v1"
private const val KEYSTORE_ALIAS = "KashishNeetGeminiKeyAliasV1"
private const val PREFIX_CACHE = "neet_qcache_v1_"
private const val PREFIX_ATTEMPT = "neet_attempt_v1_"
private const val PREFIX_SCORE = "neet_score_v1_"

val NATIVE_PHYSICS_CHAPTERS: List<NativeNeetChapterSpec> = listOf(
    NativeNeetChapterSpec("phy_11_01", 11, "Unit 1", "Units and Measurements"),
    NativeNeetChapterSpec("phy_11_02", 11, "Unit 2", "Motion in a Straight Line"),
    NativeNeetChapterSpec("phy_11_03", 11, "Unit 2", "Motion in a Plane"),
    NativeNeetChapterSpec("phy_11_04", 11, "Unit 3", "Laws of Motion"),
    NativeNeetChapterSpec("phy_11_05", 11, "Unit 4", "Work, Energy and Power"),
    NativeNeetChapterSpec("phy_11_06", 11, "Unit 5", "System of Particles and Rotational Motion"),
    NativeNeetChapterSpec("phy_11_07", 11, "Unit 6", "Gravitation"),
    NativeNeetChapterSpec("phy_11_08", 11, "Unit 7", "Mechanical Properties of Solids"),
    NativeNeetChapterSpec("phy_11_09", 11, "Unit 7", "Mechanical Properties of Fluids"),
    NativeNeetChapterSpec("phy_11_10", 11, "Unit 7", "Thermal Properties of Matter"),
    NativeNeetChapterSpec("phy_11_11", 11, "Unit 8", "Thermodynamics"),
    NativeNeetChapterSpec("phy_11_12", 11, "Unit 9", "Kinetic Theory of Gases"),
    NativeNeetChapterSpec("phy_11_13", 11, "Unit 10", "Oscillations"),
    NativeNeetChapterSpec("phy_11_14", 11, "Unit 10", "Waves"),
    NativeNeetChapterSpec("phy_12_01", 12, "Unit 11", "Electric Charges and Fields"),
    NativeNeetChapterSpec("phy_12_02", 12, "Unit 11", "Electrostatic Potential and Capacitance"),
    NativeNeetChapterSpec("phy_12_03", 12, "Unit 12", "Current Electricity"),
    NativeNeetChapterSpec("phy_12_04", 12, "Unit 13", "Moving Charges and Magnetism"),
    NativeNeetChapterSpec("phy_12_05", 12, "Unit 13", "Magnetism and Matter"),
    NativeNeetChapterSpec("phy_12_06", 12, "Unit 14", "Electromagnetic Induction"),
    NativeNeetChapterSpec("phy_12_07", 12, "Unit 14", "Alternating Current"),
    NativeNeetChapterSpec("phy_12_08", 12, "Unit 15", "Electromagnetic Waves"),
    NativeNeetChapterSpec("phy_12_09", 12, "Unit 16", "Ray Optics and Optical Instruments"),
    NativeNeetChapterSpec("phy_12_10", 12, "Unit 16", "Wave Optics"),
    NativeNeetChapterSpec("phy_12_11", 12, "Unit 17", "Dual Nature of Radiation and Matter"),
    NativeNeetChapterSpec("phy_12_12", 12, "Unit 18", "Atoms"),
    NativeNeetChapterSpec("phy_12_13", 12, "Unit 18", "Nuclei"),
    NativeNeetChapterSpec("phy_12_14", 12, "Unit 19", "Semiconductor Electronics")
)

val NATIVE_CHEMISTRY_CHAPTERS: List<NativeNeetChapterSpec> = listOf(
    NativeNeetChapterSpec("chem_11_01", 11, "Physical", "Some Basic Concepts of Chemistry"),
    NativeNeetChapterSpec("chem_11_02", 11, "Physical", "Structure of Atom"),
    NativeNeetChapterSpec("chem_11_03", 11, "Inorganic", "Classification of Elements and Periodicity in Properties"),
    NativeNeetChapterSpec("chem_11_04", 11, "Inorganic", "Chemical Bonding and Molecular Structure"),
    NativeNeetChapterSpec("chem_11_05", 11, "Physical", "Chemical Thermodynamics"),
    NativeNeetChapterSpec("chem_11_06", 11, "Physical", "Equilibrium (Chemical & Ionic)"),
    NativeNeetChapterSpec("chem_11_07", 11, "Physical", "Redox Reactions"),
    NativeNeetChapterSpec("chem_11_08", 11, "Inorganic", "p-Block Elements (Group 13 & 14)"),
    NativeNeetChapterSpec("chem_11_09", 11, "Organic", "Organic Chemistry: Some Basic Principles and Techniques (GOC)"),
    NativeNeetChapterSpec("chem_11_10", 11, "Organic", "Hydrocarbons"),
    NativeNeetChapterSpec("chem_12_01", 12, "Physical", "Solutions"),
    NativeNeetChapterSpec("chem_12_02", 12, "Physical", "Electrochemistry"),
    NativeNeetChapterSpec("chem_12_03", 12, "Physical", "Chemical Kinetics"),
    NativeNeetChapterSpec("chem_12_04", 12, "Inorganic", "p-Block Elements (Group 15 to 18)"),
    NativeNeetChapterSpec("chem_12_05", 12, "Inorganic", "d- and f-Block Elements"),
    NativeNeetChapterSpec("chem_12_06", 12, "Inorganic", "Coordination Compounds"),
    NativeNeetChapterSpec("chem_12_07", 12, "Organic", "Haloalkanes and Haloarenes"),
    NativeNeetChapterSpec("chem_12_08", 12, "Organic", "Alcohols, Phenols and Ethers"),
    NativeNeetChapterSpec("chem_12_09", 12, "Organic", "Aldehydes, Ketones and Carboxylic Acids"),
    NativeNeetChapterSpec("chem_12_10", 12, "Organic", "Organic Compounds Containing Nitrogen (Amines)"),
    NativeNeetChapterSpec("chem_12_11", 12, "Organic", "Biomolecules")
)

val NATIVE_BOTANY_CHAPTERS: List<NativeNeetChapterSpec> = listOf(
    NativeNeetChapterSpec("bot_11_01", 11, "Diversity", "The Living World"),
    NativeNeetChapterSpec("bot_11_02", 11, "Diversity", "Biological Classification"),
    NativeNeetChapterSpec("bot_11_03", 11, "Diversity", "Plant Kingdom"),
    NativeNeetChapterSpec("bot_11_04", 11, "Organization", "Morphology of Flowering Plants"),
    NativeNeetChapterSpec("bot_11_05", 11, "Organization", "Anatomy of Flowering Plants"),
    NativeNeetChapterSpec("bot_11_06", 11, "Cell Biology", "Cell: The Unit of Life"),
    NativeNeetChapterSpec("bot_11_07", 11, "Cell Biology", "Cell Cycle and Cell Division"),
    NativeNeetChapterSpec("bot_11_08", 11, "Plant Physiology", "Photosynthesis in Higher Plants"),
    NativeNeetChapterSpec("bot_11_09", 11, "Plant Physiology", "Respiration in Plants"),
    NativeNeetChapterSpec("bot_11_10", 11, "Plant Physiology", "Plant Growth and Development"),
    NativeNeetChapterSpec("bot_12_01", 12, "Reproduction", "Sexual Reproduction in Flowering Plants"),
    NativeNeetChapterSpec("bot_12_02", 12, "Genetics", "Principles of Inheritance and Variation"),
    NativeNeetChapterSpec("bot_12_03", 12, "Genetics", "Molecular Basis of Inheritance"),
    NativeNeetChapterSpec("bot_12_04", 12, "Biology & Welfare", "Microbes in Human Welfare"),
    NativeNeetChapterSpec("bot_12_05", 12, "Ecology", "Organisms and Populations"),
    NativeNeetChapterSpec("bot_12_06", 12, "Ecology", "Ecosystem"),
    NativeNeetChapterSpec("bot_12_07", 12, "Ecology", "Biodiversity and Conservation")
)

val NATIVE_ZOOLOGY_CHAPTERS: List<NativeNeetChapterSpec> = listOf(
    NativeNeetChapterSpec("zoo_11_01", 11, "Diversity", "Animal Kingdom"),
    NativeNeetChapterSpec("zoo_11_02", 11, "Organization", "Structural Organisation in Animals"),
    NativeNeetChapterSpec("zoo_11_03", 11, "Cell Biology", "Biomolecules"),
    NativeNeetChapterSpec("zoo_11_04", 11, "Human Physiology", "Breathing and Exchange of Gases"),
    NativeNeetChapterSpec("zoo_11_05", 11, "Human Physiology", "Body Fluids and Circulation"),
    NativeNeetChapterSpec("zoo_11_06", 11, "Human Physiology", "Excretory Products and their Elimination"),
    NativeNeetChapterSpec("zoo_11_07", 11, "Human Physiology", "Locomotion and Movement"),
    NativeNeetChapterSpec("zoo_11_08", 11, "Human Physiology", "Neural Control and Coordination"),
    NativeNeetChapterSpec("zoo_11_09", 11, "Human Physiology", "Chemical Coordination and Integration"),
    NativeNeetChapterSpec("zoo_12_01", 12, "Reproduction", "Human Reproduction"),
    NativeNeetChapterSpec("zoo_12_02", 12, "Reproduction", "Reproductive Health"),
    NativeNeetChapterSpec("zoo_12_03", 12, "Evolution", "Evolution"),
    NativeNeetChapterSpec("zoo_12_04", 12, "Biology & Welfare", "Human Health and Disease"),
    NativeNeetChapterSpec("zoo_12_05", 12, "Biotechnology", "Biotechnology: Principles and Processes"),
    NativeNeetChapterSpec("zoo_12_06", 12, "Biotechnology", "Biotechnology and its Applications")
)

fun getNativeChaptersForSubject(subjectId: String): List<NativeNeetChapterSpec> = when (subjectId) {
    "physics" -> NATIVE_PHYSICS_CHAPTERS
    "chemistry" -> NATIVE_CHEMISTRY_CHAPTERS
    "botany" -> NATIVE_BOTANY_CHAPTERS
    "zoology" -> NATIVE_ZOOLOGY_CHAPTERS
    "complete_biology" -> NATIVE_BOTANY_CHAPTERS + NATIVE_ZOOLOGY_CHAPTERS
    else -> emptyList()
}

val NATIVE_NEET_SUBJECTS: List<NativeNeetSubjectSpec> = listOf(
    NativeNeetSubjectSpec(
        id = "physics",
        title = "Physics",
        totalQuestions = 45,
        maxMarks = 180,
        subtitle = "Class 11 & 12 NCERT Mechanics, Electrodynamics, Optics & Modern Physics",
        icon = Icons.Rounded.AutoAwesome,
        gradient = listOf(Color(0xFF3B82F6), Color(0xFF2563EB)),
        batchSubjects = listOf("Physics", "Physics", "Physics"),
        sections = listOf(
            NativeNeetSectionSlice("Physics", "Physics (NCERT Class 11 & 12)", 0, 45)
        ),
        supportsChapters = true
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
        ),
        sections = listOf(
            NativeNeetSectionSlice("Chemistry", "Physical, Organic & Inorganic Chemistry (NCERT Class 11 & 12)", 0, 45)
        ),
        supportsChapters = true
    ),
    NativeNeetSubjectSpec(
        id = "botany",
        title = "Botany",
        totalQuestions = 45,
        maxMarks = 180,
        subtitle = "Plant Diversity, Cell Biology, Plant Physiology, Genetics & Ecology",
        icon = Icons.Rounded.Eco,
        gradient = listOf(Color(0xFF10B981), Color(0xFF059669)),
        batchSubjects = listOf("Botany", "Botany", "Botany"),
        sections = listOf(
            NativeNeetSectionSlice("Botany", "Botany (NCERT Class 11 & 12)", 0, 45)
        ),
        supportsChapters = true
    ),
    NativeNeetSubjectSpec(
        id = "zoology",
        title = "Zoology",
        totalQuestions = 45,
        maxMarks = 180,
        subtitle = "Animal Kingdom, Human Physiology, Reproduction, Evolution & Biotechnology",
        icon = Icons.Rounded.Favorite,
        gradient = listOf(Color(0xFFEC4899), Color(0xFFE11D48)),
        batchSubjects = listOf("Zoology", "Zoology", "Zoology"),
        sections = listOf(
            NativeNeetSectionSlice("Zoology", "Zoology (NCERT Class 11 & 12)", 0, 45)
        ),
        supportsChapters = true
    ),
    NativeNeetSubjectSpec(
        id = "complete_biology",
        title = "Complete Biology",
        totalQuestions = 90,
        maxMarks = 360,
        subtitle = "Full 90-question NEET Biology paper combining Botany (45) & Zoology (45)",
        icon = Icons.Rounded.Biotech,
        gradient = listOf(Color(0xFF8B5CF6), Color(0xFF6366F1)),
        batchSubjects = listOf("Botany", "Botany", "Botany", "Zoology", "Zoology", "Zoology"),
        sections = listOf(
            NativeNeetSectionSlice("Botany", "Botany (NCERT Class 11 & 12 Biology)", 0, 45),
            NativeNeetSectionSlice("Zoology", "Zoology (NCERT Class 11 & 12 Biology)", 45, 90)
        ),
        supportsChapters = true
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
        ),
        sections = listOf(
            NativeNeetSectionSlice("Physics", "Physics (NCERT Class 11 & 12)", 0, 45),
            NativeNeetSectionSlice("Chemistry", "Chemistry (NCERT Class 11 & 12)", 45, 90),
            NativeNeetSectionSlice("Botany", "Botany (NCERT Class 11 & 12)", 90, 135),
            NativeNeetSectionSlice("Zoology", "Zoology (NCERT Class 11 & 12)", 135, 180)
        ),
        supportsChapters = false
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

    fun buildScopeKey(subjectId: String, chapterId: String? = null): String {
        return if (!chapterId.isNullOrBlank()) "${subjectId}__${chapterId}" else subjectId
    }

    fun loadCachedQuestionSlots(context: Context, scopeKey: String): Map<Int, NativeNeetQuestion> {
        val raw = prefs(context).getString("$PREFIX_CACHE$scopeKey", null) ?: return emptyMap()
        return try {
            val map = LinkedHashMap<Int, NativeNeetQuestion>()
            val trimmed = raw.trim()
            if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                val slotsObj = root.optJSONObject("slots") ?: root
                val keys = slotsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val slotIdx = k.toIntOrNull() ?: continue
                    val obj = slotsObj.optJSONObject(k) ?: continue
                    val qText = obj.optString("question", "").trim()
                    val optsArr = obj.optJSONArray("options") ?: continue
                    if (qText.isEmpty() || optsArr.length() < 4) continue
                    val opts = listOf(
                        optsArr.optString(0, ""),
                        optsArr.optString(1, ""),
                        optsArr.optString(2, ""),
                        optsArr.optString(3, "")
                    )
                    map[slotIdx] = NativeNeetQuestion(
                        id = slotIdx + 1,
                        question = qText,
                        options = opts,
                        correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                        explanation = obj.optString(
                            "explanation",
                            "Based on NCERT Class 11 & 12 rationalised syllabus."
                        ),
                        subjectTag = obj.optString("subjectTag", "")
                    )
                }
            } else {
                val arr = JSONArray(trimmed)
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
                    val qId = obj.optInt("id", i + 1)
                    val slotIdx = (qId - 1).coerceAtLeast(0)
                    map[slotIdx] = NativeNeetQuestion(
                        id = slotIdx + 1,
                        question = qText,
                        options = opts,
                        correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                        explanation = obj.optString(
                            "explanation",
                            "Based on NCERT Class 11 & 12 rationalised syllabus."
                        ),
                        subjectTag = obj.optString("subjectTag", "")
                    )
                }
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun loadCachedQuestions(context: Context, scopeKey: String): List<NativeNeetQuestion> {
        return loadCachedQuestionSlots(context, scopeKey)
            .entries
            .sortedBy { it.key }
            .map { it.value }
    }

    fun saveCachedQuestionSlots(
        context: Context,
        scopeKey: String,
        slots: Map<Int, NativeNeetQuestion>
    ) {
        try {
            val slotsObj = JSONObject()
            for ((slotIdx, q) in slots) {
                val obj = JSONObject()
                obj.put("id", slotIdx + 1)
                obj.put("question", q.question)
                val optsArr = JSONArray()
                q.options.forEach { optsArr.put(it) }
                obj.put("options", optsArr)
                obj.put("correctIndex", q.correctIndex)
                obj.put("explanation", q.explanation)
                obj.put("subjectTag", q.subjectTag)
                slotsObj.put(slotIdx.toString(), obj)
            }
            val root = JSONObject().apply {
                put("slots", slotsObj)
                put("updatedAt", System.currentTimeMillis())
            }
            prefs(context).edit().putString("$PREFIX_CACHE$scopeKey", root.toString()).apply()
        } catch (_: Exception) {}
    }

    fun clearCache(context: Context, scopeKey: String? = null) {
        val sp = prefs(context)
        val editor = sp.edit()
        if (scopeKey != null) {
            editor.remove("$PREFIX_CACHE$scopeKey")
            editor.remove("$PREFIX_ATTEMPT$scopeKey")
        } else {
            sp.all.keys.forEach { k ->
                if (k.startsWith(PREFIX_CACHE) || k.startsWith(PREFIX_ATTEMPT)) {
                    editor.remove(k)
                }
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
    sectionTag: String,
    batchIndex: Int,
    totalBatches: Int,
    count: Int,
    startId: Int,
    avoidSamples: List<String>,
    freshNonce: String = ""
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
            avoidSamples.takeLast(14).map { it.take(100) }.joinToString("\n- ")
    } else ""

    val nonceHint = if (freshNonce.isNotBlank()) {
        " Fresh paper variation seed: $freshNonce (pick fresh NCERT sub-topics, values, and angles not used in earlier sets)."
    } else ""

    val userPrompt =
        "Generate batch ${batchIndex + 1} of $totalBatches containing exactly $count unique, high-yield NTA NEET UG compulsory MCQs for $subjectLabel strictly from NCERT Class 11 & 12 rationalised syllabus. " +
            "Include conceptual, statement-based, assertion-reason, and numerical questions matching the latest NTA NEET UG difficulty. " +
            "Use plain Unicode characters (Δ, θ, λ, α, β, μ, Ω, π, →, ×, ², ³) instead of LaTeX backslashes. " +
            "Start question \"id\" from $startId. Each item MUST have exactly 4 clear options (without A/B/C/D prefixes), a 0-based \"correctIndex\" (0, 1, 2, or 3), and a brief 1-sentence NCERT reference \"explanation\"." +
            nonceHint +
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
                return@withContext parseGeminiNeetQuestionsJson(rawJsonOut, startId, sectionTag)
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

    // Chapter-wise & Class 11/12 filter state
    var chapterPickerSubject by remember { mutableStateOf<NativeNeetSubjectSpec?>(null) }
    var chapterClassFilter by remember { mutableStateOf("ALL") } // "ALL", "11", "12"
    var pendingChapter by remember { mutableStateOf<NativeNeetChapterSpec?>(null) }
    var activeChapter by remember { mutableStateOf<NativeNeetChapterSpec?>(null) }

    // Sparse slot-based question map (0-based slot index -> NativeNeetQuestion)
    var questionMap by remember { mutableStateOf<Map<Int, NativeNeetQuestion>>(emptyMap()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var answers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var justLockedOption by remember { mutableStateOf<Int?>(null) }
    var slideForward by remember { mutableStateOf(true) }

    var isFetchingInitial by remember { mutableStateOf(false) }
    var isFetchingBackground by remember { mutableStateOf(false) }
    var fetchErrorMsg by remember { mutableStateOf<String?>(null) }
    var fetchErrorInvalidKey by remember { mutableStateOf(false) }

    var refreshTick by remember { mutableIntStateOf(0) }
    var autoLoadTick by remember { mutableIntStateOf(0) }
    var freshNonce by remember { mutableStateOf("") }
    var freshAvoidStems by remember { mutableStateOf<List<String>>(emptyList()) }

    // 3-Digit Math Lock state
    var showMathLockModal by remember { mutableStateOf(false) }
    var mathFactorA by remember { mutableIntStateOf(418) }
    var mathFactorB by remember { mutableIntStateOf(673) }
    var mathInput by remember { mutableStateOf("") }
    var answersUnlocked by remember { mutableStateOf(false) }
    var mathLockNotice by remember { mutableStateOf("") }

    var activeFetchJob by remember { mutableStateOf<Job?>(null) }
    var autoAdvanceJob by remember { mutableStateOf<Job?>(null) }

    val loadedCount = questionMap.size
    val orderedLoadedQuestions = remember(questionMap) {
        questionMap.entries.sortedBy { it.key }.map { it.value }
    }

    fun cancelJobs() {
        activeFetchJob?.cancel()
        activeFetchJob = null
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
        isFetchingInitial = false
        isFetchingBackground = false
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

    fun findSectionForSlot(
        subject: NativeNeetSubjectSpec,
        slotIndex: Int
    ): NativeNeetSectionSlice {
        return subject.sections.firstOrNull { slotIndex >= it.startSlot && slotIndex < it.endSlot }
            ?: subject.sections.first()
    }

    fun getContinuousUnloadedRange(
        slots: Map<Int, NativeNeetQuestion>,
        startSlot: Int,
        sectionEndSlot: Int,
        maxCount: Int
    ): Pair<Int, Int>? {
        var firstMissing = -1
        for (s in startSlot until sectionEndSlot) {
            if (!slots.containsKey(s)) {
                firstMissing = s
                break
            }
        }
        if (firstMissing == -1) return null
        var count = 0
        for (s in firstMissing until minOf(sectionEndSlot, firstMissing + maxCount)) {
            if (!slots.containsKey(s)) {
                count += 1
            } else {
                break
            }
        }
        return if (count > 0) Pair(firstMissing, count) else null
    }

    fun startSubjectQuizFlow(
        subject: NativeNeetSubjectSpec,
        keyToUse: String,
        forceRefresh: Boolean,
        chapter: NativeNeetChapterSpec? = activeChapter
    ) {
        cancelJobs()
        activeSubject = subject
        pendingSubject = subject
        activeChapter = chapter
        pendingChapter = chapter
        fetchErrorMsg = null
        fetchErrorInvalidKey = false
        answersUnlocked = false
        mathLockNotice = ""
        justLockedOption = null

        val scopeKey = NativeNeetExamStore.buildScopeKey(subject.id, chapter?.id)

        if (forceRefresh) {
            val prevStems = questionMap.values.map { it.question }
            freshAvoidStems = if (prevStems.isNotEmpty()) {
                prevStems.takeLast(30)
            } else {
                NativeNeetExamStore.loadCachedQuestions(context, scopeKey).map { it.question }.takeLast(30)
            }
            freshNonce = "${System.currentTimeMillis().toString(36)}-${Random.nextInt(1000, 9999)}"
            NativeNeetExamStore.clearCache(context, scopeKey)
            refreshTick += 1
        } else {
            freshNonce = ""
        }

        val cachedSlots = if (!forceRefresh) {
            NativeNeetExamStore.loadCachedQuestionSlots(context, scopeKey)
        } else emptyMap()

        val savedAttempt = if (!forceRefresh) {
            NativeNeetExamStore.loadAttempt(context, scopeKey)
        } else null

        if (cachedSlots.isNotEmpty()) {
            questionMap = cachedSlots
            val restoredAnswers = savedAttempt?.answers ?: emptyMap()
            val maxIdx = (subject.totalQuestions - 1).coerceAtLeast(0)
            val restoredIdx = savedAttempt?.currentIndex?.coerceIn(0, maxIdx) ?: 0
            answers = restoredAnswers
            currentIndex = restoredIdx
            slideForward = true
            viewMode = NativeExamViewMode.QUIZ
            isFetchingInitial = !cachedSlots.containsKey(restoredIdx)
            autoLoadTick += 1
            return
        }

        // Fresh fast start (first 6 questions load in ~2-3s, then all sections & lookahead auto-load)
        questionMap = emptyMap()
        answers = emptyMap()
        currentIndex = 0
        slideForward = true
        viewMode = NativeExamViewMode.QUIZ
        isFetchingInitial = true
        isFetchingBackground = false
        autoLoadTick += 1

        NativeCloudActions.logActivityAsync(
            context,
            buildString {
                append("Started NEET ${subject.title}")
                if (chapter != null) append(" (${chapter.title})")
                append(" preparation 📚")
            },
            "game"
        )
    }

    // Reactive Lookahead & All-Section Prefetcher:
    // 1. Loads currentIndex slot immediately if unloaded (fast 6-question starter batch).
    // 2. Prefetches the first 6 starter questions for EVERY section in multi-section tests (Complete Biology / Full Mock).
    // 3. Lookahead: When user reaches within 16 questions of an unloaded slot (e.g., Q25-30 of 45), automatically fetches next 10 questions.
    // 4. Continues background filling remaining slots until all 45 / 90 / 180 questions are loaded.
    LaunchedEffect(
        viewMode,
        activeSubject?.id,
        activeChapter?.id,
        currentIndex,
        autoLoadTick,
        fetchErrorMsg
    ) {
        val subj = activeSubject ?: return@LaunchedEffect
        if (viewMode != NativeExamViewMode.QUIZ) return@LaunchedEffect
        if (fetchErrorMsg != null) return@LaunchedEffect
        if (activeFetchJob?.isActive == true) return@LaunchedEffect

        val keyToUse = apiKey.ifEmpty { NativeNeetExamStore.getApiKey(context) }
        if (keyToUse.isEmpty()) return@LaunchedEffect

        val currentSlots = questionMap
        if (currentSlots.size >= subj.totalQuestions) {
            isFetchingInitial = false
            isFetchingBackground = false
            return@LaunchedEffect
        }

        val currentSec = findSectionForSlot(subj, currentIndex)
        var targetSection: NativeNeetSectionSlice? = null
        var targetRange: Pair<Int, Int>? = null
        var isForegroundWait = false

        // Priority 1: Current slot is unloaded -> fetch fast 6-question batch immediately
        if (!currentSlots.containsKey(currentIndex)) {
            val range = getContinuousUnloadedRange(
                slots = currentSlots,
                startSlot = currentIndex,
                sectionEndSlot = currentSec.endSlot,
                maxCount = NEET_FIRST_BATCH_SIZE
            )
            if (range != null) {
                targetSection = currentSec
                targetRange = range
                isForegroundWait = true
            }
        }

        // Priority 1.5: 'Pre-fetch Next' mechanism -> cache the next 5 questions ahead of currentIndex as user answers
        if (targetRange == null) {
            val nextFiveStart = currentIndex + 1
            val nextFiveEnd = minOf(currentSec.endSlot, nextFiveStart + NEET_PREFETCH_NEXT_SIZE)
            var missingInNextFive = false
            for (s in nextFiveStart until nextFiveEnd) {
                if (!currentSlots.containsKey(s)) {
                    missingInNextFive = true
                    break
                }
            }
            if (missingInNextFive) {
                val range = getContinuousUnloadedRange(
                    slots = currentSlots,
                    startSlot = nextFiveStart,
                    sectionEndSlot = currentSec.endSlot,
                    maxCount = NEET_PREFETCH_NEXT_SIZE
                )
                if (range != null) {
                    targetSection = currentSec
                    targetRange = range
                }
            }
        }

        // Priority 2: Ensure EVERY section in multi-section tests has its first 6 starter questions ready
        if (targetRange == null && subj.sections.size > 1) {
            for (sec in subj.sections) {
                var secLoaded = 0
                for (s in sec.startSlot until minOf(sec.endSlot, sec.startSlot + NEET_FIRST_BATCH_SIZE)) {
                    if (currentSlots.containsKey(s)) secLoaded += 1
                }
                if (secLoaded < NEET_FIRST_BATCH_SIZE) {
                    val range = getContinuousUnloadedRange(
                        slots = currentSlots,
                        startSlot = sec.startSlot,
                        sectionEndSlot = sec.endSlot,
                        maxCount = NEET_FIRST_BATCH_SIZE
                    )
                    if (range != null) {
                        targetSection = sec
                        targetRange = range
                        break
                    }
                }
            }
        }

        // Priority 3: Lookahead in current section (e.g., user reaches Q25-30 of 45 -> auto-load next 10 Qs)
        if (targetRange == null) {
            val lookaheadWindow = 16
            val lookaheadEnd = minOf(currentSec.endSlot, currentIndex + lookaheadWindow)
            var needsLookahead = false
            for (s in currentIndex until lookaheadEnd) {
                if (!currentSlots.containsKey(s)) {
                    needsLookahead = true
                    break
                }
            }
            if (needsLookahead) {
                val range = getContinuousUnloadedRange(
                    slots = currentSlots,
                    startSlot = currentSec.startSlot,
                    sectionEndSlot = currentSec.endSlot,
                    maxCount = NEET_NEXT_BATCH_SIZE
                )
                if (range != null) {
                    targetSection = currentSec
                    targetRange = range
                }
            }
        }

        // Priority 4: Fill remaining slots in current section, then across all other sections
        if (targetRange == null) {
            val orderedSections = listOf(currentSec) + subj.sections.filter { it.startSlot != currentSec.startSlot }
            for (sec in orderedSections) {
                val range = getContinuousUnloadedRange(
                    slots = currentSlots,
                    startSlot = sec.startSlot,
                    sectionEndSlot = sec.endSlot,
                    maxCount = NEET_NEXT_BATCH_SIZE
                )
                if (range != null) {
                    targetSection = sec
                    targetRange = range
                    break
                }
            }
        }

        val chosenSec = targetSection ?: return@LaunchedEffect
        val (slotStart, batchCount) = targetRange ?: return@LaunchedEffect

        if (isForegroundWait) {
            isFetchingInitial = true
        } else {
            isFetchingBackground = true
        }

        val chap = activeChapter
        val scopeKey = NativeNeetExamStore.buildScopeKey(subj.id, chap?.id)
        val topicLabel = if (chap != null) {
            "${subj.title} — NCERT Class ${chap.classLevel} Chapter: \"${chap.title}\" (${chap.unit})"
        } else {
            chosenSec.topicPrompt
        }
        val tagLabel = if (chap != null) {
            "Class ${chap.classLevel} · ${chap.title}"
        } else {
            chosenSec.label
        }

        activeFetchJob = scope.launch {
            try {
                if (!isForegroundWait && currentSlots.isNotEmpty()) {
                    delay(320L)
                }
                ensureActive()

                val existingStems = (questionMap.values.map { it.question } + freshAvoidStems).distinct()
                val totalBatchesEstimate =
                    ((subj.totalQuestions + NEET_NEXT_BATCH_SIZE - 1) / NEET_NEXT_BATCH_SIZE).coerceAtLeast(1)
                val batchIndexEstimate = (slotStart / NEET_NEXT_BATCH_SIZE).coerceAtLeast(0)

                val fetched = fetchNeetBatchFromGeminiRest(
                    apiKey = keyToUse,
                    subjectLabel = topicLabel,
                    sectionTag = tagLabel,
                    batchIndex = batchIndexEstimate,
                    totalBatches = totalBatchesEstimate,
                    count = batchCount,
                    startId = slotStart + 1,
                    avoidSamples = existingStems,
                    freshNonce = freshNonce
                )
                ensureActive()

                val updatedMap = LinkedHashMap<Int, NativeNeetQuestion>(questionMap)
                fetched.forEachIndexed { idx, item ->
                    val slotIdx = slotStart + idx
                    if (slotIdx < chosenSec.endSlot && slotIdx < subj.totalQuestions) {
                        updatedMap[slotIdx] = item.copy(
                            id = slotIdx + 1,
                            subjectTag = tagLabel
                        )
                    }
                }

                questionMap = updatedMap
                NativeNeetExamStore.saveCachedQuestionSlots(context, scopeKey, updatedMap)
                if (updatedMap.size <= NEET_FIRST_BATCH_SIZE && answers.isEmpty()) {
                    NativeNeetExamStore.saveAttempt(context, scopeKey, currentIndex, answers)
                }
                isFetchingInitial = false
                isFetchingBackground = false
                refreshTick += 1
                autoLoadTick += 1
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: GeminiApiBatchException) {
                isFetchingInitial = false
                isFetchingBackground = false
                if (questionMap.isEmpty() || !questionMap.containsKey(currentIndex)) {
                    fetchErrorInvalidKey = e.isInvalidKey
                    fetchErrorMsg = if (e.isInvalidKey) {
                        e.message ?: "Invalid or unauthorized Gemini API key (400/403). Please update your API key."
                    } else {
                        e.message ?: "Unable to fetch NEET questions."
                    }
                }
            } catch (e: Exception) {
                isFetchingInitial = false
                isFetchingBackground = false
                if (questionMap.isEmpty() || !questionMap.containsKey(currentIndex)) {
                    fetchErrorInvalidKey = false
                    fetchErrorMsg =
                        e.message ?: "Network error while fetching NEET questions. Please try again."
                }
            } finally {
                activeFetchJob = null
            }
        }
    }

    fun finishAndShowResults(finalAnswers: Map<Int, Int> = answers) {
        val subj = activeSubject ?: return
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
        activeFetchJob?.cancel()
        activeFetchJob = null
        isFetchingInitial = false
        isFetchingBackground = false

        var correct = 0
        var wrong = 0
        orderedLoadedQuestions.forEach { q ->
            val chosen = finalAnswers[q.id]
            if (chosen != null) {
                if (chosen == q.correctIndex) correct += 1 else wrong += 1
            }
        }
        val attempted = correct + wrong
        val totalTarget = maxOf(subj.totalQuestions, loadedCount)
        val skipped = (totalTarget - attempted).coerceAtLeast(0)
        val finalScore = (correct * 4) - (wrong * 1)

        val scopeKey = NativeNeetExamStore.buildScopeKey(subj.id, activeChapter?.id)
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
        NativeNeetExamStore.clearAttempt(context, scopeKey)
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
        fetchErrorMsg = null
        slideForward = forward
        currentIndex = targetIndex
        val scopeKey = NativeNeetExamStore.buildScopeKey(subj.id, activeChapter?.id)
        NativeNeetExamStore.saveAttempt(context, scopeKey, targetIndex, answers)
    }

    fun handleSelectOption(optIdx: Int) {
        val subj = activeSubject ?: return
        val q = questionMap[currentIndex] ?: return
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
        val scopeKey = NativeNeetExamStore.buildScopeKey(subj.id, activeChapter?.id)
        NativeNeetExamStore.saveAttempt(
            context,
            scopeKey,
            if (isLastTarget) currentIndex else nextIdx,
            updated
        )

        // Trigger 'Pre-fetch Next' for the next 5 questions as the user answers
        if (!isLastTarget) {
            autoLoadTick += 1
        }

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
                .then(
                    if (chapterPickerSubject != null) {
                        Modifier.blur(26.dp, BlurredEdgeTreatment.Unbounded)
                    } else {
                        Modifier
                    }
                )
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
                                        val chapters = getNativeChaptersForSubject(subject.id)
                                        if (subject.supportsChapters && chapters.isNotEmpty()) {
                                            chapterPickerSubject = subject
                                            chapterClassFilter = "ALL"
                                        } else {
                                            pendingChapter = null
                                            activeChapter = null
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
                                                    forceRefresh = false,
                                                    chapter = null
                                                )
                                            }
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

                                        val subjectChapterCount = remember(subject.id) {
                                            getNativeChaptersForSubject(subject.id).size
                                        }
                                        val activeAnswered = attemptState?.answers?.size ?: 0
                                        if (subjectChapterCount > 0 || activeAnswered > 0 || cachedCount > 0 || latestScore != null) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            val metaParts = buildList {
                                                if (subjectChapterCount > 0) {
                                                    add("$subjectChapterCount NCERT Chapters (Class 11 & 12)")
                                                }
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
                    val currentQ = questionMap[currentIndex]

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
                                        text = buildString {
                                            append(subj.title)
                                            activeChapter?.let { ch ->
                                                append(" · Class ${ch.classLevel}: ${ch.title}")
                                            }
                                            append(" ($loadedCount/$totalTarget ready)")
                                        },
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
                                                pendingChapter = activeChapter
                                                keyInput = ""
                                                keyModalError = ""
                                                showKeyModal = true
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    "Fetching brand-new ${subj.title} NEET questions...",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                startSubjectQuizFlow(
                                                    subject = subj,
                                                    keyToUse = savedKey,
                                                    forceRefresh = true,
                                                    chapter = activeChapter
                                                )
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

                    // Multi-Section Switcher Bar (Complete Biology: Botany/Zoology; Full Mock: Physics/Chemistry/Botany/Zoology)
                    if (subj.sections.size > 1 && activeChapter == null) {
                        val sectionScroll = rememberScrollState()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(sectionScroll),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            subj.sections.forEach { sec ->
                                val isCurrentSec =
                                    currentIndex >= sec.startSlot && currentIndex < sec.endSlot
                                var secLoadedCount = 0
                                for (s in sec.startSlot until sec.endSlot) {
                                    if (questionMap.containsKey(s)) secLoadedCount += 1
                                }
                                val secTotal = sec.endSlot - sec.startSlot
                                Box(
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (isCurrentSec) t.accent else t.cardSubtle)
                                        .border(
                                            1.dp,
                                            if (isCurrentSec) t.accent else t.cardBorder,
                                            RoundedCornerShape(11.dp)
                                        )
                                        .kashishTouchClickable(pressedScale = 0.95f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            navigateToQuestion(
                                                targetIndex = sec.startSlot,
                                                forward = sec.startSlot >= currentIndex
                                            )
                                        }
                                        .padding(horizontal = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${sec.label} ($secLoadedCount/$secTotal)",
                                        color = if (isCurrentSec) t.accentText else t.text,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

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
                        if (fetchErrorMsg != null && currentQ == null) {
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
                                                    pendingChapter = activeChapter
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
                                                        pendingChapter = activeChapter
                                                        showKeyModal = true
                                                    } else {
                                                        fetchErrorMsg = null
                                                        autoLoadTick += 1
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
                                        text = buildString {
                                            append("Preparing ${subj.title}")
                                            activeChapter?.let { append(" · ${it.title}") }
                                            append("...")
                                        },
                                        color = t.text,
                                        fontSize = 17.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (loadedCount > 0) {
                                            "Auto-loading Question ${currentIndex + 1} ($loadedCount/$totalTarget ready)..."
                                        } else {
                                            "Fast-loading first $NEET_FIRST_BATCH_SIZE strict NCERT Class 11 & 12 MCQs (remaining questions & sections load automatically in background)..."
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
                                val q = questionMap[idx] ?: currentQ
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

                                                val secForIdx = findSectionForSlot(subj, idx)
                                                val next5Start = idx + 1
                                                val next5End = minOf(secForIdx.endSlot, next5Start + NEET_PREFETCH_NEXT_SIZE)
                                                val targetNext5 = (next5End - next5Start).coerceAtLeast(0)
                                                var cachedNext5 = 0
                                                for (s in next5Start until next5End) {
                                                    if (questionMap.containsKey(s)) cachedNext5 += 1
                                                }

                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = "${answers.size} attempted · $loadedCount/$totalTarget cached",
                                                        color = t.textSoft,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    if (targetNext5 > 0) {
                                                        val allNext5Ready = cachedNext5 >= targetNext5
                                                        Text(
                                                            text = when {
                                                                isFetchingBackground -> "Pre-fetching next $NEET_PREFETCH_NEXT_SIZE Qs..."
                                                                allNext5Ready -> "Next $targetNext5 Qs cached offline ✓"
                                                                else -> "Pre-fetch Next ($cachedNext5/$targetNext5 cached)"
                                                            },
                                                            color = if (allNext5Ready) Color(0xFF10B981) else t.accent,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.kashishTouchClickable(pressedScale = 0.96f) {
                                                                haptic.performHapticFeedback(
                                                                    HapticFeedbackType.TextHandleMove
                                                                )
                                                                fetchErrorMsg = null
                                                                autoLoadTick += 1
                                                            }
                                                        )
                                                    }
                                                }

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
                    val totalTarget = maxOf(subj.totalQuestions, loadedCount)
                    var correctCount = 0
                    var wrongCount = 0
                    orderedLoadedQuestions.forEach { q ->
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
                                            startSubjectQuizFlow(
                                                subject = subj,
                                                keyToUse = savedKey,
                                                forceRefresh = true,
                                                chapter = activeChapter
                                            )
                                        } else {
                                            pendingSubject = subj
                                            pendingChapter = activeChapter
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

                                    // View Answers Button (direct unlock without multiplication rule)
                                    if (!answersUnlocked) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(t.accent)
                                                .kashishTouchClickable(pressedScale = 0.97f) {
                                                    haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                    )
                                                    showMathLockModal = false
                                                    mathLockNotice = ""
                                                    answersUnlocked = true
                                                    Toast.makeText(
                                                        context,
                                                        "Answers Unlocked! Reviewing NCERT explanations",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.LockOpen,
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
                                                            subject = subj,
                                                            keyToUse = savedKey,
                                                            forceRefresh = true,
                                                            chapter = activeChapter
                                                        )
                                                    } else {
                                                        pendingSubject = subj
                                                        pendingChapter = activeChapter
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
                                items = orderedLoadedQuestions,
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
                                        val targetChapter = pendingChapter ?: activeChapter
                                        if (target != null) {
                                            startSubjectQuizFlow(
                                                subject = target,
                                                keyToUse = cleaned,
                                                forceRefresh = questionMap.isEmpty(),
                                                chapter = targetChapter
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

    // ==================== 4B. NCERT CLASS 11 & 12 CHAPTER PICKER MODAL ====================
    val pickerSubj = chapterPickerSubject
    if (pickerSubj != null) {
        val allChapters = remember(pickerSubj.id) {
            getNativeChaptersForSubject(pickerSubj.id)
        }
        val filteredChapters = remember(allChapters, chapterClassFilter) {
            when (chapterClassFilter) {
                "11" -> allChapters.filter { it.classLevel == 11 }
                "12" -> allChapters.filter { it.classLevel == 12 }
                else -> allChapters
            }
        }

        fun launchWithChapter(chosenChapter: NativeNeetChapterSpec?) {
            chapterPickerSubject = null
            pendingSubject = pickerSubj
            pendingChapter = chosenChapter
            activeChapter = chosenChapter
            val savedKey = NativeNeetExamStore.getApiKey(context)
            if (savedKey.isEmpty()) {
                keyInput = ""
                keyModalError = ""
                showKeyModal = true
            } else {
                apiKey = savedKey
                startSubjectQuizFlow(
                    subject = pickerSubj,
                    keyToUse = savedKey,
                    forceRefresh = false,
                    chapter = chosenChapter
                )
            }
        }

        Dialog(
            onDismissRequest = { chapterPickerSubject = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val dialogView = LocalView.current
            SideEffect {
                val window = (dialogView.parent as? DialogWindowProvider)?.window
                if (window != null) {
                    window.setDimAmount(0.62f)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                        window.attributes = window.attributes.apply {
                            blurBehindRadius = 72
                        }
                        window.setBackgroundBlurRadius(60)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(t.bg.copy(alpha = 0.62f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { chapterPickerSubject = null },
                contentAlignment = Alignment.Center
            ) {
                KashishSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .widthIn(max = 460.dp)
                        .fillMaxHeight(0.84f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {},
                    shape = RoundedCornerShape(26.dp),
                    containerColor = t.cardSolid.copy(alpha = 0.96f),
                    borderColor = t.cardBorder
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${pickerSubj.title} · Choose Mode",
                                color = t.text,
                                fontSize = 17.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Rationalised NCERT Class 11 & 12 Syllabus",
                                color = t.textSoft,
                                fontSize = 11.5.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .height(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(t.cardSubtle)
                                .border(1.dp, t.cardBorder, RoundedCornerShape(10.dp))
                                .kashishTouchClickable(pressedScale = 0.94f) {
                                    chapterPickerSubject = null
                                }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Close",
                                color = t.text,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 1-Tap Full Subject Syllabus Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(t.accent)
                            .kashishTouchClickable(pressedScale = 0.98f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                launchWithChapter(null)
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "All Chapters (Full ${pickerSubj.title} Syllabus)",
                                    color = t.accentText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Complete Class 11 & 12 mixed NTA paper · ${pickerSubj.totalQuestions} Qs | ${pickerSubj.maxMarks} Marks",
                                    color = t.accentText.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = t.accentText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Class Filter Tabs: All Classes | Class 11 | Class 12
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf(
                            "ALL" to "All (${allChapters.size})",
                            "11" to "Class 11 (${allChapters.count { it.classLevel == 11 }})",
                            "12" to "Class 12 (${allChapters.count { it.classLevel == 12 }})"
                        )
                        tabs.forEach { (key, label) ->
                            val selected = chapterClassFilter == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (selected) t.accent else t.cardSubtle)
                                    .border(
                                        1.dp,
                                        if (selected) t.accent else t.cardBorder,
                                        RoundedCornerShape(11.dp)
                                    )
                                    .kashishTouchClickable(pressedScale = 0.95f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        chapterClassFilter = key
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) t.accentText else t.text,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable NCERT Chapter List
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(
                            items = filteredChapters,
                            key = { it.id }
                        ) { ch ->
                            val scopeKey = remember(pickerSubj.id, ch.id) {
                                NativeNeetExamStore.buildScopeKey(pickerSubj.id, ch.id)
                            }
                            val chCached = remember(scopeKey, refreshTick) {
                                NativeNeetExamStore.loadCachedQuestionSlots(context, scopeKey).size
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(t.cardSubtle.copy(alpha = 0.94f))
                                    .border(1.dp, t.cardBorder, RoundedCornerShape(14.dp))
                                    .kashishTouchClickable(pressedScale = 0.98f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        launchWithChapter(ch)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(t.cardSolid)
                                                .border(1.dp, t.cardBorder, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "Class ${ch.classLevel} · ${ch.unit}",
                                                color = t.accent,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (chCached > 0) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "$chCached Qs cached",
                                                color = Color(0xFF10B981),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = ch.title,
                                        color = t.text,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = t.textSoft,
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
