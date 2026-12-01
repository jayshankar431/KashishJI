package com.kashish.world

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Centralized 5-theme design token system matching `src/index.css` and `ThemeSection.tsx`
 * pixel-for-pixel across every native Jetpack Compose screen.
 *
 * Themes:
 *  - "default"      : Default (Dark / Current Look)
 *  - "liquid-glass" : Liquid Glass (Fluid Cyan Glow)
 *  - "glass"        : Glassmorphism (Dark Frosted Glass)
 *  - "light"        : Soft Blush (Daylight)
 *  - "pastel"       : Pastel Lavender (Modern Feminine)
 */
@Immutable
data class KashishThemePalette(
    val id: String,
    val label: String,
    val badge: String,
    val description: String,
    val isDark: Boolean,
    val isGlass: Boolean,
    val isLiquid: Boolean,
    val bg: Color,
    val bgGradient: List<Color>,
    val auroraOrb1: Color,
    val auroraOrb2: Color,
    val card: Color,
    val cardSolid: Color,
    val cardSubtle: Color,
    val cardBorder: Color,
    val text: Color,
    val textSoft: Color,
    val accent: Color,
    val accentHover: Color,
    val accentText: Color,
    val navBg: Color,
    val inputBg: Color,
    // Melodies (YouTube Music style) tokens
    val ytmBg: Color,
    val ytmSurface: Color,
    val ytmSurfaceElevated: Color,
    val ytmBorder: Color,
    val ytmText: Color,
    val ytmTextMuted: Color,
    val ytmAccent: Color,
    val ytmAccentSoft: Color,
    val ytmChipBg: Color,
    val ytmChipText: Color,
    val ytmChipActiveBg: Color,
    val ytmChipActiveText: Color,
    val ytmSheetBg: Color
)

object KashishThemes {
    val Default = KashishThemePalette(
        id = "default",
        label = "Default",
        badge = "Current Look",
        description = "Deep plum sanctuary with rose-gold highlights & crisp romantic contrast.",
        isDark = true,
        isGlass = false,
        isLiquid = false,
        bg = Color(0xFF140C1E),
        bgGradient = listOf(Color(0xFF140C1E), Color(0xFF180E25), Color(0xFF140C1E)),
        auroraOrb1 = Color.Transparent,
        auroraOrb2 = Color.Transparent,
        card = Color(0xF01E102E),
        cardSolid = Color(0xFF1E102F),
        cardSubtle = Color(0xFF29143D),
        cardBorder = Color(0x40F472B6),
        text = Color(0xFFFDF2F4),
        textSoft = Color(0xFFF9A8D4),
        accent = Color(0xFFF43F5E),
        accentHover = Color(0xFFE11D48),
        accentText = Color.White,
        navBg = Color(0xFF150A22),
        inputBg = Color(0xFF29143D),
        ytmBg = Color(0xFF140C1E),
        ytmSurface = Color(0xF01E102E),
        ytmSurfaceElevated = Color(0xFF241338),
        ytmBorder = Color(0x38F472B6),
        ytmText = Color(0xFFFDF2F4),
        ytmTextMuted = Color(0xC7F9A8D4),
        ytmAccent = Color(0xFFF43F5E),
        ytmAccentSoft = Color(0x33F43F5E),
        ytmChipBg = Color(0x14FFFFFF),
        ytmChipText = Color(0xFFF3E8FF),
        ytmChipActiveBg = Color(0xFFF43F5E),
        ytmChipActiveText = Color.White,
        ytmSheetBg = Color(0xFF1B0E2B)
    )

