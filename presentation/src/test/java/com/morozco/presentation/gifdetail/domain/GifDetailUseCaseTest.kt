package com.morozco.presentation.gifdetail.domain

import androidx.paging.PagingSource
import com.m68476521.networking.request.CategoryData
import com.m68476521.networking.request.ImageResponse
import com.m68476521.networking.request.RelatedData
import com.morozco.core.model.Data
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Pagination
import com.morozco.core.model.Rating
import com.morozco.domain.giftevents.HomeRepository
import com.morozco.domain.giftevents.SearchRepository
import com.morozco.domain.repository.LocalImageRepository
import com.morozco.domain.repository.SavedGif
import com.morozco.domain.repository.SavedSort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GifDetailUseCaseTest {
    private class FakeHomeRepository(
        private val related: Result<RelatedData> = Result.success(RelatedData(Pagination(count = 0), emptyList())),
    ) : HomeRepository {
        override suspend fun getRelated(
            giftId: String,
            limit: Int,
        ): Result<RelatedData> = related

        override suspend fun getGif(id: String): Result<Image> = Result.success(gif(id, rating = "g"))

        override suspend fun getTrendingSearches(): Result<List<String>> = error("unused")

        override fun trendingPagingSource(
            mediaType: MediaType,
            rating: Rating,
        ): PagingSource<Int, Image> = error("unused")

        override suspend fun getTrending(
            type: String,
            pagination: Int,
            limit: Int,
        ): Result<ImageResponse> = error("unused")

        override fun pagingSourceForTrending(
            type: String,
            pagination: Int,
            limit: Int,
        ): PagingSource<Int, Image> = error("unused")

        override suspend fun getCategories(): Result<CategoryData> = error("unused")

        override fun pagingSourceForCategories(): PagingSource<Int, Data> = error("unused")
    }

    private class FakeSearchRepository(
        private val related: Result<List<String>> = Result.success(emptyList()),
    ) : SearchRepository {
        val relatedTerms = mutableListOf<String>()

        override suspend fun getRelatedTags(
            term: String,
            limit: Int,
        ): Result<List<String>> {
            relatedTerms += term
            return related
        }

        override fun searchPagingSource(
            query: String,
            mediaType: MediaType,
            rating: Rating,
            onTotalCount: (Int) -> Unit,
        ): PagingSource<Int, Image> = error("unused")

        override suspend fun getSearchSuggestions(
            query: String,
            limit: Int,
        ): Result<List<String>> = error("unused")

        override suspend fun search2(
            search: String,
            rating: String,
            offset: Int,
            limit: Int,
        ): Result<ImageResponse> = error("unused")

        override fun pagingSourceForSearch(
            search: String,
            offset: Int,
            pagination: Int,
            limit: Int,
        ): PagingSource<Int, Image> = error("unused")
    }

    private class FakeLocalImageRepository : LocalImageRepository {
        val saved = MutableStateFlow<List<Image>>(emptyList())

        override fun getAll(): Flow<List<Image>> = saved

        override suspend fun insert(image: Image) {
            saved.value += image
        }

        override suspend fun deleteById(id: String) {
            saved.value = saved.value.filterNot { it.id == id }
        }

        override suspend fun imageById(id: String): Image? = saved.value.firstOrNull { it.id == id }

        override fun observeSaved(sort: SavedSort): Flow<List<SavedGif>> = error("unused")

        override suspend fun restore(saved: SavedGif) = error("unused")
    }

    private companion object {
        fun gif(
            id: String,
            title: String = "",
            rating: String? = null,
        ) = Image(type = "gif", id = id, url = "", title = title, rating = rating)
    }

    private fun useCase(
        home: FakeHomeRepository = FakeHomeRepository(),
        search: FakeSearchRepository = FakeSearchRepository(),
        local: FakeLocalImageRepository = FakeLocalImageRepository(),
    ) = GifDetailUseCase(home, search, local)

    @Test
    fun theTitleSuffixIsDroppedFromTheSubject() {
        val useCase = useCase()

        assertEquals("dance cat", useCase.subjectOf("Dance Cat GIF by Respective"))
        assertEquals("wow", useCase.subjectOf("Wow Sticker"))
        assertEquals("happy friday", useCase.subjectOf("Happy  Friday"))
        assertNull(useCase.subjectOf("GIF"))
        assertNull(useCase.subjectOf("GIF by Mashable"))
    }

    @Test
    fun tagsAreTheSubjectThenRelatedTags() =
        runBlocking {
            val search = FakeSearchRepository(Result.success(listOf("Cat", "dance cat", "vibing")))

            val tags = useCase(search = search).getTags(gif("1", title = "Dance Cat GIF by Respective")).getOrThrow()

            assertEquals(listOf("dance cat", "cat", "vibing"), tags)
            assertEquals(listOf("dance cat"), search.relatedTerms)
        }

    @Test
    fun noSubjectMeansNoTagsAndNoRequest() =
        runBlocking {
            val search = FakeSearchRepository()

            assertEquals(emptyList<String>(), useCase(search = search).getTags(gif("1")).getOrThrow())
            assertTrue(search.relatedTerms.isEmpty())
        }

    @Test
    fun relatedSkipsTheGifItselfAndRepeats() =
        runBlocking {
            val related = listOf(gif("1"), gif("2"), gif("2"), gif("3"))
            val home = FakeHomeRepository(Result.success(RelatedData(Pagination(count = 4), related)))

            val ids = useCase(home = home).getRelated(gif("1")).getOrThrow().map { it.id }

            assertEquals(listOf("2", "3"), ids)
        }

    @Test
    fun savedCopiesAndGifsWithoutARatingAreRefreshed() {
        val useCase = useCase()

        assertTrue(useCase.needsRefresh(gif("1")))
        assertFalse(useCase.needsRefresh(gif("1", rating = "g")))
        // A saved copy has a rating now but still no creator or page URL.
        assertTrue(useCase.needsRefresh(gif("1", rating = "g").copy(type = "")))
    }

    @Test
    fun savingAndUnsavingIsObserved() =
        runBlocking {
            val useCase = useCase()

            useCase.setSaved(gif("1"), saved = true)
            assertTrue(useCase.isSaved("1").first())

            useCase.setSaved(gif("1"), saved = false)
            assertFalse(useCase.isSaved("1").first())
        }
}
