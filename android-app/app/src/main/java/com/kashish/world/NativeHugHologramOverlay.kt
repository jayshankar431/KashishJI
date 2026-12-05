package com.kashish.world

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Silky 60–120fps Android-Native 3D Heart Hologram Overlay:
 * 1. Launches a glowing 3D holographic heart straight from the Heart ("Send Hug") button,
 *    soaring upward in a curved 3D arc with a luminous comet trail and 360° hologram spin.
 * 2. Drops playfully to the lower screen with elastic squash-and-stretch bounces +
 *    3D perspective holographic floor ripple rings on each hit.
 * 3. Rebounds into center-screen, pulses warmly, and bursts into 40 glowing mini hologram
 *    hearts + prism sparkles that flutter and float upward across the screen.
 *
 * Engineered for ZERO per-frame Compose recompositions and minimal draw-time allocations
 * so motion stays effortlessly buttery on every Android device.
 */

private const val TOTAL_DURATION_SEC = 3.15f
private const val T_APEX = 0.58f
private const val T_BOUNCE_1 = 0.96f
private const val T_BOUNCE_2 = 1.38f
private const val T_HOVER = 1.72f
private const val T_BURST = 1.84f

private const val HEART_CURVE_POINTS = 56
private const val TRAIL_SAMPLES = 14

private object HeartHologramSensoryEngine {
    private val activeTrackRef = AtomicReference<AudioTrack?>(null)

    enum class HapticCue {
        LAUNCH,
        BOUNCE_STRONG,
        BOUNCE_SOFT,
        BURST_HEARTBEAT
    }

    fun triggerHaptic(context: Context, cue: HapticCue) {
        try {
            val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator ?: return
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when (cue) {
                    HapticCue.LAUNCH ->
                        VibrationEffect.createOneShot(24L, 110)
                    HapticCue.BOUNCE_STRONG ->
                        VibrationEffect.createOneShot(34L, 175)
                    HapticCue.BOUNCE_SOFT ->
                        VibrationEffect.createOneShot(22L, 125)
                    HapticCue.BURST_HEARTBEAT ->
                        VibrationEffect.createWaveform(
                            longArrayOf(0L, 48L, 76L, 84L),
                            intArrayOf(0, 170, 0, 240),
                            -1
                        )
                }
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                when (cue) {
                    HapticCue.LAUNCH -> vibrator.vibrate(24L)
                    HapticCue.BOUNCE_STRONG -> vibrator.vibrate(34L)
                    HapticCue.BOUNCE_SOFT -> vibrator.vibrate(22L)
                    HapticCue.BURST_HEARTBEAT -> vibrator.vibrate(longArrayOf(0L, 48L, 76L, 84L), -1)
                }
            }
        } catch (_: Exception) {
            // Gracefully ignore devices without vibrator hardware
        }
    }

    /**
     * Synthesizes a light, playful romantic hologram soundscape synced to launch, bounce 1,
     * bounce 2, and the sparkling mini-heart burst — played asynchronously without pausing music.
     */
    suspend fun playHeartBounceChime() {
        withContext(Dispatchers.Default) {
            stopActiveChime()
            try {
                val sampleRate = 24_000
                val durationSec = 2.85f
                val totalSamples = (sampleRate * durationSec).toInt()
                val pcm = ShortArray(totalSamples)

                // (startSec, freqHz, amplitude, decayRate)
                val notes = arrayOf(
                    // Airy ascending launch whoosh-bell
                    floatArrayOf(0.00f, 523.25f, 0.19f, 4.2f),  // C5
                    floatArrayOf(0.09f, 659.25f, 0.18f, 4.0f),  // E5
                    floatArrayOf(0.18f, 783.99f, 0.17f, 3.6f),  // G5
                    // Bounce #1 playful crystalline bell
                    floatArrayOf(T_BOUNCE_1, 880.00f, 0.24f, 4.6f), // A5
                    // Bounce #2 brighter light hop bell
                    floatArrayOf(T_BOUNCE_2, 1046.50f, 0.21f, 4.8f), // C6
                    // Burst sparkle chord cascade
                    floatArrayOf(T_BURST, 1318.51f, 0.22f, 2.2f),       // E6
                    floatArrayOf(T_BURST + 0.05f, 1567.98f, 0.18f, 2.3f), // G6
                    floatArrayOf(T_BURST + 0.11f, 1975.53f, 0.15f, 2.5f), // B6
                    floatArrayOf(T_BURST + 0.18f, 2093.00f, 0.13f, 2.7f)  // C7
                )

                val twoPi = (2.0 * PI).toFloat()
                for (i in 0 until totalSamples) {
                    val t = i.toFloat() / sampleRate.toFloat()
                    var mix = 0f
                    for (note in notes) {
                        val dt = t - note[0]
                        if (dt >= 0f && dt < 1.2f) {
                            val attack = min(1f, dt / 0.014f)
                            val env = attack * exp((-dt * note[3]).toDouble()).toFloat()
                            val freq = note[1]
                            val fundamental = sin(twoPi * freq * dt)
                            val harmonic = 0.22f * sin(twoPi * freq * 2f * dt)
                            mix += (fundamental + harmonic) * env * note[2]
                        }
                    }
                    val tailFade = if (t > durationSec - 0.18f) {
                        ((durationSec - t) / 0.18f).coerceIn(0f, 1f)
                    } else {
                        1f
                    }
                    val clamped = (mix * tailFade * 0.70f).coerceIn(-0.95f, 0.95f)
                    pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                }

                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val format = AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()

                val track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                val previous = activeTrackRef.getAndSet(track)
                releaseTrackQuietly(previous)
                track.play()
            } catch (_: Exception) {
                // Gracefully skip audio if unavailable
            }
        }
    }

    fun stopActiveChime() {
        releaseTrackQuietly(activeTrackRef.getAndSet(null))
    }

    private fun releaseTrackQuietly(track: AudioTrack?) {
        if (track == null) return
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
        } catch (_: Exception) {}
        try {
            track.release()
        } catch (_: Exception) {}
    }
}

