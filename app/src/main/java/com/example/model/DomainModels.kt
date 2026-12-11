package com.example.model

import com.example.util.YouTubeUtils

enum class RepeatMode(val label: String) {
    OFF("Off"),
    ALL("Repeat All"),
    ONE("Repeat One")
}

enum class AppThemeStyle(val label: String, val subtitle: String) {
    NEON_OBSIDIAN("Neon Obsidian", "Official AURASONIC neon purple, cyan & gold glow"),
    SPOTIFY_DARK("Spotify Emerald", "Spotify-inspired #1DB954 green on deep charcoal"),
    BEAT_THEATRE("Theatre Beat Sync", "Dynamic cinema lights that change & pulse to song beat"),
    MIDNIGHT_VIOLET("Midnight Violet", "Neon purple & magenta theatre glow"),
    CYBER_CYAN("Cyber Cyan", "Ice cyan & deep cobalt lighting")
}

enum class PlaybackSourceType {
    YOUTUBE,
    MANUAL_TIMER
}

enum class PlayerConnectionStatus(val label: String) {
    IDLE("Ready"),
    LOADING("Connecting to YouTube…"),
    PLAYING("Playing"),
    PAUSED("Paused"),
    BUFFERING("Buffering…"),
    ENDED("Track Finished"),
    ERROR("Playback Error"),
    MANUAL_ACTIVE("Track Timer Active"),
    OPENED_EXTERNALLY("Opened in YouTube")
}

data class AudioOutputDevice(
    val id: Int,
    val name: String,
    val typeLabel: String,
    val isExternalHomeTheatre: Boolean,
    val isBluetooth: Boolean,
    val isHdmiOrCast: Boolean
)

data class AudioSystemState(
    val volumePercent: Int = 50,
    val isMuted: Boolean = false,
    val devices: List<AudioOutputDevice> = emptyList(),
    val primaryDevice: AudioOutputDevice? = null,
    val isExternalConnected: Boolean = false
)

enum class VoiceRecognitionStatus(val label: String) {
    IDLE("Mic Ready"),
    LISTENING("Listening…"),
    PROCESSING("Processing command…"),
    UNAVAILABLE("Speech service unavailable"),
    PERMISSION_REQUIRED("Microphone permission needed"),
    ERROR("Voice error")
}

data class VoiceState(
    val status: VoiceRecognitionStatus = VoiceRecognitionStatus.IDLE,
    val isSpeechServiceAvailable: Boolean = true,
    val hasMicPermission: Boolean = false,
    val rmsDb: Float = 0f,
    val partialTranscript: String = "",
    val lastDetectedCommand: String = "",
    val lastExecutionResult: String = "",
    val lastSpokenFeedback: String = "",
    val errorMessage: String? = null
)

data class AssistantHistoryEntry(
    val id: Long,
    val timestampLabel: String,
    val commandText: String,
    val responseText: String,
    val isError: Boolean
)

data class CustomVoiceCommand(
    val id: Long,
    val triggerPhrase: String,
    val mappedCommand: String
)

data class YouTubeSearchResult(
    val videoId: String,
    val title: String,
    val channelTitle: String,
    val durationText: String,
    val durationSeconds: Int,
    val thumbnailUrl: String
) {
    val youtubeUrl: String
        get() = "https://www.youtube.com/watch?v=$videoId"

    val thumbnailCandidates: List<String>
        get() = YouTubeUtils.thumbnailCandidateUrls(videoId, thumbnailUrl)
}

enum class CommandCategory(val title: String) {
    PLAYBACK("Playback"),
    PLAYLIST("Playlist"),
    VOLUME("Volume"),
    BATH_MODE("Bath Mode"),
    NAVIGATION("Navigation"),
    STATUS("Status")
}

data class VoiceCommandDefinition(
    val id: String,
    val phrase: String,
    val aliases: List<String>,
    val category: CommandCategory,
    val description: String,
    val sampleResponse: String
)

