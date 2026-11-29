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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
    onBack: () -> Unit,
    onNavigateTab: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    var activeGame by remember { mutableStateOf("runaway") }

    if (!site.features.games) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0810))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151220)),
                border = BorderStroke(1.dp, Color(0x33F472B6))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Mini-Games section is currently paused.",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
                    ) {
                        Text("Back to Rooms", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0810)),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color(0xFF34D399))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Playful Moments",
                        color = Color(0xFFFFF1F2),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "\"Laughter is the shortest distance between two hearts.\"",
                    color = Color(0xFFCBD5E1),
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }

        item(key = "tabs") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GAME_TABS, key = { it.first }) { (id, label) ->
                    FilterChip(
                        selected = activeGame == id,
                        onClick = { activeGame = id },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFEC4899),
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF161221),
                            labelColor = Color(0xFFE2E8F0)
                        )
                    )
                }
            }
        }

        item(key = "game_card") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151220)),
                border = BorderStroke(1.dp, Color(0x33F472B6))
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
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        if (accepted) {
            Button(
                onClick = { accepted = false; noCount = 0 },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
            ) {
                Text("Play Again", color = Color.White)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { accepted = true },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
                ) {
                    Text("Yes, Always! 💖", color = Color.White, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { noCount = (noCount + 1) % noLabels.size },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, Color(0x55FFFFFF))
                ) {
                    Text(noLabels[noCount], color = Color(0xFFCBD5E1))
                }
            }
        }
    }
}

@Composable
private fun NativeHeartQuizGame(name: String) {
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
            Text("Quiz Complete! 🎉", color = Color(0xFFFDE68A), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Score: $score / ${questions.size}", color = Color.White, fontSize = 16.sp)
            Button(
                onClick = { qIdx = 0; score = 0; finished = false },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
            ) {
                Text("Play Again", color = Color.White)
            }
        } else {
            val (q, opts, correct) = questions[qIdx]
            Text("Question ${qIdx + 1}/${questions.size}", color = Color(0xFFF9A8D4), fontSize = 12.sp)
            Text(q, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            opts.forEachIndexed { idx, opt ->
                Button(
                    onClick = {
                        if (idx == correct) score++
                        if (qIdx + 1 < questions.size) qIdx++ else finished = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF231B35))
                ) {
                    Text(opt, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun NativeCatchHeartsGame() {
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
            Text("Score: $score 💖", color = Color(0xFFF9A8D4), fontWeight = FontWeight.Bold)
            Text("Time: ${timeLeft}s", color = Color(0xFFFDE68A), fontWeight = FontWeight.Bold)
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
                            .background(if (hasHeart) Color(0xFFEC4899) else Color(0xFF211B31))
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
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
        ) {
            Text(if (running) "Playing..." else "Start Catching Hearts", color = Color.White)
        }
    }
}

@Composable
private fun NativeMemoryMatchGame() {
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
        Text("Matched ${matched.size / 2} / ${emojis.size}", color = Color(0xFFF9A8D4), fontWeight = FontWeight.Bold)
        for (row in 0 until 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (col in 0 until 4) {
                    val idx = row * 4 + col
                    val isOpen = idx in flipped || idx in matched
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isOpen) Color(0xFF2E1E44) else Color(0xFF211B31))
                            .clickable(enabled = !isOpen && flipped.size < 2) {
                                flipped = flipped + idx
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isOpen) deck[idx] else "?", fontSize = 22.sp, color = Color.White)
                    }
                }
            }
        }
        Button(
            onClick = { deck = (emojis + emojis).shuffled(); flipped = emptySet(); matched = emptySet() },
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
        ) {
            Text("Shuffle Deck", color = Color.White)
        }
    }
}

@Composable
private fun NativeSpinWheelGame(compliments: List<String>) {
    var result by remember { mutableStateOf("Tap Spin to get a sweet compliment ✨") }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(result, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Button(
            onClick = { result = compliments.randomOrNull() ?: "You are truly special 💖" },
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
        ) {
            Text("Spin Compliment Wheel 🎡", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NativeScratchCardGame(name: String) {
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
                .background(if (scratched) Color(0xFF2B1738) else Color(0xFF94A3B8))
                .clickable { scratched = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (scratched) "🎁 Unlimited hugs & smiles reserved just for you, $name! 💖" else "Tap to Scratch & Reveal ✨",
                color = if (scratched) Color(0xFFFDE68A) else Color(0xFF0F172A),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
        }
        if (scratched) {
            OutlinedButton(onClick = { scratched = false }, shape = RoundedCornerShape(999.dp)) {
                Text("Reset Card", color = Color(0xFFF9A8D4))
            }
        }
    }
}

@Composable
private fun NativeLoveMeterGame(name: String) {
    var percent by remember { mutableIntStateOf(100) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Bond Meter for $name: $percent% 💖", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(
            progress = { percent / 100f },
            color = Color(0xFFEC4899),
            trackColor = Color(0x33FFFFFF),
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
        )
        Button(
            onClick = { percent = Random.nextInt(96, 101) },
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
        ) {
            Text("Measure Again ✨", color = Color.White)
        }
    }
}

@Composable
private fun NativeTruthOrDareGame() {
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
        Text(prompt, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { prompt = "Truth: ${truths.random()}" },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
            ) {
                Text("Truth", color = Color.White)
            }
            OutlinedButton(
                onClick = { prompt = "Dare: ${dares.random()}" },
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, Color(0x66F472B6))
            ) {
                Text("Dare", color = Color(0xFFF9A8D4))
            }
        }
    }
}
