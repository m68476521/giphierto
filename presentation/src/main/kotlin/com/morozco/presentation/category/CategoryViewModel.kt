package com.morozco.presentation.category

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.morozco.core.model.Screen
import com.morozco.domain.navigation.Navigator
import com.morozco.presentation.category.domain.CategoryUseCase
import com.morozco.presentation.common.LoadError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val GIPHY_CATEGORIES_URL = "https://giphy.com/categories/"

@HiltViewModel
class CategoryViewModel
    @Inject
    constructor(
        private val useCase: CategoryUseCase,
        private val navigator: Navigator,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel(),
        CategoryPresentation {
        private val route = savedStateHandle.toRoute<Screen.SubCategories>()

        private val _uiState =
            MutableStateFlow(
                CategoryUIState(
                    title =
                        route.name?.takeIf { it.isNotBlank() }
                            ?: route.subcategory.replace('-', ' ').replaceFirstChar { it.titlecase() },
                    heroUrl = route.heroUrl,
                    shareUrl = GIPHY_CATEGORIES_URL + route.subcategory,
                ),
            )
        override val uiState: StateFlow<CategoryUIState> = _uiState.asStateFlow()

        init {
            loadTopics()
        }

        override fun navigateBack() {
            viewModelScope.launch { navigator.navigateBack() }
        }

        override fun openTopic(topic: CategoryTopic) {
            navigator.navigateToSearch(topic.query)
        }

        override fun retry() {
            loadTopics()
        }

        override fun openSaved() {
            navigator.navigateToFavorites()
        }

        private fun loadTopics() {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            viewModelScope.launch {
                useCase
                    .getTopics(route.subcategory)
                    .onSuccess { topics ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                topics = topics,
                                heroUrl = it.heroUrl ?: topics.firstOrNull()?.previewUrl,
                            )
                        }
                    }.onFailure { error ->
                        _uiState.update { it.copy(isLoading = false, loadError = LoadError.from(error)) }
                    }
            }
        }
    }
