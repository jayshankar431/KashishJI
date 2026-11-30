package com.kashish.world

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 100% Native Jetpack Compose renderer for any Admin-created Custom Tab (`custom_tab_<id>`).
 * Displays the tab's title, emoji, subtitle, and all Dynamic Slot widgets assigned to that tab
 * without ever opening a WebView.
 */
@Composable
fun NativeCustomTabScreen(
    tabId: String,
    site: NativeSiteConfig,
    bottomInsetDp: Int,
    onNavigateTab: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    val t = LocalKashishTheme.current
    val cleanId = tabId.removePrefix("custom_tab_")
    val customTab = remember(site.customTabs, cleanId) {
        site.customTabs.firstOrNull { it.id == cleanId || "custom_tab_${it.id}" == tabId }
    }
    val slots = remember(site.dynamicSlots, tabId, cleanId) {
        site.dynamicSlots[tabId]
            ?: site.dynamicSlots["custom_tab_$cleanId"]
            ?: site.dynamicSlots[cleanId]
            ?: emptyList()
    }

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
        item(key = "custom_tab_header") {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(t.accent.copy(alpha = 0.16f))
                            .border(1.dp, t.accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = customTab?.emoji?.ifBlank { "✨" } ?: "✨",
                            fontSize = 24.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = customTab?.label ?: "Special Room",
                            color = t.text,
                            fontSize = 21.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        if (!customTab?.subtitle.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = customTab!!.subtitle,
                                color = t.textSoft,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        }

        if (slots.isNotEmpty()) {
            item(key = "custom_tab_slots") {
                NativeDynamicSlotList(
                    items = slots,
                    onNavigateTab = onNavigateTab,
                    onPlayMusicQuery = onPlayMusicQuery
                )
            }
        } else {
            item(key = "custom_tab_empty") {
                KashishSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text(
                        text = "Nothing added to this room yet. Anything you add from Admin Panel's Slot Editor will appear here automatically ✨",
                        color = t.textSoft,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            }
        }
    }
}

/**
 * Full-screen Admin-controlled Native Gates (Maintenance Mode, Mandatory APK Update, Force Lock).
 * When `apkUpdateRequired` or `maintenanceMode` is turned ON from Admin Panel, it triggers immediately
 * (and includes a dismiss button if signed in as Admin so the Admin can test and verify the popup on their phone).
 */
@Composable
fun NativeAdminControlGatesOverlay(
    site: NativeSiteConfig,
    isAdmin: Boolean
) {
    val context = LocalContext.current
    val installedVersion = remember(context) { PermissionReporter.getInstalledVersionName(context) }

    // Track user/admin dismissal for the current session + version
    var dismissedUpdateKey by remember { mutableStateOf("") }
    var dismissedMaintenance by remember(site.maintenanceMode) { mutableStateOf(false) }
    var forceLockUnlocked by remember(site.forceLock) { mutableStateOf(false) }

    val updateKey = "${site.apkUpdateRequired}_${site.apkLatestVersion}_${site.apkDownloadUrl}"
    val isRemoteNewer = remember(installedVersion, site.apkLatestVersion) {
        NativeCloudActions.isRemoteVersionNewer(installedVersion, site.apkLatestVersion)
    }
    // Trigger update popup whenever Admin turns ON `apkUpdateRequired` (even if version string wasn't bumped yet,
    // or when remote version is newer than installed version), unless already dismissed in this session.
    val needsMandatoryUpdate = site.apkUpdateRequired &&
        dismissedUpdateKey != updateKey &&
        (isRemoteNewer || installedVersion != site.apkLatestVersion || site.apkUpdateRequired)

    when {
        site.maintenanceMode && !dismissedMaintenance -> NativeMaintenanceGate(
            site = site,
            canDismiss = isAdmin,
            onDismiss = { dismissedMaintenance = true }
        )
        needsMandatoryUpdate -> NativeMandatoryUpdateGate(
            site = site,
            installedVersion = installedVersion,
            canDismiss = true,
            onDismiss = { dismissedUpdateKey = updateKey }
        )
        site.forceLock && !forceLockUnlocked && !isAdmin -> NativeForceLockGate(
            site = site,
            onUnlocked = { forceLockUnlocked = true }
        )
    }
}

@Composable
private fun NativeMaintenanceGate(
    site: NativeSiteConfig,
    canDismiss: Boolean = false,
    onDismiss: () -> Unit = {}
) {
    val context = LocalContext.current
    val t = LocalKashishTheme.current
    var downloading by remember { mutableStateOf(false) }
    var progressPct by remember { mutableIntStateOf(0) }
    var statusMsg by remember { mutableStateOf("") }

    KashishThemedBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(t.accent, t.accentHover))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Text(
                        text = "Updating Your World ✨",
                        color = t.text,
                        fontSize = 23.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = site.maintenanceMessage,
                        color = t.textSoft,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    if (downloading) {
                        LinearProgressIndicator(
                            progress = { (progressPct / 100f).coerceIn(0f, 1f) },
                            color = t.accent,
                            trackColor = t.cardSubtle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                        Text(statusMsg, color = t.textSoft, fontSize = 12.sp)
                    }
                    if (site.maintenanceLinkUrl.startsWith("https://")) {
                        Button(
                            onClick = {
                                if (site.maintenanceLinkUrl.endsWith(".apk", ignoreCase = true)) {
                                    downloading = true
                                    NativeCloudActions.downloadAndInstallApkNative(
                                        context = context,
                                        downloadUrl = site.maintenanceLinkUrl
                                    ) { pct, text, done, err ->
                                        progressPct = pct
                                        statusMsg = err ?: text
                                        if (done) downloading = false
                                    }
                                } else {
                                    try {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(site.maintenanceLinkUrl)).apply {
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                        )
                                    } catch (_: Exception) {}
                                }
                            },
                            enabled = !downloading,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(site.maintenanceLinkLabel, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (canDismiss) {
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = t.cardSubtle,
                                contentColor = t.textSoft
                            ),
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        ) {
                            Text("Admin Preview: Dismiss", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeMandatoryUpdateGate(
    site: NativeSiteConfig,
    installedVersion: String,
    canDismiss: Boolean = true,
    onDismiss: () -> Unit = {}
) {
    val context = LocalContext.current
    val t = LocalKashishTheme.current
    var downloading by remember { mutableStateOf(false) }
    var progressPct by remember { mutableIntStateOf(0) }
    var statusMsg by remember { mutableStateOf("") }

    val displayLatestVersion = remember(site.apkLatestVersion, installedVersion) {
        if (site.apkLatestVersion.isBlank() || site.apkLatestVersion == "3.0.0") {
            "Latest"
        } else {
            "v${site.apkLatestVersion}"
        }
    }

    KashishThemedBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFF06B6D4), t.accent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Text(
                        text = site.apkUpdateTitle,
                        color = t.text,
                        fontSize = 22.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Installed: v$installedVersion  →  Update: $displayLatestVersion",
                        color = t.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = site.apkUpdateNotes,
                        color = t.textSoft,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    if (downloading || statusMsg.isNotEmpty()) {
                        LinearProgressIndicator(
                            progress = { (progressPct / 100f).coerceIn(0f, 1f) },
                            color = t.accent,
                            trackColor = t.cardSubtle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                        Text(statusMsg, color = t.textSoft, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                    Button(
                        onClick = {
                            downloading = true
                            statusMsg = "Starting download..."
                            NativeCloudActions.downloadAndInstallApkNative(
                                context = context,
                                downloadUrl = site.apkDownloadUrl
                            ) { pct, text, done, err ->
                                progressPct = pct
                                statusMsg = err ?: text
                                if (done) downloading = false
                            }
                        },
                        enabled = !downloading,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (downloading) "Downloading ($progressPct%)..." else "Download & Install Update 💖",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (canDismiss && !downloading) {
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = t.cardSubtle,
                                contentColor = t.textSoft
                            ),
                            modifier = Modifier.fillMaxWidth().height(40.dp)
                        ) {
                            Text("Remind Me Later", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeForceLockGate(
    site: NativeSiteConfig,
    onUnlocked: () -> Unit
) {
    val t = LocalKashishTheme.current
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    val validDateCodes = remember { getValidDatePasscodes() }
    val activeHint = site.entryLockHint.ifBlank { site.passwordHint }
    val placeholderText = site.entryPlaceholder.ifBlank { "Enter unlock code" }

    fun verify() {
        val clean = code.trim()
        val normalized = clean.lowercase().replace(Regex("[\\s\\-_]+"), "")
        val expectedHash = site.entryLockHash.trim().lowercase()
        val hashMatched = expectedHash.isNotEmpty() &&
            (computeSha256Hex(clean) == expectedHash || computeSha256Hex(normalized) == expectedHash)
        val passwordMatched = site.entryPassword.isNotBlank() &&
            clean.equals(site.entryPassword.trim(), ignoreCase = true)

        if (normalized in validDateCodes ||
            clean.equals(site.name, ignoreCase = true) ||
            passwordMatched ||
            hashMatched
        ) {
            onUnlocked()
        } else {
            error = "Incorrect unlock code. $activeHint"
        }
    }

    KashishThemedBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFF59E0B), t.accent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Text(
                        text = "${site.name}'s Sanctuary Locked",
                        color = t.text,
                        fontSize = 22.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Enter today's unlock code to enter your private world.",
                        color = t.textSoft,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it; error = "" },
                        placeholder = { Text(placeholderText, color = t.textSoft.copy(alpha = 0.65f)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { verify() }),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = t.inputBg,
                            unfocusedContainerColor = t.inputBg,
                            focusedBorderColor = t.accent,
                            unfocusedBorderColor = t.cardBorder,
                            focusedTextColor = t.text,
                            unfocusedTextColor = t.text,
                            cursorColor = t.accent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (error.isNotEmpty()) {
                        Text(error, color = Color(0xFFFB7185), fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                    Button(
                        onClick = { verify() },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Unlock Sanctuary 💖", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
