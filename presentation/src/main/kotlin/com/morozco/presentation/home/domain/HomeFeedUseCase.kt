package com.morozco.presentation.home.domain

import androidx.paging.PagingSource
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.domain.giftevents.HomeRepository

/** Data for the redesigned Home / Trending screen. */
class HomeFeedUseCase(
    private val repository: HomeRepository,
) {
    fun trendingPagingSource(
        mediaType: MediaType,
        rating: Rating,
    ): PagingSource<Int, Image> = repository.trendingPagingSource(mediaType, rating)

    /** Trending search terms, trimmed to [limit]. Blank terms are dropped. */
    suspend fun getTrendingSearches(limit: Int = DEFAULT_TRENDING_SEARCHES): Result<List<String>> =
        repository.getTrendingSearches().map { terms -> terms.filter { it.isNotBlank() }.take(limit) }

    private companion object {
        const val DEFAULT_TRENDING_SEARCHES = 10
    }
}
