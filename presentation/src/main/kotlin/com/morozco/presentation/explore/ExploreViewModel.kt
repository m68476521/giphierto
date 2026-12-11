package com.morozco.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morozco.domain.navigation.Navigator
import com.morozco.presentation.common.LoadError
import com.morozco.presentation.explore.domain.ExploreUseCase
import com.morozco.presentation.settings.domain.SettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel
    @Inject
    constructor(
        private val useCase: ExploreUseCase,
        private val settings: SettingsUseCase,
        private val navigator: Navigator,
    ) : ViewModel(),
        ExplorePresentation {
        private val _uiState = MutableStateFlow(ExploreUIState())
        override val uiState: StateFlow<ExploreUIState> = _uiState.asStateFlow()

        init {
            loadCategories()
        }

        override fun openCategory(category: ExploreCategory) {
            navigator.navigateToSubCategories(
                subcategory = category.nameEncoded,
                name = category.name,
                heroUrl = category.previewUrl,
            )
        }

        override fun shuffle() {
            if (_uiState.value.isShuffling) return
            _uiState.update { it.copy(isShuffling = true, shuffleFailed = false) }
            viewModelScope.launch {
                useCase
                    .getRandomGif(rating = settings.settings.value.rating)
                    .onSuccess { image ->
                        _uiState.update { it.copy(isShuffling = false) }
                        navigator.navigateToDetails(image)
                    }.onFailure {
                        _uiState.update { it.copy(isShuffling = false, shuffleFailed = true) }
                    }
            }
        }

        override fun dismissShuffleError() {
            _uiState.update { it.copy(shuffleFailed = false) }
        }

        override fun retry() {
            loadCategories()
        }

        override fun openSaved() {
            navigator.navigateToFavorites()
        }

        // Categories rarely change, so they're loaded once per ViewModel (and on retry) to stay within
        // GIPHY's rate limits.
        private fun loadCategories() {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            viewModelScope.launch {
                useCase
                    .getCategories()
                    .onSuccess { categories ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                featured = categories.firstOrNull(),
                                categories = categories.drop(1),
                            )
                        }
                    }.onFailure { error ->
                        _uiState.update { it.copy(isLoading = false, loadError = LoadError.from(error)) }
                    }
            }
        }
    }
