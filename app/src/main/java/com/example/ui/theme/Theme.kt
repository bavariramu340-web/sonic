package com.example.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.model.AppThemeStyle
import com.example.model.DjPreset
import kotlinx.coroutines.delay

@Immutable
data class SonicLightingColors(
    val neonPrimary: Color,
    val neonSecondary: Color,
    val glowHighlight: Color,
    val neonGold: Color,
    val cardGlass: Color,
    val cardBorder: Color,
    val voidBackground: Color,
    val deepSurface: Color,
    val isBeatSyncActive: Boolean = false,
    val beatSceneIndex: Int = 0,
    val beatTempoBpm: Int = 120,
    val beatIntensity: Float = 0.7f
)

@Immutable
data class BeatTheatreScene(
    val name: String,
    val primary: Color,
    val secondary: Color,
    val glow: Color,
    val gold: Color,
    val deepTint: Color
)

val BeatTheatreScenes = listOf(
    BeatTheatreScene(
        name = "Aurora Pulse",
        primary = NeonPurple,
        secondary = NeonCyan,
        glow = ElectricBlue,
        gold = NeonGold,
        deepTint = Color(0xFF0E0822)
    ),
    BeatTheatreScene(
        name = "Laser Magenta",
        primary = NeonMagenta,
        secondary = NeonCyan,
        glow = NeonPurple,
        gold = NeonGold,
        deepTint = Color(0xFF1A071D)
    ),
    BeatTheatreScene(
        name = "Emerald Drop",
        primary = SpotifyBrightGreen,
        secondary = BeatLaserTeal,
        glow = SpotifyGreen,
        gold = NeonGold,
        deepTint = Color(0xFF051A12)
    ),
    BeatTheatreScene(
        name = "Golden Stage",
        primary = NeonGold,
        secondary = BeatLaserOrange,
        glow = NeonPurple,
        gold = AmberGold,
        deepTint = Color(0xFF181105)
    ),
    BeatTheatreScene(
        name = "Crimson Strobe",
        primary = BeatLaserRose,
        secondary = NeonMagenta,
        glow = BeatLaserIndigo,
        gold = NeonGold,
        deepTint = Color(0xFF1C0612)
    ),
    BeatTheatreScene(
        name = "Cobalt Wave",
        primary = Color(0xFF38BDF8),
        secondary = BeatLaserIndigo,
        glow = ElectricBlue,
        gold = NeonGold,
        deepTint = Color(0xFF061026)
    )
)

fun computeSongBeatTempoBpm(
    songTitle: String?,
    djPreset: DjPreset,
    bassLevel: Int,
    bgmLevel: Int
): Int {
    val lower = songTitle.orEmpty().lowercase()
    val titleBias = when {
        listOf("naatu", "club", "edm", "remix", "party", "dj", "mass", "believer", "blinding", "butta").any { it in lower } -> 14
        listOf("lofi", "chill", "night", "relax", "sleep", "bath", "melody", "inthandham", "apna").any { it in lower } -> -22
        else -> 0
    }
    val presetBase = when (djPreset) {
        DjPreset.CLUB_DJ -> 128
        DjPreset.FULL_BASS -> 124
        DjPreset.HOME_THEATRE_BASS -> 118
        DjPreset.BGM_INSTRUMENTAL -> 116
        DjPreset.BATH_SPA -> 92
        DjPreset.BALANCED, DjPreset.VOCAL_CLARITY, DjPreset.AI_SMART -> 110
    }
    val energyOffset = ((bassLevel - 50) * 0.14f + (bgmLevel - 50) * 0.1f).toInt()
    return (presetBase + titleBias + energyOffset).coerceIn(82, 146)
}

fun computeBeatIntervalMs(bpm: Int): Long {
    return (60_000L / bpm.coerceIn(72, 160)).coerceIn(360L, 860L)
}

fun themeSwatchColors(style: AppThemeStyle): List<Color> {
    return when (style) {
        AppThemeStyle.NEON_OBSIDIAN -> listOf(NeonPurple, NeonCyan, NeonGold)
        AppThemeStyle.SPOTIFY_DARK -> listOf(SpotifyGreen, SpotifyBrightGreen, SpotifyBlack)
        AppThemeStyle.BEAT_THEATRE -> listOf(NeonMagenta, NeonCyan, NeonGold)
        AppThemeStyle.MIDNIGHT_VIOLET -> listOf(Color(0xFFC084FC), NeonGold, Color(0xFF150E30))
        AppThemeStyle.CYBER_CYAN -> listOf(NeonCyan, ElectricBlue, Color(0xFF0C1830))
    }
}

val LocalSonicColors = compositionLocalOf {
    SonicLightingColors(
        neonPrimary = NeonPurple,
        neonSecondary = NeonCyan,
        glowHighlight = ElectricBlue,
        neonGold = NeonGold,
        cardGlass = CharcoalSurface,
        cardBorder = CharcoalBorder,
        voidBackground = ObsidianVoid,
        deepSurface = CharcoalDeep
    )
}

