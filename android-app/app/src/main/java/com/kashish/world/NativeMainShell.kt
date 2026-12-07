package com.kashish.world

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import kotlin.math.abs

private const val NAVBAR_LOGO_URL =
    "https://res.cloudinary.com/dsfcu9y1h/image/upload/f_auto,q_auto,w_128/v1790940725/Golden_Gaze_in_a_Neon_Circle_hztvx3.png"
private val SUB_ROOM_TABS = setOf("prepare-exam", "gallery", "games", "secret-letter", "name-game", "theme", "settings")

@Composable
fun NativeMainShell(
    activeTab: String,
    activeThemeId: String,
    pendingNativeAction: String,
    onConsumeNativeAction: () -> Unit,
    onSelectTab: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val site by NativeSiteRepository.siteConfig.collectAsStateWithLifecycle()
    // Observe ONLY track presence (boolean) at shell root so 1-second playback ticks NEVER recompose active screens while scrolling!
    val hasActiveTrack by remember {
        NativeMusicPlayerEngine.playbackStateFlow
            .map { it.videoId.isNotEmpty() }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(
        initialValue = NativeMusicPlayerEngine.playbackStateFlow.value.videoId.isNotEmpty()
    )

    val isAdmin by PermissionReporter.isAdminFlow.collectAsStateWithLifecycle()

    var pendingMusicQuery by remember { mutableStateOf("") }
    var showNowPlayingSheet by remember { mutableStateOf(false) }
    val playerExpandFraction = remember { Animatable(0f) }
    var showEqualizerModal by remember { mutableStateOf(false) }
    var showLibrarySheet by remember { mutableStateOf(false) }
    var showSendPicSheet by remember { mutableStateOf(false) }
    var showRecordVoiceSheet by remember { mutableStateOf(false) }
    var hugHologramSessionId by remember { mutableStateOf(0) }
    var hugHologramOrigin by remember { mutableStateOf<Offset?>(null) }
    var lastHandledMusicSession by remember { mutableStateOf("") }

    // Ensure initial admin status matches stored credentials
    LaunchedEffect(context) {
        PermissionReporter.refreshAdminState(context)
    }

    // Dismiss expanded Now Playing modal automatically if mini-player swipe-down stops playback
    LaunchedEffect(hasActiveTrack) {
        if (!hasActiveTrack && showNowPlayingSheet) {
            showNowPlayingSheet = false
        }
    }

    // Sync Admin Panel remote background music push (`settings/config`: musicEnabled, musicUrl, musicVolume, musicSessionId)
    LaunchedEffect(site.musicSessionId, site.musicEnabled, site.musicUrl, site.musicVolume) {
        val url = site.musicUrl.trim()
        val sessionKey = "${site.musicSessionId}|${site.musicEnabled}|$url"
        if (site.musicVolume in 0.0..1.0) {
            NativeMusicPlayerEngine.setVolume(site.musicVolume.toFloat())
        }
        if (site.musicSessionId.isNotBlank() && sessionKey != lastHandledMusicSession) {
            lastHandledMusicSession = sessionKey
            if (site.musicEnabled && url.isNotBlank()) {
                NativeMusicPlayerEngine.playTrack(
                    context = context,
                    videoId = url,
                    title = "Background Music ✨",
                    artist = "Kashish World",
                    thumbnail = site.lockPhotoUrl
                )
            } else if (!site.musicEnabled) {
                NativeMusicPlayerEngine.stopAndClear(context)
            }
        }
    }

    // Open native sheets when triggered via deep-link / overlay buttons ("cute-pic", "home-voice")
    LaunchedEffect(pendingNativeAction) {
        when (pendingNativeAction) {
            "cute-pic" -> {
                showSendPicSheet = true
                onConsumeNativeAction()
            }
            "home-voice" -> {
                showRecordVoiceSheet = true
                onConsumeNativeAction()
            }
        }
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        var lastSyncMs = 0L
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                val now = android.os.SystemClock.elapsedRealtime()
                if (now - lastSyncMs >= 15_000L) {
                    lastSyncMs = now
                    NativeSiteRepository.refreshFromFirestoreAsync(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Report screen visits to Admin Panel analytics (`settings/stats.lastActiveScreen` + `activity` feed)
    var lastLoggedTab by remember { mutableStateOf("") }
    LaunchedEffect(activeTab, isAdmin) {
        if (!isAdmin) {
            NativeCloudActions.incrementStatAsync(context, "visit_$activeTab")
        }
        if (lastLoggedTab != activeTab) {
            lastLoggedTab = activeTab
            val sectionLabel = when {
                activeTab == "home" -> "Home"
                activeTab == "music" -> "Music Player"
                activeTab == "rooms" -> "Rooms"
                activeTab == "prepare-exam" -> "Prepare Your Exam"
                activeTab == "games" -> "Games"
                activeTab == "gallery" -> "Gallery"
                activeTab == "secret-letter" -> "Secret Letter"
                activeTab == "cute-pic" -> "Cute Pic"
                activeTab == "name-game" -> "Name Meaning"
                activeTab == "theme" -> "Theme"
                activeTab.startsWith("custom_tab_") -> {
                    val tabId = activeTab.removePrefix("custom_tab_")
                    site.customTabs.firstOrNull { it.id == tabId }?.label ?: "Custom Tab"
                }
                else -> activeTab
            }
            NativeCloudActions.logActivityAsync(
                context,
                "Opened $sectionLabel section ✨",
                "section"
            )
        }
    }

    // If Admin Panel hides the currently active section/tab, smoothly redirect to Home
    LaunchedEffect(
        activeTab,
        site.features.prepareExam,
        site.features.music,
        site.features.games,
        site.features.gallery,
        site.features.secretLetter,
        site.features.nameGame,
        site.features.theme
    ) {
        val disabled = when (activeTab) {
            "prepare-exam" -> !site.features.prepareExam
            "music" -> !site.features.music
            "games" -> !site.features.games
            "gallery" -> !site.features.gallery
            "secret-letter" -> !site.features.secretLetter
            "name-game" -> !site.features.nameGame
            "theme" -> !site.features.theme
            else -> false
        }
        if (disabled) {
            onSelectTab("home")
        }
    }

    val isSubRoom = activeTab in SUB_ROOM_TABS || activeTab.startsWith("custom_tab_")
    val bottomContentInsetDp = if (hasActiveTrack) 160 else 92

    // Priority back stack for nested native sheets & modals
    BackHandler(
        enabled = hugHologramSessionId > 0 ||
            showEqualizerModal ||
            showLibrarySheet ||
            showNowPlayingSheet ||
            showSendPicSheet ||
            showRecordVoiceSheet
    ) {
        when {
            hugHologramSessionId > 0 -> hugHologramSessionId = 0
            showEqualizerModal -> showEqualizerModal = false
            showLibrarySheet -> showLibrarySheet = false
            showSendPicSheet -> showSendPicSheet = false
            showRecordVoiceSheet -> showRecordVoiceSheet = false
            showNowPlayingSheet -> showNowPlayingSheet = false
        }
    }

    // Back handler for sub-rooms and non-home primary tabs
    BackHandler(
        enabled = activeTab != "home" &&
            hugHologramSessionId == 0 &&
            !showEqualizerModal &&
            !showLibrarySheet &&
            !showNowPlayingSheet &&
            !showSendPicSheet &&
            !showRecordVoiceSheet
    ) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (isSubRoom) {
            onSelectTab("rooms")
        } else {
            onSelectTab("home")
        }
    }

    // Track visited primary tabs so switching between Home, Melodies, and Rooms is 0ms instant
    // without tearing down LazyColumns, images, or scroll state.
    var visitedMainTabs by remember { mutableStateOf(setOf("home", "rooms", "music")) }
    LaunchedEffect(activeTab) {
        if (activeTab == "home" || activeTab == "rooms" || activeTab == "music") {
            visitedMainTabs = visitedMainTabs + activeTab
        }
    }

    KashishThemedBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Fixed Top Header (Exact replica of Navbar.tsx)
                NativeTopNavbar(
                    siteName = site.name,
                    isSubRoom = isSubRoom,
                    onBrandClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab("home")
                    },
                    onBackToRooms = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab("rooms")
                    },
                    onCycleTheme = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        NativeThemeStore.cycleTheme(context)
                    },
                    onOpenSettings = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTab("settings")
                    }
                )

                // Main Content Viewport + Floating Sticky Mini-Player + Fixed Bottom Nav Bar
                // Zero outer drag-gesture interception so every card, carousel, slider, and game canvas responds instantaneously.
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val isHomeActive = activeTab == "home" || (!isSubRoom && activeTab != "music" && activeTab != "rooms")
                    val isMusicActive = activeTab == "music"
                    val isRoomsActive = activeTab == "rooms"

                    val homeAlpha by animateFloatAsState(
                        targetValue = if (isHomeActive) 1f else 0f,
                        animationSpec = tween(durationMillis = 150),
                        label = "tab_home_alpha"
                    )
                    val homeScale by animateFloatAsState(
                        targetValue = if (isHomeActive) 1f else 0.985f,
                        animationSpec = KashishMotion.LivingFlowTabSpring,
                        label = "tab_home_scale"
                    )

                    val musicAlpha by animateFloatAsState(
                        targetValue = if (isMusicActive) 1f else 0f,
                        animationSpec = tween(durationMillis = 150),
                        label = "tab_music_alpha"
                    )
                    val musicScale by animateFloatAsState(
                        targetValue = if (isMusicActive) 1f else 0.985f,
                        animationSpec = KashishMotion.LivingFlowTabSpring,
                        label = "tab_music_scale"
                    )

                    val roomsAlpha by animateFloatAsState(
                        targetValue = if (isRoomsActive) 1f else 0f,
                        animationSpec = tween(durationMillis = 150),
                        label = "tab_rooms_alpha"
                    )
                    val roomsScale by animateFloatAsState(
                        targetValue = if (isRoomsActive) 1f else 0.985f,
                        animationSpec = KashishMotion.LivingFlowTabSpring,
                        label = "tab_rooms_scale"
                    )

                    if ("home" in visitedMainTabs) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(if (isHomeActive) 1f else 0f)
                                .layout { measurable, constraints ->
                                    val placeable = measurable.measure(constraints)
                                    layout(placeable.width, placeable.height) {
                                        if (isHomeActive || homeAlpha > 0.01f) {
                                            placeable.placeRelative(0, 0)
                                        } else {
                                            placeable.placeRelative(placeable.width * 3, 0)
                                        }
                                    }
                                }
                                .graphicsLayer {
                                    alpha = homeAlpha
                                    scaleX = homeScale
                                    scaleY = homeScale
                                }
                        ) {
                            NativeHomeScreen(
                                site = site,
                                isAdmin = isAdmin,
                                bottomInsetDp = bottomContentInsetDp,
                                onNavigateTab = onSelectTab,
                                onOpenSendPic = { showSendPicSheet = true },
                                onOpenRecordVoice = { showRecordVoiceSheet = true },
                                onPlayMusicQuery = { query ->
                                    pendingMusicQuery = query
                                    onSelectTab("music")
                                },
                                onTriggerHugHologram = { origin ->
                                    hugHologramOrigin = origin
                                    hugHologramSessionId += 1
                                }
                            )
                        }
                    }

                    if (site.features.music && "music" in visitedMainTabs) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(if (isMusicActive) 1f else 0f)
                                .layout { measurable, constraints ->
                                    val placeable = measurable.measure(constraints)
                                    layout(placeable.width, placeable.height) {
                                        if (isMusicActive || musicAlpha > 0.01f) {
                                            placeable.placeRelative(0, 0)
                                        } else {
                                            placeable.placeRelative(placeable.width * 3, 0)
                                        }
                                    }
                                }
                                .graphicsLayer {
                                    alpha = musicAlpha
                                    scaleX = musicScale
                                    scaleY = musicScale
                                }
                        ) {
                            NativeMusicPlayerScreen(
                                initialSearchQuery = pendingMusicQuery,
                                bottomInsetDp = bottomContentInsetDp,
                                onConsumeInitialQuery = { pendingMusicQuery = "" },
                                onOpenNowPlaying = { showNowPlayingSheet = true },
                                onOpenEqualizer = { showEqualizerModal = true },
                                onOpenLibrary = { showLibrarySheet = true }
                            )
                        }
                    }

                    if ("rooms" in visitedMainTabs) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(if (isRoomsActive) 1f else 0f)
                                .layout { measurable, constraints ->
                                    val placeable = measurable.measure(constraints)
                                    layout(placeable.width, placeable.height) {
                                        if (isRoomsActive || roomsAlpha > 0.01f) {
                                            placeable.placeRelative(0, 0)
                                        } else {
                                            placeable.placeRelative(placeable.width * 3, 0)
                                        }
                                    }
                                }
                                .graphicsLayer {
                                    alpha = roomsAlpha
                                    scaleX = roomsScale
                                    scaleY = roomsScale
                                }
                        ) {
                            NativeRoomsScreen(
                                site = site,
                                bottomInsetDp = bottomContentInsetDp,
                                onSelectRoom = { roomId -> onSelectTab(roomId) },
                                onPlayMusicQuery = { query ->
                                    pendingMusicQuery = query
                                    onSelectTab("music")
                                }
                            )
                        }
                    }

                    if (isSubRoom) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(2f)
                        ) {
                            AnimatedContent(
                                targetState = activeTab,
                                transitionSpec = {
                                    (fadeIn(tween(150)) + scaleIn(
                                        initialScale = 0.975f,
                                        animationSpec = KashishMotion.LivingFlowTabSpring
                                    )) togetherWith fadeOut(tween(100))
                                },
                                label = "native_subroom_liquid"
                            ) { tab ->
                                when {
                                    tab == "prepare-exam" -> NativePrepareExamScreen(
                                        bottomInsetDp = bottomContentInsetDp,
                                        onBack = { onSelectTab("rooms") }
                                    )

                                    tab == "gallery" -> NativeGalleryScreen(
                                        site = site,
                                        bottomInsetDp = bottomContentInsetDp,
                                        onNavigateTab = onSelectTab,
                                        onPlayMusicQuery = { query ->
                                            pendingMusicQuery = query
                                            onSelectTab("music")
                                        }
                                    )

                                    tab == "games" -> NativeGamesScreen(
                                        site = site,
                                        bottomInsetDp = bottomContentInsetDp,
                                        onBack = { onSelectTab("rooms") },
                                        onNavigateTab = onSelectTab,
                                        onPlayMusicQuery = { query ->
                                            pendingMusicQuery = query
                                            onSelectTab("music")
                                        }
                                    )

                                    tab == "secret-letter" -> NativeSecretLetterScreen(
                                        site = site,
                                        bottomInsetDp = bottomContentInsetDp,
                                        onNavigateTab = onSelectTab,
                                        onPlayMusicQuery = { query ->
                                            pendingMusicQuery = query
                                            onSelectTab("music")
                                        }
                                    )

                                    tab == "name-game" -> NativeNameGameScreen(
                                        site = site,
                                        bottomInsetDp = bottomContentInsetDp,
                                        onNavigateTab = onSelectTab,
                                        onPlayMusicQuery = { query ->
                                            pendingMusicQuery = query
                                            onSelectTab("music")
                                        }
                                    )

                                    tab == "theme" -> NativeThemeScreen(
                                        activeThemeId = activeThemeId,
                                        bottomInsetDp = bottomContentInsetDp
                                    )

                                    tab == "settings" -> NativeSettingsAndNotificationsScreen(
                                        isAdmin = isAdmin,
                                        bottomInsetDp = bottomContentInsetDp,
                                        onNavigateTab = onSelectTab,
                                        onSignOut = onSignOut
                                    )

                                    tab.startsWith("custom_tab_") -> NativeCustomTabScreen(
                                        tabId = tab,
                                        site = site,
                                        bottomInsetDp = bottomContentInsetDp,
                                        onNavigateTab = onSelectTab,
                                        onPlayMusicQuery = { query ->
                                            pendingMusicQuery = query
                                            onSelectTab("music")
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Dock: Rock-Solid Fixed 3-Icon Bottom Bar (slides down smoothly when music player maximizes)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .zIndex(10f)
                            .fillMaxWidth()
                    ) {
                        NativeBottomNavBar(
                            activeTab = activeTab,
                            showMusicTab = site.features.music,
                            expandFraction = playerExpandFraction,
                            onSelectTab = { target ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(target)
                            }
                        )
                    }
                }
            }

            // Combined Unified Mini-Player <-> Full-Screen Music Player Morphing Surface
            NativeUnifiedMusicPlayerSheet(
                isExpanded = showNowPlayingSheet,
                expandFraction = playerExpandFraction,
                onExpandChange = { expanded -> showNowPlayingSheet = expanded },
                onOpenEqualizer = { showEqualizerModal = true },
                onOpenLibrary = {
                    showNowPlayingSheet = false
                    showLibrarySheet = true
                }
            )

            // Full-Viewport Translucent 3D Heart Hologram Experience (Home Heart Button)
            if (hugHologramSessionId > 0) {
                NativeHugHologramOverlay(
                    sessionId = hugHologramSessionId,
                    originOffset = hugHologramOrigin,
                    onFinished = { hugHologramSessionId = 0 }
                )
            }

            // Admin-controlled Native Gates (Maintenance / Mandatory APK Update / Force Lock)
            NativeAdminControlGatesOverlay(
                site = site,
                isAdmin = isAdmin
            )
        }
    }

    if (showEqualizerModal) {
        NativeEqualizerModal(onDismiss = { showEqualizerModal = false })
    }

    if (showLibrarySheet) {
        NativeMusicLibrarySheet(
            onDismiss = { showLibrarySheet = false },
            onOpenNowPlaying = { showNowPlayingSheet = true }
        )
    }

    if (showSendPicSheet) {
        NativeSendPicSheet(
            onDismiss = { showSendPicSheet = false },
            onNavigateTab = onSelectTab,
            onPlayMusicQuery = { query ->
                pendingMusicQuery = query
                onSelectTab("music")
            }
        )
    }

    if (showRecordVoiceSheet) {
        NativeRecordVoiceSheet(onDismiss = { showRecordVoiceSheet = false })
    }
}

