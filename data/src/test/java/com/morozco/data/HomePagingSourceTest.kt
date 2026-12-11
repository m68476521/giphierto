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
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class HomePagingSourceTest {
    private class FakeApi(
        private val trending: NetworkResult<ImageResponse>,
    ) : MainAPIInterface {
        val trendingCalls = mutableListOf<List<Any>>()

        override suspend fun getTrending(
            rating: String,
            type: String,
            offset: Int,
            limit: Int,
        ): NetworkResult<ImageResponse> {
            trendingCalls += listOf(rating, type, offset, limit)
            return trending
        }

        override suspend fun getTrendingSearches(): NetworkResult<TrendingSearchesResponse> = error("unused")

        override suspend fun getCategories(): NetworkResult<CategoryData> = error("unused")

        override suspend fun getGif(gifId: String): NetworkResult<RandomGifResponse> = error("unused")

        override suspend fun getRandom(
            rating: String,
            type: String,
        ): NetworkResult<RandomGifResponse> = error("unused")

        override suspend fun search2(
            search: String,
            rating: String,
            offset: Int,
            limit: Int,
            type: String,
        ): NetworkResult<ImageResponse> = error("unused")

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

    private fun refresh(key: Int? = null) =
        PagingSource.LoadParams.Refresh(key = key, loadSize = 25, placeholdersEnabled = false)

    @Test
    fun trendingPagingSourceSendsMediaTypeAndRating() =
        runBlocking {
            val api = FakeApi(NetworkResult.Success(page(count = 25, offset = 0, total = 100)))

            NetworkHomeRepository(api).trendingPagingSource(MediaType.STICKERS, Rating.G).load(refresh())

            assertEquals(listOf("G", "stickers", 0, 25), api.trendingCalls.single())
        }

    @Test
    fun legacyPagingSourceKeepsSendingTheRatingForGifs() =
        runBlocking {
            val api = FakeApi(NetworkResult.Success(page(count = 25, offset = 0, total = 100)))

            NetworkHomeRepository(api)
                .pagingSourceForTrending(type = "PG-13", pagination = 0, limit = 15)
                .load(refresh())

            assertEquals(listOf("PG-13", "gifs", 0, 25), api.trendingCalls.single())
        }

    @Test
    fun firstPageHasNoPrevKeyAndNextKeyIsTheNextOffset() =
        runBlocking {
            val api = FakeApi(NetworkResult.Success(page(count = 25, offset = 0, total = 100)))

            val result = NetworkHomeRepository(api).trendingPagingSource(MediaType.GIFS, Rating.PG_13).load(refresh())

            result as PagingSource.LoadResult.Page
            assertEquals(25, result.data.size)
            assertNull(result.prevKey)
            assertEquals(25, result.nextKey)
        }

    @Test
    fun lastPageHasNoNextKey() =
        runBlocking {
            val api = FakeApi(NetworkResult.Success(page(count = 25, offset = 75, total = 100)))

            val result =
                NetworkHomeRepository(api).trendingPagingSource(MediaType.GIFS, Rating.PG_13).load(refresh(key = 75))

            result as PagingSource.LoadResult.Page
            assertNull(result.nextKey)
        }

    @Test
    fun networkErrorIsPassedThroughSoTheUiCanShowTheOfflineState() =
        runBlocking {
            val cause = IOException("offline")
            val api = FakeApi(NetworkResult.Error(cause))

            val result = NetworkHomeRepository(api).trendingPagingSource(MediaType.GIFS, Rating.PG_13).load(refresh())

            assertTrue(result is PagingSource.LoadResult.Error)
            assertSame(cause, (result as PagingSource.LoadResult.Error).throwable)
        }
}
