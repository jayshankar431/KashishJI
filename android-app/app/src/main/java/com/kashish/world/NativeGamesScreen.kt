package com.kashish.world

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private val GAME_TABS = listOf(
    "runaway" to "Be My Love? 💖",
    "quiz" to "Heart Quiz",
    "catch" to "Catch Hearts",
    "memory" to "Memory Match",
    "spin" to "Spin Wheel",
    "scratch" to "Scratch Card",
    "meter" to "Love Meter",
    "truth" to "Truth or Dare"
)

@Composable
fun NativeGamesScreen(
    site: NativeSiteConfig,
    bottomInsetDp: Int,
    onBack: () -> Unit,
    onNavigateTab: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    val t = LocalKashishTheme.current
    var activeGame by remember { mutableStateOf("runaway") }

    if (!site.features.games) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            KashishSurfaceCard(shape = RoundedCornerShape(26.dp)) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Mini-Games section is currently paused.",
                        color = t.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = t.accent,
                            contentColor = t.accentText
                        )
                    ) {
                        Text("Back to Rooms", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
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
        item(key = "games_header") {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x2810B981))
                            .border(1.dp, Color(0x5510B981), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Playful Moments",
                            color = t.text,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "\"Laughter is the shortest distance between two hearts.\"",
                            color = t.textSoft,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }
            }
        }

        item(key = "games_tabs") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GAME_TABS, key = { it.first }) { (id, label) ->
                    FilterChip(
                        selected = activeGame == id,
                        onClick = { activeGame = id },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = t.accent,
                            selectedLabelColor = t.accentText,
                            containerColor = t.card,
                            labelColor = t.text
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = activeGame == id,
                            borderColor = t.cardBorder,
                            selectedBorderColor = t.accent
                        )
                    )
                }
            }
        }

        item(key = "game_card") {
            KashishSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Box(modifier = Modifier.padding(20.dp)) {
                    when (activeGame) {
                        "runaway" -> NativeRunawayGame(site.name)
                        "quiz" -> NativeHeartQuizGame(site.name)
                        "catch" -> NativeCatchHeartsGame()
                        "memory" -> NativeMemoryMatchGame()
                        "spin" -> NativeSpinWheelGame(site.compliments)
                        "scratch" -> NativeScratchCardGame(site.name)
                        "meter" -> NativeLoveMeterGame(site.name)
                        "truth" -> NativeTruthOrDareGame()
                    }
                }
            }
        }

        val bottomSlots = site.dynamicSlots["games_bottom"].orEmpty()
        if (bottomSlots.isNotEmpty()) {
            item(key = "games_bottom_slots") {
                NativeDynamicSlotList(bottomSlots, onNavigateTab, onPlayMusicQuery)
            }
        }
    }
}

@Composable
private fun NativeRunawayGame(name: String) {
    val t = LocalKashishTheme.current
    var accepted by remember { mutableStateOf(false) }
    var noCount by remember { mutableIntStateOf(0) }
    val noLabels = listOf("No 😢", "Are you sure?", "Think again!", "Pretty please?", "Just click Yes 💖")

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (accepted) "Yay! You made my whole world glow, $name 💖✨" else "Will you always keep smiling for me, $name?",
            color = t.text,
            fontSize = 18.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        if (accepted) {
            Button(
                onClick = { accepted = false; noCount = 0 },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText)
            ) {
                Text("Play Again", fontWeight = FontWeight.Bold)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { accepted = true },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText)
                ) {
                    Text("Yes, Always! 💖", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { noCount = (noCount + 1) % noLabels.size },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, t.cardBorder)
                ) {
                    Text(noLabels[noCount], color = t.textSoft)
                }
            }
        }
    }
}