private class BurstHeartSeed(
    val dirX: Float,
    val dirY: Float,
    val speed: Float,
    val floatUpSpeed: Float,
    val flutterFreq: Float,
    val flutterAmp: Float,
    val spinSpeed: Float,
    val phase: Float,
    val sizeNorm: Float,
    val depthScale: Float,
    val color: Color,
    val rimColor: Color,
    val fadeBias: Float
)

private class SparkleSeed(
    val angle: Float,
    val speed: Float,
    val driftUp: Float,
    val radiusNorm: Float,
    val twinkleFreq: Float,
    val phase: Float,
    val color: Color
)

private class FloorSparkSeed(
    val dirSign: Float,
    val spread: Float,
    val lift: Float,
    val sizeNorm: Float,
    val isCyan: Boolean
)

/**
 * Reusable geometry & particle pool allocated once per overlay mount so the 60–120fps draw loop
 * performs ZERO object allocations and ZERO Compose recompositions.
 */
private class HeartHoloPool {
    val unitX = FloatArray(HEART_CURVE_POINTS)
    val unitY = FloatArray(HEART_CURVE_POINTS)

    val mainPath = Path()
    val backPath = Path()
    val innerPath = Path()
    val miniPath = Path()

    val burstHearts: Array<BurstHeartSeed>
    val sparkles: Array<SparkleSeed>
    val floorSparks: Array<FloorSparkSeed>

    init {
        // Pre-compute smooth normalized parametric heart curve (centered around origin, radius ~ 1.0)
        for (i in 0 until HEART_CURVE_POINTS) {
            val a = (i.toFloat() / HEART_CURVE_POINTS.toFloat()) * (2.0 * PI)
            val sinA = sin(a)
            val hx = 16.0 * sinA * sinA * sinA
            val hy = -(13.0 * cos(a) - 5.0 * cos(2.0 * a) - 2.0 * cos(3.0 * a) - cos(4.0 * a))
            unitX[i] = (hx / 16.5).toFloat()
            unitY[i] = ((hy - 1.5) / 16.5).toFloat()
        }

        val palette = arrayOf(
            Color(0xFFFB7185) to Color(0xFFFFE4EC), // Neon Rose Pink
            Color(0xFFF472B6) to Color(0xFF67E8F9), // Radiant Pink + Holo Cyan Rim
            Color(0xFFEC4899) to Color(0xFFFDE68A), // Hot Magenta + Gold Rim
            Color(0xFFFDA4AF) to Color(0xFF38BDF8), // Blush + Prism Blue Rim
            Color(0xFFFBBF24) to Color(0xFFFFF1F2), // Rose-Gold Spark
            Color(0xFF67E8F9) to Color(0xFFF9A8D4)  // Pure Hologram Cyan-Rose
        )

        // 40 mini glowing hologram hearts bursting radially then floating upward
        burstHearts = Array(40) { idx ->
            val goldenAngle = idx * 2.399963f
            val ringLayer = idx % 3 // 0 = inner fast, 1 = mid, 2 = outer dreamy
            val f1 = ((idx * 37 + 13) % 100) / 100f
            val f2 = ((idx * 53 + 29) % 100) / 100f
            val f3 = ((idx * 71 + 7) % 100) / 100f
            val pair = palette[idx % palette.size]

            // Bias burst slightly wider & upward so tiny hearts fan out gorgeously across screen
            val dx = cos(goldenAngle) * (0.85f + 0.40f * f1)
            val dy = sin(goldenAngle) * (0.78f + 0.30f * f2) - 0.36f
            val speed = when (ringLayer) {
                0 -> 0.52f + 0.34f * f2
                1 -> 0.34f + 0.28f * f1
                else -> 0.20f + 0.24f * f3
            }

            BurstHeartSeed(
                dirX = dx,
                dirY = dy,
                speed = speed,
                floatUpSpeed = 0.20f + 0.34f * f3,
                flutterFreq = 4.2f + 4.4f * f1,
                flutterAmp = 0.016f + 0.026f * f2,
                spinSpeed = (if (idx % 2 == 0) 1f else -1f) * (3.2f + 4.8f * f2),
                phase = f3 * 6.283185f,
                sizeNorm = 0.021f + 0.032f * f1,
                depthScale = 0.72f + 0.52f * f2,
                color = pair.first,
                rimColor = pair.second,
                fadeBias = f3 * 0.22f
            )
        }

        sparkles = Array(26) { idx ->
            val angle = idx * 2.399963f + 0.45f
            val f1 = ((idx * 41 + 19) % 100) / 100f
            val f2 = ((idx * 67 + 11) % 100) / 100f
            val color = when (idx % 3) {
                0 -> Color(0xFF67E8F9)
                1 -> Color(0xFFFFF1F2)
                else -> Color(0xFFFDE047)
            }
            SparkleSeed(
                angle = angle,
                speed = 0.30f + 0.62f * f1,
                driftUp = 0.14f + 0.26f * f2,
                radiusNorm = 0.0045f + 0.0065f * f2,
                twinkleFreq = 9.0f + 10.0f * f1,
                phase = f2 * 6.283185f,
                color = color
            )
        }

        floorSparks = Array(10) { idx ->
            val side = if (idx % 2 == 0) 1f else -1f
            val f = ((idx * 31 + 17) % 100) / 100f
            FloorSparkSeed(
                dirSign = side,
                spread = 0.07f + 0.17f * f,
                lift = 0.03f + 0.08f * ((idx * 47 % 100) / 100f),
                sizeNorm = 0.006f + 0.006f * f,
                isCyan = idx % 3 == 0
            )
        }
    }
}

