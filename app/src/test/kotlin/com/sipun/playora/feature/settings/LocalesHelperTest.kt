package com.sipun.playora.feature.settings

import com.sipun.playora.core.model.PlayerPreferences
import com.sipun.playora.settings.utils.LocalesHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalesHelperTest {

    @Test
    fun parseLanguageListPreservesOrderAndDeduplicates() {
        assertEquals(
            listOf("hin", "eng", "jpn"),
            LocalesHelper.parseLanguageList("hin, eng , jpn, hin, "),
        )
        assertTrue(LocalesHelper.parseLanguageList("").isEmpty())
        assertTrue(LocalesHelper.parseLanguageList(" , ").isEmpty())
    }

    @Test
    fun playerPreferencesExposesOrderedAudioLanguages() {
        val prefs = PlayerPreferences(preferredAudioLanguage = "jpn,eng,hin")
        assertEquals(listOf("jpn", "eng", "hin"), prefs.preferredAudioLanguages)
        assertTrue(PlayerPreferences(preferredAudioLanguage = "").preferredAudioLanguages.isEmpty())
    }

    @Test
    fun displayLanguagesFormatsPriorityChain() {
        val formatted = LocalesHelper.getLocaleDisplayLanguages("eng,hin")
        assertTrue(formatted.contains("->"))
        assertEquals("", LocalesHelper.getLocaleDisplayLanguages(""))
    }
}
