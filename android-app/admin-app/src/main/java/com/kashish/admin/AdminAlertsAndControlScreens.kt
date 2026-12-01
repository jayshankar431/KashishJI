package com.kashish.admin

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private val OVERLAY_THEMES = listOf(
    "velvet-rose" to "Velvet Rose",
    "midnight-aurora" to "Midnight Aurora",
    "royal-amethyst" to "Royal Amethyst",
    "golden-sunset" to "Golden Sunset",
    "emerald-lush" to "Emerald Lush",
    "obsidian-gold" to "Obsidian Gold"
)

private val OVERLAY_FONTS = listOf(
    "romantic-serif" to "Romantic Serif",
    "clean-sans" to "Clean Sans",
    "handwritten" to "Handwritten",
    "bold-editorial" to "Bold Editorial"
)

@Composable
fun kAdminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LocalKAdminPalette.current.accent,
    unfocusedBorderColor = LocalKAdminPalette.current.border,
    focusedTextColor = LocalKAdminPalette.current.text,
    unfocusedTextColor = LocalKAdminPalette.current.text,
    focusedLabelColor = LocalKAdminPalette.current.accent,
    unfocusedLabelColor = LocalKAdminPalette.current.textSoft,
    focusedContainerColor = LocalKAdminPalette.current.inputBg,
    unfocusedContainerColor = LocalKAdminPalette.current.inputBg,
    cursorColor = LocalKAdminPalette.current.accent
)

