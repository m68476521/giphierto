package com.morozco.domain.settings

import com.morozco.core.model.Rating
import kotlinx.coroutines.flow.StateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** User preferences (Settings screen). The defaults are what a fresh install gets. */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Applied to every GIPHY request that takes a rating (trending, search, shuffle). */
    val rating: Rating = Rating.PG_13,
    /** Animate GIFs in grids; off shows stills. */
    val autoplay: Boolean = true,
    /** Show stills while on a metered (mobile) network. */
    val dataSaver: Boolean = false,
)

interface SettingsRepository {
    val settings: StateFlow<AppSettings>

    fun setThemeMode(mode: ThemeMode)

    fun setRating(rating: Rating)

    fun setAutoplay(enabled: Boolean)

    fun setDataSaver(enabled: Boolean)
}
