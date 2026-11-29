package com.kashish.world

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 100% Native Jetpack Compose Notifications, Profile & Settings Hub:
 * - Live Firestore Notifications feed with one-tap Mark Seen
 * - Authenticated User Profile & Device Info
 * - Live Android Permissions Health + One-Tap Permission Setup & Contacts Sync
 * - Offline Audio/Art/API Cache Metrics + Clear Cache
 * - Secure Sign Out with confirmation
 */
@Composable
fun NativeSettingsAndNotificationsScreen(
    isAdmin: Boolean,
    bottomInsetDp: Int,
    onNavigateTab: (String) -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val t = LocalKashishTheme.current

    var activeSection by remember { mutableStateOf("notifications") } // "notifications" | "settings"
    var notifications by remember { mutableStateOf<List<NativeCloudActions.NativeNotificationItem>>(emptyList()) }
    var loadingNotifications by remember { mutableStateOf(true) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val userName = remember(context) { PermissionReporter.getSavedUserName(context) }
    val userEmail = remember(context) { PermissionReporter.getSavedUserEmail(context).ifBlank { "Signed-in Account" } }
    val deviceName = remember(context) { DeviceNameResolver.getFriendlyDeviceName(context) }
    val appVersion = remember(context) { PermissionReporter.getInstalledVersionName(context) }

    var permSnapshot by remember { mutableStateOf(PermissionReporter.collectSnapshot(context)) }
    var audioCacheMb by remember { mutableDoubleStateOf(0.0) }
    var artCacheMb by remember { mutableDoubleStateOf(0.0) }
    var apiCacheMb by remember { mutableDoubleStateOf(0.0) }

    fun reloadNotifications() {
        scope.launch {
            loadingNotifications = true
            notifications = withContext(Dispatchers.IO) {
                NativeCloudActions.fetchNotificationsSync(context)
            }
            loadingNotifications = false
        }
    }

    fun reloadCacheStats() {
        scope.launch {
            val stats = withContext(Dispatchers.IO) {
                Triple(
                    NativeMusicPlayerEngine.getAudioCacheSizeMb(context),
                    LocalBundleAssetInterceptor.getArtCacheSizeMb(context),
                    NativeMediaDataService.getApiCacheSizeMb(context)
                )
            }
            audioCacheMb = stats.first
            artCacheMb = stats.second
            apiCacheMb = stats.third
            permSnapshot = PermissionReporter.collectSnapshot(context)
        }
    }

    LaunchedEffect(Unit) {
        reloadNotifications()
        reloadCacheStats()
    }

    val unreadCount = remember(notifications) { notifications.count { !it.seen } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = (bottomInsetDp + 24).dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Mode Switcher
        item(key = "settings_header") {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (activeSection == "notifications") "Notifications" else "Settings & Profile",
                                color = t.text,
                                fontSize = 24.sp,
                                fontFamily = KashishFonts.Script,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$deviceName • v$appVersion",
                                color = t.textSoft,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = {
                                reloadNotifications()
                                reloadCacheStats()
                            }
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = t.accent)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.cardSubtle)
                            .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "notifications" to (if (unreadCount > 0) "Notifications ($unreadCount)" else "Notifications"),
                            "settings" to "Profile & Settings"
                        ).forEach { (id, label) ->
                            val selected = activeSection == id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) t.accent else Color.Transparent)
                                    .clickable { activeSection = id }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) t.accentText else t.textSoft,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeSection == "notifications") {
            if (loadingNotifications) {
                item(key = "notif_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = t.accent)
                    }
                }
            } else if (notifications.isEmpty()) {
                item(key = "notif_empty") {
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = null,
                                tint = t.accent,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = "All caught up ✨",
                                color = t.text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "New messages and surprises sent from Admin Panel will appear right here.",
                                color = t.textSoft,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            } else {
                items(notifications, key = { "notif_${it.id}" }) { item ->
                    KashishSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (!item.seen) {
                                    NativeCloudActions.markNotificationSeenAsync(context, item.id)
                                    notifications = notifications.map {
                                        if (it.id == item.id) it.copy(seen = true) else it
                                    }
                                }
                                if (item.targetTab.isNotBlank()) {
                                    onNavigateTab(item.targetTab)
                                }
                            },
                        shape = RoundedCornerShape(20.dp),
                        borderColor = if (!item.seen) t.accent.copy(alpha = 0.7f) else t.cardBorder
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.title,
                                    color = t.text,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!item.seen) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(t.accent)
                                    )
                                }
                            }
                            if (item.message.isNotBlank()) {
                                Text(
                                    text = item.message,
                                    color = t.textSoft,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                            }
                            if (item.createdAtMs > 0L) {
                                val timeStr = remember(item.createdAtMs) {
                                    SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(item.createdAtMs))
                                }
                                Text(
                                    text = timeStr,
                                    color = t.textSoft.copy(alpha = 0.65f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Profile Card
            item(key = "profile_card") {
                KashishSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(t.accent, t.accentHover))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(userName, color = t.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(userEmail, color = t.textSoft, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = if (isAdmin) "Authorized Administrator • Verified" else "Private Sanctuary Member",
                                color = t.accent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (isAdmin) {
                item(key = "admin_webview_card") {
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        borderColor = t.accent.copy(alpha = 0.55f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = t.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Admin Control Center",
                                        color = t.text,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Manage media, slots, tabs, alerts & remote settings in WebView",
                                        color = t.textSoft,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Button(
                                onClick = onOpenAdmin,
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = t.accent,
                                    contentColor = t.accentText
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open Admin Panel (WebView)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Permissions & Live Sync Card
            item(key = "permissions_card") {
                KashishSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = t.accent, modifier = Modifier.size(20.dp))
                            Text("Permissions & Background Health", color = t.text, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                        }
                        PermissionStatusRow("Notifications", permSnapshot.notifications)
                        PermissionStatusRow("System Overlay Popups", permSnapshot.overlay || !permSnapshot.overlaySupported)
                        PermissionStatusRow("Direct Phone Call", permSnapshot.callPhone)
                        PermissionStatusRow("Camera & Microphone", permSnapshot.camera && permSnapshot.microphone)
                        PermissionStatusRow("Contacts Cloud Backup", permSnapshot.contacts)
                        PermissionStatusRow("Unrestricted Battery", permSnapshot.batteryUnrestricted)

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(
                                        Intent(context, PermissionSetupActivity::class.java).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                },
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, t.cardBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = null, tint = t.text, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Permissions", color = t.text, fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    NativeCloudActions.syncDeviceContactsIfNeededAsync(context, force = true)
                                    Toast.makeText(context, "Syncing contacts backup...", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Sync Contacts", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Offline Storage & Cache Manager
            item(key = "cache_card") {
                KashishSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Offline Music & Image Cache", color = t.text, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format(
                                Locale.US,
                                "Audio Cache: %.1f MB  •  Artwork: %.1f MB  •  Search Cache: %.1f MB",
                                audioCacheMb,
                                artCacheMb,
                                apiCacheMb
                            ),
                            color = t.textSoft,
                            fontSize = 12.5.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onNavigateTab("theme") },
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, t.cardBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = null, tint = t.accent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Theme Studio", color = t.text, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            NativeMediaDataService.clearAllNativeCaches(context)
                                        }
                                        reloadCacheStats()
                                        Toast.makeText(context, "Native caches cleared ✨", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, t.cardBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, tint = t.textSoft, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Clear Cache", color = t.textSoft, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Secure Sign Out
            item(key = "signout_card") {
                OutlinedButton(
                    onClick = { showSignOutDialog = true },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, Color(0x88FB7185)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Sign Out Safely", color = Color(0xFFFB7185), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = t.cardSolid,
            titleContentColor = t.text,
            textContentColor = t.textSoft,
            title = { Text("Sign Out?", fontWeight = FontWeight.Bold) },
            text = { Text("This clears your local session token safely on this device. You can sign back in anytime.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    }
                ) {
                    Text("Sign Out", color = Color(0xFFFB7185), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel", color = t.textSoft)
                }
            }
        )
    }
}

@Composable
private fun PermissionStatusRow(label: String, granted: Boolean) {
    val t = LocalKashishTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = t.textSoft, fontSize = 13.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (granted) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Granted",
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = if (granted) "Active" else "Needed",
                color = if (granted) Color(0xFF10B981) else Color(0xFFF59E0B),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
