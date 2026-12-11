package com.example.ai

import com.example.model.DjPreset

data class AiMoodMixSuggestion(
    val id: String,
    val title: String,
    val moodDescription: String,
    val searchQuery: String,
    val speakerPresetTip: String
)

data class AiAssistantInsight(
    val headline: String,
    val body: String,
    val suggestedSearchQuery: String?,
    val isSampleOutput: Boolean = true
)

data class AiDjEqRecommendation(
    val preset: DjPreset,
    val bass: Int,
    val voice: Int,
    val bgm: Int,
    val gain: Int,
    val reasoning: String,
    val isSampleOutput: Boolean = true
)

/**
 * Abstraction for AI features in Sonic Home.
 * Currently backed by [SampleAiRepository] because Firebase AI Logic was not enabled.
 */
interface AiRepository {
    val statusNotice: String

    suspend fun getMoodRecommendations(
        moodInput: String,
        currentSongTitle: String?,
        activePlaylistName: String
    ): Result<List<AiMoodMixSuggestion>>

    suspend fun interpretMusicRequest(
        spokenOrTypedInput: String,
        currentSongTitle: String?
    ): Result<AiAssistantInsight>

    suspend fun buildSmartMixIdea(prompt: String): Result<AiAssistantInsight>

    suspend fun recommendDjEqForTrack(
        songTitle: String?,
        artist: String?,
        moodHint: String? = null
    ): Result<AiDjEqRecommendation>
}

class SampleAiRepository : AiRepository {

    override val statusNotice: String =
        "Sample AI Mode: Live Gemini responses require enabling Firebase. Recommendations below are sample templates paired with live YouTube search."

    override suspend fun getMoodRecommendations(
        moodInput: String,
        currentSongTitle: String?,
        activePlaylistName: String
    ): Result<List<AiMoodMixSuggestion>> {
        val cleaned = moodInput.trim().lowercase()
        val suggestions = when {
            cleaned.contains("bath") || cleaned.contains("relax") || cleaned.contains("calm") -> listOf(
                AiMoodMixSuggestion(
                    id = "ai_bath_1",
                    title = "Sample AI • Warm Acoustic Spa",
                    moodDescription = "Soft acoustic melodies tuned for hands-free Bath Mode relaxation.",
                    searchQuery = "relaxing acoustic instrumental music",
                    speakerPresetTip = "Speaker EQ: Warm Mid-Bass • 55% Volume"
                ),
                AiMoodMixSuggestion(
                    id = "ai_bath_2",
                    title = "Sample AI • Rain & Lo-Fi Drift",
                    moodDescription = "Continuous lo-fi beats for uninterrupted line-by-line listening.",
                    searchQuery = "lofi rain chill beats",
                    speakerPresetTip = "Speaker EQ: Ambient Wide • Auto-Play"
                )
            )
            cleaned.contains("telugu") -> listOf(
                AiMoodMixSuggestion(
                    id = "ai_telugu_1",
                    title = "Sample AI • Telugu Melody Queue",
                    moodDescription = "Popular Telugu melodies queued line by line on YouTube.",
                    searchQuery = "best telugu melody songs",
                    speakerPresetTip = "Speaker EQ: Vocal Clarity"
                ),
                AiMoodMixSuggestion(
                    id = "ai_telugu_2",
                    title = "Sample AI • Telugu Theatre Hits",
                    moodDescription = "High-energy Telugu tracks built for living room speakers.",
                    searchQuery = "latest telugu hit songs",
                    speakerPresetTip = "Speaker EQ: Home Theatre Bass"
                )
            )
            cleaned.contains("hindi") -> listOf(
                AiMoodMixSuggestion(
                    id = "ai_hindi_1",
                    title = "Sample AI • Hindi Soulful Mix",
                    moodDescription = "Smooth Bollywood & indie Hindi songs for continuous playback.",
                    searchQuery = "arijit singh romantic hindi songs",
                    speakerPresetTip = "Speaker EQ: Studio Vocal"
                ),
                AiMoodMixSuggestion(
                    id = "ai_hindi_2",
                    title = "Sample AI • Hindi Lo-Fi Lounge",
                    moodDescription = "Slowed & chill Hindi mixes for evening relaxation.",
                    searchQuery = "hindi lofi chill songs",
                    speakerPresetTip = "Speaker EQ: Deep Chill"
                )
            )
            cleaned.contains("party") || cleaned.contains("theatre") || cleaned.contains("bass") -> listOf(
                AiMoodMixSuggestion(
                    id = "ai_theatre_1",
                    title = "Sample AI • Home Theatre Bass",
                    moodDescription = "Deep synth & electronic tracks optimized for subwoofer speakers.",
                    searchQuery = "synthwave bass home theatre music",
                    speakerPresetTip = "Speaker EQ: Subwoofer Boost • 75% Volume"
                ),
                AiMoodMixSuggestion(
                    id = "ai_theatre_2",
                    title = "Sample AI • English Top Hits",
                    moodDescription = "Energetic English chart tracks ready to queue continuously.",
                    searchQuery = "english pop hits playlist",
                    speakerPresetTip = "Speaker EQ: Dynamic Surround"
                )
            )
            else -> listOf(
                AiMoodMixSuggestion(
                    id = "ai_mix_1",
                    title = "Sample AI • Custom Search Queue",
                    moodDescription = if (moodInput.isNotBlank()) {
                        "Live YouTube search mix tailored for \"$moodInput\"."
                    } else {
                        "Balanced mix inspired by $activePlaylistName${currentSongTitle?.let { " & $it" }.orEmpty()}."
                    },
                    searchQuery = moodInput.ifBlank { "english acoustic chill songs" },
                    speakerPresetTip = "Speaker EQ: Balanced Theatre"
                ),
                AiMoodMixSuggestion(
                    id = "ai_mix_2",
                    title = "Sample AI • Late Night Focus",
                    moodDescription = "Uninterrupted ambient & instrumental flow with smooth transitions.",
                    searchQuery = "ambient chill instrumental music",
                    speakerPresetTip = "Speaker EQ: Night Mode"
                )
            )
        }
        return Result.success(suggestions)
    }

