package com.morozco.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.morozco.data.local.entities.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentSearchDao {
    @Query("SELECT * FROM recent_searches ORDER BY searched_at DESC LIMIT :limit")
    fun observe(limit: Int): Flow<List<RecentSearchEntity>>

    /** Searching again for a stored query moves it back to the top. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(search: RecentSearchEntity)

    /** Keeps only the [keep] newest entries. */
    @Query(
        "DELETE FROM recent_searches WHERE query NOT IN " +
            "(SELECT query FROM recent_searches ORDER BY searched_at DESC LIMIT :keep)",
    )
    suspend fun trimTo(keep: Int)

    @Query("DELETE FROM recent_searches WHERE query = :query")
    suspend fun delete(query: String)

    @Query("DELETE FROM recent_searches")
    suspend fun deleteAll()
}
