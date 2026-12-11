package com.morozco.data

import android.net.http.HttpException
import android.os.Build
import androidx.annotation.RequiresExtension
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.m68476521.networking.MainAPIInterface
import com.m68476521.networking.request.CategoryData
import com.m68476521.networking.request.SubCategoryDataResponse
import com.m68476521.networking.request.toResult
import com.morozco.core.model.Data
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.core.model.SubCategoryData
import com.morozco.domain.giftevents.CategoriesRepository
import java.io.IOException

class NetworkCategoriesRepository(
    private val api: MainAPIInterface,
) : CategoriesRepository {
    override suspend fun getCategories(): Result<CategoryData> = api.getCategories().toResult()

    override suspend fun getRandom(
        mediaType: MediaType,
        rating: Rating,
    ): Result<Image> = api.getRandom(rating = rating.rating, type = mediaType.path).toResult().map { it.data }

    override fun pagingSourceForCategories(): PagingSource<Int, Data> = CategoriesPagingSource(limit = 25, api = api)

    override suspend fun getSubCategories(
        subCategory: String,
        offset: Int,
        limit: Int,
    ): Result<SubCategoryDataResponse> =
        api.getSubCategories(category = subCategory, offset = offset, limit = limit).toResult()

    override fun pagingSourceSubCategories(
        category: String,
        pagination: Int,
        limit: Int,
    ): PagingSource<Int, SubCategoryData> =
        SubCategoriesPagingSource(
            category = category,
            pagination = pagination,
            limit = limit,
            api = api,
        )
}

class SubCategoriesPagingSource(
    private val category: String,
    private val pagination: Int,
    private val limit: Int,
    private val api: MainAPIInterface,
) : PagingSource<Int, SubCategoryData>() {
    override fun getRefreshKey(state: PagingState<Int, SubCategoryData>): Int? = state.anchorPosition

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SubCategoryData> =
        try {
            val position = params.key ?: pagination

            val result =
                api.getSubCategories(
                    category = category,
                    offset = position,
                    limit = params.loadSize,
                )

            val response = result.getOrNull()

            if (response != null) {
                val nextOffset = position + response.pagination.count
                LoadResult.Page(
                    data = response.data,
                    prevKey = if (position == pagination) null else position - response.pagination.count,
                    nextKey = if (response.data.isEmpty()) null else nextOffset,
                )
            } else {
                LoadResult.Error(Exception("Something went wrong loading trending images"))
            }
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
}
