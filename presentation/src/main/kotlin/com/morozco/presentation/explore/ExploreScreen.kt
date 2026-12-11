package com.morozco.presentation.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.morozco.core.ui.designsystem.components.CategoryCard
import com.morozco.core.ui.designsystem.components.GiphiertoIconButton
import com.morozco.core.ui.designsystem.components.GiphiertoIconButtonStyle
import com.morozco.core.ui.designsystem.components.GiphiertoMessageState
import com.morozco.core.ui.designsystem.components.GiphiertoStateTone
import com.morozco.core.ui.designsystem.components.SkeletonCategoryCard
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R
import com.morozco.presentation.common.LoadError
import com.morozco.presentation.common.RetryWhenBackOnline
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private const val GRID_COLUMNS = 2
private const val SKELETON_CARD_COUNT = 6
private val PreviewCategoryNames =
    listOf("Actions", "Adjectives", "Animals", "Anime", "Art & Design", "Cartoons", "Emotions", "Food & Drink")

/** Explore / Categories (mocks/02-explore-categories.svg): featured hero card plus a 2-column card grid. */
@Composable
fun ExploreScreen(
    presentation: ExplorePresentation = hiltViewModel<ExploreViewModel>(),
    modifier: Modifier = Modifier,
) {
    val state by presentation.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val shuffleFailedMessage = stringResource(R.string.explore_shuffle_failed)

    RetryWhenBackOnline(hasError = state.loadError != null, onRetry = presentation::retry)

    LaunchedEffect(state.shuffleFailed) {
        if (state.shuffleFailed) {
            snackbarHostState.showSnackbar(shuffleFailedMessage)
            presentation.dismissShuffleError()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        ExploreContent(state = state, actions = presentation)
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun ExploreContent(
    state: ExploreUIState,
    actions: ExploreUIActions,
) {
    val spacing = GiphiertoTheme.spacing
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        horizontalArrangement = Arrangement.spacedBy(spacing.gridGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.gridGutter),
        contentPadding = PaddingValues(start = spacing.l, end = spacing.l, bottom = spacing.l),
        modifier = Modifier.fillMaxSize(),
    ) {
        fullLineItem(key = "header") {
            ExploreHeader(isShuffling = state.isShuffling, onShuffle = actions::shuffle)
        }
        when {
            state.isLoading -> {
                fullLineItem(key = "featured-skeleton") { SkeletonCategoryCard(featured = true) }
                items(count = SKELETON_CARD_COUNT, contentType = { "skeleton" }) { SkeletonCategoryCard() }
            }

            state.loadError != null ->
                fullLineItem(key = "error") {
                    LoadError(error = state.loadError, onRetry = actions::retry, onOpenSaved = actions::openSaved)
                }

            state.featured == null ->
                fullLineItem(key = "empty") {
                    GiphiertoMessageState(
                        icon = GiphiertoIcons.NoResults,
                        title = stringResource(R.string.explore_empty_title),
                        body = stringResource(R.string.explore_empty_body),
                        tone = GiphiertoStateTone.Tertiary,
                        primaryActionLabel = stringResource(R.string.explore_try_again),
                        onPrimaryAction = actions::retry,
                    )
                }

            else -> {
                fullLineItem(key = "featured") {
                    ExploreCategoryCard(category = state.featured, onClick = actions::openCategory, featured = true)
                }
                items(items = state.categories, key = { it.nameEncoded }, contentType = { "category" }) { category ->
                    ExploreCategoryCard(category = category, onClick = actions::openCategory)
                }
            }
        }
    }
}

private fun LazyGridScope.fullLineItem(
    key: String,
    content: @Composable () -> Unit,
) {
    item(key = key, contentType = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun ExploreHeader(
    isShuffling: Boolean,
    onShuffle: () -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(top = spacing.l, bottom = spacing.s),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.explore_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.explore_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        GiphiertoIconButton(
            icon = GiphiertoIcons.Shuffle,
            contentDescription = stringResource(R.string.explore_shuffle),
            onClick = onShuffle,
            style = GiphiertoIconButtonStyle.Tonal,
            enabled = !isShuffling,
        )
    }
}

@Composable
private fun ExploreCategoryCard(
    category: ExploreCategory,
    onClick: (ExploreCategory) -> Unit,
    featured: Boolean = false,
) {
    CategoryCard(
        title = category.name,
        subtitle =
            category.topicCount
                .takeIf { it > 0 }
                ?.let { pluralStringResource(R.plurals.explore_topic_count, it, it) },
        model = category.previewUrl,
        onClick = { onClick(category) },
        featured = featured,
        featuredLabel = stringResource(R.string.explore_featured),
    )
}

@Composable
private fun LoadError(
    error: LoadError,
    onRetry: () -> Unit,
    onOpenSaved: () -> Unit,
) {
    val offline = error == LoadError.OFFLINE
    GiphiertoMessageState(
        icon = if (offline) GiphiertoIcons.Offline else GiphiertoIcons.Error,
        title = stringResource(if (offline) R.string.explore_offline_title else R.string.explore_error_title),
        body = stringResource(if (offline) R.string.explore_offline_body else R.string.explore_error_body),
        tone = GiphiertoStateTone.Error,
        primaryActionLabel = stringResource(R.string.explore_try_again),
        onPrimaryAction = onRetry,
        secondaryActionLabel = stringResource(R.string.explore_go_to_saved),
        onSecondaryAction = onOpenSaved,
    )
}

private class PreviewExplorePresentation(
    state: ExploreUIState,
) : ExplorePresentation {
    override val uiState: StateFlow<ExploreUIState> = MutableStateFlow(state)

    override fun openCategory(category: ExploreCategory) = Unit

    override fun shuffle() = Unit

    override fun dismissShuffleError() = Unit

    override fun retry() = Unit

    override fun openSaved() = Unit
}

@ThemePreviews
@Composable
private fun ExploreScreenPreview() {
    val categories =
        PreviewCategoryNames.mapIndexed { index, name ->
            ExploreCategory(name = name, nameEncoded = name, topicCount = 12 + index * 3, previewUrl = null)
        }
    val state =
        ExploreUIState(
            isLoading = false,
            featured =
                ExploreCategory(
                    name = "Reactions",
                    nameEncoded = "reactions",
                    topicCount = 32,
                    previewUrl = null,
                ),
            categories = categories,
        )
    GiphiertoTheme {
        Surface {
            ExploreScreen(presentation = remember { PreviewExplorePresentation(state) })
        }
    }
}

@ThemePreviews
@Composable
private fun ExploreScreenLoadingPreview() {
    GiphiertoTheme {
        Surface {
            ExploreScreen(presentation = remember { PreviewExplorePresentation(ExploreUIState()) })
        }
    }
}
