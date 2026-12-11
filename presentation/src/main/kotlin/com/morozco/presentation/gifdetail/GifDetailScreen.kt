package com.morozco.presentation.gifdetail

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.morozco.core.model.GifUser
import com.morozco.core.model.Image
import com.morozco.core.ui.ShareUtils
import com.morozco.core.ui.designsystem.components.GifTile
import com.morozco.core.ui.designsystem.components.GiphiertoIconButton
import com.morozco.core.ui.designsystem.components.GiphiertoIconButtonStyle
import com.morozco.core.ui.designsystem.components.GiphiertoSectionHeader
import com.morozco.core.ui.designsystem.components.SkeletonGifTile
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R
import com.morozco.presentation.common.bleedHorizontally
import com.morozco.presentation.common.fullLineItem
import com.morozco.presentation.common.gridAspectRatio
import com.morozco.presentation.common.gridUrl
import kotlinx.coroutines.launch

private const val GRID_COLUMNS = 2
private const val RELATED_SKELETON_COUNT = 6

/**
 * GIF Detail (mocks/07-gif-detail.svg): the GIF edge to edge with its badges, title and creator, Save / Share /
 * Copy link / Open source, tags, and a "More like this" grid. The bottom bar is hidden here (see RedesignApp).
 */
@Composable
fun GifDetailScreen(
    presentation: GifDetailPresentation = hiltViewModel<GifDetailViewModel>(),
    modifier: Modifier = Modifier,
) {
    val state by presentation.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val linkCopied = stringResource(R.string.gif_detail_link_copied)
    val clipboardLabel = stringResource(R.string.gif_detail_clipboard_label)
    val image = state.image
    val sourceUrl = image.sourcePostUrl?.takeIf { it.isNotBlank() }

    val actions =
        GifDetailContentActions(
            presentation = presentation,
            onShare = { image.heroUrl?.let { ShareUtils.shareImage(context, scope, it, image.title) } },
            onCopyLink = {
                context.copyToClipboard(clipboardLabel, image.url)
                scope.launch { snackbarHostState.showSnackbar(linkCopied) }
            },
            onOpen = { context.openUrl(sourceUrl ?: image.url) },
            onOpenProfile = { context.openUrl(it) },
        )

    Box(modifier = modifier.fillMaxSize()) {
        GifDetailContent(state = state, hasSource = sourceUrl != null, actions = actions)
        GiphiertoIconButton(
            icon = GiphiertoIcons.Back,
            contentDescription = stringResource(R.string.gif_detail_back),
            onClick = presentation::navigateBack,
            style = GiphiertoIconButtonStyle.OnMedia,
            modifier = Modifier.padding(GiphiertoTheme.spacing.s),
        )
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/** The ViewModel's actions plus the ones that need a Context (sharing, the clipboard, the browser). */
private class GifDetailContentActions(
    val presentation: GifDetailUIActions,
    val onShare: () -> Unit,
    val onCopyLink: () -> Unit,
    val onOpen: () -> Unit,
    val onOpenProfile: (String) -> Unit,
)

@Composable
private fun GifDetailContent(
    state: GifDetailUIState,
    hasSource: Boolean,
    actions: GifDetailContentActions,
) {
    val spacing = GiphiertoTheme.spacing
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(GRID_COLUMNS),
        horizontalArrangement = Arrangement.spacedBy(spacing.gridGutter),
        verticalItemSpacing = spacing.gridGutter,
        contentPadding = PaddingValues(start = spacing.l, end = spacing.l, bottom = spacing.l),
        modifier = Modifier.fillMaxSize(),
    ) {
        fullLineItem(key = "hero") { GifHero(image = state.image, modifier = Modifier.bleedHorizontally(spacing.l)) }
        fullLineItem(key = "title") {
            GifTitleAndCreator(image = state.image, onOpenProfile = actions.onOpenProfile)
        }
        fullLineItem(key = "actions") {
            Box(modifier = Modifier.padding(vertical = spacing.s)) {
                GifActions(
                    isSaved = state.isSaved,
                    hasSource = hasSource,
                    onToggleSaved = actions.presentation::toggleSaved,
                    onShare = actions.onShare,
                    onCopyLink = actions.onCopyLink,
                    onOpen = actions.onOpen,
                )
            }
        }
        if (state.tags.isNotEmpty()) {
            fullLineItem(key = "tags") { GifTags(tags = state.tags, onClick = actions.presentation::searchTag) }
        }
        if (state.isLoadingRelated || state.related.isNotEmpty()) {
            fullLineItem(key = "related-title") {
                GiphiertoSectionHeader(
                    title = stringResource(R.string.gif_detail_more_like_this),
                    modifier = Modifier.padding(top = spacing.s),
                )
            }
        }
        if (state.isLoadingRelated) {
            items(count = RELATED_SKELETON_COUNT, contentType = { "skeleton" }) { SkeletonGifTile(index = it) }
        } else {
            items(count = state.related.size, key = { state.related[it].id }, contentType = { "gif" }) { index ->
                val related = state.related[index]
                GifTile(
                    model = related.gridUrl,
                    contentDescription =
                        related.title.takeIf { it.isNotBlank() } ?: stringResource(R.string.gif_fallback_description),
                    onClick = { actions.presentation.openGif(related) },
                    aspectRatio = related.gridAspectRatio,
                )
            }
        }
    }
}

private fun Context.copyToClipboard(
    label: String,
    text: String,
) {
    getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
        // No browser installed: nothing sensible to open, so the tap does nothing.
    }
}

@ThemePreviews
@Composable
private fun GifDetailScreenPreview() {
    val image =
        Image(
            type = "gif",
            id = "1",
            url = "https://giphy.com/gifs/1",
            title = "Cat Dance GIF by Mashable",
            rating = "pg-13",
            user = GifUser(username = "mashable", isVerified = true),
            sourceTld = "mashable.com",
        )
    val related = List(RELATED_SKELETON_COUNT) { Image(type = "gif", id = "r$it", url = "", title = "GIF $it") }
    val state =
        GifDetailUIState(
            image = image,
            isSaved = true,
            tags = listOf("cat dance", "cat", "dance", "vibing"),
            related = related,
            isLoadingRelated = false,
        )
    GiphiertoTheme {
        Surface {
            GifDetailScreen(presentation = remember { PreviewGifDetailPresentation(state) })
        }
    }
}
