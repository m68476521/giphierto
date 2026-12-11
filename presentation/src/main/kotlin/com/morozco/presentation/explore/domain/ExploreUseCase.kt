package com.morozco.presentation.explore.domain

import com.morozco.core.model.Data
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.domain.giftevents.CategoriesRepository
import com.morozco.presentation.explore.ExploreCategory

/** Data for the redesigned Explore screen. */
class ExploreUseCase(
    private val repository: CategoriesRepository,
) {
    /** All categories in GIPHY's order. Categories without a name are dropped. */
    suspend fun getCategories(): Result<List<ExploreCategory>> =
        repository.getCategories().map { response ->
            response.data.filter { it.name.isNotBlank() }.map { it.toExploreCategory() }
        }

    suspend fun getRandomGif(
        mediaType: MediaType = MediaType.GIFS,
        rating: Rating = Rating.PG_13,
    ): Result<Image> = repository.getRandom(mediaType, rating)
}

private fun Data.toExploreCategory() =
    ExploreCategory(
        name = name,
        nameEncoded = nameEncoded?.takeIf { it.isNotBlank() } ?: name,
        topicCount = subcategories.orEmpty().size,
        previewUrl =
            gif.images.fixedWidthDownSampled?.url
                ?: gif.images.fixedHeightDownSampled?.url
                ?: gif.images.original?.url,
    )
