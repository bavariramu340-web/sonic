package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiDjEqRecommendation
import com.example.model.DjMixerState
import com.example.model.DjPreset
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DjEqualizerModalSheet(
    djState: DjMixerState,
    currentSongTitle: String?,
    aiAutoEqEnabled: Boolean,
    aiStatusNotice: String,
    aiEqRecommendation: AiDjEqRecommendation?,
    onDismiss: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleAiAutoEq: (Boolean) -> Unit,
    onSelectPreset: (DjPreset) -> Unit,
    onUpdateLevels: (bass: Int, voice: Int, bgm: Int, gain: Int) -> Unit,
    onRunAiAutoTune: () -> Unit
) {
    val sonicColors = LocalSonicColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sonicColors.deepSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + Master Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Equalizer,
                        contentDescription = "DJ Mixer Equalizer",
                        tint = sonicColors.neonPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "DJ Mix & Equalizer",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentSongTitle ?: "Tune Bass, Voice & BGM Live",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = djState.eqEnabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = sonicColors.neonPrimary
                    ),
                    modifier = Modifier.testTag("dj_eq_master_switch")
                )
            }

            // Hardware DSP Connection Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (djState.hardwareDspAttached) StatusSuccess.copy(alpha = 0.14f) else StatusWarning.copy(alpha = 0.14f),
                border = BorderStroke(
                    1.dp,
                    if (djState.hardwareDspAttached) StatusSuccess.copy(alpha = 0.55f) else StatusWarning.copy(alpha = 0.55f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = djState.dspStatusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            // Live 5-Band EQ Curve Canvas
            DjSpectrumCurveCanvas(
                djState = djState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            )

            // AI Smart Auto-Tune Row + Sample AI Notice
            AiStatusNoticeBanner(notice = aiStatusNotice)

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (aiAutoEqEnabled) sonicColors.neonPrimary.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.04f),
                border = BorderStroke(
                    1.dp,
                    if (aiAutoEqEnabled) sonicColors.neonPrimary.copy(alpha = 0.65f) else sonicColors.cardBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI DJ Auto-Adjust Every Song",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "Automatically tunes Bass, Voice & BGM whenever a new track starts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = aiAutoEqEnabled,
                        onCheckedChange = onToggleAiAutoEq,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = sonicColors.neonPrimary
                        ),
                        modifier = Modifier.testTag("dj_ai_auto_eq_switch")
                    )
                }
            }

            Button(
                onClick = onRunAiAutoTune,
                colors = ButtonDefaults.buttonColors(
                    containerColor = sonicColors.neonSecondary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("dj_ai_auto_tune_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "AI Tune EQ for Current Track",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            aiEqRecommendation?.let { rec ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = sonicColors.neonPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, sonicColors.neonPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = rec.reasoning,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Presets Row
            Text(
                text = "DJ Sound Presets",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DjPreset.entries.forEach { preset ->
                    val selected = djState.selectedPreset == preset
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPreset(preset) },
                        label = { Text(preset.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = sonicColors.neonPrimary.copy(alpha = 0.24f),
                            selectedLabelColor = sonicColors.neonPrimary
                        ),
                        modifier = Modifier.testTag("dj_preset_${preset.name.lowercase()}")
                    )
                }
            }

            // Bass Slider (60Hz - 230Hz)
            DjBandControlRow(
                title = "Bass & Subwoofer",
                subtitle = "60Hz – 230Hz Punch",
                icon = Icons.Default.Speaker,
                accentColor = sonicColors.neonPrimary,
                value = djState.bassLevel,
                enabled = djState.eqEnabled,
                onValueChange = { nextBass ->
                    onUpdateLevels(nextBass, djState.voiceLevel, djState.bgmLevel, djState.loudnessGain)
                },
                sliderTestTag = "dj_bass_slider"
            )

            // Voice Slider (910Hz - 3.6kHz)
            DjBandControlRow(
                title = "Voice & Vocals",
                subtitle = "1kHz – 3.6kHz Presence",
                icon = Icons.Default.RecordVoiceOver,
                accentColor = sonicColors.neonSecondary,
                value = djState.voiceLevel,
                enabled = djState.eqEnabled,
                onValueChange = { nextVoice ->
                    onUpdateLevels(djState.bassLevel, nextVoice, djState.bgmLevel, djState.loudnessGain)
                },
                sliderTestTag = "dj_voice_slider"
            )

            // BGM / Instruments Slider (Mid-Lows + 14kHz Highs)
            DjBandControlRow(
                title = "BGM & Instruments",
                subtitle = "Stereo Harmony & 14kHz Shimmer",
                icon = Icons.Default.MusicNote,
                accentColor = Color(0xFF38BDF8),
                value = djState.bgmLevel,
                enabled = djState.eqEnabled,
                onValueChange = { nextBgm ->
                    onUpdateLevels(djState.bassLevel, djState.voiceLevel, nextBgm, djState.loudnessGain)
                },
                sliderTestTag = "dj_bgm_slider"
            )

            // Master Gain / Loudness Enhancer
            DjBandControlRow(
                title = "Theatre Gain Boost",
                subtitle = "Loudness Enhancer Drive",
                icon = Icons.Default.GraphicEq,
                accentColor = Color(0xFFF472B6),
                value = djState.loudnessGain,
                enabled = djState.eqEnabled,
                onValueChange = { nextGain ->
                    onUpdateLevels(djState.bassLevel, djState.voiceLevel, djState.bgmLevel, nextGain)
                },
                sliderTestTag = "dj_gain_slider"
            )

            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, sonicColors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("dj_eq_done_button")
            ) {
                Text("Done", color = Color.White)
            }
        }
    }
}

