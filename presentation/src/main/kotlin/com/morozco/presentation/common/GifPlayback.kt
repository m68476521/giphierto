package com.morozco.presentation.common

import androidx.compose.runtime.compositionLocalOf
import com.morozco.core.model.Image

/**
 * Whether grids animate GIFs. The app root provides it from Settings (autoplay, and data saver on metered
 * networks); false makes grids show stills.
 */
val LocalGifAutoplay = compositionLocalOf { true }

/** A still frame at grid size, when GIPHY sent one. Saved copies have none and keep animating. */
internal val Image.stillUrl: String?
    get() = images?.fixedHeightStill?.url ?: images?.downsizedStill?.url ?: images?.fixedHeightSmallStill?.url

/** What a grid tile loads: the animated rendition, or a still when [animate] is false. */
internal fun Image.gridModel(animate: Boolean): String? = if (animate) gridUrl else stillUrl ?: gridUrl
