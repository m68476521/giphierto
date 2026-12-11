package com.morozco.presentation.searchhome.domain

import com.morozco.domain.repository.RecentSearchRepository
import com.morozco.presentation.explore.ExploreCategory
import com.morozco.presentation.explore.domain.ExploreUseCase
import com.morozco.presentation.home.domain.HomeFeedUseCase
import kotlinx.coroutines.flow.Flow

private val Whitespace = Regex("\\s+")

/** Data for the Search tab. Trending searches and categories reuse the Home and Explore use cases. */
class SearchHomeUseCase(
    private val recentSearches: RecentSearchRepository,
    private val homeFeed: HomeFeedUseCase,
    private val explore: ExploreUseCase,
) {
    /** Trimmed, with inner whitespace collapsed; null when nothing is left to search for. */
    fun normalizeQuery(query: String): String? = query.trim().replace(Whitespace, " ").takeIf { it.isNotEmpty() }

    fun recentSearches(): Flow<List<String>> = recentSearches.observe(RECENT_SEARCHES_SHOWN)

    /** Stores a query already passed through [normalizeQuery]. */
    suspend fun recordSearch(query: String) = recentSearches.add(query)

    suspend fun removeRecentSearch(query: String) = recentSearches.remove(query)

    suspend fun clearRecentSearches() = recentSearches.clear()

    suspend fun getTrendingSearches(): Result<List<String>> = homeFeed.getTrendingSearches(TRENDING_SEARCHES_SHOWN)

    suspend fun getCategories(): Result<List<ExploreCategory>> =
        explore.getCategories().map { it.take(CATEGORIES_SHOWN) }

    private companion object {
        const val RECENT_SEARCHES_SHOWN = 5
        const val TRENDING_SEARCHES_SHOWN = 8
        const val CATEGORIES_SHOWN = 10
    }
}
