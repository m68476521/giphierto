package com.morozco.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "images")
data class ImageEntity(
    @PrimaryKey val uid: String,
    @ColumnInfo(name = "originalUrl")
    val originalUrl: String,
    @ColumnInfo(name = "fixedHeightDownsampled")
    val fixedHeightDownsampled: String,
    @ColumnInfo(name = "title")
    val title: String,
    // v3. Rows saved before it have 0; ordering falls back to rowid (insertion order) for them.
    @ColumnInfo(name = "savedAt", defaultValue = "0")
    val savedAt: Long = 0,
    @ColumnInfo(name = "rating")
    val rating: String? = null,
    // Grid rendition size, so the Saved grid sizes tiles before the GIFs load.
    @ColumnInfo(name = "width")
    val width: String? = null,
    @ColumnInfo(name = "height")
    val height: String? = null,
)
