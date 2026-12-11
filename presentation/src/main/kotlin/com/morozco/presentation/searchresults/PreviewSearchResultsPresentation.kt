package com.morozco.presentation.searchresults

import androidx.paging.PagingData
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

/** Fixed state and results for the Search results previews. */
internal class PreviewSearchResultsPresentation(
    state: SearchResultsUIState,
    gifs: List<Image>,
) : SearchResultsPresentation {
    override val uiState: StateFlow<SearchResultsUIState> = MutableStateFlow(state)
    override val results = flowOf(PagingData.from(gifs))

    override fun navigateBack() = Unit

    override fun search(query: String) = Unit

    override fun selectMediaType(mediaType: MediaType) = Unit

    override fun selectRating(rating: Rating) = Unit

    override fun openGif(image: Image) = Unit

    override fun openSaved() = Unit

    override fun retry() = Unit
}
