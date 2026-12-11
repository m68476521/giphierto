package com.morozco.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morozco.core.model.Rating
import com.morozco.domain.navigation.Navigator
import com.morozco.domain.settings.ThemeMode
import com.morozco.presentation.settings.domain.SettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val useCase: SettingsUseCase,
        private val navigator: Navigator,
    ) : ViewModel(),
        SettingsPresentation {
        private val _uiState = MutableStateFlow(SettingsUIState(settings = useCase.settings.value))
        override val uiState: StateFlow<SettingsUIState> = _uiState.asStateFlow()

        init {
            viewModelScope.launch {
                useCase.settings.collect { settings -> _uiState.update { it.copy(settings = settings) } }
            }
        }

        override fun navigateBack() {
            viewModelScope.launch { navigator.navigateBack() }
        }

        override fun selectTheme(mode: ThemeMode) = useCase.setThemeMode(mode)

        override fun selectRating(rating: Rating) = useCase.setRating(rating)

        override fun setAutoplay(enabled: Boolean) = useCase.setAutoplay(enabled)

        override fun setDataSaver(enabled: Boolean) = useCase.setDataSaver(enabled)

        override fun clearSearchHistory() {
            viewModelScope.launch {
                useCase.clearSearchHistory()
                _uiState.update { it.copy(historyCleared = true) }
            }
        }

        override fun dismissHistoryCleared() {
            _uiState.update { it.copy(historyCleared = false) }
        }
    }
