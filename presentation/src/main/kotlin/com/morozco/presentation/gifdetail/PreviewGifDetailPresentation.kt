package com.morozco.presentation.gifdetail

import com.morozco.core.model.Image
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Fixed state for the GIF Detail previews. */
internal class PreviewGifDetailPresentation(
    state: GifDetailUIState,
) : GifDetailPresentation {
    override val uiState: StateFlow<GifDetailUIState> = MutableStateFlow(state)

    override fun navigateBack() = Unit

    override fun toggleSaved() = Unit

    override fun openGif(image: Image) = Unit

    override fun searchTag(tag: String) = Unit
}
