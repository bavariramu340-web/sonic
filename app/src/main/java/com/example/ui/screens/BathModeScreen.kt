package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AudioSystemState
import com.example.model.PlaybackUiState
import com.example.model.PlaylistItem
import com.example.model.VoiceRecognitionStatus
import com.example.model.VoiceState
import com.example.ui.components.AnimatedSpeakerStage
import com.example.ui.components.SoundWaveVisualizer
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StatusSuccess
import com.example.util.TimeFormatters

@Composable
fun BathModeScreen(
    playback: PlaybackUiState,
    activePlaylist: PlaylistItem?,
    audioState: AudioSystemState,
    voiceState: VoiceState,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onMicClick: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onExitBathMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onExitBathMode()
    }

    val sonicColors = LocalSonicColors.current
    val queueSongs = playback.activeQueueSongs.ifEmpty { activePlaylist?.songs.orEmpty() }
    val totalTracks = queueSongs.size
    val currentPos = (playback.currentSongIndex + 1).coerceAtLeast(0)
    val nextSong = if (totalTracks > 1 && playback.currentSongIndex >= 0) {
        queueSongs[(playback.currentSongIndex + 1) % totalTracks]
    } else {
        null
    }
    val isListening = voiceState.status == VoiceRecognitionStatus.LISTENING

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        sonicColors.neonPrimary.copy(alpha = 0.14f),
                        ObsidianVoid,
                        Color.Black
                    )
                )
            )
            .systemBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bath Mode Header + Exit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = sonicColors.neonPrimary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Bathtub,
                            contentDescription = null,
                            tint = sonicColors.neonPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "BATH MODE",
                            style = MaterialTheme.typography.labelLarge,
                            color = sonicColors.neonPrimary
                        )
                        Icon(
                            Icons.Default.WbSunny,
                            contentDescription = "Screen awake enabled",
                            tint = StatusSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onExitBathMode,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("bath_exit_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text("Exit", color = Color.White)
                }
            }

            // Large Distance-Readable Song Info + Speaker Stage + Remaining Time
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
            ) {
                AnimatedSpeakerStage(
                    isPlaying = playback.isPlaying,
                    isListening = isListening,
                    isMuted = audioState.isMuted,
                    volumePercent = audioState.volumePercent,
                    size = 78.dp
                )

                Text(
                    text = if (totalTracks > 0 && currentPos > 0) {
                        "${playback.activePlaylistName.uppercase()} • TRACK $currentPos OF $totalTracks"
                    } else {
                        playback.activePlaylistName.uppercase()
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = sonicColors.neonSecondary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = playback.currentSong?.title ?: "No Track Selected",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = playback.currentSong?.artist ?: "Say any song name or \"Start bath playlist\"",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = TimeFormatters.formatSeconds(playback.remainingSeconds),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 50.sp,
                        fontFamily = MaterialTheme.typography.labelMedium.fontFamily
                    ),
                    color = sonicColors.neonPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "AUTO-PLAY • LINE-BY-LINE QUEUE • PLAYLIST LOCKED",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusSuccess.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
                if (nextSong != null) {
                    Text(
                        text = "Up Next: ${nextSong.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                SoundWaveVisualizer(
                    isPlaying = playback.isPlaying,
                    isListening = isListening,
                    micRmsDb = voiceState.rmsDb,
                    height = 64.dp
                )
            }

            // Extra-Large Bath Mode Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Extra-Large Play/Pause & Next
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onTogglePlayPause,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = sonicColors.neonPrimary,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(84.dp)
                            .testTag("bath_play_pause_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (playback.isPlaying) "Pause" else "Play",
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (playback.isPlaying) "PAUSE" else "PLAY",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = sonicColors.neonSecondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                            .testTag("bath_next_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next song",
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "NEXT",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Secondary Row: Previous + Giant Hands-Free Voice Mic
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .testTag("bath_prev_button")
                    ) {
                        Icon(
                            Icons.Default.SkipPrevious,
                            contentDescription = "Previous song",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("PREV", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.4f)
                            .height(60.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (isListening) {
                                        listOf(sonicColors.neonPrimary, sonicColors.neonSecondary)
                                    } else {
                                        listOf(sonicColors.cardGlass, sonicColors.cardGlass)
                                    }
                                )
                            )
                            .border(
                                1.5.dp,
                                if (isListening) Color.White else sonicColors.neonPrimary,
                                RoundedCornerShape(22.dp)
                            )
                            .testTag("bath_voice_button")
                            .clickable {
                                if (!voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable) {
                                    onRequestMicPermission()
                                } else {
                                    onMicClick()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (!voiceState.hasMicPermission || !voiceState.isSpeechServiceAvailable) {
                                    Icons.Default.MicOff
                                } else {
                                    Icons.Default.Mic
                                },
                                contentDescription = "Voice Command",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = if (isListening) "LISTENING…" else "VOICE CMD",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Voice feedback strip
                val feedbackLine = voiceState.errorMessage
                    ?: voiceState.lastExecutionResult.ifBlank { "Screen kept awake • Tap VOICE CMD or speak commands" }
                Text(
                    text = feedbackLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (voiceState.errorMessage != null) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
