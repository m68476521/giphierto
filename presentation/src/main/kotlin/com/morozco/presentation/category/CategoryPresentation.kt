package com.morozco.presentation.category

import com.morozco.presentation.common.LoadError
import kotlinx.coroutines.flow.StateFlow

interface CategoryPresentation :
    CategoryUIActions,
    CategoryUIStateProvider

interface CategoryUIActions {
    fun navigateBack()

    /** Searches GIPHY for the topic. */
    fun openTopic(topic: CategoryTopic)

    fun retry()

    fun openSaved()
}

interface CategoryUIStateProvider {
    val uiState: StateFlow<CategoryUIState>
}

data class CategoryUIState(
    val title: String,
    /** Category GIF behind the title. Falls back to the first topic's GIF when the route didn't carry one. */
    val heroUrl: String?,
    /** GIPHY's page for the category, for the share button. */
    val shareUrl: String,
    val isLoading: Boolean = true,
    val loadError: LoadError? = null,
    val topics: List<CategoryTopic> = emptyList(),
)

/** A subcategory. [name] is for display; [query] is what Search receives. */
data class CategoryTopic(
    val name: String,
    val query: String,
    val nameEncoded: String,
    val previewUrl: String?,
)
