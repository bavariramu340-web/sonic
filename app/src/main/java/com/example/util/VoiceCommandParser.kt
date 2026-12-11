package com.example.util

import com.example.model.CommandCategory
import com.example.model.CustomVoiceCommand
import com.example.model.ParsedVoiceAction
import com.example.model.VoiceCommandDefinition
import java.util.Locale

object VoiceCommandParser {

    private val numberWords = mapOf(
        "one" to 1, "first" to 1,
        "two" to 2, "second" to 2,
        "three" to 3, "third" to 3,
        "four" to 4, "fourth" to 4,
        "five" to 5, "fifth" to 5,
        "six" to 6, "sixth" to 6,
        "seven" to 7, "seventh" to 7,
        "eight" to 8, "eighth" to 8,
        "nine" to 9, "ninth" to 9,
        "ten" to 10, "tenth" to 10,
        "eleven" to 11, "twelve" to 12, "thirteen" to 13,
        "fourteen" to 14, "fifteen" to 15, "sixteen" to 16,
        "seventeen" to 17, "eighteen" to 18, "nineteen" to 19,
        "twenty" to 20
    )

    fun parse(
        rawTranscript: String,
        customCommands: List<CustomVoiceCommand> = emptyList(),
        knownPlaylistNames: List<String> = emptyList()
    ): ParsedVoiceAction {
        val cleaned = normalizeText(rawTranscript)
        if (cleaned.isEmpty()) return ParsedVoiceAction.Unknown(rawTranscript)

        // Check user-defined custom voice commands first
        val customMatch = customCommands.firstOrNull {
            normalizeText(it.triggerPhrase) == cleaned
        }
        if (customMatch != null) {
            return parseBuiltIn(normalizeText(customMatch.mappedCommand), customMatch.mappedCommand, knownPlaylistNames)
        }

        return parseBuiltIn(cleaned, rawTranscript, knownPlaylistNames)
    }

