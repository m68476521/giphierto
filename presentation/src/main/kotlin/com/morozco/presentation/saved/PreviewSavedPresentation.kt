package com.morozco.presentation.saved

import com.morozco.core.model.Image
import com.morozco.domain.repository.SavedSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Fixed state for the Saved previews. */
internal class PreviewSavedPresentation(
    state: SavedUIState,
) : SavedPresentation {
    override val uiState: StateFlow<SavedUIState> = MutableStateFlow(state)

    override fun selectSort(sort: SavedSort) = Unit

    override fun openGif(image: Image) = Unit

    override fun undoRemove() = Unit

    override fun dismissRemoved() = Unit

    override fun browseTrending() = Unit
}
