package com.morozco.presentation.home

import androidx.paging.PagingData
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface HomePresentation :
    HomeUIActions,
    HomeUIStateProvider

interface HomeUIActions {
    fun selectMediaType(mediaType: MediaType)

    fun selectRating(rating: Rating)

    fun openTrendingSearch(term: String)

    fun openGif(image: Image)

    fun openSaved()

    /** The feed is being retried after an error: also reload anything else that failed with it. */
    fun retry()
}

interface HomeUIStateProvider {
    val uiState: StateFlow<HomeUIState>

    /** Trending feed for the current [HomeUIState.mediaType] and [HomeUIState.rating]. */
    val trendingGifs: Flow<PagingData<Image>>
}

data class HomeUIState(
    val mediaType: MediaType = MediaType.GIFS,
    // Will come from Settings once it exists; until then the choice lasts for the session.
    val rating: Rating = Rating.PG_13,
    val trendingSearches: List<String> = emptyList(),
)
