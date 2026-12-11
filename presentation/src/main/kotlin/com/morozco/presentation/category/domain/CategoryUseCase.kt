package com.morozco.presentation.category.domain

import com.morozco.core.model.SubCategoryData
import com.morozco.domain.giftevents.CategoriesRepository
import com.morozco.presentation.category.CategoryTopic

/** Data for the redesigned Category screen. */
class CategoryUseCase(
    private val repository: CategoriesRepository,
) {
    /**
     * Every topic in [category] (its encoded name), in GIPHY's order. Pages are fetched until GIPHY's total is
     * reached; if a later page fails, the topics loaded so far are returned. Unnamed and duplicate topics are dropped.
     */
    suspend fun getTopics(category: String): Result<List<CategoryTopic>> {
        val fetched = mutableListOf<SubCategoryData>()
        var failure: Throwable? = null
        var hasMore = true
        var page = 0
        while (hasMore && page < MAX_PAGES) {
            repository
                .getSubCategories(category, offset = fetched.size, limit = PAGE_SIZE)
                .onSuccess { response ->
                    fetched += response.data
                    val total = response.pagination.totalCount ?: fetched.size
                    hasMore = response.data.isNotEmpty() && fetched.size < total
                }.onFailure { error ->
                    failure = error
                    hasMore = false
                }
            page++
        }
        val error = failure
        return if (fetched.isEmpty() && error != null) {
            Result.failure(error)
        } else {
            Result.success(fetched.mapNotNull { it.toTopic() }.distinctBy { it.nameEncoded })
        }
    }

    private companion object {
        const val PAGE_SIZE = 50

        // Categories hold ~50 topics; the cap only guards against a pagination loop.
        const val MAX_PAGES = 4
    }
}

private fun SubCategoryData.toTopic(): CategoryTopic? {
    val query = name?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val images = gif?.images
    return CategoryTopic(
        name = query.replaceFirstChar { it.titlecase() },
        query = query,
        nameEncoded = nameEncoded?.takeIf { it.isNotBlank() } ?: query,
        previewUrl =
            images?.fixedWidthDownSampled?.url
                ?: images?.fixedHeightDownSampled?.url
                ?: images?.original?.url,
    )
}
