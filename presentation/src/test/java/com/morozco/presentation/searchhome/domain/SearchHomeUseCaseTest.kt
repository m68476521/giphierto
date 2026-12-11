package com.morozco.presentation.searchhome.domain

import androidx.paging.PagingSource
import com.m68476521.networking.request.CategoryData
import com.m68476521.networking.request.ImageResponse
import com.m68476521.networking.request.RelatedData
import com.m68476521.networking.request.SubCategoryDataResponse
import com.morozco.core.model.Data
import com.morozco.core.model.Gif
import com.morozco.core.model.Image
import com.morozco.core.model.Images
import com.morozco.core.model.MediaType
import com.morozco.core.model.Pagination
import com.morozco.core.model.Rating
import com.morozco.core.model.SubCategoryData
import com.morozco.domain.giftevents.CategoriesRepository
import com.morozco.domain.giftevents.HomeRepository
import com.morozco.domain.giftevents.SearchRepository
import com.morozco.domain.repository.RecentSearchRepository
import com.morozco.presentation.explore.domain.ExploreUseCase
import com.morozco.presentation.home.domain.HomeFeedUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchHomeUseCaseTest {
    private class FakeRecentSearchRepository : RecentSearchRepository {
        val stored = mutableListOf<String>()
        var observedLimit: Int? = null

        override fun observe(limit: Int): Flow<List<String>> {
            observedLimit = limit
            return flowOf(stored.take(limit))
        }

        override suspend fun add(query: String) {
            stored.add(0, query)
        }

        override suspend fun remove(query: String) {
            stored.remove(query)
        }

        override suspend fun clear() {
            stored.clear()
        }
    }

    private class FakeHomeRepository(
        private val searches: Result<List<String>>,
    ) : HomeRepository {
        override suspend fun getTrendingSearches(): Result<List<String>> = searches

        override fun trendingPagingSource(
            mediaType: MediaType,
            rating: Rating,
        ): PagingSource<Int, Image> = error("unused")

        override suspend fun getTrending(
            type: String,
            pagination: Int,
            limit: Int,
        ): Result<ImageResponse> = error("unused")

        override fun pagingSourceForTrending(
            type: String,
            pagination: Int,
            limit: Int,
        ): PagingSource<Int, Image> = error("unused")

        override suspend fun getCategories(): Result<CategoryData> = error("unused")

        override fun pagingSourceForCategories(): PagingSource<Int, Data> = error("unused")

        override suspend fun getGif(id: String): Result<Image> = error("unused")

        override suspend fun getRelated(
            giftId: String,
            limit: Int,
        ): Result<RelatedData> = error("unused")
    }

    private class FakeCategoriesRepository(
        private val categories: Result<CategoryData>,
    ) : CategoriesRepository {
        override suspend fun getCategories(): Result<CategoryData> = categories

        override suspend fun getRandom(
            mediaType: MediaType,
            rating: Rating,
        ): Result<Image> = error("unused")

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

    private class FakeSearchRepository(
        var suggestions: Result<List<String>> = Result.success(emptyList()),
        var related: Result<List<String>> = Result.success(emptyList()),
    ) : SearchRepository {
        val suggestionCalls = mutableListOf<String>()

        override suspend fun getSearchSuggestions(
            query: String,
            limit: Int,
        ): Result<List<String>> {
            suggestionCalls += query
            return suggestions
        }

        override suspend fun getRelatedTags(
            term: String,
            limit: Int,
        ): Result<List<String>> = related

        override suspend fun search2(
            search: String,
            rating: String,
            offset: Int,
            limit: Int,
        ): Result<ImageResponse> = error("unused")

        override fun searchPagingSource(
            query: String,
            mediaType: MediaType,
            rating: Rating,
            onTotalCount: (Int) -> Unit,
        ): PagingSource<Int, Image> = error("unused")

        override fun pagingSourceForSearch(
            search: String,
            offset: Int,
            pagination: Int,
            limit: Int,
        ): PagingSource<Int, Image> = error("unused")
    }

    private fun category(name: String) =
        Data(
            name = name,
            nameEncoded = name.lowercase(),
            subcategories = emptyList(),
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
                    images = Images(),
                ),
        )

    private fun useCase(
        recent: FakeRecentSearchRepository = FakeRecentSearchRepository(),
        trending: Result<List<String>> = Result.success(emptyList()),
        categories: List<String> = emptyList(),
        search: FakeSearchRepository = FakeSearchRepository(),
    ): SearchHomeUseCase {
        val data = categories.map(::category)
        val response = CategoryData(pagination = Pagination(count = data.size), data = data)
        return SearchHomeUseCase(
            recentSearches = recent,
            searchRepository = search,
            homeFeed = HomeFeedUseCase(FakeHomeRepository(trending)),
            explore = ExploreUseCase(FakeCategoriesRepository(Result.success(response))),
        )
    }

    @Test
    fun queriesAreTrimmedAndInnerWhitespaceCollapsed() {
        assertEquals("happy friday", useCase().normalizeQuery("  happy \t  friday \n"))
    }

    @Test
    fun blankQueriesAreRejected() {
        assertNull(useCase().normalizeQuery("   "))
    }

    @Test
    fun recentSearchesAreRecordedNewestFirstAndCappedForDisplay() =
        runBlocking {
            val recent = FakeRecentSearchRepository()
            val useCase = useCase(recent = recent)

            listOf("a", "b", "c", "d", "e", "f").forEach { useCase.recordSearch(it) }

            assertEquals(listOf("f", "e", "d", "c", "b"), useCase.recentSearches().first())
            assertEquals(5, recent.observedLimit)
        }

    @Test
    fun recentSearchesCanBeRemovedAndCleared() =
        runBlocking {
            val recent = FakeRecentSearchRepository().apply { stored += listOf("cat", "dog", "owl") }
            val useCase = useCase(recent = recent)

            useCase.removeRecentSearch("dog")
            assertEquals(listOf("cat", "owl"), recent.stored)

            useCase.clearRecentSearches()
            assertEquals(emptyList<String>(), recent.stored)
        }

    @Test
    fun trendingSearchesAreCappedAtEight() =
        runBlocking {
            val terms = List(12) { "term $it" }

            assertEquals(terms.take(8), useCase(trending = Result.success(terms)).getTrendingSearches().getOrThrow())
        }

    @Test
    fun categoriesAreCappedAtTen() =
        runBlocking {
            val names = List(15) { "Category $it" }

            val categories = useCase(categories = names).getCategories().getOrThrow()

            assertEquals(names.take(10), categories.map { it.name })
        }

    @Test
    fun suggestionsStartAtTwoCharacters() {
        assertFalse(useCase().wantsSuggestions("c"))
        assertTrue(useCase().wantsSuggestions("ca"))
    }

    @Test
    fun suggestionsAreCleanedAndRelatedTagsSkipTheQuery() =
        runBlocking {
            val search =
                FakeSearchRepository(
                    suggestions = Result.success(listOf("cats", " ", "Cats", "cat  dance")),
                    related = Result.success(listOf("CAT", "kitten")),
                )

            val result = useCase(search = search).getSuggestions("cat")

            assertEquals(listOf("cats", "cat dance"), result.suggestions)
            assertEquals(listOf("kitten"), result.relatedTags)
        }

    @Test
    fun successfulSuggestionsAreCachedCaseInsensitively() =
        runBlocking {
            val search = FakeSearchRepository(suggestions = Result.success(listOf("cats")))
            val useCase = useCase(search = search)

            useCase.getSuggestions("cat")
            val cached = useCase.getSuggestions("CAT")

            assertEquals(listOf("cats"), cached.suggestions)
            assertEquals(listOf("cat"), search.suggestionCalls)
        }

    @Test
    fun aFailedHalfComesBackEmptyAndIsRetriedNextTime() =
        runBlocking {
            val search =
                FakeSearchRepository(
                    suggestions = Result.success(listOf("cats")),
                    related = Result.failure(IllegalStateException("boom")),
                )
            val useCase = useCase(search = search)

            val first = useCase.getSuggestions("cat")
            search.related = Result.success(listOf("kitten"))
            val second = useCase.getSuggestions("cat")

            assertEquals(SearchSuggestions(suggestions = listOf("cats")), first)
            assertEquals(listOf("kitten"), second.relatedTags)
            assertEquals(2, search.suggestionCalls.size)
        }
}
