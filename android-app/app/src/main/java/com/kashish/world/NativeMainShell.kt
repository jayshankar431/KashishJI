package com.kashish.world

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NativeMainShell(
    activeTab: String,
    onSelectTab: (String) -> Unit,
    onOpenWebSubRoom: (String) -> Unit,
    onOpenAdmin: () -> Unit
) {
    val context = LocalContext.current
    val site by NativeSiteRepository.siteConfig.collectAsStateWithLifecycle()
    var pendingMusicQuery by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0810)),
        containerColor = Color(0xFF0A0810),
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF120E1B),
                    titleContentColor = Color.White
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFEC4899)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${site.name}'s World",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { NativeSiteRepository.refreshFromFirestoreAsync(context) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Sync", tint = Color(0xFFCBD5E1))
                    }
                    IconButton(onClick = onOpenAdmin) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Admin", tint = Color(0xFFF9A8D4))
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF120E1B),
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
            ) {
                NavigationBarItem(
                    selected = activeTab == "melodies",
                    onClick = { onSelectTab("melodies") },
                    icon = { Icon(Icons.Rounded.MusicNote, contentDescription = "Melodies") },
                    label = { Text("Melodies", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFEC4899),
                        selectedTextColor = Color(0xFFF9A8D4),
                        indicatorColor = Color(0x28EC4899),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "home",
                    onClick = { onSelectTab("home") },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFEC4899),
                        selectedTextColor = Color(0xFFF9A8D4),
                        indicatorColor = Color(0x28EC4899),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = activeTab in setOf("rooms", "games", "name-game", "gallery", "secret-letter", "theme"),
                    onClick = { onSelectTab("rooms") },
                    icon = { Icon(Icons.Rounded.Apps, contentDescription = "Rooms") },
                    label = { Text("Rooms", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFEC4899),
                        selectedTextColor = Color(0xFFF9A8D4),
                        indicatorColor = Color(0x28EC4899),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val handleNavigateTarget: (String) -> Unit = { target ->
                when (target) {
                    "home", "melodies", "rooms", "games", "name-game", "gallery", "secret-letter", "theme" -> onSelectTab(target)
                    else -> onOpenWebSubRoom(target)
                }
            }

            when (activeTab) {
                "melodies" -> NativeMusicPlayerScreen(
                    initialSearchQuery = pendingMusicQuery,
                    onClearInitialQuery = { pendingMusicQuery = "" }
                )
                "rooms" -> NativeRoomsScreen(
                    site = site,
                    onOpenSubRoom = handleNavigateTarget,
                    onPlayMusicQuery = { q ->
                        pendingMusicQuery = q
                        onSelectTab("melodies")
                    }
                )
                "games" -> NativeGamesScreen(
                    site = site,
                    onBack = { onSelectTab("rooms") },
                    onNavigateTab = handleNavigateTarget,
                    onPlayMusicQuery = { q ->
                        pendingMusicQuery = q
                        onSelectTab("melodies")
                    }
                )
                "name-game" -> NativeNameGameScreen(
                    site = site,
                    onBack = { onSelectTab("rooms") },
                    onNavigateTab = handleNavigateTarget,
                    onPlayMusicQuery = { q ->
                        pendingMusicQuery = q
                        onSelectTab("melodies")
                    }
                )
                "gallery" -> NativeGalleryScreen(
                    site = site,
                    onBack = { onSelectTab("rooms") }
                )
                "secret-letter" -> NativeSecretLetterScreen(
                    site = site,
                    onBack = { onSelectTab("rooms") },
                    onNavigateTab = handleNavigateTarget,
                    onPlayMusicQuery = { q ->
                        pendingMusicQuery = q
                        onSelectTab("melodies")
                    }
                )
                "theme" -> NativeThemeScreen(
                    onBack = { onSelectTab("rooms") }
                )
                else -> NativeHomeScreen(
                    site = site,
                    isActive = activeTab == "home",
                    onNavigateTab = handleNavigateTarget,
                    onPlayMusicQuery = { q ->
                        pendingMusicQuery = q
                        onSelectTab("melodies")
                    }
                )
            }
        }
    }
}
