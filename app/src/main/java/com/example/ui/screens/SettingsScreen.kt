package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppThemeStyle
import com.example.model.AudioSystemState
import com.example.model.DjMixerState
import com.example.model.PlaybackUiState
import com.example.model.PlaylistItem
import com.example.model.RepeatMode
import com.example.model.UserSettings
import com.example.model.VoiceState
import com.example.ui.components.SonicGlassCard
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.themeSwatchColors
import com.example.util.TimeFormatters

@Composable
fun SettingsScreen(
    settings: UserSettings,
    playback: PlaybackUiState,
    playlists: List<PlaylistItem>,
    audioState: AudioSystemState,
    djState: DjMixerState,
    voiceState: VoiceState,
    onVoiceLanguageChange: (String) -> Unit,
    onVoiceResponsesToggle: (Boolean) -> Unit,
    onAutoNextToggle: (Boolean) -> Unit,
    onShuffleToggle: (Boolean) -> Unit,
    onRepeatModeChange: (RepeatMode) -> Unit,
    onDefaultPlaylistChange: (Long) -> Unit,
    onSleepTimerChange: (Int) -> Unit,
    onThemeStyleChange: (AppThemeStyle) -> Unit,
    onKeepScreenAwakeToggle: (Boolean) -> Unit,
    onBackgroundAudioToggle: (Boolean) -> Unit,
    onOpenDjEqualizer: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenCastSettings: () -> Unit,
    onOpenAudioPanel: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenCommands: () -> Unit,
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val languages = listOf(
        "en-US" to "English (US)",
        "en-GB" to "English (UK)",
        "en-IN" to "English (India)",
        "es-ES" to "Spanish",
        "fr-FR" to "French",
        "de-DE" to "German",
        "ja-JP" to "Japanese"
    )
    val timerOptions = listOf(0, 15, 30, 45, 60, 90)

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
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Controller Settings",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Voice assistant, playback engine, theme & home theatre routing",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Voice & Permissions
            item {
                SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = sonicColors.neonPrimary)
                            Text("Voice & Microphone", style = MaterialTheme.typography.titleLarge)
                        }

                        // Mic permission status
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Microphone Permission", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = when {
                                        !voiceState.isSpeechServiceAvailable -> "Speech service not available on device"
                                        voiceState.hasMicPermission -> "Granted — hands-free mic active"
                                        else -> "Not granted — required for voice commands"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (voiceState.hasMicPermission) StatusSuccess else StatusError
                                )
                            }
                            if (!voiceState.hasMicPermission) {
                                Button(
                                    onClick = onRequestMicPermission,
                                    modifier = Modifier.testTag("settings_grant_mic_button")
                                ) {
                                    Text("Grant")
                                }
                            } else {
                                OutlinedButton(onClick = onOpenAppSettings) {
                                    Text("System")
                                }
                            }
                        }

                        SettingsToggleRow(
                            title = "Voice Responses (TTS)",
                            subtitle = "Speak confirmation replies after commands",
                            checked = settings.voiceResponsesEnabled,
                            onCheckedChange = onVoiceResponsesToggle,
                            testTag = "settings_voice_responses_switch"
                        )

                        Text("Voice Language", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            languages.forEach { (tag, label) ->
                                FilterChip(
                                    selected = settings.voiceLanguage == tag,
                                    onClick = { onVoiceLanguageChange(tag) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = sonicColors.neonPrimary.copy(alpha = 0.2f),
                                        selectedLabelColor = sonicColors.neonPrimary
                                    )
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenCommands,
                            border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_open_commands_button")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp), tint = sonicColors.neonPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Custom Voice Commands & History")
                        }
                    }
                }
            }

            // Playback Preferences
            item {
                SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Playback Behavior", style = MaterialTheme.typography.titleLarge)

                        SettingsToggleRow(
                            title = "Screen-Off Background Music",
                            subtitle = "Keep background service & audio running when mobile screen turns off",
                            checked = settings.backgroundAudioEnabled,
                            onCheckedChange = onBackgroundAudioToggle,
                            testTag = "settings_background_audio_switch"
                        )

                        SettingsToggleRow(
                            title = "Auto Next",
                            subtitle = "Automatically advance when a track completes",
                            checked = settings.autoNextEnabled,
                            onCheckedChange = onAutoNextToggle,
                            testTag = "settings_auto_next_switch"
                        )

                        SettingsToggleRow(
                            title = "Shuffle",
                            subtitle = "Play songs in randomized sequence",
                            checked = settings.shuffleEnabled,
                            onCheckedChange = onShuffleToggle,
                            testTag = "settings_shuffle_switch"
                        )

                        OutlinedButton(
                            onClick = onOpenDjEqualizer,
                            border = BorderStroke(1.dp, sonicColors.neonSecondary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_open_dj_eq_button")
                        ) {
                            Icon(Icons.Default.Equalizer, contentDescription = null, modifier = Modifier.size(18.dp), tint = sonicColors.neonSecondary)
                            Spacer(Modifier.width(8.dp))
                            Text("DJ Mix & Equalizer (${djState.selectedPreset.label}: Bass ${djState.bassLevel}% / Voice ${djState.voiceLevel}% / BGM ${djState.bgmLevel}%)")
                        }

                        Text("Repeat Mode", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RepeatMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.repeatMode == mode,
                                    onClick = { onRepeatModeChange(mode) },
                                    label = { Text(mode.label) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text("Default Startup Playlist", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            playlists.forEach { playlist ->
                                FilterChip(
                                    selected = settings.defaultPlaylistId == playlist.id,
                                    onClick = { onDefaultPlaylistChange(playlist.id) },
                                    label = { Text(playlist.name) }
                                )
                            }
                        }
                    }
                }
            }

            // Sleep Timer & Display
            item {
                SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = sonicColors.neonSecondary)
                            Text("Sleep Timer & Display", style = MaterialTheme.typography.titleLarge)
                        }

                        if (playback.sleepTimerRemainingSeconds > 0) {
                            Text(
                                text = "Active countdown: ${TimeFormatters.formatSeconds(playback.sleepTimerRemainingSeconds)} remaining",
                                style = MaterialTheme.typography.labelLarge,
                                color = sonicColors.neonPrimary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            timerOptions.forEach { mins ->
                                val selected = if (mins == 0) {
                                    playback.sleepTimerRemainingSeconds == 0
                                } else {
                                    settings.sleepTimerMinutes == mins && playback.sleepTimerRemainingSeconds > 0
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSleepTimerChange(mins) },
                                    label = { Text(if (mins == 0) "Off" else "${mins}m") },
                                    modifier = Modifier.testTag("settings_timer_$mins")
                                )
                            }
                        }

                        SettingsToggleRow(
                            title = "Keep Screen Awake",
                            subtitle = "Prevent screen sleep while controlling music (always on in Bath Mode)",
                            checked = settings.keepScreenAwake,
                            onCheckedChange = onKeepScreenAwakeToggle,
                            testTag = "settings_keep_awake_switch"
                        )
                    }
                }
            }

            // Theme Lighting
            item {
                SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = sonicColors.neonPrimary)
                            Column {
                                Text("Theatre Lighting & Theme", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "Spotify Emerald, Neon Obsidian & Beat-Reactive Theatre Lights",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (settings.themeStyle == AppThemeStyle.BEAT_THEATRE) {
                            androidx.compose.material3.Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = sonicColors.neonPrimary.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = sonicColors.neonSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (playback.isPlaying) {
                                            "Beat Sync Live • Pulsing theatre lights with ${playback.currentSong?.title ?: "track"} (${sonicColors.beatTempoBpm} BPM)"
                                        } else {
                                            "Beat Sync Ready • Play any song to pulse theatre lights with the beat"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        AppThemeStyle.entries.forEach { style ->
                            val selected = settings.themeStyle == style
                            val swatches = themeSwatchColors(style)
                            SonicGlassCard(
                                highlightBorder = selected,
                                onClick = { onThemeStyleChange(style) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_theme_${style.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                            swatches.forEach { dotColor ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .background(dotColor, CircleShape)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(style.label, style = MaterialTheme.typography.titleMedium)
                                                if (style == AppThemeStyle.SPOTIFY_DARK) {
                                                    androidx.compose.material3.Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = Color(0xFF1DB954).copy(alpha = 0.22f)
                                                    ) {
                                                        Text(
                                                            text = "SPOTIFY",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color(0xFF1ED760),
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                } else if (style == AppThemeStyle.BEAT_THEATRE) {
                                                    androidx.compose.material3.Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = sonicColors.neonSecondary.copy(alpha = 0.2f)
                                                    ) {
                                                        Text(
                                                            text = "BEAT SYNC",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = sonicColors.neonSecondary,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                style.subtitle,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = if (style == AppThemeStyle.BEAT_THEATRE) Icons.Default.AutoAwesome else Icons.Default.CheckCircle,
                                            contentDescription = "Active theme",
                                            tint = sonicColors.neonPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Audio Connection Settings
            item {
                SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Audio Connection Settings", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Connected Output: ${audioState.primaryDevice?.name ?: "Phone Speaker"} (${audioState.primaryDevice?.typeLabel ?: "Local"})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (audioState.isExternalConnected) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenBluetoothSettings,
                                colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_bluetooth_button")
                            ) {
                                Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Bluetooth")
                            }
                            Button(
                                onClick = onOpenCastSettings,
                                colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonSecondary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_cast_button")
                            ) {
                                Icon(Icons.Default.Cast, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Cast / TV")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenAudioPanel,
                            border = BorderStroke(1.dp, sonicColors.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_audio_panel_button")
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("System Audio Output Switcher")
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val sonicColors = LocalSonicColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = sonicColors.neonPrimary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
