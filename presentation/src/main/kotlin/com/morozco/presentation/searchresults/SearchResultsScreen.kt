package com.morozco.presentation.searchresults

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.morozco.core.model.Image
import com.morozco.core.model.MediaType
import com.morozco.core.ui.designsystem.components.GiphiertoFilterChip
import com.morozco.core.ui.designsystem.components.GiphiertoMessageState
import com.morozco.core.ui.designsystem.components.GiphiertoSearchField
import com.morozco.core.ui.designsystem.components.GiphiertoStateTone
import com.morozco.core.ui.designsystem.components.GiphiertoTonalChip
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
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
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.NumberFormat

private const val GRID_COLUMNS = 2
private const val PREVIEW_GIF_COUNT = 6

/**
 * Search results (mocks/06-search-results.svg): the query in an editable field, GIFs / Stickers and rating filters,
 * related tags that refine the search in place, the total count and the shared 2-column feed.
 */
@Composable
fun SearchResultsScreen(
    presentation: SearchResultsPresentation = hiltViewModel<SearchResultsViewModel>(),
    quickPreview: QuickPreviewPresentation = hiltViewModel<QuickPreviewViewModel>(),
    modifier: Modifier = Modifier,
) {
    val state by presentation.uiState.collectAsState()
    val gifs = presentation.results.collectAsLazyPagingItems()
    val gridState = rememberLazyStaggeredGridState()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var showRatingSheet by rememberSaveable { mutableStateOf(false) }
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(state.query, TextRange(state.query.length)))
    }

    RetryWhenBackOnline(
        hasError = gifs.loadState.refresh is LoadState.Error || gifs.loadState.append is LoadState.Error,
        onRetry = {
            presentation.retry()
            gifs.retry()
        },
    )

    // A related tag changes the query from outside the field; show it there too.
    LaunchedEffect(state.query) {
        if (field.text.trim() != state.query) field = TextFieldValue(state.query, TextRange(state.query.length))
    }

    // A new request means a new feed, so jump back to the top instead of keeping a stale position.
    val scrollToTop: () -> Unit = { scope.launch { gridState.scrollToItem(0) } }
    val search: (String) -> Unit = { query ->
        focusManager.clearFocus()
        presentation.search(query)
        scrollToTop()
    }

    Column(modifier = modifier.fillMaxSize()) {
        GiphiertoSearchField(
            value = field,
            onValueChange = { field = it },
            onSearch = { search(field.text) },
            placeholder = stringResource(R.string.search_home_placeholder),
            clearContentDescription = stringResource(R.string.search_home_clear_query),
            onNavigateBack = presentation::navigateBack,
            navigateBackContentDescription = stringResource(R.string.search_results_back),
            modifier =
                Modifier
                    .padding(
                        start = GiphiertoTheme.spacing.l,
                        end = GiphiertoTheme.spacing.l,
                        top = GiphiertoTheme.spacing.l,
                    ).focusRequester(focusRequester),
        )
        SearchResultsContent(
            state = state,
            gifs = gifs,
            gridState = gridState,
            actions = presentation,
            onPreviewGif = quickPreview::show,
            onSearch = search,
            onMediaTypeSelected = {
                presentation.selectMediaType(it)
                scrollToTop()
            },
            onRatingClick = { showRatingSheet = true },
            onNewSearch = {
                field = TextFieldValue()
                focusRequester.requestFocus()
            },
        )
    }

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
private fun SearchResultsContent(
    state: SearchResultsUIState,
    gifs: LazyPagingItems<Image>,
    gridState: LazyStaggeredGridState,
    actions: SearchResultsUIActions,
    onPreviewGif: (Image) -> Unit,
    onSearch: (String) -> Unit,
    onMediaTypeSelected: (MediaType) -> Unit,
    onRatingClick: () -> Unit,
    onNewSearch: () -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(GRID_COLUMNS),
        state = gridState,
        horizontalArrangement = Arrangement.spacedBy(spacing.gridGutter),
        verticalItemSpacing = spacing.gridGutter,
        contentPadding = PaddingValues(start = spacing.l, end = spacing.l, bottom = spacing.l),
        modifier = Modifier.fillMaxSize(),
    ) {
        fullLineItem(key = "filters") {
            FeedFilters(
                mediaType = state.mediaType,
                rating = state.rating,
                onMediaTypeSelected = onMediaTypeSelected,
                onRatingClick = onRatingClick,
                modifier = Modifier.padding(top = spacing.s),
            )
        }
        if (state.relatedTags.isNotEmpty()) {
            fullLineItem(key = "related") { RelatedTags(tags = state.relatedTags, onClick = onSearch) }
        }
        val total = state.totalCount
        if (total != null && total > 0) {
            fullLineItem(key = "count") { ResultCount(total = total) }
        }
        gifFeed(
            gifs = gifs,
            onOpenGif = actions::openGif,
            onPreviewGif = onPreviewGif,
            errorContent = { error ->
                ResultsError(
                    error = error,
                    onRetry = {
                        actions.retry()
                        gifs.retry()
                    },
                    onOpenSaved = actions::openSaved,
                )
            },
            emptyContent = {
                NoResults(state = state, onSearch = onSearch, onNewSearch = onNewSearch)
            },
        )
    }
}

