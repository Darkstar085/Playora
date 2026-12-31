package com.sipun.playora.core.theme

import androidx.compose.ui.graphics.Color
import com.sipun.playora.core.datastore.serializer.ApplicationPreferencesSerializer
import com.sipun.playora.core.model.ApplicationPreferences
import com.sipun.playora.core.model.DynamicPalette
import com.sipun.playora.core.model.ThemeConfig
import com.sipun.playora.core.ui.theme.deriveAccentRoles
import com.sipun.playora.core.ui.theme.wallpaperPalette
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class ThemePreferencesTest {

    @Test
    fun testDynamicPaletteEnumEntries() {
        assertEquals(5, DynamicPalette.entries.size)
        assertEquals(DynamicPalette.TONAL_SPOT, DynamicPalette.valueOf("TONAL_SPOT"))
        assertEquals(DynamicPalette.VIBRANT, DynamicPalette.valueOf("VIBRANT"))
        assertEquals(DynamicPalette.EXPRESSIVE, DynamicPalette.valueOf("EXPRESSIVE"))
        assertEquals(DynamicPalette.NEUTRAL, DynamicPalette.valueOf("NEUTRAL"))
        assertEquals(DynamicPalette.MONOCHROME, DynamicPalette.valueOf("MONOCHROME"))
    }

    @Test
    fun testDefaultApplicationPreferencesThemeSettings() {
        val prefs = ApplicationPreferences()
        assertEquals(ThemeConfig.SYSTEM, prefs.themeConfig)
        assertFalse(prefs.useHighContrastDarkTheme)
        assertFalse(prefs.useDynamicColors)
        assertTrue(prefs.useLiquidGlass)
        assertEquals(ApplicationPreferences.DEFAULT_GLASS_TINT, prefs.glassTint, 0.0001f)
        assertEquals(DynamicPalette.TONAL_SPOT, prefs.dynamicPalette)
        assertEquals(0xFF2196F3.toInt(), prefs.customColor)
    }

    @Test
    fun testCustomThemeAndAccentSerializationRoundTrip() = runBlocking {
        val original = ApplicationPreferences(
            themeConfig = ThemeConfig.ON,
            useHighContrastDarkTheme = true,
            useDynamicColors = false,
            useLiquidGlass = false,
            glassTint = 0.65f,
            dynamicPalette = DynamicPalette.VIBRANT,
            customColor = 0xFF42A5F5.toInt(),
        )

        val outputStream = ByteArrayOutputStream()
        ApplicationPreferencesSerializer.writeTo(original, outputStream)

        val inputStream = ByteArrayInputStream(outputStream.toByteArray())
        val deserialized = ApplicationPreferencesSerializer.readFrom(inputStream)

        assertEquals(original.themeConfig, deserialized.themeConfig)
        assertEquals(original.useHighContrastDarkTheme, deserialized.useHighContrastDarkTheme)
        assertEquals(original.useDynamicColors, deserialized.useDynamicColors)
        assertEquals(original.useLiquidGlass, deserialized.useLiquidGlass)
        assertEquals(original.glassTint, deserialized.glassTint, 0.0001f)
        assertEquals(original.dynamicPalette, deserialized.dynamicPalette)
        assertEquals(original.customColor, deserialized.customColor)
        assertEquals(original, deserialized)
    }

    @Test
    fun testLegacyPreferencesWithoutLiquidGlassKeyDefaultsToTrue() = runBlocking {
        val legacyJson = """{"themeConfig":"ON","useDynamicColors":false}"""
        val deserialized = ApplicationPreferencesSerializer.readFrom(
            ByteArrayInputStream(legacyJson.toByteArray()),
        )

        assertEquals(ThemeConfig.ON, deserialized.themeConfig)
        assertTrue(deserialized.useLiquidGlass)
        assertEquals(ApplicationPreferences.DEFAULT_GLASS_TINT, deserialized.glassTint, 0.0001f)
    }

    @Test
    fun testDeriveAccentRolesProducesDistinctRoles() {
        val presets = listOf(
            Color(0xFFE92B2B),
            Color(0xFF2196F3),
            Color(0xFF5E5CE6),
            Color(0xFFAF52DE),
            Color(0xFFFF375F),
            Color(0xFFFF9F0A),
            Color(0xFF30D158),
            Color(0xFF40C8E0),
        )
        presets.forEach { accent ->
            listOf(true, false).forEach { isDark ->
                val (secondary, tertiary) = deriveAccentRoles(accent, isDark)
                assertTrue("secondary should differ from primary", secondary != accent)
                assertTrue("tertiary should differ from primary", tertiary != accent)
                assertTrue("tertiary should differ from secondary", tertiary != secondary)
            }
        }
    }

    @Test
    fun testWallpaperPaletteGeneration() {
        val seed = Color(0xFFE92B2B)

        DynamicPalette.entries.forEach { style ->
            val darkPalette = wallpaperPalette(seed = seed, style = style, darkTheme = true)
            assertNotNull(darkPalette.primary)
            assertNotNull(darkPalette.secondary)
            assertNotNull(darkPalette.tertiary)
            assertNotNull(darkPalette.container)

            val lightPalette = wallpaperPalette(seed = seed, style = style, darkTheme = false)
            assertNotNull(lightPalette.primary)
            assertNotNull(lightPalette.secondary)
            assertNotNull(lightPalette.tertiary)
            assertNotNull(lightPalette.container)
        }
    }

    @Test
    fun testSolidAccentColorHsvGeneration() {
        val hue = 210f
        val color = Color.hsv(hue, 0.78f, 0.92f)
        assertNotNull(color)
        assertTrue(color.red in 0f..1f)
        assertTrue(color.green in 0f..1f)
        assertTrue(color.blue in 0f..1f)
    }
}
