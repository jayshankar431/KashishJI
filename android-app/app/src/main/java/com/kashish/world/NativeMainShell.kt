package com.kashish.world

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

private const val NAVBAR_LOGO_URL =
    "https://res.cloudinary.com/dsfcu9y1h/image/upload/f_auto,q_auto,w_128/v1790940725/Golden_Gaze_in_a_Neon_Circle_hztvx3.png"
private const val ADMIN_EMAIL = "jayshankar431@gmail.com"
private val SUB_ROOM_TABS = setOf("gallery", "games", "secret-letter", "name-game", "theme")

@Composable
fun NativeMainShell(
    activeTab: String,
    activeThemeId: String,
    onSelectTab: (String) -> Unit,
    onOpenWebSubRoom: (String) -> Unit,
    onOpenAdmin: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val t = LocalKashishTheme.current

    val site by NativeSiteRepository.siteConfig.collectAsStateWithLifecycle()
    val playback by NativeMusicPlayerEngine.playbackStateFlow.collectAsStateWithLifecycle()

    val isAdmin = remember(context) {
        PermissionReporter.getSavedUserEmail(context).equals(ADMIN_EMAIL, ignoreCase = true)
    }

    var pendingMusicQuery by remember { mutableStateOf("") }
    var showNowPlayingSheet by remember { mutableStateOf(false) }
    var showEqualizerModal by remember { mutableStateOf(false) }
    var showLibrarySheet by remember { mutableStateOf(false) }

    val isSubRoom = activeTab in SUB_ROOM_TABS
    val hasActiveTrack = playback.videoId.isNotEmpty()
    val bottomContentInsetDp = if (hasActiveTrack) 144 else 76

    // Priority back stack for nested native sheets & modals
    BackHandler(enabled = showEqualizerModal || showLibrarySheet || showNowPlayingSheet) {
        when {
            showEqualizerModal -> showEqualizerModal = false
            showLibrarySheet -> showLibrarySheet = false
            showNowPlayingSheet -> showNowPlayingSheet = false
        }
    }

    KashishThemedBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // Fixed Top Header (Exact replica of Navbar.tsx)
            NativeTopNavbar(
                siteName = site.name,
                isSubRoom = isSubRoom,
                isAdmin = isAdmin,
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
                onOpenAdmin = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOpenAdmin()
                }
            )

            // Main Content Viewport + Floating Sticky Mini-Player + Fixed Bottom Nav Bar
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Crossfade(
                    targetState = activeTab,
                    animationSpec = tween(durationMillis = 160),
                    label = "native_tab_crossfade"
                ) { tab ->
                    when (tab) {
                        "music" -> NativeMusicPlayerScreen(
                            initialSearchQuery = pendingMusicQuery,
                            bottomInsetDp = bottomContentInsetDp,
                            onConsumeInitialQuery = { pendingMusicQuery = "" },
                            onOpenNowPlaying = { showNowPlayingSheet = true },
                            onOpenEqualizer = { showEqualizerModal = true },
                            onOpenLibrary = { showLibrarySheet = true }
                        )

                        "rooms" -> NativeRoomsScreen(
                            site = site,
                            bottomInsetDp = bottomContentInsetDp,
                            onSelectRoom = { roomId -> onSelectTab(roomId) },
                            onOpenWebSubRoom = onOpenWebSubRoom,
                            onPlayMusicQuery = { query ->
                                pendingMusicQuery = query
                                onSelectTab("music")
                            }
                        )

                        "gallery" -> NativeGalleryScreen(
                            site = site,
                            bottomInsetDp = bottomContentInsetDp
                        )

                        "games" -> NativeGamesScreen(
                            site = site,
                            bottomInsetDp = bottomContentInsetDp,
                            onBack = { onSelectTab("rooms") },
                            onNavigateTab = onSelectTab,
                            onPlayMusicQuery = { query ->
                                pendingMusicQuery = query
                                onSelectTab("music")
                            }
                        )

                        "secret-letter" -> NativeSecretLetterScreen(
                            site = site,
                            bottomInsetDp = bottomContentInsetDp
                        )

                        "name-game" -> NativeNameGameScreen(
                            site = site,
                            bottomInsetDp = bottomContentInsetDp
                        )

                        "theme" -> NativeThemeScreen(
                            activeThemeId = activeThemeId,
                            bottomInsetDp = bottomContentInsetDp
                        )

                        else -> NativeHomeScreen(
                            site = site,
                            isAdmin = isAdmin,
                            bottomInsetDp = bottomContentInsetDp,
                            onNavigateTab = onSelectTab,
                            onOpenWebSubRoom = onOpenWebSubRoom,
                            onPlayMusicQuery = { query ->
                                pendingMusicQuery = query
                                onSelectTab("music")
                            }
                        )
                    }
                }

                // Bottom Dock: Sticky Mini-Player + Rock-Solid Fixed 3-Icon Bottom Bar
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    if (hasActiveTrack) {
                        NativeMiniPlayerBar(
                            onExpand = { showNowPlayingSheet = true }
                        )
                    }

                    NativeBottomNavBar(
                        activeTab = activeTab,
                        onSelectTab = { target ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectTab(target)
                        }
                    )
                }
            }
        }
    }

    // Full-Screen Now Playing Sheet (opaque cover-matched dark gradient)
    if (showNowPlayingSheet) {
        NativeFullNowPlayingSheet(
            onDismiss = { showNowPlayingSheet = false },
            onOpenEqualizer = { showEqualizerModal = true }
        )
    }

    // Studio 3-Band Equalizer Modal
    if (showEqualizerModal) {
        NativeEqualizerModal(onDismiss = { showEqualizerModal = false })
    }

    // Music Library Modal
    if (showLibrarySheet) {
        NativeMusicLibrarySheet(
            onDismiss = { showLibrarySheet = false },
            onOpenNowPlaying = { showNowPlayingSheet = true }
        )
    }
}

