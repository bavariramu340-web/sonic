package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.ai.AiAssistantInsight
import com.example.ai.AiMoodMixSuggestion
import com.example.model.AssistantHistoryEntry
import com.example.model.CommandCategory
import com.example.model.CustomVoiceCommand
import com.example.model.VoiceCommandDefinition
import com.example.model.VoiceState
import com.example.ui.components.AiDjSuggestionCard
import com.example.ui.components.AiStatusNoticeBanner
import com.example.ui.components.SonicGlassCard
import com.example.ui.components.VoiceControlHubCard
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.util.VoiceCommandParser

@Composable
fun CommandsScreen(
    voiceState: VoiceState,
    assistantHistory: List<AssistantHistoryEntry>,
    customCommands: List<CustomVoiceCommand>,
    aiStatusNotice: String,
    aiSuggestions: List<AiMoodMixSuggestion>,
    aiInsight: AiAssistantInsight?,
    isAiLoading: Boolean,
    onMicClick: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onSubmitTextCommand: (String) -> Unit,
    onRunCommand: (VoiceCommandDefinition) -> Unit,
    onAddCustomCommand: (String, String) -> Unit,
    onDeleteCustomCommand: (Long) -> Unit,
    onLoadAiMood: (String) -> Unit,
    onGenerateAiMix: (String) -> Unit,
    onPlayAiSuggestion: (AiMoodMixSuggestion) -> Unit,
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    var activeTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf<CommandCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var aiPromptText by remember { mutableStateOf("") }
    var selectedCommand by remember { mutableStateOf<VoiceCommandDefinition?>(null) }
    var showAddCustomDialog by remember { mutableStateOf(false) }

    val filtered = remember(selectedCategory, searchQuery) {
        VoiceCommandParser.commandCatalog.filter { cmd ->
            val catMatch = selectedCategory == null || cmd.category == selectedCategory
            val q = searchQuery.trim()
            val textMatch = q.isEmpty() ||
                cmd.phrase.contains(q, ignoreCase = true) ||
                cmd.description.contains(q, ignoreCase = true) ||
                cmd.aliases.any { it.contains(q, ignoreCase = true) }
            catMatch && textMatch
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            .testTag("commands_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = Color.White
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Command Center",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Smart assistant console, command catalog, history & custom triggers.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                VoiceControlHubCard(
                    voiceState = voiceState,
                    onMicClick = onMicClick,
                    onRequestPermission = onRequestMicPermission,
                    onSubmitTextCommand = onSubmitTextCommand
                )
            }

            item {
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = sonicColors.cardGlass,
                    contentColor = sonicColors.neonPrimary
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text("Commands", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = { Text("History", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    Tab(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        text = { Text("Custom", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    Tab(
                        selected = activeTab == 3,
                        onClick = { activeTab = 3 },
                        text = { Text("AI Studio", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("commands_ai_studio_tab")
                    )
                }
            }

            when (activeTab) {
                0 -> {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search voice commands…") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("commands_search_input")
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("All (${VoiceCommandParser.commandCatalog.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = sonicColors.neonPrimary.copy(alpha = 0.2f),
                                    selectedLabelColor = sonicColors.neonPrimary
                                ),
                                modifier = Modifier.testTag("cmd_filter_all")
                            )
                            CommandCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = {
                                        selectedCategory = if (selectedCategory == category) null else category
                                    },
                                    label = { Text(category.title) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = sonicColors.neonSecondary.copy(alpha = 0.24f),
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("cmd_filter_${category.name.lowercase()}")
                                )
                            }
                        }
                    }

                    items(filtered, key = { it.id }) { cmd ->
                        SonicGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("command_card_${cmd.id}"),
                            onClick = { selectedCommand = cmd }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = when (cmd.category) {
                                        CommandCategory.PLAYBACK -> Icons.Default.PlayCircleOutline
                                        CommandCategory.PLAYLIST -> Icons.AutoMirrored.Filled.QueueMusic
                                        CommandCategory.VOLUME -> Icons.AutoMirrored.Filled.VolumeUp
                                        CommandCategory.BATH_MODE -> Icons.Default.Bathtub
                                        CommandCategory.NAVIGATION -> Icons.Default.Navigation
                                        CommandCategory.STATUS -> Icons.Default.Info
                                    },
                                    contentDescription = cmd.category.title,
                                    tint = sonicColors.neonPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "\"${cmd.phrase}\"",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${cmd.category.title} • Tap for description",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.Default.GraphicEq,
                                    contentDescription = "Inspect command",
                                    tint = sonicColors.neonSecondary
                                )
                            }
                        }
                    }
                }

                1 -> {
                    if (assistantHistory.isEmpty()) {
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
                                        Icons.Default.History,
                                        contentDescription = null,
                                        tint = sonicColors.neonPrimary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text("No command history yet", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Speak or run any voice command to see recognized phrases and assistant responses here.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(assistantHistory, key = { it.id }) { entry ->
                            SonicGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onSubmitTextCommand(entry.commandText) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (entry.isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = if (entry.isError) StatusError else StatusSuccess
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "\"${entry.commandText}\"",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = entry.responseText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = entry.timestampLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sonicColors.neonPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Custom Voice Shortcuts",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Button(
                                onClick = { showAddCustomDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("add_custom_command_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                    }

                    items(customCommands, key = { it.id }) { custom ->
                        SonicGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_command_card_${custom.id}"),
                            onClick = { onSubmitTextCommand(custom.triggerPhrase) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, tint = sonicColors.neonSecondary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Say: \"${custom.triggerPhrase}\"",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sonicColors.neonPrimary
                                    )
                                    Text(
                                        text = "Runs: \"${custom.mappedCommand}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onSubmitTextCommand(custom.triggerPhrase) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Run custom command", tint = sonicColors.neonPrimary)
                                }
                                IconButton(
                                    onClick = { onDeleteCustomCommand(custom.id) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete custom command", tint = StatusError)
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        AiStatusNoticeBanner(notice = aiStatusNotice)
                    }

                    item {
                        SonicGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = sonicColors.neonPrimary)
                                    Text(
                                        text = "Smart AI Mix Generator",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isAiLoading) {
                                        Spacer(Modifier.weight(1f))
                                        CircularProgressIndicator(
                                            color = sonicColors.neonPrimary,
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = aiPromptText,
                                        onValueChange = { aiPromptText = it },
                                        placeholder = { Text("Describe vibe, singer, or language…") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("commands_ai_prompt_input")
                                    )
                                    Button(
                                        onClick = {
                                            if (aiPromptText.isNotBlank()) {
                                                onGenerateAiMix(aiPromptText)
                                                aiPromptText = ""
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("commands_ai_generate_button")
                                    ) {
                                        Text("Generate")
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Bath Relax", "Telugu Hits", "Hindi Soul", "Theatre Bass").forEach { mood ->
                                        OutlinedButton(
                                            onClick = { onLoadAiMood(mood) },
                                            border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.45f))
                                        ) {
                                            Text(mood, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    aiInsight?.let { insight ->
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = sonicColors.neonPrimary.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = insight.headline,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sonicColors.neonPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = insight.body,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    insight.suggestedSearchQuery?.let { query ->
                                        Button(
                                            onClick = { onSubmitTextCommand("Play $query") },
                                            colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonSecondary),
                                            modifier = Modifier.height(44.dp)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Search & Play Line-by-Line")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(aiSuggestions, key = { it.id }) { suggestion ->
                        AiDjSuggestionCard(
                            suggestion = suggestion,
                            onPlaySuggestion = { onPlayAiSuggestion(suggestion) }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    selectedCommand?.let { cmd ->
        AlertDialog(
            onDismissRequest = { selectedCommand = null },
            title = {
                Text(
                    text = "\"${cmd.phrase}\"",
                    color = sonicColors.neonPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Category: ${cmd.category.title}",
                        style = MaterialTheme.typography.labelLarge,
                        color = sonicColors.neonSecondary
                    )
                    Text(
                        text = cmd.description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    if (cmd.aliases.isNotEmpty()) {
                        Text(
                            text = "Also works with: ${cmd.aliases.joinToString(", ") { "\"$it\"" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Sample voice response: \"${cmd.sampleResponse}\"",
                        style = MaterialTheme.typography.labelMedium,
                        color = sonicColors.neonPrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRunCommand(cmd)
                        selectedCommand = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = sonicColors.neonPrimary),
                    modifier = Modifier.testTag("dialog_run_command_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Run Command")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedCommand = null }) { Text("Close") }
            }
        )
    }

    if (showAddCustomDialog) {
        AddCustomVoiceCommandDialog(
            onDismiss = { showAddCustomDialog = false },
            onSave = { trigger, mapped ->
                onAddCustomCommand(trigger, mapped)
                showAddCustomDialog = false
            }
        )
    }
}

@Composable
private fun AddCustomVoiceCommandDialog(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var trigger by remember { mutableStateOf("") }
    var mapped by remember { mutableStateOf("Play Telugu songs") }

    val presets = listOf(
        "Start bath playlist",
        "Start home theatre playlist",
        "Play relaxing music",
        "Play Telugu songs",
        "Play Hindi songs",
        "Start Bath Mode"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Voice Command") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = trigger,
                    onValueChange = { trigger = it },
                    label = { Text("When I say (e.g. Cinema time)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_cmd_trigger_input")
                )
                OutlinedTextField(
                    value = mapped,
                    onValueChange = { mapped = it },
                    label = { Text("Execute command") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_cmd_mapped_input")
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { preset ->
                        OutlinedButton(
                            onClick = { mapped = preset },
                            border = BorderStroke(1.dp, LocalSonicColors.current.cardBorder)
                        ) {
                            Text(preset, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(trigger, mapped) },
                enabled = trigger.isNotBlank() && mapped.isNotBlank(),
                modifier = Modifier.testTag("custom_cmd_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
