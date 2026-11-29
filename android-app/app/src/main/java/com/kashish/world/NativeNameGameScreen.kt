package com.kashish.world

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NativeNameGameScreen(
    site: NativeSiteConfig,
    onBack: () -> Unit,
    onNavigateTab: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    val meanings = site.nameMeanings
    val revealed = remember { mutableStateMapOf<Int, Boolean>() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0810)),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFFBBF24))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "The Name Game",
                        color = Color(0xFFFFF1F2),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "\"Tap each letter of your name to reveal what you mean to the world.\"",
                    color = Color(0xFFCBD5E1),
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                )
            }
        }

        itemsIndexed(meanings, key = { idx, m -> "${m.char}_$idx" }) { idx, item ->
            val isOpened = revealed[idx] == true
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { revealed[idx] = !isOpened },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isOpened) Color(0xFF1F1630) else Color(0xFF151220)
                ),
                border = BorderStroke(
                    1.dp,
                    if (isOpened) Color(0xFFEC4899) else Color(0x26FFFFFF)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isOpened) Color(0xFFEC4899) else Color(0xFF251D36)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.char,
                            color = if (isOpened) Color.White else Color(0xFFF472B6),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isOpened) item.title else "Letter ${item.char} · Tap to reveal",
                            color = Color(0xFFFFF1F2),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        AnimatedVisibility(visible = true) {
                            Text(
                                text = if (isOpened) item.desc else "Touch to uncover this golden quality...",
                                color = if (isOpened) Color(0xFFE2D9F3) else Color(0xFF94A3B8),
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        item(key = "reveal_all") {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Button(
                    onClick = {
                        meanings.indices.forEach { i -> revealed[i] = true }
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
                ) {
                    Text("Reveal All Letters ✨", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        val bottomSlots = site.dynamicSlots["name_game_bottom"].orEmpty()
        if (bottomSlots.isNotEmpty()) {
            item(key = "name_game_bottom_slots") {
                NativeDynamicSlotList(bottomSlots, onNavigateTab, onPlayMusicQuery)
            }
        }
    }
}
