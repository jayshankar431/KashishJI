package com.kashish.world

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

private const val HERO_BANNER_URL =
    "https://res.cloudinary.com/dsfcu9y1h/image/upload/f_auto,q_auto,w_800/v1791174014/Dreamy_Monochrome_Romance_with_Hearts_cie0p4.png"
private const val HUG_PREFS = "kashish_native_hugs"
private const val KEY_HUG_COUNT = "hug_count"

@Composable
fun NativeHomeScreen(
    site: NativeSiteConfig,
    isAdmin: Boolean,
    bottomInsetDp: Int,
    onNavigateTab: (String) -> Unit,
    onOpenSendPic: () -> Unit,
    onOpenRecordVoice: () -> Unit,
    onPlayMusicQuery: (String) -> Unit,
    onTriggerHugHologram: (Offset?) -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val t = LocalKashishTheme.current

    var showHeroLightbox by remember { mutableStateOf(false) }
    var hugButtonCenter by remember { mutableStateOf<Offset?>(null) }
    var hugCount by remember {
        mutableIntStateOf(
            context.getSharedPreferences(HUG_PREFS, Context.MODE_PRIVATE)
                .getInt(KEY_HUG_COUNT, 0)
        )
    }
    var justHugged by remember { mutableStateOf(false) }
    val hugScale = remember { Animatable(1f) }
    var isBirthdayCelebrationActive by remember { mutableStateOf(false) }
    var celebrationDateLabel by remember { mutableStateOf("17 December") }
    var poppedBalloonMask by remember { mutableIntStateOf(0) }
    var activeBalloonCompliment by remember { mutableStateOf("") }

    val heroImageUrl = site.lockPhotoUrl.ifBlank { HERO_BANNER_URL }
    val resolvedHeroImage = rememberResolvedImageModel(heroImageUrl) ?: heroImageUrl

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = (bottomInsetDp + 24).dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Welcome Card (Exact replica of HomeSection.tsx)
        item(key = "hero_welcome_card") {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Clickable Romantic Hero Banner Artwork + Birthday Queen Crown Badge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9.5f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(
                                width = if (isBirthdayCelebrationActive) 1.5.dp else 1.dp,
                                color = if (isBirthdayCelebrationActive) Color(0xCCFBBF24) else t.cardBorder,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable { showHeroLightbox = true }
                    ) {
                        AsyncImage(
                            model = resolvedHeroImage,
                            contentDescription = "${site.name}'s Sanctuary",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Transparent,
                                            Color(0x9908040E)
                                        )
                                    )
                                )
                        )
                        if (isBirthdayCelebrationActive) {
                            val crownTransition = rememberInfiniteTransition(label = "heroCrownBounce")
                            val crownOffsetY by crownTransition.animateFloat(
                                initialValue = -2f,
                                targetValue = 3f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(700, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "crownBounceY"
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 10.dp)
                                    .graphicsLayer { translationY = crownOffsetY }
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xE6140C1E), Color(0xE6F43F5E))
                                        )
                                    )
                                    .border(1.dp, Color(0xCCFBBF24), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "👑 Birthday Queen • $celebrationDateLabel ✨",
                                    color = Color(0xFFFDE68A),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0x88140C1E))
                                .border(1.dp, Color(0x55F9A8D4), RoundedCornerShape(999.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "✨ A Personal Sanctuary Just For You ✨",
                                color = Color(0xFFFDF2F4),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "WELCOME TO",
                        color = t.textSoft,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.2.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Local Bundled Kashish Silver Calligraphy Artwork (res/drawable/kashish_calligraphy.png)
                    Image(
                        painter = painterResource(id = R.drawable.kashish_calligraphy),
                        contentDescription = site.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .height(64.dp)
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // "— WORLD —" Serif Divider
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(1.dp)
                                .background(t.accent.copy(alpha = 0.65f))
                        )
                        Text(
                            text = "WORLD",
                            color = t.text,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp
                        )
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(1.dp)
                                .background(t.accent.copy(alpha = 0.65f))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Italic Sanctuary Message
                    Text(
                        text = "\"${site.homeMessage}\"",
                        color = t.text.copy(alpha = 0.88f),
                        fontSize = 13.5.sp,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )

                    if (site.favouriteSong.isNotBlank() || site.favouriteColour.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (site.favouriteSong.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(t.cardSubtle)
                                        .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                                        .clickable { onPlayMusicQuery(site.favouriteSong) }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "♪ ${site.favouriteSong}",
                                        color = t.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (site.favouriteColour.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(t.cardSubtle)
                                        .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "🎨 ${site.favouriteColour}",
                                        color = t.textSoft,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Exact 2x2 Quick Action Grid
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (site.features.hug) {
                                HeroQuickActionButton(
                                    label = if (justHugged) "Hug Sent! 💖" else if (hugCount > 0) "Send Hug ($hugCount)" else "Send Hug",
                                    icon = Icons.Rounded.Favorite,
                                    gradientColors = listOf(t.accent, t.accentHover),
                                    contentColor = t.accentText,
                                    modifier = Modifier
                                        .weight(1f)
                                        .onGloballyPositioned { coords ->
                                            val pos = coords.positionInRoot()
                                            hugButtonCenter = Offset(
                                                x = pos.x + coords.size.width * 0.5f,
                                                y = pos.y + coords.size.height * 0.5f
                                            )
                                        }
                                        .graphicsLayer {
                                            scaleX = hugScale.value
                                            scaleY = hugScale.value
                                        },
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        hugCount += 1
                                        context.getSharedPreferences(HUG_PREFS, Context.MODE_PRIVATE)
                                            .edit()
                                            .putInt(KEY_HUG_COUNT, hugCount)
                                            .apply()
                                        NativeCloudActions.sendHugAsync(context)
                                        justHugged = true
                                        onTriggerHugHologram(hugButtonCenter)
                                        scope.launch {
                                            hugScale.animateTo(1.06f, tween(durationMillis = 90))
                                            hugScale.animateTo(1f, tween(durationMillis = 90))
                                            delay(2200L)
                                            justHugged = false
                                        }
                                    }
                                )
                            }
                            if (site.features.call) {
                                HeroQuickActionButton(
                                    label = "Wanna Talk To Me",
                                    icon = Icons.Rounded.Phone,
                                    gradientColors = listOf(Color(0xFF4F46E5), Color(0xFF6366F1)),
                                    contentColor = Color.White,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        NativeCloudActions.logActivityAsync(context, "Tapped Wanna Talk To Me (Direct Call) 📞", "call")
                                        CallAndOverlayHelper.placeDirectCall(context, site.callPhoneNumber)
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (site.features.galleryUpload) {
                                HeroQuickActionButton(
                                    label = "Send Pic 📸",
                                    icon = Icons.Rounded.CameraAlt,
                                    gradientColors = listOf(Color(0xFF059669), Color(0xFF10B981)),
                                    contentColor = Color.White,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenSendPic()
                                    }
                                )
                            }
                            if (site.features.voiceNote) {
                                HeroQuickActionButton(
                                    label = "Record Voice",
                                    icon = Icons.Rounded.Mic,
                                    gradientColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B)),
                                    contentColor = Color.White,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenRecordVoice()
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Subtle Signature Badge — Home Hero
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.cardSubtle)
                            .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Crafted with",
                            color = t.textSoft,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(0x33F43F5E)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Love",
                                tint = Color(0xFFF43F5E),
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = "by Jay",
                            color = t.text,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Dynamic slots: home_quick_actions & home_after_hero
        val quickSlots = site.dynamicSlots["home_quick_actions"].orEmpty()
        if (quickSlots.isNotEmpty()) {
            item(key = "slot_home_quick_actions") {
                NativeDynamicSlotList(quickSlots, onNavigateTab, onPlayMusicQuery)
            }
        }

        val afterHeroSlots = site.dynamicSlots["home_after_hero"].orEmpty()
        if (afterHeroSlots.isNotEmpty()) {
            item(key = "slot_home_after_hero") {
                NativeDynamicSlotList(afterHeroSlots, onNavigateTab, onPlayMusicQuery)
            }
        }

        // 2. Birthday Countdown Card (Exact IST replica + Interactive Cake Ceremony + Admin preview)
        if (site.features.countdown) {
            item(key = "birthday_countdown_card") {
                NativeBirthdayCountdownCard(
                    name = site.name,
                    birthdayIso = site.birthday,
                    isAdmin = isAdmin,
                    onCelebrationStateChange = { active, label ->
                        isBirthdayCelebrationActive = active
                        celebrationDateLabel = label
                    }
                )
            }
        }

        // Dynamic slots: home_before_rooms, home_after_rooms & home_bottom
        val beforeRoomsSlots = site.dynamicSlots["home_before_rooms"].orEmpty()
        if (beforeRoomsSlots.isNotEmpty()) {
            item(key = "slot_home_before_rooms") {
                NativeDynamicSlotList(beforeRoomsSlots, onNavigateTab, onPlayMusicQuery)
            }
        }

        val afterRoomsSlots = site.dynamicSlots["home_after_rooms"].orEmpty()
        if (afterRoomsSlots.isNotEmpty()) {
            item(key = "slot_home_after_rooms") {
                NativeDynamicSlotList(afterRoomsSlots, onNavigateTab, onPlayMusicQuery)
            }
        }

        val bottomSlots = site.dynamicSlots["home_bottom"].orEmpty()
        if (bottomSlots.isNotEmpty()) {
            item(key = "slot_home_bottom") {
                NativeDynamicSlotList(bottomSlots, onNavigateTab, onPlayMusicQuery)
            }
        }
    }

    // All-Day Floating Heart Balloons & Golden Sparkles Overlay (Active on Birthday or Admin Preview)
    if (isBirthdayCelebrationActive) {
        val balloonCompliments = remember {
            listOf(
                "Happy Birthday Cutie! 💖✨",
                "You make the whole world brighter! 🎂🌸",
                "May every secret wish in your heart come true! 🕯️💫",
                "Today is all yours, Birthday Queen! 👑💖",
                "Your smile is the sweetest gift in the universe! 🎈🥰",
                "Wishing you endless love, laughter & magic! 🎉✨"
            )
        }
        val floatTransition = rememberInfiniteTransition(label = "allDayBirthdayBalloons")
        val floatPhase by floatTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(11_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "balloonFloatPhase"
        )

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val screenW = maxWidth
            val screenH = maxHeight
            val specs = remember {
                listOf(
                    Triple("🎈", 0.08f, 0.0f),
                    Triple("💖", 0.23f, 0.25f),
                    Triple("✨", 0.42f, 0.55f),
                    Triple("🎂", 0.63f, 0.15f),
                    Triple("🌸", 0.80f, 0.70f),
                    Triple("🎈", 0.90f, 0.42f)
                )
            }
            specs.forEachIndexed { idx, (emoji, xFrac, phaseOffset) ->
                val isPopped = (poppedBalloonMask and (1 shl idx)) != 0
                if (!isPopped) {
                    val progress = (floatPhase + phaseOffset) % 1f
                    val yPos = screenH * (1.05f - progress * 1.15f)
                    val xPos = screenW * xFrac
                    Box(
                        modifier = Modifier
                            .offset(x = xPos, y = yPos)
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val msg = balloonCompliments[idx % balloonCompliments.size]
                                activeBalloonCompliment = msg
                                poppedBalloonMask = poppedBalloonMask or (1 shl idx)
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                scope.launch {
                                    delay(3200L)
                                    poppedBalloonMask = poppedBalloonMask and (1 shl idx).inv()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 22.sp)
                    }
                }
            }

            if (activeBalloonCompliment.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 14.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xEB140C1E), Color(0xEBF43F5E))
                            )
                        )
                        .border(1.dp, Color(0xCCFBBF24), RoundedCornerShape(999.dp))
                        .clickable { activeBalloonCompliment = "" }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = activeBalloonCompliment,
                        color = Color(0xFFFDE68A),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
    }

    if (showHeroLightbox) {
        Dialog(
            onDismissRequest = { showHeroLightbox = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF5050409))
                    .clickable { showHeroLightbox = false }
            ) {
                AsyncImage(
                    model = resolvedHeroImage,
                    contentDescription = "${site.name} Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
                IconButton(
                    onClick = { showHeroLightbox = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .clip(CircleShape)
                        .background(Color(0x66FFFFFF))
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun HeroQuickActionButton(
    label: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val brush = remember(gradientColors) { Brush.horizontalGradient(gradientColors) }
    Row(
        modifier = modifier
            .height(48.dp)
            .kashishTouchClickable(pressedScale = 0.955f, onClick = onClick)
            .clip(RoundedCornerShape(16.dp))
            .background(brush)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = contentColor,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Isolated 1-second IST countdown composable:
 * keeping the timer state inside this leaf guarantees zero recomposition of the parent
 * LazyColumn or Hero card during every 1-second tick.
 */
@Composable
private fun NativeBirthdayCountdownCard(
    name: String,
    birthdayIso: String,
    isAdmin: Boolean,
    onCelebrationStateChange: (Boolean, String) -> Unit = { _, _ -> }
) {
    val t = LocalKashishTheme.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var previewBirthday by remember { mutableStateOf(false) }
    var candle1Lit by remember { mutableStateOf(true) }
    var candle2Lit by remember { mutableStateOf(true) }
    var candle3Lit by remember { mutableStateOf(true) }
    var confettiBurstKey by remember { mutableLongStateOf(0L) }

    val parsedDate = remember(birthdayIso) { parseBirthdayMonthDay(birthdayIso) }
    val monthNames = remember {
        listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    }
    val readableDate = "${parsedDate.second} ${monthNames[(parsedDate.first - 1).coerceIn(0, 11)]}"

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val istTz = remember { TimeZone.getTimeZone("Asia/Kolkata") }
    val nowCal = remember(nowMs) {
        Calendar.getInstance(istTz).apply { timeInMillis = nowMs }
    }
    val isTodayBirthday =
        (nowCal.get(Calendar.MONTH) + 1 == parsedDate.first &&
            nowCal.get(Calendar.DAY_OF_MONTH) == parsedDate.second)

    val celebrate = isTodayBirthday || previewBirthday
    val allCandlesBlown = !candle1Lit && !candle2Lit && !candle3Lit

    LaunchedEffect(celebrate, readableDate) {
        onCelebrationStateChange(celebrate, readableDate)
    }

    fun blowAllCandles() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        candle1Lit = false
        candle2Lit = false
        candle3Lit = false
        confettiBurstKey = System.currentTimeMillis()
        Toast.makeText(
            context,
            "Wish Made! Happy Birthday, $name! 🎂💖✨",
            Toast.LENGTH_SHORT
        ).show()
    }

    KashishSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        borderColor = if (celebrate) Color(0x99F59E0B) else t.cardBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (celebrate) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFEC4899)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cake,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Happy Birthday, $name! 🎉💖",
                    color = t.text,
                    fontSize = 23.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Make a birthday wish, blow the candles & pop the floating balloons! 🎈✨",
                    color = t.textSoft,
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Interactive "Blow The Birthday Candles" Cake Ceremony Stage
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0x22F43F5E), Color(0x22F59E0B))
                            )
                        )
                        .border(1.dp, Color(0x66F59E0B), RoundedCornerShape(22.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (allCandlesBlown) "✨ BIRTHDAY WISH UNLOCKED! 🎉" else "✨ INTERACTIVE BIRTHDAY CAKE CEREMONY ✨",
                        color = Color(0xFFFBBF24),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val flameTransition = rememberInfiniteTransition(label = "candleFlameBounce")
                    val flameScale by flameTransition.animateFloat(
                        initialValue = 0.90f,
                        targetValue = 1.15f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(420, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "flameScale"
                    )

                    // 3 Interactive Candles Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        listOf(
                            candle1Lit to {
                                candle1Lit = false
                                if (!candle2Lit && !candle3Lit) blowAllCandles()
                            },
                            candle2Lit to {
                                candle2Lit = false
                                if (!candle1Lit && !candle3Lit) blowAllCandles()
                            },
                            candle3Lit to {
                                candle3Lit = false
                                if (!candle1Lit && !candle2Lit) blowAllCandles()
                            }
                        ).forEach { (isLit, onBlow) ->
                            Column(
                                modifier = Modifier
                                    .clickable(enabled = isLit) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onBlow()
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.height(26.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLit) {
                                        Text(
                                            text = "🔥",
                                            fontSize = 18.sp,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = flameScale
                                                scaleY = flameScale
                                            }
                                        )
                                    } else {
                                        Text(
                                            text = "✨",
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .width(13.dp)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                        .background(
                                            if (isLit) {
                                                Brush.verticalGradient(
                                                    listOf(Color(0xFFFFF1F2), Color(0xFFFB7185))
                                                )
                                            } else {
                                                Brush.verticalGradient(
                                                    listOf(Color(0xFF94A3B8), Color(0xFF64748B))
                                                )
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.45f),
                                            RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp)
                                        )
                                )
                            }
                        }
                    }

                    // Two-Tier Romantic Cake Base
                    Column(
                        modifier = Modifier
                            .clickable(enabled = !allCandlesBlown) { blowAllCandles() },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .width(142.dp)
                                .height(28.dp)
                                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFF43F5E), Color(0xFFEC4899), Color(0xFFF59E0B))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🍓 $name 🍓",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(178.dp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFBE185D), Color(0xFFE11D48), Color(0xFFD97706))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✨ Happy Birthday ✨",
                                color = Color(0xFFFEF3C7),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!allCandlesBlown) {
                        Box(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFF43F5E), Color(0xFFF59E0B))
                                    )
                                )
                                .kashishTouchClickable(pressedScale = 0.94f) {
                                    blowAllCandles()
                                }
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🌬️ Blow Candles & Make a Wish!",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text(
                            text = "✨ Yay! Candles blown! May every dream in your heart come true, $name! 💖",
                            color = Color(0xFFFDE68A),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(t.card)
                                    .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                                    .kashishTouchClickable(pressedScale = 0.94f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        candle1Lit = true
                                        candle2Lit = true
                                        candle3Lit = true
                                    }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🕯️ Re-light Candles",
                                    color = t.text,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(t.accent)
                                    .kashishTouchClickable(pressedScale = 0.94f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        confettiBurstKey = System.currentTimeMillis()
                                        Toast.makeText(
                                            context,
                                            "Happy Birthday, $name! 🎉💖✨",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🎉 Replay Burst",
                                    color = t.accentText,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "\"Out of all the days in the year, $readableDate will always be my favourite — because it's the day the world became softer, warmer, and brighter with you in it. May every quiet wish in your heart come true, may your smile never fade, and may this new year of your life wrap you in endless happiness, peace, and love.\" ✨🎂",
                    color = t.text.copy(alpha = 0.90f),
                    fontSize = 13.5.sp,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.Serif,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(t.accent.copy(alpha = 0.18f))
                        .border(1.dp, t.accent.copy(alpha = 0.4f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = t.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Birthday Countdown",
                    color = t.text,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Counting down every heartbeat until $readableDate ✨",
                    color = t.textSoft,
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                // 4-column isolated IST countdown boxes
                val (days, hours, mins, secs) = computeIstCountdown(nowMs, parsedDate.first, parsedDate.second)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CountdownTile(days.toString().padStart(2, '0'), "DAYS", Modifier.weight(1f))
                    CountdownTile(hours.toString().padStart(2, '0'), "HOURS", Modifier.weight(1f))
                    CountdownTile(mins.toString().padStart(2, '0'), "MINS", Modifier.weight(1f))
                    CountdownTile(secs.toString().padStart(2, '0'), "SECS", Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "A special birthday message awaits you on your big day... 🎀",
                    color = t.textSoft.copy(alpha = 0.88f),
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center
                )
            }

            if (isAdmin) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (previewBirthday) t.cardSubtle else Color(0x28F59E0B)
                        )
                        .border(
                            1.dp,
                            if (previewBirthday) t.cardBorder else Color(0x88F59E0B),
                            RoundedCornerShape(999.dp)
                        )
                        .kashishTouchClickable(pressedScale = 0.95f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            candle1Lit = true
                            candle2Lit = true
                            candle3Lit = true
                            previewBirthday = !previewBirthday
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (previewBirthday) t.accent else Color(0xFFFBBF24),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (previewBirthday) "⏳ Exit Birthday Preview" else "🎂 Preview Full Birthday Mode",
                        color = if (previewBirthday) t.textSoft else Color(0xFFFDE68A),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CountdownTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val t = LocalKashishTheme.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(t.cardSubtle)
            .border(BorderStroke(1.dp, t.cardBorder), RoundedCornerShape(16.dp))
            .padding(vertical = 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = t.text,
            fontSize = 21.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = t.textSoft,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

private fun parseBirthdayMonthDay(birthdayIso: String): Pair<Int, Int> {
    return try {
        val parts = birthdayIso.trim().split("-")
        if (parts.size >= 3) {
            val m = parts[1].toInt().coerceIn(1, 12)
            val d = parts[2].toInt().coerceIn(1, 31)
            m to d
        } else {
            12 to 17
        }
    } catch (_: Exception) {
        12 to 17
    }
}

private fun computeIstCountdown(
    nowMs: Long,
    month1Based: Int,
    dayOfMonth: Int
): Quad<Long, Long, Long, Long> {
    val tz = TimeZone.getTimeZone("Asia/Kolkata")
    val now = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
    val target = Calendar.getInstance(tz).apply {
        set(Calendar.YEAR, now.get(Calendar.YEAR))
        set(Calendar.MONTH, month1Based - 1)
        set(Calendar.DAY_OF_MONTH, dayOfMonth)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= nowMs) {
            add(Calendar.YEAR, 1)
        }
    }
    val diffSec = ((target.timeInMillis - nowMs) / 1000L).coerceAtLeast(0L)
    val days = diffSec / 86_400L
    val hours = (diffSec % 86_400L) / 3_600L
    val mins = (diffSec % 3_600L) / 60L
    val secs = diffSec % 60L
    return Quad(days, hours, mins, secs)
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
