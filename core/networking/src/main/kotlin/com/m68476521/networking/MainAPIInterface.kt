package com.m68476521.networking

import com.m68476521.networking.request.CategoryData
import com.m68476521.networking.request.ImageResponse
import com.m68476521.networking.request.NetworkResult
import com.m68476521.networking.request.RandomGifResponse
import com.m68476521.networking.request.RelatedData
import com.m68476521.networking.request.SubCategoryDataResponse
import com.m68476521.networking.request.TagsResponse
import com.m68476521.networking.request.TrendingSearchesResponse
import com.morozco.core.model.MediaType

interface MainAPIInterface {
    /** [type] is the media family path segment (see `MediaType.path`), not the rating. */
    suspend fun getTrending(
        rating: String,
        type: String,
        offset: Int,
        limit: Int,
    ): NetworkResult<ImageResponse>

    suspend fun getTrendingSearches(): NetworkResult<TrendingSearchesResponse>

    suspend fun getCategories(): NetworkResult<CategoryData>

    suspend fun getGif(gifId: String): NetworkResult<RandomGifResponse>

    /** [type] is the media family path segment (see `MediaType.path`). */
    suspend fun getRandom(
        rating: String,
        type: String,
    ): NetworkResult<RandomGifResponse>

    /** [type] is the media family path segment (see `MediaType.path`). */
    suspend fun search2(
        search: String,
        rating: String,
        offset: Int,
        limit: Int,
        type: String = MediaType.GIFS.path,
    ): NetworkResult<ImageResponse>

    suspend fun getSearchTags(
        query: String,
        limit: Int,
    ): NetworkResult<TagsResponse>

    suspend fun getRelatedTags(
        term: String,
        limit: Int,
    ): NetworkResult<TagsResponse>

    suspend fun getSubCategories(
        category: String,
        offset: Int,
        limit: Int,
    ): NetworkResult<SubCategoryDataResponse>

    suspend fun getRelated(
        giftId: String,
        limit: Int,
    ): NetworkResult<RelatedData>
}
