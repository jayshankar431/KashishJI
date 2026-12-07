package com.kashish.world

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private val GAME_TABS = listOf(
    "runaway" to "Be My Love? 💖",
    "quiz" to "Heart Quiz",
    "catch" to "Catch Hearts",
    "memory" to "Memory Match",
    "spin" to "Spin Wheel",
    "scratch" to "Scratch Card",
    "meter" to "Love Meter",
    "truth" to "Truth or Dare"
)

@Composable
fun NativeGamesScreen(
    site: NativeSiteConfig,
    bottomInsetDp: Int,
    onBack: () -> Unit,
    onNavigateTab: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    val t = LocalKashishTheme.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var activeGameIdx by remember { mutableIntStateOf(0) }
    val activeGame = GAME_TABS.getOrNull(activeGameIdx)?.first ?: "runaway"

    if (!site.features.games) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            KashishSurfaceCard(shape = RoundedCornerShape(26.dp)) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Mini-Games section is currently paused.",
                        color = t.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = t.accent,
                            contentColor = t.accentText
                        )
                    ) {
                        Text("Back to Rooms", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = (bottomInsetDp + 28).dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header matching Web's Playful Moments
        item(key = "games_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Playful Moments",
                    color = t.text,
                    fontSize = 26.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "\"Laughter is the shortest distance between two hearts.\"",
                    color = t.textSoft,
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Bouncy Spring Game Selector Tabs
        item(key = "games_tabs") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
            ) {
                itemsIndexed(GAME_TABS, key = { _, pair -> pair.first }) { idx, (id, label) ->
                    val isSelected = activeGameIdx == idx
                    val pillScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.04f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "gameTabScale"
                    )
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = pillScale
                                scaleY = pillScale
                            }
                            .height(44.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isSelected) t.accent else t.card)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) t.accent else t.cardBorder,
                                shape = RoundedCornerShape(999.dp)
                            )
                            .kashishTouchClickable(pressedScale = 0.94f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeGameIdx = idx
                                if (id == "quiz") {
                                    NativeCloudActions.logActivityAsync(
                                        context,
                                        "🎮 ${site.name} is playing the Quiz Game",
                                        "game"
                                    )
                                }
                            }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) t.accentText else t.text,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Active Game Container with Buttery Bouncy Spring Transition
        item(key = "game_card") {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                AnimatedContent(
                    targetState = activeGameIdx,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        val enterSlide = slideInHorizontally(
                            animationSpec = spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            initialOffsetX = { fullWidth -> if (forward) fullWidth / 3 else -fullWidth / 3 }
                        ) + fadeIn(tween(220)) + scaleIn(
                            initialScale = 0.94f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                        val exitSlide = slideOutHorizontally(
                            animationSpec = tween(180),
                            targetOffsetX = { fullWidth -> if (forward) -fullWidth / 4 else fullWidth / 4 }
                        ) + fadeOut(tween(150)) + scaleOut(targetScale = 0.95f, animationSpec = tween(150))
                        (enterSlide togetherWith exitSlide).using(SizeTransform(clip = false))
                    },
                    label = "activeGameSpringTransition"
                ) { targetIdx ->
                    val gameId = GAME_TABS.getOrNull(targetIdx)?.first ?: "runaway"
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (gameId) {
                            "runaway" -> NativeRunawayGame(site.name)
                            "quiz" -> NativeHeartQuizGame(site.name)
                            "catch" -> NativeCatchHeartsGame(site.name)
                            "memory" -> NativeMemoryMatchGame(site.name)
                            "spin" -> NativeSpinWheelGame(site.compliments)
                            "scratch" -> NativeScratchCardGame(site.name)
                            "meter" -> NativeLoveMeterGame(site.name)
                            "truth" -> NativeTruthOrDareGame()
                        }
                    }
                }
            }
        }

        val bottomSlots = site.dynamicSlots["games_bottom"].orEmpty()
        if (bottomSlots.isNotEmpty()) {
            item(key = "games_bottom_slots") {
                NativeDynamicSlotList(bottomSlots, onNavigateTab, onPlayMusicQuery)
            }
        }
    }
}

/* =========================================================================
   1. BE MY LOVE? (RUNAWAY & SHRINKING PROPOSAL GAME — FULL WEB PARITY)
   ========================================================================= */
private data class FloatingPopHeart(
    val id: Long,
    val xFraction: Float
)

