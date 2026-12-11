package com.morozco.core.ui.designsystem.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.morozco.core.ui.designsystem.preview.GiphiertoPreview
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoBrand
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

/** Used until the Image model carries rendition dimensions (REDESIGN_PLAN.md Phase 0). */
const val DEFAULT_GIF_ASPECT_RATIO = 1f

private val HeartBadgeSize = 28.dp
private val HeartBadgeIconSize = 16.dp
private const val PREVIEW_PORTRAIT_RATIO = 0.75f

/**
 * A GIF in a grid: 14dp radius, placeholder in surfaceContainerHigh while loading.
 *
 * [aspectRatio] (width / height) sizes the tile before the GIF loads, so staggered grids never reflow.
 * [contentDescription] should be the GIF's title (accessibility).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GifTile(
    model: Any?,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    aspectRatio: Float = DEFAULT_GIF_ASPECT_RATIO,
    onLongClick: (() -> Unit)? = null,
    badge: (@Composable BoxScope.() -> Unit)? = null,
) {
    Box(
        modifier =
            modifier
                .aspectRatio(aspectRatio)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        badge?.invoke(this)
    }
}

/** Heart badge for saved GIFs, placed in the tile's top-end corner. Pass it as [GifTile]'s `badge`. */
@Composable
fun BoxScope.GifTileSavedBadge() {
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .align(Alignment.TopEnd)
                .padding(GiphiertoTheme.spacing.s)
                .size(HeartBadgeSize)
                .background(GiphiertoTheme.extendedColors.onMediaContainer, CircleShape),
    ) {
        Icon(
            imageVector = GiphiertoIcons.SavedSelected,
            contentDescription = null,
            tint = GiphiertoTheme.extendedColors.onMedia,
            modifier = Modifier.size(HeartBadgeIconSize),
        )
    }
}

@ThemePreviews
@Composable
private fun GifTilePreview() {
    GiphiertoPreview {
        Row(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.gridGutter)) {
            // No network in previews: the placeholder colour shows, as it does while a GIF loads.
            GifTile(model = null, contentDescription = "Loading GIF", onClick = {}, modifier = Modifier.width(120.dp))
            Box(
                modifier =
                    Modifier
                        .width(120.dp)
                        .aspectRatio(PREVIEW_PORTRAIT_RATIO)
                        .clip(MaterialTheme.shapes.medium),
            ) {
                Box(modifier = Modifier.fillMaxSize().background(GiphiertoBrand.gradient))
                GifTileSavedBadge()
            }
        }
    }
}
