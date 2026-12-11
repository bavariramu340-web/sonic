package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.SettingsInputHdmi
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.util.YouTubeUtils
import com.example.ai.AiMoodMixSuggestion
import com.example.model.AudioOutputDevice
import com.example.model.AudioSystemState
import com.example.model.SongItem
import com.example.model.VoiceRecognitionStatus
import com.example.model.VoiceState
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@Composable
fun SonicGlassCard(
    modifier: Modifier = Modifier,
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val sonicColors = LocalSonicColors.current
    val shape = RoundedCornerShape(22.dp)
    val borderBrush = when {
        highlightBorder -> Brush.linearGradient(
            listOf(sonicColors.neonPrimary.copy(alpha = 0.8f), sonicColors.neonSecondary.copy(alpha = 0.8f))
        )
        sonicColors.isBeatSyncActive -> Brush.linearGradient(
            listOf(sonicColors.cardBorder, sonicColors.neonSecondary.copy(alpha = 0.42f))
        )
        else -> Brush.linearGradient(
            listOf(sonicColors.cardBorder, sonicColors.cardBorder.copy(alpha = 0.45f))
        )
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = sonicColors.cardGlass.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, borderBrush),
        tonalElevation = 4.dp
    ) {
        content()
    }
}

fun artworkResForKey(artKey: String): Int {
    return when (artKey.lowercase()) {
        "bath" -> R.drawable.img_album_bath
        "theatre" -> R.drawable.img_album_theatre
        "relax" -> R.drawable.img_album_relax
        else -> R.drawable.img_theatre_backdrop
    }
}

