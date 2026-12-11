package com.morozco.presentation.searchhome

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.morozco.core.ui.designsystem.components.GiphiertoIconButton
import com.morozco.core.ui.designsystem.components.GiphiertoTonalChip
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoSizes
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R

// Suggestion row height from mocks/05-search-suggestions.svg.
private val SuggestionRowHeight = 52.dp

/**
 * Autocomplete (mocks/05-search-suggestions.svg): suggestions with the typed prefix in bold, then related tags.
 * Tapping a row or a tag searches it; the ↖ button only puts the suggestion in the field.
 *
 * Until GIPHY answers (or when it has nothing), the typed [query] is offered as the only row, so there's always
 * something to tap.
 */
@Composable
internal fun SearchSuggestionsContent(
    query: String,
    suggestions: List<String>,
    relatedTags: List<String>,
    onSearch: (String) -> Unit,
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = GiphiertoTheme.spacing
    val rows = suggestions.ifEmpty { listOf(query) }
    LazyColumn(
        contentPadding = PaddingValues(top = spacing.s, bottom = spacing.l),
        modifier = modifier.fillMaxSize(),
    ) {
        items(items = rows, key = { "suggestion-$it" }, contentType = { "suggestion" }) { suggestion ->
            SuggestionRow(
                suggestion = suggestion,
                query = query,
                onClick = { onSearch(suggestion) },
                onInsert = { onInsert(suggestion) },
            )
        }
        if (relatedTags.isNotEmpty()) {
            item(key = "related", contentType = "related") {
                RelatedTags(tags = relatedTags, onClick = onSearch)
            }
        }
    }
}

@Composable
private fun SuggestionRow(
    suggestion: String,
    query: String,
    onClick: () -> Unit,
    onInsert: () -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    val text = remember(suggestion, query) { boldPrefix(suggestion, query) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = SuggestionRowHeight)
                .clickable(onClick = onClick)
                .padding(start = spacing.l, end = spacing.xs),
    ) {
        Icon(
            imageVector = GiphiertoIcons.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(GiphiertoSizes.Icon),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = spacing.l),
        )
        GiphiertoIconButton(
            icon = GiphiertoIcons.InsertSuggestion,
            contentDescription = stringResource(R.string.search_home_insert_suggestion, suggestion),
            onClick = onInsert,
        )
    }
}

@Composable
private fun RelatedTags(
    tags: List<String>,
    onClick: (String) -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.s),
    )
    Text(
        text = stringResource(R.string.search_home_related_tags),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.s).semantics { heading() },
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(spacing.s),
        modifier = Modifier.padding(horizontal = spacing.l),
    ) {
        tags.forEach { tag -> GiphiertoTonalChip(label = tag, onClick = { onClick(tag) }) }
    }
}

/** [suggestion] with the part matching the typed [query] in bold, when it starts with it. */
internal fun boldPrefix(
    suggestion: String,
    query: String,
): AnnotatedString =
    buildAnnotatedString {
        if (query.isNotEmpty() && suggestion.startsWith(query, ignoreCase = true)) {
            withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(suggestion.take(query.length)) }
            append(suggestion.drop(query.length))
        } else {
            append(suggestion)
        }
    }
