package com.kashish.world

import android.content.Context
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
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
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Real-time Android-native 3D Hologram Hug Animation Overlay:
 * - Softly dims the Home screen with a translucent dark-violet veil so Home stays visible beneath.
 * - Projects a volumetric 3D holographic scene (perspective camera + smooth 3D orbit + depth sorting)
 *   showing a sad boy in cool blue aura tightly hugged by a glowing rose-pink girl, transforming his
 *   aura into radiant warm rose-gold surrounded by rising 3D hearts & projector rings.
 * - Uses a real-time Android 13+ (API 33+) AGSL RuntimeShader (scanlines, chromatic hologram edge,
 *   projector flicker shimmer) with an automatic GPU additive glow fallback on API 23–32.
 * - Synchronizes a gentle on-device synthesized romantic chime + dual-beat heartbeat vibration.
 */

private const val TOTAL_DURATION_SEC = 4.60f
private const val HUG_IMPACT_SEC = 1.55f

// AGSL post-processing shader for authentic translucent 3D holographic optics (Android 13+ / API 33+)
private const val HOLOGRAM_AGSL_SOURCE = """
    uniform shader contents;
    uniform float2 resolution;
    uniform float time;
    uniform float intensity;

    half4 main(float2 fragCoord) {
        float2 safeRes = max(resolution, float2(1.0, 1.0));
        float2 uv = fragCoord / safeRes;

        // Subtle holographic micro-drift wave
        float wave = sin(uv.y * 28.0 - time * 5.2) * 0.65 * intensity;
        float2 p = float2(fragCoord.x + wave, fragCoord.y);

        // Soft RGB chromatic fringe for real holographic prism depth
        float shift = (1.35 + 0.45 * sin(time * 7.0 + uv.y * 12.0)) * intensity;
        half4 baseSample = contents.eval(p);
        half4 leftSample = contents.eval(float2(p.x - shift, p.y));
        half4 rightSample = contents.eval(float2(p.x + shift, p.y));

        half r = mix(baseSample.r, rightSample.r, half(0.42 * intensity));
        half g = baseSample.g;
        half b = mix(baseSample.b, leftSample.b, half(0.46 * intensity));
        half a = max(baseSample.a, max(leftSample.a, rightSample.a) * half(0.55));

        // Fine moving holographic scanlines + subtle emitter shimmer
        float scan = 0.87 + 0.13 * sin(fragCoord.y * 0.95 - time * 16.0);
        float flicker = 0.96 + 0.04 * sin(time * 23.0 + uv.y * 4.0);
        float boost = (1.0 + 0.14 * intensity) * scan * flicker;

        half3 color = half3(r, g, b) * half(boost);
        return half4(color, a);
    }
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun buildHologramRenderEffect(
    shader: RuntimeShader,
    widthPx: Float,
    heightPx: Float,
    timeSec: Float,
    intensity: Float
): androidx.compose.ui.graphics.RenderEffect? {
    if (widthPx <= 1f || heightPx <= 1f) return null
    return try {
        shader.setFloatUniform("resolution", widthPx, heightPx)
        shader.setFloatUniform("time", timeSec)
        shader.setFloatUniform("intensity", intensity.coerceIn(0f, 1f))
        RenderEffect.createRuntimeShaderEffect(shader, "contents").asComposeRenderEffect()
    } catch (_: Exception) {
        null
    }
}

private object HugHologramSensoryEngine {
    private val activeTrackRef = AtomicReference<AudioTrack?>(null)

    fun triggerHeartbeatVibration(context: Context, isClimax: Boolean) {
        try {
            val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator ?: return
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            }
            val timings = if (isClimax) {
                longArrayOf(0L, 70L, 105L, 115L)
            } else {
                longArrayOf(0L, 50L, 90L, 80L)
            }
            val amplitudes = if (isClimax) {
                intArrayOf(0, 190, 0, 255)
            } else {
                intArrayOf(0, 130, 0, 195)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, -1)
            }
        } catch (_: Exception) {
            // Silently ignore if device lacks vibrator hardware or permission
        }
    }

    /**
     * Synthesizes a soft, dreamy romantic bell/harp arpeggio (C5 - E5 - G5 - B5 - E6) in PCM
     * and plays it via static AudioTrack without interrupting existing media sessions.
     */
    suspend fun playSoftRomanticChime() {
        withContext(Dispatchers.Default) {
            stopActiveChime()
            try {
                val sampleRate = 24_000
                val durationSec = 2.4f
                val totalSamples = (sampleRate * durationSec).toInt()
                val pcm = ShortArray(totalSamples)

                // Soft dreamy major-9th ascending chime chord (startSec, freqHz, amplitude, decayRate)
                val notes = arrayOf(
                    floatArrayOf(0.00f, 523.25f, 0.24f, 2.2f), // C5
                    floatArrayOf(0.14f, 659.25f, 0.22f, 2.1f), // E5
                    floatArrayOf(0.28f, 783.99f, 0.20f, 2.0f), // G5
                    floatArrayOf(0.44f, 987.77f, 0.17f, 1.9f), // B5
                    floatArrayOf(1.48f, 1046.50f, 0.20f, 1.8f), // C6 warm hug shimmer
                    floatArrayOf(1.56f, 1318.51f, 0.16f, 1.7f)  // E6 warm bloom
                )

                val twoPi = (2.0 * PI).toFloat()
                for (i in 0 until totalSamples) {
                    val t = i.toFloat() / sampleRate.toFloat()
                    var mix = 0f
                    for (note in notes) {
                        val dt = t - note[0]
                        if (dt >= 0f) {
                            val attack = min(1f, dt / 0.025f)
                            val env = attack * exp((-dt * note[3]).toDouble()).toFloat()
                            val freq = note[1]
                            val fundamental = sin(twoPi * freq * dt)
                            val softOvertone = 0.24f * sin(twoPi * freq * 2.0f * dt)
                            val airShimmer = 0.07f * sin(twoPi * freq * 3.0f * dt)
                            mix += (fundamental + softOvertone + airShimmer) * env * note[2]
                        }
                    }
                    // Gentle master fade-out at end to eliminate any click
                    val tailFade = if (t > durationSec - 0.18f) {
                        ((durationSec - t) / 0.18f).coerceIn(0f, 1f)
                    } else {
                        1f
                    }
                    val clamped = (mix * tailFade * 0.72f).coerceIn(-0.95f, 0.95f)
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
                // Gracefully skip audio on restricted audio hardware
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

private data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
}

private fun lerpVec3(a: Vec3, b: Vec3, t: Float): Vec3 =
    Vec3(
        a.x + (b.x - a.x) * t,
        a.y + (b.y - a.y) * t,
        a.z + (b.z - a.z) * t
    )

private fun easeInOutCubic(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).pow(3) / 2f
}

private fun easeOutQuint(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return 1f - (1f - t).pow(5)
}

private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private data class ProjectedPoint(val x: Float, val y: Float, val z: Float, val scale: Float)

private class HoloCamera(
    val centerX: Float,
    val centerY: Float,
    val focalScale: Float,
    val camDist: Float,
    yawRad: Float,
    pitchRad: Float
) {
    private val cosY = cos(yawRad)
    private val sinY = sin(yawRad)
    private val cosP = cos(pitchRad)
    private val sinP = sin(pitchRad)

    fun project(p: Vec3): ProjectedPoint {
        // Rotate around Y (camera orbit) then X (subtle downward viewing tilt)
        val rx = p.x * cosY + p.z * sinY
        val rz1 = -p.x * sinY + p.z * cosY
        val ry = p.y * cosP - rz1 * sinP
        val rz = p.y * sinP + rz1 * cosP

        val depth = (camDist - rz).coerceAtLeast(1.1f)
        val persp = focalScale / depth
        return ProjectedPoint(
            x = centerX + rx * persp,
            y = centerY - ry * persp,
            z = rz,
            scale = persp
        )
    }
}

private sealed class HoloDrawable(val depthZ: Float) {
    class Capsule(
        val a: ProjectedPoint,
        val b: ProjectedPoint,
        val radiusPx: Float,
        val color: Color,
        val coreColor: Color,
        val alpha: Float,
        depthZ: Float
    ) : HoloDrawable(depthZ)

    class Sphere(
        val center: ProjectedPoint,
        val radiusPx: Float,
        val color: Color,
        val coreColor: Color,
        val alpha: Float,
        val drawWireRings: Boolean,
        depthZ: Float
    ) : HoloDrawable(depthZ)

    class Ribbon(
        val points: List<ProjectedPoint>,
        val strokePx: Float,
        val color: Color,
        val alpha: Float,
        depthZ: Float
    ) : HoloDrawable(depthZ)

    class HeartParticle(
        val pos: ProjectedPoint,
        val sizePx: Float,
        val color: Color,
        val alpha: Float,
        val tiltRad: Float,
        depthZ: Float
    ) : HoloDrawable(depthZ)

    class SparkleMote(
        val pos: ProjectedPoint,
        val radiusPx: Float,
        val color: Color,
        val alpha: Float,
        depthZ: Float
    ) : HoloDrawable(depthZ)
}

private data class ParticleSeed(
    val angle: Float,
    val radius: Float,
    val speedY: Float,
    val phase: Float,
    val size: Float,
    val isHeart: Boolean
)

@Composable
fun NativeHugHologramOverlay(
    sessionId: Int,
    captionText: String = "Warmest hug sent to Jay 💖",
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var elapsedSec by remember(sessionId) { mutableFloatStateOf(0f) }
    var isDismissing by remember(sessionId) { mutableStateOf(false) }
    val exitAlpha = remember(sessionId) { Animatable(1f) }

    val particleSeeds = remember {
        List(58) { idx ->
            val golden = (idx * 2.399963f)
            val frac = ((idx * 37) % 100) / 100f
            ParticleSeed(
                angle = golden,
                radius = 0.24f + 0.85f * frac,
                speedY = 0.22f + 0.36f * (((idx * 53) % 100) / 100f),
                phase = ((idx * 71) % 100) / 100f,
                size = 0.55f + 0.85f * (((idx * 29) % 100) / 100f),
                isHeart = idx < 22
            )
        }
    }

    val agslShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                RuntimeShader(HOLOGRAM_AGSL_SOURCE)
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    fun requestEarlyDismiss() {
        if (isDismissing) return
        isDismissing = true
        HugHologramSensoryEngine.stopActiveChime()
        scope.launch {
            exitAlpha.animateTo(0f, tween(durationMillis = 220))
            onFinished()
        }
    }

    // Play soft romantic chime + release cleanly on unmount
    DisposableEffect(sessionId) {
        val chimeJob = scope.launch {
            HugHologramSensoryEngine.playSoftRomanticChime()
        }
        onDispose {
            chimeJob.cancel()
            HugHologramSensoryEngine.stopActiveChime()
        }
    }

    // Display-refresh-locked (60–120fps) animation clock + synchronized heartbeat haptics
    LaunchedEffect(sessionId) {
        HugHologramSensoryEngine.triggerHeartbeatVibration(context, isClimax = false)
        var climaxFired = false
        val startNanos = withFrameNanos { it }
        while (!isDismissing) {
            val nowNanos = withFrameNanos { it }
            val sec = ((nowNanos - startNanos) / 1_000_000_000f).coerceAtLeast(0f)
            elapsedSec = sec

            if (!climaxFired && sec >= HUG_IMPACT_SEC) {
                climaxFired = true
                HugHologramSensoryEngine.triggerHeartbeatVibration(context, isClimax = true)
            }

            if (sec >= TOTAL_DURATION_SEC) {
                onFinished()
                break
            }
        }
    }

    // Master envelopes for dim veil, hologram projection, hug transition, and dissolve
    val enterEnvelope = easeOutQuint(smoothstep(0.0f, 0.48f, elapsedSec))
    val dissolveEnvelope = 1f - easeInOutCubic(smoothstep(3.85f, TOTAL_DURATION_SEC, elapsedSec))
    val masterAlpha = (enterEnvelope * dissolveEnvelope * exitAlpha.value).coerceIn(0f, 1f)

    // Soft translucent dimming of Home screen (keeps Home layout clearly visible beneath!)
    val veilAlpha = (0.58f * masterAlpha).coerceIn(0f, 0.62f)
    val captionAlpha = (
        smoothstep(1.75f, 2.25f, elapsedSec) *
            (1f - smoothstep(3.80f, 4.35f, elapsedSec)) *
            exitAlpha.value
        ).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { requestEarlyDismiss() }
            )
    ) {
        // Layer 1: Soft Translucent Dimming Veil with gentle radial vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF140A24).copy(alpha = veilAlpha * 0.72f),
                            Color(0xFF090514).copy(alpha = veilAlpha),
                            Color(0xFF04020B).copy(alpha = (veilAlpha * 1.15f).coerceAtMost(0.72f))
                        )
                    )
                )
        )

        // Layer 2: Real-Time 3D Hologram Canvas + Android 13+ AGSL RuntimeShader optics
        val shaderIntensity = (0.85f * masterAlpha).coerceIn(0f, 1f)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && agslShader != null) {
                        val fx = buildHologramRenderEffect(
                            shader = agslShader,
                            widthPx = size.width,
                            heightPx = size.height,
                            timeSec = elapsedSec,
                            intensity = shaderIntensity
                        )
                        if (fx != null) {
                            renderEffect = fx
                        }
                    }
                }
        ) {
            if (masterAlpha > 0.005f) {
                drawHugHologramScene(
                    elapsedSec = elapsedSec,
                    masterAlpha = masterAlpha,
                    particleSeeds = particleSeeds,
                    useFallbackScanlines = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || agslShader == null
                )
            }
        }

        // Layer 3: Delicate Glowing Caption below the projector base
        if (captionAlpha > 0.01f) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 52.dp, start = 24.dp, end = 24.dp)
                    .graphicsLayer {
                        alpha = captionAlpha
                        translationY = (1f - captionAlpha) * 14f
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
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap anywhere to return",
                    color = Color(0xFFF9A8D4).copy(alpha = 0.68f),
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun DrawScope.drawHugHologramScene(
    elapsedSec: Float,
    masterAlpha: Float,
    particleSeeds: List<ParticleSeed>,
    useFallbackScanlines: Boolean
) {
    val w = size.width
    val h = size.height
    val minDim = min(w, h)
    val focalScale = minDim * 1.18f

    // Normalized narrative phases across 4.60s
    val beamRise = easeOutQuint(smoothstep(0.05f, 0.58f, elapsedSec))
    val approachT = easeInOutCubic(smoothstep(0.42f, HUG_IMPACT_SEC, elapsedSec))
    val hugLockT = easeInOutCubic(smoothstep(1.38f, 1.92f, elapsedSec))
    val warmthShiftT = easeInOutCubic(smoothstep(HUG_IMPACT_SEC, 2.55f, elapsedSec))
    val dissolveProgress = smoothstep(3.75f, TOTAL_DURATION_SEC, elapsedSec)

    // Rhythmic comforting breathing & tight squeeze pulse during embrace
    val hugSqueeze = if (elapsedSec >= HUG_IMPACT_SEC) {
        val hugTime = elapsedSec - HUG_IMPACT_SEC
        (sin(hugTime * 3.8f) * 0.5f + 0.5f) * hugLockT
    } else {
        0f
    }

    // Smooth 3D perspective camera orbit (unmistakable volumetric depth!)
    val orbitYaw = (
        -0.30f * (1f - approachT) +
            0.34f * sin(smoothstep(0.35f, 4.4f, elapsedSec) * PI.toFloat() * 1.18f)
        )
    val orbitPitch = 0.10f - 0.04f * hugLockT
    val camDist = 4.75f - 0.52f * hugLockT
    val camera = HoloCamera(
        centerX = w * 0.5f,
        centerY = h * 0.53f,
        focalScale = focalScale,
        camDist = camDist,
        yawRad = orbitYaw,
        pitchRad = orbitPitch
    )

    // Color palettes: Sad Boy (icy blue -> warm rose-gold) & Girl (radiant rose-pink)
    val boyCoolOuter = Color(0xFF38BDF8)
    val boyCoolCore = Color(0xFF93C5FD)
    val boyWarmOuter = Color(0xFFFB7185)
    val boyWarmCore = Color(0xFFFDE68A)
    val boyColor = lerp(boyCoolOuter, boyWarmOuter, warmthShiftT)
    val boyCore = lerp(boyCoolCore, boyWarmCore, warmthShiftT)

    val girlColor = lerp(Color(0xFFF472B6), Color(0xFFFB7185), warmthShiftT * 0.55f)
    val girlCore = lerp(Color(0xFFFCE7F3), Color(0xFFFDE68A), warmthShiftT * 0.5f)
    val sharedGold = Color(0xFFFBBF24)

    // 1. Hologram Projector Base Rings & Volumetric Upward Light Cone
    drawProjectorBaseAndCone(
        camera = camera,
        elapsedSec = elapsedSec,
        beamRise = beamRise,
        warmthShiftT = warmthShiftT,
        masterAlpha = masterAlpha
    )

    // 2. Expanding 3D Impact Shockwave Ring at exact moment of Tight Hug (1.55s)
    if (elapsedSec >= HUG_IMPACT_SEC && elapsedSec <= HUG_IMPACT_SEC + 1.35f) {
        val waveT = ((elapsedSec - HUG_IMPACT_SEC) / 1.35f).coerceIn(0f, 1f)
        val waveEase = easeOutQuint(waveT)
        val ringRadius = 0.18f + waveEase * 1.48f
        val ringAlpha = ((1f - waveT) * (1f - waveT) * 0.85f * masterAlpha).coerceIn(0f, 1f)
        draw3DEnergyRing(
            camera = camera,
            center = Vec3(0f, 0.22f, 0f),
            radius = ringRadius,
            color = lerp(Color(0xFFF472B6), sharedGold, waveT),
            alpha = ringAlpha,
            strokePx = 4.2f * (1f - waveT * 0.55f),
            dashSegments = 0
        )
    }

    // 3. Build depth-sorted 3D articulated skeletons for Sad Boy & Girl + 3D Hearts/Sparkles
    val drawables = ArrayList<HoloDrawable>(140)
    val figureAlpha = (beamRise * masterAlpha * (1f - dissolveProgress * 0.7f)).coerceIn(0f, 1f)
    val dissolveLiftY = dissolveProgress * dissolveProgress * 0.35f

    if (figureAlpha > 0.01f) {
        // Boy position: starts left, leans gently inward as she embraces him
        val boyX = -0.46f + 0.33f * approachT + 0.02f * hugSqueeze
        val boyZ = -0.04f
        addArticulatedBoy3D(
            out = drawables,
            camera = camera,
            basePos = Vec3(boyX, -0.78f + dissolveLiftY, boyZ),
            sadness = (1f - hugLockT).coerceIn(0f, 1f),
            hugLock = hugLockT,
            squeeze = hugSqueeze,
            color = boyColor,
            coreColor = boyCore,
            alpha = figureAlpha
        )

        // Girl position: glides gracefully from right into tight embrace
        val girlX = 0.86f - 0.74f * approachT - 0.02f * hugSqueeze
        val girlZ = 0.04f
        val walkBob = sin(approachT * PI.toFloat() * 4f) * 0.032f * (1f - hugLockT) * smoothstep(0.42f, 0.65f, elapsedSec)
        addArticulatedGirl3D(
            out = drawables,
            camera = camera,
            basePos = Vec3(girlX, -0.78f + walkBob + dissolveLiftY, girlZ),
            approach = approachT,
            hugLock = hugLockT,
            squeeze = hugSqueeze,
            elapsedSec = elapsedSec,
            color = girlColor,
            coreColor = girlCore,
            alpha = figureAlpha
        )

        // Radiant Shared Heart Core between their chests during the tight hug
        if (hugLockT > 0.05f) {
            val heartPulse = 1f + 0.16f * sin((elapsedSec - HUG_IMPACT_SEC) * 6.4f).coerceAtLeast(0f)
            val heartCenter = camera.project(Vec3(0f, 0.25f + dissolveLiftY, 0.16f))
            val heartSize = 0.145f * heartCenter.scale * hugLockT * heartPulse
            drawables.add(
                HoloDrawable.HeartParticle(
                    pos = heartCenter,
                    sizePx = heartSize,
                    color = lerp(Color(0xFFFB7185), sharedGold, 0.45f),
                    alpha = (hugLockT * masterAlpha * 0.95f).coerceIn(0f, 1f),
                    tiltRad = 0f,
                    depthZ = heartCenter.z + 0.25f
                )
            )
        }
    }

    // 4. 3D Orbiting Hologram Hearts & Rising Stardust Particles
    for (seed in particleSeeds) {
        val activeThreshold = if (seed.isHeart) hugLockT else beamRise
        if (activeThreshold <= 0.02f) continue

        val life = ((elapsedSec * seed.speedY + seed.phase) % 1f)
        val spiralAngle = seed.angle + elapsedSec * (if (seed.isHeart) 0.95f else 0.55f)
        val spreadRadius = seed.radius * (0.55f + 0.55f * life) * (1f + dissolveProgress * 0.5f)
        val yPos = -0.75f + life * 1.95f + dissolveLiftY
        val p3d = Vec3(
            x = cos(spiralAngle) * spreadRadius,
            y = yPos,
            z = sin(spiralAngle) * spreadRadius
        )
        val proj = camera.project(p3d)
        val fadeLife = sin(life * PI.toFloat()).coerceIn(0f, 1f)
        val pAlpha = (fadeLife * activeThreshold * masterAlpha * (if (seed.isHeart) 0.88f else 0.65f)).coerceIn(0f, 1f)
        if (pAlpha <= 0.01f) continue

        if (seed.isHeart) {
            val heartColor = lerp(Color(0xFFFB7185), sharedGold, (seed.phase * 0.7f + warmthShiftT * 0.3f).coerceIn(0f, 1f))
            drawables.add(
                HoloDrawable.HeartParticle(
                    pos = proj,
                    sizePx = (0.042f * seed.size * proj.scale).coerceIn(4f, 34f),
                    color = heartColor,
                    alpha = pAlpha,
                    tiltRad = sin(elapsedSec * 2.2f + seed.angle) * 0.22f,
                    depthZ = proj.z
                )
            )
        } else {
            val moteColor = lerp(boyCoolCore, sharedGold, warmthShiftT)
            drawables.add(
                HoloDrawable.SparkleMote(
                    pos = proj,
                    radiusPx = (0.011f * seed.size * proj.scale).coerceIn(1.5f, 8f),
                    color = moteColor,
                    alpha = pAlpha,
                    depthZ = proj.z
                )
            )
        }
    }

    // Depth-sort back-to-front (smaller Z = farther from camera) for authentic 3D occlusion
    drawables.sortBy { it.depthZ }

    for (item in drawables) {
        when (item) {
            is HoloDrawable.Capsule -> drawHoloCapsule(item)
            is HoloDrawable.Sphere -> drawHoloSphere(item)
            is HoloDrawable.Ribbon -> drawHoloRibbon(item)
            is HoloDrawable.HeartParticle -> drawHoloHeart(item)
            is HoloDrawable.SparkleMote -> drawHoloSparkle(item)
        }
    }

    // 5. Fallback Hologram Scanline Overlay for Android 6–12 (API 23–32 where AGSL isn't present)
    if (useFallbackScanlines) {
        val scanAlpha = (0.09f * masterAlpha).coerceIn(0f, 0.12f)
        val stepPx = 9f
        val offsetPx = (elapsedSec * 42f) % stepPx
        var y = h * 0.14f + offsetPx
        val endY = h * 0.86f
        while (y < endY) {
            drawLine(
                color = Color(0xFFF9A8D4).copy(alpha = scanAlpha),
                start = Offset(w * 0.14f, y),
                end = Offset(w * 0.86f, y),
                strokeWidth = 1.2f,
                blendMode = BlendMode.Plus
            )
            y += stepPx
        }
    }
}

private fun DrawScope.drawProjectorBaseAndCone(
    camera: HoloCamera,
    elapsedSec: Float,
    beamRise: Float,
    warmthShiftT: Float,
    masterAlpha: Float
) {
    val baseCenter3D = Vec3(0f, -0.86f, 0f)
    val baseProj = camera.project(baseCenter3D)
    val topProj = camera.project(Vec3(0f, 0.98f, 0f))

    val beamColor = lerp(Color(0xFF38BDF8), Color(0xFFF472B6), warmthShiftT * 0.85f)
    val beamCore = lerp(Color(0xFF93C5FD), Color(0xFFFDE68A), warmthShiftT)

    // Translucent volumetric projector cone rising upward from emitter ring
    val baseHalfW = 0.56f * baseProj.scale * beamRise
    val topHalfW = 1.18f * topProj.scale * beamRise
    val coneTopY = baseProj.y + (topProj.y - baseProj.y) * beamRise

    val conePath = Path().apply {
        moveTo(baseProj.x - baseHalfW, baseProj.y)
        lineTo(topProj.x - topHalfW, coneTopY)
        lineTo(topProj.x + topHalfW, coneTopY)
        lineTo(baseProj.x + baseHalfW, baseProj.y)
        close()
    }
    drawPath(
        path = conePath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                beamColor.copy(alpha = 0.08f * masterAlpha * beamRise),
                beamColor.copy(alpha = 0.20f * masterAlpha * beamRise),
                beamCore.copy(alpha = 0.30f * masterAlpha * beamRise)
            ),
            startY = coneTopY,
            endY = baseProj.y
        ),
        blendMode = BlendMode.Plus
    )

    // Concentric 3D glowing hologram emitter rings
    val ringScale = beamRise.coerceAtLeast(0.05f)
    draw3DEnergyRing(
        camera = camera,
        center = baseCenter3D,
        radius = 0.72f * ringScale,
        color = beamColor,
        alpha = 0.75f * masterAlpha,
        strokePx = 3.2f,
        dashSegments = 0
    )
    draw3DEnergyRing(
        camera = camera,
        center = Vec3(0f, -0.84f, 0f),
        radius = 0.54f * ringScale,
        color = beamCore,
        alpha = 0.65f * masterAlpha,
        strokePx = 2.2f,
        dashSegments = 18,
        angleOffset = elapsedSec * 0.9f
    )
    draw3DEnergyRing(
        camera = camera,
        center = Vec3(0f, -0.89f, 0f),
        radius = 0.92f * ringScale,
        color = beamColor,
        alpha = 0.36f * masterAlpha,
        strokePx = 1.8f,
        dashSegments = 24,
        angleOffset = -elapsedSec * 0.55f
    )

    // Soft central emitter glow pool
    val poolR = (0.62f * baseProj.scale * ringScale).coerceAtLeast(10f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                beamCore.copy(alpha = 0.42f * masterAlpha),
                beamColor.copy(alpha = 0.16f * masterAlpha),
                Color.Transparent
            ),
            center = Offset(baseProj.x, baseProj.y),
            radius = poolR
        ),
        topLeft = Offset(baseProj.x - poolR, baseProj.y - poolR * 0.32f),
        size = Size(poolR * 2f, poolR * 0.64f),
        blendMode = BlendMode.Plus
    )
}

private fun DrawScope.draw3DEnergyRing(
    camera: HoloCamera,
    center: Vec3,
    radius: Float,
    color: Color,
    alpha: Float,
    strokePx: Float,
    dashSegments: Int,
    angleOffset: Float = 0f
) {
    if (alpha <= 0.01f || radius <= 0.01f) return
    val steps = if (dashSegments > 0) dashSegments * 2 else 44
    val twoPi = (2.0 * PI).toFloat()

    if (dashSegments > 0) {
        for (i in 0 until steps step 2) {
            val a0 = angleOffset + twoPi * (i.toFloat() / steps)
            val a1 = angleOffset + twoPi * ((i + 1).toFloat() / steps)
            val p0 = camera.project(Vec3(center.x + cos(a0) * radius, center.y, center.z + sin(a0) * radius))
            val p1 = camera.project(Vec3(center.x + cos(a1) * radius, center.y, center.z + sin(a1) * radius))
            drawLine(
                color = color.copy(alpha = alpha),
                start = Offset(p0.x, p0.y),
                end = Offset(p1.x, p1.y),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
                blendMode = BlendMode.Plus
            )
        }
    } else {
        val path = Path()
        for (i in 0..steps) {
            val a = angleOffset + twoPi * (i.toFloat() / steps)
            val pt = camera.project(Vec3(center.x + cos(a) * radius, center.y, center.z + sin(a) * radius))
            if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(
            path = path,
            color = color.copy(alpha = alpha * 0.35f),
            style = Stroke(width = strokePx * 2.8f, cap = StrokeCap.Round),
            blendMode = BlendMode.Plus
        )
        drawPath(
            path = path,
            color = color.copy(alpha = alpha),
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
            blendMode = BlendMode.Plus
        )
    }
}

private fun addCapsule3D(
    out: MutableList<HoloDrawable>,
    camera: HoloCamera,
    start: Vec3,
    end: Vec3,
    radiusWorld: Float,
    color: Color,
    coreColor: Color,
    alpha: Float
) {
    val pa = camera.project(start)
    val pb = camera.project(end)
    val avgScale = (pa.scale + pb.scale) * 0.5f
    val avgZ = (pa.z + pb.z) * 0.5f
    out.add(
        HoloDrawable.Capsule(
            a = pa,
            b = pb,
            radiusPx = (radiusWorld * avgScale).coerceAtLeast(2f),
            color = color,
            coreColor = coreColor,
            alpha = alpha,
            depthZ = avgZ
        )
    )
}

private fun addSphere3D(
    out: MutableList<HoloDrawable>,
    camera: HoloCamera,
    center: Vec3,
    radiusWorld: Float,
    color: Color,
    coreColor: Color,
    alpha: Float,
    drawWireRings: Boolean = true
) {
    val pc = camera.project(center)
    out.add(
        HoloDrawable.Sphere(
            center = pc,
            radiusPx = (radiusWorld * pc.scale).coerceAtLeast(3f),
            color = color,
            coreColor = coreColor,
            alpha = alpha,
            drawWireRings = drawWireRings,
            depthZ = pc.z
        )
    )
}

private fun addArticulatedBoy3D(
    out: MutableList<HoloDrawable>,
    camera: HoloCamera,
    basePos: Vec3,
    sadness: Float,
    hugLock: Float,
    squeeze: Float,
    color: Color,
    coreColor: Color,
    alpha: Float
) {
    // Feet & Legs
    val leftFoot = basePos + Vec3(-0.10f, 0.0f, -0.02f)
    val rightFoot = basePos + Vec3(0.10f, 0.0f, 0.02f)
    val leftKnee = basePos + Vec3(-0.09f, 0.38f, 0.02f)
    val rightKnee = basePos + Vec3(0.09f, 0.38f, 0.04f)
    val pelvis = basePos + Vec3(0.0f, 0.74f, 0.0f)

    // Slumped spine when sad -> straightens tenderly into embrace
    val slumpForward = sadness * 0.08f
    val hugLeanRight = hugLock * (0.06f + 0.015f * squeeze)
    val chest = pelvis + Vec3(hugLeanRight * 0.65f, 0.44f - sadness * 0.03f, slumpForward)
    val neck = chest + Vec3(hugLeanRight * 0.9f, 0.14f, slumpForward * 0.7f)

    // Head bowed down when sad; tilts tenderly toward girl's head during hug
    val headSad = neck + Vec3(0.03f, 0.12f, 0.10f)
    val headHug = neck + Vec3(0.07f + 0.015f * squeeze, 0.17f, 0.03f)
    val head = lerpVec3(headSad, headHug, hugLock)

    // Shoulders
    val leftShoulder = chest + Vec3(-0.14f, 0.06f - sadness * 0.035f, -0.10f)
    val rightShoulder = chest + Vec3(0.14f, 0.06f - sadness * 0.035f, 0.10f)

    // Arms: drooping/held low when sad -> wrapping snugly around girl's back during hug!
    val leftElbowSad = leftShoulder + Vec3(-0.04f, -0.24f, -0.02f)
    val leftHandSad = leftElbowSad + Vec3(0.08f, -0.22f, 0.09f)
    val leftElbowHug = leftShoulder + Vec3(0.20f, -0.07f, -0.16f)
    val leftHandHug = leftElbowHug + Vec3(0.19f + 0.02f * squeeze, 0.02f, 0.16f)

    val rightElbowSad = rightShoulder + Vec3(0.04f, -0.24f, 0.04f)
    val rightHandSad = rightElbowSad + Vec3(-0.04f, -0.22f, 0.08f)
    val rightElbowHug = rightShoulder + Vec3(0.20f, -0.06f, 0.16f)
    val rightHandHug = rightElbowHug + Vec3(0.17f + 0.02f * squeeze, 0.04f, -0.14f)

    val leftElbow = lerpVec3(leftElbowSad, leftElbowHug, hugLock)
    val leftHand = lerpVec3(leftHandSad, leftHandHug, hugLock)
    val rightElbow = lerpVec3(rightElbowSad, rightElbowHug, hugLock)
    val rightHand = lerpVec3(rightHandSad, rightHandHug, hugLock)

    // Legs & Torso
    addCapsule3D(out, camera, leftFoot, leftKnee, 0.052f, color, coreColor, alpha * 0.90f)
    addCapsule3D(out, camera, leftKnee, pelvis + Vec3(-0.07f, 0f, -0.01f), 0.062f, color, coreColor, alpha * 0.92f)
    addCapsule3D(out, camera, rightFoot, rightKnee, 0.052f, color, coreColor, alpha * 0.90f)
    addCapsule3D(out, camera, rightKnee, pelvis + Vec3(0.07f, 0f, 0.01f), 0.062f, color, coreColor, alpha * 0.92f)

    // Sculpted holographic torso + shoulder bridge
    addCapsule3D(out, camera, pelvis, chest, 0.125f, color, coreColor, alpha * 0.96f)
    addCapsule3D(out, camera, leftShoulder, rightShoulder, 0.068f, color, coreColor, alpha * 0.92f)
    addCapsule3D(out, camera, chest, neck, 0.055f, color, coreColor, alpha * 0.90f)

    // Arms
    addCapsule3D(out, camera, leftShoulder, leftElbow, 0.048f, color, coreColor, alpha * 0.92f)
    addCapsule3D(out, camera, leftElbow, leftHand, 0.043f, color, coreColor, alpha * 0.94f)
    addCapsule3D(out, camera, rightShoulder, rightElbow, 0.048f, color, coreColor, alpha * 0.94f)
    addCapsule3D(out, camera, rightElbow, rightHand, 0.043f, color, coreColor, alpha * 0.96f)

    // Head with subtle holographic latitude rings
    addSphere3D(out, camera, head, 0.132f, color, coreColor, alpha, drawWireRings = true)
}

private fun addArticulatedGirl3D(
    out: MutableList<HoloDrawable>,
    camera: HoloCamera,
    basePos: Vec3,
    approach: Float,
    hugLock: Float,
    squeeze: Float,
    elapsedSec: Float,
    color: Color,
    coreColor: Color,
    alpha: Float
) {
    // Graceful stride during approach -> standing close on slight tiptoe during tight hug
    val stride = sin(approach * PI.toFloat() * 4f) * 0.09f * (1f - hugLock)
    val leftFoot = basePos + Vec3(-0.07f - stride, 0.0f, -0.02f)
    val rightFoot = basePos + Vec3(0.07f + stride, 0.0f, 0.02f)
    val leftKnee = basePos + Vec3(-0.06f - stride * 0.45f, 0.35f, 0.02f)
    val rightKnee = basePos + Vec3(0.06f + stride * 0.45f, 0.35f, 0.03f)
    val waist = basePos + Vec3(0.0f, 0.72f, 0.0f)

    // Eager affectionate forward lean toward the sad boy
    val leanLeft = -0.05f * approach - 0.07f * hugLock - 0.02f * squeeze
    val chest = waist + Vec3(leanLeft, 0.38f, 0.0f)
    val neck = chest + Vec3(leanLeft * 0.55f, 0.12f, 0.0f)

    // Head tilts lovingly onto his shoulder/chest during the hug
    val headApproach = neck + Vec3(-0.03f, 0.15f, 0.0f)
    val headHug = neck + Vec3(-0.10f - 0.015f * squeeze, 0.13f, 0.04f)
    val head = lerpVec3(headApproach, headHug, hugLock)

    // Shoulders
    val backShoulder = chest + Vec3(0.04f, 0.04f, -0.11f)
    val frontShoulder = chest + Vec3(-0.04f, 0.04f, 0.11f)

    // Arms: reaching wide open as she approaches -> wrapping tightly around his neck/shoulders!
    val backElbowOpen = backShoulder + Vec3(-0.18f, -0.02f, -0.11f)
    val backHandOpen = backElbowOpen + Vec3(-0.20f, 0.05f, 0.02f)
    val backElbowHug = backShoulder + Vec3(-0.22f, 0.04f, -0.14f)
    val backHandHug = backElbowHug + Vec3(-0.16f - 0.02f * squeeze, 0.06f, 0.17f)

    val frontElbowOpen = frontShoulder + Vec3(-0.18f, -0.02f, 0.12f)
    val frontHandOpen = frontElbowOpen + Vec3(-0.20f, 0.06f, -0.01f)
    val frontElbowHug = frontShoulder + Vec3(-0.22f, 0.05f, 0.14f)
    val frontHandHug = frontElbowHug + Vec3(-0.18f - 0.02f * squeeze, 0.07f, -0.15f)

    val backElbow = lerpVec3(backElbowOpen, backElbowHug, hugLock)
    val backHand = lerpVec3(backHandOpen, backHandHug, hugLock)
    val frontElbow = lerpVec3(frontElbowOpen, frontElbowHug, hugLock)
    val frontHand = lerpVec3(frontHandOpen, frontHandHug, hugLock)

    // Lower legs
    addCapsule3D(out, camera, leftFoot, leftKnee, 0.042f, color, coreColor, alpha * 0.85f)
    addCapsule3D(out, camera, rightFoot, rightKnee, 0.042f, color, coreColor, alpha * 0.85f)

    // Flowing holographic 3D dress pleats (7 light ribbons flaring gracefully from waist to hem)
    val pleatCount = 7
    val twoPi = (2.0 * PI).toFloat()
    for (i in 0 until pleatCount) {
        val ang = twoPi * (i.toFloat() / pleatCount) + 0.25f
        val sway = sin(elapsedSec * 3.1f + ang) * 0.022f + (1f - hugLock) * 0.035f
        val pTop = waist + Vec3(cos(ang) * 0.085f, 0.04f, sin(ang) * 0.075f)
        val pMid = waist + Vec3(cos(ang) * 0.165f + sway * 0.5f, -0.20f, sin(ang) * 0.145f)
        val pHem = waist + Vec3(cos(ang) * 0.235f + sway, -0.44f, sin(ang) * 0.21f)
        val pts = listOf(camera.project(pTop), camera.project(pMid), camera.project(pHem))
        out.add(
            HoloDrawable.Ribbon(
                points = pts,
                strokePx = (0.024f * pts[1].scale).coerceIn(2.2f, 9f),
                color = lerp(color, coreColor, 0.35f),
                alpha = alpha * 0.72f,
                depthZ = pts[1].z
            )
        )
    }

    // Torso & shoulders
    addCapsule3D(out, camera, waist, chest, 0.102f, color, coreColor, alpha * 0.96f)
    addCapsule3D(out, camera, backShoulder, frontShoulder, 0.056f, color, coreColor, alpha * 0.92f)
    addCapsule3D(out, camera, chest, neck, 0.046f, color, coreColor, alpha * 0.90f)

    // Embracing Arms
    addCapsule3D(out, camera, backShoulder, backElbow, 0.040f, color, coreColor, alpha * 0.92f)
    addCapsule3D(out, camera, backElbow, backHand, 0.036f, color, coreColor, alpha * 0.94f)
    addCapsule3D(out, camera, frontShoulder, frontElbow, 0.041f, color, coreColor, alpha * 0.96f)
    addCapsule3D(out, camera, frontElbow, frontHand, 0.037f, color, coreColor, alpha * 0.98f)

    // Head
    addSphere3D(out, camera, head, 0.122f, color, coreColor, alpha, drawWireRings = true)

    // Flowing 3D Holographic Hair Strands trailing gracefully from crown past shoulders
    for (hIdx in 0 until 6) {
        val spread = (hIdx - 2.5f) * 0.048f
        val drift = sin(elapsedSec * 3.4f + hIdx * 0.9f) * 0.022f + (1f - hugLock) * 0.065f
        val h0 = head + Vec3(0.05f, 0.07f, spread * 0.65f)
        val h1 = head + Vec3(0.14f + drift * 0.5f, -0.05f, spread * 1.15f)
        val h2 = head + Vec3(0.19f + drift, -0.23f, spread * 1.45f)
        val h3 = head + Vec3(0.22f + drift * 1.3f, -0.37f, spread * 1.35f)
        val pts = listOf(camera.project(h0), camera.project(h1), camera.project(h2), camera.project(h3))
        out.add(
            HoloDrawable.Ribbon(
                points = pts,
                strokePx = (0.018f * pts[1].scale).coerceIn(1.8f, 6.5f),
                color = lerp(color, coreColor, 0.45f),
                alpha = alpha * 0.80f,
                depthZ = pts[1].z - 0.02f
            )
        )
    }
}

private fun DrawScope.drawHoloCapsule(item: HoloDrawable.Capsule) {
    val start = Offset(item.a.x, item.a.y)
    val end = Offset(item.b.x, item.b.y)
    val r = item.radiusPx.coerceAtLeast(2f)

    // Outer translucent holographic bloom
    drawLine(
        color = item.color.copy(alpha = (item.alpha * 0.24f).coerceIn(0f, 1f)),
        start = start,
        end = end,
        strokeWidth = r * 3.1f,
        cap = StrokeCap.Round,
        blendMode = BlendMode.Plus
    )
    // Mid translucent energy volume
    drawLine(
        color = item.color.copy(alpha = (item.alpha * 0.56f).coerceIn(0f, 1f)),
        start = start,
        end = end,
        strokeWidth = r * 1.85f,
        cap = StrokeCap.Round,
        blendMode = BlendMode.Plus
    )
    // Bright luminous inner filament / Fresnel core
    drawLine(
        color = item.coreColor.copy(alpha = (item.alpha * 0.85f).coerceIn(0f, 1f)),
        start = start,
        end = end,
        strokeWidth = (r * 0.68f).coerceAtLeast(1.8f),
        cap = StrokeCap.Round,
        blendMode = BlendMode.Plus
    )
}

private fun DrawScope.drawHoloSphere(item: HoloDrawable.Sphere) {
    val c = Offset(item.center.x, item.center.y)
    val r = item.radiusPx.coerceAtLeast(3f)

    // Volumetric glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                item.coreColor.copy(alpha = (item.alpha * 0.78f).coerceIn(0f, 1f)),
                item.color.copy(alpha = (item.alpha * 0.48f).coerceIn(0f, 1f)),
                item.color.copy(alpha = (item.alpha * 0.14f).coerceIn(0f, 1f)),
                Color.Transparent
            ),
            center = c,
            radius = r * 1.95f
        ),
        radius = r * 1.95f,
        center = c,
        blendMode = BlendMode.Plus
    )

    // Crisp Fresnel holographic rim
    drawCircle(
        color = item.coreColor.copy(alpha = (item.alpha * 0.85f).coerceIn(0f, 1f)),
        radius = r,
        center = c,
        style = Stroke(width = (r * 0.11f).coerceIn(1.5f, 3.4f)),
        blendMode = BlendMode.Plus
    )

    if (item.drawWireRings) {
        // Subtle 3D holographic contour bands across the sphere
        drawOval(
            color = item.coreColor.copy(alpha = (item.alpha * 0.34f).coerceIn(0f, 1f)),
            topLeft = Offset(c.x - r * 0.94f, c.y - r * 0.30f),
            size = Size(r * 1.88f, r * 0.60f),
            style = Stroke(width = 1.3f),
            blendMode = BlendMode.Plus
        )
    }
}

private fun DrawScope.drawHoloRibbon(item: HoloDrawable.Ribbon) {
    if (item.points.size < 2) return
    val path = Path().apply {
        moveTo(item.points[0].x, item.points[0].y)
        for (i in 1 until item.points.size - 1) {
            val midX = (item.points[i].x + item.points[i + 1].x) * 0.5f
            val midY = (item.points[i].y + item.points[i + 1].y) * 0.5f
            quadraticBezierTo(item.points[i].x, item.points[i].y, midX, midY)
        }
        val last = item.points.last()
        lineTo(last.x, last.y)
    }
    drawPath(
        path = path,
        color = item.color.copy(alpha = (item.alpha * 0.32f).coerceIn(0f, 1f)),
        style = Stroke(width = item.strokePx * 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        blendMode = BlendMode.Plus
    )
    drawPath(
        path = path,
        color = item.color.copy(alpha = item.alpha.coerceIn(0f, 1f)),
        style = Stroke(width = item.strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
        blendMode = BlendMode.Plus
    )
}

private fun DrawScope.drawHoloHeart(item: HoloDrawable.HeartParticle) {
    val s = item.sizePx.coerceAtLeast(3f)
    val cx = item.pos.x
    val cy = item.pos.y
    val cosT = cos(item.tiltRad)
    val sinT = sin(item.tiltRad)

    fun rot(dx: Float, dy: Float): Offset =
        Offset(cx + dx * cosT - dy * sinT, cy + dx * sinT + dy * cosT)

    val path = Path().apply {
        val bottom = rot(0f, s * 0.85f)
        val topMid = rot(0f, -s * 0.25f)
        val leftCtrl1 = rot(-s * 1.15f, s * 0.20f)
        val leftCtrl2 = rot(-s * 0.95f, -s * 0.95f)
        val rightCtrl1 = rot(s * 0.95f, -s * 0.95f)
        val rightCtrl2 = rot(s * 1.15f, s * 0.20f)
        moveTo(bottom.x, bottom.y)
        cubicTo(leftCtrl1.x, leftCtrl1.y, leftCtrl2.x, leftCtrl2.y, topMid.x, topMid.y)
        cubicTo(rightCtrl1.x, rightCtrl1.y, rightCtrl2.x, rightCtrl2.y, bottom.x, bottom.y)
        close()
    }

    // Soft radial bloom behind heart
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                item.color.copy(alpha = (item.alpha * 0.45f).coerceIn(0f, 1f)),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = s * 1.75f
        ),
        radius = s * 1.75f,
        center = Offset(cx, cy),
        blendMode = BlendMode.Plus
    )
    // Translucent fill + luminous edge stroke
    drawPath(
        path = path,
        color = item.color.copy(alpha = (item.alpha * 0.42f).coerceIn(0f, 1f)),
        blendMode = BlendMode.Plus
    )
    drawPath(
        path = path,
        color = Color(0xFFFFF1F2).copy(alpha = (item.alpha * 0.92f).coerceIn(0f, 1f)),
        style = Stroke(width = (s * 0.14f).coerceIn(1.2f, 3.2f), join = StrokeJoin.Round),
        blendMode = BlendMode.Plus
    )
}

private fun DrawScope.drawHoloSparkle(item: HoloDrawable.SparkleMote) {
    val c = Offset(item.pos.x, item.pos.y)
    val r = item.radiusPx.coerceAtLeast(1.5f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = item.alpha.coerceIn(0f, 1f)),
                item.color.copy(alpha = (item.alpha * 0.5f).coerceIn(0f, 1f)),
                Color.Transparent
            ),
            center = c,
            radius = r * 2.6f
        ),
        radius = r * 2.6f,
        center = c,
        blendMode = BlendMode.Plus
    )
}