sealed class ParsedVoiceAction {
    data object Play : ParsedVoiceAction()
    data object Pause : ParsedVoiceAction()
    data object Resume : ParsedVoiceAction()
    data object NextSong : ParsedVoiceAction()
    data object PreviousSong : ParsedVoiceAction()
    data object SkipSong : ParsedVoiceAction()
    data class StartPlaylistByQuery(val query: String) : ParsedVoiceAction()
    data object PlayCurrentPlaylist : ParsedVoiceAction()
    data object PlayFirstSong : ParsedVoiceAction()
    data class PlaySongNumber(val oneBasedIndex: Int) : ParsedVoiceAction()
    data class SearchYouTube(val query: String) : ParsedVoiceAction()
    data class PlayYouTubeQuery(val query: String) : ParsedVoiceAction()
    data object AddCurrentSongToPlaylist : ParsedVoiceAction()
    data object VolumeUp : ParsedVoiceAction()
    data object VolumeDown : ParsedVoiceAction()
    data object Mute : ParsedVoiceAction()
    data object Unmute : ParsedVoiceAction()
    data object ShuffleOn : ParsedVoiceAction()
    data object ShuffleOff : ParsedVoiceAction()
    data object RepeatCycleOrOn : ParsedVoiceAction()
    data object RepeatOff : ParsedVoiceAction()
    data object StopMusic : ParsedVoiceAction()
    data object ShowPlaylist : ParsedVoiceAction()
    data object WhatSongIsPlaying : ParsedVoiceAction()
    data object HowMuchTimeIsLeft : ParsedVoiceAction()
    data object OpenCommands : ParsedVoiceAction()
    data object OpenYouTubeApp : ParsedVoiceAction()
    data object StartBathMode : ParsedVoiceAction()
    data object ExitBathMode : ParsedVoiceAction()
    data object OpenEqualizer : ParsedVoiceAction()
    data object BassBoostUp : ParsedVoiceAction()
    data object FullBassMode : ParsedVoiceAction()
    data object VocalFocusMode : ParsedVoiceAction()
    data object BgmFocusMode : ParsedVoiceAction()
    data object EnableAudioOnlyMode : ParsedVoiceAction()
    data object DisableAudioOnlyMode : ParsedVoiceAction()
    data object EnterFullScreen : ParsedVoiceAction()
    data object ExitFullScreen : ParsedVoiceAction()
    data object AiAutoTuneEq : ParsedVoiceAction()
    data class Unknown(val rawText: String) : ParsedVoiceAction()
}

enum class DjPreset(
    val label: String,
    val bass: Int,
    val voice: Int,
    val bgm: Int,
    val gain: Int
) {
    BALANCED("Flat Studio", 50, 50, 50, 15),
    HOME_THEATRE_BASS("Theatre Bass", 82, 60, 68, 45),
    FULL_BASS("Full Bass", 100, 35, 45, 78),
    VOCAL_CLARITY("Voice Focus", 42, 90, 48, 30),
    BGM_INSTRUMENTAL("BGM Drop", 74, 24, 88, 35),
    CLUB_DJ("Club DJ", 92, 64, 82, 55),
    BATH_SPA("Bath Warmth", 65, 70, 58, 25),
    AI_SMART("AI Smart Tune", 72, 74, 70, 40)
}

data class DjMixerState(
    val eqEnabled: Boolean = true,
    val selectedPreset: DjPreset = DjPreset.HOME_THEATRE_BASS,
    val bassLevel: Int = 82,
    val voiceLevel: Int = 60,
    val bgmLevel: Int = 68,
    val loudnessGain: Int = 45,
    val hardwareDspAttached: Boolean = false,
    val dspStatusMessage: String = "Initializing audio equalizer…"
)

data class UserSettings(
    val voiceLanguage: String = "en-US",
    val voiceResponsesEnabled: Boolean = true,
    val autoNextEnabled: Boolean = true,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.ALL,
    val queueLocked: Boolean = false,
    val defaultPlaylistId: Long = 1L,
    val sleepTimerMinutes: Int = 0,
    val themeStyle: AppThemeStyle = AppThemeStyle.NEON_OBSIDIAN,
    val keepScreenAwake: Boolean = true,
    val backgroundAudioEnabled: Boolean = true,
    val djEqEnabled: Boolean = true,
    val djPreset: DjPreset = DjPreset.HOME_THEATRE_BASS,
    val djBassLevel: Int = 82,
    val djVoiceLevel: Int = 60,
    val djBgmLevel: Int = 68,
    val djGainLevel: Int = 45,
    val aiAutoEqEnabled: Boolean = false
)

