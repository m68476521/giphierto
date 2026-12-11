package com.morozco.data

import android.net.http.HttpException
import android.os.Build
import androidx.annotation.RequiresExtension
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.m68476521.networking.MainAPIInterface
import com.m68476521.networking.request.CategoryData
import com.m68476521.networking.request.ImageResponse
import com.m68476521.networking.request.RelatedData
import com.m68476521.networking.request.toResult
import com.morozco.core.model.Data
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.domain.giftevents.HomeRepository
import java.io.IOException

// The legacy dashboard passes the rating in its `type` parameter (e.g. "PG-13"); it always shows GIFs.
class NetworkHomeRepository(
    private val api: MainAPIInterface,
) : HomeRepository {
    override suspend fun getTrending(
        type: String,
        pagination: Int,
        limit: Int,
    ): Result<ImageResponse> =
        api
            .getTrending(
                rating = type,
                type = MediaType.GIFS.path,
                offset = pagination,
                limit = limit,
            ).toResult()

    override fun pagingSourceForTrending(
        type: String,
        pagination: Int,
        limit: Int,
    ): PagingSource<Int, Image> =
        HomePagingSource(
            rating = type,
            mediaType = MediaType.GIFS.path,
            startOffset = pagination,
            api = api,
        )

    override fun trendingPagingSource(
        mediaType: MediaType,
        rating: Rating,
    ): PagingSource<Int, Image> =
        HomePagingSource(
            rating = rating.rating,
            mediaType = mediaType.path,
            startOffset = 0,
            api = api,
        )

    override suspend fun getTrendingSearches(): Result<List<String>> =
        api.getTrendingSearches().toResult().map { it.data }

    override suspend fun getCategories(): Result<CategoryData> = api.getCategories().toResult()

    override fun pagingSourceForCategories(): PagingSource<Int, Data> = CategoriesPagingSource(limit = 25, api = api)

    override suspend fun getGif(id: String): Result<Image> = api.getGif(id).toResult().map { it.data }

    override suspend fun getRelated(
        giftId: String,
        limit: Int,
    ): Result<RelatedData> = api.getRelated(giftId, limit).toResult()
}

class HomePagingSource(
    private val rating: String,
    private val mediaType: String,
    private val startOffset: Int,
    private val api: MainAPIInterface,
) : PagingSource<Int, Image>() {
    override fun getRefreshKey(state: PagingState<Int, Image>): Int? = state.anchorPosition

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Image> =
        try {
            val position = params.key ?: startOffset
            val result =
                api.getTrending(
                    rating = rating,
                    type = mediaType,
                    offset = position,
                    limit = params.loadSize,
                )

            val response = result.getOrNull()

            if (response != null) {
                val nextOffset = position + response.pagination.count
                val totalCount = response.pagination.totalCount
                LoadResult.Page(
                    data = response.data,
                    prevKey =
                        if (position == startOffset) {
                            null
                        } else {
                            position - response.pagination.count
                        },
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
                LoadResult.Error(
                    result.getExceptionOrNull() ?: Exception("Something went wrong loading trending images"),
                )
            }
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
}

class CategoriesPagingSource(
    private val limit: Int,
    private val api: MainAPIInterface,
) : PagingSource<Int, Data>() {
    override fun getRefreshKey(state: PagingState<Int, Data>): Int? = null

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Data> =
        try {
            val result = api.getCategories()
            val response = result.getOrNull()

            if (response != null) {
                LoadResult.Page(
                    data = response.data,
                    prevKey = null,
                    nextKey = null,
                )
            } else {
                LoadResult.Error(Exception("Something went wrong loading categories"))
            }
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
}
