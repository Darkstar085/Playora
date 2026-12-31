package com.sipun.playora.core.common.extensions

import org.junit.Assert.assertEquals
import org.junit.Test

class ContextHelpersTest {

    @Test
    fun sanitizeSubtitleCacheFileNameStripsDirectoriesAndFallbacks() {
        assertEquals("movie.en.srt", sanitizeSubtitleCacheFileName("../../cache/movie.en.srt"))
        assertEquals("sub.vtt", sanitizeSubtitleCacheFileName("C:\\temp\\sub.vtt"))
        assertEquals("subtitle.srt", sanitizeSubtitleCacheFileName(""))
        assertEquals("subtitle.srt", sanitizeSubtitleCacheFileName(".."))
        assertEquals("subtitle.srt", sanitizeSubtitleCacheFileName("."))
        assertEquals("episode_01.ass", sanitizeSubtitleCacheFileName("episode_01.ass"))
    }
}
