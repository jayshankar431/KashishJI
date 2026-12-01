package com.kashish.admin

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class ToolHubCard(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun KAdminMoreToolsScreen(
    snapshot: AdminDashboardSnapshot,
    activeTool: String?,
    onSelectTool: (String?) -> Unit,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit,
    onSignOut: () -> Unit
) {
    when (activeTool) {
        "media" -> MediaManagerSubScreen(snapshot, { onSelectTool(null) }, onRefresh, onToast)
        "content" -> ContentEditorSubScreen(snapshot, { onSelectTool(null) }, onRefresh, onToast)
        "activity" -> ActivityTrackerSubScreen(snapshot, { onSelectTool(null) }, onRefresh, onToast)
        "users" -> UserApprovalsSubScreen(snapshot, { onSelectTool(null) }, onRefresh, onToast)
        "contacts" -> ContactsVaultSubScreen(snapshot, { onSelectTool(null) }, onRefresh, onToast)
        "settings" -> SettingsAndRulesSubScreen(snapshot, { onSelectTool(null) }, onRefresh, onToast, onSignOut)
        else -> ToolsHubGrid(snapshot, onSelectTool)
    }
}

@Composable
private fun ToolsHubGrid(
    snapshot: AdminDashboardSnapshot,
    onSelectTool: (String) -> Unit
) {
    val p = LocalKAdminPalette.current
    val cards = listOf(
        ToolHubCard("media", "Media Manager", "${snapshot.media.size} photos • Upload & Lock Photo", Icons.Rounded.Image, Color(0xFFEC4899)),
        ToolHubCard("content", "Content Editor", "Bio, Secret Letter, Birthday & Password", Icons.Rounded.Description, Color(0xFF8B5CF6)),
        ToolHubCard("activity", "Activity Tracker", "${snapshot.activities.size} live usage logs", Icons.Rounded.History, Color(0xFF0EA5E9)),
        ToolHubCard("users", "User Approvals", "${snapshot.users.size} accounts • Approve / Block", Icons.Rounded.People, Color(0xFFF59E0B)),
        ToolHubCard("contacts", "Contacts Vault", "${snapshot.contacts.size} synced contacts", Icons.Rounded.Contacts, Color(0xFF10B981)),
        ToolHubCard("settings", "Settings & Security", "Fingerprint Lock, FCM, Cloudinary", Icons.Rounded.Settings, Color(0xFF6366F1))
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            KAdminSectionHeader(
                title = "Admin Tools",
                subtitle = "All remaining modules of your private panel"
            )
        }

        items(cards.chunked(2)) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { card ->
                    KAdminSurfaceCard(
                        modifier = Modifier
                            .weight(1f)
                            .kAdminTouchClickable { onSelectTool(card.key) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(card.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(card.icon, contentDescription = null, tint = card.accent, modifier = Modifier.size(22.dp))
                            }
                            Text(card.title, color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(card.subtitle, color = p.textSoft, fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun SubScreenTopBar(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    val p = LocalKAdminPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(p.surface)
                .border(1.dp, p.border, CircleShape)
                .kAdminTouchClickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = p.text, modifier = Modifier.size(19.dp))
        }
        Text(
            text = title,
            color = p.text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}

// =========================================================================
// 1. MEDIA MANAGER
// =========================================================================

@Composable
private fun MediaManagerSubScreen(
    snapshot: AdminDashboardSnapshot,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalKAdminPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = kAdminFieldColors()

    var newName by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Gallery") }
    var busy by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<AdminMediaItem?>(null) }
    var editName by remember { mutableStateOf("") }
    var editCat by remember { mutableStateOf("Gallery") }

    val categories = listOf("Gallery", "Home photo", "Memory", "Special")

    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        scope.launch {
            val (ok, msg) = withContext(Dispatchers.IO) {
                AdminCloudRepository.uploadImageUriToCloudinaryAndSaveSync(
                    context = context,
                    uri = uri,
                    name = newName.ifBlank { "Memory Photo" },
                    category = newCategory
                )
            }
            busy = false
            onToast(if (ok) "Uploaded to Cloudinary & saved!" else msg)
            if (ok) {
                newName = ""
                onRefresh()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenTopBar("Media Manager (${snapshot.media.size})", onBack) }

        item {
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Add New Photo", color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Photo Title / Caption") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = colors
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            val active = newCategory == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (active) p.accent else p.inputBg)
                                    .border(1.dp, if (active) p.accent else p.border, RoundedCornerShape(999.dp))
                                    .kAdminTouchClickable { newCategory = cat }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(cat, color = if (active) Color.White else p.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.horizontalGradient(listOf(p.accent, Color(0xFF9333EA))))
                                .kAdminTouchClickable(enabled = !busy) {
                                    AdminMainActivity.suppressNextBiometricLockOnce()
                                    pickImageLauncher.launch("image/*")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (busy) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Pick & Upload", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = newUrl,
                        onValueChange = { newUrl = it },
                        label = { Text("Or Paste Direct Image URL (https://)") },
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
                            .kAdminTouchClickable(enabled = !busy) {
                                busy = true
                                scope.launch {
                                    val (ok, msg) = withContext(Dispatchers.IO) {
                                        AdminCloudRepository.addMediaByUrlSync(context, newName, newUrl, newCategory)
                                    }
                                    busy = false
                                    onToast(if (ok) "Photo added!" else msg)
                                    if (ok) {
                                        newName = ""
                                        newUrl = ""
                                        onRefresh()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = p.accent, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save by URL", color = p.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(snapshot.media, key = { it.id }) { m ->
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChunkedAwareImage(
                        url = m.url,
                        contentDescription = m.name,
                        modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(p.inputBg)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(m.name, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            KAdminStatusPill(label = m.category, color = p.accent)
                            if (snapshot.content.lockPhotoUrl == m.url) {
                                KAdminStatusPill(label = "HOME PHOTO", color = p.success)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Set Lock Photo",
                                color = p.success,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.kAdminTouchClickable {
                                    scope.launch {
                                        val (ok, msg) = withContext(Dispatchers.IO) {
                                            AdminCloudRepository.setHomeLockPhotoSync(context, m.url)
                                        }
                                        onToast(if (ok) "Home Lock Photo updated!" else msg)
                                        onRefresh()
                                    }
                                }
                            )
                            Text(
                                text = "Edit",
                                color = p.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.kAdminTouchClickable {
                                    editingItem = m
                                    editName = m.name
                                    editCat = m.category
                                }
                            )
                            Text(
                                text = "Delete",
                                color = p.danger,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.kAdminTouchClickable {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            AdminCloudRepository.deleteDocSync(context, "media/${m.id}")
                                        }
                                        onToast("Photo removed")
                                        onRefresh()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    editingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Edit Media") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Name") },
                        singleLine = true
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            val active = editCat == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (active) p.accent else p.inputBg)
                                    .kAdminTouchClickable { editCat = cat }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(cat, color = if (active) Color.White else p.text, fontSize = 11.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val target = item
                    editingItem = null
                    scope.launch {
                        val (ok, msg) = withContext(Dispatchers.IO) {
                            AdminCloudRepository.updateMediaItemSync(context, target.id, editName, editCat, target.url)
                        }
                        onToast(if (ok) "Media updated" else msg)
                        onRefresh()
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Cancel") }
            }
        )
    }
}

// =========================================================================
// 2. CONTENT EDITOR
// =========================================================================

@Composable
private fun ContentEditorSubScreen(
    snapshot: AdminDashboardSnapshot,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalKAdminPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = kAdminFieldColors()

    var draft by remember { mutableStateOf(snapshot.content) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(snapshot.lastSyncedAtMs) {
        if (!saving) draft = snapshot.content
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenTopBar("Content Editor", onBack) }

        item {
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(value = draft.name, onValueChange = { draft = draft.copy(name = it) }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = draft.birthday, onValueChange = { draft = draft.copy(birthday = it) }, label = { Text("Birthday (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = draft.favouriteSong, onValueChange = { draft = draft.copy(favouriteSong = it) }, label = { Text("Favourite Song") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = draft.favouriteColour, onValueChange = { draft = draft.copy(favouriteColour = it) }, label = { Text("Favourite Colour") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = draft.homeMessage, onValueChange = { draft = draft.copy(homeMessage = it) }, label = { Text("Home Welcome Message") }, minLines = 2, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = draft.personalMessage, onValueChange = { draft = draft.copy(personalMessage = it) }, label = { Text("Secret Letter Content") }, minLines = 5, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = draft.lockPhotoUrl, onValueChange = { draft = draft.copy(lockPhotoUrl = it) }, label = { Text("Home Lock Photo URL") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = draft.secretLetterMusicUrl, onValueChange = { draft = draft.copy(secretLetterMusicUrl = it) }, label = { Text("Secret Letter Music URL") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = draft.entryPassword, onValueChange = { draft = draft.copy(entryPassword = it) }, label = { Text("Entry Lock Password (blank = disabled)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = draft.passwordHint, onValueChange = { draft = draft.copy(passwordHint = it) }, label = { Text("Password Hint") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = draft.callPhoneNumber, onValueChange = { draft = draft.copy(callPhoneNumber = it) }, label = { Text("Direct Call Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(p.accent, Color(0xFF9333EA))))
                            .kAdminTouchClickable(enabled = !saving) {
                                saving = true
                                scope.launch {
                                    val (ok, msg) = withContext(Dispatchers.IO) {
                                        AdminCloudRepository.saveContentConfigSync(context, draft)
                                    }
                                    saving = false
                                    onToast(if (ok) "Content saved to Kashishhh!" else msg)
                                    if (ok) onRefresh()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (saving) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Save All Content", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

// =========================================================================
// 3. ACTIVITY TRACKER
// =========================================================================

@Composable
private fun ActivityTrackerSubScreen(
    snapshot: AdminDashboardSnapshot,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalKAdminPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }

    val filtered = remember(snapshot.activities, query) {
        if (query.isBlank()) snapshot.activities
        else snapshot.activities.filter {
            it.description.contains(query, true) || it.type.contains(query, true) || it.deviceName.contains(query, true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SubScreenTopBar(
                title = "Activity (${snapshot.activities.size})",
                onBack = onBack,
                trailing = {
                    if (snapshot.activities.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.danger.copy(alpha = 0.14f))
                                .kAdminTouchClickable { confirmClear = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Clear All", color = p.danger, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search activity logs") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = p.textSoft) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = kAdminFieldColors()
            )
        }

        items(filtered, key = { it.id }) { act ->
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(act.description, color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = listOfNotNull(
                                act.type.takeIf { it.isNotBlank() },
                                act.deviceName.takeIf { it.isNotBlank() },
                                formatAdminTime(act.timestamp)
                            ).joinToString(" • "),
                            color = p.textSoft,
                            fontSize = 11.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.danger.copy(alpha = 0.13f))
                            .kAdminTouchClickable {
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        AdminCloudRepository.deleteDocSync(context, "activity/${act.id}")
                                    }
                                    onRefresh()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = p.danger, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear Activity Logs?") },
            text = { Text("Delete all ${snapshot.activities.size} logged activity entries?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            snapshot.activities.forEach { AdminCloudRepository.deleteDocSync(context, "activity/${it.id}") }
                        }
                        onToast("Activity cleared")
                        onRefresh()
                    }
                }) { Text("Clear", color = p.danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}

// =========================================================================
// 4. USER APPROVALS
// =========================================================================

@Composable
private fun UserApprovalsSubScreen(
    snapshot: AdminDashboardSnapshot,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalKAdminPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenTopBar("User Approvals (${snapshot.users.size})", onBack) }

        items(snapshot.users, key = { it.id }) { u ->
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.name, color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(u.email, color = p.textSoft, fontSize = 12.sp)
                        }
                        KAdminStatusPill(
                            label = if (u.approved) "APPROVED" else u.status.uppercase(),
                            color = when {
                                u.approved -> p.success
                                u.status == "blocked" -> p.danger
                                else -> p.warning
                            }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.success.copy(alpha = 0.16f))
                                .kAdminTouchClickable {
                                    scope.launch {
                                        val (ok, msg) = withContext(Dispatchers.IO) {
                                            AdminCloudRepository.updateUserApprovalSync(context, u.id, true, "approved")
                                        }
                                        onToast(if (ok) "Approved ${u.name}" else msg)
                                        onRefresh()
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = p.success, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve", color = p.success, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.warning.copy(alpha = 0.16f))
                                .kAdminTouchClickable {
                                    scope.launch {
                                        val (ok, msg) = withContext(Dispatchers.IO) {
                                            AdminCloudRepository.updateUserApprovalSync(context, u.id, false, "blocked")
                                        }
                                        onToast(if (ok) "Blocked ${u.name}" else msg)
                                        onRefresh()
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Block, contentDescription = null, tint = p.warning, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Block", color = p.warning, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.danger.copy(alpha = 0.14f))
                                .kAdminTouchClickable {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            AdminCloudRepository.deleteDocSync(context, "users/${u.id}")
                                        }
                                        onToast("Removed user record")
                                        onRefresh()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = p.danger, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

// =========================================================================
// 5. CONTACTS CLOUD VAULT
// =========================================================================

@Composable
private fun ContactsVaultSubScreen(
    snapshot: AdminDashboardSnapshot,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalKAdminPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }

    val filtered = remember(snapshot.contacts, query) {
        if (query.isBlank()) snapshot.contacts
        else snapshot.contacts.filter {
            it.name.contains(query, true) || it.phone.contains(query, true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SubScreenTopBar("Contacts Vault (${snapshot.contacts.size})", onBack) }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search name or phone") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = p.textSoft) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = kAdminFieldColors()
            )
        }

        items(filtered, key = { it.id }) { c ->
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.name, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(c.phone, color = p.textSoft, fontSize = 12.sp)
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.success.copy(alpha = 0.14f))
                            .kAdminTouchClickable {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(c.phone)}")))
                                } catch (_: Exception) {}
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Phone, contentDescription = "Dial", tint = p.success, modifier = Modifier.size(17.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.accentSoft)
                            .kAdminTouchClickable {
                                clipboard.setText(AnnotatedString(c.phone))
                                onToast("Copied ${c.phone}")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = p.accent, modifier = Modifier.size(17.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.danger.copy(alpha = 0.14f))
                            .kAdminTouchClickable {
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        AdminCloudRepository.deleteDocSync(context, "contacts/${c.id}")
                                    }
                                    onToast("Contact removed")
                                    onRefresh()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = p.danger, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

// =========================================================================
// 6. SETTINGS & SECURITY
// =========================================================================

@Composable
private fun SettingsAndRulesSubScreen(
    snapshot: AdminDashboardSnapshot,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val p = LocalKAdminPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark by KAdminThemeStore.isDark.collectAsState()
    val colors = kAdminFieldColors()

    var bioEnabled by remember { mutableStateOf(AdminAuthStore.isBiometricLockEnabled(context)) }
    var watcherEnabled by remember { mutableStateOf(AdminAuthStore.isInboxWatcherEnabled(context)) }
    var cloudName by remember(snapshot.control.cloudinaryCloudName) { mutableStateOf(snapshot.control.cloudinaryCloudName) }
    var uploadPreset by remember(snapshot.control.cloudinaryUploadPreset) { mutableStateOf(snapshot.control.cloudinaryUploadPreset) }
    var folder by remember(snapshot.control.cloudinaryGalleryFolder) { mutableStateOf(snapshot.control.cloudinaryGalleryFolder) }
    val fcmToken = remember { AdminAuthStore.getSavedFcmToken(context) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenTopBar("Settings & Security", onBack) }

        item {
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = p.accent)
                        Text("K Admin Security & Alerts", color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Fingerprint / Biometric Lock", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Require fingerprint on app open & resume", color = p.textSoft, fontSize = 11.sp)
                        }
                        Switch(
                            checked = bioEnabled,
                            onCheckedChange = {
                                bioEnabled = it
                                AdminAuthStore.setBiometricLockEnabled(context, it)
                                onToast(if (it) "Biometric lock enabled" else "Biometric lock disabled")
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = p.accent)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Live Inbox Push Alerts", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Instant alerts for hugs, pics & voice notes", color = p.textSoft, fontSize = 11.sp)
                        }
                        Switch(
                            checked = watcherEnabled,
                            onCheckedChange = {
                                watcherEnabled = it
                                AdminAuthStore.setInboxWatcherEnabled(context, it)
                                if (it) KAdminInboxWatcherService.startSafely(context)
                                else KAdminInboxWatcherService.stopSafely(context)
                                onToast(if (it) "Live Inbox alerts active" else "Live Inbox alerts paused")
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = p.accent)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dark Obsidian Theme", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Switch between Dark Obsidian & Light Clean", color = p.textSoft, fontSize = 11.sp)
                        }
                        Switch(
                            checked = isDark,
                            onCheckedChange = { KAdminThemeStore.toggle(context) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = p.accent)
                        )
                    }

                    Text(
                        text = "Admin: ${AdminAuthStore.getSavedEmail(context)} • FCM: ${if (fcmToken.isNotBlank()) "Registered ✓" else "Pending"}",
                        color = p.textSoft,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Cloudinary Upload Config
        item {
            KAdminSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Cloudinary Media Config", color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = cloudName, onValueChange = { cloudName = it }, label = { Text("Cloud Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = uploadPreset, onValueChange = { uploadPreset = it }, label = { Text("Unsigned Upload Preset") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    OutlinedTextField(value = folder, onValueChange = { folder = it }, label = { Text("Gallery Folder") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = colors)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(p.accent)
                            .kAdminTouchClickable {
                                scope.launch {
                                    val next = snapshot.control.copy(
                                        cloudinaryCloudName = cloudName.trim(),
                                        cloudinaryUploadPreset = uploadPreset.trim(),
                                        cloudinaryGalleryFolder = folder.trim()
                                    )
                                    val (ok, msg) = withContext(Dispatchers.IO) {
                                        AdminCloudRepository.saveAppControlConfigSync(context, next)
                                    }
                                    onToast(if (ok) "Cloudinary config saved!" else msg)
                                    if (ok) onRefresh()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Save Cloudinary Config", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Sign Out
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(p.danger.copy(alpha = 0.14f))
                    .border(1.dp, p.danger.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .kAdminTouchClickable { onSignOut() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, tint = p.danger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out of K Admin", color = p.danger, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}