    private fun normalizeText(text: String): String =
        text.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun parseBuiltIn(
        cleaned: String,
        rawTranscript: String,
        knownPlaylistNames: List<String>
    ): ParsedVoiceAction {
        // Bath Mode (check before generic start/play)
        if (cleaned in listOf("start bath mode", "enter bath mode", "open bath mode", "bath mode", "enable bath mode", "turn on bath mode", "activate bath mode")) {
            return ParsedVoiceAction.StartBathMode
        }
        if (cleaned in listOf("exit bath mode", "close bath mode", "leave bath mode", "stop bath mode", "disable bath mode", "turn off bath mode")) {
            return ParsedVoiceAction.ExitBathMode
        }

        // Add current song to playlist
        if (cleaned.contains("add this song to my playlist") ||
            cleaned.contains("add this song to playlist") ||
            cleaned.contains("add song to my playlist") ||
            cleaned.contains("add to my playlist") ||
            cleaned.contains("save this song")
        ) {
            return ParsedVoiceAction.AddCurrentSongToPlaylist
        }

        // Status queries
        if (cleaned.contains("what song is playing") || cleaned.contains("what is playing") || cleaned.contains("current song") || cleaned.contains("which song")) {
            return ParsedVoiceAction.WhatSongIsPlaying
        }
        if (cleaned.contains("how much time is left") || cleaned.contains("time left") || cleaned.contains("remaining time") || cleaned.contains("how long is left")) {
            return ParsedVoiceAction.HowMuchTimeIsLeft
        }

        // Full Screen & Audio-Only (Screen-Off) Modes
        if (cleaned in listOf("exit full screen", "exit fullscreen", "close full screen", "close fullscreen", "leave full screen")) {
            return ParsedVoiceAction.ExitFullScreen
        }
        if (cleaned in listOf("full screen", "fullscreen", "enter full screen", "enter fullscreen", "theatre screen", "theater screen")) {
            return ParsedVoiceAction.EnterFullScreen
        }
        if (cleaned in listOf("exit audio only", "show video", "normal screen", "video mode")) {
            return ParsedVoiceAction.DisableAudioOnlyMode
        }
        if (cleaned in listOf("audio only", "audio only mode", "music only", "only music", "screen off mode", "background play", "pocket mode")) {
            return ParsedVoiceAction.EnableAudioOnlyMode
        }

        // DJ Equalizer & AI Auto-EQ
        if (cleaned in listOf("ai tune", "ai equalizer", "ai eq", "ai dj tune", "ai auto eq", "ai mix eq")) {
            return ParsedVoiceAction.AiAutoTuneEq
        }
        if (cleaned in listOf("open equalizer", "open dj mixer", "dj mixer", "equalizer", "open eq", "dj equalizer")) {
            return ParsedVoiceAction.OpenEqualizer
        }
        if (cleaned in listOf("full bass", "full bass mode", "max bass", "heavy bass", "ultra bass", "subwoofer bass")) {
            return ParsedVoiceAction.FullBassMode
        }
        if (cleaned in listOf("bass up", "more bass", "boost bass", "high bass", "bass boost")) {
            return ParsedVoiceAction.BassBoostUp
        }
        if (cleaned in listOf("voice boost", "vocal focus", "clear voice", "boost voice", "focus voice")) {
            return ParsedVoiceAction.VocalFocusMode
        }
        if (cleaned in listOf("bgm mode", "background music mode", "boost bgm", "bgm focus", "bgm drop")) {
            return ParsedVoiceAction.BgmFocusMode
        }

        // Navigation
        if (cleaned.contains("open youtube") || cleaned.contains("launch youtube") || cleaned.contains("start youtube")) {
            return ParsedVoiceAction.OpenYouTubeApp
        }
        if (cleaned.contains("open commands") || cleaned.contains("show commands") || cleaned.contains("voice commands") || cleaned == "commands") {
            return ParsedVoiceAction.OpenCommands
        }
        if (cleaned.contains("show playlist") || cleaned.contains("open playlist") || cleaned.contains("show playlists") || cleaned.contains("open playlists") || cleaned == "playlists") {
            return ParsedVoiceAction.ShowPlaylist
        }

        // Volume
        if (cleaned.contains("unmute") || cleaned.contains("un mute") || cleaned.contains("sound on")) {
            return ParsedVoiceAction.Unmute
        }
        if (cleaned == "mute" || cleaned.contains("mute audio") || cleaned.contains("mute sound") || cleaned.contains("mute volume")) {
            return ParsedVoiceAction.Mute
        }
        if (cleaned.contains("volume up") || cleaned.contains("turn up") || cleaned.contains("louder") || cleaned.contains("increase volume")) {
            return ParsedVoiceAction.VolumeUp
        }
        if (cleaned.contains("volume down") || cleaned.contains("turn down") || cleaned.contains("quieter") || cleaned.contains("softer") || cleaned.contains("lower volume") || cleaned.contains("decrease volume")) {
            return ParsedVoiceAction.VolumeDown
        }

        // Shuffle / Repeat
        if (cleaned.contains("turn shuffle off") || cleaned.contains("shuffle off") || cleaned.contains("disable shuffle") || cleaned.contains("stop shuffle")) {
            return ParsedVoiceAction.ShuffleOff
        }
        if (cleaned == "shuffle" || cleaned.contains("turn shuffle on") || cleaned.contains("shuffle on") || cleaned.contains("enable shuffle") || cleaned.contains("shuffle playlist")) {
            return ParsedVoiceAction.ShuffleOn
        }
        if (cleaned.contains("turn repeat off") || cleaned.contains("repeat off") || cleaned.contains("disable repeat")) {
            return ParsedVoiceAction.RepeatOff
        }
        if (cleaned == "repeat" || cleaned.contains("repeat song") || cleaned.contains("repeat all") || cleaned.contains("turn repeat on")) {
            return ParsedVoiceAction.RepeatCycleOrOn
        }

        // Specific playlists
        if (cleaned.contains("bath playlist") || cleaned == "start bath" || cleaned == "play bath") {
            return ParsedVoiceAction.StartPlaylistByQuery("bath")
        }
        if (cleaned.contains("home theatre") || cleaned.contains("home theater") || cleaned.contains("theatre playlist") || cleaned.contains("theater playlist")) {
            return ParsedVoiceAction.StartPlaylistByQuery("home theatre")
        }
        if (cleaned.contains("relaxing music") || cleaned.contains("relax playlist") || cleaned == "play relax" || cleaned == "start relax") {
            return ParsedVoiceAction.StartPlaylistByQuery("relax")
        }
        if (cleaned.contains("morning songs") || cleaned.contains("morning playlist")) {
            return ParsedVoiceAction.StartPlaylistByQuery("morning")
        }
        if (cleaned == "favorites" || cleaned == "favourites" || cleaned.contains("favorites playlist") || cleaned.contains("play favorites")) {
            return ParsedVoiceAction.StartPlaylistByQuery("favorites")
        }
        if (cleaned == "play my playlist" || cleaned == "start my playlist" || cleaned == "play playlist" || cleaned == "start playlist") {
            return ParsedVoiceAction.PlayCurrentPlaylist
        }

        // Track number selection
        if (cleaned == "play first song" || cleaned == "play first track" || cleaned == "first song" || cleaned == "play first") {
            return ParsedVoiceAction.PlayFirstSong
        }
        val exactNumberMatch = Regex("^(?:play\\s+)?(?:song|track)\\s+(?:number\\s+)?(\\d+)$").find(cleaned)
        if (exactNumberMatch != null) {
            val number = exactNumberMatch.groupValues[1].toIntOrNull()
            if (number != null && number > 0) {
                return ParsedVoiceAction.PlaySongNumber(number)
            }
        }
        for ((word, value) in numberWords) {
            if (cleaned == "play song number $word" || cleaned == "song number $word" || cleaned == "track number $word" || cleaned == "play song $word" || cleaned == "play number $word") {
                return ParsedVoiceAction.PlaySongNumber(value)
            }
        }

        // Transport
        if (cleaned.contains("skip this song") || cleaned == "skip" || cleaned == "skip song" || cleaned == "skip track") {
            return ParsedVoiceAction.SkipSong
        }
        if (cleaned.contains("next song") || cleaned == "next" || cleaned == "next track") {
            return ParsedVoiceAction.NextSong
        }
        if (cleaned.contains("previous song") || cleaned == "previous" || cleaned == "previous track" || cleaned == "go back" || cleaned == "last song") {
            return ParsedVoiceAction.PreviousSong
        }
        if (cleaned == "stop" || cleaned == "stop music" || cleaned == "stop playback" || cleaned == "stop playing") {
            return ParsedVoiceAction.StopMusic
        }
        if (cleaned == "pause" || cleaned == "pause music" || cleaned == "pause song" || cleaned == "pause playback") {
            return ParsedVoiceAction.Pause
        }
        if (cleaned == "resume" || cleaned == "resume music" || cleaned == "resume playback" || cleaned == "continue playing") {
            return ParsedVoiceAction.Resume
        }
        if (cleaned == "play" || cleaned == "play music" || cleaned == "start music") {
            return ParsedVoiceAction.Play
        }

        // Generic "start <name> playlist" or "play <name> playlist"
        val customPlaylistMatch = Regex("^(?:start|play)\\s+(.+?)\\s+playlist$").find(cleaned)
        if (customPlaylistMatch != null) {
            val target = customPlaylistMatch.groupValues[1].trim()
            if (target.isNotEmpty()) {
                return ParsedVoiceAction.StartPlaylistByQuery(target)
            }
        }

        // "Search [song name]" / "Search for [song name]" / "Find [song name]"
        val searchMatch = Regex("^(?:search|search for|find|look up)\\s+(.+)$").find(cleaned)
        if (searchMatch != null) {
            val query = searchMatch.groupValues[1].trim()
            if (query.isNotEmpty()) {
                return ParsedVoiceAction.SearchYouTube(query)
            }
        }

        // Language / Genre / Song Play requests: "Play Telugu songs", "Play Hindi songs", "Play English songs", "Play [song name]"
        val playQueryMatch = Regex("^(?:play|stream|put on)\\s+(.+)$").find(cleaned)
        if (playQueryMatch != null) {
            val query = playQueryMatch.groupValues[1].trim()
            if (query.isNotEmpty()) {
                val matchedPlaylist = knownPlaylistNames.firstOrNull {
                    normalizeText(it) == query
                }
                if (matchedPlaylist != null) {
                    return ParsedVoiceAction.StartPlaylistByQuery(matchedPlaylist)
                }
                return ParsedVoiceAction.PlayYouTubeQuery(query)
            }
        }

        // Exact known playlist name spoken directly
        val directPlaylistMatch = knownPlaylistNames.firstOrNull {
            normalizeText(it) == cleaned
        }
        if (directPlaylistMatch != null) {
            return ParsedVoiceAction.StartPlaylistByQuery(directPlaylistMatch)
        }

        // Direct song name / artist / mood spoken naturally (e.g., "Kesariya", "Natu Natu", "Arijit Singh hits")
        if (cleaned.length >= 2) {
            return ParsedVoiceAction.PlayYouTubeQuery(cleaned)
        }

        return ParsedVoiceAction.Unknown(rawTranscript)
    }

