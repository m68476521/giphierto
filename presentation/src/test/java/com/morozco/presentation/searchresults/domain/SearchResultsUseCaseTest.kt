package com.morozco.presentation.searchresults.domain

import androidx.paging.PagingSource
import com.m68476521.networking.request.ImageResponse
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.domain.giftevents.SearchRepository
import com.morozco.domain.repository.RecentSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchResultsUseCaseTest {
    private class FakeSearchRepository(
        private val related: Result<List<String>> = Result.success(emptyList()),
    ) : SearchRepository {
        val pagingCalls = mutableListOf<Triple<String, MediaType, Rating>>()

        override fun searchPagingSource(
            query: String,
            mediaType: MediaType,
            rating: Rating,
            onTotalCount: (Int) -> Unit,
        ): PagingSource<Int, Image> {
            pagingCalls += Triple(query, mediaType, rating)
            onTotalCount(42)
            return object : PagingSource<Int, Image>() {
                override fun getRefreshKey(state: androidx.paging.PagingState<Int, Image>): Int? = null

                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Image> = error("unused")
            }
        }

        override suspend fun getRelatedTags(
            term: String,
            limit: Int,
        ): Result<List<String>> = related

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

    private class FakeRecentSearchRepository : RecentSearchRepository {
        val added = mutableListOf<String>()

        override fun observe(limit: Int): Flow<List<String>> = emptyFlow()

        override suspend fun add(query: String) {
            added += query
        }

        override suspend fun remove(query: String) = Unit

        override suspend fun clear() = Unit
    }

    @Test
    fun relatedTagsAreTidiedDeduplicatedAndSkipTheQuery() =
        runBlocking {
            val repository =
                FakeSearchRepository(Result.success(listOf("Cat Dance", "kitten", " ", "Kitten", "party  time")))

            val tags = SearchResultsUseCase(repository, FakeRecentSearchRepository()).getRelatedTags("cat dance")

            assertEquals(listOf("kitten", "party time"), tags.getOrThrow())
        }

    @Test
    fun relatedTagsFailureIsReported() =
        runBlocking {
            val repository = FakeSearchRepository(Result.failure(IllegalStateException("boom")))

            assertTrue(SearchResultsUseCase(repository, FakeRecentSearchRepository()).getRelatedTags("cat").isFailure)
        }

    @Test
    fun resultsUseTheRequestedMediaTypeAndRatingAndReportTheTotal() {
        val repository = FakeSearchRepository()
        var total: Int? = null

        SearchResultsUseCase(repository, FakeRecentSearchRepository())
            .resultsPagingSource("cat", MediaType.STICKERS, Rating.G) { total = it }

        assertEquals(listOf(Triple("cat", MediaType.STICKERS, Rating.G)), repository.pagingCalls)
        assertEquals(42, total)
    }

    @Test
    fun searchesAreRecorded() =
        runBlocking {
            val recent = FakeRecentSearchRepository()

            SearchResultsUseCase(FakeSearchRepository(), recent).recordSearch("cat")

            assertEquals(listOf("cat"), recent.added)
        }
}
