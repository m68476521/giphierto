package com.morozco.domain.repository

import com.morozco.core.model.Image
import kotlinx.coroutines.flow.Flow

interface LocalImageRepository {
    fun getAll(): Flow<List<Image>>

    /** Saved GIFs in [sort] order, with when each was saved. */
    fun observeSaved(sort: SavedSort): Flow<List<SavedGif>>

    /** Re-saves a removed GIF with its original save time (undo), so it returns to its place. */
    suspend fun restore(saved: SavedGif)

    suspend fun insert(image: Image)

    suspend fun deleteById(id: String)

    suspend fun imageById(id: String): Image?
}
