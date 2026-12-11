package com.morozco.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** A query the user searched for. NOCASE keeps "Cat" and "cat" as one entry. */
@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey
    @ColumnInfo(name = "query", collate = ColumnInfo.NOCASE)
    val query: String,
    @ColumnInfo(name = "searched_at")
    val searchedAt: Long,
)
