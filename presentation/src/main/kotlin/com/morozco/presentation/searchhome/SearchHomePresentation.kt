package com.morozco.presentation.searchhome

import com.morozco.presentation.explore.ExploreCategory
import kotlinx.coroutines.flow.StateFlow

interface SearchHomePresentation :
    SearchHomeUIActions,
    SearchHomeUIStateProvider

interface SearchHomeUIActions {
    /** The field's text changed. Autocomplete follows it (debounced) from two characters on. */
    fun updateQuery(query: String)

    /** Opens results for [query] (typed, a recent search or a trending chip) and records it as recent. */
    fun search(query: String)

    fun removeRecentSearch(query: String)

    fun clearRecentSearches()

    fun openCategory(category: ExploreCategory)

    fun openAllCategories()
}

interface SearchHomeUIStateProvider {
    val uiState: StateFlow<SearchHomeUIState>
}

/**
 * Idle sections are hidden while their list is empty, including when their request failed. Once
 * [showSuggestions] is true the screen swaps them for [suggestions] and [relatedTags].
 */
data class SearchHomeUIState(
    /** Normalized text in the field ("" when blank). */
    val query: String = "",
    val showSuggestions: Boolean = false,
    val suggestions: List<String> = emptyList(),
    val relatedTags: List<String> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val trendingSearches: List<String> = emptyList(),
    val categories: List<ExploreCategory> = emptyList(),
)
