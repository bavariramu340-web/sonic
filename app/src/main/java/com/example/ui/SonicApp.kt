package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.testTag
import com.example.model.AppThemeStyle
import com.example.model.DjPreset
import com.example.model.MoodVideoCard
import com.example.model.PlaybackSourceType
import com.example.model.VoiceRecognitionStatus
import com.example.ui.components.AddToPlaylistPickerSheet
import com.example.ui.components.CarModeHudOverlay
import com.example.ui.components.DjEqualizerModalSheet
import com.example.ui.components.HomeTheatreAudioModalSheet
import com.example.ui.components.LyricsAndTrackGuideModalSheet
import com.example.ui.components.NeonDockItem
import com.example.ui.components.NeonFloatingBottomDock
import com.example.ui.components.NeonTabletSidebar
import com.example.ui.components.PersistentNeonMiniPlayer
import com.example.ui.components.SleepTimerModalSheet
import com.example.ui.components.WeeklyInsightsModalSheet
import com.example.ui.player.YouTubePlayerHost
import com.example.ui.player.YouTubeSyncEffect
import com.example.ui.player.YouTubeWebViewController
import com.example.ui.screens.AudioOnlyBlackoutOverlay
import com.example.ui.screens.BathModeScreen
import com.example.ui.screens.CinemaFullScreenPlayerOverlay
import com.example.ui.screens.CommandsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.SonicHomeTheme
import com.example.ui.theme.StatusError
import com.example.ui.theme.TheatreBeatAmbientBackdrop
import com.example.ui.theme.computeSongBeatTempoBpm

private val neonDockDestinations = listOf(
    NeonDockItem(SonicRoutes.HOME, "Home", Icons.Filled.Home, "nav_home"),
    NeonDockItem(SonicRoutes.PLAYLISTS, "Playlists", Icons.AutoMirrored.Filled.QueueMusic, "nav_playlists"),
    NeonDockItem(SonicRoutes.NOW_PLAYING, "Music", Icons.Filled.GraphicEq, "nav_now_playing"),
    NeonDockItem(SonicRoutes.SETTINGS, "Settings", Icons.Filled.Settings, "nav_settings")
)

