package com.morozco.core.ui.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.morozco.core.ui.designsystem.preview.GiphiertoPreview
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoMotion
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

private val StateIllustrationSize = 112.dp
private val StateIconSize = 48.dp
private val StateMaxTextWidth = 320.dp
private val FooterProgressSize = 24.dp

// The highlight band is SHIMMER_WIDTH px wide and sweeps SHIMMER_TRAVEL px, enough to cross a full-width tile.
private const val SHIMMER_WIDTH = 400f
private const val SHIMMER_TRAVEL = 1600f

/** Mixed tile shapes so a loading grid looks like a staggered feed instead of a checkerboard. */
private val SkeletonAspectRatios = listOf(0.76f, 1.07f, 0.89f, 0.67f, 1.23f, 0.8f, 0.94f, 0.73f)

enum class GiphiertoStateTone { Primary, Secondary, Tertiary, Error }

/** A placeholder block with a shimmer sweep (1.2s loop). */
@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
) {
    val colors = GiphiertoTheme.extendedColors
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = GiphiertoMotion.SHIMMER_LOOP_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "shimmerProgress",
    )
    Box(
        modifier =
            modifier
                .clip(shape)
                .background(colors.skeleton)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color.Transparent, colors.skeletonHighlight, Color.Transparent),
                        start = Offset(x = progress * SHIMMER_TRAVEL - SHIMMER_WIDTH, y = 0f),
                        end = Offset(x = progress * SHIMMER_TRAVEL, y = SHIMMER_WIDTH),
                    ),
                ),
    )
}

/** Loading state for a GIF feed: replaces the full-screen spinner. */
@Composable
fun SkeletonGifGrid(
    modifier: Modifier = Modifier,
    columns: Int = 2,
    tileCount: Int = SKELETON_TILE_COUNT,
) {
    val spacing = GiphiertoTheme.spacing
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(columns),
        horizontalArrangement = Arrangement.spacedBy(spacing.gridGutter),
        verticalItemSpacing = spacing.gridGutter,
        userScrollEnabled = false,
        modifier = modifier.semantics { contentDescription = "Loading" },
    ) {
        items(count = tileCount) { index -> SkeletonGifTile(index = index) }
    }
}

/**
 * One loading tile. [index] picks from a fixed set of shapes so a loading grid looks like a staggered feed.
 * Use it to put skeletons inside a screen's own lazy grid; [SkeletonGifGrid] is the standalone version.
 */
@Composable
fun SkeletonGifTile(
    index: Int,
    modifier: Modifier = Modifier,
) {
    SkeletonBox(modifier = modifier.aspectRatio(SkeletonAspectRatios[index % SkeletonAspectRatios.size]))
}

/** How many skeleton tiles fill a phone screen. */
const val SKELETON_TILE_COUNT = 8

/**
 * Full-screen empty / error / offline / no-results state. Every state offers a way forward:
 * pass at least [primaryActionLabel] unless the screen shows its own suggestions underneath.
 */
@Composable
fun GiphiertoMessageState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    tone: GiphiertoStateTone = GiphiertoStateTone.Primary,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val (container, content) =
        when (tone) {
            GiphiertoStateTone.Primary -> scheme.primaryContainer to scheme.onPrimaryContainer
            GiphiertoStateTone.Secondary -> scheme.secondaryContainer to scheme.onSecondaryContainer
            GiphiertoStateTone.Tertiary -> scheme.tertiaryContainer to scheme.onTertiaryContainer
            GiphiertoStateTone.Error -> scheme.errorContainer to scheme.onErrorContainer
        }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth().padding(GiphiertoTheme.spacing.xl),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(StateIllustrationSize).background(container, CircleShape),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = content, modifier = Modifier.size(StateIconSize))
        }
        Spacer(modifier = Modifier.height(GiphiertoTheme.spacing.xl))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = scheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = StateMaxTextWidth),
        )
        Spacer(modifier = Modifier.height(GiphiertoTheme.spacing.s))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = StateMaxTextWidth),
        )
        if (primaryActionLabel != null && onPrimaryAction != null) {
            Spacer(modifier = Modifier.height(GiphiertoTheme.spacing.xl))
            GiphiertoButton(text = primaryActionLabel, onClick = onPrimaryAction)
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(GiphiertoTheme.spacing.s))
            GiphiertoTextButton(text = secondaryActionLabel, onClick = onSecondaryAction)
        }
    }
}

/** Paging append footer while the next page loads. */
@Composable
fun GiphiertoLoadingFooter(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxWidth().padding(GiphiertoTheme.spacing.l),
    ) {
        CircularProgressIndicator(modifier = Modifier.size(FooterProgressSize), strokeWidth = 3.dp)
    }
}

/** Paging append footer when the next page fails: inline retry, items above stay visible. */
@Composable
fun GiphiertoRetryFooter(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retryLabel: String = "Retry",
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().padding(horizontal = GiphiertoTheme.spacing.l),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        GiphiertoTextButton(text = retryLabel, onClick = onRetry, trailingIcon = GiphiertoIcons.Retry)
    }
}

@ThemePreviews
@Composable
private fun SkeletonGifGridPreview() {
    GiphiertoPreview {
        SkeletonGifGrid(modifier = Modifier.height(360.dp))
    }
}

@ThemePreviews
@Composable
private fun MessageStatePreview() {
    GiphiertoPreview {
        GiphiertoMessageState(
            icon = GiphiertoIcons.Offline,
            title = "You're offline",
            body = "We couldn't reach GIPHY. Your saved GIFs are still available.",
            tone = GiphiertoStateTone.Error,
            primaryActionLabel = "Try again",
            onPrimaryAction = {},
            secondaryActionLabel = "Go to Saved",
            onSecondaryAction = {},
        )
    }
}

@ThemePreviews
@Composable
private fun FootersPreview() {
    GiphiertoPreview {
        Column {
            GiphiertoLoadingFooter()
            GiphiertoRetryFooter(message = "Couldn't load more GIFs", onRetry = {})
        }
    }
}
