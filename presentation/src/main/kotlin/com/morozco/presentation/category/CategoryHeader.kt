package com.morozco.presentation.category

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.morozco.core.ui.designsystem.components.GiphiertoIconButton
import com.morozco.core.ui.designsystem.components.GiphiertoIconButtonStyle
import com.morozco.core.ui.designsystem.theme.GiphiertoBrand
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R

private const val HERO_PARALLAX = 0.5f
private const val SUBTITLE_ALPHA = 0.88f

// Sizes from mocks/03-category-detail.svg.
private val HeroHeight = 280.dp
private val SheetOverlap = 24.dp
private val SheetHandleWidth = 32.dp
private val SheetHandleHeight = 4.dp
private val TopBarHeight = 64.dp

/** Lets a full-line grid item ignore the grid's horizontal content padding, so the hero is edge to edge. */
internal fun Modifier.bleedHorizontally(bleed: Dp): Modifier =
    layout { measurable, constraints ->
        val extra = (bleed * 2).roundToPx()
        val width = constraints.maxWidth + extra
        val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
        layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
    }

/** Category GIF with the title on a scrim, and the top of the topic sheet overlapping its bottom edge. */
@Composable
internal fun CategoryHero(
    state: CategoryUIState,
    scrollOffset: () -> Int,
    modifier: Modifier = Modifier,
) {
    val spacing = GiphiertoTheme.spacing
    val onMedia = GiphiertoTheme.extendedColors.onMedia
    Box(modifier = modifier.fillMaxWidth().height(HeroHeight)) {
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .graphicsLayer { translationY = scrollOffset() * HERO_PARALLAX }
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            AsyncImage(
                model = state.heroUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(modifier = Modifier.matchParentSize().background(GiphiertoBrand.mediaScrim))
        }
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = spacing.l, end = spacing.l, bottom = SheetOverlap + spacing.s),
        ) {
            Text(
                text = state.title,
                style = MaterialTheme.typography.displaySmall,
                color = onMedia,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            if (state.topics.isNotEmpty()) {
                Text(
                    text =
                        pluralStringResource(R.plurals.category_topic_summary, state.topics.size, state.topics.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = onMedia.copy(alpha = SUBTITLE_ALPHA),
                )
            }
        }
        SheetTop(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/** The sheet's rounded top edge and drag handle (decorative: the sheet scrolls with the grid). */
@Composable
private fun SheetTop(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            modifier
                .fillMaxWidth()
                .height(SheetOverlap)
                .background(
                    MaterialTheme.colorScheme.surface,
                    RoundedCornerShape(topStart = SheetOverlap, topEnd = SheetOverlap),
                ),
    ) {
        Box(
            modifier =
                Modifier
                    .size(width = SheetHandleWidth, height = SheetHandleHeight)
                    .background(MaterialTheme.colorScheme.outlineVariant, CircleShape),
        )
    }
}

/** Floating buttons over the hero; a solid bar with the title once the hero has scrolled away. */
@Composable
internal fun CategoryTopBar(
    title: String,
    gridState: LazyGridState,
    onBack: () -> Unit,
    onShare: () -> Unit,
) {
    val collapseThreshold = with(LocalDensity.current) { (HeroHeight - TopBarHeight).roundToPx() }
    val collapsed by remember(gridState, collapseThreshold) {
        derivedStateOf {
            gridState.firstVisibleItemIndex > 0 || gridState.firstVisibleItemScrollOffset > collapseThreshold
        }
    }
    val container by animateColorAsState(
        targetValue = if (collapsed) MaterialTheme.colorScheme.surface else Color.Transparent,
        label = "topBarContainer",
    )
    val titleAlpha by animateFloatAsState(targetValue = if (collapsed) 1f else 0f, label = "topBarTitle")
    val buttonStyle = if (collapsed) GiphiertoIconButtonStyle.Standard else GiphiertoIconButtonStyle.OnMedia
    val spacing = GiphiertoTheme.spacing

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(TopBarHeight)
                .background(container)
                .padding(horizontal = spacing.s),
    ) {
        GiphiertoIconButton(
            icon = GiphiertoIcons.Back,
            contentDescription = stringResource(R.string.category_back),
            onClick = onBack,
            style = buttonStyle,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = spacing.s).alpha(titleAlpha),
        )
        GiphiertoIconButton(
            icon = GiphiertoIcons.Share,
            contentDescription = stringResource(R.string.category_share),
            onClick = onShare,
            style = buttonStyle,
        )
    }
}