    val LiquidGlass = KashishThemePalette(
        id = "liquid-glass",
        label = "Liquid Glass",
        badge = "Fluid Cyan Glow",
        description = "Refractive oceanic aurora backdrop with luminous cyan liquid panels.",
        isDark = true,
        isGlass = true,
        isLiquid = true,
        bg = Color(0xFF030D1E),
        bgGradient = listOf(Color(0xFF030D1E), Color(0xFF061E38), Color(0xFF08284D), Color(0xFF021226)),
        auroraOrb1 = Color(0x5206B6D4),
        auroraOrb2 = Color(0x4D6366F1),
        card = Color(0x8A081C36),
        cardSolid = Color(0xB80A2242),
        cardSubtle = Color(0x2B06B6D4),
        cardBorder = Color(0x5967E8F9),
        text = Color(0xFFFFFFFF),
        textSoft = Color(0xF0CFFAFE),
        accent = Color(0xFF06B6D4),
        accentHover = Color(0xFF0891B2),
        accentText = Color(0xFF021426),
        navBg = Color(0xFF031126),
        inputBg = Color(0xA6061830),
        ytmBg = Color(0xFF041126),
        ytmSurface = Color(0xA8081E3A),
        ytmSurfaceElevated = Color(0xCC0C2A50),
        ytmBorder = Color(0x5267E8F9),
        ytmText = Color(0xFFF0FDFF),
        ytmTextMuted = Color(0xD1BAEEFA),
        ytmAccent = Color(0xFF06B6D4),
        ytmAccentSoft = Color(0x3D06B6D4),
        ytmChipBg = Color(0x2406B6D4),
        ytmChipText = Color(0xFFCFFAFE),
        ytmChipActiveBg = Color(0xFF06B6D4),
        ytmChipActiveText = Color(0xFF021426),
        ytmSheetBg = Color(0xF505142A)
    )

    val Glass = KashishThemePalette(
        id = "glass",
        label = "Glassmorphism",
        badge = "Dark Frosted Glass",
        description = "Midnight cosmic aurora with translucent frosted panels & vivid rose glow.",
        isDark = true,
        isGlass = true,
        isLiquid = false,
        bg = Color(0xFF070312),
        bgGradient = listOf(Color(0xFF070312), Color(0xFF0B112C), Color(0xFF1D0728), Color(0xFF080314)),
        auroraOrb1 = Color(0x4DF43F5E),
        auroraOrb2 = Color(0x453B82F6),
        card = Color(0x96140B28),
        cardSolid = Color(0xBA160C2C),
        cardSubtle = Color(0x1CFFFFFF),
        cardBorder = Color(0x38FFFFFF),
        text = Color(0xFFFFFFFF),
        textSoft = Color(0xEBF4E6FF),
        accent = Color(0xFFFF4D79),
        accentHover = Color(0xFFE11D48),
        accentText = Color.White,
        navBg = Color(0xFF0E071E),
        inputBg = Color(0xA6100822),
        ytmBg = Color(0xFF090517),
        ytmSurface = Color(0xB31A0F34),
        ytmSurfaceElevated = Color(0xCC241444),
        ytmBorder = Color(0x33FFFFFF),
        ytmText = Color(0xFFFFFFFF),
        ytmTextMuted = Color(0xCCEBDEFF),
        ytmAccent = Color(0xFFFF4D79),
        ytmAccentSoft = Color(0x3DFF4D79),
        ytmChipBg = Color(0x1AFFFFFF),
        ytmChipText = Color(0xEBFFFFFF),
        ytmChipActiveBg = Color(0xFFFF4D79),
        ytmChipActiveText = Color.White,
        ytmSheetBg = Color(0xF5100922)
    )

