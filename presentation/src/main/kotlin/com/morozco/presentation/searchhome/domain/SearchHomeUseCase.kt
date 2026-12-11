package com.morozco.presentation.searchhome.domain

import com.morozco.domain.giftevents.SearchRepository
import com.morozco.domain.repository.RecentSearchRepository
import com.morozco.presentation.explore.ExploreCategory
import com.morozco.presentation.explore.domain.ExploreUseCase
import com.morozco.presentation.home.domain.HomeFeedUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow

private val Whitespace = Regex("\\s+")

/** Autocomplete for a query: terms that complete it, and tags to refine it. */
data class SearchSuggestions(
    val suggestions: List<String> = emptyList(),
    val relatedTags: List<String> = emptyList(),
)

/** Data for the Search tab. Trending searches and categories reuse the Home and Explore use cases. */
class SearchHomeUseCase(
    private val recentSearches: RecentSearchRepository,
    private val searchRepository: SearchRepository,
    private val homeFeed: HomeFeedUseCase,
    private val explore: ExploreUseCase,
) {
    // Typing back and forth repeats queries; GIPHY's beta keys allow ~100 calls an hour.
    private val suggestionCache =
        object : LinkedHashMap<String, SearchSuggestions>(SUGGESTION_CACHE_SIZE, LOAD_FACTOR, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, SearchSuggestions>) =
                size > SUGGESTION_CACHE_SIZE
        }

    /** Trimmed, with inner whitespace collapsed; null when nothing is left to search for. */
    fun normalizeQuery(query: String): String? = query.trim().replace(Whitespace, " ").takeIf { it.isNotEmpty() }

    /** Autocomplete only starts at this many characters. */
    fun wantsSuggestions(normalizedQuery: String): Boolean = normalizedQuery.length >= MIN_SUGGESTION_QUERY_LENGTH

    fun recentSearches(): Flow<List<String>> = recentSearches.observe(RECENT_SEARCHES_SHOWN)

    /** Stores a query already passed through [normalizeQuery]. */
    suspend fun recordSearch(query: String) = recentSearches.add(query)

    suspend fun removeRecentSearch(query: String) = recentSearches.remove(query)

    suspend fun clearRecentSearches() = recentSearches.clear()

    suspend fun getTrendingSearches(): Result<List<String>> = homeFeed.getTrendingSearches(TRENDING_SEARCHES_SHOWN)

    suspend fun getCategories(): Result<List<ExploreCategory>> =
        explore.getCategories().map { it.take(CATEGORIES_SHOWN) }

    /**
     * Suggestions and related tags for a normalized [query], fetched together. A failed half comes back empty;
     * only fully successful results are cached, so a failure is retried the next time the query comes up.
     */
    suspend fun getSuggestions(query: String): SearchSuggestions {
        val key = query.lowercase()
        synchronized(suggestionCache) { suggestionCache[key] }?.let { return it }
        val (terms, related) =
            coroutineScope {
                val terms = async { searchRepository.getSearchSuggestions(query, SUGGESTIONS_SHOWN) }
                val related = async { searchRepository.getRelatedTags(query, RELATED_TAGS_SHOWN) }
                terms.await() to related.await()
            }
        val suggestions =
            SearchSuggestions(
                suggestions = terms.getOrDefault(emptyList()).cleaned(),
                relatedTags =
                    related
                        .getOrDefault(
                            emptyList(),
                        ).cleaned()
                        .filterNot { it.equals(query, ignoreCase = true) },
            )
        if (terms.isSuccess && related.isSuccess) {
            synchronized(suggestionCache) { suggestionCache[key] = suggestions }
        }
        return suggestions
    }

    private fun List<String>.cleaned(): List<String> = mapNotNull { normalizeQuery(it) }.distinctBy { it.lowercase() }

    private companion object {
        const val RECENT_SEARCHES_SHOWN = 5
        const val TRENDING_SEARCHES_SHOWN = 8
        const val CATEGORIES_SHOWN = 10
        const val MIN_SUGGESTION_QUERY_LENGTH = 2
        const val SUGGESTIONS_SHOWN = 5
        const val RELATED_TAGS_SHOWN = 6
        const val SUGGESTION_CACHE_SIZE = 50
        const val LOAD_FACTOR = 0.75f
    }
}
