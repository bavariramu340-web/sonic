package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.model.DjMixerState
import com.example.model.PlaybackSourceType
import com.example.model.PlaybackUiState
import com.example.model.VoiceRecognitionStatus
import com.example.model.VoiceState
import com.example.ui.components.AnimatedSpeakerStage
import com.example.ui.components.SongArtworkBox
import com.example.ui.components.SoundWaveVisualizer
import com.example.ui.components.YouTubeAdStatusBanner
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.util.TimeFormatters

/**
 * YouTube-style Cinema Full-Screen Overlay with landscape full-bleed video mode,
 * screen rotation toggle, DJ Equalizer trigger, AI Auto-Tune, and Audio-Only Screen-Off switch.
 */
@Composable
fun CinemaFullScreenPlayerOverlay(
    playback: PlaybackUiState,
    audioState: AudioSystemState,
    voiceState: VoiceState,
    djState: DjMixerState,
    youtubeStageSlot: @Composable () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Int) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onMicClick: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onOpenDjEqualizer: () -> Unit,
    onRunAiAutoTune: () -> Unit,
    onEnableAudioOnly: () -> Unit,
    onRotateScreen: () -> Unit,
    onExitFullScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onExitFullScreen()
    }

    val sonicColors = LocalSonicColors.current
    val song = playback.currentSong
    val isListening = voiceState.status == VoiceRecognitionStatus.LISTENING
    var showLandscapeHud by remember { mutableStateOf(true) }
    val sharedYouTubeStage = remember(youtubeStageSlot) {
        movableContentOf { youtubeStageSlot() }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape && song?.sourceType == PlaybackSourceType.YOUTUBE) {
            // True Full-Bleed Landscape Cinema YouTube Video + Translucent HUD
            Box(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.fillMaxSize()) {
                    sharedYouTubeStage()
                }

                // Top translucent control overlay
                AnimatedVisibility(
                    visible = showLandscapeHud,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                                )
                            )
                            .systemBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                onClick = onExitFullScreen,
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("cinema_back_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back from Full Screen",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Back",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            IconButton(
                                onClick = onExitFullScreen,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("cinema_exit_fullscreen_button")
                            ) {
                                Icon(Icons.Default.FullscreenExit, contentDescription = "Exit Full Screen", tint = Color.White)
                            }
                            Column {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${song.artist} • ${playback.activePlaylistName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onRotateScreen,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("cinema_rotate_button")
                            ) {
                                Icon(Icons.Default.ScreenRotation, contentDescription = "Rotate Portrait", tint = sonicColors.neonPrimary)
                            }
                            OutlinedButton(
                                onClick = onEnableAudioOnly,
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("cinema_audio_only_button")
                            ) {
                                Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(16.dp), tint = sonicColors.neonPrimary)
                                Spacer(Modifier.width(4.dp))
                                Text("Audio Only", style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                            OutlinedButton(
                                onClick = onOpenDjEqualizer,
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                border = BorderStroke(1.dp, sonicColors.neonSecondary.copy(alpha = 0.85f)),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("cinema_dj_eq_button")
                            ) {
                                Icon(Icons.Default.Equalizer, contentDescription = null, modifier = Modifier.size(16.dp), tint = sonicColors.neonSecondary)
                                Spacer(Modifier.width(4.dp))
                                Text(if (djState.eqEnabled) djState.selectedPreset.label else "EQ Off", style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                            IconButton(
                                onClick = { showLandscapeHud = false },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.VisibilityOff, contentDescription = "Hide Controls", tint = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }
                }

                // Bottom translucent transport & seek HUD
                AnimatedVisibility(
                    visible = showLandscapeHud,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (playback.isAdPlaying && !playback.adStatusMessage.isNullOrBlank()) {
                            YouTubeAdStatusBanner(isAdPlaying = true, adStatusMessage = playback.adStatusMessage)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(TimeFormatters.formatSeconds(playback.elapsedSeconds), color = Color.White, style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = playback.elapsedSeconds.toFloat(),
                                onValueChange = { onSeek(it.toInt()) },
                                valueRange = 0f..playback.totalSeconds.coerceAtLeast(1).toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = sonicColors.neonPrimary,
                                    activeTrackColor = sonicColors.neonPrimary,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cinema_seek_slider")
                            )
                            Text("-${TimeFormatters.formatSeconds(playback.remainingSeconds)}", color = sonicColors.neonPrimary, style = MaterialTheme.typography.labelMedium)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IconButton(
                                    onClick = onPrevious,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("cinema_prev_button")
                                ) {
                                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(30.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(sonicColors.neonPrimary, sonicColors.neonSecondary)))
                                        .testTag("cinema_play_pause_button")
                                        .clickable(onClick = onTogglePlayPause),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (playback.isPlaying) "Pause" else "Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onNext,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("cinema_next_button")
                                ) {
                                    Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(30.dp))
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(onClick = onToggleMute, modifier = Modifier.size(44.dp)) {
                                    Icon(
                                        imageVector = if (audioState.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Mute",
                                        tint = sonicColors.neonPrimary
                                    )
                                }
                                Slider(
                                    value = audioState.volumePercent.toFloat(),
                                    onValueChange = { onVolumeChange(it.toInt()) },
                                    valueRange = 0f..100f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = sonicColors.neonSecondary,
                                        activeTrackColor = sonicColors.neonSecondary,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier.width(120.dp)
                                )
                                IconButton(
                                    onClick = onRunAiAutoTune,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("cinema_ai_tune_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Tune EQ", tint = sonicColors.neonSecondary)
                                }
                                IconButton(
                                    onClick = {
                                        if (!voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable) {
                                            onRequestMicPermission()
                                        } else {
                                            onMicClick()
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("cinema_voice_button")
                                ) {
                                    Icon(
                                        imageVector = if (!voiceState.hasMicPermission || !voiceState.isSpeechServiceAvailable) Icons.Default.MicOff else Icons.Default.Mic,
                                        contentDescription = "Voice Control",
                                        tint = if (isListening) StatusSuccess else sonicColors.neonPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Small reveal & Back buttons when HUD is hidden
                if (!showLandscapeHud) {
                    Surface(
                        onClick = onExitFullScreen,
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.68f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .systemBarsPadding()
                            .padding(12.dp)
                            .testTag("cinema_floating_back_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back from Full Screen",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("Back", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }

                    Surface(
                        onClick = { showLandscapeHud = true },
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .systemBarsPadding()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = "Show Controls", tint = sonicColors.neonPrimary, modifier = Modifier.size(16.dp))
                            Text("Controls", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
            }
        } else {
            // Portrait Full-Screen Theatre Overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .widthIn(max = 960.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = onExitFullScreen,
                            shape = RoundedCornerShape(50),
                            color = sonicColors.cardGlass,
                            border = BorderStroke(1.dp, sonicColors.cardBorder),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("cinema_back_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back from Full Screen",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Back",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song?.title ?: "AURASONIC Theatre",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${song?.artist ?: "Queue"} • ${playback.activePlaylistName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = onRotateScreen,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("cinema_rotate_button")
                        ) {
                            Icon(Icons.Default.ScreenRotation, contentDescription = "Rotate Landscape Full Video", tint = sonicColors.neonPrimary)
                        }
                        IconButton(
                            onClick = onExitFullScreen,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("cinema_exit_fullscreen_button")
                        ) {
                            Icon(Icons.Default.FullscreenExit, contentDescription = "Exit Full Screen", tint = Color.White)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onEnableAudioOnly,
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("cinema_audio_only_button")
                        ) {
                            Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(16.dp), tint = sonicColors.neonPrimary)
                            Spacer(Modifier.width(6.dp))
                            Text("Audio Only", style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenDjEqualizer,
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            border = BorderStroke(1.dp, sonicColors.neonSecondary.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("cinema_dj_eq_button")
                        ) {
                            Icon(Icons.Default.Equalizer, contentDescription = null, modifier = Modifier.size(16.dp), tint = sonicColors.neonSecondary)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (djState.eqEnabled) "DJ EQ" else "EQ Off",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (song?.sourceType == PlaybackSourceType.YOUTUBE) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(18.dp))
                                .border(
                                    width = if (sonicColors.isBeatSyncActive && playback.isPlaying) 2.dp else 1.dp,
                                    color = if (sonicColors.isBeatSyncActive && playback.isPlaying) {
                                        sonicColors.neonPrimary.copy(alpha = 0.85f)
                                    } else {
                                        sonicColors.cardBorder.copy(alpha = 0.55f)
                                    },
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .background(Color(0xFF04091A))
                        ) {
                            sharedYouTubeStage()
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SongArtworkBox(
                                song = song,
                                playlistArtKey = "theatre",
                                size = 200.dp,
                                cornerRadius = 24.dp
                            )
                            SoundWaveVisualizer(
                                isPlaying = playback.isPlaying,
                                isListening = isListening,
                                micRmsDb = voiceState.rmsDb,
                                height = 60.dp,
                                modifier = Modifier.fillMaxWidth(0.85f)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    YouTubeAdStatusBanner(
                        isAdPlaying = playback.isAdPlaying,
                        adStatusMessage = playback.adStatusMessage
                    )

                    Slider(
                        value = playback.elapsedSeconds.toFloat(),
                        onValueChange = { onSeek(it.toInt()) },
                        valueRange = 0f..playback.totalSeconds.coerceAtLeast(1).toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = sonicColors.neonPrimary,
                            activeTrackColor = sonicColors.neonPrimary,
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cinema_seek_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(TimeFormatters.formatSeconds(playback.elapsedSeconds), color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
                        Text("-${TimeFormatters.formatSeconds(playback.remainingSeconds)}", color = sonicColors.neonPrimary, style = MaterialTheme.typography.labelMedium)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onRunAiAutoTune,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("cinema_ai_tune_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "AI Tune EQ", tint = sonicColors.neonSecondary)
                        }

                        FilledTonalIconButton(
                            onClick = onPrevious,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = Color.White.copy(alpha = 0.14f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("cinema_prev_button")
                        ) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(30.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(sonicColors.neonPrimary, sonicColors.neonSecondary)))
                                .testTag("cinema_play_pause_button")
                                .clickable(onClick = onTogglePlayPause),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (playback.isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        FilledTonalIconButton(
                            onClick = onNext,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = Color.White.copy(alpha = 0.14f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("cinema_next_button")
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Next", modifier = Modifier.size(30.dp))
                        }

                        IconButton(
                            onClick = {
                                if (!voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable) {
                                    onRequestMicPermission()
                                } else {
                                    onMicClick()
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("cinema_voice_button")
                        ) {
                            Icon(
                                imageVector = if (!voiceState.hasMicPermission || !voiceState.isSpeechServiceAvailable) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Voice Control",
                                tint = if (isListening) StatusSuccess else sonicColors.neonPrimary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = onToggleMute, modifier = Modifier.size(40.dp)) {
                            Icon(
                                imageVector = if (audioState.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Mute",
                                tint = if (audioState.isMuted) StatusWarning else sonicColors.neonPrimary
                            )
                        }
                        Slider(
                            value = audioState.volumePercent.toFloat(),
                            onValueChange = { onVolumeChange(it.toInt()) },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = sonicColors.neonSecondary,
                                activeTrackColor = sonicColors.neonSecondary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (audioState.isMuted) "MUTE" else "${audioState.volumePercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Ultra-dark Audio-Only / Screen-Off Pocket Player where video visuals are dimmed out
 * while background audio playback and lock-screen notification controls continue seamlessly.
 */
@Composable
fun AudioOnlyBlackoutOverlay(
    playback: PlaybackUiState,
    audioState: AudioSystemState,
    voiceState: VoiceState,
    djState: DjMixerState,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onMicClick: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onOpenDjEqualizer: () -> Unit,
    onExitAudioOnly: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onExitAudioOnly()
    }

    val sonicColors = LocalSonicColors.current
    val song = playback.currentSong
    val isListening = voiceState.status == VoiceRecognitionStatus.LISTENING

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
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
                    color = StatusSuccess.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Headphones, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (playback.isBackgroundServiceRunning) {
                                "AUDIO-ONLY • SCREEN-OFF READY"
                            } else {
                                "AUDIO-ONLY MODE"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusSuccess
                        )
                    }
                }

                OutlinedButton(
                    onClick = onExitAudioOnly,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("audio_only_exit_button")
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Show Video", color = Color.White)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedSpeakerStage(
                    isPlaying = playback.isPlaying,
                    isListening = isListening,
                    isMuted = audioState.isMuted,
                    volumePercent = audioState.volumePercent,
                    size = 90.dp
                )

                Text(
                    text = song?.title ?: "No Track Playing",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${song?.artist ?: "AURASONIC"} • ${playback.activePlaylistName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = TimeFormatters.formatSeconds(playback.remainingSeconds),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                    color = sonicColors.neonPrimary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Lock or turn off your screen — lag-free music, DJ EQ & lock-screen popup controls stay active.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                SoundWaveVisualizer(
                    isPlaying = playback.isPlaying,
                    isListening = isListening,
                    micRmsDb = voiceState.rmsDb,
                    height = 56.dp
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
                        onClick = onTogglePlayPause,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = sonicColors.neonPrimary,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(78.dp)
                            .testTag("audio_only_play_pause")
                    ) {
                        Icon(
                            imageVector = if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (playback.isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (playback.isPlaying) "PAUSE" else "PLAY",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = sonicColors.neonSecondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(78.dp)
                            .testTag("audio_only_next")
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next", modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("NEXT", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("audio_only_prev")
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(4.dp))
                        Text("Prev", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = onOpenDjEqualizer,
                        border = BorderStroke(1.dp, sonicColors.neonSecondary.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("audio_only_dj_eq")
                    ) {
                        Icon(Icons.Default.Equalizer, contentDescription = null, tint = sonicColors.neonSecondary)
                        Spacer(Modifier.width(4.dp))
                        Text(if (djState.eqEnabled) "DJ EQ" else "EQ Off", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = {
                            if (!voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable) {
                                onRequestMicPermission()
                            } else {
                                onMicClick()
                            }
                        },
                        border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("audio_only_voice")
                    ) {
                        Icon(
                            imageVector = if (!voiceState.hasMicPermission || !voiceState.isSpeechServiceAvailable) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = null,
                            tint = sonicColors.neonPrimary
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isListening) "Listening" else "Voice", color = Color.White)
                    }
                }
            }
        }
    }
}