    val commandCatalog: List<VoiceCommandDefinition> = listOf(
        // 1. Playback
        VoiceCommandDefinition(
            id = "cmd_play_song_query",
            phrase = "Say any song or \"Play [song name]\"",
            aliases = listOf("Kesariya", "Play Telugu songs", "Play Hindi songs", "Play English songs"),
            category = CommandCategory.PLAYBACK,
            description = "Searches YouTube inside AURASONIC for any spoken song name, artist, or mix, lists the results, and plays them line by line continuously.",
            sampleResponse = "Searching YouTube and playing line by line."
        ),
        VoiceCommandDefinition(
            id = "cmd_search_song",
            phrase = "Search [song name]",
            aliases = listOf("Search Telugu songs", "Find relaxing acoustic"),
            category = CommandCategory.PLAYBACK,
            description = "Opens Smart Music Search and fetches live YouTube results so you can pick a track or add it to a playlist.",
            sampleResponse = "Searching YouTube."
        ),
        VoiceCommandDefinition(
            id = "cmd_play",
            phrase = "Play",
            aliases = listOf("Play music", "Start music"),
            category = CommandCategory.PLAYBACK,
            description = "Starts playback of the current track or begins playing the active playlist from the first song.",
            sampleResponse = "Playing your playlist."
        ),
        VoiceCommandDefinition(
            id = "cmd_pause",
            phrase = "Pause music",
            aliases = listOf("Pause", "Pause song"),
            category = CommandCategory.PLAYBACK,
            description = "Pauses the currently playing track while keeping your exact position in the song.",
            sampleResponse = "Playback paused."
        ),
        VoiceCommandDefinition(
            id = "cmd_resume",
            phrase = "Resume music",
            aliases = listOf("Resume", "Continue playing"),
            category = CommandCategory.PLAYBACK,
            description = "Resumes playback from where the active song was paused.",
            sampleResponse = "Resuming playback."
        ),
        VoiceCommandDefinition(
            id = "cmd_next",
            phrase = "Next song",
            aliases = listOf("Next", "Next track"),
            category = CommandCategory.PLAYBACK,
            description = "Advances immediately to the next track in your active queue or shuffled sequence.",
            sampleResponse = "Moving to the next song."
        ),
        VoiceCommandDefinition(
            id = "cmd_previous",
            phrase = "Previous song",
            aliases = listOf("Previous", "Previous track", "Last song"),
            category = CommandCategory.PLAYBACK,
            description = "Returns to the previous track in the active playlist.",
            sampleResponse = "Playing previous song."
        ),
        VoiceCommandDefinition(
            id = "cmd_skip",
            phrase = "Skip this song",
            aliases = listOf("Skip", "Skip track"),
            category = CommandCategory.PLAYBACK,
            description = "Skips the current track and automatically starts the next song in queue.",
            sampleResponse = "Skipping this song."
        ),
        VoiceCommandDefinition(
            id = "cmd_stop",
            phrase = "Stop music",
            aliases = listOf("Stop", "Stop playback"),
            category = CommandCategory.PLAYBACK,
            description = "Stops music playback and resets the current track timer back to the beginning.",
            sampleResponse = "Music stopped."
        ),

        // 2. Playlist
        VoiceCommandDefinition(
            id = "cmd_add_to_playlist",
            phrase = "Add this song to my playlist",
            aliases = listOf("Save this song", "Add to my playlist"),
            category = CommandCategory.PLAYLIST,
            description = "Saves the currently playing song directly into your active playlist in local storage.",
            sampleResponse = "Added song to your playlist."
        ),
        VoiceCommandDefinition(
            id = "cmd_bath_playlist",
            phrase = "Start bath playlist",
            aliases = listOf("Play bath playlist"),
            category = CommandCategory.PLAYLIST,
            description = "Switches the active queue to your Bath Playlist and begins playing from track 1.",
            sampleResponse = "Starting Bath Playlist."
        ),
        VoiceCommandDefinition(
            id = "cmd_theatre_playlist",
            phrase = "Start home theatre playlist",
            aliases = listOf("Play home theatre playlist"),
            category = CommandCategory.PLAYLIST,
            description = "Switches to your Home Theatre playlist tuned for speaker and surround listening.",
            sampleResponse = "Starting Home Theatre playlist."
        ),
        VoiceCommandDefinition(
            id = "cmd_relax_music",
            phrase = "Play relaxing music",
            aliases = listOf("Start relax playlist"),
            category = CommandCategory.PLAYLIST,
            description = "Loads your Relax playlist and immediately begins playback.",
            sampleResponse = "Playing relaxing music."
        ),
        VoiceCommandDefinition(
            id = "cmd_my_playlist",
            phrase = "Play my playlist",
            aliases = listOf("Play playlist"),
            category = CommandCategory.PLAYLIST,
            description = "Plays the currently selected active playlist from the start or current track.",
            sampleResponse = "Playing your playlist."
        ),
        VoiceCommandDefinition(
            id = "cmd_first_song",
            phrase = "Play first song",
            aliases = listOf("Play track 1"),
            category = CommandCategory.PLAYLIST,
            description = "Jumps directly to track number 1 in the active playlist.",
            sampleResponse = "Playing song number 1."
        ),
        VoiceCommandDefinition(
            id = "cmd_song_number",
            phrase = "Play song number 5",
            aliases = listOf("Play track number 3", "Play song 2"),
            category = CommandCategory.PLAYLIST,
            description = "Plays any specific song by its position number in your active playlist.",
            sampleResponse = "Playing song number 5."
        ),
        VoiceCommandDefinition(
            id = "cmd_shuffle_on",
            phrase = "Shuffle",
            aliases = listOf("Turn shuffle on"),
            category = CommandCategory.PLAYLIST,
            description = "Enables shuffle mode so upcoming tracks play in randomized order.",
            sampleResponse = "Shuffle enabled."
        ),
        VoiceCommandDefinition(
            id = "cmd_shuffle_off",
            phrase = "Turn shuffle off",
            aliases = listOf("Shuffle off", "Disable shuffle"),
            category = CommandCategory.PLAYLIST,
            description = "Disables shuffle mode and restores sequential playlist order.",
            sampleResponse = "Shuffle turned off."
        ),
        VoiceCommandDefinition(
            id = "cmd_repeat",
            phrase = "Repeat",
            aliases = listOf("Turn repeat off", "Repeat all"),
            category = CommandCategory.PLAYLIST,
            description = "Cycles repeat mode between Repeat All, Repeat One, and Repeat Off.",
            sampleResponse = "Repeat set to all."
        ),

        // 3. Volume
        VoiceCommandDefinition(
            id = "cmd_vol_up",
            phrase = "Volume up",
            aliases = listOf("Louder", "Increase volume"),
            category = CommandCategory.VOLUME,
            description = "Increases the Android media stream volume step-by-step on your phone or connected speaker.",
            sampleResponse = "Volume raised."
        ),
        VoiceCommandDefinition(
            id = "cmd_vol_down",
            phrase = "Volume down",
            aliases = listOf("Lower volume", "Quieter"),
            category = CommandCategory.VOLUME,
            description = "Lowers the Android media stream volume safely from a distance.",
            sampleResponse = "Volume lowered."
        ),
        VoiceCommandDefinition(
            id = "cmd_mute",
            phrase = "Mute",
            aliases = listOf("Mute audio", "Mute volume"),
            category = CommandCategory.VOLUME,
            description = "Mutes the system media stream output immediately.",
            sampleResponse = "Audio muted."
        ),
        VoiceCommandDefinition(
            id = "cmd_unmute",
            phrase = "Unmute",
            aliases = listOf("Sound on"),
            category = CommandCategory.VOLUME,
            description = "Restores the media stream audio output back from mute.",
            sampleResponse = "Audio unmuted."
        ),

        // 4. Bath Mode
        VoiceCommandDefinition(
            id = "cmd_start_bath_mode",
            phrase = "Start Bath Mode",
            aliases = listOf("Enter Bath Mode", "Open Bath Mode"),
            category = CommandCategory.BATH_MODE,
            description = "Activates the dark full-screen Bath Mode with extra-large distant controls, voice access, accidental playlist lock, and screen wake lock.",
            sampleResponse = "Bath Mode activated."
        ),
        VoiceCommandDefinition(
            id = "cmd_exit_bath_mode",
            phrase = "Exit Bath Mode",
            aliases = listOf("Close Bath Mode", "Leave Bath Mode"),
            category = CommandCategory.BATH_MODE,
            description = "Closes Bath Mode and returns cleanly to the standard controller view.",
            sampleResponse = "Exiting Bath Mode."
        ),

        // 5. Navigation
        VoiceCommandDefinition(
            id = "cmd_show_playlist",
            phrase = "Show playlist",
            aliases = listOf("Open playlists"),
            category = CommandCategory.NAVIGATION,
            description = "Navigates directly to the Playlist Manager screen.",
            sampleResponse = "Showing your playlists."
        ),
        VoiceCommandDefinition(
            id = "cmd_open_commands",
            phrase = "Open commands",
            aliases = listOf("Show commands", "Voice commands"),
            category = CommandCategory.NAVIGATION,
            description = "Opens this Command Center reference of all supported voice commands.",
            sampleResponse = "Opening voice commands."
        ),
        VoiceCommandDefinition(
            id = "cmd_open_youtube",
            phrase = "Open YouTube",
            aliases = listOf("Launch YouTube", "Start YouTube"),
            category = CommandCategory.NAVIGATION,
            description = "Opens the current track or YouTube directly in the YouTube app or browser.",
            sampleResponse = "Opening YouTube."
        ),
        VoiceCommandDefinition(
            id = "cmd_full_screen",
            phrase = "Full screen",
            aliases = listOf("Theatre screen", "Exit full screen"),
            category = CommandCategory.NAVIGATION,
            description = "Switches the embedded YouTube player into edge-to-edge Cinema Full-Screen mode.",
            sampleResponse = "Cinema Full-Screen activated."
        ),
        VoiceCommandDefinition(
            id = "cmd_audio_only",
            phrase = "Audio only",
            aliases = listOf("Music only", "Screen off mode", "Show video"),
            category = CommandCategory.NAVIGATION,
            description = "Switches to dark Audio-Only mode with background playback service so music continues when the screen turns off.",
            sampleResponse = "Audio-only background mode active."
        ),
        VoiceCommandDefinition(
            id = "cmd_dj_eq",
            phrase = "Open equalizer",
            aliases = listOf("DJ mixer", "Bass up", "Vocal focus", "BGM focus", "AI tune"),
            category = CommandCategory.VOLUME,
            description = "Opens the DJ Mixer Equalizer to adjust Bass, Voice, and BGM frequencies or run AI Smart Tune.",
            sampleResponse = "Opening DJ Mixer Equalizer."
        ),

        // 6. Status
        VoiceCommandDefinition(
            id = "cmd_what_playing",
            phrase = "What song is playing?",
            aliases = listOf("Current song", "What is playing"),
            category = CommandCategory.STATUS,
            description = "Announces the currently active song title, artist, and playlist name.",
            sampleResponse = "Now playing Midnight Cinema Overture."
        ),
        VoiceCommandDefinition(
            id = "cmd_time_left",
            phrase = "How much time is left?",
            aliases = listOf("Time left", "Remaining time"),
            category = CommandCategory.STATUS,
            description = "Calculates and speaks the remaining minutes and seconds on the active track.",
            sampleResponse = "3 minutes and 12 seconds remaining."
        )
    )
}
