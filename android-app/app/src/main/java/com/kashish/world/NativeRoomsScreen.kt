package com.kashish.world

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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
private data class RoomCardEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector?,
    val emoji: String = "",
    val gradient: List<Color>,
    val isCustom: Boolean = false
)

@Composable
fun NativeRoomsScreen(
    site: NativeSiteConfig,
    bottomInsetDp: Int,
    onSelectRoom: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current

    val rooms = remember(
        site.name,
        site.hideDefaultGallery,
        site.features.prepareExam,
        site.features.gallery,
        site.features.games,
        site.features.secretLetter,
        site.features.nameGame,
        site.features.theme,
        site.customTabs
    ) {
        buildList {
            if (site.features.prepareExam) {
                add(
                    RoomCardEntry(
                        id = "prepare-exam",
                        title = "Prepare Your Exam",
                        subtitle = "NTA NEET UG NCERT Class 11 & 12 practice tests (+4 / -1)",
                        icon = Icons.Rounded.School,
                        gradient = listOf(Color(0xFF6366F1), Color(0xFFEC4899))
                    )
                )
            }
            if (site.features.gallery && !site.hideDefaultGallery) {
                add(
                    RoomCardEntry(
                        id = "gallery",
                        title = "Precious Frames 📸",
                        subtitle = "Cherished photos, smiles & treasured moments",
                        icon = Icons.Rounded.Collections,
                        gradient = listOf(Color(0xFFEC4899), Color(0xFFF43F5E))
                    )
                )
            }
            if (site.features.games) {
                add(
                    RoomCardEntry(
                        id = "games",
                        title = "Games & Play",
                        subtitle = "8 fun romantic mini-games made just for you",
                        icon = Icons.Rounded.SportsEsports,
                        gradient = listOf(Color(0xFF10B981), Color(0xFF059669))
                    )
                )
            }
            if (site.features.secretLetter) {
                add(
                    RoomCardEntry(
                        id = "secret-letter",
                        title = "The Secret Letter",
                        subtitle = "Unlock a heartfelt private note with today's code",
                        icon = Icons.Rounded.Lock,
                        gradient = listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                    )
                )
            }
            if (site.features.nameGame) {
                add(
                    RoomCardEntry(
                        id = "name-game",
                        title = "The Name Game",
                        subtitle = "Discover the hidden magic behind every letter of ${site.name}",
                        icon = Icons.Rounded.AutoAwesome,
                        gradient = listOf(Color(0xFF8B5CF6), Color(0xFF6366F1))
                    )
                )
            }
            if (site.features.theme) {
                add(
                    RoomCardEntry(
                        id = "theme",
                        title = "Theme & Appearance",
                        subtitle = "Switch between Default, Liquid Glass, Glass, Blush & Pastel",
                        icon = Icons.Rounded.Palette,
                        gradient = listOf(Color(0xFF06B6D4), Color(0xFF3B82F6))
                    )
                )
            }
            add(
                RoomCardEntry(
                    id = "settings",
                    title = "Notifications & Settings",
                    subtitle = "Live alerts, profile, permissions, cache & account",
                    icon = Icons.Rounded.Notifications,
                    gradient = listOf(Color(0xFFF43F5E), Color(0xFFFB7185))
                )
            )
            site.customTabs.forEach { custom ->
                add(
                    RoomCardEntry(
                        id = "custom_tab_${custom.id}",
                        title = custom.label,
                        subtitle = custom.subtitle.ifBlank { "Special custom sanctuary room" },
                        icon = null,
                        emoji = custom.emoji.ifBlank { "✨" },
                        gradient = listOf(Color(0xFFA855F7), Color(0xFFEC4899)),
                        isCustom = true
                    )
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = (bottomInsetDp + 24).dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "rooms_top_signature_pill") {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.card)
                        .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Crafted with",
                        color = t.textSoft,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .size(17.dp)
                            .clip(CircleShape)
                            .background(Color(0x33F43F5E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Love",
                            tint = Color(0xFFF43F5E),
                            modifier = Modifier.size(11.5.dp)
                        )
                    }
                    Text(
                        text = "by Jay",
                        color = t.text,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item(key = "rooms_header") {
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
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(t.accent.copy(alpha = 0.18f))
                            .border(1.dp, t.accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = t.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Explore Your World",
                            color = t.text,
                            fontSize = 21.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Every room crafted with love for ${site.name}",
                            color = t.textSoft,
                            fontSize = 12.5.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.cardSubtle)
                            .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${rooms.size} Rooms",
                            color = t.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        val topSlots = site.dynamicSlots["rooms_top"].orEmpty()
        if (topSlots.isNotEmpty()) {
            item(key = "rooms_top_slots") {
                NativeDynamicSlotList(topSlots, onSelectRoom, onPlayMusicQuery)
            }
        }

        items(rooms, key = { it.id }, contentType = { "room_card" }) { room ->
            val iconBrush = remember(room.gradient) { Brush.linearGradient(room.gradient) }
            KashishSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .kashishTouchClickable(pressedScale = 0.97f) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectRoom(room.id)
                    },
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(iconBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        if (room.icon != null) {
                            Icon(
                                imageVector = room.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        } else {
                            Text(text = room.emoji, fontSize = 22.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.title,
                            color = t.text,
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = room.subtitle,
                            color = t.textSoft,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(t.cardSubtle),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open ${room.title}",
                            tint = t.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        val bottomSlots = site.dynamicSlots["rooms_bottom"].orEmpty()
        if (bottomSlots.isNotEmpty()) {
            item(key = "rooms_bottom_slots") {
                NativeDynamicSlotList(bottomSlots, onSelectRoom, onPlayMusicQuery)
            }
        }
    }
}
