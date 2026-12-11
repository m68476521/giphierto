package com.morozco.presentation.saved.domain

import com.morozco.domain.repository.LocalImageRepository
import com.morozco.domain.repository.SavedGif
import com.morozco.domain.repository.SavedSort
import kotlinx.coroutines.flow.Flow

/** Data for the redesigned Saved screen. */
class SavedGifsUseCase(
    private val localImages: LocalImageRepository,
) {
    fun observe(sort: SavedSort): Flow<List<SavedGif>> = localImages.observeSaved(sort)

    suspend fun restore(saved: SavedGif) = localImages.restore(saved)

    /**
     * The GIF unsaved between two emissions, if exactly one was. Bulk removals and re-orders (a new sort) return
     * null: there's nothing single to undo.
     */
    fun removedBetween(
        previous: List<SavedGif>,
        current: List<SavedGif>,
    ): SavedGif? {
        val currentIds = current.mapTo(HashSet()) { it.image.id }
        return previous.filterNot { it.image.id in currentIds }.singleOrNull()
    }
}
