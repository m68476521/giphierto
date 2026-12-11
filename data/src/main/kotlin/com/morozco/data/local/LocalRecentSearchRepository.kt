package com.morozco.data.local

import com.morozco.data.local.entities.RecentSearchEntity
import com.morozco.domain.repository.RecentSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalRecentSearchRepository(
    private val dao: RecentSearchDao,
    private val clock: () -> Long = System::currentTimeMillis,
) : RecentSearchRepository {
    override fun observe(limit: Int): Flow<List<String>> =
        dao.observe(limit).map { searches -> searches.map { it.query } }

    override suspend fun add(query: String) {
        dao.upsert(RecentSearchEntity(query = query, searchedAt = clock()))
        dao.trimTo(MAX_STORED)
    }

    override suspend fun remove(query: String) {
        dao.delete(query)
    }

    override suspend fun clear() {
        dao.deleteAll()
    }

    private companion object {
        const val MAX_STORED = 20
    }
}
