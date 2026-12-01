package com.kashish.admin

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class KAdminPalette(
    val isDark: Boolean,
    val bg: Color,
    val bgGradient: List<Color>,
    val orb1: Color,
    val orb2: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val navBg: Color,
    val inputBg: Color,
    val text: Color,
    val textSoft: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentText: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

object KAdminPalettes {
    val Obsidian = KAdminPalette(
        isDark = true,
        bg = Color(0xFF08060E),
        bgGradient = listOf(Color(0xFF090612), Color(0xFF0F0A1B), Color(0xFF08060E)),
        orb1 = Color(0x2AEC4899),
        orb2 = Color(0x226366F1),
        surface = Color(0xFF130F1E),
        surfaceElevated = Color(0xFF1C162B),
        border = Color(0xFF2D2342),
        navBg = Color(0xF50B0814),
        inputBg = Color(0xFF191327),
        text = Color(0xFFFDF2F8),
        textSoft = Color(0xFFA799BE),
        accent = Color(0xFFEC4899),
        accentSoft = Color(0x29EC4899),
        accentText = Color.White,
        success = Color(0xFF10B981),
        warning = Color(0xFFF59E0B),
        danger = Color(0xFFF43F5E)
    )

    val LightClean = KAdminPalette(
        isDark = false,
        bg = Color(0xFFFFF5F8),
        bgGradient = listOf(Color(0xFFFFF5F8), Color(0xFFFFF0F5), Color(0xFFF9F2FF)),
        orb1 = Color.Transparent,
        orb2 = Color.Transparent,
        surface = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFFFF0F5),
        border = Color(0xFFF2C8D8),
        navBg = Color(0xFFFFFFFF),
        inputBg = Color(0xFFFFF3F7),
        text = Color(0xFF2A0F20),
        textSoft = Color(0xFF70425A),
        accent = Color(0xFFD6336C),
        accentSoft = Color(0x24D6336C),
        accentText = Color.White,
        success = Color(0xFF059669),
        warning = Color(0xFFD97706),
        danger = Color(0xFFE11D48)
    )
}

object KAdminThemeStore {
    private const val PREFS = "k_admin_theme_prefs"
    private const val KEY_DARK = "is_dark_mode"

    private val _isDark = MutableStateFlow(true)
    val isDark: StateFlow<Boolean> = _isDark.asStateFlow()

    fun init(context: Context) {
        val saved = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_DARK, true)
        _isDark.value = saved
    }

    fun toggle(context: Context) {
        val next = !_isDark.value
        _isDark.value = next
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK, next)
            .apply()
    }
}

object KAdminMotion {
    val RubberPressSpring = spring<Float>(dampingRatio = 0.64f, stiffness = 620f)
    val RubberCardSpring = spring<Float>(dampingRatio = 0.68f, stiffness = 500f)
    val RubberTabSpring = spring<Float>(dampingRatio = 0.78f, stiffness = 520f, visibilityThreshold = 0.001f)
}

val LocalKAdminPalette = compositionLocalOf { KAdminPalettes.Obsidian }
val LocalKAdminReducedMotion = compositionLocalOf { false }

fun isReducedMotion(context: Context): Boolean {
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KAdminTheme(
    isDark: Boolean,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val reducedMotion = remember(context) { isReducedMotion(context) }
    val palette = if (isDark) KAdminPalettes.Obsidian else KAdminPalettes.LightClean
    val scheme = remember(palette) {
        if (palette.isDark) {
            darkColorScheme(
                primary = palette.accent,
                onPrimary = palette.accentText,
                background = palette.bg,
                onBackground = palette.text,
                surface = palette.surface,
                onSurface = palette.text,
                surfaceVariant = palette.surfaceElevated,
                onSurfaceVariant = palette.textSoft,
                outline = palette.border
            )
        } else {
            lightColorScheme(
                primary = palette.accent,
                onPrimary = palette.accentText,
                background = palette.bg,
                onBackground = palette.text,
                surface = palette.surface,
                onSurface = palette.text,
                surfaceVariant = palette.surfaceElevated,
                onSurfaceVariant = palette.textSoft,
                outline = palette.border
            )
        }
    }

    CompositionLocalProvider(
        LocalKAdminPalette provides palette,
        LocalKAdminReducedMotion provides reducedMotion,
        LocalOverscrollConfiguration provides null
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

fun Modifier.kAdminTouchClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.955f,
    onClick: () -> Unit
): Modifier = composed {
    val reduced = LocalKAdminReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val sx by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduced) (pressedScale * 1.015f).coerceAtMost(0.992f) else 1f,
        animationSpec = if (reduced) tween(1) else KAdminMotion.RubberPressSpring,
        label = "kadmin_press_x"
    )
    val sy by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduced) (pressedScale * 0.985f).coerceAtLeast(0.89f) else 1f,
        animationSpec = if (reduced) tween(1) else KAdminMotion.RubberPressSpring,
        label = "kadmin_press_y"
    )
    this
        .graphicsLayer {
            scaleX = sx
            scaleY = sy
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

@Composable
fun KAdminBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalKAdminPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val base = Brush.verticalGradient(p.bgGradient)
                val o1 = if (p.orb1.alpha > 0f) {
                    Brush.radialGradient(
                        listOf(p.orb1, Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.10f),
                        radius = size.width * 0.85f
                    )
                } else null
                val o2 = if (p.orb2.alpha > 0f) {
                    Brush.radialGradient(
                        listOf(p.orb2, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.82f),
                        radius = size.width * 0.85f
                    )
                } else null
                onDrawBehind {
                    drawRect(brush = base)
                    o1?.let { drawRect(brush = it) }
                    o2?.let { drawRect(brush = it) }
                }
            },
        content = content
    )
}

@Composable
fun KAdminSurfaceCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    borderWidth: Dp = 1.dp,
    borderColor: Color = LocalKAdminPalette.current.border,
    containerColor: Color = LocalKAdminPalette.current.surface,
    content: @Composable BoxScope.() -> Unit
) {
    val stroke = remember(borderWidth, borderColor) { BorderStroke(borderWidth, borderColor) }
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(stroke, shape),
        content = content
    )
}

@Composable
fun KAdminStatusPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun KAdminSectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val p = LocalKAdminPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = p.text,
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = p.textSoft,
                    fontSize = 12.sp
                )
            }
        }
        trailing?.invoke()
    }
}
