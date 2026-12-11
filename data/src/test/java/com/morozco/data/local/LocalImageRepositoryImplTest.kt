package com.morozco.data.local

import com.morozco.core.model.Image
import com.morozco.core.model.ImageData
import com.morozco.core.model.ImageOriginal
import com.morozco.core.model.SubImage
import com.morozco.data.local.entities.ImageEntity
import com.morozco.domain.repository.SavedGif
import com.morozco.domain.repository.SavedSort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalImageRepositoryImplTest {
    private class FakeDao(
        private val stored: List<ImageEntity> = emptyList(),
    ) : ImageDao {
        val inserted = mutableListOf<ImageEntity>()
        val observed = mutableListOf<String>()

        override fun getAll(): Flow<List<ImageEntity>> = flowOf(stored)

        override fun observeNewestFirst(): Flow<List<ImageEntity>> {
            observed += "newest"
            return flowOf(stored)
        }

        override fun observeOldestFirst(): Flow<List<ImageEntity>> {
            observed += "oldest"
            return flowOf(stored)
        }

        override fun observeByTitle(): Flow<List<ImageEntity>> {
            observed += "title"
            return flowOf(stored)
        }

        override suspend fun deleteAll() = Unit

        override suspend fun deleteById(id: String) = Unit

        override suspend fun imageById(id: String): ImageEntity? = null

        override suspend fun insert(image: ImageEntity): Long {
            inserted += image
            return 1
        }
    }

    private val apiGif =
        Image(
            type = "gif",
            id = "abc",
            url = "https://giphy.com/gifs/abc",
            title = "Cat",
            rating = "pg",
            images =
                SubImage(
                    original = ImageOriginal(url = "https://media/abc.gif", width = "480", height = "270"),
                    fixedHeightDownsampled = ImageData(url = "https://media/abc-200.gif"),
                    fixedWidth = ImageData(url = "https://media/abc-w.gif", width = "200", height = "113"),
                ),
        )

    @Test
    fun savingStampsTheTimeAndKeepsRatingAndGridSize() =
        runBlocking {
            val dao = FakeDao()

            LocalImageRepositoryImpl(dao, clock = { 1000L }).insert(apiGif)

            val entity = dao.inserted.single()
            assertEquals(1000L, entity.savedAt)
            assertEquals("pg", entity.rating)
            assertEquals("200" to "113", entity.width to entity.height)
            assertEquals("https://media/abc-200.gif", entity.fixedHeightDownsampled)
        }

    @Test
    fun restoringKeepsTheOriginalSaveTime() =
        runBlocking {
            val dao = FakeDao()

            LocalImageRepositoryImpl(dao, clock = { 1000L }).restore(SavedGif(apiGif, savedAt = 7L))

            assertEquals(7L, dao.inserted.single().savedAt)
        }

    @Test
    fun eachSortReadsItsQuery() =
        runBlocking {
            val dao = FakeDao()
            val repository = LocalImageRepositoryImpl(dao)

            SavedSort.entries.forEach { repository.observeSaved(it).first() }

            assertEquals(listOf("newest", "oldest", "title"), dao.observed)
        }

    @Test
    fun storedGifsComeBackSizedAndMarkedAsStoredCopies() =
        runBlocking {
            val entity =
                ImageEntity(
                    uid = "abc",
                    originalUrl = "https://media/abc.gif",
                    fixedHeightDownsampled = "https://media/abc-200.gif",
                    title = "Cat",
                    savedAt = 5L,
                    rating = "pg",
                    width = "200",
                    height = "113",
                )

            val saved =
                LocalImageRepositoryImpl(
                    FakeDao(listOf(entity)),
                ).observeSaved(SavedSort.RECENT).first().single()

            assertEquals(5L, saved.savedAt)
            assertEquals("", saved.image.type)
            assertEquals("pg", saved.image.rating)
            assertEquals(
                "200",
                saved.image.images
                    ?.fixedWidth
                    ?.width,
            )
            assertNull(
                saved.image.images
                    ?.fixedWidth
                    ?.url,
            )
        }

    @Test
    fun rowsSavedBeforeV3HaveNoSize() =
        runBlocking {
            val entity = ImageEntity(uid = "old", originalUrl = "o", fixedHeightDownsampled = "f", title = "Old")

            val image =
                LocalImageRepositoryImpl(
                    FakeDao(listOf(entity)),
                ).observeSaved(SavedSort.RECENT).first().single().image

            assertNull(image.images?.fixedWidth)
            assertNull(image.rating)
        }
}