@Composable
private fun NativeTopNavbar(
    siteName: String,
    isSubRoom: Boolean,
    isAdmin: Boolean,
    onBrandClick: () -> Unit,
    onBackToRooms: () -> Unit,
    onCycleTheme: () -> Unit,
    onOpenAdmin: () -> Unit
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
            // Left: Brand Pill + optional "← Rooms" pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.cardSubtle)
                        .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                        .clickable(onClick = onBrandClick)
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
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isSubRoom) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.accent.copy(alpha = 0.16f))
                            .border(1.dp, t.accent.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                            .clickable(onClick = onBackToRooms)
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

            // Right: Quick Theme Cycle Button + Conditional Admin Shield
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(t.cardSubtle)
                        .border(1.dp, t.cardBorder, CircleShape)
                        .clickable(onClick = onCycleTheme),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (t.isDark) Icons.Rounded.WbSunny else Icons.Rounded.DarkMode,
                        contentDescription = "Switch Theme",
                        tint = if (t.isDark) Color(0xFFFBBF24) else t.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (isAdmin) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(t.accent.copy(alpha = 0.16f))
                            .border(1.dp, t.accent.copy(alpha = 0.45f), CircleShape)
                            .clickable(onClick = onOpenAdmin),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Admin Panel",
                            tint = t.accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Crisp 1dp hairline divider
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
    onSelectTab: (String) -> Unit
) {
    val t = LocalKashishTheme.current
    val isRoomsSection = activeTab == "rooms" || activeTab in SUB_ROOM_TABS

    Column(
        modifier = Modifier
            .fillMaxWidth()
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
                .height(52.dp)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavPillButton(
                icon = Icons.Rounded.MusicNote,
                contentDescription = "Melodies",
                selected = activeTab == "music",
                onClick = { onSelectTab("music") }
            )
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
    Box(
        modifier = Modifier
            .width(64.dp)
            .height(36.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) t.ytmAccentSoft else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) t.accent else t.textSoft.copy(alpha = 0.72f),
            modifier = Modifier.size(23.dp)
        )
    }
}