@Composable
fun YouTubeThumbnailImage(
    videoId: String?,
    preferredUrl: String?,
    fallbackRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val sonicColors = LocalSonicColors.current
    val context = LocalContext.current
    val candidates = remember(videoId, preferredUrl) {
        YouTubeUtils.thumbnailCandidateUrls(videoId, preferredUrl)
    }
    var attemptIndex by remember(candidates) { mutableIntStateOf(0) }
    var isLoading by remember(candidates, attemptIndex) { mutableStateOf(candidates.isNotEmpty()) }

    Box(
        modifier = modifier.background(sonicColors.deepSurface),
        contentAlignment = Alignment.Center
    ) {
        if (candidates.isNotEmpty() && attemptIndex < candidates.size) {
            val currentUrl = candidates[attemptIndex]
            val imageRequest = remember(currentUrl, context) {
                ImageRequest.Builder(context)
                    .data(currentUrl)
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = contentDescription,
                contentScale = contentScale,
                error = painterResource(fallbackRes),
                onLoading = { isLoading = true },
                onSuccess = { isLoading = false },
                onError = {
                    if (attemptIndex < candidates.lastIndex) {
                        attemptIndex++
                    } else {
                        isLoading = false
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    sonicColors.deepSurface,
                                    sonicColors.neonPrimary.copy(alpha = 0.22f),
                                    sonicColors.neonSecondary.copy(alpha = 0.16f)
                                )
                            )
                        )
                )
            }
        } else {
            Image(
                painter = painterResource(fallbackRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun SongArtworkBox(
    song: SongItem?,
    playlistArtKey: String,
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp
) {
    val sonicColors = LocalSonicColors.current
    val fallbackRes = artworkResForKey(playlistArtKey)
    val shape = RoundedCornerShape(cornerRadius)
    val videoId = song?.effectiveVideoId
    val thumbUrl = song?.thumbnailUrl

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(1.dp, sonicColors.neonPrimary.copy(alpha = 0.35f), shape)
            .background(sonicColors.deepSurface),
        contentAlignment = Alignment.Center
    ) {
        if (videoId != null || !thumbUrl.isNullOrBlank()) {
            YouTubeThumbnailImage(
                videoId = videoId,
                preferredUrl = thumbUrl,
                fallbackRes = fallbackRes,
                contentDescription = "${song.title} thumbnail",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(fallbackRes),
                contentDescription = song?.title ?: "Playlist artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun YouTubeAdStatusBanner(
    isAdPlaying: Boolean,
    adStatusMessage: String?,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val bgColor = if (isAdPlaying) StatusWarning.copy(alpha = 0.16f) else sonicColors.deepSurface.copy(alpha = 0.72f)
    val borderColor = if (isAdPlaying) StatusWarning.copy(alpha = 0.65f) else sonicColors.cardBorder

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("youtube_ad_status_banner"),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "YouTube Ad Status",
                tint = if (isAdPlaying) StatusWarning else sonicColors.neonPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = adStatusMessage
                    ?: "Official YouTube player controls active. If YouTube shows a \"Skip\" button on an ad, tap it directly inside the player.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isAdPlaying) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AudioDeviceStatusPill(
    audioState: AudioSystemState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val primary = audioState.primaryDevice
    val icon = when {
        primary?.isBluetooth == true -> Icons.Default.Bluetooth
        primary?.isHdmiOrCast == true -> Icons.Default.SettingsInputHdmi
        primary?.isExternalHomeTheatre == true -> Icons.Default.Headphones
        else -> Icons.Default.Speaker
    }
    val accent = if (audioState.isExternalConnected) StatusSuccess else sonicColors.neonPrimary

    Surface(
        modifier = modifier
            .testTag("audio_device_pill")
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = sonicColors.cardGlass,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Connected audio output",
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = primary?.name ?: "Phone Speaker",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (audioState.isExternalConnected) {
                        "${primary?.typeLabel ?: "External"} • Connected"
                    } else {
                        "Built-in • Tap to connect Theatre"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (audioState.isExternalConnected) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun VoiceControlHubCard(
    voiceState: VoiceState,
    onMicClick: () -> Unit,
    onRequestPermission: () -> Unit,
    onSubmitTextCommand: (String) -> Unit,
    onOpenAssistantCenter: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val isListening = voiceState.status == VoiceRecognitionStatus.LISTENING
    var manualCommandText by remember { mutableStateOf("") }

    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.15f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_scale"
    )
    val ringAlpha by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = if (isListening) 0.7f else 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_ring_alpha"
    )

    SonicGlassCard(
        modifier = modifier.fillMaxWidth(),
        highlightBorder = isListening
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Voice Command Status",
                            tint = if (isListening) sonicColors.neonPrimary else sonicColors.neonSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "SONIC ASSISTANT",
                            style = MaterialTheme.typography.labelLarge,
                            color = sonicColors.neonPrimary
                        )
                        if (onOpenAssistantCenter != null) {
                            TextButton(
                                onClick = onOpenAssistantCenter,
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("History & Custom", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = when (voiceState.status) {
                            VoiceRecognitionStatus.LISTENING ->
                                voiceState.partialTranscript.ifBlank { "Listening… speak a command" }
                            VoiceRecognitionStatus.PROCESSING -> "Processing command…"
                            VoiceRecognitionStatus.UNAVAILABLE -> "Speech recognition unavailable on this device"
                            VoiceRecognitionStatus.PERMISSION_REQUIRED -> "Microphone permission required"
                            VoiceRecognitionStatus.ERROR -> "Ready — tap mic to retry"
                            VoiceRecognitionStatus.IDLE -> "Say any song name (e.g. \"Kesariya\", \"Telugu hits\") to search YouTube & play line by line"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(Modifier.width(12.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp)
                ) {
                    if (isListening) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .border(2.dp, sonicColors.neonPrimary.copy(alpha = ringAlpha), CircleShape)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .scale(if (isListening) 1.04f else 1f)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (isListening) {
                                        listOf(sonicColors.neonPrimary, sonicColors.neonSecondary)
                                    } else {
                                        listOf(sonicColors.neonSecondary.copy(alpha = 0.85f), sonicColors.glowHighlight)
                                    }
                                )
                            )
                            .border(2.dp, Color.White.copy(alpha = if (isListening) 0.85f else 0.25f), CircleShape)
                            .testTag("voice_mic_button")
                            .clickable {
                                when {
                                    !voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable -> onRequestPermission()
                                    else -> onMicClick()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (!voiceState.isSpeechServiceAvailable || !voiceState.hasMicPermission) {
                                Icons.Default.MicOff
                            } else {
                                Icons.Default.Mic
                            },
                            contentDescription = if (isListening) "Stop listening" else "Start voice command",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            if (isListening) {
                SoundWaveVisualizer(
                    isPlaying = false,
                    isListening = true,
                    micRmsDb = voiceState.rmsDb,
                    height = 38.dp,
                    barCount = 28
                )
            }

            if (voiceState.status == VoiceRecognitionStatus.PERMISSION_REQUIRED && voiceState.isSpeechServiceAvailable) {
                OutlinedButton(
                    onClick = onRequestPermission,
                    modifier = Modifier.testTag("grant_mic_permission_button"),
                    border = BorderStroke(1.dp, sonicColors.neonPrimary)
                ) {
                    Text("Grant Microphone Permission", color = sonicColors.neonPrimary)
                }
            }

            AnimatedVisibility(visible = voiceState.lastDetectedCommand.isNotBlank() || voiceState.lastExecutionResult.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(sonicColors.deepSurface.copy(alpha = 0.85f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (voiceState.lastDetectedCommand.isNotBlank()) {
                        Text(
                            text = "Recognized: \"${voiceState.lastDetectedCommand}\"",
                            style = MaterialTheme.typography.labelMedium,
                            color = sonicColors.neonPrimary
                        )
                    }
                    if (voiceState.lastExecutionResult.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (voiceState.errorMessage != null) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                                contentDescription = "Assistant response",
                                tint = if (voiceState.errorMessage != null) StatusWarning else StatusSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = voiceState.lastExecutionResult,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (voiceState.errorMessage != null && voiceState.errorMessage != voiceState.lastExecutionResult) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(StatusError.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Microphone error",
                        tint = StatusError,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = voiceState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StatusError
                    )
                }
            }

            // Fallback / quick typed command console
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = manualCommandText,
                    onValueChange = { manualCommandText = it },
                    placeholder = { Text("Say or type song name (e.g. Kesariya)", maxLines = 1) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (manualCommandText.isNotBlank()) {
                                onSubmitTextCommand(manualCommandText.trim())
                                manualCommandText = ""
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = sonicColors.neonPrimary,
                        unfocusedBorderColor = sonicColors.cardBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("voice_fallback_input")
                )
                IconButton(
                    onClick = {
                        if (manualCommandText.isNotBlank()) {
                            onSubmitTextCommand(manualCommandText.trim())
                            manualCommandText = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(sonicColors.neonPrimary.copy(alpha = 0.18f))
                        .testTag("voice_fallback_send")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Run typed voice command",
                        tint = sonicColors.neonPrimary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTheatreAudioModalSheet(
    audioState: AudioSystemState,
    onDismiss: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenAudioPanel: () -> Unit,
    onRefreshDevices: () -> Unit
) {
    val sonicColors = LocalSonicColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sonicColors.deepSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Home Theatre Audio",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (audioState.isExternalConnected) {
                            "External audio output active"
                        } else {
                            "Using phone speaker — connect Bluetooth or Cast"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (audioState.isExternalConnected) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onRefreshDevices,
                    modifier = Modifier.testTag("refresh_audio_devices_button")
                ) {
                    Text("Refresh")
                }
            }

            SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedSpeakerStage(
                            isPlaying = !audioState.isMuted && audioState.volumePercent > 0,
                            isListening = false,
                            isMuted = audioState.isMuted,
                            volumePercent = audioState.volumePercent,
                            size = 54.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Theatre Media Speaker",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = audioState.primaryDevice?.name ?: "Phone Speaker",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (audioState.isMuted) "MUTED" else "${audioState.volumePercent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (audioState.isMuted) StatusWarning else sonicColors.neonPrimary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(onClick = onToggleMute, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = if (audioState.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Toggle mute",
                                tint = sonicColors.neonPrimary
                            )
                        }
                        OutlinedButton(
                            onClick = { onVolumeChange((audioState.volumePercent - 10).coerceIn(0, 100)) },
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("sheet_speaker_vol_down")
                        ) {
                            Text("-10%")
                        }
                        Slider(
                            value = audioState.volumePercent.toFloat(),
                            onValueChange = { onVolumeChange(it.toInt()) },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = sonicColors.neonPrimary,
                                activeTrackColor = sonicColors.neonPrimary,
                                inactiveTrackColor = sonicColors.cardBorder
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { onVolumeChange((audioState.volumePercent + 10).coerceIn(0, 100)) },
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("sheet_speaker_vol_up")
                        ) {
                            Text("+10%")
                        }
                    }
                }
            }

            Text(
                text = "Detected Audio Outputs (${audioState.devices.size})",
                style = MaterialTheme.typography.titleMedium
            )
            if (audioState.devices.isEmpty()) {
                Text(
                    text = "No active audio output devices reported by Android AudioManager.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    audioState.devices.forEach { device ->
                        DeviceRowCard(device = device)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenBluetooth,
                    colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sheet_bluetooth_button")
                ) {
                    Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Bluetooth")
                }
                Button(
                    onClick = onOpenCast,
                    colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonSecondary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sheet_cast_button")
                ) {
                    Icon(Icons.Default.Cast, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cast / TV")
                }
            }
            OutlinedButton(
                onClick = onOpenAudioPanel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sheet_audio_panel_button")
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open Android Audio Output Switcher")
            }

            SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "How to Connect Your Home Theatre",
                        style = MaterialTheme.typography.titleMedium,
                        color = sonicColors.neonPrimary
                    )
                    Text(
                        text = "1. Bluetooth Soundbar/AVR: Tap Bluetooth above, pair your receiver, and AURASONIC automatically detects it.\n" +
                            "2. Chromecast / Smart TV: Tap Cast / TV to mirror or cast audio to your living room display.\n" +
                            "3. AUX / HDMI / USB DAC: Plug in your cable; external output appears immediately in Detected Audio Outputs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceRowCard(device: AudioOutputDevice) {
    val sonicColors = LocalSonicColors.current
    val accent = if (device.isExternalHomeTheatre) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(sonicColors.cardGlass)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = when {
                    device.isBluetooth -> Icons.Default.Bluetooth
                    device.isHdmiOrCast -> Icons.Default.SettingsInputHdmi
                    device.isExternalHomeTheatre -> Icons.Default.Headphones
                    else -> Icons.Default.Speaker
                },
                contentDescription = device.typeLabel,
                tint = accent
            )
            Column {
                Text(device.name, style = MaterialTheme.typography.titleMedium)
                Text(device.typeLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(
            text = if (device.isExternalHomeTheatre) "ACTIVE" else "LOCAL",
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
    }
}

@Composable
fun AiStatusNoticeBanner(
    notice: String,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_status_notice_banner"),
        shape = RoundedCornerShape(12.dp),
        color = sonicColors.deepSurface.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, sonicColors.neonSecondary.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "AI mode notice",
                tint = sonicColors.neonSecondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = notice,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AiDjSuggestionCard(
    suggestion: AiMoodMixSuggestion,
    onPlaySuggestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    SonicGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_suggestion_${suggestion.id}"),
        onClick = onPlaySuggestion
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = suggestion.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = sonicColors.neonPrimary
                )
                Text(
                    text = suggestion.moodDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${suggestion.speakerPresetTip} • Queue: \"${suggestion.searchQuery}\"",
                    style = MaterialTheme.typography.labelSmall,
                    color = sonicColors.neonSecondary
                )
            }
            Button(
                onClick = onPlaySuggestion,
                colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("play_ai_mix_${suggestion.id}")
            ) {
                Text("Play Queue")
            }
        }
    }
}