    val Light = KashishThemePalette(
        id = "light",
        label = "Soft Blush",
        badge = "Daylight",
        description = "Airy warm rose daylight palette with crisp white cards & berry accents.",
        isDark = false,
        isGlass = false,
        isLiquid = false,
        bg = Color(0xFFFFF5F8),
        bgGradient = listOf(Color(0xFFFFF5F8), Color(0xFFFFF0F5), Color(0xFFFFF5F8)),
        auroraOrb1 = Color.Transparent,
        auroraOrb2 = Color.Transparent,
        card = Color(0xF5FFFFFF),
        cardSolid = Color(0xFFFFFFFF),
        cardSubtle = Color(0xFFFFF0F4),
        cardBorder = Color(0xFFF3C6D6),
        text = Color(0xFF3A1226),
        textSoft = Color(0xFF6B3A52),
        accent = Color(0xFFD6336C),
        accentHover = Color(0xFFBE185D),
        accentText = Color.White,
        navBg = Color(0xFFFFFFFF),
        inputBg = Color(0xFFFFF0F4),
        ytmBg = Color(0xFFFFF5F8),
        ytmSurface = Color(0xFFFFFFFF),
        ytmSurfaceElevated = Color(0xFFFFF0F5),
        ytmBorder = Color(0xFFF2C8D8),
        ytmText = Color(0xFF320E20),
        ytmTextMuted = Color(0xFF76445C),
        ytmAccent = Color(0xFFD6336C),
        ytmAccentSoft = Color(0x24D6336C),
        ytmChipBg = Color(0xFFFCE7F0),
        ytmChipText = Color(0xFF5A223E),
        ytmChipActiveBg = Color(0xFFD6336C),
        ytmChipActiveText = Color.White,
        ytmSheetBg = Color(0xFFFFF8FA)
    )

    val Pastel = KashishThemePalette(
        id = "pastel",
        label = "Pastel Lavender",
        badge = "Modern Feminine",
        description = "Dreamy lavender & blossom pink wash with royal violet typography.",
        isDark = false,
        isGlass = false,
        isLiquid = false,
        bg = Color(0xFFF8F5FF),
        bgGradient = listOf(Color(0xFFF8F5FF), Color(0xFFFAF8FF), Color(0xFFF5D5E8)),
        auroraOrb1 = Color.Transparent,
        auroraOrb2 = Color.Transparent,
        card = Color(0xFAFFFFFF),
        cardSolid = Color(0xFFFFFFFF),
        cardSubtle = Color(0xFFF5D5E8),
        cardBorder = Color(0x8CB9A7E8),
        text = Color(0xFF2C1A4D),
        textSoft = Color(0xFF7956B3),
        accent = Color(0xFF7956B3),
        accentHover = Color(0xFF63419E),
        accentText = Color.White,
        navBg = Color(0xFFFFFFFF),
        inputBg = Color(0xFFFFFFFF),
        ytmBg = Color(0xFFF8F4FF),
        ytmSurface = Color(0xFFFFFFFF),
        ytmSurfaceElevated = Color(0xFFF5ECFF),
        ytmBorder = Color(0x8CB9A7E8),
        ytmText = Color(0xFF2C1A4D),
        ytmTextMuted = Color(0xFF6E529E),
        ytmAccent = Color(0xFF7956B3),
        ytmAccentSoft = Color(0x267956B3),
        ytmChipBg = Color(0xFFF3E8FF),
        ytmChipText = Color(0xFF4C2D82),
        ytmChipActiveBg = Color(0xFF7956B3),
        ytmChipActiveText = Color.White,
        ytmSheetBg = Color(0xFFFCFAFF)
    )

    val All: List<KashishThemePalette> = listOf(Default, LiquidGlass, Glass, Light, Pastel)
    val CycleOrder: List<String> = listOf("default", "liquid-glass", "glass", "light", "pastel")

    fun byId(id: String?): KashishThemePalette {
        return when (id?.trim()?.lowercase()) {
            "liquid-glass" -> LiquidGlass
            "glass" -> Glass
            "light" -> Light
            "pastel" -> Pastel
            else -> Default
        }
    }
}

object NativeThemeStore {
    private const val PREFS_NAME = "kashish_native_theme"
    private const val KEY_THEME_ID = "active_theme_id"

    private val _themeId = MutableStateFlow("default")
    val themeId: StateFlow<String> = _themeId.asStateFlow()

    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val saved = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME_ID, "default") ?: "default"
        _themeId.value = KashishThemes.byId(saved).id
    }

    fun setTheme(context: Context, id: String) {
        val normalized = KashishThemes.byId(id).id
        _themeId.value = normalized
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_ID, normalized)
            .apply()
    }

    fun cycleTheme(context: Context): String {
        val current = _themeId.value
        val idx = KashishThemes.CycleOrder.indexOf(current)
        val next = KashishThemes.CycleOrder[(idx + 1) % KashishThemes.CycleOrder.size]
        setTheme(context, next)
        return next
    }
}

