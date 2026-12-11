package com.morozco.presentation.home.domain

import androidx.paging.PagingSource
import com.m68476521.networking.request.CategoryData
import com.m68476521.networking.request.ImageResponse
import com.m68476521.networking.request.RelatedData
import com.morozco.core.model.Data
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.domain.giftevents.HomeRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeFeedUseCaseTest {
    private class FakeHomeRepository(
        private val searches: Result<List<String>>,
    ) : HomeRepository {
        override suspend fun getTrendingSearches(): Result<List<String>> = searches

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

        override suspend fun getGif(id: String): Result<Image> = error("unused")

        override suspend fun getRelated(
            giftId: String,
            limit: Int,
        ): Result<RelatedData> = error("unused")
    }

    @Test
    fun trendingSearchesDropBlankTermsAndRespectTheLimit() =
        runBlocking {
            val repository = FakeHomeRepository(Result.success(listOf("cat", " ", "", "mood", "wow", "dance")))

            val terms = HomeFeedUseCase(repository).getTrendingSearches(limit = 3).getOrThrow()

            assertEquals(listOf("cat", "mood", "wow"), terms)
        }

    @Test
    fun trendingSearchesFailureIsReported() =
        runBlocking {
            val repository = FakeHomeRepository(Result.failure(IllegalStateException("boom")))

            assertTrue(HomeFeedUseCase(repository).getTrendingSearches().isFailure)
        }
}
