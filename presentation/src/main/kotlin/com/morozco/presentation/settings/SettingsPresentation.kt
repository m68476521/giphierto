package com.morozco.presentation.settings

import com.morozco.core.model.Rating
import com.morozco.domain.settings.AppSettings
import com.morozco.domain.settings.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface SettingsPresentation :
    SettingsUIActions,
    SettingsUIStateProvider

interface SettingsUIActions {
    fun navigateBack()

    fun selectTheme(mode: ThemeMode)

    fun selectRating(rating: Rating)

    fun setAutoplay(enabled: Boolean)

    fun setDataSaver(enabled: Boolean)

    fun clearSearchHistory()

    /** The "history cleared" confirmation was shown. */
    fun dismissHistoryCleared()
}

interface SettingsUIStateProvider {
    val uiState: StateFlow<SettingsUIState>
}

data class SettingsUIState(
    val settings: AppSettings = AppSettings(),
    val historyCleared: Boolean = false,
)
