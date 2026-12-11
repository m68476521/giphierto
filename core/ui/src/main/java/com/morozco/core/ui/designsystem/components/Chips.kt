package com.morozco.core.ui.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.morozco.core.ui.designsystem.preview.GiphiertoPreview
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoSizes
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

/**
 * Selectable chip (GIFs / Stickers, sort order, content rating, "All" in a category).
 * Selected: filled primary with a check. Unselected: outlined.
 *
 * Pass [leadingIcon] to show an icon while unselected (e.g. the trend arrow on trending-search chips);
 * it's replaced by the check when selected.
 */
@Composable
fun GiphiertoFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val icon = if (selected) GiphiertoIcons.Check else leadingIcon
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        modifier = modifier,
        enabled = enabled,
        leadingIcon = icon?.let { { ChipIcon(it) } },
        shape = CircleShape,
        colors =
            FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surface,
                labelColor = MaterialTheme.colorScheme.onSurface,
                iconColor = MaterialTheme.colorScheme.onSurface,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
            ),
        border =
            FilterChipDefaults.filterChipBorder(
                enabled = enabled,
                selected = selected,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
    )
}

/**
 * Tonal action chip on the secondary container: the rating picker ("PG-13 ⌄"), related tags,
 * "try one of these" suggestions. Use [trailingIcon] = [GiphiertoIcons.ChevronDown] when it opens a menu or sheet.
 */
@Composable
fun GiphiertoTonalChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
) {
    AssistChip(
        onClick = onClick,
        label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        modifier = modifier,
        enabled = enabled,
        leadingIcon = leadingIcon?.let { { ChipIcon(it) } },
        trailingIcon = trailingIcon?.let { { ChipIcon(it) } },
        shape = CircleShape,
        colors =
            AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                leadingIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                trailingIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
        border = null,
    )
}

@Composable
private fun ChipIcon(icon: ImageVector) {
    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(GiphiertoSizes.SmallIcon))
}

@ThemePreviews
@Composable
private fun ChipsPreview() {
    GiphiertoPreview {
        Column(verticalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
            Row(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
                GiphiertoFilterChip(label = "GIFs", selected = true, onClick = {})
                GiphiertoFilterChip(label = "Stickers", selected = false, onClick = {})
                GiphiertoTonalChip(label = "PG-13", onClick = {}, trailingIcon = GiphiertoIcons.ChevronDown)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
                GiphiertoFilterChip(
                    label = "happy friday",
                    selected = false,
                    onClick = {},
                    leadingIcon = GiphiertoIcons.Trending,
                )
                GiphiertoTonalChip(label = "kitten", onClick = {})
            }
        }
    }
}
