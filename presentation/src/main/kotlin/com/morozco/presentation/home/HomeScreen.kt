package com.morozco.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.model.Rating
import com.morozco.core.ui.designsystem.components.GiphiertoFilterChip
import com.morozco.core.ui.designsystem.components.GiphiertoLiveBadge
import com.morozco.core.ui.designsystem.components.GiphiertoMessageState
import com.morozco.core.ui.designsystem.components.GiphiertoSearchPill
import com.morozco.core.ui.designsystem.components.GiphiertoSectionHeader
import com.morozco.core.ui.designsystem.components.GiphiertoStateTone
import com.morozco.core.ui.designsystem.components.GiphiertoWordmark
import com.morozco.core.ui.designsystem.components.SkeletonBox
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoSizes
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R
import com.morozco.presentation.common.FeedFilters
import com.morozco.presentation.common.RatingSheet
import com.morozco.presentation.common.RetryWhenBackOnline
import com.morozco.presentation.common.fullLineItem
import com.morozco.presentation.common.gifFeed
import com.morozco.presentation.quickpreview.PreviewQuickPreviewPresentation
import com.morozco.presentation.quickpreview.QuickPreviewHost
import com.morozco.presentation.quickpreview.QuickPreviewPresentation
import com.morozco.presentation.quickpreview.QuickPreviewViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.io.IOException

private const val GRID_COLUMNS = 2
private const val PREVIEW_GIF_COUNT = 6
private val TrendingChipSkeletonWidths = listOf(96.dp, 72.dp, 88.dp, 64.dp)

/**
 * Home / Trending (mocks/01-home-trending.svg). [headerActions] fills the header's trailing slot
 * (the Settings button, plus the design toggle in debug builds).
 */
@Composable
fun HomeScreen(
    presentation: HomePresentation = hiltViewModel<HomeViewModel>(),
    quickPreview: QuickPreviewPresentation = hiltViewModel<QuickPreviewViewModel>(),
    modifier: Modifier = Modifier,
    headerActions: @Composable RowScope.() -> Unit = {},
) {
    val state by presentation.uiState.collectAsState()
    val gifs = presentation.trendingGifs.collectAsLazyPagingItems()
    val gridState = rememberLazyStaggeredGridState()
    val scope = rememberCoroutineScope()
    var showRatingSheet by rememberSaveable { mutableStateOf(false) }

    RetryWhenBackOnline(
        hasError = gifs.loadState.refresh is LoadState.Error || gifs.loadState.append is LoadState.Error,
        onRetry = {
            presentation.retry()
            gifs.retry()
        },
    )

    // A new filter means a new feed, so jump back to the top instead of keeping a stale position.
    val scrollToTop: () -> Unit = { scope.launch { gridState.scrollToItem(0) } }

    HomeContent(
        state = state,
        gifs = gifs,
        gridState = gridState,
        actions = presentation,
        onPreviewGif = quickPreview::show,
        onMediaTypeSelected = {
            presentation.selectMediaType(it)
            scrollToTop()
        },
        onRatingClick = { showRatingSheet = true },
        headerActions = headerActions,
        modifier = modifier,
    )

    QuickPreviewHost(presentation = quickPreview)

    if (showRatingSheet) {
        RatingSheet(
            selected = state.rating,
            onSelect = {
                presentation.selectRating(it)
                showRatingSheet = false
                scrollToTop()
            },
            onDismiss = { showRatingSheet = false },
        )
    }
}

@Composable
private fun HomeContent(
    state: HomeUIState,
    gifs: LazyPagingItems<Image>,
    gridState: LazyStaggeredGridState,
    actions: HomeUIActions,
    onPreviewGif: (Image) -> Unit,
    onMediaTypeSelected: (MediaType) -> Unit,
    onRatingClick: () -> Unit,
    headerActions: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = GiphiertoTheme.spacing
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(GRID_COLUMNS),
        state = gridState,
        horizontalArrangement = Arrangement.spacedBy(spacing.gridGutter),
        verticalItemSpacing = spacing.gridGutter,
        contentPadding = PaddingValues(start = spacing.l, end = spacing.l, bottom = spacing.l),
        modifier = modifier.fillMaxSize(),
    ) {
        fullLineItem(key = "header") { HomeHeader(headerActions = headerActions) }
        fullLineItem(key = "search") {
            GiphiertoSearchPill(
                placeholder = stringResource(R.string.home_search_placeholder),
                onClick = actions::openSearch,
                modifier = Modifier.padding(top = GiphiertoTheme.spacing.s),
            )
        }
        fullLineItem(key = "filters") {
            FeedFilters(
                mediaType = state.mediaType,
                rating = state.rating,
                onMediaTypeSelected = onMediaTypeSelected,
                onRatingClick = onRatingClick,
                modifier = Modifier.padding(top = GiphiertoTheme.spacing.s),
            )
        }
        if (state.isLoadingTrendingSearches) {
            fullLineItem(key = "trending-searches-skeleton") { TrendingSearchesSkeleton() }
        } else if (state.trendingSearches.isNotEmpty()) {
            fullLineItem(key = "trending-searches") {
                TrendingSearches(terms = state.trendingSearches, onClick = actions::openTrendingSearch)
            }
        }
        fullLineItem(key = "feed-title") { FeedTitle() }
        gifFeed(
            gifs = gifs,
            onOpenGif = actions::openGif,
            onPreviewGif = onPreviewGif,
            errorContent = { error ->
                FeedError(
                    error = error,
                    onRetry = {
                        actions.retry()
                        gifs.retry()
                    },
                    onOpenSaved = actions::openSaved,
                )
            },
            emptyContent = {
                GiphiertoMessageState(
                    icon = GiphiertoIcons.NoResults,
                    title = stringResource(R.string.home_empty_title),
                    body = stringResource(R.string.home_empty_body),
                    tone = GiphiertoStateTone.Tertiary,
                    primaryActionLabel = stringResource(R.string.home_try_again),
                    onPrimaryAction = gifs::refresh,
                )
            },
        )
    }
}