private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun easeOutCubic(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return 1f - (1f - t).pow(3)
}

private fun easeInOutCubic(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).pow(3) / 2f
}

private fun easeOutBack(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return 1f + c3 * (t - 1f).pow(3) + c1 * (t - 1f).pow(2)
}

private fun gaussianPulse(x: Float, center: Float, width: Float): Float {
    val z = (x - center) / width
    return exp((-z * z).toDouble()).toFloat()
}

private class HeartPose {
    var x: Float = 0f
    var y: Float = 0f
    var scaleX: Float = 1f
    var scaleY: Float = 1f
    var yawRad: Float = 0f
    var rollDeg: Float = 0f
    var glowBoost: Float = 0f
}

private fun computeHeartPose(
    t: Float,
    w: Float,
    h: Float,
    startX: Float,
    startY: Float,
    baseRadius: Float,
    out: HeartPose
) {
    val apexX = w * 0.50f
    val apexY = h * 0.25f
    val floorY = h * 0.775f
    val peak1Y = floorY - (floorY - apexY) * 0.48f
    val hoverY = h * 0.53f

    var x = apexX
    var y = apexY
    var sx = 1f
    var sy = 1f
    var yaw = 0f
    var roll = 0f
    var glow = 0f

    when {
        // Phase 1: Launch & soaring curved flight from button to apex
        t < T_APEX -> {
            val u = (t / T_APEX).coerceIn(0f, 1f)
            val e = easeOutCubic(u)
            val ctrlX = startX + (apexX - startX) * 0.45f + (if (startX <= w * 0.5f) -w * 0.09f else w * 0.09f)
            val ctrlY = min(startY, apexY) - h * 0.13f
            val inv = 1f - e
            x = inv * inv * startX + 2f * inv * e * ctrlX + e * e * apexX
            y = inv * inv * startY + 2f * inv * e * ctrlY + e * e * apexY

            val popScale = 0.30f + 0.72f * easeOutBack((u * 1.35f).coerceIn(0f, 1f))
            val flightStretch = sin(u * PI.toFloat()) * 0.10f
            sx = popScale * (1f - flightStretch * 0.6f)
            sy = popScale * (1f + flightStretch)
            yaw = e * (2f * PI.toFloat())
            roll = (if (startX <= w * 0.5f) 1f else -1f) * sin(u * PI.toFloat()) * 16f
            glow = (1f - u) * 0.45f
        }

        // Phase 2A: Gravity drop from apex to lower screen floor
        t < T_BOUNCE_1 -> {
            val d = ((t - T_APEX) / (T_BOUNCE_1 - T_APEX)).coerceIn(0f, 1f)
            val d2 = d * d
            x = apexX
            y = apexY + (floorY - apexY) * d2
            sx = 1.02f - 0.10f * d2
            sy = 1.02f + 0.14f * d2
            yaw = 0.25f * sin(d * PI.toFloat())
            roll = -6f * sin(d * PI.toFloat())
            glow = 0.20f * d2
        }

        // Phase 2B: Bounce #1 (elastic floor hit -> mid-air hop -> drop to Bounce #2)
        t < T_BOUNCE_2 -> {
            val b = ((t - T_BOUNCE_1) / (T_BOUNCE_2 - T_BOUNCE_1)).coerceIn(0f, 1f)
            val parabola = 4f * b * (1f - b)
            x = apexX + sin(b * PI.toFloat()) * (w * 0.022f)
            y = floorY - (floorY - peak1Y) * parabola
            yaw = easeInOutCubic(b) * PI.toFloat()
            roll = 10f * sin(b * PI.toFloat() * 2f) * (1f - 0.3f * b)
            glow = 0.28f * (1f - b)
        }

        // Phase 2C: Bounce #2 -> graceful lift into burst position
        t < T_HOVER -> {
            val b2 = ((t - T_BOUNCE_2) / (T_HOVER - T_BOUNCE_2)).coerceIn(0f, 1f)
            val lift = easeOutCubic(b2)
            x = apexX - sin(b2 * PI.toFloat()) * (w * 0.015f)
            y = floorY - (floorY - hoverY) * lift
            yaw = PI.toFloat() + lift * PI.toFloat()
            roll = -8f * sin(b2 * PI.toFloat())
            glow = 0.22f * (1f - b2)
        }

        // Phase 2D: Snappy anticipation heartbeat swell right before bursting into mini hearts
        else -> {
            val p = ((t - T_HOVER) / (T_BURST - T_HOVER)).coerceIn(0f, 1f)
            x = apexX
            y = hoverY - sin(p * PI.toFloat() * 0.5f) * (h * 0.015f)
            // Quick inward tuck then radiant swell to 1.32x
            val pulseScale = if (p < 0.35f) {
                val q = p / 0.35f
                1f - 0.12f * sin(q * PI.toFloat())
            } else {
                val q = (p - 0.35f) / 0.65f
                1f + 0.34f * q * q
            }
            sx = pulseScale
            sy = pulseScale
            yaw = 0f
            roll = sin(p * PI.toFloat() * 4f) * 3f * p
            glow = 0.25f + 0.75f * p * p
        }
    }

    // Continuous C∞ Gaussian squash-and-stretch on Bounce #1 and Bounce #2 (keeps bottom planted on floor!)
    val squash1 = gaussianPulse(t, T_BOUNCE_1 + 0.014f, 0.044f)
    val stretch1 = gaussianPulse(t, T_BOUNCE_1 + 0.105f, 0.056f)
    val squash2 = gaussianPulse(t, T_BOUNCE_2 + 0.012f, 0.038f)
    val stretch2 = gaussianPulse(t, T_BOUNCE_2 + 0.090f, 0.050f)

    sx += 0.34f * squash1 - 0.12f * stretch1 + 0.24f * squash2 - 0.09f * stretch2
    sy += -0.28f * squash1 + 0.16f * stretch1 - 0.20f * squash2 + 0.12f * stretch2
    y += baseRadius * (0.28f * squash1 + 0.20f * squash2)
    glow = (glow + 0.65f * squash1 + 0.45f * squash2).coerceAtMost(1f)

    out.x = x
    out.y = y
    out.scaleX = sx.coerceAtLeast(0.25f)
    out.scaleY = sy.coerceAtLeast(0.25f)
    out.yawRad = yaw
    out.rollDeg = roll
    out.glowBoost = glow
}

