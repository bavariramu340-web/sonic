package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AudioSystemState
import com.example.model.DjMixerState
import com.example.model.PlaybackSourceType
import com.example.model.PlaybackUiState
import com.example.model.PlayerConnectionStatus
import com.example.model.PlaylistItem
import com.example.model.RepeatMode
import com.example.model.SongItem
import com.example.model.UserSettings
import com.example.model.VoiceRecognitionStatus
import com.example.model.VoiceState
import com.example.ui.components.SonicGlassCard
import com.example.ui.components.SongArtworkBox
import com.example.ui.components.SoundWaveVisualizer
import com.example.ui.components.YouTubeAdStatusBanner
import com.example.ui.components.YouTubeThumbnailImage
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.util.TimeFormatters

@Composable
fun NowPlayingScreen(
    playback: PlaybackUiState,
    activePlaylist: PlaylistItem?,
    settings: UserSettings,
    audioState: AudioSystemState,
    djState: DjMixerState,
    voiceState: VoiceState,
    isFavorite: Boolean,
    isOfflineSaved: Boolean,
    youtubeStageSlot: @Composable () -> Unit,
    onNavigateBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onStopPlayback: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSaveOfflineCue: () -> Unit,
    onShareSong: () -> Unit,
    onPlayQueueItem: (Int) -> Unit,
    onOpenPlaylistPicker: () -> Unit,
    onOpenInYouTube: (SongItem) -> Unit,
    onOpenSearch: () -> Unit,
    onEnterBathMode: () -> Unit,
    onEnterCarMode: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onRotateScreen: () -> Unit,
    onEnterAudioOnly: () -> Unit,
    onOpenDjEqualizer: () -> Unit,
    onRunAiAutoTune: () -> Unit,
    onOpenAudioSheet: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    isYouTubePlayerReady: Boolean = true,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val song = playback.currentSong
    val songs = playback.activeQueueSongs.ifEmpty { activePlaylist?.songs.orEmpty() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(sonicColors.voidBackground, sonicColors.deepSurface, sonicColors.voidBackground)
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Reference Image 3 Top Bar: Down Chevron | Phone Speaker Pill | Equalizer Pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("now_playing_back_button")
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = "Back to Home",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Surface(
                        onClick = onOpenAudioSheet,
                        shape = RoundedCornerShape(50),
                        color = sonicColors.cardGlass,
                        border = BorderStroke(1.dp, sonicColors.cardBorder),
                        modifier = Modifier.testTag("audio_device_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Speaker,
                                contentDescription = "Audio Device",
                                tint = if (audioState.isExternalConnected) StatusSuccess else sonicColors.neonSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = audioState.primaryDevice?.name ?: "Phone Speaker",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenDjEqualizer,
                        shape = RoundedCornerShape(50),
                        color = if (djState.eqEnabled) sonicColors.neonSecondary.copy(alpha = 0.18f) else sonicColors.cardGlass,
                        border = BorderStroke(1.dp, sonicColors.neonSecondary.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("now_playing_dj_eq_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.Equalizer, contentDescription = "Equalizer", tint = sonicColors.neonSecondary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Equalizer",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 2. Large Video Stage (16:9) with Top-Right Quick Overlay Icons + Utility Bar (Image 3)
            item {
                SonicGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlightBorder = playback.isPlaying
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (song?.sourceType == PlaybackSourceType.YOUTUBE) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Black)
                            ) {
                                youtubeStageSlot()

                                val showThumbnailPoster = !isYouTubePlayerReady ||
                                    !playback.isOnline ||
                                    playback.connectionStatus == PlayerConnectionStatus.ERROR
                                if (showThumbnailPoster) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clickable(onClick = onTogglePlayPause),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        YouTubeThumbnailImage(
                                            videoId = song.effectiveVideoId,
                                            preferredUrl = song.thumbnailUrl,
                                            fallbackRes = R.drawable.img_album_theatre,
                                            contentDescription = "${song.title} video thumbnail",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.28f))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.72f))
                                                .border(1.5.dp, sonicColors.neonSecondary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Play YouTube video",
                                                tint = Color.White,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }
                                }

                                // Top-Right Stage Controls (Mute, Audio-Only/PiP, Rotate Fullscreen)
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OverlayCircleIcon(
                                        icon = if (audioState.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Toggle Mute",
                                        tint = if (audioState.isMuted) StatusWarning else Color.White,
                                        testTag = "now_playing_stage_mute",
                                        onClick = onToggleMute
                                    )
                                    OverlayCircleIcon(
                                        icon = Icons.Default.PictureInPictureAlt,
                                        contentDescription = "Audio Only Screen-Off Mode",
                                        tint = sonicColors.neonSecondary,
                                        testTag = "now_playing_audio_only_button",
                                        onClick = onEnterAudioOnly
                                    )
                                    OverlayCircleIcon(
                                        icon = Icons.Default.ScreenRotation,
                                        contentDescription = "Rotate Full-Screen Video",
                                        tint = sonicColors.neonPrimary,
                                        testTag = "now_playing_rotate_button",
                                        onClick = onRotateScreen
                                    )
                                    OverlayCircleIcon(
                                        icon = if (playback.isFullScreenMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                        contentDescription = if (playback.isFullScreenMode) "Exit Full Screen" else "Full Screen Mode",
                                        tint = Color.White,
                                        testTag = "now_playing_fullscreen_button",
                                        onClick = onToggleFullScreen
                                    )
                                }

                                // Top-Left YouTube Badge (leaves bottom YouTube scrubber & controls clear)
                                Surface(
                                    onClick = { onOpenInYouTube(song) },
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFDC2626).copy(alpha = 0.9f),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "YouTube",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            YouTubeAdStatusBanner(
                                isAdPlaying = playback.isAdPlaying,
                                adStatusMessage = playback.adStatusMessage
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                SongArtworkBox(
                                    song = song,
                                    playlistArtKey = activePlaylist?.artKey ?: "theatre",
                                    size = 200.dp,
                                    cornerRadius = 24.dp
                                )
                            }
                        }

                        // 3-Button Utility Strip from Image 3: [CC] | [1.0x Speed] | [YouTube App]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NowPlayingUtilityPill(
                                label = "CC / Lyrics",
                                icon = Icons.Default.ClosedCaption,
                                accent = Color.White,
                                onClick = onOpenLyrics,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("now_playing_cc_button")
                            )
                            NowPlayingUtilityPill(
                                label = "${playback.playbackSpeed}x",
                                icon = Icons.Default.Speed,
                                accent = sonicColors.neonSecondary,
                                onClick = onCycleSpeed,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("now_playing_speed_button")
                            )
                            NowPlayingUtilityPill(
                                label = "YouTube App",
                                icon = Icons.AutoMirrored.Filled.OpenInNew,
                                accent = sonicColors.neonGold,
                                onClick = { if (song != null) onOpenInYouTube(song) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("now_playing_open_youtube")
                            )
                        }

                        // 3. Song Information + Heart Favorite Toggle (Image 3)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = song?.title ?: "No Track Selected",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = song?.let { "${it.artist} • ${playback.activePlaylistName}" }
                                        ?: "Pick Telugu, Hindi, or English music from Home",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = playback.statusDetail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (playback.connectionStatus) {
                                        PlayerConnectionStatus.ERROR -> StatusError
                                        PlayerConnectionStatus.PLAYING,
                                        PlayerConnectionStatus.MANUAL_ACTIVE -> StatusSuccess
                                        PlayerConnectionStatus.LOADING,
                                        PlayerConnectionStatus.BUFFERING -> StatusWarning
                                        else -> sonicColors.neonSecondary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("now_playing_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = if (isFavorite) "Remove from Favorites" else "Add to Favorites",
                                    tint = if (isFavorite) Color(0xFFEC4899) else Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        // 4. Progress Slider + Timestamps
                        Column {
                            Slider(
                                value = playback.elapsedSeconds.toFloat(),
                                onValueChange = { onSeek(it.toInt()) },
                                valueRange = 0f..playback.totalSeconds.coerceAtLeast(1).toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = sonicColors.neonSecondary,
                                    activeTrackColor = sonicColors.neonSecondary,
                                    inactiveTrackColor = sonicColors.cardBorder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    TimeFormatters.formatSeconds(playback.elapsedSeconds),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    TimeFormatters.formatSeconds(playback.totalSeconds),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = sonicColors.neonSecondary
                                )
                            }
                        }

                        // 5. Transport Row (Shuffle | Prev | Glowing Play/Pause | Next | Repeat)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onToggleShuffle,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("now_playing_shuffle")
                            ) {
                                Icon(
                                    Icons.Default.Shuffle,
                                    contentDescription = "Shuffle",
                                    tint = if (settings.shuffleEnabled) sonicColors.neonPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FilledTonalIconButton(
                                onClick = onPrevious,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = sonicColors.deepSurface,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(30.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(sonicColors.neonPrimary, sonicColors.neonSecondary)))
                                    .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                    .testTag("now_playing_play_pause")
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
                                    containerColor = sonicColors.deepSurface,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Next", modifier = Modifier.size(30.dp))
                            }
                            IconButton(
                                onClick = onCycleRepeat,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("now_playing_repeat")
                            ) {
                                Icon(
                                    imageVector = if (settings.repeatMode == RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                                    contentDescription = "Repeat: ${settings.repeatMode.label}",
                                    tint = if (settings.repeatMode != RepeatMode.OFF) sonicColors.neonGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // 6. Volume Control Row (Mute | - | Slider | + | %)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(onClick = onToggleMute, modifier = Modifier.size(42.dp)) {
                                Icon(
                                    imageVector = if (audioState.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Toggle mute",
                                    tint = sonicColors.neonSecondary
                                )
                            }
                            OutlinedButton(
                                onClick = { onVolumeChange((audioState.volumePercent - 10).coerceIn(0, 100)) },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("now_playing_vol_down")
                            ) {
                                Text("-")
                            }
                            Slider(
                                value = audioState.volumePercent.toFloat(),
                                onValueChange = { onVolumeChange(it.toInt()) },
                                valueRange = 0f..100f,
                                colors = SliderDefaults.colors(
                                    thumbColor = sonicColors.neonSecondary,
                                    activeTrackColor = sonicColors.neonSecondary,
                                    inactiveTrackColor = sonicColors.cardBorder
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { onVolumeChange((audioState.volumePercent + 10).coerceIn(0, 100)) },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("now_playing_vol_up")
                            ) {
                                Text("+")
                            }
                            Text(
                                text = if (audioState.isMuted) "MUTE" else "${audioState.volumePercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }

                        SoundWaveVisualizer(
                            isPlaying = playback.isPlaying,
                            isListening = voiceState.status == VoiceRecognitionStatus.LISTENING,
                            micRmsDb = voiceState.rmsDb,
                            height = 36.dp
                        )
                    }
                }
            }

            // 7. Reference Image 3 Feature Tiles Grid (Row 1: Lyrics, Sleep, Car Mode, Stop; Row 2: Download, Share, Add Playlist)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NowPlayingFeatureTile(
                            label = "Lyrics",
                            icon = Icons.Default.Lyrics,
                            accent = sonicColors.neonSecondary,
                            onClick = onOpenLyrics,
                            testTag = "now_playing_lyrics_tile",
                            modifier = Modifier.weight(1f)
                        )
                        NowPlayingFeatureTile(
                            label = if (playback.sleepTimerRemainingSeconds > 0) TimeFormatters.formatSeconds(playback.sleepTimerRemainingSeconds) else "Sleep",
                            icon = Icons.Default.NightsStay,
                            accent = sonicColors.neonSecondary,
                            highlighted = playback.sleepTimerRemainingSeconds > 0,
                            onClick = onOpenSleepTimer,
                            testTag = "now_playing_sleep_tile",
                            modifier = Modifier.weight(1f)
                        )
                        NowPlayingFeatureTile(
                            label = "Car Mode",
                            icon = Icons.Default.DirectionsCar,
                            accent = sonicColors.neonPrimary,
                            highlighted = playback.isCarMode,
                            onClick = onEnterCarMode,
                            testTag = "now_playing_car_mode_tile",
                            modifier = Modifier.weight(1f)
                        )
                        NowPlayingFeatureTile(
                            label = "Stop",
                            icon = Icons.Default.Stop,
                            accent = StatusError,
                            highlighted = true,
                            onClick = onStopPlayback,
                            testTag = "now_playing_stop_tile",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NowPlayingFeatureTile(
                            label = if (isOfflineSaved) "Saved Cue" else "Download",
                            icon = if (isOfflineSaved) Icons.Default.CheckCircle else Icons.Default.Download,
                            accent = if (isOfflineSaved) StatusSuccess else sonicColors.neonSecondary,
                            highlighted = isOfflineSaved,
                            onClick = onSaveOfflineCue,
                            testTag = "now_playing_download_tile",
                            modifier = Modifier.weight(1f)
                        )
                        NowPlayingFeatureTile(
                            label = "Share",
                            icon = Icons.Default.Share,
                            accent = sonicColors.neonGold,
                            onClick = onShareSong,
                            testTag = "now_playing_share_tile",
                            modifier = Modifier.weight(1f)
                        )
                        NowPlayingFeatureTile(
                            label = "Add Playlist",
                            icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                            accent = sonicColors.neonPrimary,
                            onClick = onOpenPlaylistPicker,
                            testTag = "now_playing_save_playlist",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Existing Bath Mode, AI Tune, Search & Audio-Only quick bar preserved seamlessly
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onRunAiAutoTune,
                            border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.65f)),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("now_playing_ai_tune_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = sonicColors.neonPrimary)
                            Spacer(Modifier.width(4.dp))
                            Text("AI Tune EQ", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onEnterBathMode,
                            border = BorderStroke(1.dp, sonicColors.neonSecondary.copy(alpha = 0.65f)),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("now_playing_bath_button")
                        ) {
                            Icon(Icons.Default.Bathtub, contentDescription = null, modifier = Modifier.size(16.dp), tint = sonicColors.neonSecondary)
                            Spacer(Modifier.width(4.dp))
                            Text("Bath Mode", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenSearch,
                            border = BorderStroke(1.dp, sonicColors.neonGold.copy(alpha = 0.65f)),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .height(42.dp)
                                .testTag("now_playing_search_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp), tint = sonicColors.neonGold)
                            Spacer(Modifier.width(4.dp))
                            Text("Search", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }

            // 8. Playing From Queue Header
            item {
                Text(
                    text = if (playback.isSearchQueueActive) {
                        "Line-by-Line Queue: ${playback.activePlaylistName} (${songs.size})"
                    } else {
                        "Playing From: ${playback.activePlaylistName}"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            itemsIndexed(songs, key = { idx, s -> "${s.id}_${s.youtubeVideoId}_$idx" }) { idx, item ->
                val isCurrent = idx == playback.currentSongIndex
                SonicGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlightBorder = isCurrent,
                    onClick = { onPlayQueueItem(idx) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isCurrent) sonicColors.neonPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(24.dp)
                        )
                        SongArtworkBox(
                            song = item,
                            playlistArtKey = activePlaylist?.artKey ?: "theatre",
                            size = 50.dp,
                            cornerRadius = 10.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isCurrent) sonicColors.neonSecondary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = TimeFormatters.formatSeconds(item.durationSeconds),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayCircleIcon(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        modifier = Modifier
            .size(36.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun NowPlayingUtilityPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = sonicColors.deepSurface.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, sonicColors.cardBorder),
        modifier = modifier.height(38.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NowPlayingFeatureTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val sonicColors = LocalSonicColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (highlighted) accent.copy(alpha = 0.14f) else sonicColors.cardGlass.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, if (highlighted) accent.copy(alpha = 0.75f) else sonicColors.cardBorder),
        modifier = modifier
            .height(68.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
