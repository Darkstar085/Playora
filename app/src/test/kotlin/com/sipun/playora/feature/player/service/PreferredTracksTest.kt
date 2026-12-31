package com.sipun.playora.feature.player.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferredTracksTest {

    @Test
    fun blankSubtitleLanguageDisablesTextTrackAndClearsPreference() {
        val config = resolvePreferredTrackConfig(
            audioLanguages = listOf("eng"),
            subtitleLanguage = "",
        )

        assertTrue(config.disableText)
        assertNull(config.preferredTextLanguage)
        assertEquals(listOf("eng"), config.audioLanguages)
    }

    @Test
    fun explicitSubtitleLanguageEnablesTextTrackAndSetsPreference() {
        val config = resolvePreferredTrackConfig(
            audioLanguages = listOf("hin", "eng"),
            subtitleLanguage = "hin",
        )

        assertFalse(config.disableText)
        assertEquals("hin", config.preferredTextLanguage)
        assertEquals(listOf("hin", "eng"), config.audioLanguages)
    }

    @Test
    fun whitespaceSubtitleAndEmptyAudioDisableTextAndClearAudio() {
        val config = resolvePreferredTrackConfig(
            audioLanguages = emptyList(),
            subtitleLanguage = "   ",
        )

        assertTrue(config.disableText)
        assertNull(config.preferredTextLanguage)
        assertTrue(config.audioLanguages.isEmpty())
    }
}
