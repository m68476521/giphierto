package com.morozco.presentation.searchhome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morozco.domain.navigation.Navigator
import com.morozco.presentation.explore.ExploreCategory
import com.morozco.presentation.searchhome.domain.SearchHomeUseCase
import com.morozco.presentation.searchhome.domain.SearchSuggestions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val SUGGESTION_DEBOUNCE_MS = 300L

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

        private val queryInput = MutableStateFlow("")

        init {
            observeQuery()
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

        override fun updateQuery(query: String) {
            queryInput.value = query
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

        // The mode switch (idle ↔ suggestions) is immediate; fetching waits for a 300ms pause in typing, and a newer
        // query cancels an older request still in flight.
        @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
        private fun observeQuery() {
            viewModelScope.launch {
                queryInput
                    .map { useCase.normalizeQuery(it).orEmpty() }
                    .distinctUntilChanged()
                    .onEach { query ->
                        _uiState.update { it.copy(query = query, showSuggestions = useCase.wantsSuggestions(query)) }
                    }.debounce { query -> if (useCase.wantsSuggestions(query)) SUGGESTION_DEBOUNCE_MS else 0L }
                    .mapLatest { query ->
                        if (useCase.wantsSuggestions(query)) useCase.getSuggestions(query) else SearchSuggestions()
                    }.collect { result ->
                        _uiState.update {
                            it.copy(suggestions = result.suggestions, relatedTags = result.relatedTags)
                        }
                    }
            }
        }
    }
