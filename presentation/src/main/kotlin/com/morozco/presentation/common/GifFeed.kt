package com.morozco.presentation.common

import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.morozco.core.model.Image
import com.morozco.core.ui.designsystem.components.GifTile
import com.morozco.core.ui.designsystem.components.GiphiertoLoadingFooter
import com.morozco.core.ui.designsystem.components.GiphiertoRetryFooter
import com.morozco.core.ui.designsystem.components.SKELETON_TILE_COUNT
import com.morozco.core.ui.designsystem.components.SkeletonGifTile
import com.morozco.presentation.R

/** An item that spans every column of a staggered grid (headers, filters, full-screen states, footers). */
internal fun LazyStaggeredGridScope.fullLineItem(
    key: String,
    content: @Composable () -> Unit,
) {
    item(key = key, contentType = key, span = StaggeredGridItemSpan.FullLine) { content() }
}

/**
 * The body of a paged GIF feed (Home, Search results) for each Paging state: skeleton while the first page loads,
 * [errorContent] or [emptyContent] in place of the grid, tiles, then a loading or inline-retry footer.
 * Tap opens a GIF ([onOpenGif]); long-press previews it ([onPreviewGif], the quick preview sheet).
 */
internal fun LazyStaggeredGridScope.gifFeed(
    gifs: LazyPagingItems<Image>,
    onOpenGif: (Image) -> Unit,
    onPreviewGif: (Image) -> Unit,
    errorContent: @Composable (Throwable) -> Unit,
    emptyContent: @Composable () -> Unit,
) {
    val refresh = gifs.loadState.refresh
    when {
        gifs.itemCount == 0 && refresh is LoadState.Loading ->
            items(count = SKELETON_TILE_COUNT, contentType = { "skeleton" }) { index ->
                SkeletonGifTile(index = index)
            }

        gifs.itemCount == 0 && refresh is LoadState.Error ->
            fullLineItem(key = "error") { errorContent(refresh.error) }

        gifs.itemCount == 0 && refresh is LoadState.NotLoading ->
            fullLineItem(key = "empty") { emptyContent() }

        // No item keys: GIPHY's pages can repeat a GIF across offsets, and duplicate keys crash.
        else ->
            items(count = gifs.itemCount, contentType = { "gif" }) { index ->
                val image = gifs[index]
                GifTile(
                    model = image?.gridModel(LocalGifAutoplay.current),
                    contentDescription =
                        image?.title?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.gif_fallback_description),
                    onClick = { image?.let(onOpenGif) },
                    onLongClick = { image?.let(onPreviewGif) },
                    aspectRatio = image?.gridAspectRatio ?: 1f,
                )
            }
    }

    when (gifs.loadState.append) {
        is LoadState.Loading -> fullLineItem(key = "append-loading") { GiphiertoLoadingFooter() }
        is LoadState.Error ->
            fullLineItem(key = "append-error") {
                GiphiertoRetryFooter(message = stringResource(R.string.gif_load_more_failed), onRetry = gifs::retry)
            }
        is LoadState.NotLoading -> Unit
    }
}
