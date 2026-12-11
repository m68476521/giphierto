package com.morozco.presentation.settings.domain

import com.morozco.core.model.Rating
import com.morozco.domain.repository.RecentSearchRepository
import com.morozco.domain.settings.AppSettings
import com.morozco.domain.settings.SettingsRepository
import com.morozco.domain.settings.ThemeMode
import kotlinx.coroutines.flow.StateFlow

/** User preferences, for the Settings screen and for the feeds that apply the content rating. */
class SettingsUseCase(
    private val settingsRepository: SettingsRepository,
    private val recentSearches: RecentSearchRepository,
) {
    val settings: StateFlow<AppSettings> = settingsRepository.settings

    fun setThemeMode(mode: ThemeMode) = settingsRepository.setThemeMode(mode)

    fun setRating(rating: Rating) = settingsRepository.setRating(rating)

    fun setAutoplay(enabled: Boolean) = settingsRepository.setAutoplay(enabled)

    fun setDataSaver(enabled: Boolean) = settingsRepository.setDataSaver(enabled)

    suspend fun clearSearchHistory() = recentSearches.clear()
}
