package com.morozco.data

import androidx.paging.PagingSource
import com.m68476521.networking.MainAPIInterface
import com.m68476521.networking.request.CategoryData
import com.m68476521.networking.request.ImageResponse
import com.m68476521.networking.request.NetworkResult
import com.m68476521.networking.request.RandomGifResponse
import com.m68476521.networking.request.RelatedData
import com.m68476521.networking.request.SubCategoryDataResponse
import com.m68476521.networking.request.TagsResponse
import com.m68476521.networking.request.TrendingSearchesResponse
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Pagination
import com.morozco.core.model.Rating
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import java.io.IOException

class SearchResultsPagingSourceTest {
    private class FakeApi(
        private val search: NetworkResult<ImageResponse>,
    ) : MainAPIInterface {
        val searchCalls = mutableListOf<List<Any>>()

        override suspend fun search2(
            search: String,
            rating: String,
            offset: Int,
            limit: Int,
            type: String,
        ): NetworkResult<ImageResponse> {
            searchCalls += listOf(search, rating, offset, limit, type)
            return this.search
        }

        override suspend fun getTrending(
            rating: String,
            type: String,
            offset: Int,
            limit: Int,
        ): NetworkResult<ImageResponse> = error("unused")

        override suspend fun getTrendingSearches(): NetworkResult<TrendingSearchesResponse> = error("unused")

        override suspend fun getCategories(): NetworkResult<CategoryData> = error("unused")

        override suspend fun getGif(gifId: String): NetworkResult<RandomGifResponse> = error("unused")

        override suspend fun getRandom(
            rating: String,
            type: String,
        ): NetworkResult<RandomGifResponse> = error("unused")

        override suspend fun getSearchTags(
            query: String,
            limit: Int,
        ): NetworkResult<TagsResponse> = error("unused")

        override suspend fun getRelatedTags(
            term: String,
            limit: Int,
        ): NetworkResult<TagsResponse> = error("unused")

        override suspend fun getSubCategories(
            category: String,
            offset: Int,
            limit: Int,
        ): NetworkResult<SubCategoryDataResponse> = error("unused")

        override suspend fun getRelated(
            giftId: String,
            limit: Int,
        ): NetworkResult<RelatedData> = error("unused")
    }

    private fun page(
        count: Int,
        offset: Int,
        total: Int,
    ) = ImageResponse(
        data = List(count) { Image(type = "gif", id = "${offset + it}", url = "", title = "") },
        pagination = Pagination(totalCount = total, count = count, offset = offset),
    )

    private fun refresh() = PagingSource.LoadParams.Refresh<Int>(key = null, loadSize = 25, placeholdersEnabled = false)

    private fun append(key: Int) = PagingSource.LoadParams.Append(key = key, loadSize = 25, placeholdersEnabled = false)

    @Test
    fun firstPageSendsTheFiltersAndReportsTheTotal() =
        runBlocking {
            val api = FakeApi(NetworkResult.Success(page(count = 25, offset = 0, total = 1204)))
            var total: Int? = null

            val result =
                NetworkSearchRepository(api)
                    .searchPagingSource("cat", MediaType.STICKERS, Rating.G) { total = it }
                    .load(refresh())

            result as PagingSource.LoadResult.Page
            assertEquals(listOf("cat", "G", 0, 25, "stickers"), api.searchCalls.single())
            assertEquals(1204, total)
            assertNull(result.prevKey)
            assertEquals(25, result.nextKey)
        }

    @Test
    fun laterPagesDoNotReportTheTotalAgain() =
        runBlocking {
            val api = FakeApi(NetworkResult.Success(page(count = 4, offset = 1200, total = 1204)))
            var reports = 0

            val result =
                NetworkSearchRepository(api)
                    .searchPagingSource("cat", MediaType.GIFS, Rating.PG_13) { reports++ }
                    .load(append(key = 1200))

            result as PagingSource.LoadResult.Page
            assertEquals(0, reports)
            assertNull(result.nextKey)
        }

    @Test
    fun errorsKeepTheirCause() =
        runBlocking {
            val offline = IOException("offline")
            val api = FakeApi(NetworkResult.Error(offline))

            val result =
                NetworkSearchRepository(api).searchPagingSource("cat", MediaType.GIFS, Rating.PG_13) {}.load(refresh())

            result as PagingSource.LoadResult.Error
            assertSame(offline, result.throwable)
        }
}
