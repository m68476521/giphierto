package com.morozco.presentation.settings

import com.morozco.core.model.Rating
import com.morozco.domain.settings.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Fixed state for the Settings previews. */
internal class PreviewSettingsPresentation(
    state: SettingsUIState = SettingsUIState(),
) : SettingsPresentation {
    override val uiState: StateFlow<SettingsUIState> = MutableStateFlow(state)

    override fun navigateBack() = Unit

    override fun selectTheme(mode: ThemeMode) = Unit

    override fun selectRating(rating: Rating) = Unit

    override fun setAutoplay(enabled: Boolean) = Unit

    override fun setDataSaver(enabled: Boolean) = Unit

    override fun clearSearchHistory() = Unit

    override fun dismissHistoryCleared() = Unit
}