@Composable
fun SonicHomeTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.NEON_OBSIDIAN,
    isPlaying: Boolean = false,
    beatTempoBpm: Int = 120,
    beatIntensity: Float = 0.7f,
    content: @Composable () -> Unit
) {
    var beatSceneIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(themeStyle, isPlaying, beatTempoBpm) {
        if (themeStyle == AppThemeStyle.BEAT_THEATRE && isPlaying) {
            val stepMs = computeBeatIntervalMs(beatTempoBpm) * 2L
            while (true) {
                delay(stepMs)
                beatSceneIndex = (beatSceneIndex + 1) % BeatTheatreScenes.size
            }
        }
    }

    val lighting = when (themeStyle) {
        AppThemeStyle.NEON_OBSIDIAN -> SonicLightingColors(
            neonPrimary = NeonPurple,
            neonSecondary = NeonCyan,
            glowHighlight = ElectricBlue,
            neonGold = NeonGold,
            cardGlass = CharcoalSurface,
            cardBorder = CharcoalBorder,
            voidBackground = ObsidianVoid,
            deepSurface = CharcoalDeep
        )
        AppThemeStyle.SPOTIFY_DARK -> SonicLightingColors(
            neonPrimary = SpotifyGreen,
            neonSecondary = SpotifyBrightGreen,
            glowHighlight = SpotifyDeepGreen,
            neonGold = Color(0xFF4ADE80),
            cardGlass = SpotifyCardGlass,
            cardBorder = SpotifyBorder,
            voidBackground = SpotifyBlack,
            deepSurface = SpotifySurface
        )
        AppThemeStyle.BEAT_THEATRE -> {
            val scene = BeatTheatreScenes[beatSceneIndex % BeatTheatreScenes.size]
            if (isPlaying) {
                SonicLightingColors(
                    neonPrimary = scene.primary,
                    neonSecondary = scene.secondary,
                    glowHighlight = scene.glow,
                    neonGold = scene.gold,
                    cardGlass = Color(0xFF130F24),
                    cardBorder = scene.primary.copy(alpha = 0.58f),
                    voidBackground = ObsidianVoid,
                    deepSurface = scene.deepTint,
                    isBeatSyncActive = true,
                    beatSceneIndex = beatSceneIndex,
                    beatTempoBpm = beatTempoBpm,
                    beatIntensity = beatIntensity.coerceIn(0.2f, 1f)
                )
            } else {
                SonicLightingColors(
                    neonPrimary = NeonPurple,
                    neonSecondary = NeonCyan,
                    glowHighlight = ElectricBlue,
                    neonGold = NeonGold,
                    cardGlass = CharcoalSurface,
                    cardBorder = CharcoalBorder,
                    voidBackground = ObsidianVoid,
                    deepSurface = CharcoalDeep,
                    isBeatSyncActive = true,
                    beatSceneIndex = 0,
                    beatTempoBpm = beatTempoBpm,
                    beatIntensity = 0.25f
                )
            }
        }
        AppThemeStyle.MIDNIGHT_VIOLET -> SonicLightingColors(
            neonPrimary = Color(0xFFC084FC),
            neonSecondary = NeonGold,
            glowHighlight = ElectricBlue,
            neonGold = AmberGold,
            cardGlass = Color(0xFF150E30),
            cardBorder = Color(0xFF422C78),
            voidBackground = Color(0xFF060412),
            deepSurface = Color(0xFF0E0922)
        )
        AppThemeStyle.CYBER_CYAN -> SonicLightingColors(
            neonPrimary = NeonCyan,
            neonSecondary = NeonPurple,
            glowHighlight = ElectricBlue,
            neonGold = NeonGold,
            cardGlass = Color(0xFF0C1830),
            cardBorder = Color(0xFF1D3E6E),
            voidBackground = Color(0xFF030814),
            deepSurface = Color(0xFF071226)
        )
    }

    val colorScheme = darkColorScheme(
        primary = lighting.neonPrimary,
        onPrimary = if (themeStyle == AppThemeStyle.SPOTIFY_DARK) Color.Black else Color.White,
        primaryContainer = lighting.neonPrimary.copy(alpha = 0.18f),
        onPrimaryContainer = lighting.neonPrimary,
        secondary = lighting.neonSecondary,
        onSecondary = ObsidianVoid,
        secondaryContainer = lighting.neonSecondary.copy(alpha = 0.18f),
        onSecondaryContainer = Color(0xFFE0F2FE),
        tertiary = lighting.neonGold,
        onTertiary = ObsidianVoid,
        background = lighting.voidBackground,
        onBackground = SoftIce,
        surface = lighting.deepSurface,
        onSurface = SoftIce,
        surfaceVariant = lighting.cardGlass,
        onSurfaceVariant = MutedSlate,
        outline = lighting.cardBorder,
        error = StatusError,
        onError = Color.White
    )

    CompositionLocalProvider(LocalSonicColors provides lighting) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SonicTypography,
            content = content
        )
    }
}

/**
 * Draw-phase beat-reactive theatre ambient glow layer. Uses only drawBehind so it animates
 * smoothly at 60fps in sync with the active song beat without causing Compose recompositions.
 */
@Composable
fun TheatreBeatAmbientBackdrop(
    enabled: Boolean,
    isPlaying: Boolean,
    tempoBpm: Int,
    intensity: Float,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val sonicColors = LocalSonicColors.current
    val beatMs = computeBeatIntervalMs(tempoBpm).toInt().coerceAtLeast(360)
    val transition = rememberInfiniteTransition(label = "theatre_ambient_beat")
    val pulse by transition.animateFloat(
        initialValue = 0.18f,
        targetValue = if (isPlaying) (0.45f + 0.5f * intensity).coerceAtMost(0.95f) else 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = beatMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "theatre_beat_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val topAlpha = if (isPlaying) 0.24f * pulse else 0.08f
                val bottomAlpha = if (isPlaying) 0.20f * pulse else 0.06f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            sonicColors.neonPrimary.copy(alpha = topAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.2f, size.height * 0.14f),
                        radius = size.maxDimension * 0.55f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            sonicColors.neonSecondary.copy(alpha = bottomAlpha),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.82f),
                        radius = size.maxDimension * 0.58f
                    )
                )
            }
    )
}