@Composable
fun SonicApp(viewModel: SonicViewModel = viewModel()) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val playback by viewModel.playback.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val djMixerState by viewModel.djMixerState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val searchError by viewModel.searchError.collectAsStateWithLifecycle()
    val assistantHistory by viewModel.assistantHistory.collectAsStateWithLifecycle()
    val customCommands by viewModel.customCommands.collectAsStateWithLifecycle()
    val aiSuggestions by viewModel.aiSuggestions.collectAsStateWithLifecycle()
    val aiInsight by viewModel.aiInsight.collectAsStateWithLifecycle()
    val aiEqRecommendation by viewModel.aiEqRecommendation.collectAsStateWithLifecycle()
    val showDjEqualizerSheet by viewModel.showDjEqualizerSheet.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val recommendedCards by viewModel.recommendedMoodCards.collectAsStateWithLifecycle()
    val continueCards by viewModel.continueListeningCards.collectAsStateWithLifecycle()
    val isMoodFeedLoading by viewModel.isMoodFeedLoading.collectAsStateWithLifecycle()
    val favoriteSongKeys by viewModel.favoriteSongKeys.collectAsStateWithLifecycle()
    val offlineSavedKeys by viewModel.offlineSavedKeys.collectAsStateWithLifecycle()
    val weeklyStats by viewModel.weeklyStats.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val activity = context as? Activity
    val configuration = LocalConfiguration.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAudioSheet by remember { mutableStateOf(false) }
    var showWeeklyInsightsSheet by remember { mutableStateOf(false) }
    var showLyricsSheet by remember { mutableStateOf(false) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var showPlaylistPickerSheet by remember { mutableStateOf(false) }
    var showCloseAppDialog by remember { mutableStateOf(false) }
    var pendingCardToSave by remember { mutableStateOf<MoodVideoCard?>(null) }
    var autoFullscreenFromRotation by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onMicPermissionResult(granted)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val ensureBackgroundNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Request notification permission once when background playback starts so lock-screen media popup displays
    LaunchedEffect(playback.isPlaying, settings.backgroundAudioEnabled) {
        if (playback.isPlaying && settings.backgroundAudioEnabled) {
            ensureBackgroundNotificationPermission()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: SonicRoutes.HOME

    var suppressedAutoLandscape by remember { mutableStateOf(false) }
    var restoreUnspecifiedOnPortrait by remember { mutableStateOf(false) }

    // Automatic rotation -> Full-Screen YouTube Cinema Video
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isYouTubeActive = playback.currentSong?.sourceType == PlaybackSourceType.YOUTUBE
    LaunchedEffect(isLandscape, isYouTubeActive, playback.isBathMode, playback.isAudioOnlyMode, playback.isCarMode, suppressedAutoLandscape) {
        if (!isLandscape) {
            suppressedAutoLandscape = false
            if (restoreUnspecifiedOnPortrait) {
                kotlinx.coroutines.delay(500L)
                restoreUnspecifiedOnPortrait = false
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            if (autoFullscreenFromRotation) {
                autoFullscreenFromRotation = false
                viewModel.exitFullScreenMode()
            }
        } else if (isLandscape && isYouTubeActive && !suppressedAutoLandscape && !playback.isBathMode && !playback.isAudioOnlyMode && !playback.isCarMode) {
            if (!playback.isFullScreenMode) {
                autoFullscreenFromRotation = true
                viewModel.setFullScreenMode(true)
            }
        }
    }

    val exitFullScreenAndRestoreOrientation: () -> Unit = {
        autoFullscreenFromRotation = false
        if (isLandscape) {
            suppressedAutoLandscape = true
            restoreUnspecifiedOnPortrait = true
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        viewModel.exitFullScreenMode()
    }

    val toggleRotateFullScreen: () -> Unit = {
        if (isLandscape) {
            autoFullscreenFromRotation = false
            suppressedAutoLandscape = true
            restoreUnspecifiedOnPortrait = true
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            viewModel.exitFullScreenMode()
        } else {
            autoFullscreenFromRotation = false
            suppressedAutoLandscape = false
            restoreUnspecifiedOnPortrait = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            viewModel.setFullScreenMode(true)
        }
    }

    // Keep screen awake ONLY when user enabled it or in Bath Mode (never force awake in Audio-Only Pocket Mode)
    val shouldKeepAwake = (settings.keepScreenAwake || playback.isBathMode) && !playback.isAudioOnlyMode
    DisposableEffect(context, shouldKeepAwake) {
        val window = (context as? Activity)?.window
        if (shouldKeepAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val activePlaylist = remember(playlists, playback.activePlaylistId) {
        playlists.firstOrNull { it.id == playback.activePlaylistId } ?: playlists.firstOrNull()
    }

    val activeVideoId = playback.currentSong?.youtubeVideoId.orEmpty()
    val youtubeController = remember(viewModel.youtubeBridge) {
        YouTubeWebViewController(viewModel.youtubeBridge)
    }

    DisposableEffect(youtubeController) {
        onDispose {
            youtubeController.destroy()
        }
    }

    if (activeVideoId.isNotBlank()) {
        YouTubeSyncEffect(
            videoId = activeVideoId,
            shouldPlay = playback.isPlaying,
            playbackSpeed = playback.playbackSpeed,
            backgroundAudioAllowed = settings.backgroundAudioEnabled,
            controller = youtubeController,
            onPlayerReady = viewModel::onYouTubeReady,
            onStateChanged = viewModel::onYouTubeStateChanged,
            onProgress = viewModel::onYouTubeProgress,
            onAdStateChanged = viewModel::onYouTubeAdStateChanged,
            onPlayerError = viewModel::onYouTubeError,
            onFullScreenRequest = { enter ->
                if (enter) {
                    viewModel.setFullScreenMode(true)
                } else {
                    exitFullScreenAndRestoreOrientation()
                }
            }
        )
    }

    val handleMicClick: () -> Unit = {
        if (voiceState.status == VoiceRecognitionStatus.LISTENING) {
            viewModel.stopVoiceListening()
        } else {
            viewModel.startVoiceListening()
        }
    }

    val requestMicPermission: () -> Unit = {
        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    val navigateToRoute: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val beatTempoBpm = remember(
        playback.currentSong?.title,
        djMixerState.selectedPreset,
        djMixerState.bassLevel,
        djMixerState.bgmLevel
    ) {
        computeSongBeatTempoBpm(
            songTitle = playback.currentSong?.title,
            djPreset = djMixerState.selectedPreset,
            bassLevel = djMixerState.bassLevel,
            bgmLevel = djMixerState.bgmLevel
        )
    }
    val beatIntensity = remember(
        djMixerState.bassLevel,
        djMixerState.bgmLevel,
        audioState.volumePercent,
        audioState.isMuted
    ) {
        if (audioState.isMuted || audioState.volumePercent == 0) {
            0.3f
        } else {
            ((djMixerState.bassLevel + djMixerState.bgmLevel) / 200f * 0.65f + (audioState.volumePercent / 100f) * 0.35f)
                .coerceIn(0.25f, 1f)
        }
    }

    SonicHomeTheme(
        themeStyle = settings.themeStyle,
        isPlaying = playback.isPlaying,
        beatTempoBpm = beatTempoBpm,
        beatIntensity = beatIntensity
    ) {
        val sonicColors = LocalSonicColors.current

        Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val hideChromeForOverlay = playback.isFullScreenMode || playback.isBathMode || playback.isAudioOnlyMode || playback.isCarMode
                val useSidebar = maxWidth >= 840.dp && !hideChromeForOverlay

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useSidebar) {
                        NeonTabletSidebar(
                            currentRoute = currentRoute,
                            playback = playback,
                            voiceState = voiceState,
                            onNavigate = navigateToRoute,
                            onMicClick = handleMicClick,
                            onRequestMicPermission = requestMicPermission
                        )
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = sonicColors.voidBackground,
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier.padding(
                                    bottom = if (!useSidebar && !hideChromeForOverlay) 148.dp else 16.dp
                                )
                            )
                        },
                        contentWindowInsets = WindowInsets(0, 0, 0, 0)
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .background(sonicColors.voidBackground)
                                .statusBarsPadding()
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = SonicRoutes.HOME,
                                enterTransition = { EnterTransition.None },
                                exitTransition = { ExitTransition.None },
                                popEnterTransition = { EnterTransition.None },
                                popExitTransition = { ExitTransition.None },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable(SonicRoutes.HOME) {
                                    HomeScreen(
                                        playback = playback,
                                        playlists = playlists,
                                        activePlaylist = activePlaylist,
                                        recentlyPlayed = recentlyPlayed,
                                        recommendedCards = recommendedCards,
                                        continueCards = continueCards,
                                        isMoodFeedLoading = isMoodFeedLoading,
                                        settings = settings,
                                        audioState = audioState,
                                        djState = djMixerState,
                                        voiceState = voiceState,
                                        aiStatusNotice = viewModel.aiStatusNotice,
                                        aiSuggestions = aiSuggestions,
                                        aiInsight = aiInsight,
                                        isAiLoading = isAiLoading,
                                        youtubeStageSlot = {
                                            if (activeVideoId.isNotBlank()) {
                                                YouTubePlayerHost(
                                                    hostId = "home_stage",
                                                    isFallbackHost = false,
                                                    videoId = activeVideoId,
                                                    shouldPlay = playback.isPlaying,
                                                    controller = youtubeController,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        },
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onPrevious = { viewModel.previousSong() },
                                        onNext = { viewModel.nextSong() },
                                        onSeek = viewModel::seekTo,
                                        onToggleShuffle = viewModel::toggleShuffle,
                                        onCycleRepeat = { viewModel.cycleRepeatMode() },
                                        onToggleAutoNext = { viewModel.setAutoNextEnabled(!settings.autoNextEnabled) },
                                        onVolumeChange = viewModel.audioRoutingManager::setVolumePercent,
                                        onToggleMute = { viewModel.audioRoutingManager.toggleMute() },
                                        onSelectPlaylist = { id -> viewModel.selectPlaylist(id, autoPlay = false) },
                                        onPlayQueueItem = viewModel::playActiveQueueAt,
                                        onPlayRecentSong = viewModel::playRecentSong,
                                        onSaveCurrentToPlaylist = {
                                            pendingCardToSave = null
                                            showPlaylistPickerSheet = true
                                        },
                                        onOpenInYouTube = viewModel::openSongInYouTubeApp,
                                        onOpenYouTubeApp = viewModel::openYouTubeApp,
                                        onEnterBathMode = viewModel::enterBathMode,
                                        onToggleFullScreen = viewModel::toggleFullScreenMode,
                                        onRotateScreen = toggleRotateFullScreen,
                                        onEnterAudioOnly = {
                                            ensureBackgroundNotificationPermission()
                                            viewModel.enterAudioOnlyMode()
                                        },
                                        onOpenDjEqualizer = viewModel::openDjEqualizer,
                                        onActivateFullBass = { viewModel.selectDjPreset(DjPreset.FULL_BASS) },
                                        onCycleTheme = viewModel::cycleThemeStyle,
                                        onRunAiAutoTune = { viewModel.runAiAutoTuneEq() },
                                        onOpenAudioSheet = { showAudioSheet = true },
                                        onOpenNowPlaying = { navigateToRoute(SonicRoutes.NOW_PLAYING) },
                                        onOpenPlaylists = { navigateToRoute(SonicRoutes.PLAYLISTS) },
                                        onOpenSearch = { navigateToRoute(SonicRoutes.SEARCH) },
                                        onOpenCommands = { navigateToRoute(SonicRoutes.COMMANDS) },
                                        onOpenSettings = { navigateToRoute(SonicRoutes.SETTINGS) },
                                        onSelectMood = { mood -> viewModel.selectHomeMood(mood) },
                                        onToggleNightRelax = viewModel::toggleNightRelax,
                                        onOpenWeeklyInsights = { showWeeklyInsightsSheet = true },
                                        onRefreshMoodFeed = viewModel::refreshMoodRecommendations,
                                        onPlayMoodCard = { card ->
                                            viewModel.playCuratedMoodCard(card)
                                            navigateToRoute(SonicRoutes.NOW_PLAYING)
                                        },
                                        onSaveMoodCardToPlaylist = { card ->
                                            pendingCardToSave = card
                                            showPlaylistPickerSheet = true
                                        },
                                        onMicClick = handleMicClick,
                                        onRequestMicPermission = requestMicPermission,
                                        onSubmitTextCommand = viewModel::executeVoiceTranscript,
                                        onLoadAiMood = viewModel::loadAiMoodRecommendations,
                                        onGenerateAiMix = viewModel::generateAiMixIdea,
                                        onPlayAiSuggestion = viewModel::playAiSuggestion,
                                        isYouTubePlayerReady = youtubeController.isPlayerReady
                                    )
                                }

                                composable(SonicRoutes.PLAYLISTS) {
                                    PlaylistsScreen(
                                        playlists = playlists,
                                        playback = playback,
                                        settings = settings,
                                        onSelectPlaylist = viewModel::selectPlaylist,
                                        onCreatePlaylist = viewModel::createPlaylist,
                                        onDeletePlaylist = viewModel::deletePlaylist,
                                        onAddYouTubeSong = viewModel::addYouTubeSong,
                                        onAddManualSong = viewModel::addManualSong,
                                        onEditSongTitle = viewModel::updateSongTitle,
                                        onRemoveSong = viewModel::removeSong,
                                        onMoveSongUp = viewModel::moveSongUp,
                                        onMoveSongDown = viewModel::moveSongDown,
                                        onPlaySongAt = viewModel::playSongAt,
                                        onOpenInYouTube = viewModel::openSongInYouTubeApp,
                                        onToggleAutoNext = { viewModel.setAutoNextEnabled(!settings.autoNextEnabled) },
                                        onToggleShuffle = viewModel::toggleShuffle,
                                        onCycleRepeat = { viewModel.cycleRepeatMode() },
                                        onToggleQueueLock = viewModel::toggleQueueLock,
                                        onOpenSearch = { navigateToRoute(SonicRoutes.SEARCH) },
                                        onNavigateBack = { navigateToRoute(SonicRoutes.HOME) },
                                        modifier = Modifier.padding(bottom = if (!useSidebar) 152.dp else 0.dp)
                                    )
                                }

                                composable(SonicRoutes.NOW_PLAYING) {
                                    val currentSong = playback.currentSong
                                    val currentKey = currentSong?.let(viewModel::songIdentityKey).orEmpty()
                                    NowPlayingScreen(
                                        playback = playback,
                                        activePlaylist = activePlaylist,
                                        settings = settings,
                                        audioState = audioState,
                                        djState = djMixerState,
                                        voiceState = voiceState,
                                        isFavorite = currentKey.isNotBlank() && currentKey in favoriteSongKeys,
                                        isOfflineSaved = currentKey.isNotBlank() && currentKey in offlineSavedKeys,
                                        youtubeStageSlot = {
                                            if (activeVideoId.isNotBlank()) {
                                                YouTubePlayerHost(
                                                    hostId = "now_playing_stage",
                                                    isFallbackHost = false,
                                                    videoId = activeVideoId,
                                                    shouldPlay = playback.isPlaying,
                                                    controller = youtubeController,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        },
                                        onNavigateBack = { navigateToRoute(SonicRoutes.HOME) },
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onPrevious = { viewModel.previousSong() },
                                        onNext = { viewModel.nextSong() },
                                        onStopPlayback = viewModel::stopPlayback,
                                        onSeek = viewModel::seekTo,
                                        onToggleShuffle = viewModel::toggleShuffle,
                                        onCycleRepeat = { viewModel.cycleRepeatMode() },
                                        onCycleSpeed = viewModel::cyclePlaybackSpeed,
                                        onVolumeChange = viewModel.audioRoutingManager::setVolumePercent,
                                        onToggleMute = { viewModel.audioRoutingManager.toggleMute() },
                                        onToggleFavorite = viewModel::toggleFavoriteCurrentSong,
                                        onSaveOfflineCue = viewModel::saveOfflineCueCurrentSong,
                                        onShareSong = viewModel::shareCurrentSong,
                                        onPlayQueueItem = viewModel::playActiveQueueAt,
                                        onOpenPlaylistPicker = {
                                            pendingCardToSave = null
                                            showPlaylistPickerSheet = true
                                        },
                                        onOpenInYouTube = viewModel::openSongInYouTubeApp,
                                        onOpenSearch = { navigateToRoute(SonicRoutes.SEARCH) },
                                        onEnterBathMode = viewModel::enterBathMode,
                                        onEnterCarMode = viewModel::enterCarMode,
                                        onToggleFullScreen = viewModel::toggleFullScreenMode,
                                        onRotateScreen = toggleRotateFullScreen,
                                        onEnterAudioOnly = {
                                            ensureBackgroundNotificationPermission()
                                            viewModel.enterAudioOnlyMode()
                                        },
                                        onOpenDjEqualizer = viewModel::openDjEqualizer,
                                        onRunAiAutoTune = { viewModel.runAiAutoTuneEq() },
                                        onOpenAudioSheet = { showAudioSheet = true },
                                        onOpenLyrics = { showLyricsSheet = true },
                                        onOpenSleepTimer = { showSleepTimerSheet = true },
                                        isYouTubePlayerReady = youtubeController.isPlayerReady
                                    )
                                }

                                composable(SonicRoutes.SEARCH) {
                                    SearchScreen(
                                        searchQuery = searchQuery,
                                        searchResults = searchResults,
                                        isSearching = isSearching,
                                        searchError = searchError,
                                        playlists = playlists,
                                        onQueryChange = viewModel::updateSearchQuery,
                                        onSearch = { q -> viewModel.searchYouTube(q, autoPlayFirst = false) },
                                        onPlayResult = { result ->
                                            viewModel.playYouTubeSearchResult(result)
                                            navigateToRoute(SonicRoutes.NOW_PLAYING)
                                        },
                                        onPlayAllResults = {
                                            viewModel.playYouTubeSearchQueue(searchResults, startIndex = 0, queryLabel = searchQuery)
                                            navigateToRoute(SonicRoutes.NOW_PLAYING)
                                        },
                                        onAddResultToPlaylist = viewModel::addSearchResultToPlaylist,
                                        onOpenYouTubeApp = viewModel::openYouTubeApp,
                                        onNavigateBack = {
                                            if (!navController.popBackStack()) navigateToRoute(SonicRoutes.HOME)
                                        },
                                        modifier = Modifier.padding(bottom = if (!useSidebar) 152.dp else 0.dp)
                                    )
                                }

                                composable(SonicRoutes.COMMANDS) {
                                    CommandsScreen(
                                        voiceState = voiceState,
                                        assistantHistory = assistantHistory,
                                        customCommands = customCommands,
                                        aiStatusNotice = viewModel.aiStatusNotice,
                                        aiSuggestions = aiSuggestions,
                                        aiInsight = aiInsight,
                                        isAiLoading = isAiLoading,
                                        onMicClick = handleMicClick,
                                        onRequestMicPermission = requestMicPermission,
                                        onSubmitTextCommand = viewModel::executeVoiceTranscript,
                                        onRunCommand = viewModel::runCommandDefinition,
                                        onAddCustomCommand = viewModel::addCustomVoiceCommand,
                                        onDeleteCustomCommand = viewModel::deleteCustomVoiceCommand,
                                        onLoadAiMood = viewModel::loadAiMoodRecommendations,
                                        onGenerateAiMix = viewModel::generateAiMixIdea,
                                        onPlayAiSuggestion = viewModel::playAiSuggestion,
                                        onNavigateBack = { navigateToRoute(SonicRoutes.HOME) },
                                        modifier = Modifier.padding(bottom = if (!useSidebar) 152.dp else 0.dp)
                                    )
                                }

                                composable(SonicRoutes.SETTINGS) {
                                    SettingsScreen(
                                        settings = settings,
                                        playback = playback,
                                        playlists = playlists,
                                        audioState = audioState,
                                        djState = djMixerState,
                                        voiceState = voiceState,
                                        onVoiceLanguageChange = viewModel::setVoiceLanguage,
                                        onVoiceResponsesToggle = viewModel::setVoiceResponsesEnabled,
                                        onAutoNextToggle = viewModel::setAutoNextEnabled,
                                        onShuffleToggle = viewModel::setShuffleEnabled,
                                        onRepeatModeChange = viewModel::setRepeatMode,
                                        onDefaultPlaylistChange = viewModel::setDefaultPlaylistId,
                                        onSleepTimerChange = viewModel::setSleepTimerMinutes,
                                        onThemeStyleChange = viewModel::setThemeStyle,
                                        onKeepScreenAwakeToggle = viewModel::setKeepScreenAwake,
                                        onBackgroundAudioToggle = { enabled ->
                                            if (enabled) ensureBackgroundNotificationPermission()
                                            viewModel.setBackgroundAudioEnabled(enabled)
                                        },
                                        onOpenDjEqualizer = viewModel::openDjEqualizer,
                                        onRequestMicPermission = requestMicPermission,
                                        onOpenBluetoothSettings = { viewModel.audioRoutingManager.openBluetoothSettings() },
                                        onOpenCastSettings = { viewModel.audioRoutingManager.openCastSettings() },
                                        onOpenAudioPanel = { viewModel.audioRoutingManager.openSystemAudioOutputPanel() },
                                        onOpenAppSettings = {
                                            val intent = Intent(
                                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", context.packageName, null)
                                            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                            context.startActivity(intent)
                                        },
                                        onOpenCommands = { navigateToRoute(SonicRoutes.COMMANDS) },
                                        onNavigateBack = { navigateToRoute(SonicRoutes.HOME) },
                                        modifier = Modifier.padding(bottom = if (!useSidebar) 152.dp else 0.dp)
                                    )
                                }
                            }

                            TheatreBeatAmbientBackdrop(
                                enabled = settings.themeStyle == AppThemeStyle.BEAT_THEATRE,
                                isPlaying = playback.isPlaying,
                                tempoBpm = beatTempoBpm,
                                intensity = beatIntensity
                            )

                            // Floating Neon Bottom Stack: Persistent Mini-Player (on Home & tabs) + Curved Neon Dock
                            if (!useSidebar && !hideChromeForOverlay) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    val showMiniPlayer = currentRoute != SonicRoutes.NOW_PLAYING &&
                                        playback.currentSong != null
                                    if (showMiniPlayer) {
                                        PersistentNeonMiniPlayer(
                                            playback = playback,
                                            audioState = audioState,
                                            onTogglePlayPause = viewModel::togglePlayPause,
                                            onPrevious = { viewModel.previousSong() },
                                            onNext = { viewModel.nextSong() },
                                            onStopPlayback = viewModel::stopPlayback,
                                            onOpenNowPlaying = { navigateToRoute(SonicRoutes.NOW_PLAYING) }
                                        )
                                        Spacer(Modifier.height(4.dp))
                                    }

                                    NeonFloatingBottomDock(
                                        items = neonDockDestinations,
                                        currentRoute = currentRoute,
                                        isListening = voiceState.status == VoiceRecognitionStatus.LISTENING,
                                        onNavigate = navigateToRoute,
                                        onCenterRoboClick = { navigateToRoute(SonicRoutes.COMMANDS) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // YouTube-Style Cinema Full-Screen Overlay (Portrait & Landscape Full Video)
            // Mounted immediately without fadeOut linger so WebView returns cleanly to underlying stage on Close.
            if (playback.isFullScreenMode && !playback.isBathMode && !playback.isAudioOnlyMode && !playback.isCarMode) {
                CinemaFullScreenPlayerOverlay(
                    playback = playback,
                    audioState = audioState,
                    voiceState = voiceState,
                    djState = djMixerState,
                    youtubeStageSlot = {
                        if (activeVideoId.isNotBlank()) {
                            YouTubePlayerHost(
                                hostId = "cinema_fullscreen_stage",
                                isFallbackHost = false,
                                videoId = activeVideoId,
                                shouldPlay = playback.isPlaying,
                                controller = youtubeController,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    },
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onPrevious = { viewModel.previousSong() },
                    onNext = { viewModel.nextSong() },
                    onSeek = viewModel::seekTo,
                    onVolumeChange = viewModel.audioRoutingManager::setVolumePercent,
                    onToggleMute = { viewModel.audioRoutingManager.toggleMute() },
                    onMicClick = handleMicClick,
                    onRequestMicPermission = requestMicPermission,
                    onOpenDjEqualizer = viewModel::openDjEqualizer,
                    onRunAiAutoTune = { viewModel.runAiAutoTuneEq() },
                    onEnableAudioOnly = {
                        ensureBackgroundNotificationPermission()
                        viewModel.enterAudioOnlyMode()
                    },
                    onRotateScreen = toggleRotateFullScreen,
                    onExitFullScreen = exitFullScreenAndRestoreOrientation
                )
            }

            // Car Mode HUD Full-Screen Overlay
            AnimatedVisibility(
                visible = playback.isCarMode && !playback.isBathMode && !playback.isAudioOnlyMode,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                CarModeHudOverlay(
                    playback = playback,
                    audioState = audioState,
                    voiceState = voiceState,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onPrevious = { viewModel.previousSong() },
                    onNext = { viewModel.nextSong() },
                    onStop = viewModel::stopPlayback,
                    onMicClick = handleMicClick,
                    onRequestMicPermission = requestMicPermission,
                    onExitCarMode = viewModel::exitCarMode
                )
            }

            // Audio-Only / Screen-Off Pocket Blackout Mode Overlay
            AnimatedVisibility(
                visible = playback.isAudioOnlyMode && !playback.isBathMode,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                AudioOnlyBlackoutOverlay(
                    playback = playback,
                    audioState = audioState,
                    voiceState = voiceState,
                    djState = djMixerState,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onPrevious = { viewModel.previousSong() },
                    onNext = { viewModel.nextSong() },
                    onMicClick = handleMicClick,
                    onRequestMicPermission = requestMicPermission,
                    onOpenDjEqualizer = viewModel::openDjEqualizer,
                    onExitAudioOnly = viewModel::exitAudioOnlyMode
                )
            }

            // Special Bath Mode Full-Screen Overlay (mounted immediately when active)
            if (playback.isBathMode) {
                BathModeScreen(
                    playback = playback,
                    activePlaylist = activePlaylist,
                    audioState = audioState,
                    voiceState = voiceState,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onPrevious = { viewModel.previousSong() },
                    onNext = { viewModel.nextSong() },
                    onMicClick = handleMicClick,
                    onRequestMicPermission = requestMicPermission,
                    onExitBathMode = viewModel::exitBathMode
                )
            }

            if (showAudioSheet) {
                HomeTheatreAudioModalSheet(
                    audioState = audioState,
                    onDismiss = { showAudioSheet = false },
                    onVolumeChange = viewModel.audioRoutingManager::setVolumePercent,
                    onToggleMute = { viewModel.audioRoutingManager.toggleMute() },
                    onOpenBluetooth = { viewModel.audioRoutingManager.openBluetoothSettings() },
                    onOpenCast = { viewModel.audioRoutingManager.openCastSettings() },
                    onOpenAudioPanel = { viewModel.audioRoutingManager.openSystemAudioOutputPanel() },
                    onRefreshDevices = { viewModel.audioRoutingManager.refreshState() }
                )
            }

            if (showDjEqualizerSheet) {
                DjEqualizerModalSheet(
                    djState = djMixerState,
                    currentSongTitle = playback.currentSong?.title,
                    aiAutoEqEnabled = settings.aiAutoEqEnabled,
                    aiStatusNotice = viewModel.aiStatusNotice,
                    aiEqRecommendation = aiEqRecommendation,
                    onDismiss = viewModel::dismissDjEqualizer,
                    onToggleEnabled = viewModel::setDjEqEnabled,
                    onToggleAiAutoEq = viewModel::setAiAutoEqEnabled,
                    onSelectPreset = viewModel::selectDjPreset,
                    onUpdateLevels = viewModel::updateDjLevels,
                    onRunAiAutoTune = { viewModel.runAiAutoTuneEq() }
                )
            }

            if (showWeeklyInsightsSheet) {
                WeeklyInsightsModalSheet(
                    stats = weeklyStats,
                    nightRelaxEnabled = playback.nightRelaxEnabled,
                    onToggleNightRelax = viewModel::toggleNightRelax,
                    onOpenDjEqualizer = viewModel::openDjEqualizer,
                    onDismiss = { showWeeklyInsightsSheet = false }
                )
            }

            if (showLyricsSheet) {
                LyricsAndTrackGuideModalSheet(
                    song = playback.currentSong,
                    djState = djMixerState,
                    playback = playback,
                    onSearchLyricsOnline = viewModel::searchLyricsOnline,
                    onRunAiAutoTune = { viewModel.runAiAutoTuneEq() },
                    onDismiss = { showLyricsSheet = false }
                )
            }

            if (showSleepTimerSheet) {
                SleepTimerModalSheet(
                    remainingSeconds = playback.sleepTimerRemainingSeconds,
                    onSelectMinutes = viewModel::setSleepTimerMinutes,
                    onDismiss = { showSleepTimerSheet = false }
                )
            }

            if (showPlaylistPickerSheet) {
                val targetTitle = pendingCardToSave?.title ?: playback.currentSong?.title ?: "Selected Song"
                AddToPlaylistPickerSheet(
                    songTitle = targetTitle,
                    playlists = playlists,
                    onSelectPlaylist = { playlistId ->
                        val card = pendingCardToSave
                        if (card != null) {
                            viewModel.saveCuratedCardToPlaylist(card, playlistId)
                        } else {
                            viewModel.addCurrentSongToActivePlaylist(playlistId)
                        }
                        pendingCardToSave = null
                    },
                    onDismiss = {
                        pendingCardToSave = null
                        showPlaylistPickerSheet = false
                    }
                )
            }

            // Permanent fallback host keeps WebView attached to Window across LazyColumn scroll,
            // route changes, and Bath Mode without forcing a startup reparent before Home mounts.
            if (activeVideoId.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .size(1.dp)
                        .alpha(0.01f)
                ) {
                    YouTubePlayerHost(
                        hostId = "fallback_root",
                        isFallbackHost = true,
                        videoId = activeVideoId,
                        shouldPlay = playback.isPlaying,
                        controller = youtubeController,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            BackHandler(enabled = true) {
                when {
                    showCloseAppDialog -> showCloseAppDialog = false
                    showPlaylistPickerSheet -> {
                        pendingCardToSave = null
                        showPlaylistPickerSheet = false
                    }
                    showSleepTimerSheet -> showSleepTimerSheet = false
                    showLyricsSheet -> showLyricsSheet = false
                    showWeeklyInsightsSheet -> showWeeklyInsightsSheet = false
                    showAudioSheet -> showAudioSheet = false
                    showDjEqualizerSheet -> viewModel.dismissDjEqualizer()
                    playback.isFullScreenMode -> exitFullScreenAndRestoreOrientation()
                    playback.isBathMode -> viewModel.exitBathMode()
                    playback.isAudioOnlyMode -> viewModel.exitAudioOnlyMode()
                    playback.isCarMode -> viewModel.exitCarMode()
                    currentRoute != SonicRoutes.HOME -> navigateToRoute(SonicRoutes.HOME)
                    else -> showCloseAppDialog = true
                }
            }

            if (showCloseAppDialog) {
                AlertDialog(
                    onDismissRequest = { showCloseAppDialog = false },
                    containerColor = sonicColors.cardGlass,
                    title = {
                        Text(
                            text = "Close AURASONIC?",
                            color = androidx.compose.ui.graphics.Color.White
                        )
                    },
                    text = {
                        Text(
                            text = if (playback.isPlaying) {
                                "Music is currently playing. Stay inside the app, minimize to keep audio playing, or stop playback and close."
                            } else {
                                "Choose whether to stay inside AURASONIC, minimize to background, or close the app."
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { showCloseAppDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                            modifier = Modifier.testTag("close_dialog_keep_playing")
                        ) {
                            Text("Keep Playing")
                        }
                    },
                    dismissButton = {
                        Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = {
                                    showCloseAppDialog = false
                                    activity?.moveTaskToBack(true)
                                },
                                modifier = Modifier.testTag("close_dialog_minimize")
                            ) {
                                Text("Background", color = sonicColors.neonSecondary)
                            }
                            TextButton(
                                onClick = {
                                    showCloseAppDialog = false
                                    viewModel.stopPlayback()
                                    activity?.finish()
                                },
                                modifier = Modifier.testTag("close_dialog_exit")
                            ) {
                                Text("Close App", color = StatusError)
                            }
                        }
                    }
                )
            }
        }
    }
}
