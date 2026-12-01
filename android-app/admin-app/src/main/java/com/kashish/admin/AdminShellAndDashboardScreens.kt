package com.kashish.admin

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class AdminTabDef(
    val key: String,
    val label: String,
    val icon: ImageVector
)

private val ADMIN_TABS = listOf(
    AdminTabDef("dashboard", "Home", Icons.Rounded.Dashboard),
    AdminTabDef("inbox", "Inbox", Icons.Rounded.Inbox),
    AdminTabDef("alerts", "Alerts", Icons.Rounded.NotificationsActive),
    AdminTabDef("control", "Control", Icons.Rounded.Tune),
    AdminTabDef("more", "Tools", Icons.Rounded.Apps)
)

fun formatAdminTime(tsMs: Long): String {
    if (tsMs <= 0L) return "Never"
    val diff = System.currentTimeMillis() - tsMs
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${diff / 60_000L}m ago"
        diff < 86_400_000L -> "${diff / 3_600_000L}h ago"
        else -> SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(tsMs))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KAdminMainShell(
    requestedTab: String?,
    onConsumedRequestedTab: () -> Unit,
    onSignOut: () -> Unit
) {
    val p = LocalKAdminPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snapshot by AdminCloudRepository.snapshot.collectAsState()
    val isDark by KAdminThemeStore.isDark.collectAsState()

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { ADMIN_TABS.size })
    var activeSubTool by remember { mutableStateOf<String?>(null) }
    var toastMsg by remember { mutableStateOf<String?>(null) }

    fun showToast(msg: String) {
        toastMsg = msg
    }

    fun refreshNow() {
        scope.launch {
            withContext(Dispatchers.IO) {
                AdminCloudRepository.refreshAllSync(context)
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshNow()
        while (true) {
            delay(30_000L)
            withContext(Dispatchers.IO) {
                AdminCloudRepository.refreshAllSync(context)
            }
        }
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2800L)
            toastMsg = null
        }
    }

    LaunchedEffect(requestedTab) {
        val target = requestedTab ?: return@LaunchedEffect
        val idx = ADMIN_TABS.indexOfFirst { it.key == target }
        if (idx >= 0) {
            activeSubTool = null
            pagerState.animateScrollToPage(idx)
        }
        onConsumedRequestedTab()
    }

    BackHandler(enabled = activeSubTool != null || pagerState.currentPage != 0) {
        if (activeSubTool != null) {
            activeSubTool = null
        } else {
            scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    val unreadInboxCount = remember(snapshot.inbox) { snapshot.inbox.count { !it.read } }

    KAdminBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "K Admin",
                            color = p.text,
                            fontSize = 22.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (snapshot.isRefreshing) {
                                "Syncing live data…"
                            } else if (snapshot.lastSyncedAtMs > 0L) {
                                "Synced ${formatAdminTime(snapshot.lastSyncedAtMs)}"
                            } else {
                                "Connecting to Kashishhh…"
                            },
                            color = p.textSoft,
                            fontSize = 11.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(p.surface)
                                .border(1.dp, p.border, CircleShape)
                                .kAdminTouchClickable { KAdminThemeStore.toggle(context) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle theme",
                                tint = p.text,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(p.surface)
                                .border(1.dp, p.border, CircleShape)
                                .kAdminTouchClickable(enabled = !snapshot.isRefreshing) { refreshNow() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (snapshot.isRefreshing) {
                                CircularProgressIndicator(
                                    color = p.accent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh",
                                    tint = p.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Swipeable Main Pages
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    beyondBoundsPageCount = 1,
                    userScrollEnabled = activeSubTool == null
                ) { page ->
                    when (page) {
                        0 -> KAdminDashboardScreen(
                            snapshot = snapshot,
                            onJumpTab = { tabKey ->
                                val idx = ADMIN_TABS.indexOfFirst { it.key == tabKey }
                                if (idx >= 0) scope.launch { pagerState.animateScrollToPage(idx) }
                            },
                            onOpenTool = { toolKey ->
                                activeSubTool = toolKey
                                scope.launch { pagerState.animateScrollToPage(4) }
                            }
                        )

                        1 -> KAdminInboxScreen(
                            items = snapshot.inbox,
                            onRefresh = { refreshNow() },
                            onToast = { showToast(it) }
                        )

                        2 -> KAdminAlertsScreen(
                            snapshot = snapshot,
                            onRefresh = { refreshNow() },
                            onToast = { showToast(it) }
                        )

                        3 -> KAdminControlScreen(
                            snapshot = snapshot,
                            onRefresh = { refreshNow() },
                            onToast = { showToast(it) }
                        )

                        4 -> KAdminMoreToolsScreen(
                            snapshot = snapshot,
                            activeTool = activeSubTool,
                            onSelectTool = { activeSubTool = it },
                            onRefresh = { refreshNow() },
                            onToast = { showToast(it) },
                            onSignOut = onSignOut
                        )
                    }
                }

                // Bottom Navigation Dock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(p.navBg)
                        .border(1.dp, p.border, RoundedCornerShape(24.dp))
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ADMIN_TABS.forEachIndexed { idx, tab ->
                        val selected = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) p.accentSoft else Color.Transparent)
                                .kAdminTouchClickable {
                                    if (idx != 4) activeSubTool = null
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = if (selected) p.accent else p.textSoft,
                                        modifier = Modifier.size(21.dp)
                                    )
                                    if (tab.key == "inbox" && unreadInboxCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(p.danger),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (unreadInboxCount > 9) "9+" else unreadInboxCount.toString(),
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = tab.label,
                                    color = if (selected) p.accent else p.textSoft,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Floating Toast Feedback
            AnimatedVisibility(
                visible = !toastMsg.isNullOrBlank(),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp, start = 20.dp, end = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(p.surfaceElevated)
                        .border(1.dp, p.accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = toastMsg.orEmpty(),
                        color = p.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun KAdminDashboardScreen(
    snapshot: AdminDashboardSnapshot,
    onJumpTab: (String) -> Unit,
    onOpenTool: (String) -> Unit
) {
    val p = LocalKAdminPalette.current
    val unread = remember(snapshot.inbox) { snapshot.inbox.count { !it.read } }
    val pendingUsers = remember(snapshot.users) { snapshot.users.count { !it.approved && it.status != "blocked" } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!snapshot.lastError.isNullOrBlank()) {
            item {
                KAdminSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = p.danger.copy(alpha = 0.5f),
                    containerColor = p.danger.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = snapshot.lastError,
                        color = p.danger,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // KPI Row 1
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardStatTile(
                    title = "App Opens",
                    value = snapshot.stats.appOpens.toString(),
                    sub = "Screen: ${snapshot.stats.lastActiveScreen}",
                    accent = p.accent,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatTile(
                    title = "Warm Hugs",
                    value = snapshot.stats.hugs.toString(),
                    sub = "$unread unread inbox",
                    accent = Color(0xFFF43F5E),
                    modifier = Modifier.weight(1f),
                    onClick = { onJumpTab("inbox") }
                )
            }
        }

        // KPI Row 2
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardStatTile(
                    title = "Gallery Media",
                    value = snapshot.media.size.toString(),
                    sub = "Manage photos",
                    accent = Color(0xFF8B5CF6),
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenTool("media") }
                )
                DashboardStatTile(
                    title = "Users",
                    value = snapshot.users.size.toString(),
                    sub = if (pendingUsers > 0) "$pendingUsers pending" else "All reviewed",
                    accent = if (pendingUsers > 0) p.warning else p.success,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenTool("users") }
                )
            }
        }

        // Kashish Device Health Card
        item {
            val d = snapshot.deviceStatus
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kashish's Phone Health",
                                color = p.text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${d.deviceModel} • v${d.appVersion} (${formatAdminTime(d.updatedAt)})",
                                color = p.textSoft,
                                fontSize = 12.sp
                            )
                        }
                        KAdminStatusPill(
                            label = if (d.backgroundServiceRunning) "ONLINE" else "IDLE",
                            color = if (d.backgroundServiceRunning) p.success else p.warning
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val perms = listOf(
                            "Notifs" to d.notifications,
                            "Overlay" to d.overlay,
                            "Full-Screen" to d.fullScreenIntent,
                            "Direct Call" to d.callPhone,
                            "Battery Free" to d.batteryUnrestricted,
                            "Camera" to d.camera,
                            "Mic" to d.microphone,
                            "Contacts" to d.contacts
                        )
                        items(perms) { (label, granted) ->
                            KAdminStatusPill(
                                label = if (granted) "✓ $label" else "✕ $label",
                                color = if (granted) p.success else p.danger
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            KAdminSectionHeader(title = "Quick Actions", subtitle = "Instant native control")
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionPill(
                    label = "Send Popup",
                    modifier = Modifier.weight(1f),
                    accent = p.accent
                ) { onJumpTab("alerts") }
                QuickActionPill(
                    label = "App Control",
                    modifier = Modifier.weight(1f),
                    accent = Color(0xFF7C3AED)
                ) { onJumpTab("control") }
                QuickActionPill(
                    label = "Contacts (${snapshot.contacts.size})",
                    modifier = Modifier.weight(1f),
                    accent = p.success
                ) { onOpenTool("contacts") }
            }
        }

        // Recent Inbox Preview
        item {
            Spacer(Modifier.height(4.dp))
            KAdminSectionHeader(
                title = "Latest From Kashish",
                subtitle = "Hugs, cute pics & voice notes"
            )
        }

        if (snapshot.inbox.isEmpty()) {
            item {
                KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No inbox items yet. When Kashish sends a hug, pic, or voice note, it appears here instantly.",
                        color = p.textSoft,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(snapshot.inbox.take(4), key = { it.id }) { item ->
                KAdminSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .kAdminTouchClickable { onJumpTab("inbox") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val icon = when (item.type) {
                            "hug" -> Icons.Rounded.Favorite
                            "photo" -> Icons.Rounded.PhotoCamera
                            "voice" -> Icons.Rounded.Mic
                            else -> Icons.Rounded.Inbox
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = p.accent, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.caption.ifBlank { item.type.replaceFirstChar { it.uppercase() } },
                                color = p.text,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatAdminTime(item.createdAt),
                                color = p.textSoft,
                                fontSize = 11.sp
                            )
                        }
                        if (!item.read) {
                            KAdminStatusPill(label = "NEW", color = p.accent)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun DashboardStatTile(
    title: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val p = LocalKAdminPalette.current
    val baseMod = if (onClick != null) modifier.kAdminTouchClickable { onClick() } else modifier
    KAdminSurfaceCard(modifier = baseMod) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, color = p.textSoft, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(text = value, color = accent, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text(text = sub, color = p.textSoft, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    modifier: Modifier = Modifier,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.16f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .kAdminTouchClickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun KAdminInboxScreen(
    items: List<AdminInboxItem>,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalKAdminPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var filter by remember { mutableStateOf("all") }
    var lightboxItem by remember { mutableStateOf<AdminInboxItem?>(null) }
    var replyTarget by remember { mutableStateOf<AdminInboxItem?>(null) }
    var replyText by remember { mutableStateOf("") }
    var confirmClearAll by remember { mutableStateOf(false) }

    // Single reusable Media3 ExoPlayer for inline voice note playback
    var playingId by remember { mutableStateOf<String?>(null) }
    var isLoadingAudioId by remember { mutableStateOf<String?>(null) }
    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context.applicationContext).build()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED || state == Player.STATE_IDLE) {
                    playingId = null
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            try { exoPlayer.release() } catch (_: Exception) {}
        }
    }

    fun toggleVoicePlayback(item: AdminInboxItem) {
        if (playingId == item.id) {
            exoPlayer.stop()
            playingId = null
            return
        }
        isLoadingAudioId = item.id
        scope.launch {
            val uri: Uri? = withContext(Dispatchers.IO) {
                val url = item.mediaUrl.trim()
                when {
                    url.startsWith("http://", true) || url.startsWith("https://", true) -> Uri.parse(url)
                    url.startsWith("firestore-chunked://") || url.startsWith("data:", true) -> {
                        val bytes = AdminCloudRepository.resolveChunkedAssetBytesSync(context, url)
                        if (bytes != null && bytes.isNotEmpty()) {
                            val outFile = File(context.cacheDir, "inbox_voice_${item.id.hashCode()}.m4a")
                            outFile.writeBytes(bytes)
                            Uri.fromFile(outFile)
                        } else null
                    }
                    else -> null
                }
            }
            isLoadingAudioId = null
            if (uri != null) {
                exoPlayer.stop()
                exoPlayer.setMediaItem(MediaItem.fromUri(uri))
                exoPlayer.prepare()
                exoPlayer.playWhenReady = true
                playingId = item.id
            } else {
                onToast("Unable to load voice note audio.")
            }
        }
    }

    val filtered = remember(items, filter) {
        when (filter) {
            "unread" -> items.filter { !it.read }
            "hug" -> items.filter { it.type == "hug" }
            "photo" -> items.filter { it.type == "photo" }
            "voice" -> items.filter { it.type == "voice" }
            else -> items
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            KAdminSectionHeader(
                title = "Kashish Inbox",
                subtitle = "${items.size} total • ${items.count { !it.read }} unread",
                trailing = {
                    if (items.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.danger.copy(alpha = 0.14f))
                                .kAdminTouchClickable { confirmClearAll = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Clear All", color = p.danger, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val chips = listOf(
                    "all" to "All (${items.size})",
                    "unread" to "Unread (${items.count { !it.read }})",
                    "hug" to "Hugs",
                    "photo" to "Cute Pics",
                    "voice" to "Voice Notes"
                )
                items(chips) { (key, label) ->
                    val active = filter == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) p.accent else p.surface)
                            .border(1.dp, if (active) p.accent else p.border, RoundedCornerShape(999.dp))
                            .kAdminTouchClickable { filter = key }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.White else p.textSoft,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No matching inbox messages.",
                        color = p.textSoft,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            KAdminSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (!item.read) p.accent.copy(alpha = 0.65f) else p.border
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KAdminStatusPill(
                                label = item.type.uppercase(Locale.US),
                                color = when (item.type) {
                                    "hug" -> Color(0xFFF43F5E)
                                    "photo" -> Color(0xFF8B5CF6)
                                    "voice" -> Color(0xFF0EA5E9)
                                    else -> p.accent
                                }
                            )
                            Text(
                                text = formatAdminTime(item.createdAt),
                                color = p.textSoft,
                                fontSize = 11.sp
                            )
                        }
                        if (!item.read) {
                            KAdminStatusPill(label = "UNREAD", color = p.accent)
                        }
                    }

                    if (item.caption.isNotBlank()) {
                        Text(
                            text = item.caption,
                            color = p.text,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }

                    // Photo preview (supports https:// AND firestore-chunked://)
                    if (item.type == "photo" && item.mediaUrl.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(p.inputBg)
                                .kAdminTouchClickable { lightboxItem = item }
                        ) {
                            ChunkedAwareImage(
                                url = item.mediaUrl,
                                contentDescription = item.caption,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Voice Note player bar
                    if (item.type == "voice" && item.mediaUrl.isNotBlank()) {
                        val isPlaying = playingId == item.id
                        val isLoading = isLoadingAudioId == item.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(p.inputBg)
                                .border(1.dp, p.border, RoundedCornerShape(14.dp))
                                .kAdminTouchClickable { toggleVoicePlayback(item) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(p.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play voice note",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPlaying) "Playing Voice Note…" else "Tap to Play Voice Note",
                                    color = p.text,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (item.durationSec > 0L) "Duration: ${item.durationSec}s" else "Native Media3 Audio",
                                    color = p.textSoft,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Action Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InboxActionButton(
                            icon = if (item.read) Icons.Rounded.MarkEmailUnread else Icons.Rounded.MarkEmailRead,
                            label = if (item.read) "Unread" else "Mark Read",
                            tint = p.success,
                            modifier = Modifier.weight(1f)
                        ) {
                            scope.launch {
                                val (ok, msg) = withContext(Dispatchers.IO) {
                                    AdminCloudRepository.markInboxReadSync(context, item.id, !item.read)
                                }
                                onToast(if (ok) "Updated" else msg)
                                onRefresh()
                            }
                        }

                        InboxActionButton(
                            icon = Icons.Rounded.Reply,
                            label = "Reply",
                            tint = p.accent,
                            modifier = Modifier.weight(1f)
                        ) {
                            replyTarget = item
                            replyText = ""
                        }

                        InboxActionButton(
                            icon = Icons.Rounded.Delete,
                            label = "Delete",
                            tint = p.danger,
                            modifier = Modifier.weight(1f)
                        ) {
                            scope.launch {
                                val (ok, msg) = withContext(Dispatchers.IO) {
                                    AdminCloudRepository.deleteDocSync(context, "inbox/${item.id}")
                                }
                                onToast(if (ok) "Deleted from inbox" else msg)
                                onRefresh()
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    // Full-screen Photo Lightbox
    lightboxItem?.let { item ->
        Dialog(
            onDismissRequest = { lightboxItem = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .padding(16.dp)
            ) {
                ChunkedAwareImage(
                    url = item.mediaUrl,
                    contentDescription = item.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .kAdminTouchClickable { lightboxItem = null },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }

    // Quick Reply Notification Dialog
    replyTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { replyTarget = null },
            title = { Text("Quick Reply to Kashish") },
            text = {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    label = { Text("Your sweet reply") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val msgToSend = replyText.trim()
                        if (msgToSend.isBlank()) return@TextButton
                        replyTarget = null
                        scope.launch {
                            val (ok, err) = withContext(Dispatchers.IO) {
                                AdminCloudRepository.sendNotificationSync(
                                    context = context,
                                    title = "Jay replied to your ${target.type} 💖",
                                    message = msgToSend
                                )
                            }
                            onToast(if (ok) "Reply notification sent!" else err)
                            onRefresh()
                        }
                    }
                ) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { replyTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (confirmClearAll) {
        AlertDialog(
            onDismissRequest = { confirmClearAll = false },
            title = { Text("Clear Entire Inbox?") },
            text = { Text("This will permanently delete all ${items.size} items in Kashish's inbox.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClearAll = false
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                items.forEach { AdminCloudRepository.deleteDocSync(context, "inbox/${it.id}") }
                            }
                            onToast("Inbox cleared")
                            onRefresh()
                        }
                    }
                ) { Text("Delete All", color = p.danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearAll = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun InboxActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.13f))
            .kAdminTouchClickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
fun ChunkedAwareImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val trimmed = url.trim()
    val isChunkedOrData = trimmed.startsWith("firestore-chunked://") || trimmed.startsWith("data:", true)

    if (!isChunkedOrData) {
        AsyncImage(
            model = trimmed,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        var bitmap by remember(trimmed) { mutableStateOf<ImageBitmap?>(null) }
        var failed by remember(trimmed) { mutableStateOf(false) }
        LaunchedEffect(trimmed) {
            val loaded = withContext(Dispatchers.IO) {
                val bytes = AdminCloudRepository.resolveChunkedAssetBytesSync(context, trimmed)
                if (bytes != null) {
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                } else null
            }
            bitmap = loaded
            failed = loaded == null
        }
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            when {
                bitmap != null -> Image(
                    bitmap = bitmap!!,
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize()
                )
                failed -> Text("Photo unavailable", color = LocalKAdminPalette.current.textSoft, fontSize = 12.sp)
                else -> CircularProgressIndicator(
                    color = LocalKAdminPalette.current.accent,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