@Composable
private fun NativeTopNavbar(
    siteName: String,
    isSubRoom: Boolean,
    onBrandClick: () -> Unit,
    onBackToRooms: () -> Unit,
    onCycleTheme: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val t = LocalKashishTheme.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(t.navBg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .kashishTouchClickable(pressedScale = 0.95f, onClick = onBrandClick)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.cardSubtle)
                        .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                        .padding(start = 5.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = NAVBAR_LOGO_URL,
                        contentDescription = "$siteName Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color(0xFFFBBF24), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${siteName}'s World",
                        color = t.text,
                        fontSize = 18.sp,
                        fontFamily = KashishFonts.Script,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isSubRoom) {
                    Row(
                        modifier = Modifier
                            .kashishTouchClickable(pressedScale = 0.94f, onClick = onBackToRooms)
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.accent.copy(alpha = 0.16f))
                            .border(1.dp, t.accent.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Rooms",
                            tint = t.accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Rooms",
                            color = t.accent,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .kashishTouchClickable(pressedScale = 0.92f, onClick = onOpenSettings)
                        .clip(CircleShape)
                        .background(t.cardSubtle)
                        .border(1.dp, t.cardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "Notifications & Settings",
                        tint = t.text,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .kashishTouchClickable(pressedScale = 0.92f, onClick = onCycleTheme)
                        .clip(CircleShape)
                        .background(t.cardSubtle)
                        .border(1.dp, t.cardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (t.isDark) Icons.Rounded.WbSunny else Icons.Rounded.DarkMode,
                        contentDescription = "Switch Theme",
                        tint = if (t.isDark) Color(0xFFFBBF24) else t.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(t.cardBorder.copy(alpha = 0.55f))
        )
    }
}

@Composable
private fun NativeBottomNavBar(
    activeTab: String,
    showMusicTab: Boolean = true,
    expandFraction: Animatable<Float, AnimationVector1D>,
    onSelectTab: (String) -> Unit
) {
    val t = LocalKashishTheme.current
    val isRoomsSection = activeTab == "rooms" || activeTab in SUB_ROOM_TABS || activeTab.startsWith("custom_tab_")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = expandFraction.value.coerceIn(0f, 1f)
                translationY = p * size.height
                alpha = (1f - p * 1.05f).coerceIn(0f, 1f)
            }
            .background(t.navBg)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(t.cardBorder.copy(alpha = 0.6f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showMusicTab) {
                BottomNavPillButton(
                    icon = Icons.Rounded.MusicNote,
                    contentDescription = "Melodies",
                    selected = activeTab == "music",
                    onClick = { onSelectTab("music") }
                )
            }
            BottomNavPillButton(
                icon = Icons.Rounded.Home,
                contentDescription = "Home",
                selected = activeTab == "home",
                onClick = { onSelectTab("home") }
            )
            BottomNavPillButton(
                icon = Icons.Rounded.GridView,
                contentDescription = "Rooms",
                selected = isRoomsSection,
                onClick = { onSelectTab("rooms") }
            )
        }
    }
}

@Composable
private fun BottomNavPillButton(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val t = LocalKashishTheme.current
    val pillBg by animateColorAsState(
        targetValue = if (selected) t.ytmAccentSoft else Color.Transparent,
        animationSpec = tween(durationMillis = 140),
        label = "nav_pill_bg"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.10f else 1.0f,
        animationSpec = KashishMotion.LivingFlowTouchSpring,
        label = "nav_icon_scale"
    )
    Box(
        modifier = Modifier
            .width(72.dp)
            .height(42.dp)
            .kashishTouchClickable(pressedScale = 0.94f, onClick = onClick)
            .clip(RoundedCornerShape(999.dp))
            .background(pillBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) t.accent else t.textSoft.copy(alpha = 0.72f),
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
    }
}
