package com.kashish.world

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NativeNameGameScreen(
    site: NativeSiteConfig,
    bottomInsetDp: Int,
    onNavigateTab: (String) -> Unit = {},
    onPlayMusicQuery: (String) -> Unit = {}
) {
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current
    var revealed by remember(site.nameMeanings) { mutableStateOf(setOf<Int>()) }
    val allRevealed = revealed.size == site.nameMeanings.size && site.nameMeanings.isNotEmpty()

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
        item(key = "name_game_header") {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.accent.copy(alpha = 0.16f))
                            .border(1.dp, t.accent.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = t.accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "The Name Game",
                            color = t.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "The Magic of ${site.name}",
                        color = t.text,
                        fontSize = 24.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "\"Every letter in your name holds a quiet truth about why you are so deeply cherished.\"",
                        color = t.textSoft,
                        fontSize = 12.5.sp,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            revealed = if (allRevealed) {
                                emptySet()
                            } else {
                                site.nameMeanings.indices.toSet()
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = t.accent,
                            contentColor = t.accentText
                        )
                    ) {
                        Text(
                            text = if (allRevealed) "Hide All Letters" else "Reveal All Letters ✨",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        itemsIndexed(site.nameMeanings, key = { idx, item -> "${idx}_${item.char}" }) { idx, item ->
            val isOpen = idx in revealed
            KashishSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        revealed = if (isOpen) revealed - idx else revealed + idx
                    },
                shape = RoundedCornerShape(22.dp),
                borderWidth = if (isOpen) 1.5.dp else 1.dp,
                borderColor = if (isOpen) t.accent.copy(alpha = 0.7f) else t.cardBorder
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
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isOpen) t.accent else t.cardSubtle)
                            .border(
                                1.dp,
                                if (isOpen) t.accent else t.cardBorder,
                                RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.char.uppercase(),
                            color = if (isOpen) t.accentText else t.accent,
                            fontSize = 24.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isOpen) item.title else "Tap to reveal '${item.char.uppercase()}'",
                            color = t.text,
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        AnimatedVisibility(
                            visible = isOpen,
                            enter = fadeIn() + expandVertically()
                        ) {
                            Text(
                                text = item.desc,
                                color = t.textSoft,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        if (!isOpen) {
                            Text(
                                text = "A special quality hidden inside this letter ✨",
                                color = t.textSoft.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                    if (isOpen) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = t.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        val nameGameBottomSlots = site.dynamicSlots["name_game_bottom"].orEmpty()
        if (nameGameBottomSlots.isNotEmpty()) {
            item(key = "name_game_bottom_slots") {
                NativeDynamicSlotList(nameGameBottomSlots, onNavigateTab, onPlayMusicQuery)
            }
        }
    }
}
