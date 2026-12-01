package com.kashish.world

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 100% Native Jetpack Compose "Send Pic 📸" Modal:
 * Captures via Android Camera or picks from Gallery, previews with Coil,
 * and uploads straight to Cloudinary / Firestore `inbox` + `media` (zero WebView).
 */
@Composable
fun NativeSendPicSheet(
    onDismiss: () -> Unit,
    onNavigateTab: (String) -> Unit = {},
    onPlayMusicQuery: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val t = LocalKashishTheme.current
    val site by NativeSiteRepository.siteConfig.collectAsState()
    val cutePicBottomSlots = site.dynamicSlots["cute_pic_bottom"].orEmpty()

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var caption by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    var uploadPercent by remember { mutableIntStateOf(0) }
    var statusError by remember { mutableStateOf("") }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            statusError = ""
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            selectedUri = pendingCameraUri
            statusError = ""
        }
    }

    fun launchCameraInternal() {
        val tempFile = createNativeCameraTempFile(context) ?: run {
            statusError = "Unable to prepare camera file"
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", tempFile)
        pendingCameraUri = uri
        cameraLauncher.launch(uri)
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraInternal()
        } else {
            statusError = "Camera permission is needed to take a photo 📸"
        }
    }

    Dialog(
        onDismissRequest = { if (!isUploading) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable(enabled = !isUploading, onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            KashishRubberDialogSurface(modifier = Modifier.fillMaxWidth()) {
            KashishSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                containerColor = t.cardSolid,
                borderColor = t.cardBorder
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Send a Cute Pic 📸",
                                color = t.text,
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Delivered straight to Inbox & Memories",
                                color = t.textSoft,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { if (!isUploading) onDismiss() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = t.text)
                        }
                    }

                    if (selectedUri != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(t.cardSubtle)
                                .border(1.dp, t.cardBorder, RoundedCornerShape(20.dp))
                        ) {
                            AsyncImage(
                                model = selectedUri,
                                contentDescription = "Selected Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (!isUploading) {
                                IconButton(
                                    onClick = { selectedUri = null },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xAA000000))
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Remove",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(t.cardSubtle)
                                    .border(1.dp, t.cardBorder, RoundedCornerShape(20.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val hasCam = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasCam) launchCameraInternal() else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = "Take Photo",
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Take Photo", color = t.text, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(t.cardSubtle)
                                    .border(1.dp, t.cardBorder, RoundedCornerShape(20.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        galleryLauncher.launch("image/*")
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = "Choose Gallery",
                                    tint = t.accent,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("From Gallery", color = t.text, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = caption,
                        onValueChange = { if (it.length <= 140) caption = it },
                        placeholder = {
                            Text("Add a sweet caption (optional)...", color = t.textSoft.copy(alpha = 0.7f), fontSize = 13.5.sp)
                        },
                        singleLine = true,
                        enabled = !isUploading,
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

                    if (isUploading) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                progress = { (uploadPercent / 100f).coerceIn(0f, 1f) },
                                color = Color(0xFF10B981),
                                trackColor = t.cardSubtle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            Text(
                                text = "Sending photo ($uploadPercent%)...",
                                color = t.textSoft,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (statusError.isNotEmpty()) {
                        Text(
                            text = statusError,
                            color = Color(0xFFFB7185),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = {
                            val uri = selectedUri ?: return@Button
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isUploading = true
                            uploadPercent = 5
                            statusError = ""
                            scope.launch {
                                val (ok, msg) = withContext(Dispatchers.IO) {
                                    NativeCloudActions.uploadCutePicSync(
                                        context = context,
                                        imageUri = uri,
                                        caption = caption
                                    ) { pct -> scope.launch(Dispatchers.Main.immediate) { uploadPercent = pct } }
                                }
                                isUploading = false
                                if (ok) {
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                } else {
                                    statusError = msg
                                }
                            }
                        },
                        enabled = selectedUri != null && !isUploading,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isUploading) "Sending..." else "Send Photo Now 💖",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (cutePicBottomSlots.isNotEmpty()) {
                        NativeDynamicSlotList(
                            items = cutePicBottomSlots,
                            onNavigateTab = { target ->
                                onDismiss()
                                onNavigateTab(target)
                            },
                            onPlayMusicQuery = { q ->
                                onDismiss()
                                onPlayMusicQuery(q)
                            }
                        )
                    }
                }
            }
            }
        }
    }
}

/**
 * 100% Native Jetpack Compose "Record Voice 🎙️" Modal:
 * Uses Android hardware `MediaRecorder` (AAC-LC `.m4a`) + instant local `MediaPlayer` preview
 * and syncs straight to Firestore `inbox` so Admin Panel plays it immediately.
 */
@Composable
fun NativeRecordVoiceSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val t = LocalKashishTheme.current

    var isRecording by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var recordedFile by remember { mutableStateOf<File?>(null) }
    var isPlayingPreview by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    var uploadPercent by remember { mutableIntStateOf(0) }
    var statusError by remember { mutableStateOf("") }

    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    fun releaseRecorder() {
        try {
            recorder?.stop()
        } catch (_: Exception) {}
        try {
            recorder?.release()
        } catch (_: Exception) {}
        recorder = null
        isRecording = false
        isPaused = false
    }

    fun togglePauseRecording() {
        val mr = recorder ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        try {
            if (isPaused) {
                mr.resume()
                isPaused = false
            } else {
                mr.pause()
                isPaused = true
            }
        } catch (e: Exception) {
            statusError = "Unable to pause/resume: ${e.message ?: "error"}"
        }
    }

    fun releasePreviewPlayer() {
        try {
            previewPlayer?.stop()
        } catch (_: Exception) {}
        try {
            previewPlayer?.release()
        } catch (_: Exception) {}
        previewPlayer = null
        isPlayingPreview = false
    }

    DisposableEffect(Unit) {
        onDispose {
            releaseRecorder()
            releasePreviewPlayer()
        }
    }

    LaunchedEffect(isRecording, isPaused) {
        if (isRecording && !isPaused) {
            while (isRecording && !isPaused && elapsedSec < 180) {
                delay(1_000L)
                if (isRecording && !isPaused) {
                    elapsedSec++
                }
            }
            if (isRecording && elapsedSec >= 180) {
                releaseRecorder()
            }
        }
    }

    fun startRecordingInternal() {
        releasePreviewPlayer()
        statusError = ""
        try {
            val outFile = File(context.cacheDir, "kashish_voice_${System.currentTimeMillis()}.m4a")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(64_000)
            mr.setAudioSamplingRate(44_100)
            mr.setOutputFile(outFile.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            recordedFile = outFile
            elapsedSec = 0
            isPaused = false
            isRecording = true
        } catch (e: Exception) {
            releaseRecorder()
            statusError = "Could not start microphone: ${e.message ?: "error"}"
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecordingInternal() else statusError = "Microphone permission is required 🎙️"
    }

    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulse_scale"
    )

    Dialog(
        onDismissRequest = { if (!isUploading && !isRecording) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable(enabled = !isUploading && !isRecording, onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            KashishRubberDialogSurface(modifier = Modifier.fillMaxWidth()) {
            KashishSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                containerColor = t.cardSolid,
                borderColor = t.cardBorder
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Record Voice Note 🎙️",
                                color = t.text,
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Crystal-clear native audio sent straight to Inbox",
                                color = t.textSoft,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = {
                                if (!isUploading) {
                                    releaseRecorder()
                                    releasePreviewPlayer()
                                    onDismiss()
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = t.text)
                        }
                    }

                    // Big Circular Record / Stop + Pause / Resume Controls
                    val formattedTime = "${(elapsedSec / 60).toString().padStart(2, '0')}:${(elapsedSec % 60).toString().padStart(2, '0')}"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        if (isRecording) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(t.cardSubtle)
                                    .border(1.dp, t.cardBorder, CircleShape)
                                    .clickable(enabled = !isUploading) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        togglePauseRecording()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = if (isPaused) "Resume Recording" else "Pause Recording",
                                    tint = t.accent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .scale(if (isRecording && !isPaused) pulseScale else 1f)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        if (isRecording) listOf(Color(0xFFEF4444), Color(0xFFDC2626))
                                        else listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                                    )
                                )
                                .clickable(enabled = !isUploading) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (isRecording) {
                                        releaseRecorder()
                                    } else {
                                        val hasMic = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasMic) startRecordingInternal() else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isRecording) "Stop Recording" else "Start Recording",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    Text(
                        text = when {
                            isRecording && isPaused -> "Paused • $formattedTime (Tap Resume or Stop)"
                            isRecording -> "Recording • $formattedTime (Tap Pause or Stop)"
                            recordedFile != null -> "Recorded $formattedTime • Ready to preview or send ✨"
                            else -> "Tap microphone to start recording"
                        },
                        color = if (isRecording && !isPaused) Color(0xFFFB7185) else t.textSoft,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    // Local Audio Preview Bar when recording finished
                    if (!isRecording && recordedFile != null && recordedFile!!.exists()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(t.cardSubtle)
                                .border(1.dp, t.cardBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isPlayingPreview) {
                                            releasePreviewPlayer()
                                        } else {
                                            try {
                                                val mp = MediaPlayer().apply {
                                                    setDataSource(recordedFile!!.absolutePath)
                                                    setOnCompletionListener { releasePreviewPlayer() }
                                                    prepare()
                                                    start()
                                                }
                                                previewPlayer = mp
                                                isPlayingPreview = true
                                            } catch (_: Exception) {
                                                releasePreviewPlayer()
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(t.accent)
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingPreview) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Preview",
                                        tint = t.accentText
                                    )
                                }
                                Text(
                                    text = if (isPlayingPreview) "Playing preview..." else "Preview recording ($formattedTime)",
                                    color = t.text,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    releasePreviewPlayer()
                                    recordedFile?.delete()
                                    recordedFile = null
                                    elapsedSec = 0
                                },
                                enabled = !isUploading,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, t.cardBorder)
                            ) {
                                Text("Redo", color = t.textSoft, fontSize = 12.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = caption,
                        onValueChange = { if (it.length <= 120) caption = it },
                        placeholder = {
                            Text("Label your voice note (optional)...", color = t.textSoft.copy(alpha = 0.7f), fontSize = 13.5.sp)
                        },
                        singleLine = true,
                        enabled = !isUploading && !isRecording,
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

                    if (isUploading) {
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                progress = { (uploadPercent / 100f).coerceIn(0f, 1f) },
                                color = Color(0xFFF59E0B),
                                trackColor = t.cardSubtle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            Text(
                                text = "Sending voice note ($uploadPercent%)...",
                                color = t.textSoft,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (statusError.isNotEmpty()) {
                        Text(
                            text = statusError,
                            color = Color(0xFFFB7185),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    Button(
                        onClick = {
                            val file = recordedFile ?: return@Button
                            releasePreviewPlayer()
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isUploading = true
                            uploadPercent = 5
                            statusError = ""
                            scope.launch {
                                val (ok, msg) = withContext(Dispatchers.IO) {
                                    NativeCloudActions.uploadVoiceNoteSync(
                                        context = context,
                                        audioFile = file,
                                        caption = caption
                                    ) { pct -> scope.launch(Dispatchers.Main.immediate) { uploadPercent = pct } }
                                }
                                isUploading = false
                                if (ok) {
                                    try { file.delete() } catch (_: Exception) {}
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                } else {
                                    statusError = msg
                                }
                            }
                        },
                        enabled = !isRecording && recordedFile != null && !isUploading,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF59E0B),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isUploading) "Sending..." else "Send Voice Note 💖",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            }
        }
    }
}

private fun createNativeCameraTempFile(context: Context): File? {
    return try {
        val dir = File(context.cacheDir, "native_camera_pics").apply { mkdirs() }
        File.createTempFile("KASHISH_PIC_", ".jpg", dir)
    } catch (_: Exception) {
        null
    }
}