@Composable
private fun HomeHeader(headerActions: @Composable RowScope.() -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(top = GiphiertoTheme.spacing.l),
    ) {
        GiphiertoWordmark(modifier = Modifier.weight(1f))
        headerActions()
    }
}

@Composable
private fun TrendingSearches(
    terms: List<String>,
    onClick: (String) -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    Column(modifier = Modifier.padding(top = spacing.s)) {
        GiphiertoSectionHeader(
            title = stringResource(R.string.home_trending_searches),
            leadingIcon = GiphiertoIcons.Hot,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
            items(items = terms, key = { it }) { term ->
                GiphiertoFilterChip(
                    label = term,
                    selected = false,
                    onClick = { onClick(term) },
                    leadingIcon = GiphiertoIcons.Trending,
                )
            }
        }
    }
}

/** Placeholder for the trending-searches section while it loads (mocks/11-states.svg), so the feed doesn't jump. */
@Composable
private fun TrendingSearchesSkeleton() {
    val spacing = GiphiertoTheme.spacing
    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.m),
        modifier = Modifier.padding(top = spacing.m, bottom = spacing.xs),
    ) {
        SkeletonBox(modifier = Modifier.size(width = 160.dp, height = 18.dp), shape = CircleShape)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
            TrendingChipSkeletonWidths.forEach { width ->
                SkeletonBox(
                    modifier = Modifier.size(width = width, height = GiphiertoSizes.ChipHeight),
                    shape = CircleShape,
                )
            }
        }
    }
}

@Composable
private fun FeedTitle() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s),
        modifier = Modifier.padding(top = GiphiertoTheme.spacing.l, bottom = GiphiertoTheme.spacing.xs),
    ) {
        Text(
            text = stringResource(R.string.home_trending_now),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        GiphiertoLiveBadge()
    }
}

@Composable
private fun FeedError(
    error: Throwable,
    onRetry: () -> Unit,
    onOpenSaved: () -> Unit,
) {
    val offline = error is IOException
    GiphiertoMessageState(
        icon = if (offline) GiphiertoIcons.Offline else GiphiertoIcons.Error,
        title = stringResource(if (offline) R.string.home_offline_title else R.string.home_error_title),
        body = stringResource(if (offline) R.string.home_offline_body else R.string.home_error_body),
        tone = GiphiertoStateTone.Error,
        primaryActionLabel = stringResource(R.string.home_try_again),
        onPrimaryAction = onRetry,
        secondaryActionLabel = stringResource(R.string.home_go_to_saved),
        onSecondaryAction = onOpenSaved,
    )
}

private object PreviewHomeActions : HomeUIActions {
    override fun openSearch() = Unit

    override fun selectMediaType(mediaType: MediaType) = Unit

    override fun selectRating(rating: Rating) = Unit

    override fun openTrendingSearch(term: String) = Unit

    override fun openGif(image: Image) = Unit

    override fun openSaved() = Unit

    override fun retry() = Unit
}

private class PreviewHomePresentation(
    gifs: List<Image>,
) : HomePresentation,
    HomeUIActions by PreviewHomeActions {
    override val uiState: StateFlow<HomeUIState> =
        MutableStateFlow(
            HomeUIState(
                trendingSearches = listOf("happy friday", "cat", "mood", "wow", "dance"),
                isLoadingTrendingSearches = false,
            ),
        )
    override val trendingGifs = flowOf(PagingData.from(gifs))
}

@ThemePreviews
@Composable
private fun HomeScreenPreview() {
    val gifs =
        List(PREVIEW_GIF_COUNT) { index ->
            Image(type = "gif", id = "$index", url = "", title = "GIF $index")
        }
    GiphiertoTheme {
        Surface {
            HomeScreen(
                presentation = remember { PreviewHomePresentation(gifs) },
                quickPreview = remember { PreviewQuickPreviewPresentation() },
            )
        }
    }
}
