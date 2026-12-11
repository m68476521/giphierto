package com.morozco.presentation.explore.domain

import androidx.paging.PagingSource
import com.m68476521.networking.request.CategoryData
import com.m68476521.networking.request.SubCategoryDataResponse
import com.morozco.core.model.Data
import com.morozco.core.model.Gif
import com.morozco.core.model.Image
import com.morozco.core.model.ImageSmall
import com.morozco.core.model.Images
import com.morozco.core.model.MediaType
import com.morozco.core.model.Pagination
import com.morozco.core.model.Rating
import com.morozco.core.model.SubCategoryData
import com.morozco.core.model.Subcategories
import com.morozco.domain.giftevents.CategoriesRepository
import com.morozco.presentation.explore.ExploreCategory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExploreUseCaseTest {
    private class FakeCategoriesRepository(
        private val categories: Result<CategoryData> = Result.failure(IllegalStateException("unused")),
        private val random: Result<Image> = Result.failure(IllegalStateException("unused")),
    ) : CategoriesRepository {
        val randomCalls = mutableListOf<Pair<MediaType, Rating>>()

        override suspend fun getCategories(): Result<CategoryData> = categories

        override suspend fun getRandom(
            mediaType: MediaType,
            rating: Rating,
        ): Result<Image> {
            randomCalls += mediaType to rating
            return random
        }

        override suspend fun getSubCategories(
            subCategory: String,
            offset: Int,
            limit: Int,
        ): Result<SubCategoryDataResponse> = error("unused")

        override fun pagingSourceForCategories(): PagingSource<Int, Data> = error("unused")

        override fun pagingSourceSubCategories(
            category: String,
            pagination: Int,
            limit: Int,
        ): PagingSource<Int, SubCategoryData> = error("unused")
    }

    private fun category(
        name: String,
        nameEncoded: String? = null,
        subcategories: Int = 0,
        images: Images = Images(),
    ) = Data(
        name = name,
        nameEncoded = nameEncoded,
        subcategories = List(subcategories) { Subcategories(name = "sub $it") },
        gif =
            Gif(
                type = "gif",
                id = name,
                url = "",
                slug = name,
                username = "",
                source = "",
                title = name,
                rating = "g",
                images = images,
            ),
    )

    private fun response(vararg data: Data) =
        CategoryData(pagination = Pagination(count = data.size), data = data.toList())

    @Test
    fun categoriesAreMappedInOrderAndBlankNamesDropped() =
        runBlocking {
            val repository =
                FakeCategoriesRepository(
                    categories =
                        Result.success(
                            response(
                                category("Reactions", nameEncoded = "reactions", subcategories = 3),
                                category(" "),
                                category("Art & Design", nameEncoded = "art-design"),
                            ),
                        ),
                )

            val categories = ExploreUseCase(repository).getCategories().getOrThrow()

            assertEquals(
                listOf(
                    ExploreCategory(name = "Reactions", nameEncoded = "reactions", topicCount = 3, previewUrl = null),
                    ExploreCategory(
                        name = "Art & Design",
                        nameEncoded = "art-design",
                        topicCount = 0,
                        previewUrl = null,
                    ),
                ),
                categories,
            )
        }

    @Test
    fun missingEncodedNameFallsBackToTheName() =
        runBlocking {
            val repository = FakeCategoriesRepository(categories = Result.success(response(category("Animals"))))

            assertEquals(
                "Animals",
                ExploreUseCase(repository)
                    .getCategories()
                    .getOrThrow()
                    .single()
                    .nameEncoded,
            )
        }

    @Test
    fun previewPrefersTheFixedWidthDownsampledRendition() =
        runBlocking {
            val images =
                Images(
                    original = ImageSmall("original.gif"),
                    fixedHeightDownSampled = ImageSmall("height.gif"),
                    fixedWidthDownSampled = ImageSmall("width.gif"),
                )
            val fallback = Images(original = ImageSmall("original.gif"))
            val repository =
                FakeCategoriesRepository(
                    categories =
                        Result.success(
                            response(category("A", images = images), category("B", images = fallback)),
                        ),
                )

            val previews = ExploreUseCase(repository).getCategories().getOrThrow().map { it.previewUrl }

            assertEquals(listOf("width.gif", "original.gif"), previews)
        }

    @Test
    fun categoriesFailureIsReported() =
        runBlocking {
            val repository = FakeCategoriesRepository(categories = Result.failure(IllegalStateException("boom")))

            assertTrue(ExploreUseCase(repository).getCategories().isFailure)
        }

    @Test
    fun randomGifDefaultsToGifsAtPg13() =
        runBlocking {
            val image = Image(type = "gif", id = "abc", url = "", title = "Surprise")
            val repository = FakeCategoriesRepository(random = Result.success(image))

            val result = ExploreUseCase(repository).getRandomGif().getOrThrow()

            assertEquals(image, result)
            assertEquals(listOf(MediaType.GIFS to Rating.PG_13), repository.randomCalls)
        }
}
