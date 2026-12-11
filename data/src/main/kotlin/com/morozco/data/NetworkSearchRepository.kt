package com.morozco.data

import android.net.http.HttpException
import android.os.Build
import androidx.annotation.RequiresExtension
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.m68476521.networking.MainAPIInterface
import com.m68476521.networking.request.ImageResponse
import com.m68476521.networking.request.toResult
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.domain.giftevents.SearchRepository
import java.io.IOException

class NetworkSearchRepository(
    private val api: MainAPIInterface,
) : SearchRepository {
    override suspend fun search2(
        search: String,
        rating: String,
        offset: Int,
        limit: Int,
    ): Result<ImageResponse> =
        api
            .search2(
                search = search,
                rating = rating,
                offset = offset,
                limit = limit,
            ).toResult()

    override suspend fun getSearchSuggestions(
        query: String,
        limit: Int,
    ): Result<List<String>> =
        api.getSearchTags(query = query, limit = limit).toResult().map { tags ->
            tags.data.map { it.name }
        }

    override suspend fun getRelatedTags(
        term: String,
        limit: Int,
    ): Result<List<String>> =
        api.getRelatedTags(term = term, limit = limit).toResult().map { tags ->
            tags.data.map { it.name }
        }

    override fun searchPagingSource(
        query: String,
        mediaType: MediaType,
        rating: Rating,
        onTotalCount: (Int) -> Unit,
    ): PagingSource<Int, Image> =
        SearchResultsPagingSource(
            query = query,
            mediaType = mediaType.path,
            rating = rating.rating,
            api = api,
            onTotalCount = onTotalCount,
        )

    override fun pagingSourceForSearch(
        search: String,
        offset: Int,
        pagination: Int,
        limit: Int,
    ): PagingSource<Int, Image> =
        SearchPagingSource(
            search = search,
            api = api,
        )
}

class SearchPagingSource(
    private val search: String,
    private val api: MainAPIInterface,
) : PagingSource<Int, Image>() {
    override fun getRefreshKey(state: PagingState<Int, Image>): Int? = state.anchorPosition

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Image> =
        try {
            val position = params.key ?: 0
            val result =
                api.search2(
                    search = search,
                    rating = "",
                    offset = position,
                    limit = params.loadSize,
                )

            val response = result.getOrNull()

            if (response != null) {
                val nextOffset = position + response.pagination.count
                val totalCount = response.pagination.totalCount
                LoadResult.Page(
                    data = response.data,
                    prevKey = if (position == 0) null else position - response.pagination.count,
                    nextKey =
                        if (response.data.isEmpty() ||
                            (totalCount != null && nextOffset >= totalCount)
                        ) {
                            null
                        } else {
                            nextOffset
                        },
                )
            } else {
                LoadResult.Error(Exception("Something went wrong loading search results"))
            }
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
}

/** Offset-paged search for the redesign. Unlike [SearchPagingSource], errors keep their cause (offline vs. other). */
class SearchResultsPagingSource(
    private val query: String,
    private val mediaType: String,
    private val rating: String,
    private val api: MainAPIInterface,
    private val onTotalCount: (Int) -> Unit,
) : PagingSource<Int, Image>() {
    override fun getRefreshKey(state: PagingState<Int, Image>): Int? = null

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Image> =
        try {
            val position = params.key ?: 0
            val result =
                api.search2(
                    search = query,
                    rating = rating,
                    offset = position,
                    limit = params.loadSize,
                    type = mediaType,
                )
            val response = result.getOrNull()
            if (response != null) {
                val nextOffset = position + response.pagination.count
                val totalCount = response.pagination.totalCount
                if (position == 0) onTotalCount(totalCount ?: response.data.size)
                LoadResult.Page(
                    data = response.data,
                    prevKey = null,
                    nextKey =
                        if (response.data.isEmpty() || (totalCount != null && nextOffset >= totalCount)) {
                            null
                        } else {
                            nextOffset
                        },
                )
            } else {
                LoadResult.Error(
                    result.getExceptionOrNull() ?: Exception("Something went wrong loading search results"),
                )
            }
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
}
