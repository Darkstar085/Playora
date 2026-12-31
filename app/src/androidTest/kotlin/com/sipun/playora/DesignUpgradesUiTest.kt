package com.sipun.playora

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.media3.common.PlaybackException
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sipun.playora.core.model.ApplicationPreferences
import com.sipun.playora.feature.player.model.DecoderMode
import com.sipun.playora.core.ui.components.AppDialogWithDoneAndCancelButtons
import com.sipun.playora.core.ui.composables.PermissionRationaleDialog
import com.sipun.playora.core.ui.theme.ConcentricGlassPill
import com.sipun.playora.core.ui.theme.ConcentricPillStyle
import com.sipun.playora.core.ui.theme.PlayoraTheme
import com.sipun.playora.feature.player.model.DecoderRecoveryState
import com.sipun.playora.feature.player.model.DecoderRecoveryStatus
import com.sipun.playora.feature.player.model.DecoderTrackType
import com.sipun.playora.feature.player.service.applyPreferredTracks
import com.sipun.playora.feature.player.ui.PlayerErrorDialogs
import androidx.media3.common.C
import androidx.media3.common.TrackSelectionParameters
import org.junit.Assert.assertFalse
import com.sipun.playora.feature.videopicker.composables.QuickSettingsDialog
import com.sipun.playora.settings.screens.appearance.GlassStrengthControl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DesignUpgradesUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun glassStrengthControlShowsCurrentPercentageAndLabels() {
        composeTestRule.setContent {
            PlayoraTheme(preferences = ApplicationPreferences(useLiquidGlass = true, glassTint = 0.65f)) {
                GlassStrengthControl(tint = 0.65f, onTintChange = {})
            }
        }

        composeTestRule.onNodeWithText("CC").assertIsDisplayed()
        composeTestRule.onNodeWithText("1X").assertIsDisplayed()
        composeTestRule.onNodeWithText("SW").assertIsDisplayed()
        composeTestRule.onNodeWithText("Playora").assertIsDisplayed()
        composeTestRule.onNodeWithText("Liquid Glass · 65%").assertIsDisplayed()
        composeTestRule.onNodeWithText("65%").assertDoesNotExist()
        composeTestRule.onNodeWithText("Clear").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tinted").assertIsDisplayed()
    }

    @Test
    fun quickSettingsDialogInvokesDone() {
        var applied = false
        var dismissed = false
        composeTestRule.setContent {
            PlayoraTheme {
                QuickSettingsDialog(
                    applicationPreferences = ApplicationPreferences(),
                    onDismiss = { dismissed = true },
                    updatePreferences = { applied = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Done").performClick()
        assertTrue(applied)
        assertTrue(dismissed)
    }

    @Test
    fun concentricGlassPillHandlesEnabledAndDisabledClicks() {
        var clicks = 0
        composeTestRule.setContent {
            PlayoraTheme {
                Column {
                    ConcentricGlassPill(
                        onClick = { clicks++ },
                        style = ConcentricPillStyle.PRIMARY,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Primary Action")
                    }
                    ConcentricGlassPill(
                        onClick = { clicks++ },
                        enabled = false,
                        style = ConcentricPillStyle.TONAL,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Disabled Action")
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("Primary Action").performClick()
        composeTestRule.onNodeWithText("Disabled Action").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun appDialogRoutesDoneAndCancelClicks() {
        var doneClicked = false
        var cancelClicked = false
        composeTestRule.setContent {
            PlayoraTheme {
                AppDialogWithDoneAndCancelButtons(
                    title = "Confirm Action",
                    onDoneClick = { doneClicked = true },
                    onDismissClick = { cancelClicked = true },
                ) {
                    Text("Proceed with changes?")
                }
            }
        }

        composeTestRule.onNodeWithText("Confirm Action").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proceed with changes?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Done").performClick()
        composeTestRule.onNodeWithText("Cancel").performClick()
        assertTrue(doneClicked)
        assertTrue(cancelClicked)
    }

    @Test
    fun permissionRationaleDialogInvokesGrantCallback() {
        var granted = false
        composeTestRule.setContent {
            PlayoraTheme {
                PermissionRationaleDialog(
                    text = "Allow media access",
                    onConfirmButtonClick = { granted = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Permission Request").assertIsDisplayed()
        composeTestRule.onNodeWithText("Allow media access").assertIsDisplayed()
        composeTestRule.onNodeWithText("Grant Permission").performClick()
        assertTrue(granted)
    }

    @Test
    fun playerErrorDialogsShowDecoderFallback() {
        var fallbackClicked = false
        composeTestRule.setContent {
            PlayoraTheme {
                PlayerErrorDialogs(
                    decoderRecoveryState = DecoderRecoveryState(
                        status = DecoderRecoveryStatus.AWAITING_CONFIRMATION,
                        unsupportedMode = DecoderMode.HARDWARE,
                        trackType = DecoderTrackType.VIDEO,
                    ),
                    playbackError = null,
                    hasNextMediaItem = true,
                    onTryDecoderFallback = { fallbackClicked = true },
                    onPlayNextVideo = {},
                    onExit = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Okay").performClick()
        assertTrue(fallbackClicked)
    }

    @Test
    fun playerErrorDialogsShowPlaybackError() {
        var nextClicked = false
        var exitClicked = false
        val error = PlaybackException(
            "Decoder failure",
            null,
            PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
        )

        composeTestRule.setContent {
            PlayoraTheme {
                PlayerErrorDialogs(
                    decoderRecoveryState = DecoderRecoveryState(status = DecoderRecoveryStatus.FAILED),
                    playbackError = error,
                    hasNextMediaItem = true,
                    onTryDecoderFallback = {},
                    onPlayNextVideo = { nextClicked = true },
                    onExit = { exitClicked = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Play next video").performClick()
        composeTestRule.onNodeWithText("Exit").performClick()
        assertTrue(nextClicked)
        assertTrue(exitClicked)
    }

    @Test
    fun preferredSubtitleNoneDisablesTextTracksAndLanguageEnablesThem() {
        val disabledParams = TrackSelectionParameters.Builder()
            .applyPreferredTracks(audioLanguages = listOf("eng"), subtitleLanguage = "")
            .build()
        assertTrue(disabledParams.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT))
        assertTrue(disabledParams.preferredTextLanguages.isEmpty())

        val enabledParams = TrackSelectionParameters.Builder()
            .applyPreferredTracks(audioLanguages = listOf("hin", "eng"), subtitleLanguage = "eng")
            .build()
        assertFalse(enabledParams.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT))
        assertEquals(listOf("en"), enabledParams.preferredTextLanguages)
        assertEquals(listOf("hi", "en"), enabledParams.preferredAudioLanguages)
    }
}
