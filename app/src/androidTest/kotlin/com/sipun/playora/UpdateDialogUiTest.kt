package com.sipun.playora

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sipun.playora.core.model.ApplicationPreferences
import com.sipun.playora.core.ui.theme.PlayoraTheme
import com.sipun.playora.core.update.AppUpdate
import com.sipun.playora.settings.UpdateDialog
import com.sipun.playora.settings.UpdateFlowState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class UpdateDialogUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleUpdate = AppUpdate(
        version = "1.5.0",
        name = "Playora 1.5.0",
        notes = "- Keep subtitles off when default is None\n- Faster seek response",
        downloadUrl = "https://github.com/Darkstar085/playora/releases/download/v1.5.0/Playora_v1.5.0.apk",
        fileName = "Playora_v1.5.0.apk",
        size = 35_406_211L,
        digest = "sha256:" + "a".repeat(64),
        releaseDate = "Dec 31, 2026",
    )

    @Test
    fun availableStateShowsChangelogAndTriggersActions() {
        var updateClicked = false
        var dismissed = false
        composeTestRule.setContent {
            PlayoraTheme(preferences = ApplicationPreferences(useLiquidGlass = false)) {
                UpdateDialog(
                    state = UpdateFlowState.Available(sampleUpdate),
                    onDismiss = { dismissed = true },
                    onUpdateNow = { updateClicked = true },
                    onCancelDownload = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Update available").assertIsDisplayed()
        composeTestRule.onNodeWithText("v1.5.0").assertIsDisplayed()
        composeTestRule.onNodeWithText("33.8 MB").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dec 31, 2026").assertIsDisplayed()
        composeTestRule.onNodeWithText("2 changes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Update now").performClick()
        composeTestRule.onNodeWithText("Later").performClick()
        assertTrue(updateClicked)
        assertTrue(dismissed)
    }

    @Test
    fun downloadingStateShowsProgressAndCancels() {
        var cancelled = false
        composeTestRule.setContent {
            PlayoraTheme(preferences = ApplicationPreferences(useLiquidGlass = false)) {
                UpdateDialog(
                    state = UpdateFlowState.Downloading(
                        update = sampleUpdate,
                        downloadedBytes = 10L * 1024L * 1024L,
                        totalBytes = sampleUpdate.size,
                        progressPercent = 30,
                    ),
                    onDismiss = {},
                    onUpdateNow = {},
                    onCancelDownload = { cancelled = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Downloading update…").assertIsDisplayed()
        composeTestRule.onNodeWithText("10.0 MB of 33.8 MB (30%)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").performClick()
        assertTrue(cancelled)
    }

    @Test
    fun permissionRequiredStateTriggersInstallWithDownloadedApk() {
        val apk = File("/tmp/Playora_v1.5.0.apk")
        var installedApk: File? = null
        composeTestRule.setContent {
            PlayoraTheme(preferences = ApplicationPreferences(useLiquidGlass = false)) {
                UpdateDialog(
                    state = UpdateFlowState.PermissionRequired(sampleUpdate, apk),
                    onDismiss = {},
                    onUpdateNow = {},
                    onCancelDownload = {},
                    onInstallApk = { _, file -> installedApk = file },
                )
            }
        }

        composeTestRule.onNodeWithText("Install update").performClick()
        assertEquals(apk, installedApk)
    }

    @Test
    fun errorStateWithRetryInvokesRetryAndClose() {
        var retried = false
        var dismissed = false
        composeTestRule.setContent {
            PlayoraTheme(preferences = ApplicationPreferences(useLiquidGlass = false)) {
                UpdateDialog(
                    state = UpdateFlowState.Error("Network timeout", sampleUpdate),
                    onDismiss = { dismissed = true },
                    onUpdateNow = {},
                    onCancelDownload = {},
                    onRetry = { retried = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Network timeout").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").performClick()
        composeTestRule.onNodeWithText("Close").performClick()
        assertTrue(retried)
        assertTrue(dismissed)
    }

    @Test
    fun upToDateStateShowsVersionAndDismisses() {
        var dismissed = false
        composeTestRule.setContent {
            PlayoraTheme(preferences = ApplicationPreferences(useLiquidGlass = false)) {
                UpdateDialog(
                    state = UpdateFlowState.UpToDate("1.4.0"),
                    onDismiss = { dismissed = true },
                    onUpdateNow = {},
                    onCancelDownload = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Playora v1.4.0").assertIsDisplayed()
        composeTestRule.onNodeWithText("Okay").performClick()
        assertTrue(dismissed)
    }
}
