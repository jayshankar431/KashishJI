package com.kashish.world

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Shared Coil model resolver supporting HTTPS URLs, `data:image/...;base64,...`,
 * and `firestore-chunked://<chunkGroupId>` natively across Home, Gallery, and Dynamic Slots.
 */
@Composable
fun rememberResolvedImageModel(rawUrl: String): Any? {
    val context = LocalContext.current
    val trimmed = remember(rawUrl) { rawUrl.trim() }
    val state by produceState<Any?>(
        initialValue = if (trimmed.startsWith("http", ignoreCase = true)) trimmed else null,
        key1 = trimmed
    ) {
        value = when {
            trimmed.isEmpty() -> null
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("data:", ignoreCase = true) ||
                trimmed.startsWith("firestore-chunked://", ignoreCase = true) -> {
                withContext(Dispatchers.IO) {
                    NativeSiteRepository.resolveChunkedImageBytesSync(context, trimmed)
                }
            }
            else -> null
        }
    }
    return state
}

@Composable
fun NativeDynamicSlotList(
    items: List<NativeDynamicSlotItem>,
    onNavigateTab: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    if (items.isEmpty()) return
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val t = LocalKashishTheme.current
    var lightboxUrlAndTitle by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items.forEach { item ->
            val schemeAccent = resolveSlotSchemeAccent(item.colorScheme, t.accent)
            val schemeBg = if (item.colorScheme == "default" || item.colorScheme.isBlank()) {
                t.card
            } else {
                schemeAccent.copy(alpha = if (t.isDark) 0.14f else 0.08f)
            }
            val schemeBorder = if (item.colorScheme == "default" || item.colorScheme.isBlank()) {
                t.cardBorder
            } else {
                schemeAccent.copy(alpha = 0.35f)
            }
            val hasAction = item.actionType.isNotBlank() &&
                !item.actionType.equals("none", ignoreCase = true)

            when (item.type) {
                "button", "link" -> {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            handleDynamicSlotAction(
                                context = context,
                                item = item,
                                onNavigateTab = onNavigateTab,
                                onPlayMusicQuery = onPlayMusicQuery
                            )
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = schemeAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = item.title.ifBlank { item.buttonLabel.ifBlank { "Open" } },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(${item.subtitle})",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        if (item.actionType.equals("external_url", ignoreCase = true) ||
                            item.actionType.equals("url", ignoreCase = true)
                        ) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                "banner" -> {
                    val bannerImage = rememberResolvedImageModel(item.imageUrl)
                    val bannerIcon = remember(item.iconName) { resolveSlotIcon(item.iconName) }
                    KashishSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .let { mod ->
                                if (hasAction) {
                                    mod.kashishTouchClickable(pressedScale = 0.97f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        handleDynamicSlotAction(context, item, onNavigateTab, onPlayMusicQuery)
                                    }
                                } else if (bannerImage != null && item.imageUrl.isNotBlank()) {
                                    mod.kashishTouchClickable(pressedScale = 0.98f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        lightboxUrlAndTitle = item.imageUrl to item.title
                                    }
                                } else {
                                    mod
                                }
                            },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = schemeBg,
                        borderColor = schemeBorder
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (bannerImage != null) {
                                AsyncImage(
                                    model = bannerImage,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(t.cardSubtle)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(schemeAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = bannerIcon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    if (item.title.isNotBlank()) {
                                        Text(
                                            text = item.title,
                                            color = t.text,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val sub = item.subtitle.ifBlank { item.content }
                                    if (sub.isNotBlank()) {
                                        Text(
                                            text = sub,
                                            color = t.textSoft,
                                            fontSize = 11.5.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (hasAction) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = t.textSoft
                                    )
                                }
                            }
                        }
                    }
                }

                "quote" -> {
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        containerColor = schemeBg,
                        borderColor = schemeBorder
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatQuote,
                                contentDescription = null,
                                tint = schemeAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "\"${item.content.ifBlank { item.subtitle.ifBlank { item.title } }}\"",
                                    color = t.text,
                                    fontSize = 15.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 22.sp
                                )
                                val credit = item.author.ifBlank { if (item.content.isNotBlank()) item.title else "" }
                                if (credit.isNotBlank()) {
                                    Text(
                                        text = "— $credit",
                                        color = schemeAccent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                "letter" -> {
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        containerColor = schemeBg,
                        borderColor = schemeBorder
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(schemeAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Mail, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                                }
                                Column {
                                    if (item.title.isNotBlank()) {
                                        Text(
                                            text = item.title,
                                            color = t.text,
                                            fontSize = 16.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (item.subtitle.isNotBlank()) {
                                        Text(
                                            text = item.subtitle,
                                            color = t.textSoft,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                            }
                            if (item.content.isNotBlank()) {
                                Text(
                                    text = item.content,
                                    color = t.text,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 22.sp,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                            if (item.author.isNotBlank()) {
                                Text(
                                    text = "— ${item.author}",
                                    color = schemeAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                "countdown" -> {
                    NativeDynamicCountdownCard(
                        item = item,
                        accent = schemeAccent,
                        containerColor = schemeBg,
                        borderColor = schemeBorder
                    )
                }

                "music" -> {
                    val audioUrl = item.imageUrl.ifBlank { item.actionTarget }
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        containerColor = schemeBg,
                        borderColor = schemeBorder
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(schemeAccent)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        if (audioUrl.startsWith("http", ignoreCase = true) ||
                                            audioUrl.startsWith("firestore-chunked://", ignoreCase = true) ||
                                            audioUrl.startsWith("data:", ignoreCase = true)
                                        ) {
                                            NativeMusicPlayerEngine.playTrack(
                                                context = context,
                                                videoId = audioUrl,
                                                title = item.title.ifBlank { "Special Melody ✨" },
                                                artist = item.subtitle.ifBlank { "Kashish World" },
                                                thumbnail = ""
                                            )
                                        } else if (audioUrl.isNotBlank()) {
                                            onPlayMusicQuery(audioUrl)
                                        } else if (item.title.isNotBlank()) {
                                            onPlayMusicQuery(item.title)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play Music", tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title.ifBlank { "Music Track" },
                                    color = t.text,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.subtitle.isNotBlank()) {
                                    Text(
                                        text = item.subtitle,
                                        color = t.textSoft,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = schemeAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                "video" -> {
                    val videoUrl = item.imageUrl.ifBlank { item.actionTarget }
                    KashishSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        containerColor = schemeBg,
                        borderColor = schemeBorder
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(schemeAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    if (item.title.isNotBlank()) {
                                        Text(
                                            text = item.title,
                                            color = t.text,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (item.subtitle.isNotBlank()) {
                                        Text(
                                            text = item.subtitle,
                                            color = t.textSoft,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                            if (videoUrl.startsWith("http", ignoreCase = true)) {
                                Button(
                                    onClick = {
                                        try {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl)).apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                            )
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Unable to open video", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = schemeAccent, contentColor = Color.White),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Play Video", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                "gallery" -> {
                    val urls = remember(item.galleryUrls, item.imageUrl) {
                        item.galleryUrls.ifEmpty {
                            if (item.imageUrl.isNotBlank()) listOf(item.imageUrl) else emptyList()
                        }
                    }
                    if (urls.isNotEmpty()) {
                        KashishSurfaceCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            containerColor = schemeBg,
                            borderColor = schemeBorder
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (item.title.isNotBlank()) {
                                    Text(
                                        text = item.title,
                                        color = t.text,
                                        fontSize = 16.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (item.subtitle.isNotBlank()) {
                                    Text(
                                        text = item.subtitle,
                                        color = t.textSoft,
                                        fontSize = 12.sp
                                    )
                                }
                                urls.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { rawPhotoUrl ->
                                            val resolvedModel = rememberResolvedImageModel(rawPhotoUrl)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(t.cardSubtle)
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        lightboxUrlAndTitle = rawPhotoUrl to item.title
                                                    }
                                            ) {
                                                if (resolvedModel != null) {
                                                    AsyncImage(
                                                        model = resolvedModel,
                                                        contentDescription = item.title,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                            }
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Handles "image", "text", "card", and any custom block types gracefully
                    val rawImg = item.imageUrl.ifBlank {
                        if (item.type == "image") item.actionTarget else ""
                    }
                    val resolvedImage = rememberResolvedImageModel(rawImg)
                    KashishSurfaceCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .let { mod ->
                                if (hasAction || rawImg.isNotBlank()) {
                                    mod.kashishTouchClickable(pressedScale = 0.98f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (hasAction) {
                                            handleDynamicSlotAction(context, item, onNavigateTab, onPlayMusicQuery)
                                        } else if (rawImg.isNotBlank()) {
                                            lightboxUrlAndTitle = rawImg to item.title
                                        }
                                    }
                                } else mod
                            },
                        shape = RoundedCornerShape(22.dp),
                        containerColor = schemeBg,
                        borderColor = schemeBorder
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (resolvedImage != null) {
                                AsyncImage(
                                    model = resolvedImage,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(t.cardSubtle)
                                )
                                if (item.title.isNotBlank() || item.subtitle.isNotBlank() || item.content.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                            if (item.title.isNotBlank()) {
                                Text(
                                    text = item.title,
                                    color = t.text,
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (item.subtitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.subtitle,
                                    color = if (item.type == "text") schemeAccent else t.textSoft,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (item.content.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.content,
                                    color = t.text.copy(alpha = 0.9f),
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp
                                )
                            }
                            if (hasAction) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    horizontalArrangement = Arrangement.End,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            handleDynamicSlotAction(context, item, onNavigateTab, onPlayMusicQuery)
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = schemeAccent,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(
                                            text = item.buttonLabel.ifBlank { "Open" },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    lightboxUrlAndTitle?.let { (rawUrl, title) ->
        val resolved = rememberResolvedImageModel(rawUrl)
        Dialog(
            onDismissRequest = { lightboxUrlAndTitle = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF5050409))
                    .clickable { lightboxUrlAndTitle = null }
            ) {
                if (resolved != null) {
                    AsyncImage(
                        model = resolved,
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }
                IconButton(
                    onClick = { lightboxUrlAndTitle = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .clip(CircleShape)
                        .background(Color(0x66FFFFFF))
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NativeDynamicCountdownCard(
    item: NativeDynamicSlotItem,
    accent: Color,
    containerColor: Color,
    borderColor: Color
) {
    val t = LocalKashishTheme.current
    val targetMs = remember(item.targetDate) { parseTargetDateMillis(item.targetDate) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(targetMs) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val diffSec = if (targetMs > nowMs) ((targetMs - nowMs) / 1000L) else 0L
    val days = diffSec / 86_400L
    val hours = (diffSec % 86_400L) / 3_600L
    val mins = (diffSec % 3_600L) / 60L
    val secs = diffSec % 60L

    KashishSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        containerColor = containerColor,
        borderColor = borderColor
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                }
                Column {
                    if (item.title.isNotBlank()) {
                        Text(text = item.title, color = t.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    if (item.subtitle.isNotBlank()) {
                        Text(text = item.subtitle, color = t.textSoft, fontSize = 11.5.sp)
                    }
                }
            }

            if (diffSec > 0L) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        days.toString().padStart(2, '0') to "DAYS",
                        hours.toString().padStart(2, '0') to "HOURS",
                        mins.toString().padStart(2, '0') to "MINS",
                        secs.toString().padStart(2, '0') to "SECS"
                    ).forEach { (value, label) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(t.cardSubtle)
                                .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(14.dp))
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = value,
                                color = accent,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = label,
                                color = t.textSoft,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = item.content.ifBlank { "✨ The special moment is here! 💖" },
                    color = accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun parseTargetDateMillis(raw: String): Long {
    val clean = raw.trim()
    if (clean.isEmpty()) return 0L
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm",
        "yyyy-MM-dd HH:mm",
        "yyyy-MM-dd"
    )
    for (p in patterns) {
        try {
            val sdf = SimpleDateFormat(p, Locale.US).apply {
                if (p.endsWith("'Z'")) timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = sdf.parse(clean)
            if (parsed != null) return parsed.time
        } catch (_: Exception) {}
    }
    return 0L
}

private fun resolveSlotIcon(iconName: String): ImageVector {
    return when (iconName.trim().lowercase(Locale.US)) {
        "heart" -> Icons.Rounded.Favorite
        "gift" -> Icons.Rounded.CardGiftcard
        "star" -> Icons.Rounded.Star
        "phone" -> Icons.Rounded.Phone
        "message" -> Icons.Rounded.ChatBubbleOutline
        "camera" -> Icons.Rounded.CameraAlt
        "music" -> Icons.Rounded.MusicNote
        "smile" -> Icons.Rounded.SentimentSatisfiedAlt
        "zap" -> Icons.Rounded.FlashOn
        "info" -> Icons.Rounded.Info
        "external" -> Icons.Rounded.OpenInNew
        "clock" -> Icons.Rounded.Schedule
        "quote" -> Icons.Rounded.FormatQuote
        "mail" -> Icons.Rounded.Mail
        else -> Icons.Rounded.AutoAwesome
    }
}

private fun resolveSlotSchemeAccent(scheme: String, defaultAccent: Color): Color {
    return when (scheme.lowercase()) {
        "rose" -> Color(0xFFF43F5E)
        "amber" -> Color(0xFFF59E0B)
        "emerald" -> Color(0xFF10B981)
        "indigo" -> Color(0xFF6366F1)
        "purple" -> Color(0xFFA855F7)
        "cyan" -> Color(0xFF06B6D4)
        else -> defaultAccent
    }
}

private fun handleDynamicSlotAction(
    context: Context,
    item: NativeDynamicSlotItem,
    onNavigateTab: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    val target = item.actionTarget.trim()
    when (item.actionType.lowercase()) {
        "navigate", "tab" -> if (target.isNotEmpty()) onNavigateTab(target)
        "call" -> {
            val num = target.ifBlank { NativeSiteRepository.siteConfig.value.callPhoneNumber }
            CallAndOverlayHelper.placeDirectCall(context, num)
        }
        "music" -> {
            if (target.startsWith("http", ignoreCase = true) ||
                target.startsWith("firestore-chunked://", ignoreCase = true)
            ) {
                NativeMusicPlayerEngine.playTrack(
                    context = context,
                    videoId = target,
                    title = item.title.ifBlank { "Special Track ✨" },
                    artist = item.subtitle.ifBlank { "Kashish World" },
                    thumbnail = ""
                )
            } else if (target.isNotEmpty()) {
                onPlayMusicQuery(target)
            }
        }
        "toast", "haptic" -> {
            val msg = target.ifBlank { item.subtitle.ifBlank { item.title } }
            if (msg.isNotBlank()) Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
        "external_url", "url", "link" -> {
            if (target.isNotEmpty()) {
                val safeUrl = if (target.startsWith("http://", ignoreCase = true) ||
                    target.startsWith("https://", ignoreCase = true)
                ) target else "https://$target"
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                } catch (_: Exception) {}
            }
        }
    }
}
