package com.morozco.core.ui.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.morozco.core.ui.designsystem.preview.GiphiertoPreview
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoSizes
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

private val ButtonContentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp)

/** Primary action: one per screen (e.g. "Saved" on Detail, "Try again" on the offline state). */
@Composable
fun GiphiertoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = GiphiertoSizes.ButtonHeight),
        enabled = enabled,
        shape = CircleShape,
        contentPadding = ButtonContentPadding,
    ) {
        ButtonContent(text = text, leadingIcon = leadingIcon)
    }
}

/** Secondary emphasis. Uses the secondary (pink) container, as in the mocks. */
@Composable
fun GiphiertoTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = GiphiertoSizes.ButtonHeight),
        enabled = enabled,
        shape = CircleShape,
        contentPadding = ButtonContentPadding,
        colors =
            ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
    ) {
        ButtonContent(text = text, leadingIcon = leadingIcon)
    }
}

@Composable
fun GiphiertoOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = GiphiertoSizes.ButtonHeight),
        enabled = enabled,
        shape = CircleShape,
        contentPadding = ButtonContentPadding,
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
    ) {
        ButtonContent(text = text, leadingIcon = leadingIcon)
    }
}

/** Lowest emphasis, e.g. "Go to Saved" under the offline state or "Open details" in the preview sheet. */
@Composable
fun GiphiertoTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: ImageVector? = null,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = GiphiertoSizes.ButtonHeight),
        enabled = enabled,
        shape = CircleShape,
    ) {
        Text(text = text, style = MaterialTheme.typography.titleSmall)
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(GiphiertoTheme.spacing.xs))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                modifier = Modifier.size(GiphiertoSizes.SmallIcon),
            )
        }
    }
}

@Composable
private fun RowScope.ButtonContent(
    text: String,
    leadingIcon: ImageVector?,
) {
    if (leadingIcon != null) {
        Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(GiphiertoSizes.SmallIcon))
        Spacer(modifier = Modifier.width(GiphiertoTheme.spacing.s))
    }
    Text(text = text, style = MaterialTheme.typography.titleSmall)
}

@ThemePreviews
@Composable
private fun ButtonsPreview() {
    GiphiertoPreview {
        Column(verticalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
            Row(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
                GiphiertoButton(text = "Filled", onClick = {})
                GiphiertoTonalButton(text = "Tonal", onClick = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
                GiphiertoOutlinedButton(text = "Outlined", onClick = {})
                GiphiertoButton(text = "Saved", onClick = {}, leadingIcon = GiphiertoIcons.SavedSelected)
            }
            GiphiertoTextButton(text = "Open details", onClick = {}, trailingIcon = GiphiertoIcons.ChevronRight)
        }
    }
}