    override suspend fun interpretMusicRequest(
        spokenOrTypedInput: String,
        currentSongTitle: String?
    ): Result<AiAssistantInsight> {
        val clean = spokenOrTypedInput.trim()
        val query = clean
            .replace(Regex("^(can you|please|hey sonic|sonic|play|search for|search|find|put on|i want to listen to)\\s+", RegexOption.IGNORE_CASE), "")
            .trim()
            .ifBlank { clean }

        return Result.success(
            AiAssistantInsight(
                headline = "Sample AI • Smart Search & Continuous Queue",
                body = "Searching YouTube inside AURASONIC for \"$query\" and queuing tracks line by line${currentSongTitle?.let { " after $it" }.orEmpty()}.",
                suggestedSearchQuery = query,
                isSampleOutput = true
            )
        )
    }

    override suspend fun buildSmartMixIdea(prompt: String): Result<AiAssistantInsight> {
        val clean = prompt.trim().ifBlank { "Relaxing evening home theatre mix" }
        return Result.success(
            AiAssistantInsight(
                headline = "Sample AI Mix Plan: $clean",
                body = "Sample curator suggestion: Start with 60% speaker volume, enable continuous line-by-line auto-play, and queue live YouTube results for \"$clean\".",
                suggestedSearchQuery = clean,
                isSampleOutput = true
            )
        )
    }

    override suspend fun recommendDjEqForTrack(
        songTitle: String?,
        artist: String?,
        moodHint: String?
    ): Result<AiDjEqRecommendation> {
        val combined = listOfNotNull(songTitle, artist, moodHint).joinToString(" ").lowercase()
        val rec = when {
            combined.contains("bass") || combined.contains("party") || combined.contains("dj") ||
                combined.contains("dance") || combined.contains("remix") || combined.contains("edm") ||
                combined.contains("phonk") || combined.contains("synth") -> AiDjEqRecommendation(
                preset = DjPreset.CLUB_DJ,
                bass = 92,
                voice = 62,
                bgm = 84,
                gain = 55,
                reasoning = "Sample AI DJ tuned heavy sub-bass (92%) and crisp BGM highs (84%) for club & home theatre impact on \"${songTitle ?: "current track"}\"."
            )
            combined.contains("bgm") || combined.contains("instrumental") || combined.contains("theme") ||
                combined.contains("ost") || combined.contains("piano") || combined.contains("lofi") -> AiDjEqRecommendation(
                preset = DjPreset.BGM_INSTRUMENTAL,
                bass = 76,
                voice = 26,
                bgm = 90,
                gain = 40,
                reasoning = "Sample AI DJ dipped vocal mids (26%) and lifted cinematic BGM harmonics (90%) for \"${songTitle ?: "instrumental track"}\"."
            )
            combined.contains("bath") || combined.contains("relax") || combined.contains("rain") ||
                combined.contains("sleep") || combined.contains("calm") -> AiDjEqRecommendation(
                preset = DjPreset.BATH_SPA,
                bass = 65,
                voice = 70,
                bgm = 60,
                gain = 25,
                reasoning = "Sample AI DJ smoothed low-end warmth (65%) and balanced voice clarity (70%) for echo-friendly Bath & Spa listening."
            )
            combined.contains("melody") || combined.contains("acoustic") || combined.contains("unplugged") ||
                combined.contains("arijit") || combined.contains("vocal") || combined.contains("love") -> AiDjEqRecommendation(
                preset = DjPreset.VOCAL_CLARITY,
                bass = 46,
                voice = 90,
                bgm = 52,
                gain = 32,
                reasoning = "Sample AI DJ elevated lead vocal presence (90%) with gentle sub-bass (46%) so lyrics cut cleanly across the room."
            )
            else -> AiDjEqRecommendation(
                preset = DjPreset.AI_SMART,
                bass = 78,
                voice = 72,
                bgm = 74,
                gain = 42,
                reasoning = "Sample AI DJ balanced warm theatre bass (78%), clear vocals (72%), and wide BGM stereo shimmer (74%) for \"${songTitle ?: "your mix"}\"."
            )
        }
        return Result.success(rec)
    }
}
