package com.reelora.tv

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.reelora.tv.BuildConfig
import com.reelora.tv.core.designsystem.ReeloraTheme
import com.reelora.tv.core.player.ReeloraPlayerController
import com.reelora.tv.domain.model.MediaType
import com.reelora.tv.presentation.player.PlayerLaunchArgs
import com.reelora.tv.presentation.player.PlayerScreen
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Media3PlaybackInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun exoPlayer_loadsAndPlaysSampleMp4_withPauseSeekResumeAndRelease() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        lateinit var controller: ReeloraPlayerController

        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            controller = ReeloraPlayerController(context)
        }

        try {
            composeRule.setContent {
                ReeloraTheme {
                    val snapshot by controller.snapshot.collectAsStateWithLifecycle()
                    PlayerScreen(
                        args = PlayerLaunchArgs(
                            contentId = 27205,
                            mediaType = MediaType.MOVIE,
                            title = "Sample Stream Verification",
                            posterPath = null,
                            backdropPath = null,
                            seasonNumber = null,
                            episodeNumber = null,
                            episodeTitle = null
                        ),
                        snapshot = snapshot,
                        controller = controller,
                        onBack = {}
                    )
                }
            }

            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                controller.loadMedia(
                    url = BuildConfig.DEFAULT_SAMPLE_VIDEO_URL,
                    resumePositionMs = 0L,
                    preferCaptions = false,
                    playWhenReady = true
                )
            }

            composeRule.onNodeWithTag("media3_player_view").assertIsDisplayed()

            // Wait for actual network load & playback start (up to 25s)
            composeRule.waitUntil(timeoutMillis = 25_000L) {
                InstrumentationRegistry.getInstrumentation().runOnMainSync {
                    controller.syncProgressSnapshot()
                }
                val snap = controller.snapshot.value
                snap.isInitialized && snap.durationMs > 0L && snap.isPlaying
            }

            val playingSnap = controller.snapshot.value
            assertNull(playingSnap.errorMessage)
            assertTrue("Expected duration > 0", playingSnap.durationMs > 0L)
            assertTrue("Expected playing state", playingSnap.isPlaying)

            // Verify seek forward works
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                controller.seekBy(5_000L)
                controller.syncProgressSnapshot()
            }
            composeRule.waitUntil(timeoutMillis = 5_000L) {
                InstrumentationRegistry.getInstrumentation().runOnMainSync {
                    controller.syncProgressSnapshot()
                }
                controller.snapshot.value.currentPositionMs >= 4_500L
            }

            // Verify pause & resume via UI controls
            composeRule.onNodeWithTag("player_play_pause_button").performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                !controller.snapshot.value.isPlaying
            }
            assertFalse(controller.snapshot.value.isPlaying)

            composeRule.onNodeWithTag("player_play_pause_button").performClick()
            composeRule.waitUntil(timeoutMillis = 5_000L) {
                controller.snapshot.value.isPlaying
            }
            assertTrue(controller.snapshot.value.isPlaying)
        } finally {
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                controller.release()
            }
        }
    }
}
