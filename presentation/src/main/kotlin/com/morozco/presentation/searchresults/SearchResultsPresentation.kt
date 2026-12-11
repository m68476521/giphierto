package com.morozco.presentation.searchresults

import androidx.paging.PagingData
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface SearchResultsPresentation :
    SearchResultsUIActions,
    SearchResultsUIStateProvider

interface SearchResultsUIActions {
    fun navigateBack()

    /** Replaces the results with [query] (edited in the field, or a related tag) and records it as recent. */
    fun search(query: String)

    fun selectMediaType(mediaType: MediaType)

    fun selectRating(rating: Rating)

    fun openGif(image: Image)

    fun openSaved()

    /** The results are being retried after an error: also reload the related tags if they failed with them. */
    fun retry()
}

interface SearchResultsUIStateProvider {
    val uiState: StateFlow<SearchResultsUIState>

    /** Results for the current query, media type and rating. */
    val results: Flow<PagingData<Image>>
}

data class SearchResultsUIState(
    val query: String,
    val mediaType: MediaType = MediaType.GIFS,
    // Will come from Settings once it exists; until then the choice lasts for the screen.
    val rating: Rating = Rating.PG_13,
    val relatedTags: List<String> = emptyList(),
    /** GIPHY's total match count; null until the first page arrives. */
    val totalCount: Int? = null,
)
