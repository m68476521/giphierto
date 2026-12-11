package com.morozco.core.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.morozco.core.ui.designsystem.preview.GiphiertoPreview
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoBrand
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoSizes
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

/** 40dp visual container inside a 48dp touch target. [contentDescription] is required: these have no label. */
@Composable
fun GiphiertoIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GiphiertoIconButtonStyle = GiphiertoIconButtonStyle.Standard,
    enabled: Boolean = true,
) {
    val (container, content) =
        when (style) {
            GiphiertoIconButtonStyle.Standard -> Color.Transparent to MaterialTheme.colorScheme.onSurface
            GiphiertoIconButtonStyle.Tonal ->
                MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurface
            GiphiertoIconButtonStyle.OnMedia ->
                GiphiertoTheme.extendedColors.onMediaContainer to GiphiertoTheme.extendedColors.onMedia
        }
    // IconButton already pads its 40dp container out to a 48dp touch target.
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(containerColor = container, contentColor = content),
        shape = CircleShape,
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription, modifier = Modifier.size(GiphiertoSizes.Icon))
    }
}

@ThemePreviews
@Composable
private fun IconButtonsPreview() {
    GiphiertoPreview {
        Row(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
            GiphiertoIconButton(icon = GiphiertoIcons.Back, contentDescription = "Back", onClick = {})
            GiphiertoIconButton(
                icon = GiphiertoIcons.Settings,
                contentDescription = "Settings",
                onClick = {},
                style = GiphiertoIconButtonStyle.Tonal,
            )
            Box(modifier = Modifier.background(GiphiertoBrand.gradient)) {
                GiphiertoIconButton(
                    icon = GiphiertoIcons.Share,
                    contentDescription = "Share",
                    onClick = {},
                    style = GiphiertoIconButtonStyle.OnMedia,
                )
            }
            GiphiertoSwitch(checked = true, onCheckedChange = {})
            GiphiertoSwitch(checked = false, onCheckedChange = {})
        }
    }
}
