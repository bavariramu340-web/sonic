package com.example

import com.example.ai.SampleAiRepository
import com.example.data.CuratedMusicCatalog
import com.example.model.CommandCategory
import com.example.model.CustomVoiceCommand
import com.example.model.DjPreset
import com.example.model.ParsedVoiceAction
import com.example.platform.DjAudioMixerEngine
import com.example.util.TimeFormatters
import com.example.util.VoiceCommandParser
import com.example.util.YouTubeSearchClient
import com.example.util.YouTubeUtils
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SonicCoreLogicTest {

    @Test
    fun parseAllRequestedVoiceCommands_accurately() {
        assertEquals(ParsedVoiceAction.Play, VoiceCommandParser.parse("Play"))
        assertEquals(ParsedVoiceAction.Pause, VoiceCommandParser.parse("Pause"))
        assertEquals(ParsedVoiceAction.Resume, VoiceCommandParser.parse("Resume"))
        assertEquals(ParsedVoiceAction.NextSong, VoiceCommandParser.parse("Next song"))
        assertEquals(ParsedVoiceAction.PreviousSong, VoiceCommandParser.parse("Previous song"))
        assertEquals(ParsedVoiceAction.SkipSong, VoiceCommandParser.parse("Skip this song"))
        assertEquals(ParsedVoiceAction.StartPlaylistByQuery("bath"), VoiceCommandParser.parse("Start bath playlist"))
        assertEquals(ParsedVoiceAction.StartPlaylistByQuery("home theatre"), VoiceCommandParser.parse("Start home theatre playlist"))
        assertEquals(ParsedVoiceAction.StartPlaylistByQuery("relax"), VoiceCommandParser.parse("Play relaxing music"))
        assertEquals(ParsedVoiceAction.PlayCurrentPlaylist, VoiceCommandParser.parse("Play my playlist"))
        assertEquals(ParsedVoiceAction.PlayFirstSong, VoiceCommandParser.parse("Play first song"))
        assertEquals(ParsedVoiceAction.PlaySongNumber(5), VoiceCommandParser.parse("Play song number 5"))
        assertEquals(ParsedVoiceAction.PlaySongNumber(3), VoiceCommandParser.parse("Play song number three"))
        assertEquals(ParsedVoiceAction.VolumeUp, VoiceCommandParser.parse("Volume up"))
        assertEquals(ParsedVoiceAction.VolumeDown, VoiceCommandParser.parse("Volume down"))
        assertEquals(ParsedVoiceAction.Mute, VoiceCommandParser.parse("Mute"))
        assertEquals(ParsedVoiceAction.Unmute, VoiceCommandParser.parse("Unmute"))
        assertEquals(ParsedVoiceAction.ShuffleOn, VoiceCommandParser.parse("Shuffle"))
        assertEquals(ParsedVoiceAction.ShuffleOff, VoiceCommandParser.parse("Turn shuffle off"))
        assertEquals(ParsedVoiceAction.RepeatCycleOrOn, VoiceCommandParser.parse("Repeat"))
        assertEquals(ParsedVoiceAction.StopMusic, VoiceCommandParser.parse("Stop music"))
        assertEquals(ParsedVoiceAction.ShowPlaylist, VoiceCommandParser.parse("Show playlist"))
        assertEquals(ParsedVoiceAction.WhatSongIsPlaying, VoiceCommandParser.parse("What song is playing?"))
        assertEquals(ParsedVoiceAction.HowMuchTimeIsLeft, VoiceCommandParser.parse("How much time is left?"))
        assertEquals(ParsedVoiceAction.OpenCommands, VoiceCommandParser.parse("Open commands"))
        assertEquals(ParsedVoiceAction.StartBathMode, VoiceCommandParser.parse("Start Bath Mode"))
        assertEquals(ParsedVoiceAction.ExitBathMode, VoiceCommandParser.parse("Exit Bath Mode"))
    }

    @Test
    fun parseYouTubeSearchAndLanguageVoiceCommands_accurately() {
        assertEquals(
            ParsedVoiceAction.PlayYouTubeQuery("telugu songs"),
            VoiceCommandParser.parse("Play Telugu songs")
        )
        assertEquals(
            ParsedVoiceAction.PlayYouTubeQuery("hindi songs"),
            VoiceCommandParser.parse("Play Hindi songs")
        )
        assertEquals(
            ParsedVoiceAction.PlayYouTubeQuery("english songs"),
            VoiceCommandParser.parse("Play English songs")
        )
        assertEquals(
            ParsedVoiceAction.PlayYouTubeQuery("blinding lights"),
            VoiceCommandParser.parse("Play Blinding Lights")
        )
        assertEquals(
            ParsedVoiceAction.SearchYouTube("kesariya"),
            VoiceCommandParser.parse("Search Kesariya")
        )
        assertEquals(
            ParsedVoiceAction.AddCurrentSongToPlaylist,
            VoiceCommandParser.parse("Add this song to my playlist")
        )
        assertEquals(
            ParsedVoiceAction.StartPlaylistByQuery("Evening Chill"),
            VoiceCommandParser.parse("Play Evening Chill", knownPlaylistNames = listOf("Evening Chill"))
        )
        assertEquals(
            ParsedVoiceAction.OpenYouTubeApp,
            VoiceCommandParser.parse("Open YouTube")
        )
    }

    @Test
    fun parseCustomVoiceCommand_overridesBuiltInMatching() {
        val custom = listOf(
            CustomVoiceCommand(
                id = 1L,
                triggerPhrase = "Party time",
                mappedCommand = "Start home theatre playlist"
            ),
            CustomVoiceCommand(
                id = 2L,
                triggerPhrase = "Cinema silence",
                mappedCommand = "Mute"
            )
        )
        assertEquals(
            ParsedVoiceAction.StartPlaylistByQuery("home theatre"),
            VoiceCommandParser.parse("Party time!", customCommands = custom)
        )
        assertEquals(
            ParsedVoiceAction.Mute,
            VoiceCommandParser.parse("cinema silence", customCommands = custom)
        )
    }

    @Test
    fun commandCatalogCoversAllSixCategories() {
        val categories = VoiceCommandParser.commandCatalog.map { it.category }.toSet()
        assertEquals(CommandCategory.entries.toSet(), categories)
        assertTrue(VoiceCommandParser.commandCatalog.size >= 25)
    }

    @Test
    fun youtubeUrlParser_extractsValidIdsAndRejectsInvalidUrls() {
        assertEquals("jfKfPfyJRdk", YouTubeUtils.extractVideoId("https://www.youtube.com/watch?v=jfKfPfyJRdk"))
        assertEquals("4xDzrJKXOOY", YouTubeUtils.extractVideoId("https://youtu.be/4xDzrJKXOOY?si=test"))
        assertEquals("dQw4w9WgXcQ", YouTubeUtils.extractVideoId("https://music.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals("aqz-KE-bpKQ", YouTubeUtils.extractVideoId("https://youtube.com/shorts/aqz-KE-bpKQ"))
        assertNull(YouTubeUtils.extractVideoId("https://example.com/watch?v=jfKfPfyJRdk"))
        assertNull(YouTubeUtils.extractVideoId("not a url"))
    }

    @Test
    fun youtubeSearchClient_extractsJsonAndParsesDurations() {
        assertEquals(225, YouTubeSearchClient.parseDurationToSeconds("3:45"))
        assertEquals(3665, YouTubeSearchClient.parseDurationToSeconds("1:01:05"))
        assertEquals(240, YouTubeSearchClient.parseDurationToSeconds("Live"))

        val payload = "{\"videoRenderer\":{\"videoId\":\"jfKfPfyJRdk\",\"title\":{\"runs\":[{\"text\":\"Lofi {Braces}\"}]},\"thumbnail\":{\"thumbnails\":[{\"url\":\"//i.ytimg.com/vi/jfKfPfyJRdk/hq720.jpg\",\"width\":720}]}}}"
        val fakeHtml = "<html><script>var ytInitialData = $payload;</script><script>var other = 1;</script></html>"
        val extracted = YouTubeSearchClient.extractYtInitialDataJson(fakeHtml)
        assertEquals(payload, extracted)
    }

    @Test
    fun youtubeThumbnailResolution_resolvesFromVideoIdUrlAndFallbacks() {
        val fromUrlOnly = com.example.model.SongItem(
            id = 1L,
            playlistId = 1L,
            title = "Inthandham",
            artist = "Sita Ramam",
            youtubeUrl = "https://www.youtube.com/watch?v=dOKQeqGNJwY",
            youtubeVideoId = null,
            durationSeconds = 218,
            position = 0
        )
        assertEquals("dOKQeqGNJwY", fromUrlOnly.effectiveVideoId)
        assertEquals("https://i.ytimg.com/vi/dOKQeqGNJwY/mqdefault.jpg", fromUrlOnly.thumbnailUrl)
        assertTrue(fromUrlOnly.thumbnailCandidates.size >= 4)

        val candidates = YouTubeUtils.thumbnailCandidateUrls("4NRXx6U8ABQ", "//i.ytimg.com/vi/4NRXx6U8ABQ/hq720.jpg")
        assertEquals("https://i.ytimg.com/vi/4NRXx6U8ABQ/hq720.jpg", candidates.first())
        assertTrue(candidates.contains("https://i.ytimg.com/vi/4NRXx6U8ABQ/mqdefault.jpg"))
        assertTrue(candidates.contains("https://i.ytimg.com/vi/4NRXx6U8ABQ/hqdefault.jpg"))
    }

    @Test
    fun parseNaturalSpokenSongNamesDirectly_triggersYouTubeQueueSearch() {
        assertEquals(
            ParsedVoiceAction.PlayYouTubeQuery("kesariya"),
            VoiceCommandParser.parse("Kesariya")
        )
        assertEquals(
            ParsedVoiceAction.PlayYouTubeQuery("natu natu rrr song"),
            VoiceCommandParser.parse("Natu Natu RRR song")
        )
        assertEquals(
            ParsedVoiceAction.StartPlaylistByQuery("bath"),
            VoiceCommandParser.parse("Bath Playlist", knownPlaylistNames = listOf("Bath Playlist", "Home Theatre"))
        )
        assertEquals(
            ParsedVoiceAction.StartPlaylistByQuery("Workout Mix"),
            VoiceCommandParser.parse("Workout Mix", knownPlaylistNames = listOf("Bath Playlist", "Workout Mix"))
        )
        assertTrue(VoiceCommandParser.parse("a") is ParsedVoiceAction.Unknown)
        assertTrue(VoiceCommandParser.parse("   ") is ParsedVoiceAction.Unknown)
    }

    @Test
    fun parseDjEqualizerAudioOnlyAndFullScreenCommands_accurately() {
        assertEquals(ParsedVoiceAction.OpenEqualizer, VoiceCommandParser.parse("Open equalizer"))
        assertEquals(ParsedVoiceAction.OpenEqualizer, VoiceCommandParser.parse("DJ mixer"))
        assertEquals(ParsedVoiceAction.FullBassMode, VoiceCommandParser.parse("Full bass"))
        assertEquals(ParsedVoiceAction.FullBassMode, VoiceCommandParser.parse("Full bass mode"))
        assertEquals(ParsedVoiceAction.BassBoostUp, VoiceCommandParser.parse("Bass up"))
        assertEquals(ParsedVoiceAction.VocalFocusMode, VoiceCommandParser.parse("Vocal focus"))
        assertEquals(ParsedVoiceAction.BgmFocusMode, VoiceCommandParser.parse("Boost BGM"))
        assertEquals(ParsedVoiceAction.AiAutoTuneEq, VoiceCommandParser.parse("AI tune"))
        assertEquals(ParsedVoiceAction.EnableAudioOnlyMode, VoiceCommandParser.parse("Audio only"))
        assertEquals(ParsedVoiceAction.EnableAudioOnlyMode, VoiceCommandParser.parse("Screen off mode"))
        assertEquals(ParsedVoiceAction.DisableAudioOnlyMode, VoiceCommandParser.parse("Show video"))
        assertEquals(ParsedVoiceAction.EnterFullScreen, VoiceCommandParser.parse("Full screen"))
        assertEquals(ParsedVoiceAction.ExitFullScreen, VoiceCommandParser.parse("Exit full screen"))
    }

    @Test
    fun djEqualizerCurveAndFullBassPreset_applyStrongBoostAndCut() {
        assertEquals(100, DjPreset.FULL_BASS.bass)
        assertTrue(DjPreset.FULL_BASS.voice < 50)
        assertEquals(0, DjAudioMixerEngine.computeCenteredBandMb(50, -1500, 1500))
        assertEquals(1500, DjAudioMixerEngine.computeCenteredBandMb(100, -1500, 1500))
        assertEquals(-1500, DjAudioMixerEngine.computeCenteredBandMb(0, -1500, 1500))
    }

    @Test
    fun sampleAiRepository_returnsLabeledSampleOutputsAndNotice() = runBlocking {
        val repo = SampleAiRepository()
        assertTrue(repo.statusNotice.contains("Firebase", ignoreCase = true))

        val moods = repo.getMoodRecommendations("Bath Relax", "Lo-fi", "Bath Playlist").getOrThrow()
        assertTrue(moods.isNotEmpty())
        assertTrue(moods.all { it.title.contains("Sample AI") && it.searchQuery.isNotBlank() })

        val insight = repo.buildSmartMixIdea("Telugu melody evening").getOrThrow()
        assertTrue(insight.isSampleOutput)
        assertTrue(insight.headline.contains("Sample AI"))
        assertEquals("Telugu melody evening", insight.suggestedSearchQuery)

        val bassRec = repo.recommendDjEqForTrack("Club Remix EDM", "DJ Pulse", "Theatre").getOrThrow()
        assertTrue(bassRec.isSampleOutput)
        assertTrue(bassRec.reasoning.contains("Sample AI"))
        assertTrue(bassRec.bass >= 85)

        val bgmRec = repo.recommendDjEqForTrack("RRR Instrumental Theme BGM", "Keeravani", null).getOrThrow()
        assertTrue(bgmRec.bgm >= 85)
        assertTrue(bgmRec.voice < bgmRec.bgm)
    }

    @Test
    fun timeFormatters_formatDurationsCorrectly() {
        assertEquals("03:45", TimeFormatters.formatSeconds(225))
        assertEquals("1:01:05", TimeFormatters.formatSeconds(3665))
        assertEquals("2 minutes and 15 seconds", TimeFormatters.formatSpokenRemaining(135))
    }

    @Test
    fun curatedMusicCatalog_coversTeluguHindiEnglishAndGreetings() {
        val tabs = CuratedMusicCatalog.homeMoodTabs
        assertTrue(tabs.contains("Telugu"))
        assertTrue(tabs.contains("Hindi"))
        assertTrue(tabs.contains("English"))

        val teluguCards = CuratedMusicCatalog.getCuratedCardsForMood("Telugu", nightRelaxOn = false)
        assertTrue(teluguCards.isNotEmpty())
        assertTrue(teluguCards.take(4).all { it.language == "Telugu" && it.searchQuery.isNotBlank() })
        assertTrue(teluguCards.all { it.searchQuery.isNotBlank() })

        val hindiCards = CuratedMusicCatalog.getCuratedCardsForMood("Hindi", nightRelaxOn = false)
        assertTrue(hindiCards.isNotEmpty())
        assertTrue(hindiCards.take(3).all { it.language == "Hindi" && it.searchQuery.isNotBlank() })

        val englishCards = CuratedMusicCatalog.getCuratedCardsForMood("English", nightRelaxOn = false)
        assertTrue(englishCards.isNotEmpty())
        assertTrue(englishCards.take(3).all { it.language == "English" && it.searchQuery.isNotBlank() })

        assertTrue(CuratedMusicCatalog.timeOfDayGreeting(8).first.contains("Morning"))
        assertTrue(CuratedMusicCatalog.timeOfDayGreeting(14).first.contains("Afternoon"))
        assertTrue(CuratedMusicCatalog.timeOfDayGreeting(19).first.contains("Evening"))
        assertTrue(CuratedMusicCatalog.timeOfDayGreeting(23).first.contains("Night"))
        assertTrue(CuratedMusicCatalog.searchQueryForMood("Telugu", nightRelaxOn = false).contains("telugu", ignoreCase = true))
    }

    @Test
    fun themeStyles_includeSpotifyAndBeatSyncWithDynamicTempoCalculation() {
        val styles = com.example.model.AppThemeStyle.entries
        assertTrue(styles.contains(com.example.model.AppThemeStyle.SPOTIFY_DARK))
        assertTrue(styles.contains(com.example.model.AppThemeStyle.BEAT_THEATRE))
        assertTrue(com.example.ui.theme.BeatTheatreScenes.size >= 4)

        val partyBpm = com.example.ui.theme.computeSongBeatTempoBpm("Naatu Naatu DJ Remix", DjPreset.CLUB_DJ, bassLevel = 95, bgmLevel = 85)
        val chillBpm = com.example.ui.theme.computeSongBeatTempoBpm("Night Relax Lofi", DjPreset.BATH_SPA, bassLevel = 45, bgmLevel = 45)
        assertTrue(partyBpm > chillBpm)
        assertTrue(com.example.ui.theme.computeBeatIntervalMs(partyBpm) in 360L..860L)
    }
}
