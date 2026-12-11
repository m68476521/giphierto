package com.morozco.presentation.saved.domain

import com.morozco.core.model.Image
import com.morozco.domain.repository.LocalImageRepository
import com.morozco.domain.repository.SavedGif
import com.morozco.domain.repository.SavedSort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SavedGifsUseCaseTest {
    private class FakeLocalImageRepository : LocalImageRepository {
        val observedSorts = mutableListOf<SavedSort>()
        val restored = mutableListOf<SavedGif>()

        override fun observeSaved(sort: SavedSort): Flow<List<SavedGif>> {
            observedSorts += sort
            return flowOf(listOf(saved("1")))
        }

        override suspend fun restore(saved: SavedGif) {
            restored += saved
        }

        override fun getAll(): Flow<List<Image>> = error("unused")

        override suspend fun insert(image: Image) = error("unused")

        override suspend fun deleteById(id: String) = error("unused")

        override suspend fun imageById(id: String): Image? = error("unused")
    }

    private companion object {
        fun saved(
            id: String,
            savedAt: Long = 0,
        ) = SavedGif(Image(type = "", id = id, url = "", title = id), savedAt)
    }

    private val useCase = SavedGifsUseCase(FakeLocalImageRepository())

    @Test
    fun aSingleMissingGifIsTheRemovedOne() {
        val removed = saved("2", savedAt = 42)

        assertEquals(
            removed,
            useCase.removedBetween(listOf(saved("1"), removed, saved("3")), listOf(saved("1"), saved("3"))),
        )
    }

    @Test
    fun reorderingIsNotARemoval() {
        assertNull(useCase.removedBetween(listOf(saved("1"), saved("2")), listOf(saved("2"), saved("1"))))
    }

    @Test
    fun additionsAreNotRemovals() {
        assertNull(useCase.removedBetween(listOf(saved("1")), listOf(saved("2"), saved("1"))))
    }

    @Test
    fun bulkRemovalsOfferNoUndo() {
        assertNull(useCase.removedBetween(listOf(saved("1"), saved("2"), saved("3")), listOf(saved("3"))))
    }

    @Test
    fun observeAndRestoreGoThroughTheRepository() =
        runBlocking {
            val repository = FakeLocalImageRepository()
            val useCase = SavedGifsUseCase(repository)

            useCase.observe(SavedSort.TITLE).first()
            useCase.restore(saved("9", savedAt = 7))

            assertEquals(listOf(SavedSort.TITLE), repository.observedSorts)
            assertEquals(listOf(saved("9", savedAt = 7)), repository.restored)
        }
}
