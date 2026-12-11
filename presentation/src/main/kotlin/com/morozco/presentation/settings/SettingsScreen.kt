package com.morozco.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.morozco.core.model.Rating
import com.morozco.core.ui.designsystem.components.GiphiertoFilterChip
import com.morozco.core.ui.designsystem.components.GiphiertoIconButton
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.domain.settings.ThemeMode
import com.morozco.presentation.R
import com.morozco.presentation.common.openUrl

private const val GIPHY_URL = "https://giphy.com"

private val ThemeLabels =
    listOf(
        ThemeMode.SYSTEM to R.string.settings_theme_system,
        ThemeMode.LIGHT to R.string.settings_theme_light,
        ThemeMode.DARK to R.string.settings_theme_dark,
    )

/**
 * Settings (mocks/10-settings.svg): theme, the app-wide content rating, autoplay and data saver, clearing search
 * history, the version, and the "Powered by GIPHY" attribution GIPHY's API terms require.
 */
@Composable
fun SettingsScreen(
    presentation: SettingsPresentation = hiltViewModel<SettingsViewModel>(),
    modifier: Modifier = Modifier,
) {
    val state by presentation.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val historyCleared = stringResource(R.string.settings_history_cleared)
    // runCatching: previews have no real package to look up.
    val versionName =
        remember {
            runCatching {
                context.packageManager
                    .getPackageInfo(
                        context.packageName,
                        0,
                    ).versionName
            }.getOrNull().orEmpty()
        }

    LaunchedEffect(state.historyCleared) {
        if (state.historyCleared) {
            snackbarHostState.showSnackbar(historyCleared)
            presentation.dismissHistoryCleared()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            SettingsTopBar(onBack = presentation::navigateBack)
            SettingsContent(
                state = state,
                actions = presentation,
                versionName = versionName,
                onOpenGiphy = { context.openUrl(GIPHY_URL) },
            )
        }
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun SettingsTopBar(onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(GiphiertoTheme.spacing.s),
    ) {
        GiphiertoIconButton(
            icon = GiphiertoIcons.Back,
            contentDescription = stringResource(R.string.settings_back),
            onClick = onBack,
        )
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = GiphiertoTheme.spacing.xs).semantics { heading() },
        )
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUIState,
    actions: SettingsUIActions,
    versionName: String,
    onOpenGiphy: () -> Unit,
) {
    val spacing = GiphiertoTheme.spacing
    val settings = state.settings
    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.xl),
        modifier = Modifier.padding(start = spacing.l, end = spacing.l, bottom = spacing.xl),
    ) {
        SettingsGroup(title = stringResource(R.string.settings_appearance)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.m),
                modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.m),
            ) {
                SettingsRowText(title = stringResource(R.string.settings_theme))
                ThemeSelector(selected = settings.themeMode, onSelect = actions::selectTheme)
            }
        }
        SettingsGroup(title = stringResource(R.string.settings_content)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.s),
                modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.m),
            ) {
                SettingsRowText(
                    title = stringResource(R.string.settings_rating),
                    body = stringResource(R.string.settings_rating_body),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                    Rating.entries.forEach { rating ->
                        GiphiertoFilterChip(
                            label = rating.rating,
                            selected = rating == settings.rating,
                            onClick = { actions.selectRating(rating) },
                        )
                    }
                }
            }
            SettingsDivider()
            SettingsSwitchRow(
                title = stringResource(R.string.settings_autoplay),
                body = stringResource(R.string.settings_autoplay_body),
                checked = settings.autoplay,
                onCheckedChange = actions::setAutoplay,
            )
            SettingsSwitchRow(
                title = stringResource(R.string.settings_data_saver),
                body = stringResource(R.string.settings_data_saver_body),
                checked = settings.dataSaver,
                onCheckedChange = actions::setDataSaver,
            )
        }
        SettingsGroup(title = stringResource(R.string.settings_about)) {
            SettingsActionRow(
                title = stringResource(R.string.settings_clear_history),
                onClick = actions::clearSearchHistory,
            )
            SettingsDivider()
            SettingsValueRow(title = stringResource(R.string.settings_version), value = versionName)
        }
        PoweredByGiphy(onClick = onOpenGiphy, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSelector(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        ThemeLabels.forEachIndexed { index, (mode, label) ->
            SegmentedButton(
                selected = mode == selected,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = ThemeLabels.size),
                colors =
                    SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        activeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
            ) {
                Text(text = stringResource(label), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** GIPHY's required attribution, on inverseSurface as in the mock. Opens giphy.com. */
@Composable
private fun PoweredByGiphy(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.settings_powered_by_giphy),
            style = MaterialTheme.typography.labelLarge,
            modifier =
                Modifier.padding(horizontal = GiphiertoTheme.spacing.l, vertical = GiphiertoTheme.spacing.s),
        )
    }
}

@ThemePreviews
@Composable
private fun SettingsScreenPreview() {
    GiphiertoTheme {
        Surface {
            SettingsScreen(presentation = remember { PreviewSettingsPresentation() })
        }
    }
}
