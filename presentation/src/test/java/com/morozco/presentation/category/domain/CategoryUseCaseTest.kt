package com.morozco.presentation.category.domain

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
import com.morozco.domain.giftevents.CategoriesRepository
import com.morozco.presentation.category.CategoryTopic
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class CategoryUseCaseTest {
    /** Serves [pages] in order, one per call. */
    private class FakeCategoriesRepository(
        private val pages: List<Result<SubCategoryDataResponse>>,
    ) : CategoriesRepository {
        val calls = mutableListOf<Triple<String, Int, Int>>()

        override suspend fun getSubCategories(
            subCategory: String,
            offset: Int,
            limit: Int,
        ): Result<SubCategoryDataResponse> {
            calls += Triple(subCategory, offset, limit)
            return pages[calls.size - 1]
        }

        override suspend fun getCategories(): Result<CategoryData> = error("unused")

        override suspend fun getRandom(
            mediaType: MediaType,
            rating: Rating,
        ): Result<Image> = error("unused")

        override fun pagingSourceForCategories(): PagingSource<Int, Data> = error("unused")

        override fun pagingSourceSubCategories(
            category: String,
            pagination: Int,
            limit: Int,
        ): PagingSource<Int, SubCategoryData> = error("unused")
    }

    private fun topic(
        name: String?,
        nameEncoded: String? = name,
        images: Images = Images(),
    ) = SubCategoryData(
        nameEncoded = nameEncoded,
        name = name,
        gif =
            Gif(
                type = "gif",
                id = name.orEmpty(),
                url = "",
                slug = name.orEmpty(),
                username = "",
                source = "",
                title = name.orEmpty(),
                rating = "g",
                images = images,
            ),
    )

    private fun page(
        vararg data: SubCategoryData,
        total: Int = data.size,
    ) = Result.success(
        SubCategoryDataResponse(pagination = Pagination(totalCount = total, count = data.size), data = data.toList()),
    )

    @Test
    fun topicsAreMappedForDisplayAndSearch() =
        runBlocking {
            val images = Images(original = ImageSmall("original.gif"), fixedWidthDownSampled = ImageSmall("width.gif"))
            val repository = FakeCategoriesRepository(listOf(page(topic("grumpy cat", "grumpy-cat", images))))

            val topics = CategoryUseCase(repository).getTopics("animals").getOrThrow()

            assertEquals(
                listOf(
                    CategoryTopic(
                        name = "Grumpy cat",
                        query = "grumpy cat",
                        nameEncoded = "grumpy-cat",
                        previewUrl = "width.gif",
                    ),
                ),
                topics,
            )
        }

    @Test
    fun unnamedAndDuplicateTopicsAreDropped() =
        runBlocking {
            val repository =
                FakeCategoriesRepository(
                    listOf(page(topic("bear"), topic(" "), topic(null), topic("bear"), topic("owl"))),
                )

            val names = CategoryUseCase(repository).getTopics("animals").getOrThrow().map { it.query }

            assertEquals(listOf("bear", "owl"), names)
        }

    @Test
    fun pagesAreFetchedUntilTheTotalIsReached() =
        runBlocking {
            val repository =
                FakeCategoriesRepository(
                    listOf(page(topic("bear"), topic("bird"), total = 3), page(topic("cow"), total = 3)),
                )

            val names = CategoryUseCase(repository).getTopics("animals").getOrThrow().map { it.query }

            assertEquals(listOf("bear", "bird", "cow"), names)
            assertEquals(listOf(0, 2), repository.calls.map { it.second })
            assertTrue(repository.calls.all { it.first == "animals" })
        }

    @Test
    fun aLaterPageFailureKeepsWhatLoaded() =
        runBlocking {
            val repository =
                FakeCategoriesRepository(listOf(page(topic("bear"), total = 2), Result.failure(IOException("offline"))))

            val names = CategoryUseCase(repository).getTopics("animals").getOrThrow().map { it.query }

            assertEquals(listOf("bear"), names)
        }

    @Test
    fun aFirstPageFailureIsReported() =
        runBlocking {
            val error = IOException("offline")
            val repository = FakeCategoriesRepository(listOf(Result.failure(error)))

            assertEquals(error, CategoryUseCase(repository).getTopics("animals").exceptionOrNull())
        }
}