/**
 * Original KashishJI custom font families bundled directly in `res/font/` so native Compose
 * preserves the exact calligraphy & editorial typography offline at 0ms latency.
 */
object KashishFonts {
    val Script: FontFamily = FontFamily(
        Font(R.font.lucy_said_ok, FontWeight.Normal),
        Font(R.font.lucy_said_ok, FontWeight.Bold)
    )
    val Display: FontFamily = FontFamily.Serif
    val Body: FontFamily = FontFamily.SansSerif
}

val KashishTypography = Typography(
    displayLarge = TextStyle(fontFamily = KashishFonts.Script, fontWeight = FontWeight.Normal, fontSize = 36.sp),
    headlineLarge = TextStyle(fontFamily = KashishFonts.Display, fontWeight = FontWeight.Bold, fontSize = 26.sp),
    headlineMedium = TextStyle(fontFamily = KashishFonts.Display, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = KashishFonts.Display, fontWeight = FontWeight.Bold, fontSize = 19.sp),
    titleMedium = TextStyle(fontFamily = KashishFonts.Body, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    bodyLarge = TextStyle(fontFamily = KashishFonts.Body, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = KashishFonts.Body, fontWeight = FontWeight.Normal, fontSize = 13.5.sp),
    labelMedium = TextStyle(fontFamily = KashishFonts.Body, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
)

val LocalKashishTheme = compositionLocalOf { KashishThemes.Default }
val LocalReducedMotion = compositionLocalOf { false }

/**
 * Checks Android's system-wide reduced-motion setting (`ANIMATOR_DURATION_SCALE == 0f`)
 * so users who disable animations get crisp, instant transitions automatically.
 */
fun isSystemReducedMotionEnabled(context: Context): Boolean {
    return try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    } catch (_: Exception) {
        false
    }
}

/**
 * High-responsiveness tactile rubber touch modifier:
 * Applies instant GPU-only (`graphicsLayer`) subtle squash-and-stretch compression on touch-down
 * and smooth organic spring rebound on release — zero layout passes, zero scroll blocking,
 * and automatic reduced-motion compliance.
 */
fun Modifier.kashishTouchClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    onClick: () -> Unit
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleXAnim by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reducedMotion) (pressedScale * 1.016f).coerceAtMost(0.992f) else 1f,
        animationSpec = if (reducedMotion) tween(1) else KashishMotion.RubberPressSpring,
        label = "rubber_press_scale_x"
    )
    val scaleYAnim by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reducedMotion) (pressedScale * 0.986f).coerceAtLeast(0.88f) else 1f,
        animationSpec = if (reducedMotion) tween(1) else KashishMotion.RubberPressSpring,
        label = "rubber_press_scale_y"
    )
    this
        .graphicsLayer {
            scaleX = scaleXAnim
            scaleY = scaleYAnim
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KashishTheme(
    themeId: String,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val reducedMotion = remember(context) { isSystemReducedMotionEnabled(context) }
    val palette = remember(themeId) { KashishThemes.byId(themeId) }
    val m3Scheme = remember(palette) {
        if (palette.isDark) {
            darkColorScheme(
                primary = palette.accent,
                onPrimary = palette.accentText,
                background = palette.bg,
                onBackground = palette.text,
                surface = palette.cardSolid,
                onSurface = palette.text,
                surfaceVariant = palette.cardSubtle,
                onSurfaceVariant = palette.textSoft,
                outline = palette.cardBorder
            )
        } else {
            lightColorScheme(
                primary = palette.accent,
                onPrimary = palette.accentText,
                background = palette.bg,
                onBackground = palette.text,
                surface = palette.cardSolid,
                onSurface = palette.text,
                surfaceVariant = palette.cardSubtle,
                onSurfaceVariant = palette.textSoft,
                outline = palette.cardBorder
            )
        }
    }

    CompositionLocalProvider(
        LocalKashishTheme provides palette,
        LocalReducedMotion provides reducedMotion,
        LocalOverscrollConfiguration provides null
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = KashishTypography,
            content = content
        )
    }
}

