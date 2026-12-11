package com.morozco.presentation.gifdetail

import com.morozco.core.model.Image
import kotlinx.coroutines.flow.StateFlow

interface GifDetailPresentation :
    GifDetailUIActions,
    GifDetailUIStateProvider

interface GifDetailUIActions {
    fun navigateBack()

    fun toggleSaved()

    /** Opens a "More like this" GIF in its own Detail. */
    fun openGif(image: Image)

    fun searchTag(tag: String)
}

interface GifDetailUIStateProvider {
    val uiState: StateFlow<GifDetailUIState>
}

data class GifDetailUIState(
    /** The route's GIF, replaced by a fresh copy from GIPHY when the route's lacked metadata (saved favorites). */
    val image: Image,
    val isSaved: Boolean = false,
    /** Search terms about the GIF (GIPHY doesn't return a GIF's own tags). Hidden while empty. */
    val tags: List<String> = emptyList(),
    val related: List<Image> = emptyList(),
    val isLoadingRelated: Boolean = true,
)