private fun buildHeartPathInto(
    path: Path,
    unitX: FloatArray,
    unitY: FloatArray,
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float
) {
    path.reset()
    val count = unitX.size
    path.moveTo(cx + unitX[0] * rx, cy + unitY[0] * ry)
    for (i in 1 until count) {
        path.lineTo(cx + unitX[i] * rx, cy + unitY[i] * ry)
    }
    path.close()
}

@Composable
fun NativeHugHologramOverlay(
    sessionId: Int,
    originOffset: Offset? = null,
    captionText: String = "Warm hug sent 💖",
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // IMPORTANT: elapsedSecState is ONLY read inside draw/graphicsLayer blocks -> 0 recompositions/frame!
    val elapsedSecState = remember(sessionId) { mutableFloatStateOf(0f) }
    val isDismissingState = remember(sessionId) { mutableStateOf(false) }
    val exitAlpha = remember(sessionId) { Animatable(1f) }
    val pool = remember { HeartHoloPool() }
    val poseScratch = remember { HeartPose() }
    val trailScratch = remember { HeartPose() }

    fun requestEarlyDismiss() {
        if (isDismissingState.value) return
        isDismissingState.value = true
        HeartHologramSensoryEngine.stopActiveChime()
        scope.launch {
            exitAlpha.animateTo(0f, tween(durationMillis = 180))
            onFinished()
        }
    }

    // Synthesized bounce-and-sparkle chime (auto-released on unmount)
    DisposableEffect(sessionId) {
        val chimeJob = scope.launch {
            HeartHologramSensoryEngine.playHeartBounceChime()
        }
        onDispose {
            chimeJob.cancel()
            HeartHologramSensoryEngine.stopActiveChime()
        }
    }

    // Display-refresh-locked (60–120Hz) animation clock + exact beat-synced haptics
    LaunchedEffect(sessionId) {
        HeartHologramSensoryEngine.triggerHaptic(context, HeartHologramSensoryEngine.HapticCue.LAUNCH)
        var bounce1Fired = false
        var bounce2Fired = false
        var burstFired = false

        val startNanos = withFrameNanos { it }
        while (!isDismissingState.value) {
            val nowNanos = withFrameNanos { it }
            val sec = ((nowNanos - startNanos) / 1_000_000_000f).coerceAtLeast(0f)
            elapsedSecState.floatValue = sec

            if (!bounce1Fired && sec >= T_BOUNCE_1) {
                bounce1Fired = true
                HeartHologramSensoryEngine.triggerHaptic(context, HeartHologramSensoryEngine.HapticCue.BOUNCE_STRONG)
            }
            if (!bounce2Fired && sec >= T_BOUNCE_2) {
                bounce2Fired = true
                HeartHologramSensoryEngine.triggerHaptic(context, HeartHologramSensoryEngine.HapticCue.BOUNCE_SOFT)
            }
            if (!burstFired && sec >= T_BURST) {
                burstFired = true
                HeartHologramSensoryEngine.triggerHaptic(context, HeartHologramSensoryEngine.HapticCue.BURST_HEARTBEAT)
            }

            if (sec >= TOTAL_DURATION_SEC) {
                onFinished()
                break
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { requestEarlyDismiss() }
            )
    ) {
        // Hardware-accelerated single-pass 60–120fps Canvas (reads elapsedSecState ONLY in DrawScope!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sec = elapsedSecState.floatValue
            val exitMult = exitAlpha.value
            if (exitMult <= 0.004f) return@Canvas

            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas
            val minDim = min(w, h)
            val baseRadius = minDim * 0.125f

            val startX = originOffset?.x?.takeIf { it in 24f..(w - 24f) } ?: (w * 0.30f)
            val startY = originOffset?.y?.takeIf { it in 64f..(h - 64f) } ?: (h * 0.56f)
            val floorY = h * 0.775f
            val burstX = w * 0.50f
            val burstY = h * 0.515f

            val enterAlpha = smoothstep(0.0f, 0.16f, sec)
            val endFade = 1f - easeInOutCubic(smoothstep(2.58f, TOTAL_DURATION_SEC, sec))
            val masterAlpha = (enterAlpha * endFade * exitMult).coerceIn(0f, 1f)
            if (masterAlpha <= 0.004f) return@Canvas

            // 1. Soft translucent screen dim (keeps Home brightly readable beneath while hologram pops!)
            val veilAlpha = (0.38f * masterAlpha).coerceIn(0f, 0.42f)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A092B).copy(alpha = veilAlpha * 0.65f),
                        Color(0xFF0A0416).copy(alpha = veilAlpha * 1.05f)
                    ),
                    center = Offset(w * 0.5f, h * 0.55f),
                    radius = maxOf(w, h) * 0.85f
                )
            )

            // 2. Launch spark ring right at the tapped Heart button (0.00s..0.38s)
            if (sec < 0.40f) {
                val lu = (sec / 0.40f).coerceIn(0f, 1f)
                val ringR = minDim * (0.04f + 0.14f * easeOutCubic(lu))
                val ringAlpha = (1f - lu) * (1f - lu) * 0.75f * exitMult
                drawCircle(
                    color = Color(0xFFFB7185).copy(alpha = ringAlpha),
                    radius = ringR,
                    center = Offset(startX, startY),
                    style = Stroke(width = 3.2f * (1f - lu * 0.6f))
                )
                drawCircle(
                    color = Color(0xFF67E8F9).copy(alpha = ringAlpha * 0.7f),
                    radius = ringR * 0.76f,
                    center = Offset(startX, startY),
                    style = Stroke(width = 1.8f)
                )
            }

            // 3. Holographic floor pad + responsive contact shadow + 3D perspective bounce ripples
            drawHolographicFloorEffects(
                sec = sec,
                w = w,
                h = h,
                minDim = minDim,
                floorY = floorY,
                startX = startX,
                startY = startY,
                baseRadius = baseRadius,
                masterAlpha = masterAlpha,
                exitMult = exitMult,
                pool = pool,
                poseScratch = poseScratch
            )

            // 4. Main 3D Flying & Bouncing Holographic Heart + Silky Comet Trail (0.00s .. T_BURST)
            if (sec < T_BURST + 0.04f) {
                val heartFadeOut = if (sec > T_BURST - 0.03f) {
                    1f - smoothstep(T_BURST - 0.03f, T_BURST + 0.03f, sec)
                } else {
                    1f
                }
                val heartAlpha = (smoothstep(0.0f, 0.08f, sec) * heartFadeOut * exitMult).coerceIn(0f, 1f)

                if (heartAlpha > 0.01f) {
                    // Silky framerate-independent glowing holographic ribbon comet trail
                    drawHeartCometTrail(
                        sec = sec,
                        w = w,
                        h = h,
                        startX = startX,
                        startY = startY,
                        baseRadius = baseRadius,
                        alpha = heartAlpha,
                        trailScratch = trailScratch
                    )

                    computeHeartPose(sec, w, h, startX, startY, baseRadius, poseScratch)
                    draw3DHologramHeart(
                        pose = poseScratch,
                        baseRadius = baseRadius,
                        sec = sec,
                        alpha = heartAlpha,
                        pool = pool
                    )
                }
            }

            // 5. Burst Flash + Expanding Prism Shockwave + 40 Floating Mini Hologram Hearts (T_BURST .. END)
            if (sec >= T_BURST) {
                drawHeartBurstAndMiniHearts(
                    dt = sec - T_BURST,
                    w = w,
                    h = h,
                    minDim = minDim,
                    burstX = burstX,
                    burstY = burstY,
                    exitMult = exitMult,
                    pool = pool
                )
            }
        }

        // Delicate floating glowing caption (reads elapsedSecState ONLY in graphicsLayer -> 0 recompositions!)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 58.dp, start = 24.dp, end = 24.dp)
                .graphicsLayer {
                    val sec = elapsedSecState.floatValue
                    val fadeIn = smoothstep(T_BURST + 0.04f, T_BURST + 0.34f, sec)
                    val fadeOut = 1f - smoothstep(2.60f, TOTAL_DURATION_SEC - 0.08f, sec)
                    val a = (fadeIn * fadeOut * exitAlpha.value).coerceIn(0f, 1f)
                    alpha = a
                    translationY = (1f - fadeIn) * 18f
                    scaleX = 0.94f + 0.06f * fadeIn
                    scaleY = 0.94f + 0.06f * fadeIn
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = captionText,
                color = Color(0xFFFFE4EF),
                fontSize = 18.sp,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun DrawScope.drawHolographicFloorEffects(
    sec: Float,
    w: Float,
    h: Float,
    minDim: Float,
    floorY: Float,
    startX: Float,
    startY: Float,
    baseRadius: Float,
    masterAlpha: Float,
    exitMult: Float,
    pool: HeartHoloPool,
    poseScratch: HeartPose
) {
    val floorPadX = w * 0.50f
    val floorContactY = floorY + baseRadius * 0.88f

    // Height-responsive holographic glow shadow on lower floor while heart is falling/bouncing
    if (sec in (T_APEX - 0.10f)..(T_BURST + 0.25f)) {
        val floorEnv = smoothstep(T_APEX - 0.10f, T_APEX + 0.22f, sec) *
            (1f - smoothstep(T_BURST - 0.05f, T_BURST + 0.25f, sec))
        if (floorEnv > 0.01f) {
            computeHeartPose(sec.coerceAtMost(T_BURST), w, h, startX, startY, baseRadius, poseScratch)
            val heightAboveFloor = ((floorY - poseScratch.y) / (h * 0.55f)).coerceIn(0f, 1f)
            val proximity = 1f - heightAboveFloor
            val shadowRx = baseRadius * (0.65f + 0.75f * proximity)
            val shadowRy = shadowRx * 0.28f
            val shadowAlpha = (0.14f + 0.42f * proximity * proximity) * floorEnv * exitMult

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFB7185).copy(alpha = shadowAlpha),
                        Color(0xFF67E8F9).copy(alpha = shadowAlpha * 0.55f),
                        Color.Transparent
                    ),
                    center = Offset(poseScratch.x, floorContactY),
                    radius = shadowRx.coerceAtLeast(1f)
                ),
                topLeft = Offset(poseScratch.x - shadowRx, floorContactY - shadowRy),
                size = Size(shadowRx * 2f, shadowRy * 2f)
            )
        }
    }

    // Bounce #1 & Bounce #2 expanding 3D perspective holographic shockwave rings + floor sparks
    drawFloorBounceRipple(
        dt = sec - T_BOUNCE_1,
        duration = 0.68f,
        cx = floorPadX,
        cy = floorContactY,
        maxRadius = minDim * 0.42f,
        strength = 1.0f,
        exitMult = exitMult * masterAlpha.coerceAtLeast(0.5f),
        pool = pool
    )
    drawFloorBounceRipple(
        dt = sec - T_BOUNCE_2,
        duration = 0.56f,
        cx = floorPadX,
        cy = floorContactY,
        maxRadius = minDim * 0.30f,
        strength = 0.78f,
        exitMult = exitMult * masterAlpha.coerceAtLeast(0.5f),
        pool = pool
    )
}

