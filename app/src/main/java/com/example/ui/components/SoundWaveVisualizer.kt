package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalSonicColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SoundWaveVisualizer(
    isPlaying: Boolean,
    isListening: Boolean,
    micRmsDb: Float,
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
    barCount: Int = 36
) {
    val sonicColors = LocalSonicColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "wave_transition")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val secondaryPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_secondary_phase"
    )

    val smoothEnergy by animateFloatAsState(
        targetValue = when {
            isListening -> (0.52f + (micRmsDb / 11f).coerceIn(0f, 0.48f))
            isPlaying -> 0.92f
            else -> 0.16f
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 220f),
        label = "wave_energy"
    )

    val primaryColor = sonicColors.neonPrimary
    val secondaryColor = sonicColors.neonSecondary
    val highlightColor = sonicColors.glowHighlight

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val totalWidth = size.width
        val totalHeight = size.height
        val centerY = totalHeight / 2f
        val slotWidth = totalWidth / barCount
        val barWidth = (slotWidth * 0.54f).coerceAtLeast(3f)
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

        val brush = Brush.horizontalGradient(
            colors = listOf(primaryColor, highlightColor, secondaryColor, primaryColor)
        )

        // Subtle center horizon line
        drawLine(
            brush = brush,
            start = Offset(0f, centerY),
            end = Offset(totalWidth, centerY),
            strokeWidth = 1.5f,
            alpha = if (isPlaying || isListening) 0.35f else 0.18f
        )

        // Smooth flowing sine ribbon behind bars when playing or listening
        if (isPlaying || isListening) {
            val ribbon = Path()
            val steps = 48
            for (s in 0..steps) {
                val x = (s.toFloat() / steps) * totalWidth
                val norm = s.toFloat() / steps
                val amp = totalHeight * 0.28f * smoothEnergy * sin(norm * PI).toFloat()
                val y = centerY + sin(phase * 1.3f + norm * 10f) * amp
                if (s == 0) ribbon.moveTo(x, y) else ribbon.lineTo(x, y)
            }
            drawPath(
                path = ribbon,
                brush = brush,
                style = Stroke(width = 2.5f, cap = StrokeCap.Round),
                alpha = 0.55f
            )
        }

        for (i in 0 until barCount) {
            val normX = i.toFloat() / (barCount - 1).coerceAtLeast(1)
            val envelope = sin(normX * PI).toFloat().coerceAtLeast(0.24f)
            val wave1 = sin(phase + i * 0.52f)
            val wave2 = cos(secondaryPhase - i * 0.37f)
            val combined = abs(wave1 * 0.6f + wave2 * 0.4f)
            val barHeight = (totalHeight * 0.12f + totalHeight * 0.82f * combined * envelope * smoothEnergy)
                .coerceIn(4f, totalHeight * 0.94f)

            val left = i * slotWidth + (slotWidth - barWidth) / 2f
            val top = centerY - barHeight / 2f

            // Outer glow cap when active
            if (isPlaying || isListening) {
                drawRoundRect(
                    color = primaryColor.copy(alpha = 0.18f),
                    topLeft = Offset(left - 1.5f, top - 2f),
                    size = Size(barWidth + 3f, barHeight + 4f),
                    cornerRadius = radius
                )
            }

            drawRoundRect(
                brush = brush,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = radius,
                alpha = if (isPlaying || isListening) 0.96f else 0.42f
            )

            if (isPlaying || isListening) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.30f),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, (barHeight * 0.22f).coerceAtLeast(2f)),
                    cornerRadius = radius
                )
            }
        }
    }
}

/**
 * Animated neon Home Theatre speaker cone & pulse halo reacting to playback, volume, and voice state.
 */
@Composable
fun AnimatedSpeakerStage(
    isPlaying: Boolean,
    isListening: Boolean,
    isMuted: Boolean,
    volumePercent: Int,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp
) {
    val sonicColors = LocalSonicColors.current
    val transition = rememberInfiniteTransition(label = "speaker_pulse")
    val beatPulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 520 else 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speaker_beat"
    )
    val outerWave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "speaker_ring"
    )

    val active = (isPlaying && !isMuted && volumePercent > 0) || isListening
    val driverScale by animateFloatAsState(
        targetValue = if (active) beatPulse else 0.94f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 240f),
        label = "speaker_driver_scale"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Expanding neon acoustic shockwave ring when active
            if (active) {
                drawCircle(
                    color = sonicColors.neonPrimary.copy(alpha = (1f - outerWave) * 0.45f),
                    radius = radius * (0.64f + outerWave * 0.34f),
                    center = center,
                    style = Stroke(width = 2.5f)
                )
            }

            // Speaker surround chassis
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        sonicColors.neonSecondary.copy(alpha = if (active) 0.35f else 0.14f),
                        sonicColors.deepSurface,
                        Color.Black
                    ),
                    center = center,
                    radius = radius * 0.92f
                ),
                radius = radius * 0.88f,
                center = center
            )

            // Neon LED ring
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        sonicColors.neonPrimary,
                        sonicColors.neonSecondary,
                        sonicColors.glowHighlight,
                        sonicColors.neonPrimary
                    )
                ),
                radius = radius * 0.82f,
                center = center,
                style = Stroke(width = if (active) 3.5f else 1.8f),
                alpha = if (active) 0.95f else 0.4f
            )

            // Woofer cone diaphragm pulsing with beat
            drawCircle(
                color = sonicColors.neonPrimary.copy(alpha = if (active) 0.22f else 0.08f),
                radius = radius * 0.56f * driverScale,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = if (active) 0.35f else 0.12f),
                radius = radius * 0.56f * driverScale,
                center = center,
                style = Stroke(width = 1.5f)
            )
        }

        Icon(
            imageVector = when {
                isMuted || volumePercent == 0 -> Icons.AutoMirrored.Filled.VolumeOff
                isListening -> Icons.Default.GraphicEq
                else -> Icons.Default.Speaker
            },
            contentDescription = if (isMuted) "Speaker muted" else "Active home theatre speaker",
            tint = if (isMuted || volumePercent == 0) Color(0xFFFBBF24) else Color.White,
            modifier = Modifier.size(size * 0.36f)
        )
    }
}
