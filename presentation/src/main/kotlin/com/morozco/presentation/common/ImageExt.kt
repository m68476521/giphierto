package com.morozco.presentation.common

import com.morozco.core.model.Image
import com.morozco.core.ui.designsystem.components.DEFAULT_GIF_ASPECT_RATIO

/** Smallest animated rendition that still looks sharp in a 2-column grid. */
internal val Image.gridUrl: String?
    get() =
        images?.fixedWidth?.webp
            ?: images?.fixedWidth?.url
            ?: images?.fixedHeightDownsampled?.url
            ?: images?.original?.url

/** Original-size rendition, for Detail and for sharing the file; grids use the smaller one. */
internal val Image.heroUrl: String?
    get() = images?.original?.url ?: images?.fixedWidth?.url

/** Width / height of the grid rendition, so tiles are sized before the GIF loads. */
internal val Image.gridAspectRatio: Float
    get() {
        val width =
            images
                ?.fixedWidth
                ?.width
                ?.toFloatOrNull()
                ?.takeIf { it > 0f }
        val height =
            images
                ?.fixedWidth
                ?.height
                ?.toFloatOrNull()
                ?.takeIf { it > 0f }
        return if (width != null && height != null) width / height else DEFAULT_GIF_ASPECT_RATIO
    }
