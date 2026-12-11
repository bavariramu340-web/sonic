package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AudioSystemState
import com.example.model.DjMixerState
import com.example.model.PlaybackUiState
import com.example.model.PlaylistItem
import com.example.model.SongItem
import com.example.model.VoiceRecognitionStatus
import com.example.model.VoiceState
import com.example.model.WeeklyListeningStats
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.util.TimeFormatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyInsightsModalSheet(
    stats: WeeklyListeningStats,
    nightRelaxEnabled: Boolean,
    onToggleNightRelax: () -> Unit,
    onOpenDjEqualizer: () -> Unit,
    onDismiss: () -> Unit
) {
    val sonicColors = LocalSonicColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sonicColors.deepSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.aurasonic_logo),
                    contentDescription = "AURASONIC",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column {
                    Text("Weekly Listening Insights", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("AURASONIC • Smart Music Telemetry", style = MaterialTheme.typography.labelMedium, color = sonicColors.neonGold)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InsightStatTile("Listening", "${stats.totalMinutesPlayed} min", sonicColors.neonPrimary, Modifier.weight(1f))
                InsightStatTile("Tracks Queued", "${stats.songsPlayedCount}", sonicColors.neonSecondary, Modifier.weight(1f))
                InsightStatTile("Playlists", "${stats.playlistCount}", sonicColors.neonGold, Modifier.weight(1f))
            }

            SonicGlassCard(modifier = Modifier.fillMaxWidth(), highlightBorder = true) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = sonicColors.neonGold, modifier = Modifier.size(18.dp))
                        Text("Top Mixes: ${stats.topLanguage}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = stats.aiSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onToggleNightRelax,
                    border = BorderStroke(1.dp, sonicColors.neonSecondary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.NightsStay, contentDescription = null, tint = sonicColors.neonSecondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (nightRelaxEnabled) "Night Relax ON" else "Enable Night Relax", maxLines = 1)
                }
                Button(
                    onClick = {
                        onDismiss()
                        onOpenDjEqualizer()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Equalizer, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tune EQ")
                }
            }
        }
    }
}

