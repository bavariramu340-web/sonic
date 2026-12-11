package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AudioSystemState
import com.example.model.PlaybackUiState
import com.example.model.VoiceRecognitionStatus
import com.example.model.VoiceState
import com.example.ui.SonicRoutes
import com.example.ui.theme.LocalSonicColors
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Custom cyber-neon Sonic Home Robo Mascot wearing LED cyan headphones with animated smiling eyes
 * and glowing hover-ring pedestal.
 */
@Composable
fun SonicRoboMascot(
    isPlaying: Boolean,
    isListening: Boolean,
    size: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val pulse = rememberInfiniteTransition(label = "robo_pulse")
    val hoverOffset by pulse.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "robo_hover"
    )
    val glowAlpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = if (isListening || isPlaying) 0.95f else 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "robo_glow"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val floatY = hoverOffset * (h / 112f)

        // Glowing neon cyan hover pedestal rings
        drawOval(
            brush = Brush.radialGradient(
                listOf(
                    sonicColors.neonPrimary.copy(alpha = 0.45f * glowAlpha),
                    sonicColors.neonSecondary.copy(alpha = 0.15f),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.87f),
                radius = w * 0.48f
            ),
            topLeft = Offset(w * 0.08f, h * 0.72f),
            size = Size(w * 0.84f, h * 0.25f)
        )
        drawOval(
            color = sonicColors.neonPrimary.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.16f, h * 0.80f),
            size = Size(w * 0.68f, h * 0.12f),
            style = Stroke(width = w * 0.025f)
        )

        // Robot body torso
        val bodyTop = h * 0.56f + floatY
        val bodyW = w * 0.36f
        val bodyH = h * 0.25f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFF94A3B8))),
            topLeft = Offset(cx - bodyW / 2f, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        // Chest neon home badge
        drawRoundRect(
            color = Color(0xFF0B1120),
            topLeft = Offset(cx - bodyW * 0.26f, bodyTop + bodyH * 0.25f),
            size = Size(bodyW * 0.52f, bodyH * 0.48f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawCircle(
            color = sonicColors.neonPrimary.copy(alpha = glowAlpha),
            radius = w * 0.045f,
            center = Offset(cx, bodyTop + bodyH * 0.49f)
        )

        // Arms
        drawRoundRect(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(cx - bodyW * 0.82f, bodyTop + bodyH * 0.12f),
            size = Size(w * 0.09f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRoundRect(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(cx + bodyW * 0.57f, bodyTop + bodyH * 0.05f),
            size = Size(w * 0.09f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )

        // Headphone headband arc
        val headCy = h * 0.34f + floatY
        drawArc(
            brush = Brush.horizontalGradient(listOf(sonicColors.neonPrimary, sonicColors.neonSecondary, sonicColors.neonPrimary)),
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.34f, headCy - h * 0.27f),
            size = Size(w * 0.68f, h * 0.50f),
            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
        )

        // Head shell
        val headW = w * 0.54f
        val headH = h * 0.40f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1))),
            topLeft = Offset(cx - headW / 2f, headCy - headH / 2f),
            size = Size(headW, headH),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )

        // Headphone earcups (glowing cyan rings)
        val earR = w * 0.085f
        listOf(cx - headW * 0.52f, cx + headW * 0.52f).forEach { ex ->
            drawCircle(color = Color(0xFF0F172A), radius = earR, center = Offset(ex, headCy + h * 0.01f))
            drawCircle(
                color = sonicColors.neonPrimary.copy(alpha = glowAlpha),
                radius = earR * 0.72f,
                center = Offset(ex, headCy + h * 0.01f),
                style = Stroke(width = w * 0.028f)
            )
        }

        // Dark glossy face visor
        val visorW = headW * 0.78f
        val visorH = headH * 0.66f
        drawRoundRect(
            color = Color(0xFF060B18),
            topLeft = Offset(cx - visorW / 2f, headCy - visorH / 2f),
            size = Size(visorW, visorH),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )

        // Friendly smiling glowing neon cyan arc eyes (^^)
        val eyeColor = if (isListening) StatusSuccess else sonicColors.neonPrimary
        listOf(-visorW * 0.21f, visorW * 0.21f).forEach { dx ->
            val eyePath = Path().apply {
                val ex = cx + dx
                val ey = headCy - visorH * 0.02f
                moveTo(ex - w * 0.055f, ey + h * 0.018f)
                quadraticTo(ex, ey - h * 0.055f, ex + w * 0.055f, ey + h * 0.018f)
            }
            drawPath(
                path = eyePath,
                color = eyeColor,
                style = Stroke(width = w * 0.036f, cap = StrokeCap.Round)
            )
        }

        // Small happy neon smile
        val smilePath = Path().apply {
            val sy = headCy + visorH * 0.17f
            moveTo(cx - w * 0.045f, sy)
            quadraticTo(cx, sy + h * 0.045f, cx + w * 0.045f, sy)
        }
        drawPath(
            path = smilePath,
            color = eyeColor.copy(alpha = 0.9f),
            style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun AurasonicBrandTopBar(
    isOnline: Boolean,
    onOpenSearch: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        1.4.dp,
                        Brush.linearGradient(
                            listOf(sonicColors.neonPrimary, sonicColors.neonSecondary, sonicColors.neonGold)
                        ),
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Image(
                    painter = painterResource(R.drawable.aurasonic_logo),
                    contentDescription = "AURASONIC Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "AURASONIC",
                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.4.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isOnline) StatusSuccess.copy(alpha = 0.16f) else StatusError.copy(alpha = 0.16f),
                        border = BorderStroke(
                            1.dp,
                            if (isOnline) StatusSuccess.copy(alpha = 0.55f) else StatusError.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnline) StatusSuccess else StatusError)
                            )
                            Text(
                                text = if (isOnline) "Connected" else "Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
                Text(
                    text = "AI MUSIC ASSISTANT",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
                    color = sonicColors.neonGold,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("header_search_button")
            ) {
                Icon(Icons.Default.Search, contentDescription = "Search Music", tint = sonicColors.neonSecondary, modifier = Modifier.size(21.dp))
            }
            IconButton(
                onClick = onOpenInsights,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("header_insights_button")
            ) {
                Icon(Icons.Default.Insights, contentDescription = "Weekly Insights", tint = sonicColors.neonGold, modifier = Modifier.size(21.dp))
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("header_settings_button")
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White, modifier = Modifier.size(21.dp))
            }
        }
    }
}

