package com.kashish.world

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

@Composable
fun NativeHomeScreen(
    site: NativeSiteConfig,
    isActive: Boolean,
    onNavigateTab: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    val context = LocalContext.current
    var hugSentToast by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0810)),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "hero") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161122)),
                border = BorderStroke(1.dp, Color(0x3DF472B6))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF231336), Color(0xFF140E1F))
                            )
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (site.lockPhotoUrl.startsWith("http")) {
                        AsyncImage(
                            model = site.lockPhotoUrl,
                            contentDescription = site.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    } else {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Color(0x33EC4899)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = Color(0xFFF472B6),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Text(
                        text = "${site.name}'s World",
                        color = Color(0xFFFFF1F2),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = site.homeMessage,
                        color = Color(0xFFE2D9F3),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                    ) {
                        if (site.features.hug) {
                            Button(
                                onClick = {
                                    hugSentToast = true
                                    CallAndOverlayHelper.showHighPriorityBannerNotification(
                                        context = context,
                                        title = "Hug Sent 💖",
                                        message = "Sending a warm hug to ${site.name}!"
                                    )
                                },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (hugSentToast) "Hug Sent 💖" else "Send Hug", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (site.features.call) {
                            OutlinedButton(
                                onClick = { CallAndOverlayHelper.placeDirectCall(context, site.callPhoneNumber) },
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, Color(0x66F472B6)),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, tint = Color(0xFFF9A8D4), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call", color = Color(0xFFFCE7F3), fontWeight = FontWeight.SemiBold)
                            }
                        }

                        OutlinedButton(
                            onClick = { onNavigateTab("melodies") },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, Color(0x55A78BFA)),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(0xFFC4B5FD), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Music", color = Color(0xFFEDE9FE), fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (site.features.voiceNote || site.features.galleryUpload) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                        ) {
                            if (site.features.voiceNote) {
                                OutlinedButton(
                                    onClick = { onNavigateTab("home-voice") },
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, Color(0x66F43F5E)),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Icon(Icons.Rounded.Mic, contentDescription = null, tint = Color(0xFFFDA4AF), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Voice Note", color = Color(0xFFFFE4E6), fontWeight = FontWeight.SemiBold)
                                }
                            }
                            if (site.features.galleryUpload) {
                                OutlinedButton(
                                    onClick = { onNavigateTab("cute-pic") },
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, Color(0x66FBBF24)),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Send Picture", color = Color(0xFFFEF3C7), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        val quickSlots = site.dynamicSlots["home_quick_actions"].orEmpty()
        if (quickSlots.isNotEmpty()) {
            item(key = "slot_quick_actions") {
                NativeDynamicSlotList(quickSlots, onNavigateTab, onPlayMusicQuery)
            }
        }

        val afterHeroSlots = site.dynamicSlots["home_after_hero"].orEmpty()
        if (afterHeroSlots.isNotEmpty()) {
            item(key = "slot_after_hero") {
                NativeDynamicSlotList(afterHeroSlots, onNavigateTab, onPlayMusicQuery)
            }
        }

        item(key = "countdown") {
            NativeBirthdayCountdownCard(
                name = site.name,
                birthday = site.birthday,
                isActive = isActive
            )
        }

        val beforeRoomsSlots = site.dynamicSlots["home_before_rooms"].orEmpty()
        if (beforeRoomsSlots.isNotEmpty()) {
            item(key = "slot_before_rooms") {
                NativeDynamicSlotList(beforeRoomsSlots, onNavigateTab, onPlayMusicQuery)
            }
        }

        val bottomSlots = site.dynamicSlots["home_bottom"].orEmpty()
        if (bottomSlots.isNotEmpty()) {
            item(key = "slot_bottom") {
                NativeDynamicSlotList(bottomSlots, onNavigateTab, onPlayMusicQuery)
            }
        }
    }
}

@Composable
private fun NativeBirthdayCountdownCard(
    name: String,
    birthday: String,
    isActive: Boolean
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(isActive) {
        while (isActive) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val parts = birthday.split("-")
    val bMonth = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: 11
    val bDay = parts.getOrNull(2)?.toIntOrNull()?.coerceIn(1, 31) ?: 11

    val istTz = TimeZone.getTimeZone("Asia/Kolkata")
    val cal = Calendar.getInstance(istTz).apply { timeInMillis = nowMs }
    val curYear = cal.get(Calendar.YEAR)

    val targetCal = Calendar.getInstance(istTz).apply {
        set(curYear, bMonth - 1, bDay, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= nowMs) {
            add(Calendar.YEAR, 1)
        }
    }
    val diffSec = ((targetCal.timeInMillis - nowMs).coerceAtLeast(0L)) / 1000L
    val days = diffSec / 86400L
    val hours = (diffSec % 86400L) / 3600L
    val mins = (diffSec % 3600L) / 60L
    val secs = diffSec % 60L

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151220)),
        border = BorderStroke(1.dp, Color(0x2EFBBF24))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "✨ $name's Birthday Countdown",
                color = Color(0xFFFDE68A),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CountdownUnitBox(days, "Days", Modifier.weight(1f))
                CountdownUnitBox(hours, "Hours", Modifier.weight(1f))
                CountdownUnitBox(mins, "Mins", Modifier.weight(1f))
                CountdownUnitBox(secs, "Secs", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CountdownUnitBox(value: Long, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF211B31))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString().padStart(2, '0'),
            color = Color(0xFFFFFBEB),
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label.uppercase(),
            color = Color(0xFFA78BFA),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
