package com.example.platform

import android.media.audiofx.AudioEffect
import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.model.DjMixerState
import com.example.model.DjPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Manages real Android AudioFX DSP (Equalizer, BassBoost, LoudnessEnhancer, and API 28+ DynamicsProcessing)
 * on the device output mix when supported by the host AudioFlinger HAL, with graceful software-profile
 * fallback on emulators or OEMs that restrict global session-0 output mix effects.
 */
class DjAudioMixerEngine {

    companion object {
        private val UUID_LOUDNESS_ENHANCER: UUID =
            UUID.fromString("fe3199be-aed0-413f-87bb-11260eb63cf1")
        private val UUID_DYNAMICS_PROCESSING: UUID =
            UUID.fromString("7261676f-6d75-7369-6364-28e2fd3ac39e")

        /**
         * Maps 0..100 slider value around center (50 = 0 dB) so <50 attenuates toward minLevelMb
         * and >50 boosts strongly toward maxLevelMb with extra perceptual curve at high bass/gain.
         */
        fun computeCenteredBandMb(percent: Int, minLevelMb: Int, maxLevelMb: Int): Int {
            val clamped = percent.coerceIn(0, 100)
            if (clamped == 50) return 0
            return if (clamped > 50) {
                val factor = (clamped - 50) / 50f
                (maxLevelMb * factor).roundToInt().coerceIn(0, maxLevelMb)
            } else {
                val factor = (50 - clamped) / 50f
                (minLevelMb * factor).roundToInt().coerceIn(minLevelMb, 0)
            }
        }

        /**
         * Maps 0..100 slider to -14dB..+14dB Gain Float for DynamicsProcessing bands.
         */
        fun computeCenteredDb(percent: Int): Float {
            val clamped = percent.coerceIn(0, 100)
            return ((clamped - 50) / 50f) * 14f
        }

        private fun isEmulatorEnvironment(): Boolean {
            val fingerprint = Build.FINGERPRINT.orEmpty().lowercase()
            val model = Build.MODEL.orEmpty().lowercase()
            val brand = Build.BRAND.orEmpty().lowercase()
            val device = Build.DEVICE.orEmpty().lowercase()
            val product = Build.PRODUCT.orEmpty().lowercase()
            val hardware = Build.HARDWARE.orEmpty().lowercase()
            val manufacturer = Build.MANUFACTURER.orEmpty().lowercase()

            return fingerprint.startsWith("generic") ||
                fingerprint.startsWith("unknown") ||
                fingerprint.contains("emulator") ||
                model.contains("google_sdk") ||
                model.contains("emulator") ||
                model.contains("android sdk built for") ||
                manufacturer.contains("genymotion") ||
                hardware.contains("goldfish") ||
                hardware.contains("ranchu") ||
                hardware.contains("cutf") ||
                product.contains("sdk_gphone") ||
                product.contains("emulator") ||
                product.contains("simulator") ||
                product.contains("vbox86p") ||
                (brand.startsWith("generic") && device.startsWith("generic"))
        }
    }

    private val _state = MutableStateFlow(DjMixerState())
    val state: StateFlow<DjMixerState> = _state.asStateFlow()

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var dynamicsProcessing: Any? = null
    private var initialized = false
    private var anyDspAttached = false
    private var session0ProbeBlocked = false

