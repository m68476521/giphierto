package com.morozco.data.settings

import com.morozco.core.model.Rating
import com.morozco.domain.settings.AppSettings
import com.morozco.domain.settings.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DefaultSettingsRepositoryTest {
    private class FakeStore : SettingsStore {
        val strings = mutableMapOf<String, String>()
        val booleans = mutableMapOf<String, Boolean>()

        override fun getString(key: String): String? = strings[key]

        override fun putString(
            key: String,
            value: String,
        ) {
            strings[key] = value
        }

        override fun getBoolean(key: String): Boolean? = booleans[key]

        override fun putBoolean(
            key: String,
            value: Boolean,
        ) {
            booleans[key] = value
        }
    }

    @Test
    fun aFreshInstallGetsTheDefaults() {
        assertEquals(AppSettings(), DefaultSettingsRepository(FakeStore()).settings.value)
    }

    @Test
    fun changesAreWrittenThroughAndSurviveARestart() {
        val store = FakeStore()
        val repository = DefaultSettingsRepository(store)

        repository.setThemeMode(ThemeMode.DARK)
        repository.setRating(Rating.G)
        repository.setAutoplay(false)
        repository.setDataSaver(true)

        val expected = AppSettings(themeMode = ThemeMode.DARK, rating = Rating.G, autoplay = false, dataSaver = true)
        assertEquals(expected, repository.settings.value)
        assertEquals(expected, DefaultSettingsRepository(store).settings.value)
    }

    @Test
    fun unknownStoredValuesFallBackToTheDefaults() {
        val store = FakeStore().apply { strings += mapOf("theme_mode" to "SEPIA", "content_rating" to "NC_17") }

        val settings = DefaultSettingsRepository(store).settings.value

        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
        assertEquals(Rating.PG_13, settings.rating)
        assertFalse(settings.dataSaver)
    }
}
