package com.morozco.presentation.category

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.morozco.core.ui.designsystem.components.GifTile
import com.morozco.core.ui.designsystem.components.GiphiertoMessageState
import com.morozco.core.ui.designsystem.components.GiphiertoSectionHeader
import com.morozco.core.ui.designsystem.components.GiphiertoStateTone
import com.morozco.core.ui.designsystem.components.SkeletonBox
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoBrand
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R
import com.morozco.presentation.common.LoadError
import com.morozco.presentation.common.RetryWhenBackOnline
import com.morozco.presentation.common.bleedHorizontally
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private const val GRID_COLUMNS = 3
private const val SKELETON_TILE_COUNT = 12

private val PreviewTopicNames =
    listOf("Cat", "Dog", "Panda", "Sloth", "Otter", "Penguin", "Fox", "Owl", "Corgi", "Bunny", "Duck", "Llama")

/**
 * Category → Subcategories (mocks/03-category-detail.svg): the category GIF as a hero that scrolls away under a
 * sheet of topic tiles. Once the hero is gone, the floating back/share buttons become a solid top bar with the title.
 */
@Composable
fun CategoryScreen(
    presentation: CategoryPresentation = hiltViewModel<CategoryViewModel>(),
    modifier: Modifier = Modifier,
) {
    val state by presentation.uiState.collectAsState()
    val gridState = rememberLazyGridState()
    val context = LocalContext.current
    val shareTitle = stringResource(R.string.category_share)

    RetryWhenBackOnline(hasError = state.loadError != null, onRetry = presentation::retry)

    val onShare = {
        val send =
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, state.title)
                putExtra(Intent.EXTRA_TEXT, state.shareUrl)
            }
        context.startActivity(Intent.createChooser(send, shareTitle))
    }

    Box(modifier = modifier.fillMaxSize()) {
        CategoryContent(state = state, gridState = gridState, actions = presentation)
        CategoryTopBar(
            title = state.title,
            gridState = gridState,
            onBack = presentation::navigateBack,
            onShare = onShare,
        )
    }
}

@Composable
private fun CategoryContent(
    state: CategoryUIState,
    gridState: LazyGridState,
    actions: CategoryUIActions,
) {
    val spacing = GiphiertoTheme.spacing
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        state = gridState,
        horizontalArrangement = Arrangement.spacedBy(spacing.gridGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.gridGutter),
        contentPadding = PaddingValues(start = spacing.l, end = spacing.l, bottom = spacing.l),
        modifier = Modifier.fillMaxSize(),
    ) {
        fullLineItem(key = "hero") {
            CategoryHero(
                state = state,
                scrollOffset = {
                    if (gridState.firstVisibleItemIndex == 0) gridState.firstVisibleItemScrollOffset else 0
                },
                modifier = Modifier.bleedHorizontally(spacing.l),
            )
        }
        when {
            state.isLoading ->
                items(count = SKELETON_TILE_COUNT, contentType = { "skeleton" }) {
                    SkeletonBox(modifier = Modifier.aspectRatio(1f))
                }

            state.loadError != null ->
                fullLineItem(key = "error") {
                    LoadErrorState(error = state.loadError, onRetry = actions::retry, onOpenSaved = actions::openSaved)
                }

            state.topics.isEmpty() ->
                fullLineItem(key = "empty") {
                    GiphiertoMessageState(
                        icon = GiphiertoIcons.NoResults,
                        title = stringResource(R.string.category_empty_title),
                        body = stringResource(R.string.category_empty_body, state.title),
                        tone = GiphiertoStateTone.Tertiary,
                        primaryActionLabel = stringResource(R.string.category_back_to_explore),
                        onPrimaryAction = actions::navigateBack,
                    )
                }

            else -> {
                fullLineItem(key = "section-title") {
                    GiphiertoSectionHeader(title = stringResource(R.string.category_popular_in, state.title))
                }
                items(items = state.topics, key = { it.nameEncoded }, contentType = { "topic" }) { topic ->
                    TopicTile(topic = topic, onClick = { actions.openTopic(topic) })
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

/** Square topic tile: the topic's GIF with its name on a scrim. */
@Composable
private fun TopicTile(
    topic: CategoryTopic,
    onClick: () -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    GifTile(
        model = topic.previewUrl,
        // The visible name below labels the tile.
        contentDescription = null,
        onClick = onClick,
        aspectRatio = 1f,
        badge = {
            Box(modifier = Modifier.matchParentSize().background(GiphiertoBrand.mediaScrim))
            Text(
                text = topic.name,
                style = MaterialTheme.typography.labelLarge,
                color = GiphiertoTheme.extendedColors.onMedia,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier
                        .align(
                            Alignment.BottomStart,
                        ).padding(horizontal = spacing.s + spacing.xxs, vertical = spacing.s),
            )
        },
    )
}

@Composable
private fun LoadErrorState(
    error: LoadError,
    onRetry: () -> Unit,
    onOpenSaved: () -> Unit,
) {
    val offline = error == LoadError.OFFLINE
    GiphiertoMessageState(
        icon = if (offline) GiphiertoIcons.Offline else GiphiertoIcons.Error,
        title = stringResource(if (offline) R.string.category_offline_title else R.string.category_error_title),
        body = stringResource(if (offline) R.string.category_offline_body else R.string.category_error_body),
        tone = GiphiertoStateTone.Error,
        primaryActionLabel = stringResource(R.string.category_try_again),
        onPrimaryAction = onRetry,
        secondaryActionLabel = stringResource(R.string.category_go_to_saved),
        onSecondaryAction = onOpenSaved,
    )
}

private class PreviewCategoryPresentation(
    state: CategoryUIState,
) : CategoryPresentation {
    override val uiState: StateFlow<CategoryUIState> = MutableStateFlow(state)

    override fun navigateBack() = Unit

    override fun openTopic(topic: CategoryTopic) = Unit

    override fun retry() = Unit

    override fun openSaved() = Unit
}

private val PreviewState =
    CategoryUIState(title = "Animals", heroUrl = null, shareUrl = "https://giphy.com/categories/animals")

@ThemePreviews
@Composable
private fun CategoryScreenPreview() {
    val topics =
        PreviewTopicNames.map { name ->
            CategoryTopic(name = name, query = name.lowercase(), nameEncoded = name.lowercase(), previewUrl = null)
        }
    GiphiertoTheme {
        Surface {
            CategoryScreen(
                presentation =
                    remember { PreviewCategoryPresentation(PreviewState.copy(isLoading = false, topics = topics)) },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun CategoryScreenLoadingPreview() {
    GiphiertoTheme {
        Surface {
            CategoryScreen(presentation = remember { PreviewCategoryPresentation(PreviewState) })
        }
    }
}
