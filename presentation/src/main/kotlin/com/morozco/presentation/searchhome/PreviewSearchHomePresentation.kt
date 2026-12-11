package com.morozco.presentation.searchhome

import com.morozco.presentation.explore.ExploreCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Fixed state for the Search tab's previews. */
internal class PreviewSearchHomePresentation(
    state: SearchHomeUIState,
) : SearchHomePresentation {
    override val uiState: StateFlow<SearchHomeUIState> = MutableStateFlow(state)

    override fun updateQuery(query: String) = Unit

    override fun search(query: String) = Unit

    override fun removeRecentSearch(query: String) = Unit

    override fun clearRecentSearches() = Unit

    override fun openCategory(category: ExploreCategory) = Unit

    override fun openAllCategories() = Unit
}
