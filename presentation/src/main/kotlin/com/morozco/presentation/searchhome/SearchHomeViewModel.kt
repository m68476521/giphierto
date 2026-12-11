package com.morozco.presentation.searchhome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morozco.domain.navigation.Navigator
import com.morozco.presentation.explore.ExploreCategory
import com.morozco.presentation.searchhome.domain.SearchHomeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchHomeViewModel
    @Inject
    constructor(
        private val useCase: SearchHomeUseCase,
        private val navigator: Navigator,
    ) : ViewModel(),
        SearchHomePresentation {
        private val _uiState = MutableStateFlow(SearchHomeUIState())
        override val uiState: StateFlow<SearchHomeUIState> = _uiState.asStateFlow()

        init {
            viewModelScope.launch {
                useCase.recentSearches().collect { recent ->
                    _uiState.update { it.copy(recentSearches = recent) }
                }
            }
            // Loaded once per ViewModel to stay within GIPHY's rate limits. On failure the section stays hidden.
            viewModelScope.launch {
                useCase.getTrendingSearches().onSuccess { terms ->
                    _uiState.update { it.copy(trendingSearches = terms) }
                }
            }
            viewModelScope.launch {
                useCase.getCategories().onSuccess { categories ->
                    _uiState.update { it.copy(categories = categories) }
                }
            }
        }

        override fun search(query: String) {
            val normalized = useCase.normalizeQuery(query) ?: return
            navigator.navigateToSearch(normalized)
            viewModelScope.launch { useCase.recordSearch(normalized) }
        }

        override fun removeRecentSearch(query: String) {
            viewModelScope.launch { useCase.removeRecentSearch(query) }
        }

        override fun clearRecentSearches() {
            viewModelScope.launch { useCase.clearRecentSearches() }
        }

        override fun openCategory(category: ExploreCategory) {
            navigator.navigateToSubCategories(
                subcategory = category.nameEncoded,
                name = category.name,
                heroUrl = category.previewUrl,
            )
        }

        override fun openAllCategories() {
            navigator.navigateToCategories()
        }
    }
