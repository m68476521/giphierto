package com.morozco.presentation.searchhome

import com.morozco.presentation.explore.ExploreCategory
import kotlinx.coroutines.flow.StateFlow

interface SearchHomePresentation :
    SearchHomeUIActions,
    SearchHomeUIStateProvider

interface SearchHomeUIActions {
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

/** Each section is hidden while its list is empty, including when its request failed. */
data class SearchHomeUIState(
    val recentSearches: List<String> = emptyList(),
    val trendingSearches: List<String> = emptyList(),
    val categories: List<ExploreCategory> = emptyList(),
)