@Composable
private fun DjBandControlRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    value: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
    sliderTestTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.04f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = if (enabled) 0.35f else 0.14f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    text = if (enabled) "$value%" else "OFF",
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = { onValueChange((value - 8).coerceIn(0, 100)) },
                    enabled = enabled,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.size(width = 48.dp, height = 40.dp)
                ) {
                    Text("-")
                }
                Slider(
                    value = value.toFloat(),
                    onValueChange = { onValueChange(it.toInt()) },
                    valueRange = 0f..100f,
                    enabled = enabled,
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor,
                        inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag(sliderTestTag)
                )
                OutlinedButton(
                    onClick = { onValueChange((value + 8).coerceIn(0, 100)) },
                    enabled = enabled,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.size(width = 48.dp, height = 40.dp)
                ) {
                    Text("+")
                }
            }
        }
    }
}

@Composable
private fun DjSpectrumCurveCanvas(
    djState: DjMixerState,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val active = djState.eqEnabled
    val bassNorm by animateFloatAsState(
        targetValue = if (active) djState.bassLevel / 100f else 0.5f,
        animationSpec = tween(220),
        label = "bassNorm"
    )
    val bgmLowNorm by animateFloatAsState(
        targetValue = if (active) ((djState.bassLevel * 0.35f + djState.bgmLevel * 0.65f) / 100f) else 0.5f,
        animationSpec = tween(220),
        label = "bgmLowNorm"
    )
    val voiceNorm by animateFloatAsState(
        targetValue = if (active) djState.voiceLevel / 100f else 0.5f,
        animationSpec = tween(220),
        label = "voiceNorm"
    )
    val bgmHiNorm by animateFloatAsState(
        targetValue = if (active) djState.bgmLevel / 100f else 0.5f,
        animationSpec = tween(220),
        label = "bgmHiNorm"
    )
    val gainBoost by animateFloatAsState(
        targetValue = if (active) djState.loudnessGain / 100f else 0f,
        animationSpec = tween(220),
        label = "gainBoost"
    )

    Box(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val midY = h * 0.5f
            val amp = h * 0.38f

            // Reference 0dB line + band grid
            drawLine(
                color = Color.White.copy(alpha = 0.14f),
                start = Offset(0f, midY),
                end = Offset(w, midY),
                strokeWidth = 2f
            )

            val points = listOf(
                Offset(0f, h - (bassNorm * 0.85f + gainBoost * 0.15f).coerceIn(0.08f, 0.96f) * h),
                Offset(w * 0.25f, h - (bgmLowNorm * 0.85f + gainBoost * 0.15f).coerceIn(0.08f, 0.96f) * h),
                Offset(w * 0.52f, h - (voiceNorm * 0.85f + gainBoost * 0.15f).coerceIn(0.08f, 0.96f) * h),
                Offset(w * 0.78f, h - (bgmHiNorm * 0.85f + gainBoost * 0.15f).coerceIn(0.08f, 0.96f) * h),
                Offset(w, midY + (0.5f - bgmHiNorm) * amp)
            )

            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.lastIndex) {
                    val p0 = points[i]
                    val p1 = points[i + 1]
                    val cx = (p0.x + p1.x) / 2f
                    cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                }
            }

            val fillPath = Path().apply {
                addPath(strokePath)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    listOf(
                        sonicColors.neonPrimary.copy(alpha = if (active) 0.34f else 0.1f),
                        Color.Transparent
                    )
                )
            )

            drawPath(
                path = strokePath,
                brush = Brush.horizontalGradient(
                    listOf(sonicColors.neonPrimary, sonicColors.neonSecondary, Color(0xFF38BDF8))
                ),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )

            points.take(4).forEach { pt ->
                drawCircle(
                    color = Color.White,
                    radius = 7f,
                    center = pt
                )
                drawCircle(
                    color = sonicColors.neonPrimary,
                    radius = 4f,
                    center = pt
                )
            }
        }
    }
}
