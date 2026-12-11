package com.morozco.presentation.saved

import com.morozco.core.model.Image
import com.morozco.domain.repository.SavedGif
import com.morozco.domain.repository.SavedSort
import kotlinx.coroutines.flow.StateFlow

interface SavedPresentation :
    SavedUIActions,
    SavedUIStateProvider

interface SavedUIActions {
    fun selectSort(sort: SavedSort)

    fun openGif(image: Image)

    /** Puts [SavedUIState.recentlyRemoved] back where it was. */
    fun undoRemove()

    /** The undo offer expired or was dismissed. */
    fun dismissRemoved()

    /** Empty state's way forward. */
    fun browseTrending()
}

interface SavedUIStateProvider {
    val uiState: StateFlow<SavedUIState>
}

data class SavedUIState(
    val isLoading: Boolean = true,
    val sort: SavedSort = SavedSort.RECENT,
    val gifs: List<Image> = emptyList(),
    /** A GIF that was just unsaved (from the quick preview, or from Detail): offered for undo. */
    val recentlyRemoved: SavedGif? = null,
)