@Composable
fun KAdminAlertsScreen(
    snapshot: AdminDashboardSnapshot,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalKAdminPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf("overlay") } // "overlay" | "notification"
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var soundUrl by remember { mutableStateOf("") }
    var phoneNumber by remember(snapshot.content.callPhoneNumber) {
        mutableStateOf(snapshot.content.callPhoneNumber.ifBlank { "9817905531" })
    }
    var selectedTheme by remember { mutableStateOf("velvet-rose") }
    var selectedFont by remember { mutableStateOf("romantic-serif") }
    var includeCallButton by remember { mutableStateOf(true) }
    var actionTarget by remember { mutableStateOf("home") }
    var actionLabel by remember { mutableStateOf("Open App 💖") }
    var sending by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            KAdminSectionHeader(
                title = "Alerts & Popups",
                subtitle = "Send live overlays or push notifications to Kashish"
            )
        }

        // Mode Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(p.surface)
                    .border(1.dp, p.border, RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SegmentTab(
                    label = "Urgent Overlay",
                    icon = Icons.Rounded.Campaign,
                    selected = mode == "overlay",
                    modifier = Modifier.weight(1f)
                ) { mode = "overlay" }
                SegmentTab(
                    label = "Notification",
                    icon = Icons.Rounded.NotificationsActive,
                    selected = mode == "notification",
                    modifier = Modifier.weight(1f)
                ) { mode = "notification" }
            }
        }

        // Composer Card
        item {
            val colors = kAdminFieldColors()
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (mode == "overlay") "Overlay Title" else "Notification Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Message") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("Image URL (optional https://)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )
                    OutlinedTextField(
                        value = soundUrl,
                        onValueChange = { soundUrl = it },
                        label = { Text("Custom Sound / Ringtone URL (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text("Direct Call Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )

                    if (mode == "overlay") {
                        Text("Overlay Theme", color = p.textSoft, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(OVERLAY_THEMES) { (id, label) ->
                                val active = selectedTheme == id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (active) p.accent else p.inputBg)
                                        .border(1.dp, if (active) p.accent else p.border, RoundedCornerShape(999.dp))
                                        .kAdminTouchClickable { selectedTheme = id }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(label, color = if (active) Color.White else p.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Text("Font Style", color = p.textSoft, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(OVERLAY_FONTS) { (id, label) ->
                                val active = selectedFont == id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (active) Color(0xFF7C3AED) else p.inputBg)
                                        .border(1.dp, if (active) Color(0xFF7C3AED) else p.border, RoundedCornerShape(999.dp))
                                        .kAdminTouchClickable { selectedFont = id }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(label, color = if (active) Color.White else p.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Include Direct Call Button", color = p.text, fontSize = 13.sp)
                            Switch(
                                checked = includeCallButton,
                                onCheckedChange = { includeCallButton = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = p.accent)
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = actionLabel,
                            onValueChange = { actionLabel = it },
                            label = { Text("Action Button Label") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = colors
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val targets = listOf("home" to "Home", "letter" to "Secret Letter", "gallery" to "Gallery", "music" to "Music", "call" to "Direct Call")
                            items(targets) { (k, label) ->
                                val active = actionTarget == k
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (active) p.accent else p.inputBg)
                                        .border(1.dp, if (active) p.accent else p.border, RoundedCornerShape(999.dp))
                                        .kAdminTouchClickable { actionTarget = k }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(label, color = if (active) Color.White else p.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(p.accent, Color(0xFF9333EA))))
                            .kAdminTouchClickable(enabled = !sending) {
                                sending = true
                                scope.launch {
                                    val (ok, res) = withContext(Dispatchers.IO) {
                                        if (mode == "overlay") {
                                            AdminCloudRepository.sendOverlaySync(
                                                context = context,
                                                title = title,
                                                message = message,
                                                theme = selectedTheme,
                                                fontStyle = selectedFont,
                                                imageUrl = imageUrl,
                                                soundUrl = soundUrl,
                                                phoneNumber = phoneNumber,
                                                includeCallButton = includeCallButton
                                            )
                                        } else {
                                            AdminCloudRepository.sendNotificationSync(
                                                context = context,
                                                title = title,
                                                message = message,
                                                imageUrl = imageUrl,
                                                soundUrl = soundUrl,
                                                phoneNumber = phoneNumber,
                                                actionTarget = actionTarget,
                                                actionLabel = actionLabel
                                            )
                                        }
                                    }
                                    sending = false
                                    if (ok) {
                                        title = ""
                                        message = ""
                                        onToast(if (mode == "overlay") "Live overlay sent to Kashish!" else "Notification sent!")
                                        onRefresh()
                                    } else {
                                        onToast(res)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (sending) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (mode == "overlay") "Send Live Overlay Popup" else "Send Notification",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sent History
        item {
            KAdminSectionHeader(
                title = if (mode == "overlay") "Recent Overlays (${snapshot.overlays.size})" else "Recent Notifications (${snapshot.notifications.size})"
            )
        }

        if (mode == "overlay") {
            items(snapshot.overlays.take(25), key = { it.id }) { ov ->
                KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(ov.title, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                KAdminStatusPill(
                                    label = if (ov.active && !ov.dismissed) "ACTIVE" else "DONE",
                                    color = if (ov.active && !ov.dismissed) p.success else p.textSoft
                                )
                            }
                            if (ov.message.isNotBlank()) {
                                Text(ov.message, color = p.textSoft, fontSize = 12.sp, maxLines = 2)
                            }
                            Text("${ov.theme} • ${formatAdminTime(ov.createdAt)}", color = p.textSoft, fontSize = 10.sp)
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.danger.copy(alpha = 0.14f))
                                .kAdminTouchClickable {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            AdminCloudRepository.deleteDocSync(context, "overlays/${ov.id}")
                                        }
                                        onToast("Overlay deleted")
                                        onRefresh()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = p.danger, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        } else {
            items(snapshot.notifications.take(25), key = { it.id }) { nt ->
                KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(nt.title, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                KAdminStatusPill(
                                    label = if (nt.seen) "SEEN" else "SENT",
                                    color = if (nt.seen) p.success else p.warning
                                )
                            }
                            if (nt.message.isNotBlank()) {
                                Text(nt.message, color = p.textSoft, fontSize = 12.sp, maxLines = 2)
                            }
                            Text(formatAdminTime(nt.createdAt), color = p.textSoft, fontSize = 10.sp)
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.danger.copy(alpha = 0.14f))
                                .kAdminTouchClickable {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            AdminCloudRepository.deleteDocSync(context, "notifications/${nt.id}")
                                        }
                                        onToast("Notification deleted")
                                        onRefresh()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = p.danger, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun SegmentTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = LocalKAdminPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) p.accent else Color.Transparent)
            .kAdminTouchClickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) Color.White else p.textSoft, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = if (selected) Color.White else p.textSoft, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun KAdminControlScreen(
    snapshot: AdminDashboardSnapshot,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalKAdminPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var draft by remember { mutableStateOf(snapshot.control) }
    var volumeSlider by remember { mutableFloatStateOf(snapshot.control.musicVolume.toFloat()) }
    var saving by remember { mutableStateOf(false) }
    var pendingConfirmDanger by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    LaunchedEffect(snapshot.lastSyncedAtMs) {
        if (!saving) {
            draft = snapshot.control
            volumeSlider = snapshot.control.musicVolume.toFloat()
        }
    }

    fun persist(next: AdminAppControlConfig, okMsg: String) {
        draft = next
        saving = true
        scope.launch {
            val (ok, msg) = withContext(Dispatchers.IO) {
                AdminCloudRepository.saveAppControlConfigSync(context, next)
            }
            saving = false
            onToast(if (ok) okMsg else msg)
            if (ok) onRefresh()
        }
    }

    val colors = kAdminFieldColors()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            KAdminSectionHeader(
                title = "Live App Control",
                subtitle = "Real-time toggles synced directly to Kashish's phone"
            )
        }

        // 11 Feature Toggles
        item {
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Feature Switches (11)", color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    ControlSwitchRow("Games Tab", draft.games) { persist(draft.copy(games = it), "Games updated") }
                    ControlSwitchRow("Gallery Tab", draft.gallery) { persist(draft.copy(gallery = it), "Gallery updated") }
                    ControlSwitchRow("Secret Letter", draft.secretLetter) { persist(draft.copy(secretLetter = it), "Secret Letter updated") }
                    ControlSwitchRow("Name Game", draft.nameGame) { persist(draft.copy(nameGame = it), "Name Game updated") }
                    ControlSwitchRow("Theme Customizer", draft.theme) { persist(draft.copy(theme = it), "Theme toggle updated") }
                    ControlSwitchRow("Music Player", draft.music) { persist(draft.copy(music = it), "Music toggle updated") }
                    ControlSwitchRow("Birthday Countdown", draft.countdown) { persist(draft.copy(countdown = it), "Countdown updated") }
                    ControlSwitchRow("Send Cute Pic Upload", draft.galleryUpload) { persist(draft.copy(galleryUpload = it), "Send Pic updated") }
                    ControlSwitchRow("Send Warm Hug", draft.hug) { persist(draft.copy(hug = it), "Hug button updated") }
                    ControlSwitchRow("Direct Call Jay", draft.call) { persist(draft.copy(call = it), "Direct Call updated") }
                    ControlSwitchRow("Voice Note Recorder", draft.voiceNote) { persist(draft.copy(voiceNote = it), "Voice Note updated") }
                }
            }
        }

        // Remote Background Music Push
        item {
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = p.accent)
                        Text("Remote Background Music", color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        KAdminStatusPill(
                            label = if (draft.musicEnabled) "PLAYING" else "OFF",
                            color = if (draft.musicEnabled) p.success else p.textSoft
                        )
                    }

                    OutlinedTextField(
                        value = draft.musicUrl,
                        onValueChange = { draft = draft.copy(musicUrl = it) },
                        label = { Text("Audio URL (MP3/M4A https://)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )

                    Text("Volume: ${(volumeSlider * 100).toInt()}%", color = p.textSoft, fontSize = 12.sp)
                    Slider(
                        value = volumeSlider,
                        onValueChange = { volumeSlider = it },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(p.accent)
                                .kAdminTouchClickable(enabled = !saving) {
                                    persist(
                                        draft.copy(
                                            musicEnabled = true,
                                            musicVolume = volumeSlider.toDouble(),
                                            musicSessionId = UUID.randomUUID().toString().take(12)
                                        ),
                                        "Remote music started on Kashish's phone!"
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Play Now", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(p.danger.copy(alpha = 0.16f))
                                .border(1.dp, p.danger.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .kAdminTouchClickable(enabled = !saving) {
                                    persist(draft.copy(musicEnabled = false), "Remote music stopped")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Stop, contentDescription = null, tint = p.danger, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Stop Music", color = p.danger, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Maintenance Mode & Force Lock
        item {
            KAdminSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (draft.maintenanceMode || draft.forceLock) p.warning.copy(alpha = 0.6f) else p.border
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Safety Gates", color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                    ControlSwitchRow("Maintenance Screen", draft.maintenanceMode) { nextVal ->
                        if (nextVal) {
                            pendingConfirmDanger = "Enable Maintenance Mode?" to {
                                persist(draft.copy(maintenanceMode = true), "Maintenance mode enabled")
                            }
                        } else {
                            persist(draft.copy(maintenanceMode = false), "Maintenance mode disabled")
                        }
                    }

                    ControlSwitchRow("Force Lock App Screen", draft.forceLock) { nextVal ->
                        if (nextVal) {
                            pendingConfirmDanger = "Force Lock Kashishhh App?" to {
                                persist(draft.copy(forceLock = true), "Force Lock enabled")
                            }
                        } else {
                            persist(draft.copy(forceLock = false), "Force Lock disabled")
                        }
                    }

                    OutlinedTextField(
                        value = draft.maintenanceMessage,
                        onValueChange = { draft = draft.copy(maintenanceMessage = it) },
                        label = { Text("Maintenance Message") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )

                    OutlinedTextField(
                        value = draft.maintenanceLinkUrl,
                        onValueChange = { draft = draft.copy(maintenanceLinkUrl = it) },
                        label = { Text("Maintenance Link URL (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(p.surfaceElevated)
                            .border(1.dp, p.border, RoundedCornerShape(14.dp))
                            .kAdminTouchClickable(enabled = !saving) {
                                persist(draft, "Maintenance message saved")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Save Maintenance Text", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Mandatory APK Update Publisher
        item {
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = p.accent)
                        Text("Mandatory User APK Update", color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    ControlSwitchRow("Require APK Update Gate", draft.apkUpdateRequired) {
                        draft = draft.copy(apkUpdateRequired = it)
                    }
                    OutlinedTextField(
                        value = draft.apkLatestVersion,
                        onValueChange = { draft = draft.copy(apkLatestVersion = it) },
                        label = { Text("Target Version (e.g. 3.3.120)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )
                    OutlinedTextField(
                        value = draft.apkDownloadUrl,
                        onValueChange = { draft = draft.copy(apkDownloadUrl = it) },
                        label = { Text("Direct Kashishhh.apk Download URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )
                    OutlinedTextField(
                        value = draft.apkUpdateTitle,
                        onValueChange = { draft = draft.copy(apkUpdateTitle = it) },
                        label = { Text("Update Prompt Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )
                    OutlinedTextField(
                        value = draft.apkUpdateNotes,
                        onValueChange = { draft = draft.copy(apkUpdateNotes = it) },
                        label = { Text("Release Notes") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(p.accent, Color(0xFF9333EA))))
                            .kAdminTouchClickable(enabled = !saving) {
                                persist(draft, "APK update config published!")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Save & Publish APK Update Config", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    pendingConfirmDanger?.let { (title, action) ->
        AlertDialog(
            onDismissRequest = { pendingConfirmDanger = null },
            title = { Text(title) },
            text = { Text("Kashish's app will immediately switch into this restricted mode until you turn it off.") },
            confirmButton = {
                TextButton(onClick = {
                    pendingConfirmDanger = null
                    action()
                }) { Text("Confirm", color = p.warning) }
            },
            dismissButton = {
                TextButton(onClick = { pendingConfirmDanger = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ControlSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val p = LocalKAdminPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = p.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = p.accent,
                uncheckedThumbColor = p.textSoft,
                uncheckedTrackColor = p.inputBg
            )
        )
    }
}
