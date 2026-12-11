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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlaylistItem
import com.example.model.YouTubeSearchResult
import com.example.ui.components.SonicGlassCard
import com.example.ui.components.YouTubeThumbnailImage
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusError

@Composable
fun SearchScreen(
    searchQuery: String,
    searchResults: List<YouTubeSearchResult>,
    isSearching: Boolean,
    searchError: String?,
    playlists: List<PlaylistItem>,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onPlayResult: (YouTubeSearchResult) -> Unit,
    onPlayAllResults: () -> Unit,
    onAddResultToPlaylist: (YouTubeSearchResult, Long) -> Unit,
    onOpenYouTubeApp: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    var pendingAddResult by remember { mutableStateOf<YouTubeSearchResult?>(null) }

    val quickQueries = listOf(
        "Telugu songs",
        "Hindi songs",
        "English songs",
        "Lo-fi chill beats",
        "Home theatre bass",
        "Relaxing piano"
    )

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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("search_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = sonicColors.neonPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Smart Music Search",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Search YouTube & play directly in AURASONIC",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenYouTubeApp,
                        border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("search_open_youtube_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open YouTube",
                            tint = sonicColors.neonPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("YouTube", color = sonicColors.neonPrimary)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onQueryChange,
                        placeholder = { Text("Enter song, artist, or mood…") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearch(searchQuery) }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = sonicColors.neonPrimary,
                            unfocusedBorderColor = sonicColors.cardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_query_input")
                    )
                    Button(
                        onClick = { onSearch(searchQuery) },
                        colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("search_submit_button")
                    ) {
                        Text("Search")
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickQueries.forEach { preset ->
                        FilterChip(
                            selected = searchQuery.equals(preset, ignoreCase = true),
                            onClick = { onSearch(preset) },
                            label = { Text(preset) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = sonicColors.neonSecondary.copy(alpha = 0.25f),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (isSearching) {
                item {
                    SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(
                                color = sonicColors.neonPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Searching YouTube for \"$searchQuery\"…",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            if (searchError != null) {
                item {
                    SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = StatusError)
                            Text(
                                text = searchError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = StatusError,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { onSearch(searchQuery) }) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }

            if (!isSearching && searchResults.isEmpty() && searchError == null) {
                item {
                    SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = sonicColors.neonPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text("Search YouTube Music", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Type any song name, artist, or say \"Search Telugu songs\" using voice control.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (!isSearching && searchResults.isNotEmpty()) {
                item {
                    SonicGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        highlightBorder = true
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${searchResults.size} YouTube Results Ready",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Plays line by line without stopping when each song finishes.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Button(
                                onClick = onPlayAllResults,
                                colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonSecondary),
                                modifier = Modifier
                                    .height(46.dp)
                                    .testTag("search_play_all_button")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Play All")
                            }
                        }
                    }
                }
            }

            itemsIndexed(searchResults, key = { _, item -> item.videoId }) { index, result ->
                SonicGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_result_card_$index")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 116.dp, height = 66.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black)
                            ) {
                                YouTubeThumbnailImage(
                                    videoId = result.videoId,
                                    preferredUrl = result.thumbnailUrl,
                                    fallbackRes = R.drawable.img_theatre_backdrop,
                                    contentDescription = "${result.title} thumbnail",
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color.Black.copy(alpha = 0.78f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = result.durationText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = result.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = result.channelTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = sonicColors.neonPrimary.copy(alpha = 0.14f),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = result.durationText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sonicColors.neonPrimary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onPlayResult(result) },
                                colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("search_play_button_$index")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Play In App")
                            }
                            OutlinedButton(
                                onClick = { pendingAddResult = result },
                                border = BorderStroke(1.dp, sonicColors.neonSecondary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("search_add_playlist_button_$index")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = sonicColors.neonSecondary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Playlist", color = Color.White)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    pendingAddResult?.let { selected ->
        AlertDialog(
            onDismissRequest = { pendingAddResult = null },
            title = { Text("Save to Playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = selected.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = sonicColors.neonPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    playlists.forEach { playlist ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = sonicColors.cardGlass,
                            border = BorderStroke(1.dp, sonicColors.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onAddResultToPlaylist(selected, playlist.id)
                                    pendingAddResult = null
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(playlist.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${playlist.songs.size} tracks",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pendingAddResult = null }) { Text("Cancel") }
            }
        )
    }
}