@Composable
private fun NativeRunawayGame(name: String) {
    val t = LocalKashishTheme.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val maxAttempts = 12
    val noHints = remember {
        listOf(
            "Take your time... but I think you already know the answer 😉",
            "Oops! Wrong button, cutie. Try the big one 😄",
            "Hey, what are you doing? Press YES please 🙈",
            "Oho! Just agree already, please? 🥺",
            "Come on, you're making me blush 😳",
            "Even the hearts are saying yes now 💗",
            "Be honest, your finger slipped, right? 😏",
            "See? The YES button is growing because it believes in us 💪",
            "I'll share my dessert with you if you press YES 🍰",
            "The No button is getting scared of you 😭",
            "Last warning: the YES button is about to take over 😤",
            "Okay okay... the No button is almost gone 🫣",
            "No more No. Destiny has spoken: it's YES 💖"
        )
    }

    var attemptCount by remember { mutableIntStateOf(0) }
    var hasAgreed by remember { mutableStateOf(false) }
    var hasMovedInitial by remember { mutableStateOf(false) }
    var noTargetXFraction by remember { mutableFloatStateOf(0.5f) }
    var noTargetYFraction by remember { mutableFloatStateOf(0.76f) }
    var lastDodgeMs by remember { mutableLongStateOf(0L) }
    val popHearts = remember { mutableStateListOf<FloatingPopHeart>() }
    val shakeAnim = remember { Animatable(0f) }

    val isFinalState = attemptCount >= maxAttempts

    // Buttery bouncy spring scale for YES button & shrinking NO button
    val yesScale by animateFloatAsState(
        targetValue = if (isFinalState) 1f else (1f + attemptCount * 0.11f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "yesSpringScale"
    )
    val noScale by animateFloatAsState(
        targetValue = max(0.22f, 1f - attemptCount * 0.075f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "noSpringScale"
    )

    // Spring-animated X/Y fractions for the runaway No button
    val animNoX by animateFloatAsState(
        targetValue = noTargetXFraction,
        animationSpec = spring(
            dampingRatio = 0.56f,
            stiffness = 340f
        ),
        label = "noRunawayX"
    )
    val animNoY by animateFloatAsState(
        targetValue = noTargetYFraction,
        animationSpec = spring(
            dampingRatio = 0.56f,
            stiffness = 340f
        ),
        label = "noRunawayY"
    )

    fun dodgeNo() {
        if (attemptCount >= maxAttempts || hasAgreed) return
        val now = System.currentTimeMillis()
        if (now - lastDodgeMs < 240L) return
        lastDodgeMs = now

        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val nextCount = attemptCount + 1
        attemptCount = nextCount
        hasMovedInitial = true

        // Pick a new position inside the arena that avoids the center YES button
        var candidateX = noTargetXFraction
        var candidateY = noTargetYFraction
        for (i in 0 until 18) {
            val rx = 0.12f + Random.nextFloat() * 0.76f
            val ry = 0.12f + Random.nextFloat() * 0.76f
            val distFromCenter = hypot(rx - 0.5f, ry - 0.45f)
            val distFromPrev = hypot(rx - noTargetXFraction, ry - noTargetYFraction)
            if (distFromCenter > 0.25f && distFromPrev > 0.18f) {
                candidateX = rx
                candidateY = ry
                break
            }
        }
        noTargetXFraction = candidateX
        noTargetYFraction = candidateY

        // Trigger hint shake animation
        scope.launch {
            shakeAnim.snapTo(0f)
            shakeAnim.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
            shakeAnim.snapTo(0f)
        }

        // Spawn floating pop heart
        val heartId = now + Random.nextLong(1000L)
        val heart = FloatingPopHeart(id = heartId, xFraction = 0.15f + Random.nextFloat() * 0.70f)
        popHearts.add(heart)
        scope.launch {
            delay(1050L)
            popHearts.removeAll { it.id == heartId }
        }
    }

    fun handleYes() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        hasAgreed = true
        Toast.makeText(context, "Officially Mine! 💍💑💖", Toast.LENGTH_SHORT).show()
        NativeCloudActions.logActivityAsync(
            context,
            "🎮 $name completed the Proposal Game with YES, I WILL! 💍💖",
            "game"
        )
    }

    AnimatedContent(
        targetState = hasAgreed,
        transitionSpec = {
            (fadeIn(tween(260)) + scaleIn(
                initialScale = 0.85f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )) togetherWith (fadeOut(tween(180)) + scaleOut(targetScale = 0.92f))
        },
        label = "runawayProposalState"
    ) { agreed ->
        if (!agreed) {
            val shakeOffset = sin(shakeAnim.value * PI.toFloat() * 4f) * 7f
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = t.accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "THE MOST SPECIAL QUESTION",
                        color = t.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                }

                Text(
                    text = "Will you be mine, $name? 💖",
                    color = t.text,
                    fontSize = 24.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                // Shaking & fading playful hint message
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .graphicsLayer { translationX = shakeOffset },
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = noHints[min(attemptCount, noHints.lastIndex)],
                        transitionSpec = {
                            (fadeIn(tween(200)) + slideInVertically { it / 2 }) togetherWith
                                fadeOut(tween(140))
                        },
                        label = "hintTextAnim"
                    ) { hint ->
                        Text(
                            text = hint,
                            color = t.textSoft,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }

                // 300dp Interactive Proposal Arena
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(t.accent.copy(alpha = 0.06f))
                        .border(1.dp, t.cardBorder, RoundedCornerShape(24.dp))
                ) {
                    val arenaW = maxWidth
                    val arenaH = maxHeight

                    val infinitePulse = rememberInfiniteTransition(label = "yesPulse")
                    val finalPulseScale by infinitePulse.animateFloat(
                        initialValue = 0.98f,
                        targetValue = 1.03f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(750, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "finalPulseScale"
                    )

                    // YES Button (Center, grows with bouncy spring, fills arena at 12 attempts)
                    val yesWidth by animateDpAsState(
                        targetValue = if (isFinalState) (arenaW - 28.dp) else 190.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "yesBtnW"
                    )
                    val yesHeight by animateDpAsState(
                        targetValue = if (isFinalState) (arenaH - 28.dp) else 54.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "yesBtnH"
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = if (!hasMovedInitial && !isFinalState) (-26).dp else 0.dp)
                            .size(width = yesWidth, height = yesHeight)
                            .graphicsLayer {
                                val s = if (isFinalState) finalPulseScale else yesScale
                                scaleX = s
                                scaleY = s
                            }
                            .shadow(
                                elevation = if (isFinalState) 18.dp else 10.dp,
                                shape = RoundedCornerShape(24.dp),
                                ambientColor = t.accent,
                                spotColor = t.accent
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(t.accent, Color(0xFFEC4899))
                                )
                            )
                            .kashishTouchClickable(pressedScale = 0.94f) {
                                handleYes()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "YES, I WILL! 🥰💍",
                            color = t.accentText,
                            fontSize = if (isFinalState) 21.sp else 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Floating Pop Hearts on every No dodge
                    popHearts.forEach { h ->
                        FloatingPopHeartBubble(
                            keyId = h.id,
                            xOffset = (arenaW - 36.dp) * h.xFraction,
                            startY = arenaH * 0.55f
                        )
                    }

                    // NO Button (Runaway + Shrinking with Bouncy Spring)
                    if (!isFinalState) {
                        val noBtnW = 92.dp
                        val noBtnH = 42.dp
                        val targetOffsetX = if (hasMovedInitial) {
                            ((arenaW - noBtnW) * animNoX).coerceIn(10.dp, (arenaW - noBtnW - 10.dp).coerceAtLeast(10.dp))
                        } else {
                            (arenaW - noBtnW) / 2f
                        }
                        val targetOffsetY = if (hasMovedInitial) {
                            ((arenaH - noBtnH) * animNoY).coerceIn(10.dp, (arenaH - noBtnH - 10.dp).coerceAtLeast(10.dp))
                        } else {
                            arenaH / 2f + 36.dp
                        }

                        Box(
                            modifier = Modifier
                                .offset(x = targetOffsetX, y = targetOffsetY)
                                .graphicsLayer {
                                    scaleX = noScale
                                    scaleY = noScale
                                }
                                .size(width = noBtnW, height = noBtnH)
                                .clip(RoundedCornerShape(999.dp))
                                .background(t.card)
                                .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                                .pointerInput(attemptCount) {
                                    detectTapGestures(
                                        onPress = {
                                            dodgeNo()
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No 🙈",
                                color = t.text,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            // CELEBRATION STATE (Exact Web Parity)
            val infiniteTransition = rememberInfiniteTransition(label = "celebrationAnim")
            val heartBeatScale by infiniteTransition.animateFloat(
                initialValue = 0.94f,
                targetValue = 1.12f,
                animationSpec = infiniteRepeatable(
                    animation = tween(560, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "heartBeatScale"
            )
            val partyBounceY by infiniteTransition.animateFloat(
                initialValue = -6f,
                targetValue = 6f,
                animationSpec = infiniteRepeatable(
                    animation = tween(620, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "partyBounceY"
            )
            val starRotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "starRotation"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(116.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .graphicsLayer {
                                scaleX = heartBeatScale
                                scaleY = heartBeatScale
                            }
                            .clip(CircleShape)
                            .background(t.cardSubtle)
                            .border(2.dp, t.cardBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = t.accent,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Celebration,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .graphicsLayer { translationY = partyBounceY }
                            .size(30.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFB7185),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .graphicsLayer { translationY = -partyBounceY }
                            .size(28.dp)
                    )
                }

                Text(
                    text = "Officially Mine! 💍💑💖",
                    color = t.accent,
                    fontSize = 27.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "\"I knew it. You just made my whole world brighter. I promise to cherish you forever, $name.\"",
                    color = t.text,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Cursive,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer { rotationZ = starRotation }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .height(46.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.cardSubtle)
                        .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                        .kashishTouchClickable(pressedScale = 0.94f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            attemptCount = 0
                            hasAgreed = false
                            hasMovedInitial = false
                            noTargetXFraction = 0.5f
                            noTargetYFraction = 0.76f
                        }
                        .padding(horizontal = 26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Play Again 💘",
                        color = t.accent,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingPopHeartBubble(
    keyId: Long,
    xOffset: androidx.compose.ui.unit.Dp,
    startY: androidx.compose.ui.unit.Dp
) {
    val progress = remember(keyId) { Animatable(0f) }
    LaunchedEffect(keyId) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(950, easing = FastOutSlowInEasing)
        )
    }
    Icon(
        imageVector = Icons.Rounded.Favorite,
        contentDescription = null,
        tint = Color(0xFFFB7185),
        modifier = Modifier
            .offset(
                x = xOffset,
                y = startY - (95.dp * progress.value)
            )
            .graphicsLayer {
                alpha = (1f - progress.value).coerceIn(0f, 1f)
                val s = 0.7f + 0.55f * sin(progress.value * PI.toFloat())
                scaleX = s
                scaleY = s
            }
            .size(24.dp)
    )
}

/* =========================================================================
   2. LOVE & FRIENDSHIP QUIZ (5 QUESTIONS — FULL WEB PARITY)
   ========================================================================= */
private data class NativeQuizQuestion(
    val q: String,
    val options: List<String>
)

@Composable
private fun NativeHeartQuizGame(name: String) {
    val t = LocalKashishTheme.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val questions = remember(name) {
        listOf(
            NativeQuizQuestion(
                q = "What is the most charming thing about you, $name?",
                options = listOf(
                    "Your bright laughter that lights up a room",
                    "Your gentle kindness towards everyone",
                    "The quiet warmth in your eyes",
                    "Literally all of the above! 🌸"
                )
            ),
            NativeQuizQuestion(
                q = "If we were spending a cozy quiet evening together, what would we do?",
                options = listOf(
                    "Listen to our favorite music and talk for hours",
                    "Watch a comforting movie with warm treats",
                    "Stargaze from a rooftop wrapped in blankets",
                    "Share stories and laugh until our cheeks hurt"
                )
            ),
            NativeQuizQuestion(
                q = "What secret superpower do you bring into my life?",
                options = listOf(
                    "Making a bad day turn sunny in one second",
                    "Bringing calm whenever life feels chaotic",
                    "Making my heart smile without saying a word",
                    "Being genuinely unforgettable"
                )
            ),
            NativeQuizQuestion(
                q = "Which dessert perfectly matches your personality?",
                options = listOf(
                    "Warm chocolate cake with strawberries",
                    "Sweet honey glazed cinnamon roll",
                    "Vanilla ice cream on a sunny afternoon",
                    "Cotton candy in a pastel pink dream"
                )
            ),
            NativeQuizQuestion(
                q = "How rare is someone like you in this big universe?",
                options = listOf(
                    "One in a million",
                    "One in eight billion",
                    "A once-in-a-lifetime shooting star",
                    "Infinite and truly irreplaceable ✨"
                )
            )
        )
    }

    var currentQ by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    val progressFraction by animateFloatAsState(
        targetValue = (currentQ + 1).toFloat() / questions.size.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "quizProgressSpring"
    )

    AnimatedContent(
        targetState = isFinished,
        transitionSpec = {
            (fadeIn(tween(240)) + scaleIn(
                initialScale = 0.90f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )) togetherWith fadeOut(tween(150))
        },
        label = "quizFinishAnim"
    ) { finished ->
        if (!finished) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${currentQ + 1} of ${questions.size}",
                        color = t.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Heart Connection Quiz",
                        color = t.textSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Spring Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.cardSubtle)
                        .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.accent)
                    )
                }

                AnimatedContent(
                    targetState = currentQ,
                    transitionSpec = {
                        (slideInHorizontally(
                            animationSpec = spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            initialOffsetX = { it / 2 }
                        ) + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(150),
                                targetOffsetX = { -it / 3 }
                            ) + fadeOut(tween(140)))
                    },
                    label = "quizQuestionSlide"
                ) { qIndex ->
                    val qItem = questions[qIndex]
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = qItem.q,
                            color = t.text,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 24.sp
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        qItem.options.forEachIndexed { idx, opt ->
                            val badgeChar = ('A'.code + idx).toChar().toString()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(t.card)
                                    .border(1.dp, t.cardBorder, RoundedCornerShape(16.dp))
                                    .kashishTouchClickable(pressedScale = 0.96f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (currentQ < questions.lastIndex) {
                                            currentQ++
                                        } else {
                                            isFinished = true
                                            Toast.makeText(
                                                context,
                                                "Quiz Complete! 💖✨",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            NativeCloudActions.logActivityAsync(
                                                context,
                                                "🎮 $name completed the Quiz Game with score: 100",
                                                "game"
                                            )
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(t.cardSubtle)
                                        .border(1.dp, t.cardBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = badgeChar,
                                        color = t.accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = opt,
                                    color = t.text,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Color(0x2610B981))
                        .border(1.dp, Color(0x5510B981), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = "Quiz Result: 100% Soul Match!",
                    color = t.text,
                    fontSize = 22.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "\"Every single answer pointed to the same truth: You are a rare blessing, and having you in my life makes everything brighter.\"",
                    color = t.text,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Cursive,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 25.sp
                )

                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.accent)
                        .kashishTouchClickable(pressedScale = 0.94f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentQ = 0
                            isFinished = false
                        }
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Take It Again",
                        color = t.accentText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/* =========================================================================
   3. CATCH THE HEARTS (60FPS FALLING SKY HEARTS — FULL WEB PARITY)
   ========================================================================= */
private data class FallingSkyHeart(
    val id: Long,
    val xPercent: Float,
    val yPercent: Float,
    val speedPerSec: Float,
    val sizeDp: Float
)

@Composable
private fun NativeCatchHeartsGame(name: String) {
    val t = LocalKashishTheme.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var score by remember { mutableIntStateOf(0) }
    var gameStarted by remember { mutableStateOf(false) }
    var unlocked by remember { mutableStateOf(false) }
    val hearts = remember { mutableStateListOf<FallingSkyHeart>() }

    // 60fps falling loop + spawning up to 6 hearts
    LaunchedEffect(gameStarted, unlocked) {
        if (!gameStarted || unlocked) return@LaunchedEffect
        var lastFrameNs = 0L
        var spawnAccumulatorMs = 700f
        while (gameStarted && !unlocked) {
            withFrameNanos { nowNs ->
                val dtSec = if (lastFrameNs == 0L) 0.016f else ((nowNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.1f)
                lastFrameNs = nowNs
                spawnAccumulatorMs += dtSec * 1000f

                if (spawnAccumulatorMs >= 750f && hearts.size < 6) {
                    spawnAccumulatorMs = 0f
                    hearts.add(
                        FallingSkyHeart(
                            id = nowNs + Random.nextLong(99999L),
                            xPercent = 8f + Random.nextFloat() * 84f,
                            yPercent = -6f,
                            speedPerSec = 26f + Random.nextFloat() * 24f,
                            sizeDp = 26f + Random.nextFloat() * 14f
                        )
                    )
                }

                val iterator = hearts.listIterator()
                while (iterator.hasNext()) {
                    val h = iterator.next()
                    val nextY = h.yPercent + h.speedPerSec * dtSec
                    if (nextY >= 104f) {
                        iterator.remove()
                    } else {
                        iterator.set(h.copy(yPercent = nextY))
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Hearts Caught: $score / 10",
                color = t.accent,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Catch 10 to unlock the secret",
                color = t.textSoft,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (!gameStarted && !unlocked) {
            val infinitePulse = rememberInfiniteTransition(label = "catchIntroHeart")
            val heartScale by infinitePulse.animateFloat(
                initialValue = 0.92f,
                targetValue = 1.12f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "catchHeartScale"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = t.accent,
                    modifier = Modifier
                        .size(52.dp)
                        .graphicsLayer {
                            scaleX = heartScale
                            scaleY = heartScale
                        }
                )
                Text(
                    text = "Catch The Falling Hearts",
                    color = t.text,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap the hearts as they flutter down from the sky!",
                    color = t.textSoft,
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .height(46.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.accent)
                        .kashishTouchClickable(pressedScale = 0.94f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            hearts.clear()
                            score = 0
                            unlocked = false
                            gameStarted = true
                        }
                        .padding(horizontal = 26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Start Game",
                        color = t.accentText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else if (gameStarted && !unlocked) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(t.cardSubtle)
                    .border(1.dp, t.cardBorder, RoundedCornerShape(22.dp))
            ) {
                val skyW = maxWidth
                val skyH = maxHeight

                hearts.forEach { h ->
                    val touchBoxDp = max(48f, h.sizeDp + 14f).dp
                    val xPos = (skyW * (h.xPercent / 100f)) - (touchBoxDp / 2)
                    val yPos = (skyH * (h.yPercent / 100f)) - (touchBoxDp / 2)

                    Box(
                        modifier = Modifier
                            .offset(x = xPos, y = yPos)
                            .size(touchBoxDp)
                            .pointerInput(h.id) {
                                detectTapGestures(
                                    onPress = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val removed = hearts.removeAll { it.id == h.id }
                                        if (removed) {
                                            val nextScore = score + 1
                                            score = nextScore
                                            if (nextScore >= 10) {
                                                unlocked = true
                                                hearts.clear()
                                                Toast.makeText(
                                                    context,
                                                    "Heart Catcher Master! 💖",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                NativeCloudActions.logActivityAsync(
                                                    context,
                                                    "🎮 $name completed the Catch Hearts Game with score: $nextScore",
                                                    "game"
                                                )
                                            }
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Catch Heart",
                            tint = t.accent,
                            modifier = Modifier.size(h.sizeDp.dp)
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(52.dp)
                )
                Text(
                    text = "Surprise Unlocked! 🎉",
                    color = t.accent,
                    fontSize = 23.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "\"You caught 10 hearts in the sky... just like how you effortlessly captured my heart without even trying!\"",
                    color = t.text,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Cursive,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 25.sp
                )
                Box(
                    modifier = Modifier
                        .height(46.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.cardSubtle)
                        .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                        .kashishTouchClickable(pressedScale = 0.94f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            hearts.clear()
                            score = 0
                            unlocked = false
                            gameStarted = true
                        }
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Play Again",
                        color = t.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/* =========================================================================
   4. MEMORY MATCH CARDS (8 PAIRS / 4x4 GRID WITH 3D SPRING FLIP — WEB PARITY)
   ========================================================================= */
@Composable
private fun NativeMemoryMatchGame(name: String) {
    val t = LocalKashishTheme.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val symbols = remember { listOf("🌹", "💫", "💌", "🧸", "🍓", "🌙", "🎀", "🧁") }
    var deck by remember { mutableStateOf((symbols + symbols).shuffled()) }
    var flipped by remember { mutableStateOf(listOf<Int>()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }

    fun resetGame() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        deck = (symbols + symbols).shuffled()
        flipped = emptyList()
        matched = emptySet()
        moves = 0
        won = false
    }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            val first = flipped[0]
            val second = flipped[1]
            if (deck[first] == deck[second]) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                val nextMatched = matched + first + second
                matched = nextMatched
                flipped = emptyList()
                if (nextMatched.size == deck.size) {
                    won = true
                    Toast.makeText(context, "Memory Match Won! 🌸✨", Toast.LENGTH_SHORT).show()
                    NativeCloudActions.logActivityAsync(
                        context,
                        "🎮 $name completed the Memory Match Game in $moves moves",
                        "game"
                    )
                }
            } else {
                delay(720L)
                flipped = emptyList()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Moves: $moves",
                color = t.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .kashishTouchClickable(pressedScale = 0.94f) { resetGame() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset",
                    tint = t.textSoft,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Reset",
                    color = t.textSoft,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (!won) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (col in 0 until 4) {
                            val idx = row * 4 + col
                            val isFaceUp = idx in flipped || idx in matched
                            val isMatchedCard = idx in matched

                            val rotationY by animateFloatAsState(
                                targetValue = if (isFaceUp) 180f else 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.68f,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "cardFlipY"
                            )
                            val cardScale by animateFloatAsState(
                                targetValue = if (isMatchedCard) 1.03f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "cardMatchScale"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .graphicsLayer {
                                        this.rotationY = rotationY
                                        this.scaleX = cardScale
                                        this.scaleY = cardScale
                                        cameraDistance = 12f * density
                                    }
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isFaceUp) t.cardSubtle else t.card)
                                    .border(
                                        width = if (isFaceUp) 1.5.dp else 1.dp,
                                        color = if (isFaceUp) t.accent else t.cardBorder,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .kashishTouchClickable(pressedScale = 0.92f) {
                                        if (!isFaceUp && flipped.size < 2) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val nextFlipped = flipped + idx
                                            flipped = nextFlipped
                                            if (nextFlipped.size == 2) {
                                                moves++
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (rotationY >= 90f) {
                                    Text(
                                        text = deck[idx],
                                        fontSize = 24.sp,
                                        modifier = Modifier.graphicsLayer { this.rotationY = 180f }
                                    )
                                } else {
                                    Text(
                                        text = "💖",
                                        fontSize = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "You Won in $moves moves!",
                    color = t.text,
                    fontSize = 21.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "\"Your memory is as brilliant as your pure heart!\"",
                    color = t.text,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Cursive,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .height(46.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.accent)
                        .kashishTouchClickable(pressedScale = 0.94f) { resetGame() }
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Play Again",
                        color = t.accentText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/* =========================================================================
   5. SPIN WHEEL (REAL 8-SLICE CANVAS WHEEL SPINNER + POINTER — WEB PARITY)
   ========================================================================= */
@Composable
private fun NativeSpinWheelGame(compliments: List<String>) {
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val items = remember {
        listOf(
            "Your smile melts hearts",
            "Late night stargazing",
            "Warmest cozy hug",
            "Ice cream date",
            "Your laugh is melody",
            "Handwritten letter",
            "Sunset beach walk",
            "Endless warm memories"
        )
    }

    val sliceColors = remember {
        listOf(
            Color(0xFFD6336C),
            Color(0xFF9C36B5),
            Color(0xFFE64980),
            Color(0xFFBE4BDB),
            Color(0xFF7950F2),
            Color(0xFFF03E3E),
            Color(0xFFE03131),
            Color(0xFFAE3EC9)
        )
    }

    val wheelAngleDeg = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var selectedResult by remember { mutableStateOf<String?>(null) }

    fun spinWheel() {
        if (spinning) return
        spinning = true
        selectedResult = null
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

        val extraSpins = 4f + Random.nextFloat() * 4f
        val startDeg = wheelAngleDeg.value % 360f
        val targetDeg = startDeg + extraSpins * 360f

        scope.launch {
            wheelAngleDeg.snapTo(startDeg)
            var lastSliceTick = -1
            wheelAngleDeg.animateTo(
                targetValue = targetDeg,
                animationSpec = tween(
                    durationMillis = 3100,
                    easing = FastOutSlowInEasing
                )
            ) {
                val sliceIdx = (floor(((value % 360f) + 360f) / 45f).toInt()) % items.size
                if (sliceIdx != lastSliceTick) {
                    lastSliceTick = sliceIdx
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }

            // Determine winner under the right-hand pointer (0 degrees)
            val normalizedDeg = (360f - (wheelAngleDeg.value % 360f) + 360f) % 360f
            val sliceDeg = 360f / items.size
            val index = (floor(normalizedDeg / sliceDeg).toInt()).coerceIn(0, items.lastIndex)
            selectedResult = items[index]
            spinning = false
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Wheel + Right Pointer Indicator
        Box(
            modifier = Modifier
                .size(276.dp)
                .padding(end = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            val textPaint = remember(density) {
                AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.WHITE
                    textSize = with(density) { 10.5.sp.toPx() }
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = AndroidPaint.Align.RIGHT
                    setShadowLayer(4f, 0f, 1f, android.graphics.Color.argb(180, 0, 0, 0))
                }
            }

            Canvas(
                modifier = Modifier
                    .size(260.dp)
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .border(2.dp, t.cardBorder, CircleShape)
                    .clickable(enabled = !spinning) { spinWheel() }
            ) {
                val diameter = size.minDimension
                val radius = diameter / 2f - 4.dp.toPx()
                val center = Offset(size.width / 2f, size.height / 2f)
                val sliceSweep = 360f / items.size
                val currentRotation = wheelAngleDeg.value

                items.forEachIndexed { i, label ->
                    val startAngle = currentRotation + i * sliceSweep
                    drawArc(
                        color = sliceColors[i % sliceColors.size],
                        startAngle = startAngle,
                        sweepAngle = sliceSweep,
                        useCenter = true,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f)
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = startAngle,
                        sweepAngle = sliceSweep,
                        useCenter = true,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )

                    // Draw radial slice label via nativeCanvas
                    val midAngleDeg = startAngle + sliceSweep / 2f
                    val labelRadiusPx = radius - 14.dp.toPx()
                    val labelYOffsetPx = 4.dp.toPx()
                    drawContext.canvas.nativeCanvas.apply {
                        save()
                        translate(center.x, center.y)
                        rotate(midAngleDeg)
                        val shortLabel = if (label.length > 16) label.take(16) else label
                        drawText(shortLabel, labelRadiusPx, labelYOffsetPx, textPaint)
                        restore()
                    }
                }

                // Center hub circle
                drawCircle(
                    color = Color.White,
                    radius = 20.dp.toPx(),
                    center = center
                )
                drawCircle(
                    color = Color(0xFFD6336C),
                    radius = 20.dp.toPx(),
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // Right-side pointer triangle pointing left into the wheel
            Canvas(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 4.dp)
                    .size(width = 18.dp, height = 22.dp)
            ) {
                val path = Path().apply {
                    moveTo(0f, size.height / 2f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(path = path, color = t.accent)
            }
        }

        // Spin Button
        Box(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (spinning) t.accent.copy(alpha = 0.55f) else t.accent)
                .kashishTouchClickable(pressedScale = 0.94f) {
                    if (!spinning) spinWheel()
                }
                .padding(horizontal = 26.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (spinning) "Spinning with Magic..." else "Spin the Wheel! ✨",
                color = t.accentText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Bouncy Result Card
        AnimatedVisibility(
            visible = selectedResult != null,
            enter = fadeIn(tween(220)) + scaleIn(
                initialScale = 0.86f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
            exit = fadeOut(tween(150))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(t.cardSubtle)
                    .border(1.dp, t.cardBorder, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "THE WHEEL DECIDED:",
                    color = t.accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "\"${selectedResult.orEmpty()}\"",
                    color = t.text,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/* =========================================================================
   6. SCRATCH CARD (REAL FINGER-RUB FOIL ERASER CANVAS — FULL WEB PARITY)
   ========================================================================= */
@Composable
private fun NativeScratchCardGame(name: String) {
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    // Store erased finger points & segments
    val scratchPoints = remember { mutableStateListOf<Offset>() }
    var lastHapticTick by remember { mutableLongStateOf(0L) }

    val infiniteHeart = rememberInfiniteTransition(label = "scratchHeart")
    val heartScale by infiniteHeart.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scratchHeartPulse"
    )

    val foilTextPaint = remember(density) {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = with(density) { 13.5.sp.toPx() }
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = AndroidPaint.Align.CENTER
            setShadowLayer(4f, 0f, 1f, android.graphics.Color.argb(140, 0, 0, 0))
        }
    }

    fun addScratchPoint(pt: Offset) {
        scratchPoints.add(pt)
        val now = System.currentTimeMillis()
        if (now - lastHapticTick > 90L) {
            lastHapticTick = now
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Rub the card with your finger to reveal a secret note",
            color = t.textSoft,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )

        // Scratch Card Container (Hidden Note Layer + Offscreen BlendMode.Clear Foil Layer)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 310.dp)
                .height(176.dp)
                .shadow(8.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(t.card)
                .border(2.dp, t.cardBorder, RoundedCornerShape(20.dp))
        ) {
            // 1. Hidden Message Layer underneath the foil
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = t.accent,
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer {
                            scaleX = heartScale
                            scaleY = heartScale
                        }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "For $name",
                    color = t.accent,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "\"Behind every mystery, you are the most wonderful thought on my mind.\"",
                    color = t.text,
                    fontSize = 17.sp,
                    fontFamily = FontFamily.Cursive,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }

            // 2. Interactive Scratchable Foil Layer on top
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = { offset ->
                                addScratchPoint(offset)
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                addScratchPoint(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val prev = scratchPoints.lastOrNull()
                                val curr = change.position
                                if (prev != null) {
                                    // Interpolate dense circles between prev and curr for smooth finger rubbing
                                    val dist = hypot(curr.x - prev.x, curr.y - prev.y)
                                    val steps = max(1, (dist / 8f).toInt())
                                    for (s in 1..steps) {
                                        val frac = s.toFloat() / steps.toFloat()
                                        scratchPoints.add(
                                            Offset(
                                                x = prev.x + (curr.x - prev.x) * frac,
                                                y = prev.y + (curr.y - prev.y) * frac
                                            )
                                        )
                                    }
                                } else {
                                    scratchPoints.add(curr)
                                }
                                val now = System.currentTimeMillis()
                                if (now - lastHapticTick > 95L) {
                                    lastHapticTick = now
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        )
                    }
            ) {
                // Draw romantic gradient foil
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFD6336C),
                            Color(0xFFE64980),
                            Color(0xFFBE4BDB)
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    ),
                    size = size
                )

                // Draw foil instruction text
                drawContext.canvas.nativeCanvas.drawText(
                    "✨ Scratch here with your finger ✨",
                    size.width / 2f,
                    size.height / 2f + 5.dp.toPx(),
                    foilTextPaint
                )

                // Punch out finger-scratched brush circles using BlendMode.Clear
                val brushRadius = 24.dp.toPx()
                scratchPoints.forEach { pt ->
                    drawCircle(
                        color = Color.Transparent,
                        radius = brushRadius,
                        center = pt,
                        blendMode = BlendMode.Clear
                    )
                }
            }
        }

        // Reset Foil Button
        Box(
            modifier = Modifier
                .height(46.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(t.cardSubtle)
                .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                .kashishTouchClickable(pressedScale = 0.94f) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scratchPoints.clear()
                }
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Reset Foil",
                color = t.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/* =========================================================================
   7. LOVE & FRIENDSHIP METER (CIRCULAR GAUGE RING — FULL WEB PARITY)
   ========================================================================= */
@Composable
private fun NativeLoveMeterGame(name: String) {
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var percent by remember { mutableIntStateOf(0) }
    var calculating by remember { mutableStateOf(false) }

    val animatedSweep by animateFloatAsState(
        targetValue = (percent / 100f) * 360f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "loveMeterArc"
    )

    fun calculateConnection() {
        if (calculating) return
        calculating = true
        percent = 0
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            var p = 0
            while (p < 100) {
                delay(45L)
                p = min(100, p + 4)
                percent = p
                if (p % 20 == 0) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
            calculating = false
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Cosmic Connection Meter",
                color = t.text,
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Calculating the harmony between our souls...",
                color = t.textSoft,
                fontSize = 12.5.sp
            )
        }

        // Animated Circular Ring Gauge Display
        Box(
            modifier = Modifier.size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 12.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                // Background Track Ring
                drawArc(
                    color = t.cardSubtle,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Foreground Progress Ring
                drawArc(
                    color = t.accent,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$percent%",
                    color = t.text,
                    fontSize = 30.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "HARMONY",
                    color = t.textSoft,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
            }
        }

        AnimatedVisibility(
            visible = percent == 100,
            enter = fadeIn(tween(220)) + scaleIn(
                initialScale = 0.86f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
            exit = fadeOut(tween(140))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Celestial Match: 100% Unconditional!",
                    color = t.accent,
                    fontSize = 14.5.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "\"Both mathematics and destiny agree: you are completely treasured.\"",
                    color = t.text,
                    fontSize = 12.5.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center
                )
            }
        }

        Box(
            modifier = Modifier
                .height(46.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (calculating) t.accent.copy(alpha = 0.55f) else t.accent)
                .kashishTouchClickable(pressedScale = 0.94f) {
                    if (!calculating) calculateConnection()
                }
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (calculating) "Analyzing Stars..." else "Calculate Connection 💕",
                color = t.accentText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/* =========================================================================
   8. TRUTH OR DARE (INTERACTIVE CARDS + BOUNCY REVEAL — FULL WEB PARITY)
   ========================================================================= */
@Composable
private fun NativeTruthOrDareGame() {
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current

    val truths = remember {
        listOf(
            "What was your first impression of me?",
            "What is the one thing that always makes you smile?",
            "If we could go anywhere right now, where would it be?",
            "What is your favorite memory of us talking?",
            "What is a song that reminds you of me?",
            "What is your favorite quality in a person?"
        )
    }

    val dares = remember {
        listOf(
            "Send me a voice note saying 'Good Morning'!",
            "Tell me a joke that will make me laugh.",
            "Choose a song for me to listen to right now.",
            "Describe me using only three emojis.",
            "Send me the last photo you took (if it's not too private!).",
            "Tell me one thing you've never told anyone else."
        )
    }

    var current by remember { mutableStateOf<Pair<String, String>?>(null) }

    fun pick(type: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val pool = if (type == "Truth") truths else dares
        current = type to pool.random()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Truth or Dare",
                color = t.text,
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Pick a side for a sweet surprise!",
                color = t.textSoft,
                fontSize = 12.5.sp
            )
        }

        AnimatedContent(
            targetState = current,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(
                    initialScale = 0.86f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )) togetherWith (fadeOut(tween(150)) + scaleOut(targetScale = 0.90f))
            },
            label = "truthDareSpringCard"
        ) { activeChallenge ->
            if (activeChallenge == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Truth Card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(128.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(t.card)
                            .border(1.dp, t.cardBorder, RoundedCornerShape(24.dp))
                            .kashishTouchClickable(pressedScale = 0.94f) { pick("Truth") },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HelpOutline,
                            contentDescription = "Truth",
                            tint = Color(0xFFF43F5E),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Truth",
                            color = t.accent,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Dare Card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(128.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(t.card)
                            .border(1.dp, t.cardBorder, RoundedCornerShape(24.dp))
                            .kashishTouchClickable(pressedScale = 0.94f) { pick("Dare") },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Dare",
                            tint = Color(0xFFF43F5E),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Dare",
                            color = t.accent,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                val (type, promptText) = activeChallenge
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(t.cardSubtle)
                            .border(1.5.dp, t.cardBorder, RoundedCornerShape(24.dp))
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${type.uppercase()} CHALLENGE:",
                            color = t.accent,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                        Text(
                            text = "\"$promptText\"",
                            color = t.text,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 25.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(t.accent)
                                .kashishTouchClickable(pressedScale = 0.94f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    current = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Done! ✨",
                                color = t.accentText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(t.card)
                                .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                                .kashishTouchClickable(pressedScale = 0.94f) {
                                    pick(type)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "New One",
                                color = t.text,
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