@Composable
fun AurasonicGlowEmblem(
    isPlaying: Boolean,
    isListening: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 94.dp
) {
    val sonicColors = LocalSonicColors.current
    val pulse = rememberInfiniteTransition(label = "aura_emblem")
    val ringScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (isPlaying || isListening) 1.07f else 1.02f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "aura_scale"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(ringScale)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        sonicColors.neonPrimary.copy(alpha = 0.42f),
                        sonicColors.neonSecondary.copy(alpha = 0.25f),
                        Color.Transparent
                    )
                )
            )
            .border(
                width = 2.4.dp,
                brush = Brush.sweepGradient(
                    listOf(
                        sonicColors.neonPrimary,
                        sonicColors.neonSecondary,
                        sonicColors.neonGold,
                        sonicColors.neonPrimary
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.aurasonic_logo),
            contentDescription = "AURASONIC Emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

@Composable
fun LiveClockHeaderBadge(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timeParts = remember(nowMillis) {
        val date = Date(nowMillis)
        val timeFmt = SimpleDateFormat("hh:mm", Locale.US)
        val amPmFmt = SimpleDateFormat("a", Locale.US)
        val dayFmt = SimpleDateFormat("EEE, MMM d", Locale.US)
        Triple(timeFmt.format(date), amPmFmt.format(date).uppercase(Locale.US), dayFmt.format(date))
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = sonicColors.neonPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(listOf(sonicColors.neonPrimary, sonicColors.neonSecondary))
                    )
                ) {
                    Text(
                        text = "AURASONIC",
                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.6.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = sonicColors.neonPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "SMART THEATRE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = sonicColors.cardGlass.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, if (isOnline) StatusSuccess.copy(alpha = 0.55f) else StatusError.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isOnline) Icons.Default.Wifi else Icons.Default.WifiOff,
                        contentDescription = if (isOnline) "Connected" else "Offline",
                        tint = if (isOnline) sonicColors.neonPrimary else StatusError,
                        modifier = Modifier.size(16.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isOnline) StatusSuccess else StatusError)
                    )
                    Text(
                        text = if (isOnline) "Connected" else "Offline",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = timeParts.first,
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp, letterSpacing = (-0.5).sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = timeParts.second,
                    style = MaterialTheme.typography.labelLarge,
                    color = sonicColors.neonPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = sonicColors.neonPrimary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = timeParts.third,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SonicSmartToggleTile(
    title: String,
    statusText: String,
    icon: ImageVector,
    isActive: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val shape = RoundedCornerShape(18.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (isActive) accentColor.copy(alpha = 0.16f) else sonicColors.deepSurface.copy(alpha = 0.78f),
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) accentColor.copy(alpha = 0.85f) else sonicColors.cardBorder.copy(alpha = 0.65f)
        ),
        modifier = modifier
            .height(74.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isActive) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isActive) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SonicQuickActionTile(
    label: String,
    icon: ImageVector,
    tileColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(tileColor.copy(alpha = 0.92f), tileColor.copy(alpha = 0.58f))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PersistentNeonMiniPlayer(
    playback: PlaybackUiState,
    audioState: AudioSystemState,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onStopPlayback: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val song = playback.currentSong ?: return

    Surface(
        onClick = onOpenNowPlaying,
        shape = RoundedCornerShape(20.dp),
        color = sonicColors.cardGlass.copy(alpha = 0.96f),
        border = BorderStroke(
            1.2.dp,
            Brush.horizontalGradient(
                listOf(
                    sonicColors.neonPrimary.copy(alpha = 0.85f),
                    sonicColors.neonSecondary.copy(alpha = 0.85f),
                    sonicColors.neonGold.copy(alpha = 0.65f)
                )
            )
        ),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("persistent_mini_player")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SongArtworkBox(
                    song = song,
                    playlistArtKey = "theatre",
                    size = 42.dp,
                    cornerRadius = 10.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.labelSmall,
                            color = sonicColors.neonSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Output volume ${audioState.volumePercent}%",
                            tint = sonicColors.neonGold,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                IconButton(onClick = onPrevious, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(sonicColors.neonPrimary, sonicColors.neonSecondary)))
                        .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("mini_player_play_pause"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (playback.isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = onStopPlayback,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("mini_player_stop_button")
                ) {
                    Icon(
                        Icons.Default.StopCircle,
                        contentDescription = "Stop Playback",
                        tint = StatusError,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Bottom live neon progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(playback.progressFraction.coerceIn(0.04f, 1f))
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(sonicColors.neonPrimary, sonicColors.neonSecondary, sonicColors.neonGold)
                            )
                        )
                )
            }
        }
    }
}

data class NeonDockItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun NeonFloatingBottomDock(
    items: List<NeonDockItem>,
    currentRoute: String,
    isListening: Boolean,
    onNavigate: (String) -> Unit,
    onCenterRoboClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val pulse = rememberInfiniteTransition(label = "dock_orb")
    val orbScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.14f else 1.04f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "orb_scale"
    )

    val leftItems = items.take(2)
    val rightItems = items.drop(2).take(2)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = sonicColors.deepSurface.copy(alpha = 0.96f),
            border = BorderStroke(
                1.5.dp,
                Brush.horizontalGradient(
                    listOf(
                        sonicColors.neonPrimary.copy(alpha = 0.7f),
                        sonicColors.neonSecondary.copy(alpha = 0.85f),
                        sonicColors.neonPrimary.copy(alpha = 0.7f)
                    )
                )
            ),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                leftItems.forEach { item ->
                    DockNavButton(
                        item = item,
                        selected = currentRoute == item.route,
                        onClick = { onNavigate(item.route) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.width(68.dp))

                rightItems.forEach { item ->
                    DockNavButton(
                        item = item,
                        selected = currentRoute == item.route,
                        onClick = { onNavigate(item.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Center Elevated Robo AI Orb
        Box(
            modifier = Modifier
                .offset(y = (-12).dp)
                .size(62.dp)
                .scale(orbScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            sonicColors.neonPrimary,
                            sonicColors.neonSecondary,
                            Color(0xFF0B1120)
                        )
                    )
                )
                .border(2.dp, sonicColors.neonPrimary, CircleShape)
                .clickable(onClick = onCenterRoboClick)
                .testTag("nav_commands"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SmartToy,
                contentDescription = "Voice Assistant & Commands",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun DockNavButton(
    item: NeonDockItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val tint = if (selected) sonicColors.neonPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) sonicColors.neonPrimary.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(item.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Glowing left sidebar shown on tablets/wide screens, styled after the Neon Sonic Home Dashboard.
 */
@Composable
fun NeonTabletSidebar(
    currentRoute: String,
    playback: PlaybackUiState,
    voiceState: VoiceState,
    onNavigate: (String) -> Unit,
    onMicClick: () -> Unit,
    onRequestMicPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sonicColors = LocalSonicColors.current
    val isListening = voiceState.status == VoiceRecognitionStatus.LISTENING
    val navItems = listOf(
        NeonDockItem(SonicRoutes.HOME, "Home", Icons.Default.Home, "nav_home"),
        NeonDockItem(SonicRoutes.NOW_PLAYING, "Music", Icons.Default.MusicNote, "nav_now_playing"),
        NeonDockItem(SonicRoutes.PLAYLISTS, "Playlists", Icons.Default.GraphicEq, "nav_playlists"),
        NeonDockItem(SonicRoutes.COMMANDS, "Robo", Icons.Default.SmartToy, "nav_commands"),
        NeonDockItem(SonicRoutes.SETTINGS, "Settings", Icons.Default.Settings, "nav_settings")
    )

    Surface(
        shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        color = sonicColors.deepSurface.copy(alpha = 0.96f),
        border = BorderStroke(
            1.5.dp,
            Brush.verticalGradient(listOf(sonicColors.neonPrimary, sonicColors.neonSecondary))
        ),
        modifier = modifier
            .width(156.dp)
            .fillMaxHeight()
            .padding(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, Brush.linearGradient(listOf(sonicColors.neonPrimary, sonicColors.neonGold)), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.aurasonic_logo),
                        contentDescription = "AURASONIC",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Text(
                    text = "AURASONIC",
                    style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 1.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = sonicColors.neonPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                navItems.forEach { item ->
                    val selected = currentRoute == item.route
                    Surface(
                        onClick = { onNavigate(item.route) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) sonicColors.neonPrimary.copy(alpha = 0.22f) else Color.Transparent,
                        border = if (selected) BorderStroke(1.2.dp, sonicColors.neonPrimary) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag(item.testTag)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(item.icon, contentDescription = item.label, tint = if (selected) sonicColors.neonPrimary else Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                if (isListening) listOf(StatusSuccess, sonicColors.neonPrimary)
                                else listOf(sonicColors.neonPrimary, sonicColors.neonSecondary)
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        .clickable {
                            if (!voiceState.hasMicPermission && voiceState.isSpeechServiceAvailable) {
                                onRequestMicPermission()
                            } else {
                                onMicClick()
                            }
                        }
                        .testTag("sidebar_mic_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (!voiceState.hasMicPermission || !voiceState.isSpeechServiceAvailable) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Tap to Speak",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text("Tap to Speak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SoundWaveVisualizer(
                    isPlaying = playback.isPlaying,
                    isListening = isListening,
                    micRmsDb = voiceState.rmsDb,
                    height = 28.dp,
                    barCount = 14
                )
            }
        }
    }
}
