package com.morozco.presentation.searchhome

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.morozco.core.ui.designsystem.components.CategoryCard
import com.morozco.core.ui.designsystem.components.GiphiertoFilterChip
import com.morozco.core.ui.designsystem.components.GiphiertoIconButton
import com.morozco.core.ui.designsystem.components.GiphiertoSearchField
import com.morozco.core.ui.designsystem.components.GiphiertoSectionHeader
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoSizes
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.presentation.R
import com.morozco.presentation.explore.ExploreCategory

// Carousel card size from mocks/04-search-idle.svg.
private val CarouselCardWidth = 140.dp
private val CarouselCardHeight = 92.dp

/**
 * Search tab. Idle (mocks/04-search-idle.svg): recent searches, trending searches and a category carousel.
 * From two typed characters on, autocomplete (mocks/05-search-suggestions.svg) replaces them; back (the field's
 * arrow or the system gesture) clears the field and returns to idle.
 *
 * The field is focused the first time the tab opens, not every time the user comes back to it.
 */
@Composable
fun SearchHomeScreen(
    presentation: SearchHomePresentation = hiltViewModel<SearchHomeViewModel>(),
    modifier: Modifier = Modifier,
) {
    val state by presentation.uiState.collectAsState()
    // The field owns its text and cursor (so IME composition is never disturbed); the ViewModel follows the text.
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    var autoFocused by rememberSaveable { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val spacing = GiphiertoTheme.spacing

    LaunchedEffect(Unit) {
        if (!autoFocused) {
            focusRequester.requestFocus()
            autoFocused = true
        }
    }

    LaunchedEffect(field.text) { presentation.updateQuery(field.text) }

    val search: (String) -> Unit = { term ->
        focusManager.clearFocus()
        presentation.search(term)
    }
    val backToIdle = {
        field = TextFieldValue()
        focusManager.clearFocus()
    }
    BackHandler(enabled = state.showSuggestions, onBack = backToIdle)

    Column(modifier = modifier.fillMaxSize()) {
        GiphiertoSearchField(
            value = field,
            onValueChange = { field = it },
            onSearch = { search(field.text) },
            placeholder = stringResource(R.string.search_home_placeholder),
            clearContentDescription = stringResource(R.string.search_home_clear_query),
            onNavigateBack = if (state.showSuggestions) backToIdle else null,
            navigateBackContentDescription = stringResource(R.string.search_home_back),
            modifier =
                Modifier
                    .padding(start = spacing.l, end = spacing.l, top = spacing.l)
                    .focusRequester(focusRequester),
        )
        if (state.showSuggestions) {
            SearchSuggestionsContent(
                query = state.query,
                suggestions = state.suggestions,
                relatedTags = state.relatedTags,
                onSearch = search,
                onInsert = { suggestion ->
                    // Trailing space so the user can keep typing a longer query.
                    val text = "$suggestion "
                    field = TextFieldValue(text = text, selection = TextRange(text.length))
                },
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(top = spacing.s, bottom = spacing.l),
                modifier = Modifier.fillMaxSize(),
            ) {
                recentSearches(state.recentSearches, onSearch = search, actions = presentation)
                trendingSearches(state.trendingSearches, onSearch = search)
                categories(state.categories, actions = presentation)
            }
        }
    }
}

private fun LazyListScope.recentSearches(
    recent: List<String>,
    onSearch: (String) -> Unit,
    actions: SearchHomeUIActions,
) {
    if (recent.isEmpty()) return
    item(key = "recent-header", contentType = "header") {
        GiphiertoSectionHeader(
            title = stringResource(R.string.search_home_recent),
            actionLabel = stringResource(R.string.search_home_clear_all),
            onAction = actions::clearRecentSearches,
            modifier = Modifier.padding(horizontal = GiphiertoTheme.spacing.l),
        )
    }
    items(items = recent, key = { "recent-$it" }, contentType = { "recent" }) { term ->
        RecentSearchRow(
            term = term,
            onClick = { onSearch(term) },
            onRemove = { actions.removeRecentSearch(term) },
            modifier = Modifier.animateItem(),
        )
    }
}

@Composable
private fun RecentSearchRow(
    term: String,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = GiphiertoTheme.spacing
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = GiphiertoSizes.MinTouchTarget)
                .clickable(onClick = onClick)
                .padding(start = spacing.l, end = spacing.xs),
    ) {
        Icon(
            imageVector = GiphiertoIcons.Recent,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(GiphiertoSizes.Icon),
        )
        Text(
            text = term,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = spacing.l),
        )
        GiphiertoIconButton(
            icon = GiphiertoIcons.Close,
            contentDescription = stringResource(R.string.search_home_remove_recent, term),
            onClick = onRemove,
        )
    }
}

private fun LazyListScope.trendingSearches(
    terms: List<String>,
    onSearch: (String) -> Unit,
) {
    if (terms.isEmpty()) return
    item(key = "trending", contentType = "trending") {
        val spacing = GiphiertoTheme.spacing
        Column(modifier = Modifier.padding(horizontal = spacing.l).padding(top = spacing.s)) {
            GiphiertoSectionHeader(
                title = stringResource(R.string.search_home_trending),
                leadingIcon = GiphiertoIcons.Hot,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                terms.forEach { term ->
                    GiphiertoFilterChip(
                        label = term,
                        selected = false,
                        onClick = { onSearch(term) },
                        leadingIcon = GiphiertoIcons.Trending,
                    )
                }
            }
        }
    }
}

private fun LazyListScope.categories(
    categories: List<ExploreCategory>,
    actions: SearchHomeUIActions,
) {
    if (categories.isEmpty()) return
    item(key = "categories", contentType = "categories") {
        val spacing = GiphiertoTheme.spacing
        Column(modifier = Modifier.padding(top = spacing.s)) {
            GiphiertoSectionHeader(
                title = stringResource(R.string.search_home_browse_categories),
                actionLabel = stringResource(R.string.search_home_see_all),
                onAction = actions::openAllCategories,
                modifier = Modifier.padding(horizontal = spacing.l),
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.m),
                contentPadding = PaddingValues(horizontal = spacing.l),
            ) {
                items(items = categories, key = { it.nameEncoded }) { category ->
                    CategoryCard(
                        title = category.name,
                        subtitle = null,
                        model = category.previewUrl,
                        onClick = { actions.openCategory(category) },
                        height = CarouselCardHeight,
                        modifier = Modifier.width(CarouselCardWidth),
                    )
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun SearchHomeScreenPreview() {
    val state =
        SearchHomeUIState(
            recentSearches = listOf("excited", "thank you", "cat fail"),
            trendingSearches =
                listOf("happy friday", "good morning", "wow", "mood", "dance", "thank you", "love", "omg"),
            categories =
                listOf("Reactions", "Animals", "Sports").map { name ->
                    ExploreCategory(name = name, nameEncoded = name.lowercase(), topicCount = 0, previewUrl = null)
                },
        )
    GiphiertoTheme {
        Surface {
            SearchHomeScreen(presentation = remember { PreviewSearchHomePresentation(state) })
        }
    }
}

@ThemePreviews
@Composable
private fun SearchHomeSuggestionsPreview() {
    val state =
        SearchHomeUIState(
            query = "cat",
            showSuggestions = true,
            suggestions = listOf("cat", "cat dance", "cat vibing", "cat meme", "catjam"),
            relatedTags = listOf("kitten", "meow", "funny animals", "pets"),
        )
    GiphiertoTheme {
        Surface {
            SearchHomeScreen(presentation = remember { PreviewSearchHomePresentation(state) })
        }
    }
}