/** "Related" label followed by a scrollable row of tags; tapping one searches it in place. */
@Composable
private fun RelatedTags(
    tags: List<String>,
    onClick: (String) -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.search_results_related),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = spacing.s),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
            items(items = tags, key = { it }) { tag ->
                GiphiertoFilterChip(label = tag, selected = false, onClick = { onClick(tag) })
            }
        }
    }
}

@Composable
private fun ResultCount(total: Int) {
    val formatted = remember(total) { NumberFormat.getIntegerInstance().format(total) }
    Text(
        text = pluralStringResource(R.plurals.search_results_count, total, formatted),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = GiphiertoTheme.spacing.s, bottom = GiphiertoTheme.spacing.xs),
    )
}

/**
 * No results (mocks/11-states.svg): related tags as ways forward when there are any; otherwise "New search"
 * empties the field and focuses it.
 */
@Composable
private fun NoResults(
    state: SearchResultsUIState,
    onSearch: (String) -> Unit,
    onNewSearch: () -> Unit,
) {
    val hasSuggestions = state.relatedTags.isNotEmpty()
    val titleRes =
        if (state.mediaType == MediaType.STICKERS) {
            R.string.search_results_no_stickers_title
        } else {
            R.string.search_results_no_gifs_title
        }
    val bodyRes =
        if (hasSuggestions) R.string.search_results_no_results_try else R.string.search_results_no_results_body
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GiphiertoMessageState(
            icon = GiphiertoIcons.NoResults,
            title = stringResource(titleRes, state.query),
            body = stringResource(bodyRes),
            tone = GiphiertoStateTone.Tertiary,
            primaryActionLabel = if (hasSuggestions) null else stringResource(R.string.search_results_new_search),
            onPrimaryAction = if (hasSuggestions) null else onNewSearch,
        )
        if (hasSuggestions) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s, Alignment.CenterHorizontally),
            ) {
                state.relatedTags.forEach { tag -> GiphiertoTonalChip(label = tag, onClick = { onSearch(tag) }) }
            }
        }
    }
}

@Composable
private fun ResultsError(
    error: Throwable,
    onRetry: () -> Unit,
    onOpenSaved: () -> Unit,
) {
    val offline = error is IOException
    GiphiertoMessageState(
        icon = if (offline) GiphiertoIcons.Offline else GiphiertoIcons.Error,
        title =
            stringResource(
                if (offline) R.string.search_results_offline_title else R.string.search_results_error_title,
            ),
        body =
            stringResource(
                if (offline) R.string.search_results_offline_body else R.string.search_results_error_body,
            ),
        tone = GiphiertoStateTone.Error,
        primaryActionLabel = stringResource(R.string.search_results_try_again),
        onPrimaryAction = onRetry,
        secondaryActionLabel = stringResource(R.string.search_results_go_to_saved),
        onSecondaryAction = onOpenSaved,
    )
}

@ThemePreviews
@Composable
private fun SearchResultsScreenPreview() {
    val gifs = List(PREVIEW_GIF_COUNT) { index -> Image(type = "gif", id = "$index", url = "", title = "GIF $index") }
    val state =
        SearchResultsUIState(
            query = "cat dance",
            relatedTags = listOf("kitten", "vibing", "party", "meow"),
            totalCount = 1204,
        )
    GiphiertoTheme {
        Surface {
            SearchResultsScreen(
                presentation = remember { PreviewSearchResultsPresentation(state, gifs) },
                quickPreview = remember { PreviewQuickPreviewPresentation() },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun SearchResultsNoResultsPreview() {
    val state =
        SearchResultsUIState(query = "xyzzyqq", relatedTags = listOf("funny", "reaction", "wow"), totalCount = 0)
    GiphiertoTheme {
        Surface {
            SearchResultsScreen(
                presentation = remember { PreviewSearchResultsPresentation(state, emptyList()) },
                quickPreview = remember { PreviewQuickPreviewPresentation() },
            )
        }
    }
}
