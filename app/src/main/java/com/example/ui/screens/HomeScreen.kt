package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AiAssistantInsight
import com.example.ai.AiMoodMixSuggestion
import com.example.data.CuratedMusicCatalog
import com.example.model.AudioSystemState
import com.example.model.DjMixerState
import com.example.model.DjPreset
import com.example.model.MoodVideoCard
import com.example.model.PlaybackSourceType
import com.example.model.PlaybackUiState
import com.example.model.PlayerConnectionStatus
import com.example.model.PlaylistItem
import com.example.model.RepeatMode
import com.example.model.SongItem
import com.example.model.UserSettings
import com.example.model.VoiceRecognitionStatus
import com.example.model.VoiceState
import com.example.ui.components.AiDjSuggestionCard
import com.example.ui.components.AiStatusNoticeBanner
import com.example.ui.components.AurasonicBrandTopBar
import com.example.ui.components.AurasonicGlowEmblem
import com.example.ui.components.SonicGlassCard
import com.example.ui.components.SonicQuickActionTile
import com.example.ui.components.SonicRoboMascot
import com.example.ui.components.SonicSmartToggleTile
import com.example.ui.components.SongArtworkBox
import com.example.ui.components.SoundWaveVisualizer
import com.example.ui.components.VoiceControlHubCard
import com.example.ui.components.YouTubeAdStatusBanner
import com.example.ui.components.YouTubeThumbnailImage
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.util.TimeFormatters

