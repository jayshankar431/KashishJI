package com.kashish.world

import android.content.Context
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class NativeThemeOption(
    val id: String,
    val name: String,
    val subtitle: String,
    val accent: Color
)

private val NATIVE_THEMES = listOf(
    NativeThemeOption("velvet", "Velvet Rose", "Deep night & rose pink", Color(0xFFEC4899)),
    NativeThemeOption("gold", "Golden Candlelight", "Warm amber & espresso", Color(0xFFF59E0B)),
    NativeThemeOption("starlight", "Midnight Starlight", "Violet & cosmic indigo", Color(0xFF8B5CF6)),
    NativeThemeOption("sakura", "Soft Sakura", "Romantic blush accents", Color(0xFFF43F5E))
)

@Composable
fun NativeThemeScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("kashish_native_theme", Context.MODE_PRIVATE) }
    var selected by remember { mutableStateOf(prefs.getString("theme_id", "velvet") ?: "velvet") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0810)),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color(0xFF60A5FA))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Theme & Appearance",
                    color = Color(0xFFFFF1F2),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(NATIVE_THEMES, key = { it.id }) { theme ->
            val isSelected = selected == theme.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        selected = theme.id
                        prefs.edit().putString("theme_id", theme.id).apply()
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Color(0xFF1E172E) else Color(0xFF151220)
                ),
                border = BorderStroke(1.dp, if (isSelected) theme.accent else Color(0x26FFFFFF))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(theme.accent)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(theme.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(theme.subtitle, color = Color(0xFF94A3B8), fontSize = 12.sp)
                    }
                    if (isSelected) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = theme.accent)
                    }
                }
            }
        }
    }
}
