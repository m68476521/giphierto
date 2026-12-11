package com.morozco.domain.repository

import com.morozco.core.model.Image

/** A saved GIF and when it was saved (epoch millis; 0 for GIFs saved before this was recorded). */
data class SavedGif(
    val image: Image,
    val savedAt: Long,
)

/** Orders of the Saved screen. */
enum class SavedSort { RECENT, OLDEST, TITLE }
