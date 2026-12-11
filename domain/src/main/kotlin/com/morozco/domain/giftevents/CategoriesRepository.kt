package com.morozco.domain.giftevents

import androidx.paging.PagingSource
import com.m68476521.networking.request.CategoryData
import com.m68476521.networking.request.SubCategoryDataResponse
import com.morozco.core.model.Data
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.core.model.SubCategoryData

interface CategoriesRepository {
    suspend fun getCategories(): Result<CategoryData>

    /** One random GIF or sticker for Explore's shuffle button. */
    suspend fun getRandom(
        mediaType: MediaType,
        rating: Rating,
    ): Result<Image>

    suspend fun getSubCategories(
        subCategory: String,
        offset: Int = 0,
        limit: Int = 25,
    ): Result<SubCategoryDataResponse>

    fun pagingSourceForCategories(): PagingSource<Int, Data>

    fun pagingSourceSubCategories(
        category: String,
        pagination: Int,
        limit: Int,
    ): PagingSource<Int, SubCategoryData>
}
