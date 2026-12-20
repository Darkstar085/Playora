package com.sipun.playora.core.media

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleTrackerTest {

    @Test
    fun matchesExactAndLanguageTaggedSidecarSubtitles() {
        val siblings = listOf(
            File("movie.srt"),
            File("movie.en.vtt"),
            File("other.srt"),
            File("movie.txt"),
        )
        assertTrue(SubtitleTracker.hasMatchingSidecarSubtitle("movie", siblings))
        assertTrue(SubtitleTracker.hasMatchingSidecarSubtitle("MOVIE", listOf(File("movie.en.vtt"))))
        assertFalse(SubtitleTracker.hasMatchingSidecarSubtitle("another_movie", siblings))
        assertFalse(SubtitleTracker.hasMatchingSidecarSubtitle("", siblings))
    }

    @Test
    fun recognizesEmbeddedSubtitleMimeTypes() {
        assertTrue(SubtitleTracker.isSubtitleMime("application/x-subrip"))
        assertTrue(SubtitleTracker.isSubtitleMime("text/x-ssa"))
        assertTrue(SubtitleTracker.isSubtitleMime("text/vtt"))
        assertTrue(SubtitleTracker.isSubtitleMime("application/cea-608"))
        assertTrue(SubtitleTracker.isSubtitleMime("application/pgs"))
        assertFalse(SubtitleTracker.isSubtitleMime("video/avc"))
        assertFalse(SubtitleTracker.isSubtitleMime("audio/mp4a-latm"))
        assertFalse(SubtitleTracker.isSubtitleMime(null))
    }
}