private fun DrawScope.drawFloorBounceRipple(
    dt: Float,
    duration: Float,
    cx: Float,
    cy: Float,
    maxRadius: Float,
    strength: Float,
    exitMult: Float,
    pool: HeartHoloPool
) {
    if (dt < 0f || dt > duration) return
    val u = (dt / duration).coerceIn(0f, 1f)
    val eased = easeOutCubic(u)
    val fade = (1f - u) * (1f - u) * strength * exitMult
    if (fade <= 0.008f) return

    // Outer rose-pink holographic floor ring
    val rx1 = maxRadius * (0.18f + 0.82f * eased)
    val ry1 = rx1 * 0.28f
    drawOval(
        color = Color(0xFFFB7185).copy(alpha = fade * 0.85f),
        topLeft = Offset(cx - rx1, cy - ry1),
        size = Size(rx1 * 2f, ry1 * 2f),
        style = Stroke(width = (4.5f * (1f - u * 0.65f)).coerceAtLeast(1.2f))
    )

    // Secondary inner cyan hologram prism ring
    val rx2 = maxRadius * (0.12f + 0.64f * eased)
    val ry2 = rx2 * 0.28f
    drawOval(
        color = Color(0xFF67E8F9).copy(alpha = fade * 0.72f),
        topLeft = Offset(cx - rx2, cy - ry2),
        size = Size(rx2 * 2f, ry2 * 2f),
        style = Stroke(width = (2.4f * (1f - u * 0.5f)).coerceAtLeast(1f))
    )

    // Tiny floor sparks bouncing sideways off impact
    val sparkU = (dt / (duration * 0.72f)).coerceIn(0f, 1f)
    if (sparkU < 1f) {
        val sparkFade = (1f - sparkU) * strength * exitMult
        val arc = 4f * sparkU * (1f - sparkU)
        for (spark in pool.floorSparks) {
            val sx = cx + spark.dirSign * maxRadius * spark.spread * 2.8f * easeOutCubic(sparkU)
            val sy = cy - maxRadius * spark.lift * 2.2f * arc
            val r = maxRadius * spark.sizeNorm * (1f - sparkU * 0.45f)
            drawCircle(
                color = (if (spark.isCyan) Color(0xFF67E8F9) else Color(0xFFFFD1E3))
                    .copy(alpha = sparkFade * 0.9f),
                radius = r.coerceAtLeast(1.5f),
                center = Offset(sx, sy)
            )
        }
    }
}