/**
 * Hardware-accelerated background layer using `drawWithCache`:
 * caches gradient & radial aurora Brushes once per viewport size/theme so 120Hz scrolling
 * performs ZERO per-frame shader or Brush allocations on the main/render thread.
 */
@Composable
fun KashishThemedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val t = LocalKashishTheme.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val baseBrush = if (t.bgGradient.size >= 2) {
                    Brush.verticalGradient(colors = t.bgGradient)
                } else {
                    null
                }
                val orb1Brush = if (t.isGlass && t.auroraOrb1.alpha > 0f) {
                    Brush.radialGradient(
                        colors = listOf(t.auroraOrb1, Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.12f),
                        radius = size.width * 0.85f
                    )
                } else {
                    null
                }
                val orb2Brush = if (t.isGlass && t.auroraOrb2.alpha > 0f) {
                    Brush.radialGradient(
                        colors = listOf(t.auroraOrb2, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.78f),
                        radius = size.width * 0.90f
                    )
                } else {
                    null
                }
                onDrawBehind {
                    if (baseBrush != null) {
                        drawRect(brush = baseBrush)
                    } else {
                        drawRect(color = t.bg)
                    }
                    orb1Brush?.let { drawRect(brush = it) }
                    orb2Brush?.let { drawRect(brush = it) }
                }
            },
        content = content
    )
}

/**
 * Reusable themed card matching `.glass-card` / `.theme-card`:
 * caches specular glass sheen Brush & border stroke to prevent per-recomposition object churn.
 */
@Composable
fun KashishSurfaceCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    borderWidth: Dp = 1.dp,
    borderColor: Color = LocalKashishTheme.current.cardBorder,
    containerColor: Color = LocalKashishTheme.current.card,
    content: @Composable BoxScope.() -> Unit
) {
    val t = LocalKashishTheme.current
    val sheenBrush = remember(t.isGlass, t.isLiquid) {
        if (!t.isGlass) {
            null
        } else {
            val sheenTop = if (t.isLiquid) Color(0x2867E8F9) else Color(0x1EFFFFFF)
            Brush.verticalGradient(
                colors = listOf(sheenTop, Color.Transparent, Color(0x14000000))
            )
        }
    }
    val borderStroke = remember(borderWidth, borderColor) {
        BorderStroke(borderWidth, borderColor)
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .then(if (sheenBrush != null) Modifier.background(sheenBrush) else Modifier)
            .border(borderStroke, shape),
        content = content
    )
}

/**
 * Generates an opaque, rich cover-matched ambient dark color for the Full-Screen Now Playing sheet
 * (mirroring `DarlingMusicPlayer.tsx`'s opaque cover-matched dark gradient, never transparent).
 */
fun coverAmbientPalette(seedKey: String): Pair<Color, Color> {
    val swatches = listOf(
        Color(0xFF4A1935) to Color(0xFF1A0B18), // Deep velvet rose
        Color(0xFF15384C) to Color(0xFF09141F), // Midnight ocean cyan
        Color(0xFF391D52) to Color(0xFF140B21), // Royal violet
        Color(0xFF4B2818) to Color(0xFF190E09), // Warm sunset amber
        Color(0xFF183D32) to Color(0xFF0A1613), // Emerald dusk
        Color(0xFF4C1C24) to Color(0xFF180A0D), // Crimson twilight
        Color(0xFF202B54) to Color(0xFF0B1022)  // Sapphire night
    )
    if (seedKey.isBlank()) return swatches[0]
    val idx = abs(seedKey.hashCode()) % swatches.size
    val (top, mid) = swatches[idx]
    return lerp(top, Color(0xFF0D0A14), 0.18f) to mid
}

