package com.morozco.domain.giftevents

import androidx.paging.PagingSource
import com.m68476521.networking.request.CategoryData
import com.m68476521.networking.request.ImageResponse
import com.m68476521.networking.request.RelatedData
import com.morozco.core.model.Data
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating

interface HomeRepository {
    suspend fun getTrending(
        type: String,
        pagination: Int,
        limit: Int,
    ): Result<ImageResponse>

    fun pagingSourceForTrending(
        type: String,
        pagination: Int,
        limit: Int,
    ): PagingSource<Int, Image>

    /** Trending feed for the redesigned Home: real media type and rating, offset-based paging. */
    fun trendingPagingSource(
        mediaType: MediaType,
        rating: Rating,
    ): PagingSource<Int, Image>

    suspend fun getTrendingSearches(): Result<List<String>>

    suspend fun getCategories(): Result<CategoryData>

    fun pagingSourceForCategories(): PagingSource<Int, Data>

    /** One GIF by id with full metadata. */
    suspend fun getGif(id: String): Result<Image>

    suspend fun getRelated(
        giftId: String,
        limit: Int,
    ): Result<RelatedData>
}