data class SongItem(
    val id: Long,
    val playlistId: Long,
    val title: String,
    val artist: String,
    val youtubeUrl: String?,
    val youtubeVideoId: String?,
    val durationSeconds: Int,
    val position: Int,
    val customThumbnailUrl: String? = null
) {
    val effectiveVideoId: String?
        get() = youtubeVideoId?.takeIf { it.isNotBlank() }
            ?: youtubeUrl?.let { YouTubeUtils.extractVideoId(it) }

    val sourceType: PlaybackSourceType
        get() = if (!effectiveVideoId.isNullOrBlank()) PlaybackSourceType.YOUTUBE else PlaybackSourceType.MANUAL_TIMER

    val thumbnailUrl: String?
        get() = YouTubeUtils.primaryThumbnailUrl(effectiveVideoId, youtubeUrl, customThumbnailUrl)

    val thumbnailCandidates: List<String>
        get() = YouTubeUtils.thumbnailCandidateUrls(effectiveVideoId, customThumbnailUrl ?: thumbnailUrl)
}

data class PlaylistItem(
    val id: Long,
    val name: String,
    val description: String,
    val artKey: String,
    val isDefault: Boolean,
    val songs: List<SongItem>
)

data class MoodVideoCard(
    val id: String,
    val title: String,
    val artist: String,
    val language: String,
    val moodTag: String,
    val videoId: String,
    val searchQuery: String,
    val durationSeconds: Int = 240,
    val isLiveSearchResolved: Boolean = false,
    val customThumbnailUrl: String? = null
) {
    val youtubeUrl: String
        get() = "https://www.youtube.com/watch?v=$videoId"

    val thumbnailUrl: String
        get() = YouTubeUtils.primaryThumbnailUrl(videoId, youtubeUrl, customThumbnailUrl)
            ?: "https://i.ytimg.com/vi/$videoId/mqdefault.jpg"

    val thumbnailCandidates: List<String>
        get() = YouTubeUtils.thumbnailCandidateUrls(videoId, customThumbnailUrl)
}

data class WeeklyListeningStats(
    val totalMinutesPlayed: Int,
    val songsPlayedCount: Int,
    val topLanguage: String,
    val favoritePresetLabel: String,
    val playlistCount: Int,
    val aiSummary: String
)

data class PlaybackUiState(
    val activePlaylistId: Long = 1L,
    val activePlaylistName: String = "Bath Playlist",
    val currentSong: SongItem? = null,
    val currentSongIndex: Int = -1,
    val isSearchQueueActive: Boolean = false,
    val activeSearchQuery: String = "",
    val activeQueueSongs: List<SongItem> = emptyList(),
    val isPlaying: Boolean = false,
    val elapsedSeconds: Int = 0,
    val totalSeconds: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val connectionStatus: PlayerConnectionStatus = PlayerConnectionStatus.IDLE,
    val statusDetail: String = "Select a track or speak a command to begin.",
    val isOnline: Boolean = true,
    val isAdPlaying: Boolean = false,
    val adStatusMessage: String? = null,
    val isBathMode: Boolean = false,
    val isCarMode: Boolean = false,
    val isFullScreenMode: Boolean = false,
    val isAudioOnlyMode: Boolean = false,
    val nightRelaxEnabled: Boolean = false,
    val selectedHomeMood: String = "Morning Mix",
    val isBackgroundServiceRunning: Boolean = false,
    val sleepTimerRemainingSeconds: Int = 0
) {
    val remainingSeconds: Int
        get() = (totalSeconds - elapsedSeconds).coerceAtLeast(0)

    val progressFraction: Float
        get() = if (totalSeconds > 0) (elapsedSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f) else 0f
}