private fun DrawScope.drawHeartCometTrail(
    sec: Float,
    w: Float,
    h: Float,
    startX: Float,
    startY: Float,
    baseRadius: Float,
    alpha: Float,
    trailScratch: HeartPose
) {
    // Only show energetic comet ribbon while moving quickly (launch, drop, and bounces)
    val motionFade = 1f - smoothstep(T_HOVER - 0.04f, T_HOVER + 0.08f, sec)
    if (motionFade <= 0.01f) return

    var prevX = 0f
    var prevY = 0f
    var hasPrev = false

    for (i in 0 until TRAIL_SAMPLES) {
        val sampleT = sec - i * 0.017f
        if (sampleT < 0f) break
        computeHeartPose(sampleT, w, h, startX, startY, baseRadius, trailScratch)
        val frac = 1f - (i.toFloat() / TRAIL_SAMPLES.toFloat())
        val segAlpha = frac * frac * 0.46f * motionFade * alpha

        if (hasPrev && segAlpha > 0.01f) {
            val strokeW = baseRadius * 0.34f * frac
            // Soft outer neon pink ribbon
            drawLine(
                color = Color(0xFFF472B6).copy(alpha = segAlpha * 0.55f),
                start = Offset(prevX, prevY),
                end = Offset(trailScratch.x, trailScratch.y),
                strokeWidth = strokeW * 1.85f,
                cap = StrokeCap.Round
            )
            // Bright cyan-white holographic core thread
            drawLine(
                color = if (i % 2 == 0) {
                    Color(0xFF67E8F9).copy(alpha = segAlpha * 0.65f)
                } else {
                    Color(0xFFFFE4EC).copy(alpha = segAlpha * 0.72f)
                },
                start = Offset(prevX, prevY),
                end = Offset(trailScratch.x, trailScratch.y),
                strokeWidth = (strokeW * 0.58f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
        }
        prevX = trailScratch.x
        prevY = trailScratch.y
        hasPrev = true
    }
}

private fun DrawScope.draw3DHologramHeart(
    pose: HeartPose,
    baseRadius: Float,
    sec: Float,
    alpha: Float,
    pool: HeartHoloPool
) {
    val cosYaw = cos(pose.yawRad)
    val sinYaw = sin(pose.yawRad)

    // Keep minimum visible thickness even at 90° edge-on spin so the 3D hologram never vanishes
    val faceWidthFactor = (abs(cosYaw) * 0.84f + 0.16f)
    val rx = baseRadius * pose.scaleX * faceWidthFactor
    val ry = baseRadius * pose.scaleY
    val extrudeOffsetX = -sinYaw * baseRadius * 0.20f * pose.scaleX

    withTransform({
        translate(left = pose.x, top = pose.y)
        rotate(degrees = pose.rollDeg, pivot = Offset.Zero)
    }) {
        // 1. Volumetric outer holographic bloom aura
        val auraRadius = baseRadius * (1.85f + 0.50f * pose.glowBoost) * maxOf(pose.scaleX, pose.scaleY)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFB7185).copy(alpha = (0.40f + 0.24f * pose.glowBoost) * alpha),
                    Color(0xFF67E8F9).copy(alpha = (0.16f + 0.10f * pose.glowBoost) * alpha),
                    Color.Transparent
                ),
                center = Offset.Zero,
                radius = auraRadius.coerceAtLeast(1f)
            ),
            radius = auraRadius,
            center = Offset.Zero
        )

        // 2. Back 3D Hologram Shell (depth-extruded cyan-violet prism face)
        buildHeartPathInto(
            path = pool.backPath,
            unitX = pool.unitX,
            unitY = pool.unitY,
            cx = extrudeOffsetX,
            cy = 0f,
            rx = rx * 0.98f,
            ry = ry * 0.98f
        )
        drawPath(
            path = pool.backPath,
            color = Color(0xFF38BDF8).copy(alpha = 0.22f * alpha)
        )
        drawPath(
            path = pool.backPath,
            color = Color(0xFF67E8F9).copy(alpha = 0.62f * alpha),
            style = Stroke(width = 2.6f, join = StrokeJoin.Round)
        )

        // 3. Front 3D Translucent Hologram Body
        buildHeartPathInto(
            path = pool.mainPath,
            unitX = pool.unitX,
            unitY = pool.unitY,
            cx = 0f,
            cy = 0f,
            rx = rx,
            ry = ry
        )

        val coreLightColor = Color(
            red = 1f,
            green = (0.76f + 0.22f * pose.glowBoost).coerceAtMost(1f),
            blue = (0.86f + 0.12f * pose.glowBoost).coerceAtMost(1f),
            alpha = (0.84f + 0.14f * pose.glowBoost) * alpha
        )
        drawPath(
            path = pool.mainPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    coreLightColor,
                    Color(0xFFFB7185).copy(alpha = 0.72f * alpha),
                    Color(0xFFDB2777).copy(alpha = 0.42f * alpha)
                ),
                center = Offset(-rx * 0.22f, -ry * 0.26f),
                radius = maxOf(rx, ry, 1f) * 1.45f
            )
        )

        // 4. Clipped Animated Hologram Scanlines + Sweeping Glass Sheen inside the 3D Heart!
        clipPath(pool.mainPath) {
            val scanStep = (ry * 0.15f).coerceAtLeast(6.5f)
            val scanScroll = ((sec * 92f) % scanStep)
            var sy = -ry * 1.15f + scanScroll
            while (sy < ry * 1.15f) {
                drawLine(
                    color = Color(0xFFA5F3FC).copy(alpha = 0.22f * alpha),
                    start = Offset(-rx * 1.2f, sy),
                    end = Offset(rx * 1.2f, sy),
                    strokeWidth = 1.6f
                )
                sy += scanStep
            }

            // Moving diagonal holographic glass reflection shimmer
            val sweepPos = ((sec * 1.6f) % 2.4f) - 1.2f
            val sweepX = sweepPos * rx * 1.8f
            drawLine(
                color = Color.White.copy(alpha = (0.28f + 0.25f * pose.glowBoost) * alpha),
                start = Offset(sweepX - rx * 0.35f, -ry * 1.2f),
                end = Offset(sweepX + rx * 0.35f, ry * 1.2f),
                strokeWidth = (rx * 0.26f).coerceAtLeast(8f)
            )
        }

        // 5. Inner 3D Wireframe Contour Ring (gives unmistakable volumetric hologram depth!)
        buildHeartPathInto(
            path = pool.innerPath,
            unitX = pool.unitX,
            unitY = pool.unitY,
            cx = -extrudeOffsetX * 0.22f,
            cy = 0f,
            rx = rx * 0.64f,
            ry = ry * 0.64f
        )
        drawPath(
            path = pool.innerPath,
            color = Color(0xFFFFF1F2).copy(alpha = (0.42f + 0.25f * pose.glowBoost) * alpha),
            style = Stroke(width = 1.8f, join = StrokeJoin.Round)
        )

        // 6. Dual Chromatic Fresnel Hologram Rim (Cyan prism edge + luminous Rose-White specular edge)
        drawPath(
            path = pool.mainPath,
            color = Color(0xFF67E8F9).copy(alpha = 0.52f * alpha),
            style = Stroke(width = 5.2f, join = StrokeJoin.Round)
        )
        drawPath(
            path = pool.mainPath,
            color = Color(0xFFFFF5F7).copy(alpha = (0.86f + 0.14f * pose.glowBoost) * alpha),
            style = Stroke(width = 2.4f, join = StrokeJoin.Round)
        )
    }
}

