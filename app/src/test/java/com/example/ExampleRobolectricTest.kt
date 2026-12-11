package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun readStringFromContext_returnsAurasonic() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AURASONIC", appName)
    }

    @Test
    fun homeScreenAndBathModeAndNavigation_workProperly() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("AURASONIC").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_play_pause_button").assertIsDisplayed()

        // Enter Bath Mode and verify exit
        composeTestRule.onNodeWithTag("home_bath_mode_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bath_play_pause_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bath_next_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bath_exit_button").performClick()
        composeTestRule.waitForIdle()

        // Navigate to Playlists
        composeTestRule.onNodeWithTag("nav_playlists").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Playlist Manager").assertIsDisplayed()

        // Navigate to Now Playing
        composeTestRule.onNodeWithTag("nav_now_playing").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodes(androidx.compose.ui.test.hasTestTag("now_playing_rotate_button"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithTag("now_playing_rotate_button").assertIsDisplayed()

        // Navigate to Settings
        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Controller Settings").assertIsDisplayed()
    }

    @Test
    fun youtubeSearchClient_parsesNormalizedThumbnailUrlsAndFallbacks() {
        val payload =
            "{\"videoRenderer\":{\"videoId\":\"jfKfPfyJRdk\",\"title\":{\"runs\":[{\"text\":\"Lofi Beats\"}]},\"thumbnail\":{\"thumbnails\":[{\"url\":\"//i.ytimg.com/vi/jfKfPfyJRdk/hqdefault.jpg\",\"width\":480},{\"url\":\"//i.ytimg.com/vi/jfKfPfyJRdk/hq720.jpg\",\"width\":720}]}}}"
        val parsed = com.example.util.YouTubeSearchClient.parseSearchResults(
            org.json.JSONObject(payload),
            maxResults = 5
        )
        assertEquals(1, parsed.size)
        assertEquals("https://i.ytimg.com/vi/jfKfPfyJRdk/hq720.jpg", parsed.first().thumbnailUrl)
        assertTrue(
            parsed.first().thumbnailCandidates.contains("https://i.ytimg.com/vi/jfKfPfyJRdk/mqdefault.jpg")
        )
    }

    @Test
    fun fullScreenBackAndSpotifyBeatThemes_workProperly() {
        composeTestRule.waitForIdle()
        // Navigate to Now Playing, enter Full Screen, and tap Back -> returns without closing app
        composeTestRule.onNodeWithTag("nav_now_playing").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodes(androidx.compose.ui.test.hasTestTag("now_playing_fullscreen_button"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onNodeWithTag("now_playing_fullscreen_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cinema_back_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("now_playing_rotate_button").assertIsDisplayed()

        // Navigate to Settings, verify Back button and return cleanly to Home
        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_back_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_play_pause_button").assertIsDisplayed()
    }
}
