package com.morozco.data.settings

import com.morozco.core.model.Rating
import com.morozco.domain.settings.AppSettings
import com.morozco.domain.settings.SettingsRepository
import com.morozco.domain.settings.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Settings read once from [store] and kept in memory; every change is written through. Unknown stored values
 * (an enum renamed in a later version) fall back to the defaults.
 */
class DefaultSettingsRepository(
    private val store: SettingsStore,
) : SettingsRepository {
    private val _settings = MutableStateFlow(read())
    override val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) {
        store.putString(KEY_THEME, mode.name)
        _settings.update { it.copy(themeMode = mode) }
    }

    override fun setRating(rating: Rating) {
        store.putString(KEY_RATING, rating.name)
        _settings.update { it.copy(rating = rating) }
    }

    override fun setAutoplay(enabled: Boolean) {
        store.putBoolean(KEY_AUTOPLAY, enabled)
        _settings.update { it.copy(autoplay = enabled) }
    }

    override fun setDataSaver(enabled: Boolean) {
        store.putBoolean(KEY_DATA_SAVER, enabled)
        _settings.update { it.copy(dataSaver = enabled) }
    }

    private fun read(): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            themeMode = store.getString(KEY_THEME).toEnumOrNull<ThemeMode>() ?: defaults.themeMode,
            rating = store.getString(KEY_RATING).toEnumOrNull<Rating>() ?: defaults.rating,
            autoplay = store.getBoolean(KEY_AUTOPLAY) ?: defaults.autoplay,
            dataSaver = store.getBoolean(KEY_DATA_SAVER) ?: defaults.dataSaver,
        )
    }

    private inline fun <reified T : Enum<T>> String?.toEnumOrNull(): T? =
        this?.let { name -> enumValues<T>().firstOrNull { it.name == name } }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_RATING = "content_rating"
        const val KEY_AUTOPLAY = "autoplay"
        const val KEY_DATA_SAVER = "data_saver"
    }
}
