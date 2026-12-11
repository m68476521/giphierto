package com.morozco.core.ui.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.morozco.core.ui.designsystem.preview.GiphiertoPreview
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

private val SearchFieldHeight = 52.dp

/**
 * The real search input (the Search tab), as opposed to [GiphiertoSearchPill], which only opens it.
 * Pill-shaped on surfaceContainerHigh, outlined in primary while focused. The keyboard's action is "Search" and
 * calls [onSearch]; a clear button empties the field once there's text.
 *
 * Takes a [TextFieldValue] so callers can set the text and the cursor together (inserting a suggestion puts the
 * cursor at its end). Pass [onNavigateBack] to swap the leading search icon for a back button (autocomplete mode).
 */
@Composable
fun GiphiertoSearchField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    onSearch: () -> Unit,
    placeholder: String,
    clearContentDescription: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigateBackContentDescription: String? = null,
) {
    val container = MaterialTheme.colorScheme.surfaceContainerHigh
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().heightIn(min = SearchFieldHeight),
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = { Text(text = placeholder, style = MaterialTheme.typography.bodyLarge) },
        leadingIcon = {
            if (onNavigateBack != null) {
                GiphiertoIconButton(
                    icon = GiphiertoIcons.Back,
                    contentDescription = navigateBackContentDescription.orEmpty(),
                    onClick = onNavigateBack,
                )
            } else {
                Icon(imageVector = GiphiertoIcons.Search, contentDescription = null)
            }
        },
        trailingIcon =
            if (value.text.isNotEmpty()) {
                {
                    GiphiertoIconButton(
                        icon = GiphiertoIcons.Close,
                        contentDescription = clearContentDescription,
                        onClick = { onValueChange(TextFieldValue()) },
                    )
                }
            } else {
                null
            },
        singleLine = true,
        shape = CircleShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = container,
                unfocusedContainerColor = container,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Transparent,
                focusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
    )
}

@ThemePreviews
@Composable
private fun SearchFieldPreview() {
    GiphiertoPreview {
        Column(verticalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.m)) {
            GiphiertoSearchField(
                value = TextFieldValue(),
                onValueChange = {},
                onSearch = {},
                placeholder = "Search GIPHY",
                clearContentDescription = "Clear",
            )
            GiphiertoSearchField(
                value = TextFieldValue("cat"),
                onValueChange = {},
                onSearch = {},
                placeholder = "Search GIPHY",
                clearContentDescription = "Clear",
                onNavigateBack = {},
                navigateBackContentDescription = "Back",
            )
        }
    }
}
