package com.sipun.playora.settings.utils

import com.sipun.playora.core.common.Logger
import java.util.Locale

object LocalesHelper {

    fun getAvailableLocales(): List<Pair<String, String>> = try {
        Locale.getAvailableLocales().mapNotNull { locale ->
            val key = runCatching { locale.isO3Language }.getOrNull()?.trim().orEmpty()
            val language = locale.displayLanguage.trim()
            if (key.isBlank() || language.isBlank()) {
                null
            } else {
                Pair(
                    first = language,
                    second = key,
                )
            }
        }.distinctBy { it.second }.sortedBy { it.first }
    } catch (e: Exception) {
        Logger.logError("LocalesHelper", "Failed to load locales: ${e.message}")
        listOf()
    }

    fun getLocaleDisplayLanguage(key: String): String {
        if (key.isBlank()) return ""
        return try {
            Locale.getAvailableLocales().firstOrNull { it.isO3Language == key }?.displayLanguage.orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    fun parseLanguageList(raw: String): List<String> =
        raw.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

    fun getLocaleDisplayLanguages(raw: String): String {
        val codes = parseLanguageList(raw)
        if (codes.isEmpty()) return ""
        return codes.joinToString(" -> ") { code ->
            getLocaleDisplayLanguage(code).ifBlank { code }
        }
    }
}