@Composable
private fun NativeHeartQuizGame(name: String) {
    val t = LocalKashishTheme.current
    val questions = remember(name) {
        listOf(
            Triple("What makes $name's presence unforgettable?", listOf("Her warm smile", "Her kindness", "Both & everything ✨"), 2),
            Triple("Best vibe for a cozy evening?", listOf("Rain & romantic songs", "Late night drive", "Both together 💖"), 2),
            Triple("What's the cutest thing ever?", listOf("Surprise hugs", "Sweet voice notes", "All of the above 🥰"), 2)
        )
    }
    var qIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (finished) {
            Text(
                "Quiz Complete! 🎉",
                color = t.accent,
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
            Text("Score: $score / ${questions.size}", color = t.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Button(
                onClick = { qIdx = 0; score = 0; finished = false },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText)
            ) {
                Text("Play Again", fontWeight = FontWeight.Bold)
            }
        } else {
            val (q, opts, correct) = questions[qIdx]
            Text("Question ${qIdx + 1}/${questions.size}", color = t.textSoft, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(
                q,
                color = t.text,
                fontSize = 16.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            opts.forEachIndexed { idx, opt ->
                Button(
                    onClick = {
                        if (idx == correct) score++
                        if (qIdx + 1 < questions.size) qIdx++ else finished = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = t.cardSubtle, contentColor = t.text),
                    border = BorderStroke(1.dp, t.cardBorder)
                ) {
                    Text(opt, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun NativeCatchHeartsGame() {
    val t = LocalKashishTheme.current
    var running by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(15) }
    var activeSpot by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        if (running) {
            while (timeLeft > 0) {
                delay(700L)
                activeSpot = Random.nextInt(9)
                timeLeft--
            }
            running = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Score: $score 💖", color = t.accent, fontWeight = FontWeight.Bold)
            Text("Time: ${timeLeft}s", color = t.text, fontWeight = FontWeight.Bold)
        }
        for (row in 0 until 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (col in 0 until 3) {
                    val idx = row * 3 + col
                    val hasHeart = running && activeSpot == idx
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (hasHeart) t.accent else t.cardSubtle)
                            .border(1.dp, if (hasHeart) t.accent else t.cardBorder, RoundedCornerShape(16.dp))
                            .clickable(enabled = hasHeart) {
                                score++
                                activeSpot = Random.nextInt(9)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (hasHeart) "💖" else "✨", fontSize = 22.sp)
                    }
                }
            }
        }
        Button(
            onClick = { score = 0; timeLeft = 15; running = true },
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText)
        ) {
            Text(if (running) "Playing..." else "Start Catching Hearts", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NativeMemoryMatchGame() {
    val t = LocalKashishTheme.current
    val emojis = remember { listOf("💖", "🌹", "✨", "🎵", "🦋", "🌙") }
    var deck by remember { mutableStateOf((emojis + emojis).shuffled()) }
    var flipped by remember { mutableStateOf(setOf<Int>()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            val pair = flipped.toList()
            delay(500L)
            if (deck[pair[0]] == deck[pair[1]]) {
                matched = matched + pair
            }
            flipped = emptySet()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Matched ${matched.size / 2} / ${emojis.size}", color = t.accent, fontWeight = FontWeight.Bold)
        for (row in 0 until 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (col in 0 until 4) {
                    val idx = row * 4 + col
                    val isOpen = idx in flipped || idx in matched
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isOpen) t.accent.copy(alpha = 0.2f) else t.cardSubtle)
                            .border(1.dp, if (isOpen) t.accent else t.cardBorder, RoundedCornerShape(14.dp))
                            .clickable(enabled = !isOpen && flipped.size < 2) {
                                flipped = flipped + idx
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isOpen) deck[idx] else "?", fontSize = 22.sp, color = t.text)
                    }
                }
            }
        }
        Button(
            onClick = { deck = (emojis + emojis).shuffled(); flipped = emptySet(); matched = emptySet() },
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText)
        ) {
            Text("Shuffle Deck", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NativeSpinWheelGame(compliments: List<String>) {
    val t = LocalKashishTheme.current
    var result by remember { mutableStateOf("Tap Spin to get a sweet compliment ✨") }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            result,
            color = t.text,
            fontSize = 16.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = { result = compliments.randomOrNull() ?: "You are truly special 💖" },
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText)
        ) {
            Text("Spin Compliment Wheel 🎡", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NativeScratchCardGame(name: String) {
    val t = LocalKashishTheme.current
    var scratched by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (scratched) t.accent.copy(alpha = 0.16f) else t.cardSubtle)
                .border(1.dp, if (scratched) t.accent else t.cardBorder, RoundedCornerShape(18.dp))
                .clickable { scratched = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (scratched) "🎁 Unlimited hugs & smiles reserved just for you, $name! 💖" else "Tap to Scratch & Reveal ✨",
                color = t.text,
                fontSize = 15.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
        }
        if (scratched) {
            OutlinedButton(
                onClick = { scratched = false },
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, t.cardBorder)
            ) {
                Text("Reset Card", color = t.accent)
            }
        }
    }
}

@Composable
private fun NativeLoveMeterGame(name: String) {
    val t = LocalKashishTheme.current
    var percent by remember { mutableIntStateOf(100) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Bond Meter for $name: $percent% 💖",
            color = t.text,
            fontSize = 18.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold
        )
        LinearProgressIndicator(
            progress = { percent / 100f },
            color = t.accent,
            trackColor = t.cardSubtle,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
        )
        Button(
            onClick = { percent = Random.nextInt(96, 101) },
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText)
        ) {
            Text("Measure Again ✨", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NativeTruthOrDareGame() {
    val t = LocalKashishTheme.current
    val truths = remember {
        listOf(
            "What is your favorite memory we share together?",
            "Which song reminds you of us the most?",
            "What little thing always makes you smile?"
        )
    }
    val dares = remember {
        listOf(
            "Send a cute voice note right now! 🎙️",
            "Tap Send Hug on the Home screen twice! 💖",
            "Play your favorite romantic track in Melodies! 🎵"
        )
    }
    var prompt by remember { mutableStateOf("Choose Truth or Dare ✨") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            prompt,
            color = t.text,
            fontSize = 16.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { prompt = "Truth: ${truths.random()}" },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = t.accent, contentColor = t.accentText)
            ) {
                Text("Truth", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { prompt = "Dare: ${dares.random()}" },
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, t.cardBorder)
            ) {
                Text("Dare", color = t.accent, fontWeight = FontWeight.Bold)
            }
        }
    }
}