private fun DrawScope.drawHeartBurstAndMiniHearts(
    dt: Float,
    w: Float,
    h: Float,
    minDim: Float,
    burstX: Float,
    burstY: Float,
    exitMult: Float,
    pool: HeartHoloPool
) {
    val burstDuration = TOTAL_DURATION_SEC - T_BURST
    if (dt < 0f || dt > burstDuration) return

    // 1. Crisp core bloom flash + expanding holographic prism shockwave ring
    if (dt < 0.56f) {
        val u = (dt / 0.56f).coerceIn(0f, 1f)
        val eased = easeOutCubic(u)
        val flashAlpha = (1f - u) * (1f - u) * exitMult

        val coreR = minDim * (0.08f + 0.36f * eased)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF5F8).copy(alpha = flashAlpha * 0.85f),
                    Color(0xFFFB7185).copy(alpha = flashAlpha * 0.55f),
                    Color(0xFF67E8F9).copy(alpha = flashAlpha * 0.22f),
                    Color.Transparent
                ),
                center = Offset(burstX, burstY),
                radius = coreR.coerceAtLeast(1f)
            ),
            radius = coreR,
            center = Offset(burstX, burstY)
        )

        val ringR = minDim * (0.07f + 0.46f * eased)
        drawCircle(
            color = Color(0xFFFDA4AF).copy(alpha = flashAlpha * 0.78f),
            radius = ringR,
            center = Offset(burstX, burstY),
            style = Stroke(width = (4.0f * (1f - u * 0.7f)).coerceAtLeast(1f))
        )
        drawCircle(
            color = Color(0xFF67E8F9).copy(alpha = flashAlpha * 0.60f),
            radius = ringR * 0.84f,
            center = Offset(burstX, burstY),
            style = Stroke(width = 1.8f)
        )
    }

    // 2. Smooth radial burst with air-drag -> buoyant floating upward mini hologram hearts!
    val dragDisplacement = (1f - exp((-dt * 3.05f).toDouble()).toFloat()) / 3.05f
    val popIn = easeOutBack((dt / 0.14f).coerceIn(0f, 1f))
    val flutterRamp = smoothstep(0.12f, 0.55f, dt)

    for (heart in pool.burstHearts) {
        val fadeStart = burstDuration * (0.48f + heart.fadeBias)
        val fadeEnd = burstDuration * (0.86f + heart.fadeBias * 0.6f)
        val pAlpha = (1f - smoothstep(fadeStart, fadeEnd, dt)) * exitMult
        if (pAlpha <= 0.01f) continue

        val flutterX = sin(dt * heart.flutterFreq + heart.phase) * minDim * heart.flutterAmp * flutterRamp
        val px = burstX + heart.dirX * minDim * heart.speed * 1.48f * dragDisplacement + flutterX
        val py = burstY +
            heart.dirY * minDim * heart.speed * 1.38f * dragDisplacement -
            minDim * heart.floatUpSpeed * dt * (0.65f + 0.55f * dt)

        // Skip offscreen particles cleanly
        if (px < -80f || px > w + 80f || py < -80f || py > h + 80f) continue

        // 3D hologram flip shimmer as each mini heart floats upward
        val spinCos = cos(dt * heart.spinSpeed + heart.phase)
        val flipWidth = (abs(spinCos) * 0.78f + 0.22f)
        val shrinkOut = 0.78f + 0.22f * pAlpha
        val radius = minDim * heart.sizeNorm * heart.depthScale * popIn * shrinkOut
        val rx = radius * flipWidth
        val ry = radius
        val tiltDeg = sin(dt * heart.flutterFreq + heart.phase) * 18f

        withTransform({
            translate(left = px, top = py)
            rotate(degrees = tiltDeg, pivot = Offset.Zero)
        }) {
            // Soft outer mini-heart glow
            drawCircle(
                color = heart.color.copy(alpha = 0.22f * pAlpha),
                radius = radius * 1.55f,
                center = Offset.Zero
            )

            buildHeartPathInto(
                path = pool.miniPath,
                unitX = pool.unitX,
                unitY = pool.unitY,
                cx = 0f,
                cy = 0f,
                rx = rx,
                ry = ry
            )

            // Translucent glowing hologram body
            drawPath(
                path = pool.miniPath,
                color = heart.color.copy(alpha = 0.68f * pAlpha)
            )
            // Crisp holographic prism rim
            drawPath(
                path = pool.miniPath,
                color = heart.rimColor.copy(alpha = 0.90f * pAlpha),
                style = Stroke(width = (1.5f * heart.depthScale).coerceAtLeast(1f), join = StrokeJoin.Round)
            )
        }
    }

    // 3. Twinkling holographic prism sparkles floating around the mini hearts
    for (sp in pool.sparkles) {
        val spFade = (1f - smoothstep(burstDuration * 0.42f, burstDuration * 0.88f, dt)) * exitMult
        if (spFade <= 0.01f) continue

        val twinkle = 0.45f + 0.55f * (sin(dt * sp.twinkleFreq + sp.phase) * 0.5f + 0.5f)
        val sx = burstX + cos(sp.angle) * minDim * sp.speed * 1.45f * dragDisplacement
        val sy = burstY + sin(sp.angle) * minDim * sp.speed * 1.35f * dragDisplacement -
            minDim * sp.driftUp * dt * 1.25f

        val r = minDim * sp.radiusNorm * twinkle
        val a = spFade * twinkle
        drawCircle(
            color = sp.color.copy(alpha = a * 0.35f),
            radius = r * 2.6f,
            center = Offset(sx, sy)
        )
        drawCircle(
            color = Color.White.copy(alpha = a * 0.92f),
            radius = r.coerceAtLeast(1.4f),
            center = Offset(sx, sy)
        )
    }
}
