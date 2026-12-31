package com.sipun.playora.settings

import com.sipun.playora.core.update.AppUpdate
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class UpdateDialogHelpersTest {

    private val sampleUpdate = AppUpdate(
        version = "1.5.0",
        name = "Playora 1.5.0",
        notes = "## What's new\n- Fix subtitle none\n* Improve seeking\n• Refresh appearance\n",
        downloadUrl = "https://github.com/Darkstar085/playora/releases/download/v1.5.0/Playora_v1.5.0.apk",
        fileName = "Playora_v1.5.0.apk",
        size = 35_406_211L,
        digest = "sha256:" + "a".repeat(64),
        releaseDate = "Dec 31, 2026",
    )

    @Test
    fun parseChangelogLinesStripsHeadingsAndBullets() {
        assertEquals(
            listOf("Fix subtitle none", "Improve seeking", "Refresh appearance"),
            parseChangelogLines(sampleUpdate.notes),
        )
    }

    @Test
    fun formatDownloadProgressHandlesKnownAndUnknownTotal() {
        assertEquals(
            "10.0 MB of 33.8 MB (30%)",
            formatDownloadProgress(
                downloadedBytes = 10L * 1024L * 1024L,
                totalBytes = sampleUpdate.size,
                progressPercent = 30,
            ),
        )
        assertEquals(
            "2.5 MB downloaded",
            formatDownloadProgress(
                downloadedBytes = (2.5 * 1024 * 1024).toLong(),
                totalBytes = 0L,
                progressPercent = 0,
            ),
        )
    }

    @Test
    fun formatFileSizeFormatsZeroAndMegabytes() {
        assertEquals("0 MB", formatFileSize(0L))
        assertEquals("0 MB", formatFileSize(-5L))
        assertEquals("33.8 MB", formatFileSize(sampleUpdate.size))
    }

    @Test
    fun updateFlowStateMapsToExpectedStep() {
        assertEquals(UpdateStep.AVAILABLE, UpdateFlowState.Available(sampleUpdate).step)
        assertEquals(
            UpdateStep.DOWNLOADING,
            UpdateFlowState.Downloading(sampleUpdate, 0L, 100L, 0).step,
        )
        assertEquals(UpdateStep.INSTALLING, UpdateFlowState.Installing(sampleUpdate).step)
        assertEquals(
            UpdateStep.PERMISSION_REQUIRED,
            UpdateFlowState.PermissionRequired(sampleUpdate, File("test.apk")).step,
        )
        assertEquals(UpdateStep.UP_TO_DATE, UpdateFlowState.UpToDate("1.4.0").step)
        assertEquals(UpdateStep.ERROR, UpdateFlowState.Error("boom", sampleUpdate).step)
    }
}