    fun initializeIfNeeded(forceRetryIfDetached: Boolean = false) {
        if (initialized && !(forceRetryIfDetached && !anyDspAttached && !session0ProbeBlocked)) return
        initialized = true
        if (forceRetryIfDetached && !anyDspAttached) {
            releaseEffectsOnly()
        }

        // Virtual emulator AudioFlinger HALs reject global session-0 AudioEffects with status -1.
        // Skip native session-0 attachment there so AudioEffect never logs native init errors.
        if (isEmulatorEnvironment()) {
            anyDspAttached = false
            session0ProbeBlocked = true
            updateStatusMessage(emptyList())
            return
        }

        val supportedEffectTypes = runCatching {
            AudioEffect.queryEffects()?.mapNotNull { it.type }?.toSet().orEmpty()
        }.getOrDefault(emptySet())

        if (supportedEffectTypes.isEmpty()) {
            anyDspAttached = false
            session0ProbeBlocked = true
            updateStatusMessage(emptyList())
            return
        }

        val statusParts = mutableListOf<String>()
        var attached = false

        if (AudioEffect.EFFECT_TYPE_EQUALIZER in supportedEffectTypes) {
            runCatching {
                Equalizer(0, 0).apply {
                    enabled = _state.value.eqEnabled
                }
            }.onSuccess { eq ->
                equalizer = eq
                attached = true
                statusParts += "${eq.numberOfBands}-band EQ"
            }
        }

        if (AudioEffect.EFFECT_TYPE_BASS_BOOST in supportedEffectTypes) {
            runCatching {
                BassBoost(0, 0).apply {
                    enabled = _state.value.eqEnabled
                }
            }.onSuccess { bb ->
                bassBoost = bb
                attached = true
                statusParts += "BassBoost"
            }
        }

        if (UUID_LOUDNESS_ENHANCER in supportedEffectTypes) {
            runCatching {
                LoudnessEnhancer(0).apply {
                    enabled = _state.value.eqEnabled
                }
            }.onSuccess { le ->
                loudnessEnhancer = le
                attached = true
                statusParts += "Gain"
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            UUID_DYNAMICS_PROCESSING in supportedEffectTypes
        ) {
            runCatching {
                createDynamicsProcessing().apply {
                    enabled = _state.value.eqEnabled
                }
            }.onSuccess { dp ->
                dynamicsProcessing = dp
                attached = true
                statusParts += "Limiter"
            }
        }

        anyDspAttached = attached
        if (!attached) {
            session0ProbeBlocked = true
        }
        updateStatusMessage(statusParts)
        applyCurrentDspValues()
    }

    fun retryAttachOnPlaybackStart() {
        initializeIfNeeded(forceRetryIfDetached = true)
        applyCurrentDspValues()
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun createDynamicsProcessing(): DynamicsProcessing {
        val config = DynamicsProcessing.Config.Builder(
            DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
            2, // stereo
            true, 6, // preEq with 6 bands
            false, 0, // mbc disabled
            true, 6, // postEq with 6 bands
            true // limiter enabled for distortion-free Full Bass punch
        ).build()
        return DynamicsProcessing(0, 0, config)
    }

    private fun updateStatusMessage(hardwareModules: List<String>? = null) {
        val s = _state.value
        val bassDb = computeCenteredDb(s.bassLevel).roundToInt()
        val voiceDb = computeCenteredDb(s.voiceLevel).roundToInt()
        val bgmDb = computeCenteredDb(s.bgmLevel).roundToInt()
        fun fmt(db: Int) = if (db >= 0) "+${db}dB" else "${db}dB"

        val curveSummary = "Bass ${fmt(bassDb)} • Voice ${fmt(voiceDb)} • BGM ${fmt(bgmDb)}"
        val detail = when {
            !s.eqEnabled -> "DJ Equalizer bypassed (flat device output)"
            anyDspAttached -> {
                val modules = hardwareModules?.takeIf { it.isNotEmpty() }?.joinToString(" + ") ?: "Hardware DSP"
                "${s.selectedPreset.label} Live ($modules): $curveSummary"
            }
            else -> "${s.selectedPreset.label} EQ ($curveSummary) • Software mix profile active"
        }
        _state.update {
            it.copy(
                hardwareDspAttached = anyDspAttached,
                dspStatusMessage = detail
            )
        }
    }

    fun applyPersistedState(
        eqEnabled: Boolean,
        preset: DjPreset,
        bass: Int,
        voice: Int,
        bgm: Int,
        gain: Int
    ) {
        _state.update {
            it.copy(
                eqEnabled = eqEnabled,
                selectedPreset = preset,
                bassLevel = bass.coerceIn(0, 100),
                voiceLevel = voice.coerceIn(0, 100),
                bgmLevel = bgm.coerceIn(0, 100),
                loudnessGain = gain.coerceIn(0, 100)
            )
        }
        initializeIfNeeded()
        applyCurrentDspValues()
        updateStatusMessage()
    }

    fun setEqEnabled(enabled: Boolean) {
        initializeIfNeeded()
        _state.update { it.copy(eqEnabled = enabled) }
        applyCurrentDspValues()
        updateStatusMessage()
    }

    fun selectPreset(preset: DjPreset) {
        initializeIfNeeded()
        _state.update {
            it.copy(
                eqEnabled = true,
                selectedPreset = preset,
                bassLevel = preset.bass,
                voiceLevel = preset.voice,
                bgmLevel = preset.bgm,
                loudnessGain = preset.gain
            )
        }
        applyCurrentDspValues()
        updateStatusMessage()
    }

    fun updateLevels(
        bass: Int = _state.value.bassLevel,
        voice: Int = _state.value.voiceLevel,
        bgm: Int = _state.value.bgmLevel,
        gain: Int = _state.value.loudnessGain,
        preset: DjPreset = _state.value.selectedPreset
    ) {
        initializeIfNeeded()
        _state.update {
            it.copy(
                eqEnabled = true,
                bassLevel = bass.coerceIn(0, 100),
                voiceLevel = voice.coerceIn(0, 100),
                bgmLevel = bgm.coerceIn(0, 100),
                loudnessGain = gain.coerceIn(0, 100),
                selectedPreset = preset
            )
        }
        applyCurrentDspValues()
        updateStatusMessage()
    }

    private fun applyCurrentDspValues() {
        val s = _state.value
        val active = s.eqEnabled

        runCatching {
            bassBoost?.let { bb ->
                bb.enabled = active
                if (bb.strengthSupported && active) {
                    // Non-linear sub-bass curve so >= 80 hits maximum subwoofer punch cleanly
                    val bassFactor = ((s.bassLevel - 20).coerceAtLeast(0) / 80f).coerceIn(0f, 1f)
                    val strength = (bassFactor * bassFactor * 1000f).roundToInt().coerceIn(0, 1000).toShort()
                    bb.setStrength(strength)
                }
            }
        }

        runCatching {
            loudnessEnhancer?.let { le ->
                le.enabled = active
                if (active) {
                    val gainMb = ((s.loudnessGain / 100f) * 1650f).roundToInt().coerceIn(0, 1650)
                    le.setTargetGain(gainMb)
                }
            }
        }

        runCatching {
            equalizer?.let { eq ->
                eq.enabled = active
                if (!active) return@let
                val bands = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minLevel = range[0].toInt()
                val maxLevel = range[1].toInt()

                for (bandIdx in 0 until bands) {
                    val centerHz = eq.getCenterFreq(bandIdx.toShort()) / 1000
                    val targetPercent = when {
                        centerHz < 260 -> s.bassLevel
                        centerHz < 850 -> {
                            // Keep low-mids tighter when Full Bass dominates so vocals/kick stay punchy
                            if (s.bassLevel >= 85 && s.voiceLevel < 50) {
                                ((s.bassLevel * 0.25f) + (s.voiceLevel * 0.45f) + (s.bgmLevel * 0.30f)).roundToInt()
                            } else {
                                ((s.bassLevel * 0.35f) + (s.bgmLevel * 0.65f)).roundToInt()
                            }
                        }
                        centerHz < 3800 -> s.voiceLevel
                        else -> s.bgmLevel
                    }
                    val levelMb = computeCenteredBandMb(targetPercent, minLevel, maxLevel)
                        .coerceIn(minLevel, maxLevel)
                        .toShort()
                    eq.setBandLevel(bandIdx.toShort(), levelMb)
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                applyDynamicsProcessing(s, active)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun applyDynamicsProcessing(s: DjMixerState, active: Boolean) {
        val dp = dynamicsProcessing as? DynamicsProcessing ?: return
        dp.enabled = active
        if (!active) return

        val bandCutoffs = floatArrayOf(90f, 240f, 750f, 2200f, 6000f, 14000f)
        val bandGainsDb = floatArrayOf(
            computeCenteredDb(s.bassLevel) * 1.05f, // 60-90Hz Sub-bass punch
            computeCenteredDb(s.bassLevel) * 0.78f, // 240Hz Upper bass warmth
            computeCenteredDb(((s.voiceLevel + s.bgmLevel) / 2)) * 0.45f, // 750Hz Low-mid clarity
            computeCenteredDb(s.voiceLevel) * 0.90f, // 2.2kHz Vocal presence
            computeCenteredDb(s.bgmLevel) * 0.75f, // 6kHz Instrument attack
            computeCenteredDb(s.bgmLevel) * 0.95f // 14kHz Air & shimmer
        )

        val preEq = DynamicsProcessing.Eq(true, true, 6)
        for (i in 0 until 6) {
            preEq.getBand(i).apply {
                isEnabled = true
                cutoffFrequency = bandCutoffs[i]
                gain = bandGainsDb[i].coerceIn(-15f, 15f)
            }
        }
        dp.setPreEqAllChannelsTo(preEq)

        val limiter = DynamicsProcessing.Limiter(
            true,
            true,
            0,
            1.5f,
            40f,
            5.0f,
            -0.8f,
            ((s.loudnessGain / 100f) * 8f).coerceIn(0f, 8f)
        )
        dp.setLimiterAllChannelsTo(limiter)
    }

    private fun releaseEffectsOnly() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { loudnessEnhancer?.release() }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { (dynamicsProcessing as? DynamicsProcessing)?.release() }
        }
        equalizer = null
        bassBoost = null
        loudnessEnhancer = null
        dynamicsProcessing = null
    }

    fun release() {
        releaseEffectsOnly()
        initialized = false
        anyDspAttached = false
    }
}