@Composable
fun HomeScreen(
    playback: PlaybackUiState,
    playlists: List<PlaylistItem>,
    activePlaylist: PlaylistItem?,
    recentlyPlayed: List<SongItem>,
    recommendedCards: List<MoodVideoCard>,
    continueCards: List<MoodVideoCard>,
    isMoodFeedLoading: Boolean,
    settings: UserSettings,
    audioState: AudioSystemState,
    djState: DjMixerState,
    voiceState: VoiceState,
    aiStatusNotice: String,
    aiSuggestions: List<AiMoodMixSuggestion>,
    aiInsight: AiAssistantInsight?,
    isAiLoading: Boolean,
    youtubeStageSlot: @Composable () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleAutoNext: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onSelectPlaylist: (Long) -> Unit,
    onPlayQueueItem: (Int) -> Unit,
    onPlayRecentSong: (SongItem) -> Unit,
    onSaveCurrentToPlaylist: () -> Unit,
    onOpenInYouTube: (SongItem) -> Unit,
    onOpenYouTubeApp: () -> Unit,
    onEnterBathMode: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onRotateScreen: () -> Unit,
    onEnterAudioOnly: () -> Unit,
    onOpenDjEqualizer: () -> Unit,
    onActivateFullBass: () -> Unit,
    onCycleTheme: () -> Unit,
    onRunAiAutoTune: () -> Unit,
    onOpenAudioSheet: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCommands: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMood: (String) -> Unit,
    onToggleNightRelax: () -> Unit,
    onOpenWeeklyInsights: () -> Unit,
    onRefreshMoodFeed: () -> Unit,
    onPlayMoodCard: (MoodVideoCard) -> Unit,
    onSaveMoodCardToPlaylist: (MoodVideoCard) -> Unit,
    onMicClick: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onSubmitTextCommand: (String) -> Unit,
    onLoadAiMood: (String) -> Unit,
    onGenerateAiMix: (String) -> Unit,
    onPlayAiSuggestion: (AiMoodMixSuggestion) -> Unit,
    isYouTubePlayerReady: Boolean = true,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val song = playback.currentSong
    val songs = playback.activeQueueSongs.ifEmpty { activePlaylist?.songs.orEmpty() }
    val isListening = voiceState.status == VoiceRecognitionStatus.LISTENING
    var selectedAiMood by remember { mutableStateOf("Theatre Bass") }
    var aiPromptText by remember { mutableStateOf("") }
    val greetingPair = remember { CuratedMusicCatalog.timeOfDayGreeting() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        sonicColors.voidBackground,
                        sonicColors.deepSurface,
                        sonicColors.voidBackground
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 174.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Official AURASONIC Brand Top Bar (Ref 4 Logo + Connected + Insights/Search/Settings)
            item {
                AurasonicBrandTopBar(
                    isOnline = playback.isOnline,
                    onOpenSearch = onOpenSearch,
                    onOpenInsights = onOpenWeeklyInsights,
                    onOpenSettings = onOpenSettings
                )
            }

            // 2. Greeting + Speaker Pill (Ref 5 + Ref 1)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${greetingPair.first}! 👋",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        onClick = onOpenAudioSheet,
                        shape = RoundedCornerShape(50),
                        color = sonicColors.cardGlass,
                        border = BorderStroke(
                            1.dp,
                            if (audioState.isExternalConnected) StatusSuccess else sonicColors.neonSecondary.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier.testTag("audio_device_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speaker,
                                contentDescription = "Audio Output Device",
                                tint = if (audioState.isExternalConnected) StatusSuccess else sonicColors.neonSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = audioState.primaryDevice?.name ?: "Phone Speaker",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. Compact 4-Up Smart Theatre Row + Hero Now Playing Card (Ref 5 above-the-fold deck)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSmartControlTile(
                            title = "Auto Next",
                            statusText = if (settings.autoNextEnabled) "ON" else "OFF",
                            icon = Icons.Default.SkipNext,
                            isActive = settings.autoNextEnabled,
                            accentColor = sonicColors.neonPrimary,
                            testTag = "smart_tile_auto_next",
                            onClick = onToggleAutoNext,
                            modifier = Modifier.weight(1f)
                        )
                        CompactSmartControlTile(
                            title = "Audio Only",
                            statusText = if (playback.isAudioOnlyMode) "ON" else "OFF",
                            icon = Icons.Default.Headphones,
                            isActive = playback.isAudioOnlyMode || playback.isBackgroundServiceRunning,
                            accentColor = StatusSuccess,
                            testTag = "home_audio_only_button",
                            onClick = onEnterAudioOnly,
                            modifier = Modifier.weight(1f)
                        )
                        CompactSmartControlTile(
                            title = "Bath Mode",
                            statusText = if (playback.isBathMode) "ON" else "READY",
                            icon = Icons.Default.Bathtub,
                            isActive = playback.isBathMode,
                            accentColor = sonicColors.neonSecondary,
                            testTag = "home_bath_mode_button",
                            onClick = onEnterBathMode,
                            modifier = Modifier.weight(1f)
                        )
                        CompactSmartControlTile(
                            title = "DJ Mix EQ",
                            statusText = if (djState.eqEnabled) djState.selectedPreset.label.uppercase() else "OFF",
                            icon = Icons.Default.Equalizer,
                            isActive = djState.eqEnabled,
                            accentColor = sonicColors.neonGold,
                            testTag = "home_dj_eq_button",
                            onClick = onOpenDjEqualizer,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    SonicGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        highlightBorder = playback.isPlaying
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenNowPlaying),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SongArtworkBox(
                                    song = song,
                                    playlistArtKey = activePlaylist?.artKey ?: "theatre",
                                    size = 42.dp,
                                    cornerRadius = 10.dp
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = song?.title ?: "Feel the Vibe — AURASONIC Mix",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${song?.artist ?: "AURASONIC Mix"} • ${TimeFormatters.formatSeconds(playback.elapsedSeconds)} / ${TimeFormatters.formatSeconds(playback.totalSeconds)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sonicColors.neonSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = onSaveCurrentToPlaylist,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("home_save_to_playlist_button")
                                ) {
                                    Icon(Icons.Default.BookmarkAdd, contentDescription = "Save to Playlist", tint = sonicColors.neonGold, modifier = Modifier.size(20.dp))
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(sonicColors.cardBorder.copy(alpha = 0.6f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(playback.progressFraction.coerceIn(0.03f, 1f))
                                        .fillMaxHeight()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(sonicColors.neonPrimary, sonicColors.neonSecondary, sonicColors.neonGold)
                                            )
                                        )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onToggleShuffle,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("home_shuffle_button")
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
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("home_prev_button")
                                ) {
                                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous song", modifier = Modifier.size(22.dp))
                                }

                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(sonicColors.neonPrimary, sonicColors.neonSecondary)))
                                        .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                        .testTag("home_play_pause_button")
                                        .clickable(onClick = onTogglePlayPause),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (playback.isPlaying) "Pause" else "Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                FilledTonalIconButton(
                                    onClick = onNext,
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = sonicColors.deepSurface,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("home_next_button")
                                ) {
                                    Icon(Icons.Default.SkipNext, contentDescription = "Next song", modifier = Modifier.size(22.dp))
                                }

                                IconButton(
                                    onClick = onCycleRepeat,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("home_repeat_button")
                                ) {
                                    Icon(
                                        imageVector = if (settings.repeatMode == RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                                        contentDescription = "Repeat: ${settings.repeatMode.label}",
                                        tint = if (settings.repeatMode != RepeatMode.OFF) sonicColors.neonGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Live 16:9 Cinema YouTube Video Stage (Immediately Visible on Home)
            item {
                SonicGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlightBorder = playback.isPlaying
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.72f))
                                                .border(1.5.dp, sonicColors.neonSecondary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Play YouTube video",
                                                tint = Color.White,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        onClick = onToggleFullScreen,
                                        shape = RoundedCornerShape(50),
                                        color = Color.Black.copy(alpha = 0.68f),
                                        border = BorderStroke(1.dp, sonicColors.neonSecondary.copy(alpha = 0.7f)),
                                        modifier = Modifier.testTag("home_fullscreen_button")
                                    ) {
                                        Icon(
                                            imageVector = if (playback.isFullScreenMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                            contentDescription = "Cinema Full Screen",
                                            tint = sonicColors.neonSecondary,
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(16.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = onRotateScreen,
                                        shape = RoundedCornerShape(50),
                                        color = Color.Black.copy(alpha = 0.68f),
                                        border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.75f)),
                                        modifier = Modifier.testTag("player_card_rotate_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.ScreenRotation, contentDescription = "Rotate Full Video", tint = sonicColors.neonPrimary, modifier = Modifier.size(14.dp))
                                            Text("Full Video", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                        }
                                    }
                                }
                            }

                            YouTubeAdStatusBanner(
                                isAdPlaying = playback.isAdPlaying,
                                adStatusMessage = playback.adStatusMessage
                            )
                        }

                        if (audioState.isMuted || audioState.volumePercent == 0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = StatusWarning.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (audioState.isMuted) onToggleMute()
                                        if (audioState.volumePercent == 0) onVolumeChange(60)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = "Audio muted", tint = StatusWarning, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Media audio is muted or 0%. Tap to restore sound.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        SoundWaveVisualizer(
                            isPlaying = playback.isPlaying,
                            isListening = isListening,
                            micRmsDb = voiceState.rmsDb,
                            height = 34.dp
                        )

                        Column {
                            Slider(
                                value = playback.elapsedSeconds.toFloat(),
                                onValueChange = { onSeek(it.toInt()) },
                                valueRange = 0f..playback.totalSeconds.coerceAtLeast(1).toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = sonicColors.neonPrimary,
                                    activeTrackColor = sonicColors.neonPrimary,
                                    inactiveTrackColor = sonicColors.cardBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_progress_slider")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(TimeFormatters.formatSeconds(playback.elapsedSeconds), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("-${TimeFormatters.formatSeconds(playback.remainingSeconds)} left", style = MaterialTheme.typography.labelSmall, color = sonicColors.neonSecondary)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onActivateFullBass,
                                border = BorderStroke(
                                    1.dp,
                                    if (djState.selectedPreset == DjPreset.FULL_BASS && djState.eqEnabled) sonicColors.neonGold else sonicColors.cardBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("home_full_bass_boost_button")
                            ) {
                                Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp), tint = sonicColors.neonGold)
                                Spacer(Modifier.width(4.dp))
                                Text(if (djState.selectedPreset == DjPreset.FULL_BASS) "Full Bass ON" else "Full Bass", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { if (song != null) onOpenInYouTube(song) else onOpenYouTubeApp() },
                                border = BorderStroke(1.dp, sonicColors.neonSecondary.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("home_open_youtube_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("YouTube App")
                            }
                        }
                    }
                }
            }

            // 5. LOOP Mode & Mood Chips + Search Bar & Voice Mic (Ref 1 & Ref 2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LoopModePill(
                            label = "Morning Mix",
                            icon = Icons.Default.WbSunny,
                            selected = playback.selectedHomeMood == "Morning Mix" && !playback.nightRelaxEnabled,
                            accent = sonicColors.neonGold,
                            onClick = { onSelectMood("Morning Mix") }
                        )
                        LoopModePill(
                            label = if (playback.nightRelaxEnabled) "Night Relax On" else "Night Relax",
                            icon = Icons.Default.NightsStay,
                            selected = playback.nightRelaxEnabled,
                            accent = sonicColors.neonSecondary,
                            onClick = onToggleNightRelax
                        )
                        LoopModePill(
                            label = "Weekly Insight",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            selected = false,
                            accent = sonicColors.neonPrimary,
                            onClick = onOpenWeeklyInsights
                        )
                        if (playback.sleepTimerRemainingSeconds > 0) {
                            LoopModePill(
                                label = TimeFormatters.formatSeconds(playback.sleepTimerRemainingSeconds),
                                icon = Icons.Default.Timer,
                                selected = true,
                                accent = StatusSuccess,
                                onClick = onOpenNowPlaying
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CuratedMusicCatalog.homeMoodTabs.forEach { mood ->
                            val isSelected = playback.selectedHomeMood == mood
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectMood(mood) },
                                label = {
                                    Text(
                                        text = mood,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = sonicColors.neonPrimary.copy(alpha = 0.25f),
                                    selectedLabelColor = Color.White,
                                    containerColor = sonicColors.cardGlass.copy(alpha = 0.7f),
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = sonicColors.cardBorder,
                                    selectedBorderColor = sonicColors.neonPrimary
                                ),
                                modifier = Modifier.testTag("home_mood_chip_${mood.lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = sonicColors.cardGlass.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(50))
                                .testTag("home_search_bar")
                                .clickable(onClick = onOpenSearch)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = sonicColors.neonSecondary)
                                Text(
                                    text = "Search song, singer, movie, Telugu, Hindi…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        if (isListening) listOf(StatusSuccess, sonicColors.neonSecondary)
                                        else listOf(sonicColors.neonPrimary, sonicColors.neonSecondary)
                                    )
                                )
                                .border(1.5.dp, sonicColors.neonGold.copy(alpha = 0.85f), CircleShape)
                                .clickable {
                                    if (!voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable) {
                                        onRequestMicPermission()
                                    } else {
                                        onMicClick()
                                    }
                                }
                                .testTag("home_quick_voice_mic_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (!voiceState.hasMicPermission || !voiceState.isSpeechServiceAvailable) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Voice Search",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // 6. Continue Listening Video Carousel (Ref 1 & 2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(sonicColors.neonSecondary.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = sonicColors.neonSecondary, modifier = Modifier.size(16.dp))
                            }
                            Text("Continue Listening", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Text(
                            text = "See Playlists →",
                            style = MaterialTheme.typography.labelMedium,
                            color = sonicColors.neonGold,
                            modifier = Modifier.clickable(onClick = onOpenPlaylists)
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(continueCards, key = { it.id }) { card ->
                            LoopVideoRecommendationCard(
                                card = card,
                                onPlay = { onPlayMoodCard(card) },
                                onSave = { onSaveMoodCardToPlaylist(card) }
                            )
                        }
                    }
                }
            }

            // 7. Recommended for Morning / Selected Mood Video Feed (Telugu, Hindi & English)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = sonicColors.neonGold, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Recommended • ${playback.selectedHomeMood}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isMoodFeedLoading) {
                                CircularProgressIndicator(
                                    color = sonicColors.neonSecondary,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(6.dp))
                            }
                            IconButton(onClick = onOpenDjEqualizer, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.Tune, contentDescription = "Filter Audio EQ", tint = sonicColors.neonSecondary, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = onRefreshMoodFeed, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh Recommendations", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Text(
                        text = greetingPair.second,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recommendedCards, key = { it.id }) { card ->
                            LoopVideoRecommendationCard(
                                card = card,
                                onPlay = { onPlayMoodCard(card) },
                                onSave = { onSaveMoodCardToPlaylist(card) }
                            )
                        }
                    }
                }
            }

            // 8. Dual Hero Card: Glowing AURASONIC Logo Orb + Live EQ Telemetry & 4-tile Neon Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Dual Hero Card: Glowing AURASONIC Logo Orb + Live EQ Telemetry
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SonicGlassCard(
                            highlightBorder = isListening || playback.isPlaying,
                            onClick = {
                                if (!voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable) {
                                    onRequestMicPermission()
                                } else {
                                    onMicClick()
                                }
                            },
                            modifier = Modifier
                                .weight(1.15f)
                                .testTag("home_robo_hero_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AurasonicGlowEmblem(
                                    isPlaying = playback.isPlaying,
                                    isListening = isListening,
                                    onClick = {
                                        if (!voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable) {
                                            onRequestMicPermission()
                                        } else {
                                            onMicClick()
                                        }
                                    },
                                    size = 72.dp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = sonicColors.neonPrimary.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.65f))
                                    ) {
                                        Text(
                                            text = if (isListening) {
                                                voiceState.partialTranscript.ifBlank { "Listening…" }
                                            } else {
                                                "Tap Emblem to Speak"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                    Text(
                                        text = if (voiceState.lastDetectedCommand.isNotBlank()) {
                                            "Last: \"${voiceState.lastDetectedCommand}\""
                                        } else {
                                            "\"Play Telugu songs\", \"Full bass\""
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sonicColors.neonGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        SonicGlassCard(
                            highlightBorder = djState.eqEnabled && djState.selectedPreset == DjPreset.FULL_BASS,
                            onClick = onOpenDjEqualizer,
                            modifier = Modifier
                                .weight(0.85f)
                                .testTag("home_eq_status_widget")
                        ) {
                            Column(
                                modifier = Modifier.padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (djState.eqEnabled) djState.selectedPreset.label else "EQ Bypass",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = sonicColors.neonSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(Icons.Default.Equalizer, contentDescription = "DJ Equalizer", tint = sonicColors.neonGold, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = "Bass ${djState.bassLevel}% • Voice ${djState.voiceLevel}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = "BGM ${djState.bgmLevel}% • Vol ${if (audioState.isMuted) "MUTE" else "${audioState.volumePercent}%"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (djState.hardwareDspAttached) "Hardware DSP" else "AI Audio Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (djState.hardwareDspAttached) StatusSuccess else sonicColors.neonPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Ref 5 4-tile Neon Action Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NeonPrimaryTile(
                            title = "Play Music",
                            icon = Icons.Default.MusicNote,
                            gradientColors = listOf(sonicColors.neonPrimary, Color(0xFF7E22CE)),
                            onClick = onTogglePlayPause,
                            modifier = Modifier.weight(1f)
                        )
                        NeonPrimaryTile(
                            title = "Voice Control",
                            icon = Icons.Default.Mic,
                            gradientColors = listOf(Color(0xFF8B5CF6), sonicColors.glowHighlight),
                            onClick = {
                                if (!voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable) onRequestMicPermission()
                                else onMicClick()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        NeonPrimaryTile(
                            title = "Playlists",
                            icon = Icons.AutoMirrored.Filled.QueueMusic,
                            gradientColors = listOf(sonicColors.glowHighlight, sonicColors.neonSecondary),
                            onClick = onOpenPlaylists,
                            modifier = Modifier.weight(1f)
                        )
                        NeonPrimaryTile(
                            title = "Connect",
                            icon = Icons.Default.Devices,
                            gradientColors = listOf(sonicColors.neonSecondary, Color(0xFF0284C7)),
                            onClick = onOpenAudioSheet,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 9. Quick Actions 2x4 Grid (All Existing Tools Intact)
            item {
                SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Quick Theatre Tools", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Voice Commands →",
                                style = MaterialTheme.typography.labelMedium,
                                color = sonicColors.neonSecondary,
                                modifier = Modifier.clickable(onClick = onOpenCommands)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            SonicQuickActionTile("YouTube", Icons.Default.PlayCircleFilled, Color(0xFFEF4444), "quick_tile_youtube", onOpenYouTubeApp, Modifier.weight(1f))
                            SonicQuickActionTile("Search", Icons.Default.Search, Color(0xFF10B981), "quick_tile_search", onOpenSearch, Modifier.weight(1f))
                            SonicQuickActionTile("DJ Mix", Icons.Default.Equalizer, sonicColors.neonPrimary, "quick_tile_dj_mix", onOpenDjEqualizer, Modifier.weight(1f))
                            SonicQuickActionTile("Insights", Icons.AutoMirrored.Filled.TrendingUp, sonicColors.neonGold, "quick_tile_insights", onOpenWeeklyInsights, Modifier.weight(1f))
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            SonicQuickActionTile("Bath", Icons.Default.Bathtub, sonicColors.neonSecondary, "quick_tile_bath", onEnterBathMode, Modifier.weight(1f))
                            SonicQuickActionTile("Full Video", Icons.Default.ScreenRotation, Color(0xFF3B82F6), "quick_tile_rotate_video", onRotateScreen, Modifier.weight(1f))
                            SonicQuickActionTile("Full Bass", Icons.Default.GraphicEq, Color(0xFFF59E0B), "quick_tile_full_bass", onActivateFullBass, Modifier.weight(1f))
                            SonicQuickActionTile("Theme", Icons.Default.Palette, Color(0xFF6366F1), "quick_tile_theme", onCycleTheme, Modifier.weight(1f))
                        }
                    }
                }
            }

            // 10. Voice Control Hub (Tap to Speak + Live Waveform)
            item {
                VoiceControlHubCard(
                    voiceState = voiceState,
                    onMicClick = onMicClick,
                    onRequestPermission = onRequestMicPermission,
                    onSubmitTextCommand = onSubmitTextCommand,
                    onOpenAssistantCenter = onOpenCommands
                )
            }

            // 11. AI Assistant & DJ Studio Card
            item {
                val aiMoods = listOf("Bath Relax", "Telugu Hits", "Hindi Soul", "Theatre Bass", "Morning Boost")
                SonicGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlightBorder = aiInsight != null
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SonicRoboMascot(isPlaying = playback.isPlaying, isListening = isListening, size = 36.dp)
                                Text("AI Assistant & DJ Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = onRunAiAutoTune,
                                    border = BorderStroke(1.dp, sonicColors.neonSecondary.copy(alpha = 0.7f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .height(38.dp)
                                        .testTag("home_ai_tune_eq_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp), tint = sonicColors.neonSecondary)
                                    Spacer(Modifier.width(4.dp))
                                    Text("AI Tune EQ", style = MaterialTheme.typography.labelMedium)
                                }
                                if (isAiLoading) {
                                    CircularProgressIndicator(color = sonicColors.neonPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                }
                            }
                        }

                        AiStatusNoticeBanner(notice = aiStatusNotice)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            aiMoods.forEach { mood ->
                                FilterChip(
                                    selected = selectedAiMood == mood,
                                    onClick = {
                                        selectedAiMood = mood
                                        onLoadAiMood(mood)
                                    },
                                    label = { Text(mood) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = sonicColors.neonPrimary.copy(alpha = 0.22f),
                                        selectedLabelColor = sonicColors.neonPrimary
                                    ),
                                    modifier = Modifier.testTag("home_ai_mood_${mood.lowercase().replace(" ", "_")}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = aiPromptText,
                                onValueChange = { aiPromptText = it },
                                placeholder = { Text("Ask AI DJ for a mix (e.g. Telugu evening)…") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_ai_prompt_input")
                            )
                            Button(
                                onClick = {
                                    if (aiPromptText.isNotBlank()) {
                                        onGenerateAiMix(aiPromptText)
                                        aiPromptText = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonSecondary),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("home_ai_generate_button")
                            ) {
                                Text("Mix", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }

                        aiInsight?.let { insight ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = sonicColors.neonPrimary.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(insight.headline, style = MaterialTheme.typography.titleMedium, color = sonicColors.neonPrimary, fontWeight = FontWeight.Bold)
                                    Text(insight.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }

                        aiSuggestions.forEach { suggestion ->
                            AiDjSuggestionCard(
                                suggestion = suggestion,
                                onPlaySuggestion = { onPlayAiSuggestion(suggestion) }
                            )
                        }
                    }
                }
            }

            // 12. Active Playlist Chips + Up Next Queue
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Active Playlist", style = MaterialTheme.typography.titleLarge)
                        if (settings.queueLocked) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Lock, contentDescription = "Queue locked", tint = sonicColors.neonPrimary, modifier = Modifier.size(15.dp))
                                Text("Queue Locked", style = MaterialTheme.typography.labelSmall, color = sonicColors.neonPrimary)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        playlists.forEach { playlist ->
                            val selected = playlist.id == playback.activePlaylistId
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) sonicColors.neonPrimary.copy(alpha = 0.22f) else sonicColors.cardGlass,
                                border = BorderStroke(1.dp, if (selected) sonicColors.neonPrimary else sonicColors.cardBorder),
                                modifier = Modifier
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .testTag("home_playlist_chip_${playlist.id}")
                                    .clickable { onSelectPlaylist(playlist.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = playlist.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${playlist.songs.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sonicColors.neonGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (playback.isSearchQueueActive) {
                        "YouTube Search Queue (${songs.size} songs)"
                    } else {
                        "Up Next Queue (${songs.size} tracks)"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (songs.isEmpty()) {
                item {
                    SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "This playlist is empty. Tap Search above or open Playlists to add tracks.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(songs, key = { idx, item -> "${item.id}_${item.youtubeVideoId}_$idx" }) { index, item ->
                    val isCurrent = index == playback.currentSongIndex
                    SonicGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_queue_item_$index"),
                        highlightBorder = isCurrent,
                        onClick = { onPlayQueueItem(index) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCurrent) sonicColors.neonPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(24.dp)
                            )
                            SongArtworkBox(song = item, playlistArtKey = activePlaylist?.artKey ?: "theatre", size = 46.dp, cornerRadius = 10.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isCurrent) sonicColors.neonSecondary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.artist} • ${if (item.youtubeVideoId != null) "YouTube" else "Manual"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
}

@Composable
private fun LoopModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val sonicColors = LocalSonicColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.24f) else sonicColors.cardGlass.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, if (selected) accent else sonicColors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) accent else Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LoopVideoRecommendationCard(
    card: MoodVideoCard,
    onPlay: () -> Unit,
    onSave: () -> Unit
) {
    val sonicColors = LocalSonicColors.current
    SonicGlassCard(
        onClick = onPlay,
        highlightBorder = card.isLiveSearchResolved,
        modifier = Modifier
            .width(196.dp)
            .testTag("mood_card_${card.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            ) {
                YouTubeThumbnailImage(
                    videoId = card.videoId,
                    preferredUrl = card.thumbnailUrl,
                    fallbackRes = R.drawable.img_album_theatre,
                    contentDescription = card.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.58f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.58f)
                            )
                        )
                )

                // Top-left VIDEO badge (matching Image 1 & 2)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    border = BorderStroke(0.8.dp, sonicColors.neonSecondary.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "VIDEO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Top-right Language Tag (Telugu / Hindi / English)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = sonicColors.neonPrimary.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = card.language,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Bottom-left YouTube Duration Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = TimeFormatters.formatSeconds(card.durationSeconds),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Bottom-right Glowing Play Circle Button
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(sonicColors.neonPrimary, sonicColors.neonSecondary)))
                        .border(1.2.dp, Color.White.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play ${card.title}", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = card.artist,
                        style = MaterialTheme.typography.labelSmall,
                        color = sonicColors.neonSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onSave,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Add to Playlist", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun CompactSmartControlTile(
    title: String,
    statusText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) accentColor.copy(alpha = 0.22f) else sonicColors.cardGlass.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, if (isActive) accentColor else sonicColors.cardBorder),
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isActive) accentColor else Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NeonPrimaryTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        modifier = modifier.height(74.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradientColors.map { it.copy(alpha = 0.34f) }))
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