/**
 * Centralized 60/90/120fps Buttery-Smooth Rubber Motion System:
 * Velocity-aware, interruptible spring physics with subtle rubber compression,
 * controlled organic rebound, and zero excessive wobble.
 */
object KashishMotion {
    const val SCREEN_TRANSITION_MS = 175
    const val PRESS_SCALE = 0.945f
    const val RELEASE_SCALE = 1.0f

    // Tactile rubber press & controlled elastic rebound for buttons, capsules, chips
    val RubberPressSpring = spring<Float>(
        dampingRatio = 0.62f,
        stiffness = 620f
    )

    // Subtle organic bounce for cards, thumbnails, and interactive badges
    val RubberCardSpring = spring<Float>(
        dampingRatio = 0.66f,
        stiffness = 500f
    )

    // Smooth, interruptible navigation tab scale spring
    val RubberTabSpring = spring<Float>(
        dampingRatio = 0.78f,
        stiffness = 520f,
        visibilityThreshold = 0.001f
    )

    // Elastic modal/dialog entrance & exit spring
    val RubberDialogSpring = spring<Float>(
        dampingRatio = 0.74f,
        stiffness = 440f,
        visibilityThreshold = 0.001f
    )

    // Instant tactile button/card feedback with subtle physical rebound
    val LivingFlowTouchSpring = RubberPressSpring

    // Fluid pixel-based sheet expansion/contraction with sub-pixel settle (0.5px threshold eliminates end-of-travel snap)
    val LivingFlowSheetSpring = spring<Float>(
        dampingRatio = 0.88f,
        stiffness = 460f,
        visibilityThreshold = 0.5f
    )

    // Ultra-smooth normalized (0f..1f) morph spring for Full Player <-> Mini Player & Bottom Nav transitions
    val LivingFlowMorphSpring = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = 440f,
        visibilityThreshold = 0.0005f
    )

    // Fast, interruptible tab and screen transitions
    val LivingFlowTabSpring = RubberTabSpring

    // Subtle elastic deformation & snap-back for swipeable cards/artwork/mini-player
    val LivingFlowElasticSpring = spring<Float>(
        dampingRatio = 0.64f,
        stiffness = 460f,
        visibilityThreshold = 0.5f
    )

    val LiquidSpring = RubberPressSpring
    val ButterSnap = LivingFlowSheetSpring
    val IntOffsetSpring = spring<IntOffset>(
        dampingRatio = 0.82f,
        stiffness = 520f
    )
}

fun Modifier.kashishLiquidPress(
    pressedScale: Float = KashishMotion.PRESS_SCALE,
    onClick: () -> Unit
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleXAnim by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) (pressedScale * 1.018f).coerceAtMost(0.992f) else KashishMotion.RELEASE_SCALE,
        animationSpec = if (reducedMotion) tween(1) else KashishMotion.RubberCardSpring,
        label = "kashish_rubber_liquid_x"
    )
    val scaleYAnim by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) (pressedScale * 0.985f).coerceAtLeast(0.88f) else KashishMotion.RELEASE_SCALE,
        animationSpec = if (reducedMotion) tween(1) else KashishMotion.RubberCardSpring,
        label = "kashish_rubber_liquid_y"
    )
    this
        .graphicsLayer {
            scaleX = scaleXAnim
            scaleY = scaleYAnim
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * Elastic GPU-only rubber entrance wrapper for Dialogs, Bottom Sheets, and Popups.
 */
@Composable
fun KashishRubberDialogSurface(
    modifier: Modifier = Modifier,
    slideUpPx: Float = 42f,
    content: @Composable BoxScope.() -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val scale = remember { Animatable(if (reducedMotion) 1f else 0.92f) }
    val offsetY = remember { Animatable(if (reducedMotion) 0f else slideUpPx) }
    val alpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            scale.snapTo(1f)
            offsetY.snapTo(0f)
            alpha.snapTo(1f)
        } else {
            launch { scale.animateTo(1f, KashishMotion.RubberDialogSpring) }
            launch { offsetY.animateTo(0f, KashishMotion.LivingFlowSheetSpring) }
            launch { alpha.animateTo(1f, tween(150)) }
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            translationY = offsetY.value
            this.alpha = alpha.value
        },
        content = content
    )
}

