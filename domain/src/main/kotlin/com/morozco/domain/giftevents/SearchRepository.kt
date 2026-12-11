package com.morozco.domain.giftevents

import androidx.paging.PagingSource
import com.m68476521.networking.request.ImageResponse
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating

interface SearchRepository {
    suspend fun search2(
        search: String,
        rating: String,
        offset: Int,
        limit: Int,
    ): Result<ImageResponse>

    /** Autocomplete terms that start with [query]. */
    suspend fun getSearchSuggestions(
        query: String,
        limit: Int,
    ): Result<List<String>>

    /** Tags related to [term], for refining a search. */
    suspend fun getRelatedTags(
        term: String,
        limit: Int,
    ): Result<List<String>>

    /**
     * Search results for the redesigned results screen: real media type and rating, offset-based paging.
     * [onTotalCount] receives GIPHY's total match count each time the first page loads.
     */
    fun searchPagingSource(
        query: String,
        mediaType: MediaType,
        rating: Rating,
        onTotalCount: (Int) -> Unit,
    ): PagingSource<Int, Image>

    fun pagingSourceForSearch(
        search: String,
        offset: Int,
        pagination: Int,
        limit: Int,
    ): PagingSource<Int, Image>
}
