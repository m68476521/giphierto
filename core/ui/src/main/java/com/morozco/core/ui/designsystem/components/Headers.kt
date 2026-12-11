package com.morozco.core.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.morozco.core.ui.designsystem.preview.GiphiertoPreview
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoBrand
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoSizes
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

private const val WORDMARK = "giphierto"
private val LiveDotSize = 8.dp

/** The "giphierto" wordmark in the brand gradient. */
@Composable
fun GiphiertoWordmark(modifier: Modifier = Modifier) {
    Text(
        text = WORDMARK,
        style = MaterialTheme.typography.headlineMedium.copy(brush = GiphiertoBrand.gradient),
        modifier = modifier.semantics { heading() },
    )
}

/**
 * Search entry on Home: looks like a field but is a button that opens the Search tab.
 * The real text field (focus, autocomplete) belongs to the Search screen.
 */
@Composable
fun GiphiertoSearchPill(
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.fillMaxWidth().heightIn(min = GiphiertoSizes.SearchPillHeight),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = GiphiertoTheme.spacing.l),
        ) {
            Icon(imageVector = GiphiertoIcons.Search, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(GiphiertoTheme.spacing.m))
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Section title with an optional leading icon (in secondary) and a trailing text action ("See all"). */
@Composable
fun GiphiertoSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().heightIn(min = GiphiertoSizes.MinTouchTarget),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(GiphiertoSizes.SmallIcon),
            )
            Spacer(modifier = Modifier.width(GiphiertoTheme.spacing.s))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (actionLabel != null && onAction != null) {
            GiphiertoTextButton(text = actionLabel, onClick = onAction)
        }
    }
}

/** "● LIVE" marker next to a feed title. */
@Composable
fun GiphiertoLiveBadge(
    modifier: Modifier = Modifier,
    label: String = "LIVE",
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.xs),
        modifier = modifier,
    ) {
        Box(modifier = Modifier.size(LiveDotSize).background(MaterialTheme.colorScheme.tertiary, CircleShape))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
    }
}

/** Small uppercase pill for metadata on top of media ("PG-13", "GIF"). */
@Composable
fun GiphiertoMediaBadge(
    label: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = GiphiertoTheme.extendedColors.onMedia,
        modifier =
            modifier
                .background(GiphiertoTheme.extendedColors.onMediaContainer, CircleShape)
                .padding(horizontal = GiphiertoTheme.spacing.m, vertical = GiphiertoTheme.spacing.xs),
    )
}

@ThemePreviews
@Composable
private fun HeadersPreview() {
    GiphiertoPreview {
        Column(verticalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.m)) {
            GiphiertoWordmark()
            GiphiertoSearchPill(placeholder = "Search GIFs, stickers, vibes…", onClick = {})
            GiphiertoSectionHeader(title = "Trending searches", leadingIcon = GiphiertoIcons.Hot)
            GiphiertoSectionHeader(title = "Recent", actionLabel = "Clear all", onAction = {})
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s),
            ) {
                Text(text = "Trending now", style = MaterialTheme.typography.titleLarge)
                GiphiertoLiveBadge()
            }
            Box(modifier = Modifier.background(GiphiertoBrand.gradient).padding(GiphiertoTheme.spacing.s)) {
                GiphiertoMediaBadge(label = "PG-13")
            }
        }
    }
}
