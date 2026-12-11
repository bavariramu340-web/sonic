package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppThemeStyle
import com.example.model.CustomVoiceCommand
import com.example.model.DjPreset
import com.example.model.RepeatMode
import com.example.model.SongItem
import com.example.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.sonicDataStore: DataStore<Preferences> by preferencesDataStore(name = "sonic_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val VOICE_LANGUAGE = stringPreferencesKey("voice_language")
        val VOICE_RESPONSES = booleanPreferencesKey("voice_responses")
        val AUTO_NEXT = booleanPreferencesKey("auto_next")
        val SHUFFLE = booleanPreferencesKey("shuffle")
        val REPEAT_MODE = stringPreferencesKey("repeat_mode")
        val QUEUE_LOCKED = booleanPreferencesKey("queue_locked")
        val DEFAULT_PLAYLIST_ID = longPreferencesKey("default_playlist_id")
        val SLEEP_TIMER_MINUTES = intPreferencesKey("sleep_timer_minutes")
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val BACKGROUND_AUDIO_ENABLED = booleanPreferencesKey("background_audio_enabled")
        val DJ_EQ_ENABLED = booleanPreferencesKey("dj_eq_enabled")
        val DJ_PRESET = stringPreferencesKey("dj_preset")
        val DJ_BASS_LEVEL = intPreferencesKey("dj_bass_level")
        val DJ_VOICE_LEVEL = intPreferencesKey("dj_voice_level")
        val DJ_BGM_LEVEL = intPreferencesKey("dj_bgm_level")
        val DJ_GAIN_LEVEL = intPreferencesKey("dj_gain_level")
        val AI_AUTO_EQ_ENABLED = booleanPreferencesKey("ai_auto_eq_enabled")
        val CUSTOM_COMMANDS_JSON = stringPreferencesKey("custom_commands_json")
        val RECENTLY_PLAYED_JSON = stringPreferencesKey("recently_played_json")
    }

    val settingsFlow: Flow<UserSettings> = context.sonicDataStore.data.map { prefs ->
        UserSettings(
            voiceLanguage = prefs[Keys.VOICE_LANGUAGE] ?: "en-US",
            voiceResponsesEnabled = prefs[Keys.VOICE_RESPONSES] ?: true,
            autoNextEnabled = prefs[Keys.AUTO_NEXT] ?: true,
            shuffleEnabled = prefs[Keys.SHUFFLE] ?: false,
            repeatMode = runCatching {
                RepeatMode.valueOf(prefs[Keys.REPEAT_MODE] ?: RepeatMode.ALL.name)
            }.getOrDefault(RepeatMode.ALL),
            queueLocked = prefs[Keys.QUEUE_LOCKED] ?: false,
            defaultPlaylistId = prefs[Keys.DEFAULT_PLAYLIST_ID] ?: 1L,
            sleepTimerMinutes = prefs[Keys.SLEEP_TIMER_MINUTES] ?: 0,
            themeStyle = runCatching {
                AppThemeStyle.valueOf(prefs[Keys.THEME_STYLE] ?: AppThemeStyle.NEON_OBSIDIAN.name)
            }.getOrDefault(AppThemeStyle.NEON_OBSIDIAN),
            keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true,
            backgroundAudioEnabled = prefs[Keys.BACKGROUND_AUDIO_ENABLED] ?: true,
            djEqEnabled = prefs[Keys.DJ_EQ_ENABLED] ?: true,
            djPreset = runCatching {
                DjPreset.valueOf(prefs[Keys.DJ_PRESET] ?: DjPreset.HOME_THEATRE_BASS.name)
            }.getOrDefault(DjPreset.HOME_THEATRE_BASS),
            djBassLevel = (prefs[Keys.DJ_BASS_LEVEL] ?: 82).coerceIn(0, 100),
            djVoiceLevel = (prefs[Keys.DJ_VOICE_LEVEL] ?: 60).coerceIn(0, 100),
            djBgmLevel = (prefs[Keys.DJ_BGM_LEVEL] ?: 68).coerceIn(0, 100),
            djGainLevel = (prefs[Keys.DJ_GAIN_LEVEL] ?: 45).coerceIn(0, 100),
            aiAutoEqEnabled = prefs[Keys.AI_AUTO_EQ_ENABLED] ?: false
        )
    }

    val customCommandsFlow: Flow<List<CustomVoiceCommand>> = context.sonicDataStore.data.map { prefs ->
        parseCustomCommands(prefs[Keys.CUSTOM_COMMANDS_JSON])
    }

    val recentlyPlayedFlow: Flow<List<SongItem>> = context.sonicDataStore.data.map { prefs ->
        parseRecentlyPlayed(prefs[Keys.RECENTLY_PLAYED_JSON])
    }

    suspend fun setVoiceLanguage(languageTag: String) {
        context.sonicDataStore.edit { it[Keys.VOICE_LANGUAGE] = languageTag }
    }

    suspend fun setVoiceResponsesEnabled(enabled: Boolean) {
        context.sonicDataStore.edit { it[Keys.VOICE_RESPONSES] = enabled }
    }

    suspend fun setAutoNextEnabled(enabled: Boolean) {
        context.sonicDataStore.edit { it[Keys.AUTO_NEXT] = enabled }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        context.sonicDataStore.edit { it[Keys.SHUFFLE] = enabled }
    }

    suspend fun setRepeatMode(mode: RepeatMode) {
        context.sonicDataStore.edit { it[Keys.REPEAT_MODE] = mode.name }
    }

    suspend fun setQueueLocked(locked: Boolean) {
        context.sonicDataStore.edit { it[Keys.QUEUE_LOCKED] = locked }
    }

    suspend fun setDefaultPlaylistId(playlistId: Long) {
        context.sonicDataStore.edit { it[Keys.DEFAULT_PLAYLIST_ID] = playlistId }
    }

    suspend fun setSleepTimerMinutes(minutes: Int) {
        context.sonicDataStore.edit { it[Keys.SLEEP_TIMER_MINUTES] = minutes }
    }

    suspend fun setThemeStyle(style: AppThemeStyle) {
        context.sonicDataStore.edit { it[Keys.THEME_STYLE] = style.name }
    }

    suspend fun setKeepScreenAwake(enabled: Boolean) {
        context.sonicDataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = enabled }
    }

    suspend fun setBackgroundAudioEnabled(enabled: Boolean) {
        context.sonicDataStore.edit { it[Keys.BACKGROUND_AUDIO_ENABLED] = enabled }
    }

    suspend fun saveDjMixerConfig(
        eqEnabled: Boolean,
        preset: DjPreset,
        bass: Int,
        voice: Int,
        bgm: Int,
        gain: Int
    ) {
        context.sonicDataStore.edit {
            it[Keys.DJ_EQ_ENABLED] = eqEnabled
            it[Keys.DJ_PRESET] = preset.name
            it[Keys.DJ_BASS_LEVEL] = bass.coerceIn(0, 100)
            it[Keys.DJ_VOICE_LEVEL] = voice.coerceIn(0, 100)
            it[Keys.DJ_BGM_LEVEL] = bgm.coerceIn(0, 100)
            it[Keys.DJ_GAIN_LEVEL] = gain.coerceIn(0, 100)
        }
    }

    suspend fun setAiAutoEqEnabled(enabled: Boolean) {
        context.sonicDataStore.edit { it[Keys.AI_AUTO_EQ_ENABLED] = enabled }
    }

    suspend fun saveCustomCommands(commands: List<CustomVoiceCommand>) {
        val array = JSONArray()
        commands.forEach { cmd ->
            array.put(
                JSONObject().apply {
                    put("id", cmd.id)
                    put("triggerPhrase", cmd.triggerPhrase)
                    put("mappedCommand", cmd.mappedCommand)
                }
            )
        }
        context.sonicDataStore.edit { it[Keys.CUSTOM_COMMANDS_JSON] = array.toString() }
    }

    suspend fun saveRecentlyPlayed(songs: List<SongItem>) {
        val array = JSONArray()
        songs.take(15).forEach { song ->
            array.put(
                JSONObject().apply {
                    put("id", song.id)
                    put("playlistId", song.playlistId)
                    put("title", song.title)
                    put("artist", song.artist)
                    put("youtubeUrl", song.youtubeUrl ?: "")
                    put("youtubeVideoId", song.youtubeVideoId ?: "")
                    put("durationSeconds", song.durationSeconds)
                    put("position", song.position)
                }
            )
        }
        context.sonicDataStore.edit { it[Keys.RECENTLY_PLAYED_JSON] = array.toString() }
    }

    private fun parseCustomCommands(raw: String?): List<CustomVoiceCommand> {
        if (raw.isNullOrBlank()) {
            return listOf(
                CustomVoiceCommand(1L, "Movie night", "Start home theatre playlist"),
                CustomVoiceCommand(2L, "Spa time", "Start bath playlist"),
                CustomVoiceCommand(3L, "Chill vibes", "Play relaxing music")
            )
        }
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { idx ->
                val obj = array.optJSONObject(idx) ?: return@mapNotNull null
                CustomVoiceCommand(
                    id = obj.optLong("id", idx.toLong() + 1L),
                    triggerPhrase = obj.optString("triggerPhrase", ""),
                    mappedCommand = obj.optString("mappedCommand", "")
                )
            }.filter { it.triggerPhrase.isNotBlank() && it.mappedCommand.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    private fun parseRecentlyPlayed(raw: String?): List<SongItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { idx ->
                val obj = array.optJSONObject(idx) ?: return@mapNotNull null
                val ytUrl = obj.optString("youtubeUrl", "").ifBlank { null }
                val ytId = obj.optString("youtubeVideoId", "").ifBlank { null }
                SongItem(
                    id = obj.optLong("id", 0L),
                    playlistId = obj.optLong("playlistId", 1L),
                    title = obj.optString("title", "Unknown Track"),
                    artist = obj.optString("artist", "Unknown"),
                    youtubeUrl = ytUrl,
                    youtubeVideoId = ytId,
                    durationSeconds = obj.optInt("durationSeconds", 240),
                    position = obj.optInt("position", 0)
                )
            }
        }.getOrDefault(emptyList())
    }
}
