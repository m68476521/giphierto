package com.morozco.presentation.searchresults.domain

import androidx.paging.PagingSource
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.domain.giftevents.SearchRepository
import com.morozco.domain.repository.RecentSearchRepository
import com.morozco.presentation.common.normalizeSearchQuery

/** Data for the redesigned Search results screen. */
class SearchResultsUseCase(
    private val repository: SearchRepository,
    private val recentSearches: RecentSearchRepository,
) {
    fun normalizeQuery(query: String): String? = normalizeSearchQuery(query)

    fun resultsPagingSource(
        query: String,
        mediaType: MediaType,
        rating: Rating,
        onTotalCount: (Int) -> Unit,
    ): PagingSource<Int, Image> = repository.searchPagingSource(query, mediaType, rating, onTotalCount)

    /** Tags to refine [query] with: tidied, de-duplicated, and never the query itself. */
    suspend fun getRelatedTags(query: String): Result<List<String>> =
        repository.getRelatedTags(query, RELATED_TAGS_SHOWN).map { tags ->
            tags
                .mapNotNull { normalizeSearchQuery(it) }
                .distinctBy { it.lowercase() }
                .filterNot { it.equals(query, ignoreCase = true) }
        }

    /** Stores a query already passed through [normalizeQuery]. */
    suspend fun recordSearch(query: String) = recentSearches.add(query)

    private companion object {
        const val RELATED_TAGS_SHOWN = 8
    }
}
