package com.morozco.domain.repository

import kotlinx.coroutines.flow.Flow

/** Queries the user searched for, stored on the device. Matching is case-insensitive. */
interface RecentSearchRepository {
    /** Newest first, at most [limit]. */
    fun observe(limit: Int): Flow<List<String>>

    /** Adds [query], or moves it to the top if it's already stored. */
    suspend fun add(query: String)

    suspend fun remove(query: String)

    suspend fun clear()
}
