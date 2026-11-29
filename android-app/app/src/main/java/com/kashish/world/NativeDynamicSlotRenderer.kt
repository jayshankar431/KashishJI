package com.kashish.world

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun NativeDynamicSlotList(
    items: List<NativeDynamicSlotItem>,
    onNavigateTab: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    if (items.isEmpty()) return
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF171322)),
                border = BorderStroke(1.dp, Color(0x33F472B6))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (item.title.isNotBlank()) {
                        Text(
                            text = item.title,
                            color = Color(0xFFFFF1F2),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (item.subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.subtitle,
                            color = Color(0xFFF9A8D4),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (item.content.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = item.content,
                            color = Color(0xFFE2D9F3),
                            fontSize = 14.sp,
                            fontStyle = if (item.type == "quote") FontStyle.Italic else FontStyle.Normal,
                            lineHeight = 20.sp
                        )
                    }
                    if (item.imageUrl.startsWith("http")) {
                        Spacer(modifier = Modifier.height(10.dp))
                        AsyncImage(
                            model = item.imageUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                    if (item.actionType.isNotBlank() && item.actionTarget.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    handleDynamicSlotAction(
                                        context = context,
                                        actionType = item.actionType,
                                        actionTarget = item.actionTarget,
                                        onNavigateTab = onNavigateTab,
                                        onPlayMusicQuery = onPlayMusicQuery
                                    )
                                },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
                            ) {
                                Text(
                                    text = item.buttonLabel.ifBlank { "Open" },
                                    color = Color.White,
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

private fun handleDynamicSlotAction(
    context: Context,
    actionType: String,
    actionTarget: String,
    onNavigateTab: (String) -> Unit,
    onPlayMusicQuery: (String) -> Unit
) {
    when (actionType.lowercase()) {
        "navigate", "tab" -> onNavigateTab(actionTarget)
        "call" -> CallAndOverlayHelper.placeDirectCall(context, actionTarget)
        "music" -> onPlayMusicQuery(actionTarget)
        "url", "link" -> {
            if (actionTarget.startsWith("https://") || actionTarget.startsWith("http://")) {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(actionTarget)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                } catch (_: Exception) {}
            }
        }
    }
}
