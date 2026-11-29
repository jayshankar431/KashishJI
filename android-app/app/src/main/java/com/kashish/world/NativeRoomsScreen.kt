package com.kashish.world

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class NativeRoomEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun NativeRoomsScreen(
    site: NativeSiteConfig,
    onOpenSubRoom: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    val rooms = buildList {
        add(
            NativeRoomEntry(
                id = "gallery",
                title = "Memories of ${site.name}",
                subtitle = "Memories, candid moments & surprises",
                icon = Icons.Rounded.Collections,
                accent = Color(0xFFF472B6)
            )
        )
        if (site.features.games) {
            add(
                NativeRoomEntry(
                    id = "games",
                    title = "Games & Play",
                    subtitle = "Quiz, mini games & surprises",
                    icon = Icons.Rounded.SportsEsports,
                    accent = Color(0xFF34D399)
                )
            )
        }
        add(
            NativeRoomEntry(
                id = "secret-letter",
                title = "The Secret Letter",
                subtitle = "A secret letter for you",
                icon = Icons.Rounded.Lock,
                accent = Color(0xFFFBBF24)
            )
        )
        add(
            NativeRoomEntry(
                id = "name-game",
                title = "The Name Game",
                subtitle = "Meaning of your name",
                icon = Icons.Rounded.AutoAwesome,
                accent = Color(0xFFA78BFA)
            )
        )
        add(
            NativeRoomEntry(
                id = "theme",
                title = "Theme & Appearance",
                subtitle = "Personalize colors & mood",
                icon = Icons.Rounded.Palette,
                accent = Color(0xFF60A5FA)
            )
        )
    }

    val topSlots = site.dynamicSlots["rooms_top"].orEmpty()
    val bottomSlots = site.dynamicSlots["rooms_bottom"].orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0810)),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (topSlots.isNotEmpty()) {
            item(key = "rooms_top_slots") {
                NativeDynamicSlotList(topSlots, onOpenSubRoom, onPlayMusicQuery)
            }
        }

        items(rooms, key = { it.id }) { room ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenSubRoom(room.id) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151220)),
                border = BorderStroke(1.dp, Color(0x26FFFFFF))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(room.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(room.icon, contentDescription = null, tint = room.accent, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.title,
                            color = Color(0xFFFDF2F8),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = room.subtitle,
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8)
                    )
                }
            }
        }

        items(site.customTabs, key = { it.id }) { tab ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenSubRoom(tab.id) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151220)),
                border = BorderStroke(1.dp, Color(0x26F472B6))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = tab.emoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tab.label, color = Color(0xFFFDF2F8), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        if (tab.subtitle.isNotBlank()) {
                            Text(tab.subtitle, color = Color(0xFFCBD5E1), fontSize = 12.sp)
                        }
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
                }
            }
        }

        if (bottomSlots.isNotEmpty()) {
            item(key = "rooms_bottom_slots") {
                NativeDynamicSlotList(bottomSlots, onOpenSubRoom, onPlayMusicQuery)
            }
        }
    }
}