@Composable
private fun InsightStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = sonicColors.cardGlass,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = accent, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyricsAndTrackGuideModalSheet(
    song: SongItem?,
    djState: DjMixerState,
    playback: PlaybackUiState,
    onSearchLyricsOnline: (SongItem) -> Unit,
    onRunAiAutoTune: () -> Unit,
    onDismiss: () -> Unit
) {
    val sonicColors = LocalSonicColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sonicColors.deepSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Lyrics, contentDescription = null, tint = sonicColors.neonSecondary, modifier = Modifier.size(26.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Lyrics & AI Track Companion", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(song?.title ?: "No Track Selected", style = MaterialTheme.typography.labelMedium, color = sonicColors.neonGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            SonicGlassCard(modifier = Modifier.fillMaxWidth(), highlightBorder = true) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = song?.let { "${it.artist} • ${playback.activePlaylistName}" } ?: "Select a song to view track details.",
                        style = MaterialTheme.typography.titleMedium,
                        color = sonicColors.neonSecondary
                    )
                    Text(
                        text = if (song != null) {
                            "Duration: ${TimeFormatters.formatSeconds(playback.totalSeconds.coerceAtLeast(song.durationSeconds))} • " +
                                "Speed: ${playback.playbackSpeed}x • Active EQ: ${djState.selectedPreset.label} (Voice ${djState.voiceLevel}%, Bass ${djState.bassLevel}%).\n\n" +
                                "Tip: Enable Voice Focus EQ for crystal-clear vocal lyrics on speakers or headphones, or tap Search Lyrics Online to read official synchronized lyrics in your browser."
                        } else {
                            "Pick any Telugu, Hindi, or English track from Home to inspect live song telemetry and vocal clarity."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onRunAiAutoTune,
                    border = BorderStroke(1.dp, sonicColors.neonPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = sonicColors.neonPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("AI Vocal Tune")
                }
                if (song != null) {
                    Button(
                        onClick = { onSearchLyricsOnline(song) },
                        colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonSecondary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Find Lyrics", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerModalSheet(
    remainingSeconds: Int,
    onSelectMinutes: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sonicColors = LocalSonicColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val options = listOf(0, 15, 30, 45, 60)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sonicColors.deepSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Timer, contentDescription = null, tint = sonicColors.neonSecondary, modifier = Modifier.size(26.dp))
                Column {
                    Text("Sleep Timer", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (remainingSeconds > 0) "Remaining: ${TimeFormatters.formatSeconds(remainingSeconds)}" else "Auto-pause playback after selected duration",
                        style = MaterialTheme.typography.labelMedium,
                        color = sonicColors.neonGold
                    )
                }
            }

            options.forEach { minutes ->
                SonicGlassCard(
                    onClick = {
                        onSelectMinutes(minutes)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    highlightBorder = minutes > 0 && remainingSeconds > 0
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (minutes == 0) "Turn Sleep Timer Off" else "$minutes Minutes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (minutes == 0) "OFF" else "SET",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (minutes == 0) StatusError else sonicColors.neonPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistPickerSheet(
    songTitle: String,
    playlists: List<PlaylistItem>,
    onSelectPlaylist: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sonicColors = LocalSonicColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sonicColors.deepSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, tint = sonicColors.neonPrimary)
                Column {
                    Text("Add to Playlist", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(songTitle, style = MaterialTheme.typography.labelMedium, color = sonicColors.neonGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            playlists.forEach { playlist ->
                SonicGlassCard(
                    onClick = {
                        onSelectPlaylist(playlist.id)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(playlist.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${playlist.songs.size} tracks • ${playlist.description}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text("+ Add", style = MaterialTheme.typography.labelLarge, color = sonicColors.neonSecondary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CarModeHudOverlay(
    playback: PlaybackUiState,
    audioState: AudioSystemState,
    voiceState: VoiceState,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit,
    onMicClick: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onExitCarMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onExitCarMode()
    }
    val sonicColors = LocalSonicColors.current
    val song = playback.currentSong
    val isListening = voiceState.status == VoiceRecognitionStatus.LISTENING

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Black, sonicColors.deepSurface, Color.Black)
                )
            )
            .systemBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = sonicColors.neonPrimary.copy(alpha = 0.2f),
                    border = BorderStroke(1.5.dp, sonicColors.neonPrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = sonicColors.neonGold, modifier = Modifier.size(18.dp))
                        Text("CAR MODE HUD", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = onExitCarMode,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("car_mode_exit_button")
                ) {
                    Text("Exit Car Mode", color = Color.White)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = song?.title ?: "No Track Selected",
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${song?.artist ?: "AURASONIC"} • Vol ${audioState.volumePercent}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = sonicColors.neonSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SoundWaveVisualizer(
                    isPlaying = playback.isPlaying,
                    isListening = isListening,
                    micRmsDb = voiceState.rmsDb,
                    height = 56.dp
                )
                Text(
                    text = "${TimeFormatters.formatSeconds(playback.elapsedSeconds)} / ${TimeFormatters.formatSeconds(playback.totalSeconds)}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = sonicColors.neonGold,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onPrevious,
                        colors = ButtonDefaults.buttonColors(containerColor = sonicColors.cardGlass),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(86.dp)
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(40.dp))
                    }
                    Button(
                        onClick = onTogglePlayPause,
                        colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(86.dp)
                            .testTag("car_mode_play_pause")
                    ) {
                        Icon(
                            imageVector = if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (playback.isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(containerColor = sonicColors.cardGlass),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(86.dp)
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(40.dp))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            if (!voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable) onRequestMicPermission()
                            else onMicClick()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isListening) StatusSuccess else sonicColors.neonSecondary
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1.5f)
                            .height(64.dp)
                    ) {
                        Icon(
                            imageVector = if (!voiceState.hasMicPermission || !voiceState.isSpeechServiceAvailable) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Voice Command",
                            tint = Color.Black
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (isListening) "Listening…" else "Voice Command", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onStop,
                        border = BorderStroke(1.5.dp, StatusError),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop", tint = StatusError)
                        Spacer(Modifier.width(4.dp))
                        Text("Stop", color = StatusError, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
