package com.morozco.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.morozco.core.ui.designsystem.components.GiphiertoSwitch
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoSizes
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

/** An uppercase section label in primary, then its rows on a rounded surfaceContainerLow card. */
@Composable
internal fun SettingsGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.s)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = spacing.m).semantics { heading() },
        )
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(modifier = Modifier.padding(vertical = spacing.xs), content = content)
        }
    }
}

/** Title and optional supporting text, the same in every row. */
@Composable
internal fun SettingsRowText(
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
) {
    Column(modifier = modifier) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        if (body != null) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** The whole row toggles (accessibility: one target, announced as a switch). */
@Composable
internal fun SettingsSwitchRow(
    title: String,
    body: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = GiphiertoSizes.MinTouchTarget)
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
                .padding(horizontal = GiphiertoTheme.spacing.l, vertical = GiphiertoTheme.spacing.s),
    ) {
        SettingsRowText(title = title, body = body, modifier = Modifier.weight(1f))
        GiphiertoSwitch(checked = checked, onCheckedChange = null)
    }
}

/** A tappable row with a chevron. */
@Composable
internal fun SettingsActionRow(
    title: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = GiphiertoSizes.MinTouchTarget)
                .clickable(onClick = onClick)
                .padding(horizontal = GiphiertoTheme.spacing.l, vertical = GiphiertoTheme.spacing.m),
    ) {
        SettingsRowText(title = title, modifier = Modifier.weight(1f))
        Icon(
            imageVector = GiphiertoIcons.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(GiphiertoSizes.SmallIcon),
        )
    }
}

/** A read-only row with its value at the end (Version). */
@Composable
internal fun SettingsValueRow(
    title: String,
    value: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = GiphiertoSizes.MinTouchTarget)
                .padding(horizontal = GiphiertoTheme.spacing.l, vertical = GiphiertoTheme.spacing.m),
    ) {
        SettingsRowText(title = title, modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun SettingsDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(horizontal = GiphiertoTheme.spacing.l),
    )
}
