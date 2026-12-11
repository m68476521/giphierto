package com.morozco.presentation.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.morozco.core.model.Image
import com.morozco.core.ui.designsystem.components.GifTile
import com.morozco.core.ui.designsystem.components.GifTileSavedBadge
import com.morozco.core.ui.designsystem.components.GiphiertoFilterChip
import com.morozco.core.ui.designsystem.components.GiphiertoMessageState
import com.morozco.core.ui.designsystem.components.GiphiertoStateTone
import com.morozco.core.ui.designsystem.components.SKELETON_TILE_COUNT
import com.morozco.core.ui.designsystem.components.SkeletonGifTile
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.domain.repository.SavedSort
import com.morozco.presentation.R
import com.morozco.presentation.common.LocalGifAutoplay
import com.morozco.presentation.common.fullLineItem
import com.morozco.presentation.common.gridAspectRatio
import com.morozco.presentation.common.gridModel
import com.morozco.presentation.quickpreview.PreviewQuickPreviewPresentation
import com.morozco.presentation.quickpreview.QuickPreviewHost
import com.morozco.presentation.quickpreview.QuickPreviewPresentation
import com.morozco.presentation.quickpreview.QuickPreviewViewModel

private const val GRID_COLUMNS = 2
private const val PREVIEW_GIF_COUNT = 6

private val SortLabels =
    listOf(
        SavedSort.RECENT to R.string.saved_sort_recent,
        SavedSort.OLDEST to R.string.saved_sort_oldest,
        SavedSort.TITLE to R.string.saved_sort_title,
    )

/**
 * Saved (mocks/09-saved-favorites.svg): count badge, sort chips and the saved GIFs with heart badges. Tap opens
 * Detail; long-press opens the quick preview, where unsaving closes the sheet and offers Undo here.
 */
@Composable
fun SavedScreen(
    presentation: SavedPresentation = hiltViewModel<SavedViewModel>(),
    quickPreview: QuickPreviewPresentation = hiltViewModel<QuickPreviewViewModel>(),
    modifier: Modifier = Modifier,
) {
    val state by presentation.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val removedMessage = stringResource(R.string.saved_removed)
    val undoLabel = stringResource(R.string.saved_undo)

    LaunchedEffect(state.recentlyRemoved) {
        if (state.recentlyRemoved == null) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(removedMessage, undoLabel, duration = SnackbarDuration.Short)
        if (result == SnackbarResult.ActionPerformed) presentation.undoRemove() else presentation.dismissRemoved()
    }

    Box(modifier = modifier.fillMaxSize()) {
        SavedContent(state = state, actions = presentation, onPreviewGif = quickPreview::show)
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }

    QuickPreviewHost(presentation = quickPreview, dismissOnUnsave = true)
}

@Composable
private fun SavedContent(
    state: SavedUIState,
    actions: SavedUIActions,
    onPreviewGif: (Image) -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(GRID_COLUMNS),
        horizontalArrangement = Arrangement.spacedBy(spacing.gridGutter),
        verticalItemSpacing = spacing.gridGutter,
        contentPadding = PaddingValues(start = spacing.l, end = spacing.l, bottom = spacing.l),
        modifier = Modifier.fillMaxSize(),
    ) {
        // No count while loading (never flashes "0 GIFs") or when empty (mocks/11-states.svg).
        fullLineItem(key = "header") { SavedHeader(count = state.gifs.size, showCount = state.gifs.isNotEmpty()) }
        when {
            state.isLoading ->
                items(count = SKELETON_TILE_COUNT, contentType = { "skeleton" }) { SkeletonGifTile(index = it) }

            state.gifs.isEmpty() ->
                fullLineItem(key = "empty") {
                    GiphiertoMessageState(
                        icon = GiphiertoIcons.Saved,
                        title = stringResource(R.string.saved_empty_title),
                        body = stringResource(R.string.saved_empty_body),
                        tone = GiphiertoStateTone.Secondary,
                        primaryActionLabel = stringResource(R.string.saved_browse_trending),
                        onPrimaryAction = actions::browseTrending,
                    )
                }

            else -> savedGifs(state = state, actions = actions, onPreviewGif = onPreviewGif)
        }
    }
}

private fun LazyStaggeredGridScope.savedGifs(
    state: SavedUIState,
    actions: SavedUIActions,
    onPreviewGif: (Image) -> Unit,
) {
    fullLineItem(key = "sort") { SortChips(selected = state.sort, onSelect = actions::selectSort) }
    fullLineItem(key = "hint") {
        Text(
            text = stringResource(R.string.saved_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = GiphiertoTheme.spacing.xs),
        )
    }
    items(count = state.gifs.size, key = { state.gifs[it].id }, contentType = { "gif" }) { index ->
        val image = state.gifs[index]
        GifTile(
            model = image.gridModel(LocalGifAutoplay.current),
            contentDescription =
                image.title.takeIf { it.isNotBlank() } ?: stringResource(R.string.gif_fallback_description),
            onClick = { actions.openGif(image) },
            onLongClick = { onPreviewGif(image) },
            aspectRatio = image.gridAspectRatio,
            badge = { GifTileSavedBadge() },
            modifier = Modifier.animateItem(),
        )
    }
}

/** "Saved" with the count pill next to it. */
@Composable
private fun SavedHeader(
    count: Int,
    showCount: Boolean,
) {
    val spacing = GiphiertoTheme.spacing
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.m),
        modifier = Modifier.fillMaxWidth().padding(top = spacing.l, bottom = spacing.s),
    ) {
        Text(
            text = stringResource(R.string.saved_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        if (showCount) {
            Text(
                text = pluralStringResource(R.plurals.saved_count, count, count),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier =
                    Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        .padding(horizontal = spacing.m, vertical = spacing.xs),
            )
        }
    }
}

@Composable
private fun SortChips(
    selected: SavedSort,
    onSelect: (SavedSort) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
        SortLabels.forEach { (sort, label) ->
            GiphiertoFilterChip(
                label = stringResource(label),
                selected = sort == selected,
                onClick = { onSelect(sort) },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun SavedScreenPreview() {
    val gifs = List(PREVIEW_GIF_COUNT) { index -> Image(type = "", id = "$index", url = "", title = "GIF $index") }
    GiphiertoTheme {
        Surface {
            SavedScreen(
                presentation = remember { PreviewSavedPresentation(SavedUIState(isLoading = false, gifs = gifs)) },
                quickPreview = remember { PreviewQuickPreviewPresentation() },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun SavedScreenEmptyPreview() {
    GiphiertoTheme {
        Surface {
            SavedScreen(
                presentation = remember { PreviewSavedPresentation(SavedUIState(isLoading = false)) },
                quickPreview = remember { PreviewQuickPreviewPresentation() },
            )
        }
    }
}
