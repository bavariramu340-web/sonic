package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiAssistantInsight
import com.example.ai.AiDjEqRecommendation
import com.example.ai.AiMoodMixSuggestion
import com.example.ai.AiRepository
import com.example.ai.SampleAiRepository
import com.example.data.CuratedMusicCatalog
import com.example.data.local.PlaylistRepository
import com.example.data.local.SettingsRepository
import com.example.data.local.SonicDatabase
import com.example.model.AppThemeStyle
import com.example.model.AssistantHistoryEntry
import com.example.model.AudioSystemState
import com.example.model.CustomVoiceCommand
import com.example.model.DjMixerState
import com.example.model.DjPreset
import com.example.model.MoodVideoCard
import com.example.model.ParsedVoiceAction
import com.example.model.PlaybackSourceType
import com.example.model.PlaybackUiState
import com.example.model.PlayerConnectionStatus
import com.example.model.PlaylistItem
import com.example.model.RepeatMode
import com.example.model.SongItem
import com.example.model.UserSettings
import com.example.model.VoiceCommandDefinition
import com.example.model.VoiceState
import com.example.model.WeeklyListeningStats
import com.example.model.YouTubeSearchResult
import com.example.platform.AudioRoutingManager
import com.example.platform.DjAudioMixerEngine
import com.example.platform.NetworkMonitor
import com.example.platform.PlaybackNotificationAction
import com.example.platform.SonicPlaybackControlBus
import com.example.platform.SonicPlaybackService
import com.example.platform.VoiceControlManager
import com.example.ui.player.YouTubePlayerBridge
import com.example.util.TimeFormatters
import com.example.util.VoiceCommandParser
import com.example.util.YouTubeSearchClient
import com.example.util.YouTubeUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object SonicRoutes {
    const val HOME = "home"
    const val PLAYLISTS = "playlists"
    const val NOW_PLAYING = "now_playing"
    const val COMMANDS = "commands"
    const val SETTINGS = "settings"
    const val SEARCH = "search"
}

class SonicViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SonicDatabase.getInstance(application)
    private val playlistRepository = PlaylistRepository(database.playlistDao())
    private val settingsRepository = SettingsRepository(application)
    private val aiRepository: AiRepository = SampleAiRepository()

    val audioRoutingManager = AudioRoutingManager(application)
    val djMixerEngine = DjAudioMixerEngine()
    private val networkMonitor = NetworkMonitor(application)
    val youtubeBridge = YouTubePlayerBridge()

    val voiceControlManager = VoiceControlManager(application) { transcript ->
        executeVoiceTranscript(transcript)
    }

    val playlists: StateFlow<List<PlaylistItem>> = playlistRepository.playlistsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<UserSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val customCommands: StateFlow<List<CustomVoiceCommand>> = settingsRepository.customCommandsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayed: StateFlow<List<SongItem>> = settingsRepository.recentlyPlayedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioSystemState> = audioRoutingManager.state
    val djMixerState: StateFlow<DjMixerState> = djMixerEngine.state
    val voiceState: StateFlow<VoiceState> = voiceControlManager.state

    val aiStatusNotice: String = aiRepository.statusNotice

    private val _aiSuggestions = MutableStateFlow<List<AiMoodMixSuggestion>>(emptyList())
    val aiSuggestions: StateFlow<List<AiMoodMixSuggestion>> = _aiSuggestions.asStateFlow()

    private val _aiInsight = MutableStateFlow<AiAssistantInsight?>(null)
    val aiInsight: StateFlow<AiAssistantInsight?> = _aiInsight.asStateFlow()

    private val _aiEqRecommendation = MutableStateFlow<AiDjEqRecommendation?>(null)
    val aiEqRecommendation: StateFlow<AiDjEqRecommendation?> = _aiEqRecommendation.asStateFlow()

    private val _showDjEqualizerSheet = MutableStateFlow(false)
    val showDjEqualizerSheet: StateFlow<Boolean> = _showDjEqualizerSheet.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _playback = MutableStateFlow(PlaybackUiState())
    val playback: StateFlow<PlaybackUiState> = _playback.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<YouTubeSearchResult>>(emptyList())
    val searchResults: StateFlow<List<YouTubeSearchResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()

    private val _assistantHistory = MutableStateFlow<List<AssistantHistoryEntry>>(emptyList())
    val assistantHistory: StateFlow<List<AssistantHistoryEntry>> = _assistantHistory.asStateFlow()

    private val _recommendedMoodCards = MutableStateFlow(
        CuratedMusicCatalog.getCuratedCardsForMood("Morning Mix", nightRelaxOn = false)
    )
    val recommendedMoodCards: StateFlow<List<MoodVideoCard>> = _recommendedMoodCards.asStateFlow()

    private val _continueListeningCards = MutableStateFlow(
        CuratedMusicCatalog.getCuratedCardsForMood("Telugu", nightRelaxOn = false).take(6)
    )
    val continueListeningCards: StateFlow<List<MoodVideoCard>> = _continueListeningCards.asStateFlow()

    private val _isMoodFeedLoading = MutableStateFlow(false)
    val isMoodFeedLoading: StateFlow<Boolean> = _isMoodFeedLoading.asStateFlow()

    private val _favoriteSongKeys = MutableStateFlow<Set<String>>(emptySet())
    val favoriteSongKeys: StateFlow<Set<String>> = _favoriteSongKeys.asStateFlow()

    private val _offlineSavedKeys = MutableStateFlow<Set<String>>(emptySet())
    val offlineSavedKeys: StateFlow<Set<String>> = _offlineSavedKeys.asStateFlow()

    private val _weeklyStats = MutableStateFlow(
        WeeklyListeningStats(
            totalMinutesPlayed = 148,
            songsPlayedCount = 24,
            topLanguage = "Telugu & Hindi",
            favoritePresetLabel = "Theatre Bass",
            playlistCount = 4,
            aiSummary = "Your listening peaked during Morning Melodies & Late Night Theatre mixes."
        )
    )
    val weeklyStats: StateFlow<WeeklyListeningStats> = _weeklyStats.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val navigationEvents: SharedFlow<String> = _navigationEvents.asSharedFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var manualTimerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var initializedSelection = false
    private var hasFetchedInitialLiveFeed = false
    private var consecutiveAutoSkipCount = 0
    private var lastSyncedServiceSignature: String = ""
    private val historyTimeFormatter = SimpleDateFormat("h:mm a", Locale.US)

    init {
        audioRoutingManager.startObserving()
        djMixerEngine.initializeIfNeeded()
        networkMonitor.start()
        loadAiMoodRecommendations("Home Theatre Bass")
        refreshContinueListeningFromRecent()

        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                _playback.update { state ->
                    val updatedDetail = if (!online && state.currentSong?.sourceType == PlaybackSourceType.YOUTUBE && state.isPlaying) {
                        "Network disconnected — YouTube streaming requires internet."
                    } else {
                        state.statusDetail
                    }
                    state.copy(isOnline = online, statusDetail = updatedDetail)
                }
                if (online && !hasFetchedInitialLiveFeed) {
                    hasFetchedInitialLiveFeed = true
                    selectHomeMood(_playback.value.selectedHomeMood, fetchLive = true)
                    loadContinueListeningLiveFeed()
                }
            }
        }

        // Sync persisted DJ Equalizer configuration + background playback service
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { latestSettings ->
                djMixerEngine.applyPersistedState(
                    eqEnabled = latestSettings.djEqEnabled,
                    preset = latestSettings.djPreset,
                    bass = latestSettings.djBassLevel,
                    voice = latestSettings.djVoiceLevel,
                    bgm = latestSettings.djBgmLevel,
                    gain = latestSettings.djGainLevel
                )
                syncBackgroundPlaybackService(_playback.value, latestSettings.backgroundAudioEnabled)
            }
        }

        viewModelScope.launch {
            _playback.collect { state ->
                syncBackgroundPlaybackService(state, settings.value.backgroundAudioEnabled)
            }
        }

        // Handle Lock-Screen / Notification transport buttons
        viewModelScope.launch {
            SonicPlaybackControlBus.actions.collect { action ->
                when (action) {
                    PlaybackNotificationAction.PREVIOUS -> previousSong(autoPlay = true)
                    PlaybackNotificationAction.TOGGLE_PLAY_PAUSE -> togglePlayPause()
                    PlaybackNotificationAction.NEXT -> nextSong(autoPlay = true)
                    is PlaybackNotificationAction.SEEK_TO -> seekTo(action.positionSeconds)
                    PlaybackNotificationAction.STOP -> {
                        _playback.update { it.copy(isAudioOnlyMode = false) }
                        stopPlayback()
                    }
                }
            }
        }

        viewModelScope.launch {
            playlistRepository.ensureDefaultPlaylistsSeeded()
            val initialSettings = settingsRepository.settingsFlow.first()
            playlists.collect { list ->
                if (list.isEmpty()) return@collect
                syncSavedTrackKeysFromPlaylists(list)
                updateWeeklyStatsSnapshot(list)
                if (!initializedSelection) {
                    val target = list.firstOrNull { it.id == initialSettings.defaultPlaylistId } ?: list.first()
                    if (target.songs.isNotEmpty() || list.any { it.songs.isNotEmpty() }) {
                        initializedSelection = true
                        val nonEmptyTarget = if (target.songs.isNotEmpty()) target else list.first { it.songs.isNotEmpty() }
                        selectPlaylist(
                            playlistId = nonEmptyTarget.id,
                            autoPlay = _playback.value.isBathMode,
                            allowDuringBathMode = true
                        )
                    }
                } else {
                    syncActivePlaylistUpdates(list)
                }
            }
        }

        viewModelScope.launch {
            recentlyPlayed.collect {
                refreshContinueListeningFromRecent()
                updateWeeklyStatsSnapshot(playlists.value)
            }
        }
    }

    private fun syncBackgroundPlaybackService(state: PlaybackUiState, backgroundAllowed: Boolean) {
        val song = state.currentSong
        val shouldRun = backgroundAllowed && song != null && (state.isPlaying || state.isAudioOnlyMode)
        val title = song?.title ?: "AURASONIC"
        val artist = song?.artist ?: state.activePlaylistName
        val thumbUrl = song?.thumbnailUrl
        val album = state.activePlaylistName
        // Avoid rapid per-second service restarts; MediaSession interpolates position from elapsedSeconds + playbackSpeed
        val signature = "$shouldRun|${song?.id}|${song?.youtubeVideoId}|$title|$artist|$album|${state.isPlaying}|${state.totalSeconds}"
        if (signature != lastSyncedServiceSignature) {
            lastSyncedServiceSignature = signature
            SonicPlaybackService.syncState(
                context = getApplication(),
                shouldRun = shouldRun,
                title = title,
                artist = artist,
                album = album,
                isPlaying = state.isPlaying,
                elapsedSeconds = state.elapsedSeconds,
                totalSeconds = state.totalSeconds,
                thumbnailUrl = thumbUrl
            )
        }
        if (state.isBackgroundServiceRunning != shouldRun) {
            _playback.update { it.copy(isBackgroundServiceRunning = shouldRun) }
        }
    }

    private fun syncActivePlaylistUpdates(allPlaylists: List<PlaylistItem>) {
        val currentState = _playback.value
        val active = allPlaylists.firstOrNull { it.id == currentState.activePlaylistId } ?: allPlaylists.firstOrNull()

        // Preserve active YouTube Search Queue playback without resetting it on Room emissions
        if (currentState.isSearchQueueActive || (currentState.currentSong != null && currentState.currentSong.playlistId < 0L)) {
            if (!currentState.isSearchQueueActive && active != null && active.name != currentState.activePlaylistName) {
                _playback.update { it.copy(activePlaylistId = active.id, activePlaylistName = active.name) }
            }
            return
        }

        if (active == null) {
            manualTimerJob?.cancel()
            _playback.update {
                it.copy(
                    currentSong = null,
                    currentSongIndex = -1,
                    isSearchQueueActive = false,
                    activeSearchQuery = "",
                    activeQueueSongs = emptyList(),
                    isPlaying = false,
                    elapsedSeconds = 0,
                    totalSeconds = 0,
                    isAdPlaying = false,
                    adStatusMessage = null,
                    connectionStatus = PlayerConnectionStatus.IDLE,
                    statusDetail = "No playlists available."
                )
            }
            return
        }

        val currentSongId = currentState.currentSong?.id
        val updatedSongIndex = if (currentSongId != null && currentSongId > 0L) {
            active.songs.indexOfFirst { it.id == currentSongId }
        } else {
            -1
        }

        if (updatedSongIndex >= 0) {
            val refreshedSong = active.songs[updatedSongIndex]
            _playback.update {
                it.copy(
                    activePlaylistId = active.id,
                    activePlaylistName = active.name,
                    currentSong = refreshedSong,
                    currentSongIndex = updatedSongIndex,
                    isSearchQueueActive = false,
                    activeSearchQuery = "",
                    activeQueueSongs = active.songs,
                    totalSeconds = if (refreshedSong.sourceType == PlaybackSourceType.MANUAL_TIMER) {
                        refreshedSong.durationSeconds
                    } else {
                        it.totalSeconds.takeIf { d -> d > 0 } ?: refreshedSong.durationSeconds
                    }
                )
            }
        } else if (active.songs.isNotEmpty()) {
            val fallbackIndex = currentState.currentSongIndex.coerceIn(0, active.songs.lastIndex)
            val fallbackSong = active.songs[fallbackIndex]
            _playback.update {
                it.copy(
                    activePlaylistId = active.id,
                    activePlaylistName = active.name,
                    currentSong = fallbackSong,
                    currentSongIndex = fallbackIndex,
                    isSearchQueueActive = false,
                    activeSearchQuery = "",
                    activeQueueSongs = active.songs,
                    elapsedSeconds = 0,
                    totalSeconds = fallbackSong.durationSeconds,
                    isPlaying = false,
                    isAdPlaying = false,
                    adStatusMessage = null,
                    connectionStatus = PlayerConnectionStatus.IDLE,
                    statusDetail = "Loaded ${fallbackSong.title}"
                )
            }
        } else {
            manualTimerJob?.cancel()
            _playback.update {
                it.copy(
                    activePlaylistId = active.id,
                    activePlaylistName = active.name,
                    currentSong = null,
                    currentSongIndex = -1,
                    isSearchQueueActive = false,
                    activeSearchQuery = "",
                    activeQueueSongs = emptyList(),
                    isPlaying = false,
                    elapsedSeconds = 0,
                    totalSeconds = 0,
                    isAdPlaying = false,
                    adStatusMessage = null,
                    connectionStatus = PlayerConnectionStatus.IDLE,
                    statusDetail = "${active.name} is empty. Add a YouTube search result or manual song."
                )
            }
        }
    }

    fun getActivePlaylist(): PlaylistItem? {
        val list = playlists.value
        val activeId = _playback.value.activePlaylistId
        return list.firstOrNull { it.id == activeId } ?: list.firstOrNull()
    }

    private fun activeQueueList(): List<SongItem> {
        val state = _playback.value
        return if (state.isSearchQueueActive && state.activeQueueSongs.isNotEmpty()) {
            state.activeQueueSongs
        } else {
            getActivePlaylist()?.songs.orEmpty()
        }
    }

    fun selectPlaylist(playlistId: Long, autoPlay: Boolean, allowDuringBathMode: Boolean = false) {
        if (_playback.value.isBathMode && !allowDuringBathMode) {
            emitMessage("Bath Mode active — playlist changes are locked to prevent accidental taps.")
            return
        }
        val target = playlists.value.firstOrNull { it.id == playlistId } ?: return
        consecutiveAutoSkipCount = 0
        manualTimerJob?.cancel()
        val firstSong = target.songs.firstOrNull()
        if (firstSong == null) {
            _playback.update {
                it.copy(
                    activePlaylistId = target.id,
                    activePlaylistName = target.name,
                    currentSong = null,
                    currentSongIndex = -1,
                    isSearchQueueActive = false,
                    activeSearchQuery = "",
                    activeQueueSongs = emptyList(),
                    isPlaying = false,
                    elapsedSeconds = 0,
                    totalSeconds = 0,
                    isAdPlaying = false,
                    adStatusMessage = null,
                    connectionStatus = PlayerConnectionStatus.IDLE,
                    statusDetail = "${target.name} is empty."
                )
            }
            return
        }
        loadSong(target, 0, autoPlay)
    }

    fun playSongAt(playlistId: Long, songIndex: Int) {
        val target = playlists.value.firstOrNull { it.id == playlistId } ?: return
        if (songIndex !in target.songs.indices) return
        consecutiveAutoSkipCount = 0
        loadSong(target, songIndex, autoPlay = true)
    }

    fun playActiveQueueAt(index: Int) {
        val state = _playback.value
        if (state.isSearchQueueActive && index in state.activeQueueSongs.indices) {
            consecutiveAutoSkipCount = 0
            loadStandaloneOrPlaylistSong(
                song = state.activeQueueSongs[index],
                playlistId = state.activePlaylistId,
                playlistName = state.activePlaylistName,
                songIndex = index,
                autoPlay = true,
                isSearchQueueActive = true,
                activeSearchQuery = state.activeSearchQuery,
                activeQueueSongs = state.activeQueueSongs
            )
        } else {
            playSongAt(state.activePlaylistId, index)
        }
    }

    private fun loadSong(playlist: PlaylistItem, index: Int, autoPlay: Boolean) {
        val song = playlist.songs.getOrNull(index) ?: return
        loadStandaloneOrPlaylistSong(
            song = song,
            playlistId = playlist.id,
            playlistName = playlist.name,
            songIndex = index,
            autoPlay = autoPlay,
            isSearchQueueActive = false,
            activeSearchQuery = "",
            activeQueueSongs = playlist.songs
        )
    }

    private fun loadStandaloneOrPlaylistSong(
        song: SongItem,
        playlistId: Long,
        playlistName: String,
        songIndex: Int,
        autoPlay: Boolean,
        isSearchQueueActive: Boolean = false,
        activeSearchQuery: String = "",
        activeQueueSongs: List<SongItem> = emptyList()
    ) {
        manualTimerJob?.cancel()

        val online = _playback.value.isOnline
        val initialStatus: PlayerConnectionStatus
        val initialDetail: String
        var effectivePlay = autoPlay

        if (song.sourceType == PlaybackSourceType.YOUTUBE) {
            if (!online && autoPlay) {
                effectivePlay = false
                initialStatus = PlayerConnectionStatus.ERROR
                initialDetail = "Device is offline. Connect to Wi-Fi/Data to stream YouTube."
            } else if (autoPlay) {
                initialStatus = PlayerConnectionStatus.LOADING
                initialDetail = if (isSearchQueueActive && activeQueueSongs.size > 1) {
                    "Connecting track ${songIndex + 1} of ${activeQueueSongs.size} (Line-by-Line YouTube Queue)…"
                } else {
                    "Connecting to embedded YouTube player…"
                }
            } else {
                initialStatus = PlayerConnectionStatus.IDLE
                initialDetail = "YouTube track ready. Tap Play to stream inside AURASONIC."
            }
        } else {
            initialStatus = if (autoPlay) PlayerConnectionStatus.MANUAL_ACTIVE else PlayerConnectionStatus.IDLE
            initialDetail = if (autoPlay) {
                "Silent cue timer active (manual track has no audio link)."
            } else {
                "Manual cue track. Search YouTube or add a YouTube URL for sound."
            }
        }

        val previousVideoId = _playback.value.currentSong?.youtubeVideoId
        val sameVideoReload = !previousVideoId.isNullOrBlank() && previousVideoId == song.youtubeVideoId

        _playback.update {
            it.copy(
                activePlaylistId = playlistId,
                activePlaylistName = playlistName,
                currentSong = song,
                currentSongIndex = songIndex,
                isSearchQueueActive = isSearchQueueActive,
                activeSearchQuery = activeSearchQuery,
                activeQueueSongs = activeQueueSongs,
                isPlaying = effectivePlay,
                elapsedSeconds = 0,
                totalSeconds = song.durationSeconds,
                isAdPlaying = false,
                adStatusMessage = null,
                connectionStatus = initialStatus,
                statusDetail = initialDetail
            )
        }

        if (effectivePlay) {
            ensureAudibleSystemOutput()
            recordRecentlyPlayed(song)
            djMixerEngine.retryAttachOnPlaybackStart()
            if (settings.value.aiAutoEqEnabled) {
                runAiAutoTuneEq(silent = true)
            }
        }

        if (effectivePlay && song.sourceType == PlaybackSourceType.MANUAL_TIMER) {
            startManualTimerLoop()
        } else if (song.sourceType == PlaybackSourceType.YOUTUBE && sameVideoReload) {
            // Same video ID restarted (e.g., replay from queue/start): seek to 0 & play without duplicate loadVideo
            if (youtubeBridge.isReady) {
                youtubeBridge.seekTo(0)
                if (effectivePlay) youtubeBridge.play() else youtubeBridge.pause()
            }
        }
    }

    private fun ensureAudibleSystemOutput() {
        val currentAudio = audioRoutingManager.state.value
        if (currentAudio.isMuted) {
            audioRoutingManager.setMuted(false)
        }
        if (audioRoutingManager.state.value.volumePercent == 0) {
            audioRoutingManager.setVolumePercent(50)
        }
    }

    private fun recordRecentlyPlayed(song: SongItem) {
        val current = recentlyPlayed.value.toMutableList()
        current.removeAll {
            (song.youtubeVideoId != null && it.youtubeVideoId == song.youtubeVideoId) ||
                (song.id > 0L && it.id == song.id)
        }
        current.add(0, song)
        val trimmed = current.take(12)
        viewModelScope.launch {
            settingsRepository.saveRecentlyPlayed(trimmed)
        }
    }

    fun playRecentSong(song: SongItem) {
        consecutiveAutoSkipCount = 0
        val matchingPlaylist = playlists.value.firstOrNull { p ->
            p.songs.any { s ->
                (song.id > 0L && s.id == song.id) ||
                    (song.youtubeVideoId != null && s.youtubeVideoId == song.youtubeVideoId)
            }
        }
        if (matchingPlaylist != null) {
            val idx = matchingPlaylist.songs.indexOfFirst { s ->
                (song.id > 0L && s.id == song.id) ||
                    (song.youtubeVideoId != null && s.youtubeVideoId == song.youtubeVideoId)
            }
            if (idx >= 0) {
                loadSong(matchingPlaylist, idx, autoPlay = true)
                return
            }
        }
        val active = getActivePlaylist()
        val standalone = song.copy(playlistId = -2L, position = 0)
        loadStandaloneOrPlaylistSong(
            song = standalone,
            playlistId = active?.id ?: _playback.value.activePlaylistId,
            playlistName = "Recent: ${song.title}",
            songIndex = 0,
            autoPlay = true,
            isSearchQueueActive = true,
            activeSearchQuery = song.title,
            activeQueueSongs = listOf(standalone)
        )
    }

    // AI DJ Studio Features (backed by AiRepository — SampleAiRepository when Firebase is declined)
    fun loadAiMoodRecommendations(mood: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiError.value = null
            aiRepository.getMoodRecommendations(
                moodInput = mood,
                currentSongTitle = _playback.value.currentSong?.title,
                activePlaylistName = _playback.value.activePlaylistName
            ).onSuccess { list ->
                _aiSuggestions.value = list
            }.onFailure { err ->
                _aiError.value = err.message ?: "Unable to generate AI recommendations."
            }
            _isAiLoading.value = false
        }
    }

    fun generateAiMixIdea(prompt: String) {
        val trimmed = prompt.trim()
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiError.value = null
            aiRepository.buildSmartMixIdea(trimmed)
                .onSuccess { insight -> _aiInsight.value = insight }
                .onFailure { err -> _aiError.value = err.message ?: "Unable to build AI mix." }
            aiRepository.getMoodRecommendations(
                moodInput = trimmed.ifBlank { "Home Theatre" },
                currentSongTitle = _playback.value.currentSong?.title,
                activePlaylistName = _playback.value.activePlaylistName
            ).onSuccess { list ->
                _aiSuggestions.value = list
            }
            _isAiLoading.value = false
        }
    }

    fun playAiSuggestion(suggestion: AiMoodMixSuggestion) {
        searchYouTube(suggestion.searchQuery, autoPlayFirst = true)
    }

    // Smart YouTube Search & Line-by-Line Queue
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openSearchScreen() {
        _navigationEvents.tryEmit(SonicRoutes.SEARCH)
    }

    fun searchYouTube(
        query: String,
        autoPlayFirst: Boolean = false,
        onFinished: ((Result<List<YouTubeSearchResult>>) -> Unit)? = null
    ) {
        val trimmed = query.trim()
        _searchQuery.value = trimmed
        if (trimmed.isEmpty()) {
            _searchError.value = "Enter a song name or artist to search YouTube."
            return
        }
        if (!_playback.value.isOnline) {
            val msg = "Device is offline. Connect to internet to search YouTube."
            _searchError.value = msg
            onFinished?.invoke(Result.failure(IllegalStateException(msg)))
            return
        }

        viewModelScope.launch {
            _isSearching.value = true
            _searchError.value = null
            val result = YouTubeSearchClient.search(trimmed)
            _isSearching.value = false
            result.onSuccess { items ->
                _searchResults.value = items
                if (autoPlayFirst && items.isNotEmpty()) {
                    playYouTubeSearchQueue(items, startIndex = 0, queryLabel = trimmed)
                }
            }.onFailure { err ->
                _searchError.value = err.message ?: "YouTube search failed."
            }
            onFinished?.invoke(result)
        }
    }

    fun playYouTubeSearchQueue(
        results: List<YouTubeSearchResult>,
        startIndex: Int = 0,
        queryLabel: String = _searchQuery.value
    ) {
        if (results.isEmpty()) return
        consecutiveAutoSkipCount = 0
        val queueSongs = results.mapIndexed { idx, r ->
            SongItem(
                id = -(idx + 1L),
                playlistId = -2L,
                title = r.title,
                artist = r.channelTitle,
                youtubeUrl = r.youtubeUrl,
                youtubeVideoId = r.videoId,
                durationSeconds = r.durationSeconds,
                position = idx,
                customThumbnailUrl = r.thumbnailUrl
            )
        }
        val safeStart = startIndex.coerceIn(0, queueSongs.lastIndex)
        val activePlaylistId = getActivePlaylist()?.id ?: _playback.value.activePlaylistId
        val label = queryLabel.trim()
        val queueTitle = if (label.isNotBlank()) "YouTube: $label" else "YouTube Queue"

        loadStandaloneOrPlaylistSong(
            song = queueSongs[safeStart],
            playlistId = activePlaylistId,
            playlistName = queueTitle,
            songIndex = safeStart,
            autoPlay = true,
            isSearchQueueActive = true,
            activeSearchQuery = label.ifBlank { queueSongs[safeStart].title },
            activeQueueSongs = queueSongs
        )
    }

    fun playYouTubeSearchResult(result: YouTubeSearchResult) {
        val currentList = _searchResults.value
        val idx = currentList.indexOfFirst { it.videoId == result.videoId }
        if (idx >= 0) {
            playYouTubeSearchQueue(currentList, startIndex = idx, queryLabel = _searchQuery.value)
        } else {
            playYouTubeSearchQueue(listOf(result), startIndex = 0, queryLabel = result.title)
        }
    }

    fun addSearchResultToPlaylist(result: YouTubeSearchResult, playlistId: Long) {
        viewModelScope.launch {
            runCatching {
                playlistRepository.addYouTubeSong(
                    playlistId = playlistId,
                    youtubeUrl = result.youtubeUrl,
                    title = result.title,
                    artist = result.channelTitle,
                    durationSeconds = result.durationSeconds
                )
            }.onSuccess {
                val targetName = playlists.value.firstOrNull { it.id == playlistId }?.name ?: "playlist"
                emitMessage("Added \"${result.title}\" to $targetName.")
            }.onFailure { err ->
                emitMessage(err.message ?: "Failed to add track.")
            }
        }
    }

    fun addCurrentSongToActivePlaylist(targetPlaylistId: Long? = null): Boolean {
        val song = _playback.value.currentSong ?: return false
        val targetId = targetPlaylistId ?: _playback.value.activePlaylistId
        val targetPlaylist = playlists.value.firstOrNull { it.id == targetId } ?: return false

        val alreadyExists = targetPlaylist.songs.any { existing ->
            (song.youtubeVideoId != null && existing.youtubeVideoId == song.youtubeVideoId) ||
                existing.title.equals(song.title, ignoreCase = true)
        }
        if (alreadyExists) {
            emitMessage("\"${song.title}\" is already in ${targetPlaylist.name}.")
            return true
        }

        viewModelScope.launch {
            if (song.youtubeUrl != null) {
                playlistRepository.addYouTubeSong(
                    playlistId = targetPlaylist.id,
                    youtubeUrl = song.youtubeUrl,
                    title = song.title,
                    artist = song.artist,
                    durationSeconds = song.durationSeconds
                )
            } else {
                playlistRepository.addManualSong(
                    playlistId = targetPlaylist.id,
                    title = song.title,
                    artist = song.artist,
                    durationSeconds = song.durationSeconds
                )
            }
            emitMessage("Saved \"${song.title}\" to ${targetPlaylist.name}.")
        }
        return true
    }

    fun togglePlayPause() {
        val state = _playback.value
        if (state.currentSong == null) {
            val active = getActivePlaylist()
            if (active != null && active.songs.isNotEmpty()) {
                loadSong(active, 0, autoPlay = true)
            } else {
                emitMessage("Your playlist is empty. Add or search for a song first.")
            }
            return
        }
        if (state.isPlaying) pausePlayback() else playOrResume()
    }

    fun playOrResume() {
        val state = _playback.value
        val song = state.currentSong
        if (song == null) {
            val active = getActivePlaylist()
            if (active != null && active.songs.isNotEmpty()) {
                loadSong(active, 0, autoPlay = true)
            } else {
                emitMessage("Your playlist is empty.")
            }
            return
        }

        ensureAudibleSystemOutput()
        recordRecentlyPlayed(song)
        djMixerEngine.retryAttachOnPlaybackStart()

        if (song.sourceType == PlaybackSourceType.YOUTUBE) {
            if (!state.isOnline) {
                _playback.update {
                    it.copy(
                        isPlaying = false,
                        connectionStatus = PlayerConnectionStatus.ERROR,
                        statusDetail = "Offline — cannot stream YouTube video."
                    )
                }
                emitMessage("Cannot stream YouTube while offline.")
                return
            }
            val alreadyPlayingFlag = state.isPlaying
            _playback.update {
                it.copy(
                    isPlaying = true,
                    connectionStatus = PlayerConnectionStatus.LOADING,
                    statusDetail = "Resuming embedded YouTube player…"
                )
            }
            if (alreadyPlayingFlag) {
                youtubeBridge.play()
            }
        } else {
            _playback.update {
                it.copy(
                    isPlaying = true,
                    connectionStatus = PlayerConnectionStatus.MANUAL_ACTIVE,
                    statusDetail = "Silent cue timer active (manual track has no audio link)."
                )
            }
            startManualTimerLoop()
        }
    }

    fun pausePlayback() {
        manualTimerJob?.cancel()
        val song = _playback.value.currentSong
        if (song?.sourceType == PlaybackSourceType.YOUTUBE) {
            youtubeBridge.pause()
        }
        _playback.update {
            it.copy(
                isPlaying = false,
                connectionStatus = PlayerConnectionStatus.PAUSED,
                statusDetail = "Playback paused."
            )
        }
    }

    fun stopPlayback() {
        manualTimerJob?.cancel()
        val song = _playback.value.currentSong
        if (song?.sourceType == PlaybackSourceType.YOUTUBE) {
            youtubeBridge.stop()
        }
        lastSyncedServiceSignature = ""
        SonicPlaybackService.syncState(
            context = getApplication(),
            shouldRun = false,
            title = song?.title ?: "AURASONIC",
            artist = song?.artist ?: _playback.value.activePlaylistName,
            album = _playback.value.activePlaylistName,
            isPlaying = false,
            elapsedSeconds = 0,
            totalSeconds = _playback.value.totalSeconds,
            thumbnailUrl = song?.thumbnailUrl
        )
        _playback.update {
            it.copy(
                isPlaying = false,
                isAudioOnlyMode = false,
                elapsedSeconds = 0,
                isAdPlaying = false,
                adStatusMessage = null,
                connectionStatus = PlayerConnectionStatus.IDLE,
                statusDetail = "Playback stopped."
            )
        }
    }

    fun seekTo(seconds: Int) {
        val state = _playback.value
        val song = state.currentSong ?: return
        val clamped = seconds.coerceIn(0, state.totalSeconds.coerceAtLeast(1))
        _playback.update { it.copy(elapsedSeconds = clamped) }
        if (song.sourceType == PlaybackSourceType.YOUTUBE) {
            youtubeBridge.seekTo(clamped)
        }
        if (settings.value.backgroundAudioEnabled && (state.isPlaying || state.isAudioOnlyMode)) {
            lastSyncedServiceSignature = ""
            SonicPlaybackService.syncState(
                context = getApplication(),
                shouldRun = true,
                title = song.title,
                artist = song.artist,
                album = state.activePlaylistName,
                isPlaying = state.isPlaying,
                elapsedSeconds = clamped,
                totalSeconds = state.totalSeconds,
                thumbnailUrl = song.thumbnailUrl
            )
        }
    }

    fun nextSong(autoPlay: Boolean = true): Boolean {
        val state = _playback.value
        val queue = activeQueueList()
        if (queue.isEmpty()) return false
        val currentIdx = state.currentSongIndex.coerceAtLeast(-1)
        val currentSettings = settings.value

        val nextIndex = when {
            currentSettings.shuffleEnabled && queue.size > 1 && !state.isSearchQueueActive -> {
                val candidates = queue.indices.filter { it != currentIdx }
                candidates[Random.nextInt(candidates.size)]
            }
            currentIdx + 1 < queue.size -> currentIdx + 1
            currentSettings.repeatMode == RepeatMode.ALL || state.isBathMode || state.isSearchQueueActive -> 0
            else -> return false
        }

        if (state.isSearchQueueActive) {
            loadStandaloneOrPlaylistSong(
                song = queue[nextIndex],
                playlistId = state.activePlaylistId,
                playlistName = state.activePlaylistName,
                songIndex = nextIndex,
                autoPlay = autoPlay,
                isSearchQueueActive = true,
                activeSearchQuery = state.activeSearchQuery,
                activeQueueSongs = queue
            )
        } else {
            val active = getActivePlaylist() ?: return false
            loadSong(active, nextIndex, autoPlay = autoPlay)
        }
        return true
    }

    fun previousSong(autoPlay: Boolean = true): Boolean {
        val state = _playback.value
        val queue = activeQueueList()
        if (queue.isEmpty()) return false
        if (state.elapsedSeconds > 5) {
            seekTo(0)
            return true
        }
        val currentIdx = state.currentSongIndex.coerceAtLeast(0)
        val prevIndex = if (currentIdx > 0) {
            currentIdx - 1
        } else if (settings.value.repeatMode == RepeatMode.ALL || state.isBathMode || state.isSearchQueueActive) {
            queue.lastIndex
        } else {
            0
        }

        if (state.isSearchQueueActive) {
            loadStandaloneOrPlaylistSong(
                song = queue[prevIndex],
                playlistId = state.activePlaylistId,
                playlistName = state.activePlaylistName,
                songIndex = prevIndex,
                autoPlay = autoPlay,
                isSearchQueueActive = true,
                activeSearchQuery = state.activeSearchQuery,
                activeQueueSongs = queue
            )
        } else {
            val active = getActivePlaylist() ?: return false
            loadSong(active, prevIndex, autoPlay = autoPlay)
        }
        return true
    }

    private fun startManualTimerLoop() {
        manualTimerJob?.cancel()
        manualTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _playback.value
                if (!current.isPlaying || current.currentSong?.sourceType != PlaybackSourceType.MANUAL_TIMER) {
                    break
                }
                val nextElapsed = current.elapsedSeconds + 1
                if (nextElapsed >= current.totalSeconds && current.totalSeconds > 0) {
                    onTrackFinished()
                    break
                } else {
                    _playback.update { it.copy(elapsedSeconds = nextElapsed) }
                }
            }
        }
    }

    private fun onTrackFinished() {
        val currentSettings = settings.value
        val state = _playback.value
        val queue = activeQueueList()
        if (queue.isEmpty()) return
        val currentIdx = state.currentSongIndex

        if (currentSettings.repeatMode == RepeatMode.ONE && currentIdx in queue.indices) {
            if (state.isSearchQueueActive) {
                loadStandaloneOrPlaylistSong(
                    song = queue[currentIdx],
                    playlistId = state.activePlaylistId,
                    playlistName = state.activePlaylistName,
                    songIndex = currentIdx,
                    autoPlay = true,
                    isSearchQueueActive = true,
                    activeSearchQuery = state.activeSearchQuery,
                    activeQueueSongs = queue
                )
            } else {
                getActivePlaylist()?.let { loadSong(it, currentIdx, autoPlay = true) }
            }
            return
        }

        // Always advance line by line when autoNextEnabled, Bath Mode, or YouTube Search Queue is active
        if (currentSettings.autoNextEnabled || state.isBathMode || state.isSearchQueueActive) {
            val advanced = nextSong(autoPlay = true)
            if (!advanced) {
                _playback.update {
                    it.copy(
                        isPlaying = false,
                        elapsedSeconds = it.totalSeconds,
                        isAdPlaying = false,
                        adStatusMessage = null,
                        connectionStatus = PlayerConnectionStatus.ENDED,
                        statusDetail = "Reached end of queue."
                    )
                }
            }
        } else {
            _playback.update {
                it.copy(
                    isPlaying = false,
                    elapsedSeconds = it.totalSeconds,
                    isAdPlaying = false,
                    adStatusMessage = null,
                    connectionStatus = PlayerConnectionStatus.ENDED,
                    statusDetail = "Track finished (Auto Next is off)."
                )
            }
        }
    }

    // Callbacks from YouTubePlayerWebView
    fun onYouTubeReady() {
        val current = _playback.value
        if (current.currentSong?.sourceType == PlaybackSourceType.YOUTUBE && !current.isPlaying) {
            _playback.update {
                it.copy(
                    connectionStatus = PlayerConnectionStatus.IDLE,
                    statusDetail = "Embedded YouTube player connected and ready."
                )
            }
        }
    }

    fun onYouTubeStateChanged(ytStateCode: Int) {
        if (_playback.value.currentSong?.sourceType != PlaybackSourceType.YOUTUBE) return
        when (ytStateCode) {
            0 -> onTrackFinished() // ENDED
            1 -> { // PLAYING
                consecutiveAutoSkipCount = 0
                djMixerEngine.retryAttachOnPlaybackStart()
                _playback.update {
                    it.copy(
                        isPlaying = true,
                        connectionStatus = PlayerConnectionStatus.PLAYING,
                        statusDetail = if (it.isAdPlaying) {
                            "YouTube ad playing inside embedded player."
                        } else if (it.isSearchQueueActive && it.activeQueueSongs.size > 1) {
                            "Playing track ${it.currentSongIndex + 1} of ${it.activeQueueSongs.size} • Auto-continuing queue."
                        } else {
                            "Playing in official embedded YouTube player."
                        }
                    )
                }
            }
            2 -> _playback.update { // PAUSED
                it.copy(
                    isPlaying = false,
                    connectionStatus = PlayerConnectionStatus.PAUSED,
                    statusDetail = "YouTube playback paused."
                )
            }
            3 -> _playback.update { // BUFFERING
                it.copy(
                    connectionStatus = PlayerConnectionStatus.BUFFERING,
                    statusDetail = "Buffering YouTube stream…"
                )
            }
            5 -> _playback.update { // CUED
                it.copy(
                    connectionStatus = PlayerConnectionStatus.IDLE,
                    statusDetail = "YouTube track cued and ready."
                )
            }
        }
    }

    fun onYouTubeProgress(currentSec: Int, durationSec: Int) {
        if (_playback.value.currentSong?.sourceType != PlaybackSourceType.YOUTUBE) return
        _playback.update { state ->
            state.copy(
                elapsedSeconds = currentSec,
                totalSeconds = if (durationSec > 0) durationSec else state.totalSeconds
            )
        }
    }

    fun onYouTubeAdStateChanged(isAd: Boolean) {
        if (_playback.value.currentSong?.sourceType != PlaybackSourceType.YOUTUBE) return
        _playback.update {
            it.copy(
                isAdPlaying = isAd,
                adStatusMessage = if (isAd) {
                    "YouTube Ad Playing — Tap YouTube's official Skip Ad button inside the player when YouTube makes it available."
                } else {
                    null
                }
            )
        }
    }

    fun onYouTubeError(errorCode: Int, message: String) {
        if (_playback.value.currentSong?.sourceType != PlaybackSourceType.YOUTUBE) return
        val queue = activeQueueList()
        if (errorCode in setOf(101, 150, 152, 153) && consecutiveAutoSkipCount < 3 && queue.size > 1) {
            consecutiveAutoSkipCount += 1
            emitMessage("Track unavailable for embedded playback ($errorCode) — advancing to next song.")
            nextSong(autoPlay = true)
            return
        }
        _playback.update {
            it.copy(
                isPlaying = false,
                isAdPlaying = false,
                adStatusMessage = null,
                connectionStatus = PlayerConnectionStatus.ERROR,
                statusDetail = message
            )
        }
    }

    fun openSongInYouTubeApp(song: SongItem) {
        val videoId = song.youtubeVideoId ?: song.youtubeUrl?.let { YouTubeUtils.extractVideoId(it) }
        val watchUrl = when {
            videoId != null -> YouTubeUtils.normalizeWatchUrl(videoId)
            !song.youtubeUrl.isNullOrBlank() -> song.youtubeUrl
            else -> "https://www.youtube.com/results?search_query=${Uri.encode(song.title)}"
        }

        val launched = launchYouTubeIntent(watchUrl = watchUrl, videoId = videoId)
        if (launched) {
            if (_playback.value.currentSong?.youtubeVideoId == song.youtubeVideoId && videoId != null) {
                pausePlayback()
                _playback.update {
                    it.copy(
                        connectionStatus = PlayerConnectionStatus.OPENED_EXTERNALLY,
                        statusDetail = "Opened in YouTube app/browser."
                    )
                }
            }
        } else {
            emitMessage("YouTube app or web browser is not installed on this device.")
        }
    }

    fun openYouTubeApp() {
        val current = _playback.value.currentSong
        if (current?.youtubeVideoId != null || current?.youtubeUrl != null) {
            openSongInYouTubeApp(current)
            return
        }
        val context = getApplication<Application>()
        val launchIntent = context.packageManager.getLaunchIntentForPackage("com.google.android.youtube")
        if (launchIntent != null) {
            val started = runCatching {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                true
            }.getOrDefault(false)
            if (started) return
        }
        if (!launchYouTubeIntent(watchUrl = "https://www.youtube.com", videoId = null)) {
            emitMessage("YouTube app or web browser is not installed on this device.")
        }
    }

    private fun launchYouTubeIntent(watchUrl: String, videoId: String?): Boolean {
        val context = getApplication<Application>()
        val candidates = buildList {
            // 1. Official YouTube Android app with https watch/browse URL
            add(
                Intent(Intent.ACTION_VIEW, watchUrl.toUri()).apply {
                    setPackage("com.google.android.youtube")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            // 2. Native vnd.youtube deep link if we have a video ID
            if (!videoId.isNullOrBlank()) {
                add(
                    Intent(Intent.ACTION_VIEW, "vnd.youtube:$videoId".toUri()).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
            // 3. Any installed browser or handler
            add(
                Intent(Intent.ACTION_VIEW, watchUrl.toUri()).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }

        for (intent in candidates) {
            val started = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (started) return true
        }
        return false
    }

    // Modes
    fun enterBathMode() {
        _playback.update { it.copy(isBathMode = true, isFullScreenMode = true, isAudioOnlyMode = false) }
        // Bath Mode auto-plays immediately and keeps advancing line-by-line
        if (!_playback.value.isPlaying) {
            playOrResume()
        }
    }

    fun exitBathMode() {
        _playback.update { it.copy(isBathMode = false, isFullScreenMode = false) }
    }

    fun toggleFullScreenMode() {
        _playback.update { it.copy(isFullScreenMode = !it.isFullScreenMode, isAudioOnlyMode = false) }
    }

    fun setFullScreenMode(enabled: Boolean) {
        _playback.update { it.copy(isFullScreenMode = enabled, isAudioOnlyMode = false) }
    }

    fun exitFullScreenMode() {
        _playback.update { it.copy(isFullScreenMode = false, isBathMode = false) }
    }

    fun enterAudioOnlyMode() {
        _playback.update { it.copy(isAudioOnlyMode = true, isFullScreenMode = false, isBathMode = false) }
        viewModelScope.launch {
            settingsRepository.setBackgroundAudioEnabled(true)
        }
        if (!_playback.value.isPlaying && _playback.value.currentSong != null) {
            playOrResume()
        }
        emitMessage("Audio-Only Screen-Off Mode active. Safe to lock phone.")
    }

    fun exitAudioOnlyMode() {
        _playback.update { it.copy(isAudioOnlyMode = false) }
    }

    fun enterCarMode() {
        _playback.update { it.copy(isCarMode = true, isFullScreenMode = false, isBathMode = false, isAudioOnlyMode = false) }
        if (!_playback.value.isPlaying && _playback.value.currentSong != null) {
            playOrResume()
        }
        emitMessage("Car Mode active — large hands-free driving controls ready.")
    }

    fun exitCarMode() {
        _playback.update { it.copy(isCarMode = false) }
    }

    fun cyclePlaybackSpeed() {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        val current = _playback.value.playbackSpeed
        val idx = speeds.indexOfFirst { kotlin.math.abs(it - current) < 0.05f }
        val next = speeds[(idx + 1) % speeds.size]
        _playback.update { it.copy(playbackSpeed = next) }
        youtubeBridge.setPlaybackRate(next)
        emitMessage("Playback speed set to ${next}x")
    }

    fun selectHomeMood(mood: String, fetchLive: Boolean = true) {
        val relaxOn = _playback.value.nightRelaxEnabled
        _playback.update { it.copy(selectedHomeMood = mood) }
        _recommendedMoodCards.value = CuratedMusicCatalog.getCuratedCardsForMood(mood, relaxOn)
        loadAiMoodRecommendations(mood)

        if (fetchLive && _playback.value.isOnline) {
            val query = CuratedMusicCatalog.searchQueryForMood(mood, relaxOn)
            viewModelScope.launch {
                _isMoodFeedLoading.value = true
                YouTubeSearchClient.search(query, maxResults = 8).onSuccess { results ->
                    if (results.isNotEmpty() && _playback.value.selectedHomeMood == mood) {
                        val liveCards = results.mapIndexed { idx, res ->
                            MoodVideoCard(
                                id = "live_${mood}_$idx",
                                title = res.title,
                                artist = res.channelTitle,
                                language = if (mood in listOf("Telugu", "Hindi", "English")) mood else "YouTube",
                                moodTag = mood,
                                videoId = res.videoId,
                                searchQuery = res.title,
                                durationSeconds = res.durationSeconds,
                                isLiveSearchResolved = true,
                                customThumbnailUrl = res.thumbnailUrl
                            )
                        }
                        val curated = CuratedMusicCatalog.getCuratedCardsForMood(mood, relaxOn)
                        _recommendedMoodCards.value = (liveCards + curated).distinctBy { it.videoId + it.title }
                    }
                }
                _isMoodFeedLoading.value = false
            }
        }
    }

    fun toggleNightRelax() {
        val newEnabled = !_playback.value.nightRelaxEnabled
        val nextMood = if (newEnabled) "Night Relax" else "Morning Mix"
        _playback.update { it.copy(nightRelaxEnabled = newEnabled, selectedHomeMood = nextMood) }
        if (newEnabled) {
            selectDjPreset(DjPreset.BATH_SPA)
            emitMessage("Night Relax ON — warm acoustic EQ & soothing songs active.")
        } else {
            selectDjPreset(DjPreset.HOME_THEATRE_BASS)
            emitMessage("Night Relax OFF — Morning & Theatre energy restored.")
        }
        selectHomeMood(nextMood, fetchLive = _playback.value.isOnline)
    }

    fun refreshMoodRecommendations() {
        val mood = _playback.value.selectedHomeMood
        val current = _recommendedMoodCards.value
        if (_playback.value.isOnline) {
            selectHomeMood(mood, fetchLive = true)
            emitMessage("Refreshing $mood video songs…")
        } else {
            _recommendedMoodCards.value = current.shuffled()
            emitMessage("Shuffled offline curated $mood mixes.")
        }
    }

    fun playCuratedMoodCard(card: MoodVideoCard) {
        if (card.isLiveSearchResolved) {
            val allLive = _recommendedMoodCards.value.filter { it.isLiveSearchResolved }
            val startIdx = allLive.indexOfFirst { it.videoId == card.videoId }.coerceAtLeast(0)
            val results = allLive.map {
                YouTubeSearchResult(
                    videoId = it.videoId,
                    title = it.title,
                    channelTitle = it.artist,
                    durationText = TimeFormatters.formatSeconds(it.durationSeconds),
                    durationSeconds = it.durationSeconds,
                    thumbnailUrl = it.thumbnailUrl
                )
            }
            if (results.isNotEmpty()) {
                playYouTubeSearchQueue(results, startIndex = startIdx, queryLabel = card.moodTag)
                return
            }
        }

        if (_playback.value.isOnline) {
            searchYouTube(card.searchQuery, autoPlayFirst = true) { result ->
                if (result.isFailure) {
                    playStandaloneCardFallback(card)
                }
            }
        } else {
            playStandaloneCardFallback(card)
        }
    }

    private fun playStandaloneCardFallback(card: MoodVideoCard) {
        val song = SongItem(
            id = -90L,
            playlistId = -2L,
            title = card.title,
            artist = card.artist,
            youtubeUrl = card.youtubeUrl,
            youtubeVideoId = card.videoId,
            durationSeconds = card.durationSeconds,
            position = 0
        )
        loadStandaloneOrPlaylistSong(
            song = song,
            playlistId = getActivePlaylist()?.id ?: _playback.value.activePlaylistId,
            playlistName = "${card.language} • ${card.moodTag}",
            songIndex = 0,
            autoPlay = true,
            isSearchQueueActive = true,
            activeSearchQuery = card.title,
            activeQueueSongs = listOf(song)
        )
    }

    fun saveCuratedCardToPlaylist(card: MoodVideoCard, targetPlaylistId: Long? = null) {
        val targetId = targetPlaylistId ?: getActivePlaylist()?.id ?: return
        viewModelScope.launch {
            runCatching {
                playlistRepository.addYouTubeSong(
                    playlistId = targetId,
                    youtubeUrl = card.youtubeUrl,
                    title = card.title,
                    artist = card.artist,
                    durationSeconds = card.durationSeconds
                )
            }.onSuccess {
                val targetName = playlists.value.firstOrNull { it.id == targetId }?.name ?: "playlist"
                emitMessage("Saved \"${card.title}\" to $targetName.")
            }.onFailure { err ->
                emitMessage(err.message ?: "Unable to save track.")
            }
        }
    }

    fun songIdentityKey(song: SongItem): String {
        return song.youtubeVideoId?.takeIf { it.isNotBlank() } ?: song.title.trim().lowercase()
    }

    fun toggleFavoriteCurrentSong() {
        val song = _playback.value.currentSong ?: return
        val key = songIdentityKey(song)
        val favPlaylist = playlists.value.firstOrNull { it.name.contains("Favorite", ignoreCase = true) }
            ?: playlists.value.lastOrNull()
        val currentlyFav = key in _favoriteSongKeys.value

        if (currentlyFav && favPlaylist != null) {
            val matchingSong = favPlaylist.songs.firstOrNull { songIdentityKey(it) == key }
            _favoriteSongKeys.update { it - key }
            if (matchingSong != null && matchingSong.id > 0L) {
                viewModelScope.launch {
                    playlistRepository.removeSong(favPlaylist.id, matchingSong.id)
                }
            }
            emitMessage("Removed \"${song.title}\" from Favorites.")
        } else {
            _favoriteSongKeys.update { it + key }
            if (favPlaylist != null) {
                addCurrentSongToActivePlaylist(favPlaylist.id)
            } else {
                emitMessage("Marked \"${song.title}\" as Favorite.")
            }
        }
    }

    /**
     * Google Play Policy compliant Offline Bookmark / Cue Save:
     * Never downloads or rips copyrighted YouTube streams; saves track cue to local "Saved Offline Cues" playlist.
     */
    fun saveOfflineCueCurrentSong() {
        val song = _playback.value.currentSong ?: return
        val key = songIdentityKey(song)
        viewModelScope.launch {
            val existing = playlists.value.firstOrNull { it.name.equals("Saved Offline Cues", ignoreCase = true) }
            val targetPlaylistId = existing?.id ?: playlistRepository.createPlaylist(
                name = "Saved Offline Cues",
                description = "Bookmarked cues & tracks ready for quick replay or YouTube App"
            )
            val alreadyInList = existing?.songs?.any { songIdentityKey(it) == key } == true
            if (!alreadyInList) {
                if (song.youtubeUrl != null) {
                    playlistRepository.addYouTubeSong(
                        playlistId = targetPlaylistId,
                        youtubeUrl = song.youtubeUrl,
                        title = song.title,
                        artist = song.artist,
                        durationSeconds = song.durationSeconds
                    )
                } else {
                    playlistRepository.addManualSong(
                        playlistId = targetPlaylistId,
                        title = song.title,
                        artist = song.artist,
                        durationSeconds = song.durationSeconds
                    )
                }
            }
            _offlineSavedKeys.update { it + key }
            emitMessage("Saved \"${song.title}\" to Saved Offline Cues. Use YouTube App for official offline downloads.")
        }
    }

    fun shareCurrentSong() {
        val song = _playback.value.currentSong
        if (song == null) {
            emitMessage("Select a song first to share.")
            return
        }
        val link = song.youtubeUrl ?: song.youtubeVideoId?.let { YouTubeUtils.normalizeWatchUrl(it) }
        val shareText = if (link != null) {
            "Listening to \"${song.title}\" by ${song.artist} on AURASONIC: $link"
        } else {
            "Listening to \"${song.title}\" by ${song.artist} on AURASONIC!"
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, song.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(sendIntent, "Share Song via AURASONIC").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val started = runCatching {
            getApplication<Application>().startActivity(chooser)
            true
        }.getOrDefault(false)
        if (!started) {
            emitMessage("No share apps available on this device.")
        }
    }

    fun searchLyricsOnline(song: SongItem) {
        val query = "${song.title} ${song.artist} lyrics"
        val url = "https://www.google.com/search?q=${Uri.encode(query)}"
        val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val started = runCatching {
            getApplication<Application>().startActivity(intent)
            true
        }.getOrDefault(false)
        if (!started) {
            emitMessage("Unable to open web browser for lyrics search.")
        }
    }

    private fun loadContinueListeningLiveFeed() {
        viewModelScope.launch {
            val teluguQuery = CuratedMusicCatalog.searchQueryForMood("Telugu", _playback.value.nightRelaxEnabled)
            YouTubeSearchClient.search(teluguQuery, maxResults = 6).onSuccess { results ->
                if (results.isNotEmpty()) {
                    val liveContinue = results.mapIndexed { idx, res ->
                        MoodVideoCard(
                            id = "continue_live_$idx",
                            title = res.title,
                            artist = res.channelTitle,
                            language = "Telugu",
                            moodTag = "Continue Listening",
                            videoId = res.videoId,
                            searchQuery = res.title,
                            durationSeconds = res.durationSeconds,
                            isLiveSearchResolved = true,
                            customThumbnailUrl = res.thumbnailUrl
                        )
                    }
                    refreshContinueListeningFromRecent(liveFallback = liveContinue)
                }
            }
        }
    }

    private fun refreshContinueListeningFromRecent(liveFallback: List<MoodVideoCard> = emptyList()) {
        val recent = recentlyPlayed.value
        val mappedRecent = recent.mapIndexedNotNull { idx, song ->
            val vid = song.effectiveVideoId ?: return@mapIndexedNotNull null
            MoodVideoCard(
                id = "recent_${song.id}_$idx",
                title = song.title,
                artist = song.artist,
                language = "Recent",
                moodTag = "Continue Listening",
                videoId = vid,
                searchQuery = "${song.title} ${song.artist}",
                durationSeconds = song.durationSeconds,
                isLiveSearchResolved = true,
                customThumbnailUrl = song.thumbnailUrl
            )
        }
        val curatedDefaults = CuratedMusicCatalog.getCuratedCardsForMood("Telugu", nightRelaxOn = false)
        _continueListeningCards.value = (mappedRecent + liveFallback + curatedDefaults)
            .distinctBy { it.videoId + it.title.lowercase() }
            .take(8)
    }

    private fun syncSavedTrackKeysFromPlaylists(list: List<PlaylistItem>) {
        val favKeys = list.firstOrNull { it.name.contains("Favorite", ignoreCase = true) }
            ?.songs?.map(::songIdentityKey)?.toSet().orEmpty()
        val offlineKeys = list.firstOrNull { it.name.equals("Saved Offline Cues", ignoreCase = true) }
            ?.songs?.map(::songIdentityKey)?.toSet().orEmpty()
        _favoriteSongKeys.value = favKeys
        _offlineSavedKeys.value = offlineKeys
    }

    private fun updateWeeklyStatsSnapshot(list: List<PlaylistItem>) {
        val recent = recentlyPlayed.value
        val allSongs = list.flatMap { it.songs } + recent
        val totalSeconds = allSongs.sumOf { it.durationSeconds }.coerceAtLeast(1800)
        val minutes = (totalSeconds / 60).coerceAtLeast(45)
        val combinedTitles = allSongs.joinToString(" ") { "${it.title} ${it.artist}" }.lowercase()
        val topLang = when {
            combinedTitles.contains("telugu") || combinedTitles.contains("ram") || combinedTitles.contains("odiyamma") -> "Telugu & Multi-Mood"
            combinedTitles.contains("hindi") || combinedTitles.contains("kesariya") || combinedTitles.contains("arijit") -> "Hindi & Acoustic"
            else -> "Telugu, Hindi & English"
        }
        val preset = djMixerEngine.state.value.selectedPreset.label
        _weeklyStats.value = WeeklyListeningStats(
            totalMinutesPlayed = minutes,
            songsPlayedCount = (recent.size + allSongs.size).coerceAtLeast(8),
            topLanguage = topLang,
            favoritePresetLabel = preset,
            playlistCount = list.size.coerceAtLeast(1),
            aiSummary = "Sample AI Insight: You enjoy $topLang mixes powered by $preset EQ (${djMixerEngine.state.value.bassLevel}% bass)."
        )
    }

    // DJ Mixer & Equalizer Controls
    fun openDjEqualizer() {
        _showDjEqualizerSheet.value = true
    }

    fun dismissDjEqualizer() {
        _showDjEqualizerSheet.value = false
    }

    fun setDjEqEnabled(enabled: Boolean) {
        val current = djMixerEngine.state.value
        djMixerEngine.applyPersistedState(
            eqEnabled = enabled,
            preset = current.selectedPreset,
            bass = current.bassLevel,
            voice = current.voiceLevel,
            bgm = current.bgmLevel,
            gain = current.loudnessGain
        )
        viewModelScope.launch {
            settingsRepository.saveDjMixerConfig(
                eqEnabled = enabled,
                preset = current.selectedPreset,
                bass = current.bassLevel,
                voice = current.voiceLevel,
                bgm = current.bgmLevel,
                gain = current.loudnessGain
            )
        }
    }

    fun selectDjPreset(preset: DjPreset) {
        djMixerEngine.applyPersistedState(
            eqEnabled = true,
            preset = preset,
            bass = preset.bass,
            voice = preset.voice,
            bgm = preset.bgm,
            gain = preset.gain
        )
        viewModelScope.launch {
            settingsRepository.saveDjMixerConfig(
                eqEnabled = true,
                preset = preset,
                bass = preset.bass,
                voice = preset.voice,
                bgm = preset.bgm,
                gain = preset.gain
            )
        }
        emitMessage("DJ EQ: ${preset.label} applied.")
    }

    fun updateDjLevels(bass: Int, voice: Int, bgm: Int, gain: Int) {
        val currentPreset = djMixerEngine.state.value.selectedPreset
        djMixerEngine.applyPersistedState(
            eqEnabled = true,
            preset = currentPreset,
            bass = bass,
            voice = voice,
            bgm = bgm,
            gain = gain
        )
        viewModelScope.launch {
            settingsRepository.saveDjMixerConfig(
                eqEnabled = true,
                preset = currentPreset,
                bass = bass,
                voice = voice,
                bgm = bgm,
                gain = gain
            )
        }
    }

    fun setAiAutoEqEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setAiAutoEqEnabled(enabled)
        if (enabled) {
            runAiAutoTuneEq(silent = true)
            emitMessage("AI DJ Auto-Adjust enabled for every song.")
        }
    }

    fun runAiAutoTuneEq(silent: Boolean = false, onDone: ((String) -> Unit)? = null) {
        val song = _playback.value.currentSong
        viewModelScope.launch {
            if (!silent) _isAiLoading.value = true
            aiRepository.recommendDjEqForTrack(
                songTitle = song?.title,
                artist = song?.artist,
                moodHint = _playback.value.activePlaylistName
            ).onSuccess { rec ->
                _aiEqRecommendation.value = rec
                djMixerEngine.applyPersistedState(
                    eqEnabled = true,
                    preset = rec.preset,
                    bass = rec.bass,
                    voice = rec.voice,
                    bgm = rec.bgm,
                    gain = rec.gain
                )
                settingsRepository.saveDjMixerConfig(
                    eqEnabled = true,
                    preset = rec.preset,
                    bass = rec.bass,
                    voice = rec.voice,
                    bgm = rec.bgm,
                    gain = rec.gain
                )
                if (!silent) {
                    emitMessage("AI DJ tuned EQ (${rec.preset.label}) for ${song?.title ?: "playback"}.")
                }
                onDone?.invoke(rec.reasoning)
            }.onFailure { err ->
                val msg = err.message ?: "Unable to tune EQ."
                if (!silent) emitMessage(msg)
                onDone?.invoke(msg)
            }
            if (!silent) _isAiLoading.value = false
        }
    }

    // Playlist Management
    fun createPlaylist(name: String, description: String) {
        if (name.isBlank()) {
            emitMessage("Playlist name cannot be empty.")
            return
        }
        viewModelScope.launch {
            val newId = playlistRepository.createPlaylist(name, description)
            emitMessage("Created playlist \"$name\".")
            selectPlaylist(newId, autoPlay = false)
        }
    }

    fun deletePlaylist(playlist: PlaylistItem) {
        if (playlists.value.size <= 1) {
            emitMessage("At least one playlist must remain.")
            return
        }
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlist.id)
            emitMessage("Deleted \"${playlist.name}\".")
        }
    }

    fun addYouTubeSong(playlistId: Long, rawUrl: String, customTitle: String, customArtist: String) {
        val videoId = YouTubeUtils.extractVideoId(rawUrl)
        if (videoId == null) {
            emitMessage("Invalid YouTube link. Paste a valid youtube.com or youtu.be URL.")
            return
        }
        viewModelScope.launch {
            var resolvedTitle = customTitle.trim()
            var resolvedArtist = customArtist.trim()
            if (resolvedTitle.isEmpty()) {
                val meta = YouTubeUtils.fetchOEmbedMetadata(rawUrl).getOrNull()
                if (meta != null) {
                    resolvedTitle = meta.title
                    if (resolvedArtist.isEmpty()) resolvedArtist = meta.author
                } else {
                    resolvedTitle = "YouTube Track ($videoId)"
                }
            }
            if (resolvedArtist.isEmpty()) resolvedArtist = "YouTube"
            playlistRepository.addYouTubeSong(
                playlistId = playlistId,
                youtubeUrl = rawUrl,
                title = resolvedTitle,
                artist = resolvedArtist
            )
            emitMessage("Added \"$resolvedTitle\" from YouTube.")
        }
    }

    fun addManualSong(playlistId: Long, title: String, artist: String, durationMinutes: Int, durationSeconds: Int) {
        if (title.isBlank()) {
            emitMessage("Song title cannot be empty.")
            return
        }
        val totalSec = (durationMinutes.coerceAtLeast(0) * 60 + durationSeconds.coerceIn(0, 59)).coerceAtLeast(15)
        viewModelScope.launch {
            playlistRepository.addManualSong(
                playlistId = playlistId,
                title = title,
                artist = artist.ifBlank { "Manual Track" },
                durationSeconds = totalSec
            )
            emitMessage("Added \"$title\" to playlist.")
        }
    }

    fun updateSongTitle(song: SongItem, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            playlistRepository.updateSongTitle(song.id, newTitle)
            emitMessage("Updated song title to \"$newTitle\".")
        }
    }

    fun removeSong(playlistId: Long, song: SongItem) {
        if (settings.value.queueLocked || _playback.value.isBathMode) {
            emitMessage("Queue Lock is active. Unlock queue to remove songs.")
            return
        }
        viewModelScope.launch {
            playlistRepository.removeSong(playlistId, song.id)
            emitMessage("Removed \"${song.title}\".")
        }
    }

    fun moveSongUp(playlistId: Long, index: Int) {
        if (settings.value.queueLocked || _playback.value.isBathMode) {
            emitMessage("Queue Lock is active. Unlock queue to rearrange songs.")
            return
        }
        if (index <= 0) return
        viewModelScope.launch {
            playlistRepository.moveSong(playlistId, index, index - 1)
        }
    }

    fun moveSongDown(playlistId: Long, index: Int, listSize: Int) {
        if (settings.value.queueLocked || _playback.value.isBathMode) {
            emitMessage("Queue Lock is active. Unlock queue to rearrange songs.")
            return
        }
        if (index < 0 || index >= listSize - 1) return
        viewModelScope.launch {
            playlistRepository.moveSong(playlistId, index, index + 1)
        }
    }

    // Custom Voice Commands
    fun addCustomVoiceCommand(triggerPhrase: String, mappedCommand: String) {
        val cleanTrigger = triggerPhrase.trim()
        val cleanMapped = mappedCommand.trim()
        if (cleanTrigger.isEmpty() || cleanMapped.isEmpty()) {
            emitMessage("Enter both a trigger phrase and target command.")
            return
        }
        viewModelScope.launch {
            val nextId = (customCommands.value.maxOfOrNull { it.id } ?: 0L) + 1L
            val updated = customCommands.value + CustomVoiceCommand(
                id = nextId,
                triggerPhrase = cleanTrigger,
                mappedCommand = cleanMapped
            )
            settingsRepository.saveCustomCommands(updated)
            emitMessage("Saved custom voice command \"$cleanTrigger\".")
        }
    }

    fun deleteCustomVoiceCommand(id: Long) {
        viewModelScope.launch {
            val updated = customCommands.value.filterNot { it.id == id }
            settingsRepository.saveCustomCommands(updated)
            emitMessage("Removed custom voice command.")
        }
    }

    // Settings updates
    fun setVoiceLanguage(languageTag: String) = viewModelScope.launch {
        settingsRepository.setVoiceLanguage(languageTag)
    }

    fun setVoiceResponsesEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setVoiceResponsesEnabled(enabled)
    }

    fun setAutoNextEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setAutoNextEnabled(enabled)
    }

    fun setShuffleEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setShuffleEnabled(enabled)
    }

    fun toggleShuffle() = setShuffleEnabled(!settings.value.shuffleEnabled)

    fun setRepeatMode(mode: RepeatMode) = viewModelScope.launch {
        settingsRepository.setRepeatMode(mode)
    }

    fun cycleRepeatMode(): RepeatMode {
        val next = when (settings.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        setRepeatMode(next)
        return next
    }

    fun setQueueLocked(locked: Boolean) = viewModelScope.launch {
        settingsRepository.setQueueLocked(locked)
    }

    fun toggleQueueLock() = setQueueLocked(!settings.value.queueLocked)

    fun setDefaultPlaylistId(playlistId: Long) = viewModelScope.launch {
        settingsRepository.setDefaultPlaylistId(playlistId)
    }

    fun setThemeStyle(style: AppThemeStyle) = viewModelScope.launch {
        settingsRepository.setThemeStyle(style)
    }

    fun cycleThemeStyle() {
        val entries = AppThemeStyle.entries
        val next = entries[(entries.indexOf(settings.value.themeStyle) + 1) % entries.size]
        setThemeStyle(next)
        emitMessage("Theme: ${next.label}")
    }

    fun setKeepScreenAwake(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setKeepScreenAwake(enabled)
    }

    fun setBackgroundAudioEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setBackgroundAudioEnabled(enabled)
        syncBackgroundPlaybackService(_playback.value, enabled)
        emitMessage(
            if (enabled) "Screen-off background audio enabled."
            else "Background audio service disabled."
        )
    }

    fun setSleepTimerMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsRepository.setSleepTimerMinutes(minutes)
        }
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _playback.update { it.copy(sleepTimerRemainingSeconds = 0) }
            return
        }
        _playback.update { it.copy(sleepTimerRemainingSeconds = minutes * 60) }
        sleepTimerJob = viewModelScope.launch {
            while (_playback.value.sleepTimerRemainingSeconds > 0) {
                delay(1000L)
                val remaining = _playback.value.sleepTimerRemainingSeconds - 1
                _playback.update { it.copy(sleepTimerRemainingSeconds = remaining) }
                if (remaining == 0) {
                    pausePlayback()
                    val currentSettings = settings.value
                    if (currentSettings.voiceResponsesEnabled) {
                        voiceControlManager.speak(
                            "Sleep timer complete. Playback paused.",
                            currentSettings.voiceLanguage
                        )
                    }
                    emitMessage("Sleep timer ended. Playback paused.")
                    break
                }
            }
        }
    }

    // Voice Control Entrypoints
    fun startVoiceListening() {
        voiceControlManager.startListening(settings.value.voiceLanguage)
    }

    fun stopVoiceListening() {
        voiceControlManager.stopListening()
    }

    fun onMicPermissionResult(granted: Boolean) {
        voiceControlManager.refreshCapabilityState()
        if (granted) {
            startVoiceListening()
        } else {
            emitMessage("Microphone permission denied. Enable it in Settings to use voice commands.")
        }
    }

    fun runCommandDefinition(definition: VoiceCommandDefinition) {
        val sample = when (definition.id) {
            "cmd_play_song_query" -> "Play Telugu songs"
            "cmd_search_song" -> "Search relaxing piano"
            else -> definition.phrase
        }
        executeVoiceTranscript(sample)
    }

    fun executeVoiceTranscript(transcript: String) {
        val action = VoiceCommandParser.parse(
            rawTranscript = transcript,
            customCommands = customCommands.value,
            knownPlaylistNames = playlists.value.map { it.name }
        )
        val currentSettings = settings.value
        val active = getActivePlaylist()

        when (action) {
            is ParsedVoiceAction.SearchYouTube -> {
                if (!_playback.value.isOnline) {
                    recordAndSpeak(
                        transcript,
                        "Cannot search YouTube while offline.",
                        currentSettings,
                        isError = true
                    )
                    return
                }
                exitBathMode()
                _navigationEvents.tryEmit(SonicRoutes.SEARCH)
                searchYouTube(action.query, autoPlayFirst = false) { result ->
                    result.onSuccess { items ->
                        recordAndSpeak(
                            transcript,
                            "Found ${items.size} YouTube results for \"${action.query}\".",
                            currentSettings,
                            isError = false
                        )
                    }.onFailure { err ->
                        recordAndSpeak(
                            transcript,
                            err.message ?: "YouTube search failed for \"${action.query}\".",
                            currentSettings,
                            isError = true
                        )
                    }
                }
                return
            }

            is ParsedVoiceAction.PlayYouTubeQuery -> {
                if (!_playback.value.isOnline) {
                    recordAndSpeak(
                        transcript,
                        "Cannot search and play YouTube while offline.",
                        currentSettings,
                        isError = true
                    )
                    return
                }
                viewModelScope.launch {
                    aiRepository.interpretMusicRequest(transcript, _playback.value.currentSong?.title)
                        .onSuccess { _aiInsight.value = it }
                }
                searchYouTube(action.query, autoPlayFirst = true) { result ->
                    result.onSuccess { items ->
                        val top = items.firstOrNull()
                        val msg = if (top != null) {
                            "Playing ${top.title}. Queued ${items.size} YouTube songs line by line."
                        } else {
                            "No YouTube results found for \"${action.query}\"."
                        }
                        recordAndSpeak(transcript, msg, currentSettings, isError = top == null)
                    }.onFailure { err ->
                        recordAndSpeak(
                            transcript,
                            err.message ?: "Could not play \"${action.query}\" from YouTube.",
                            currentSettings,
                            isError = true
                        )
                    }
                }
                return
            }

            ParsedVoiceAction.AddCurrentSongToPlaylist -> {
                val song = _playback.value.currentSong
                if (song == null) {
                    recordAndSpeak(
                        transcript,
                        "No active song to add to your playlist.",
                        currentSettings,
                        isError = true
                    )
                } else {
                    addCurrentSongToActivePlaylist()
                    val playlistName = active?.name ?: "your playlist"
                    recordAndSpeak(
                        transcript,
                        "Added ${song.title} to $playlistName.",
                        currentSettings,
                        isError = false
                    )
                }
                return
            }

            else -> Unit
        }

        var resultMessage = ""
        var isError = false
        val activeQueue = activeQueueList()

        when (action) {
            ParsedVoiceAction.Play -> {
                if (activeQueue.isEmpty()) {
                    resultMessage = "Your playlist is empty."
                    isError = true
                } else {
                    playOrResume()
                    resultMessage = "Playing your queue."
                }
            }
            ParsedVoiceAction.Pause -> {
                pausePlayback()
                resultMessage = "Playback paused."
            }
            ParsedVoiceAction.Resume -> {
                if (activeQueue.isEmpty()) {
                    resultMessage = "Your playlist is empty."
                    isError = true
                } else {
                    playOrResume()
                    resultMessage = "Resuming playback."
                }
            }
            ParsedVoiceAction.NextSong -> {
                if (activeQueue.isEmpty()) {
                    resultMessage = "Your playlist is empty."
                    isError = true
                } else if (nextSong(autoPlay = true)) {
                    resultMessage = "Moving to the next song."
                } else {
                    resultMessage = "Already at the last song."
                }
            }
            ParsedVoiceAction.SkipSong -> {
                if (activeQueue.isEmpty()) {
                    resultMessage = "Your playlist is empty."
                    isError = true
                } else if (nextSong(autoPlay = true)) {
                    resultMessage = "Skipping this song."
                } else {
                    resultMessage = "No more songs in queue to skip to."
                }
            }
            ParsedVoiceAction.PreviousSong -> {
                if (activeQueue.isEmpty()) {
                    resultMessage = "Your playlist is empty."
                    isError = true
                } else {
                    previousSong(autoPlay = true)
                    resultMessage = "Playing previous song."
                }
            }
            is ParsedVoiceAction.StartPlaylistByQuery -> {
                val found = playlists.value.firstOrNull {
                    it.name.contains(action.query, ignoreCase = true)
                }
                if (found == null) {
                    resultMessage = "Could not find a playlist matching ${action.query}."
                    isError = true
                } else if (found.songs.isEmpty()) {
                    selectPlaylist(found.id, autoPlay = false, allowDuringBathMode = true)
                    resultMessage = "Your playlist is empty."
                    isError = true
                } else {
                    selectPlaylist(found.id, autoPlay = true, allowDuringBathMode = true)
                    resultMessage = when {
                        found.name.contains("bath", true) -> "Starting Bath Playlist."
                        found.name.contains("theatre", true) -> "Starting Home Theatre playlist."
                        found.name.contains("relax", true) -> "Playing relaxing music."
                        else -> "Starting ${found.name}."
                    }
                }
            }
            ParsedVoiceAction.PlayCurrentPlaylist -> {
                if (active == null || active.songs.isEmpty()) {
                    resultMessage = "Your playlist is empty."
                    isError = true
                } else {
                    selectPlaylist(active.id, autoPlay = true, allowDuringBathMode = true)
                    resultMessage = "Playing your playlist."
                }
            }
            ParsedVoiceAction.PlayFirstSong -> {
                if (activeQueue.isEmpty()) {
                    resultMessage = "Your playlist is empty."
                    isError = true
                } else {
                    playActiveQueueAt(0)
                    resultMessage = "Playing song number 1."
                }
            }
            is ParsedVoiceAction.PlaySongNumber -> {
                if (activeQueue.isEmpty()) {
                    resultMessage = "Your playlist is empty."
                    isError = true
                } else if (action.oneBasedIndex > activeQueue.size) {
                    resultMessage = "Your queue only has ${activeQueue.size} songs."
                    isError = true
                } else {
                    val idx = action.oneBasedIndex - 1
                    playActiveQueueAt(idx)
                    resultMessage = "Playing song number ${action.oneBasedIndex}."
                }
            }
            ParsedVoiceAction.VolumeUp -> {
                val updated = audioRoutingManager.adjustVolumeUp()
                resultMessage = "Volume raised to $updated percent."
            }
            ParsedVoiceAction.VolumeDown -> {
                audioRoutingManager.adjustVolumeDown()
                resultMessage = "Volume lowered."
            }
            ParsedVoiceAction.Mute -> {
                audioRoutingManager.setMuted(true)
                resultMessage = "Audio muted."
            }
            ParsedVoiceAction.Unmute -> {
                audioRoutingManager.setMuted(false)
                resultMessage = "Audio unmuted."
            }
            ParsedVoiceAction.ShuffleOn -> {
                setShuffleEnabled(true)
                resultMessage = "Shuffle enabled."
            }
            ParsedVoiceAction.ShuffleOff -> {
                setShuffleEnabled(false)
                resultMessage = "Shuffle turned off."
            }
            ParsedVoiceAction.RepeatCycleOrOn -> {
                val nextMode = if (currentSettings.repeatMode == RepeatMode.OFF) RepeatMode.ALL else cycleRepeatMode()
                if (currentSettings.repeatMode == RepeatMode.OFF) setRepeatMode(RepeatMode.ALL)
                resultMessage = when (nextMode) {
                    RepeatMode.ALL -> "Repeat set to all."
                    RepeatMode.ONE -> "Repeating current song."
                    RepeatMode.OFF -> "Repeat turned off."
                }
            }
            ParsedVoiceAction.RepeatOff -> {
                setRepeatMode(RepeatMode.OFF)
                resultMessage = "Repeat turned off."
            }
            ParsedVoiceAction.StopMusic -> {
                stopPlayback()
                resultMessage = "Music stopped."
            }
            ParsedVoiceAction.ShowPlaylist -> {
                exitBathMode()
                _navigationEvents.tryEmit(SonicRoutes.PLAYLISTS)
                resultMessage = "Showing your playlists."
            }
            ParsedVoiceAction.OpenCommands -> {
                exitBathMode()
                _navigationEvents.tryEmit(SonicRoutes.COMMANDS)
                resultMessage = "Opening voice commands."
            }
            ParsedVoiceAction.OpenYouTubeApp -> {
                openYouTubeApp()
                resultMessage = "Opening YouTube."
            }
            ParsedVoiceAction.WhatSongIsPlaying -> {
                val song = _playback.value.currentSong
                resultMessage = if (song == null) {
                    "No song is currently selected."
                } else {
                    "Now playing ${song.title} by ${song.artist}."
                }
            }
            ParsedVoiceAction.HowMuchTimeIsLeft -> {
                val state = _playback.value
                resultMessage = if (state.currentSong == null) {
                    "No active track right now."
                } else {
                    "${TimeFormatters.formatSpokenRemaining(state.remainingSeconds)} remaining."
                }
            }
            ParsedVoiceAction.StartBathMode -> {
                enterBathMode()
                resultMessage = "Bath Mode activated. Auto-playing queue."
            }
            ParsedVoiceAction.ExitBathMode -> {
                exitBathMode()
                resultMessage = "Exiting Bath Mode."
            }
            ParsedVoiceAction.OpenEqualizer -> {
                openDjEqualizer()
                resultMessage = "Opening DJ Mixer Equalizer."
            }
            ParsedVoiceAction.BassBoostUp -> {
                val cur = djMixerEngine.state.value
                val boosted = (cur.bassLevel + 20).coerceIn(75, 100)
                updateDjLevels(boosted, cur.voiceLevel, cur.bgmLevel, (cur.loudnessGain + 10).coerceAtMost(85))
                resultMessage = "Bass boosted to $boosted percent."
            }
            ParsedVoiceAction.FullBassMode -> {
                selectDjPreset(DjPreset.FULL_BASS)
                resultMessage = "Full Bass subwoofer mode activated."
            }
            ParsedVoiceAction.VocalFocusMode -> {
                selectDjPreset(DjPreset.VOCAL_CLARITY)
                resultMessage = "Voice clarity focus activated."
            }
            ParsedVoiceAction.BgmFocusMode -> {
                selectDjPreset(DjPreset.BGM_INSTRUMENTAL)
                resultMessage = "BGM and instrument focus activated."
            }
            ParsedVoiceAction.EnableAudioOnlyMode -> {
                enterAudioOnlyMode()
                resultMessage = "Audio-only background mode active. Safe to turn off your screen."
            }
            ParsedVoiceAction.DisableAudioOnlyMode -> {
                exitAudioOnlyMode()
                resultMessage = "Showing video player."
            }
            ParsedVoiceAction.EnterFullScreen -> {
                setFullScreenMode(true)
                resultMessage = "Cinema full-screen activated."
            }
            ParsedVoiceAction.ExitFullScreen -> {
                exitFullScreenMode()
                resultMessage = "Exited full-screen mode."
            }
            ParsedVoiceAction.AiAutoTuneEq -> {
                runAiAutoTuneEq()
                resultMessage = "AI DJ tuning equalizer for the current song."
            }
            is ParsedVoiceAction.SearchYouTube,
            is ParsedVoiceAction.PlayYouTubeQuery,
            ParsedVoiceAction.AddCurrentSongToPlaylist -> Unit
            is ParsedVoiceAction.Unknown -> {
                resultMessage = "Unrecognized command: \"${action.rawText}\". Check Command Center for supported phrases."
                isError = true
            }
        }

        recordAndSpeak(transcript, resultMessage, currentSettings, isError)
    }

    private fun recordAndSpeak(
        transcript: String,
        resultMessage: String,
        currentSettings: UserSettings,
        isError: Boolean
    ) {
        val entry = AssistantHistoryEntry(
            id = System.currentTimeMillis(),
            timestampLabel = historyTimeFormatter.format(Date()),
            commandText = transcript,
            responseText = resultMessage,
            isError = isError
        )
        _assistantHistory.update { list -> (listOf(entry) + list).take(25) }

        voiceControlManager.recordCommandResult(
            detectedCommand = transcript,
            executionResult = resultMessage,
            spokenFeedback = resultMessage,
            voiceResponsesEnabled = currentSettings.voiceResponsesEnabled,
            languageTag = currentSettings.voiceLanguage,
            isError = isError
        )
    }

    private fun emitMessage(msg: String) {
        _snackbarEvents.tryEmit(msg)
    }

    override fun onCleared() {
        super.onCleared()
        manualTimerJob?.cancel()
        sleepTimerJob?.cancel()
        audioRoutingManager.stopObserving()
        djMixerEngine.release()
        SonicPlaybackService.syncState(
            context = getApplication(),
            shouldRun = false,
            title = "",
            artist = "",
            isPlaying = false
        )
        networkMonitor.stop()
        voiceControlManager.release()
    }
}
