package com.morozco.data.local

import com.morozco.data.local.entities.RecentSearchEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalRecentSearchRepositoryTest {
    private class FakeDao : RecentSearchDao {
        val upserts = mutableListOf<RecentSearchEntity>()
        val trims = mutableListOf<Int>()
        var stored = listOf<RecentSearchEntity>()
        var observedLimit: Int? = null

        override fun observe(limit: Int): Flow<List<RecentSearchEntity>> {
            observedLimit = limit
            return flowOf(stored)
        }

        override suspend fun upsert(search: RecentSearchEntity) {
            upserts += search
        }

        override suspend fun trimTo(keep: Int) {
            trims += keep
        }

        override suspend fun delete(query: String) = Unit

        override suspend fun deleteAll() = Unit
    }

    @Test
    fun addStampsTheQueryAndTrimsTheTable() =
        runBlocking {
            val dao = FakeDao()

            LocalRecentSearchRepository(dao, clock = { 42L }).add("cat")

            assertEquals(listOf(RecentSearchEntity(query = "cat", searchedAt = 42L)), dao.upserts)
            assertEquals(listOf(20), dao.trims)
        }

    @Test
    fun observeMapsEntitiesToQueries() =
        runBlocking {
            val dao =
                FakeDao().apply {
                    stored = listOf(RecentSearchEntity("dog", 2L), RecentSearchEntity("cat", 1L))
                }

            val queries = LocalRecentSearchRepository(dao).observe(limit = 5).first()

            assertEquals(listOf("dog", "cat"), queries)
            assertEquals(5, dao.observedLimit)
        }
}
