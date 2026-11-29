package com.kashish.world

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

internal fun getValidDatePasscodes(): Set<String> {
    val out = HashSet<String>()
    val nowMs = System.currentTimeMillis()
    val zones = listOf(TimeZone.getTimeZone("Asia/Kolkata"), TimeZone.getDefault())
    for (tz in zones) {
        for (offset in -1..1) {
            val cal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMs
                add(Calendar.DAY_OF_YEAR, offset)
            }
            val mm = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
            val yy = (cal.get(Calendar.YEAR) % 100).toString().padStart(2, '0')
            val dd = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
            out.add("$mm$yy$dd")
        }
    }
    return out
}

internal fun computeSha256Hex(raw: String): String {
    return try {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(raw.toByteArray(Charsets.UTF_8))
        digest.joinToString("") { "%02x".format(Locale.US, it) }
    } catch (_: Exception) {
        ""
    }
}

@Composable
fun NativeSecretLetterScreen(
    site: NativeSiteConfig,
    bottomInsetDp: Int,
    onNavigateTab: (String) -> Unit = {},
    onPlayMusicQuery: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val t = LocalKashishTheme.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var inputCode by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }
    val shakeOffset = remember { Animatable(0f) }

    val validDateCodes = remember { getValidDatePasscodes() }

    fun triggerSuccessUnlock() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        unlocked = true
        errorText = ""
        NativeCloudActions.logActivityAsync(context, "Opened Secret Letter 💌", "letter")
        val letterSong = site.secretLetterMusicUrl.trim()
        if (letterSong.isNotEmpty()) {
            NativeMusicPlayerEngine.playTrack(
                context = context,
                videoId = letterSong,
                title = "Secret Letter Melody 💌",
                artist = "${site.name}'s World",
                thumbnail = site.lockPhotoUrl
            )
        }
    }

    fun matchesPasscode(rawInput: String): Boolean {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return false
        val normalized = trimmed.lowercase(Locale.US).replace(Regex("[\\s\\-_]+"), "")
        if (normalized in validDateCodes) return true
        if (trimmed.equals(site.name, ignoreCase = true)) return true
        if (site.entryPassword.isNotBlank() && trimmed.equals(site.entryPassword.trim(), ignoreCase = true)) {
            return true
        }
        val expectedHash = site.entryLockHash.trim().lowercase(Locale.US)
        if (expectedHash.isNotEmpty()) {
            val hashedTrim = computeSha256Hex(trimmed)
            val hashedNorm = computeSha256Hex(normalized)
            if (hashedTrim == expectedHash || hashedNorm == expectedHash) return true
        }
        return false
    }

    fun tryUnlock() {
        if (matchesPasscode(inputCode)) {
            triggerSuccessUnlock()
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            errorText = "That code doesn't match today's key. Tap Hint for a clue 💌"
            scope.launch {
                val pattern = listOf(-16f, 16f, -12f, 12f, -6f, 6f, 0f)
                for (dx in pattern) {
                    shakeOffset.animateTo(dx, tween(45))
                }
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "secret_letter_content") {
            if (!unlocked) {
                KashishSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                    shape = RoundedCornerShape(30.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFFF59E0B), t.accent))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "The Secret Letter",
                            color = t.text,
                            fontSize = 24.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Sealed exclusively for ${site.name}. Enter today's 6-digit date code to read what's inside.",
                            color = t.textSoft,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = inputCode,
                            onValueChange = { next ->
                                if (next.length <= 24) {
                                    inputCode = next
                                    errorText = ""
                                    if (next.trim().length >= 6 && matchesPasscode(next)) {
                                        triggerSuccessUnlock()
                                    }
                                }
                            },
                            placeholder = {
                                Text(
                                    text = "Enter secret code (MMYYDD)",
                                    color = t.textSoft.copy(alpha = 0.65f),
                                    fontSize = 14.sp
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { tryUnlock() }),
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

                        if (errorText.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorText,
                                color = Color(0xFFFB7185),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { tryUnlock() },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = t.accent,
                                contentColor = t.accentText
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Unlock Letter 💌",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(t.cardSubtle)
                                .border(1.dp, t.cardBorder, RoundedCornerShape(999.dp))
                                .clickable { showHint = !showHint }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HelpOutline,
                                contentDescription = null,
                                tint = t.accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (showHint) "Hide Hint" else "Need a Hint?",
                                color = t.textSoft,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        AnimatedVisibility(visible = showHint) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 12.dp)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(t.cardSubtle)
                                    .border(1.dp, t.cardBorder, RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = site.passwordHint,
                                    color = t.text,
                                    fontSize = 12.5.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            } else {
                KashishSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(30.dp),
                    borderWidth = 1.5.dp,
                    borderColor = Color(0x88F59E0B)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0x28F59E0B))
                                .border(1.dp, Color(0x66F59E0B), RoundedCornerShape(999.dp))
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Unlocked With Love",
                                color = if (t.isDark) Color(0xFFFDE68A) else Color(0xFFB45309),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Dearest ${site.name},",
                            color = t.text,
                            fontSize = 24.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(t.cardSubtle)
                                .border(1.dp, t.cardBorder, RoundedCornerShape(20.dp))
                                .padding(18.dp)
                        ) {
                            Text(
                                text = site.personalMessage,
                                color = t.text,
                                fontSize = 15.5.sp,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                lineHeight = 25.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = t.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Always & Forever Yours",
                                color = t.textSoft,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Seal Letter Again",
                            color = t.accent,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    unlocked = false
                                    inputCode = ""
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        val letterBottomSlots = site.dynamicSlots["secret_letter_bottom"].orEmpty()
        if (unlocked && letterBottomSlots.isNotEmpty()) {
            item(key = "secret_letter_bottom_slots") {
                NativeDynamicSlotList(letterBottomSlots, onNavigateTab, onPlayMusicQuery)
            }
        }
    }
}
