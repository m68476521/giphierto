package com.morozco.presentation.explore

import com.morozco.presentation.common.LoadError
import kotlinx.coroutines.flow.StateFlow

interface ExplorePresentation :
    ExploreUIActions,
    ExploreUIStateProvider

interface ExploreUIActions {
    fun openCategory(category: ExploreCategory)

    /** "Surprise me": opens a random GIF in Detail. */
    fun shuffle()

    fun dismissShuffleError()

    fun retry()

    fun openSaved()
}

interface ExploreUIStateProvider {
    val uiState: StateFlow<ExploreUIState>
}

data class ExploreUIState(
    val isLoading: Boolean = true,
    val loadError: LoadError? = null,
    /** Hero card; the first category GIPHY returns. */
    val featured: ExploreCategory? = null,
    val categories: List<ExploreCategory> = emptyList(),
    val isShuffling: Boolean = false,
    val shuffleFailed: Boolean = false,
)

/** A GIPHY category as Explore shows it. [nameEncoded] is what the subcategories route expects. */
data class ExploreCategory(
    val name: String,
    val nameEncoded: String,
    val topicCount: Int,
    val previewUrl: String?,
)
