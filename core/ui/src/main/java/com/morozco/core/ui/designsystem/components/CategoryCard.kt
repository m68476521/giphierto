package com.morozco.core.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.morozco.core.ui.designsystem.preview.GiphiertoPreview
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoBrand
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

/** Card heights from mocks/02-explore-categories.svg. */
val CategoryCardHeight = 116.dp
val FeaturedCategoryCardHeight = 168.dp

private const val BADGE_ALPHA = 0.22f
private const val SUBTITLE_ALPHA = 0.85f

/**
 * A category on top of its preview GIF, with a bottom scrim so the label is always legible.
 *
 * [featured] makes the hero variant (taller, larger title) and shows [featuredLabel] as a pill in the top-start
 * corner. [height] overrides the variant's default (the Search tab's carousel uses smaller cards). The GIF is
 * decorative: the title is the card's accessible name.
 */
@Composable
fun CategoryCard(
    title: String,
    subtitle: String?,
    model: Any?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    featuredLabel: String? = null,
    height: Dp = if (featured) FeaturedCategoryCardHeight else CategoryCardHeight,
) {
    val spacing = GiphiertoTheme.spacing
    val onMedia = GiphiertoTheme.extendedColors.onMedia
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(height)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(role = Role.Button, onClick = onClick),
    ) {
        AsyncImage(
            model = model,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(modifier = Modifier.fillMaxSize().background(GiphiertoBrand.mediaScrim))
        if (featured && featuredLabel != null) {
            Text(
                text = featuredLabel,
                style = MaterialTheme.typography.labelSmall,
                color = onMedia,
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(spacing.l)
                        .background(onMedia.copy(alpha = BADGE_ALPHA), CircleShape)
                        .padding(horizontal = spacing.m, vertical = spacing.xs),
            )
        }
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(if (featured) spacing.l else spacing.m),
        ) {
            Text(
                text = title,
                style = if (featured) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                color = onMedia,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = onMedia.copy(alpha = SUBTITLE_ALPHA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Loading placeholder with the same footprint as [CategoryCard]. */
@Composable
fun SkeletonCategoryCard(
    modifier: Modifier = Modifier,
    featured: Boolean = false,
) {
    SkeletonBox(
        modifier = modifier.fillMaxWidth().height(if (featured) FeaturedCategoryCardHeight else CategoryCardHeight),
        shape = MaterialTheme.shapes.large,
    )
}

@ThemePreviews
@Composable
private fun CategoryCardPreview() {
    GiphiertoPreview {
        // No network in previews: the placeholder colour shows, as it does while a GIF loads.
        Column(verticalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.gridGutter)) {
            CategoryCard(
                title = "Reactions",
                subtitle = "32 topics",
                model = null,
                onClick = {},
                featured = true,
                featuredLabel = "FEATURED",
            )
            Row(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.gridGutter)) {
                CategoryCard(
                    title = "Animals",
                    subtitle = "18 topics",
                    model = null,
                    onClick = {},
                    modifier = Modifier.width(160.dp),
                )
                SkeletonCategoryCard(modifier = Modifier.width(160.dp))
            }
        }
    }
}
