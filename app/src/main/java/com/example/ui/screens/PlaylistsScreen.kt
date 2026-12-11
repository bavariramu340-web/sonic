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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PlaybackUiState
import com.example.model.PlaylistItem
import com.example.model.RepeatMode
import com.example.model.SongItem
import com.example.model.UserSettings
import com.example.ui.components.SonicGlassCard
import com.example.ui.components.SongArtworkBox
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusError
import com.example.util.TimeFormatters
import com.example.util.YouTubeUtils

@Composable
fun PlaylistsScreen(
    playlists: List<PlaylistItem>,
    playback: PlaybackUiState,
    settings: UserSettings,
    onSelectPlaylist: (Long, Boolean) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (PlaylistItem) -> Unit,
    onAddYouTubeSong: (Long, String, String, String) -> Unit,
    onAddManualSong: (Long, String, String, Int, Int) -> Unit,
    onEditSongTitle: (SongItem, String) -> Unit,
    onRemoveSong: (Long, SongItem) -> Unit,
    onMoveSongUp: (Long, Int) -> Unit,
    onMoveSongDown: (Long, Int, Int) -> Unit,
    onPlaySongAt: (Long, Int) -> Unit,
    onOpenInYouTube: (SongItem) -> Unit,
    onToggleAutoNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleQueueLock: () -> Unit,
    onOpenSearch: () -> Unit,
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val selectedPlaylist = playlists.firstOrNull { it.id == playback.activePlaylistId } ?: playlists.firstOrNull()

    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showAddSongDialog by remember { mutableStateOf(false) }
    var editingSong by remember { mutableStateOf<SongItem?>(null) }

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
            // Header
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
                            .testTag("playlists_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Playlist Manager",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Saved locally • YouTube & manual queues",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenSearch,
                            border = BorderStroke(1.dp, sonicColors.neonPrimary),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("playlists_search_youtube_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = sonicColors.neonPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Search", color = sonicColors.neonPrimary)
                        }
                        Button(
                            onClick = { showCreatePlaylistDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("create_playlist_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New")
                        }
                    }
                }
            }

            // Playlist Selector Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    playlists.forEach { playlist ->
                        val isSelected = playlist.id == selectedPlaylist?.id
                        SonicGlassCard(
                            highlightBorder = isSelected,
                            onClick = { onSelectPlaylist(playlist.id, false) },
                            modifier = Modifier
                                .width(154.dp)
                                .testTag("playlist_card_${playlist.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SongArtworkBox(
                                    song = playlist.songs.firstOrNull(),
                                    playlistArtKey = playlist.artKey,
                                    size = 46.dp,
                                    cornerRadius = 10.dp
                                )
                                Text(
                                    text = playlist.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) sonicColors.neonPrimary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${playlist.songs.size} song${if (playlist.songs.size == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Active Playlist Controls Strip (Auto Next, Repeat, Shuffle, Queue Lock)
            item {
                SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (selectedPlaylist != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedPlaylist.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = sonicColors.neonPrimary
                                    )
                                    Text(
                                        text = selectedPlaylist.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                                if (!selectedPlaylist.isDefault) {
                                    IconButton(
                                        onClick = { onDeletePlaylist(selectedPlaylist) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("delete_playlist_button")
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete playlist",
                                            tint = StatusError
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onSelectPlaylist(selectedPlaylist.id, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonSecondary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("play_selected_playlist_button")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Play Order")
                                }
                                OutlinedButton(
                                    onClick = { showAddSongDialog = true },
                                    border = BorderStroke(1.dp, sonicColors.neonPrimary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("add_song_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = sonicColors.neonPrimary)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add Song", color = sonicColors.neonPrimary)
                                }
                            }
                        }

                        // Playback mode chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = settings.autoNextEnabled,
                                onClick = onToggleAutoNext,
                                label = { Text("Auto Next") },
                                leadingIcon = {
                                    Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = sonicColors.neonPrimary.copy(alpha = 0.2f),
                                    selectedLabelColor = sonicColors.neonPrimary,
                                    selectedLeadingIconColor = sonicColors.neonPrimary
                                ),
                                modifier = Modifier.testTag("chip_auto_next")
                            )
                            FilterChip(
                                selected = settings.repeatMode != RepeatMode.OFF,
                                onClick = onCycleRepeat,
                                label = { Text(settings.repeatMode.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (settings.repeatMode == RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = sonicColors.neonSecondary.copy(alpha = 0.22f),
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = sonicColors.neonSecondary
                                ),
                                modifier = Modifier.testTag("chip_repeat")
                            )
                            FilterChip(
                                selected = settings.shuffleEnabled,
                                onClick = onToggleShuffle,
                                label = { Text("Shuffle") },
                                leadingIcon = {
                                    Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = sonicColors.neonPrimary.copy(alpha = 0.2f),
                                    selectedLabelColor = sonicColors.neonPrimary,
                                    selectedLeadingIconColor = sonicColors.neonPrimary
                                ),
                                modifier = Modifier.testTag("chip_shuffle")
                            )
                            FilterChip(
                                selected = settings.queueLocked,
                                onClick = onToggleQueueLock,
                                label = { Text(if (settings.queueLocked) "Queue Locked" else "Queue Lock") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (settings.queueLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = sonicColors.neonSecondary.copy(alpha = 0.22f),
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = sonicColors.neonSecondary
                                ),
                                modifier = Modifier.testTag("chip_queue_lock")
                            )
                        }
                    }
                }
            }

            // Songs List
            val songs = selectedPlaylist?.songs.orEmpty()
            if (songs.isEmpty()) {
                item {
                    SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = sonicColors.neonPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text("This playlist is empty", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tap Add Song to paste a YouTube link or add a custom track.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (selectedPlaylist != null) {
                itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                    val isPlayingThis = playback.currentSong?.id == song.id
                    SonicGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("playlist_song_card_$index"),
                        highlightBorder = isPlayingThis,
                        onClick = { onPlaySongAt(selectedPlaylist.id, index) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isPlayingThis) sonicColors.neonPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(24.dp)
                                )
                                SongArtworkBox(
                                    song = song,
                                    playlistArtKey = selectedPlaylist.artKey,
                                    size = 52.dp,
                                    cornerRadius = 12.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isPlayingThis) sonicColors.neonPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${song.artist} • ${TimeFormatters.formatSeconds(song.durationSeconds)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (song.youtubeVideoId != null) {
                                        sonicColors.neonPrimary.copy(alpha = 0.14f)
                                    } else {
                                        sonicColors.cardBorder.copy(alpha = 0.45f)
                                    }
                                ) {
                                    Text(
                                        text = if (song.youtubeVideoId != null) "YouTube URL" else "Manual Track",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (song.youtubeVideoId != null) sonicColors.neonPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (song.youtubeUrl != null) {
                                        IconButton(
                                            onClick = { onOpenInYouTube(song) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = "Open in YouTube",
                                                tint = sonicColors.neonPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { editingSong = song },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("edit_song_button_$index")
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit song title",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveSongUp(selectedPlaylist.id, index) },
                                        enabled = index > 0 && !settings.queueLocked,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ArrowUpward,
                                            contentDescription = "Move up",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveSongDown(selectedPlaylist.id, index, songs.size) },
                                        enabled = index < songs.lastIndex && !settings.queueLocked,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ArrowDownward,
                                            contentDescription = "Move down",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onRemoveSong(selectedPlaylist.id, song) },
                                        enabled = !settings.queueLocked,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("delete_song_button_$index")
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Remove song",
                                            tint = if (settings.queueLocked) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f) else StatusError,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
            onCreate = { name, desc ->
                onCreatePlaylist(name, desc)
                showCreatePlaylistDialog = false
            }
        )
    }

    if (showAddSongDialog && selectedPlaylist != null) {
        AddSongDialog(
            playlistName = selectedPlaylist.name,
            onDismiss = { showAddSongDialog = false },
            onAddYouTube = { url, title, artist ->
                onAddYouTubeSong(selectedPlaylist.id, url, title, artist)
                showAddSongDialog = false
            },
            onAddManual = { title, artist, mins, secs ->
                onAddManualSong(selectedPlaylist.id, title, artist, mins, secs)
                showAddSongDialog = false
            }
        )
    }

    editingSong?.let { target ->
        EditSongTitleDialog(
            currentTitle = target.title,
            onDismiss = { editingSong = null },
            onSave = { newTitle ->
                onEditSongTitle(target, newTitle)
                editingSong = null
            }
        )
    }
}

@Composable
private fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Playlist") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_playlist_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, description.ifBlank { "Custom home theatre playlist" }) },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("dialog_create_playlist_confirm")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddSongDialog(
    playlistName: String,
    onDismiss: () -> Unit,
    onAddYouTube: (String, String, String) -> Unit,
    onAddManual: (String, String, Int, Int) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var ytUrl by remember { mutableStateOf("") }
    var ytTitle by remember { mutableStateOf("") }
    var ytArtist by remember { mutableStateOf("") }

    var manualTitle by remember { mutableStateOf("") }
    var manualArtist by remember { mutableStateOf("") }
    var manualMins by remember { mutableStateOf("3") }
    var manualSecs by remember { mutableStateOf("30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Song to $playlistName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("YouTube Link") },
                        icon = { Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Manual") },
                        icon = { Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }

                if (selectedTab == 0) {
                    OutlinedTextField(
                        value = ytUrl,
                        onValueChange = { ytUrl = it },
                        label = { Text("YouTube URL (youtube.com / youtu.be)") },
                        singleLine = true,
                        isError = ytUrl.isNotBlank() && !YouTubeUtils.isValidYouTubeUrl(ytUrl),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_youtube_url_input")
                    )
                    OutlinedTextField(
                        value = ytTitle,
                        onValueChange = { ytTitle = it },
                        label = { Text("Song Title (auto-fetches if blank)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ytArtist,
                        onValueChange = { ytArtist = it },
                        label = { Text("Artist / Channel (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = manualTitle,
                        onValueChange = { manualTitle = it },
                        label = { Text("Song Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_manual_title_input")
                    )
                    OutlinedTextField(
                        value = manualArtist,
                        onValueChange = { manualArtist = it },
                        label = { Text("Artist") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = manualMins,
                            onValueChange = { manualMins = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Minutes") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = manualSecs,
                            onValueChange = { manualSecs = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Seconds") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedTab == 0) {
                        onAddYouTube(ytUrl, ytTitle, ytArtist)
                    } else {
                        onAddManual(
                            manualTitle,
                            manualArtist,
                            manualMins.toIntOrNull() ?: 3,
                            manualSecs.toIntOrNull() ?: 0
                        )
                    }
                },
                enabled = if (selectedTab == 0) YouTubeUtils.isValidYouTubeUrl(ytUrl) else manualTitle.isNotBlank(),
                modifier = Modifier.testTag("dialog_add_song_confirm")
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EditSongTitleDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var title by remember { mutableStateOf(currentTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Song Title") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Song Title") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dialog_edit_title_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(title) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("dialog_edit_title_confirm")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