/**
 * Smooth, subtle rubber-animated Play/Pause badge overlay for music thumbnails.
 * Uses `updateTransition` + spring physics on GPU `graphicsLayer` with reduced-motion support.
 */
@Composable
fun KashishThumbnailPlayPauseBadge(
    isActive: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    badgeSize: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    val t = LocalKashishTheme.current
    val reducedMotion = LocalReducedMotion.current
    val stateKey = when {
        !isActive -> 0
        isBuffering -> 1
        isPlaying -> 2
        else -> 3
    }
    val transition = updateTransition(targetState = stateKey, label = "thumb_play_pause_transition")
    val badgeScale by transition.animateFloat(
        transitionSpec = {
            if (reducedMotion) tween(1) else KashishMotion.RubberCardSpring
        },
        label = "thumb_badge_scale"
    ) { key ->
        when (key) {
            0 -> 0f
            1 -> 0.96f
            2 -> 1.04f
            else -> 0.94f
        }
    }
    val badgeAlpha by transition.animateFloat(
        transitionSpec = {
            if (reducedMotion) tween(1) else tween(140)
        },
        label = "thumb_badge_alpha"
    ) { key -> if (key == 0) 0f else 1f }

    if (badgeAlpha <= 0.01f && !isActive) return

    Box(
        modifier = modifier
            .size(badgeSize)
            .graphicsLayer {
                scaleX = badgeScale
                scaleY = badgeScale
                alpha = badgeAlpha
            }
            .clip(CircleShape)
            .background(t.ytmAccent.copy(alpha = 0.94f)),
        contentAlignment = Alignment.Center
    ) {
        when {
            isBuffering -> {
                CircularProgressIndicator(
                    color = t.ytmChipActiveText,
                    strokeWidth = 1.8.dp,
                    modifier = Modifier.size(badgeSize * 0.54f)
                )
            }
            else -> {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Playing" else "Paused",
                    tint = t.ytmChipActiveText,
                    modifier = Modifier.size(badgeSize * 0.62f)
                )
            }
        }
    }
}

/**
 * Minimal, elegant single-line developer credit (`Crafted with ♥ by Jay`) with a subtle
 * theme-matched pink accent and zero extra card, border, background, or container.
 */
@Composable
fun KashishDeveloperCredit(modifier: Modifier = Modifier) {
    val t = LocalKashishTheme.current
    val textColor = remember(t.id, t.isDark) {
        when (t.id) {
            "light" -> Color(0xFFB82E62).copy(alpha = 0.84f)
            "pastel" -> Color(0xFF9F3E86).copy(alpha = 0.84f)
            "liquid-glass" -> Color(0xFFF472B6).copy(alpha = 0.82f)
            else -> Color(0xFFF9A8D4).copy(alpha = 0.78f)
        }
    }
    val heartColor = remember(t.id, t.isDark) {
        if (t.isDark) Color(0xFFF43F5E).copy(alpha = 0.92f) else Color(0xFFD6336C).copy(alpha = 0.94f)
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = textColor, fontWeight = FontWeight.Medium)) {
                    append("Crafted with ")
                }
                withStyle(SpanStyle(color = heartColor, fontWeight = FontWeight.SemiBold)) {
                    append("♥")
                }
                withStyle(SpanStyle(color = textColor, fontWeight = FontWeight.Medium)) {
                    append(" by Jay")
                }
            },
            fontSize = 11.5.sp,
            fontFamily = KashishFonts.Body,
            letterSpacing = 0.4.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            textAlign = TextAlign.Center
        )
    }
}
