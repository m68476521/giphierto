package com.morozco.core.ui.designsystem.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.morozco.core.ui.designsystem.components.GifTile
import com.morozco.core.ui.designsystem.components.GifTileSavedBadge
import com.morozco.core.ui.designsystem.components.GiphiertoButton
import com.morozco.core.ui.designsystem.components.GiphiertoFilterChip
import com.morozco.core.ui.designsystem.components.GiphiertoIconButton
import com.morozco.core.ui.designsystem.components.GiphiertoIconButtonStyle
import com.morozco.core.ui.designsystem.components.GiphiertoLiveBadge
import com.morozco.core.ui.designsystem.components.GiphiertoMessageState
import com.morozco.core.ui.designsystem.components.GiphiertoNavItem
import com.morozco.core.ui.designsystem.components.GiphiertoNavigationBar
import com.morozco.core.ui.designsystem.components.GiphiertoOutlinedButton
import com.morozco.core.ui.designsystem.components.GiphiertoRetryFooter
import com.morozco.core.ui.designsystem.components.GiphiertoSearchPill
import com.morozco.core.ui.designsystem.components.GiphiertoSectionHeader
import com.morozco.core.ui.designsystem.components.GiphiertoStateTone
import com.morozco.core.ui.designsystem.components.GiphiertoSwitch
import com.morozco.core.ui.designsystem.components.GiphiertoTonalButton
import com.morozco.core.ui.designsystem.components.GiphiertoTonalChip
import com.morozco.core.ui.designsystem.components.GiphiertoWordmark
import com.morozco.core.ui.designsystem.components.SkeletonBox
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoBrand
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

private val SwatchSize = 56.dp
private val ShapeSampleSize = 48.dp
private val SampleTileWidth = 120.dp
private const val PORTRAIT_RATIO = 0.8f
private const val LANDSCAPE_RATIO = 1.2f

/**
 * Every design-system token and component on one scrolling page: the code version of
 * mocks/00-design-system.svg. Use it to review the design system on a device or in a preview.
 * It must be wrapped in GiphiertoTheme by the caller.
 */
@Composable
fun DesignSystemCatalog(modifier: Modifier = Modifier) {
    val spacing = GiphiertoTheme.spacing
    // Surface (not a plain background) so unstyled text gets onSurface as its content colour.
    Surface(color = MaterialTheme.colorScheme.surface, modifier = modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.screenMargin),
        ) {
            GiphiertoWordmark()
            ColorSection()
            TypographySection()
            ShapeSection()
            ComponentSection()
            StateSection()
        }
    }
}

@Composable
private fun CatalogTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
}

@Composable
private fun ColorSection() {
    val scheme = MaterialTheme.colorScheme
    val swatches =
        listOf(
            "primary" to scheme.primary,
            "primaryContainer" to scheme.primaryContainer,
            "secondary" to scheme.secondary,
            "secondaryContainer" to scheme.secondaryContainer,
            "tertiary" to scheme.tertiary,
            "tertiaryContainer" to scheme.tertiaryContainer,
            "error" to scheme.error,
            "errorContainer" to scheme.errorContainer,
            "surfaceContainerLow" to scheme.surfaceContainerLow,
            "surfaceContainer" to scheme.surfaceContainer,
            "surfaceContainerHigh" to scheme.surfaceContainerHigh,
            "surfaceContainerHighest" to scheme.surfaceContainerHighest,
            "outline" to scheme.outline,
            "outlineVariant" to scheme.outlineVariant,
            "inverseSurface" to scheme.inverseSurface,
        )
    Column(verticalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
        CatalogTitle("Colour")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s),
            verticalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s),
        ) {
            swatches.forEach { (name, color) -> Swatch(name = name, color = color) }
        }
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(SwatchSize)
                    .background(GiphiertoBrand.gradient, MaterialTheme.shapes.medium),
        )
    }
}

@Composable
private fun Swatch(
    name: String,
    color: Color,
) {
    Column(modifier = Modifier.width(SwatchSize * 2)) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(SwatchSize)
                    .background(color, MaterialTheme.shapes.small)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small),
        )
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TypographySection() {
    val type = MaterialTheme.typography
    val styles: List<Pair<String, TextStyle>> =
        listOf(
            "Display S" to type.displaySmall,
            "Headline L" to type.headlineLarge,
            "Headline M" to type.headlineMedium,
            "Headline S" to type.headlineSmall,
            "Title L" to type.titleLarge,
            "Title M" to type.titleMedium,
            "Title S" to type.titleSmall,
            "Body L" to type.bodyLarge,
            "Body M" to type.bodyMedium,
            "Body S" to type.bodySmall,
            "Label L" to type.labelLarge,
            "Label M" to type.labelMedium,
            "LABEL S" to type.labelSmall,
        )
    Column(verticalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.xs)) {
        CatalogTitle("Type")
        styles.forEach { (name, style) ->
            Text(
                text = "$name · ${style.fontSize.value.toInt()}/${style.lineHeight.value.toInt()}",
                style = style,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ShapeSection() {
    val shapes = MaterialTheme.shapes
    Column(verticalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
        CatalogTitle("Shape")
        Row(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.s)) {
            listOf(shapes.extraSmall, shapes.small, shapes.medium, shapes.large, shapes.extraLarge).forEach {
                Box(modifier = Modifier.size(ShapeSampleSize).background(MaterialTheme.colorScheme.primary, it))
            }
        }
    }
}

@Composable
private fun ComponentSection() {
    val spacing = GiphiertoTheme.spacing
    var mediaFilter by remember { mutableIntStateOf(0) }
    var autoplay by remember { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(spacing.m)) {
        CatalogTitle("Components")
        GiphiertoSearchPill(placeholder = "Search GIFs, stickers, vibes…", onClick = {})
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.s),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            GiphiertoFilterChip(label = "GIFs", selected = mediaFilter == 0, onClick = { mediaFilter = 0 })
            GiphiertoFilterChip(label = "Stickers", selected = mediaFilter == 1, onClick = { mediaFilter = 1 })
            GiphiertoTonalChip(label = "PG-13", onClick = {}, trailingIcon = GiphiertoIcons.ChevronDown)
            GiphiertoFilterChip(label = "mood", selected = false, onClick = {}, leadingIcon = GiphiertoIcons.Trending)
        }
        GiphiertoSectionHeader(title = "Trending searches", leadingIcon = GiphiertoIcons.Hot)
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "Trending now", style = MaterialTheme.typography.titleLarge)
            GiphiertoLiveBadge()
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.s),
            verticalArrangement = Arrangement.spacedBy(spacing.s),
        ) {
            GiphiertoButton(text = "Filled", onClick = {})
            GiphiertoTonalButton(text = "Tonal", onClick = {})
            GiphiertoOutlinedButton(text = "Outlined", onClick = {})
        }
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
            GiphiertoIconButton(
                icon = GiphiertoIcons.Settings,
                contentDescription = "Settings",
                onClick = {},
                style = GiphiertoIconButtonStyle.Tonal,
            )
            GiphiertoIconButton(
                icon = GiphiertoIcons.Share,
                contentDescription = "Share",
                onClick = {},
                style = GiphiertoIconButtonStyle.Tonal,
            )
            GiphiertoSwitch(checked = autoplay, onCheckedChange = { autoplay = it })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.gridGutter)) {
            GifTile(model = null, contentDescription = null, onClick = {}, modifier = Modifier.width(SampleTileWidth))
            Box(
                modifier =
                    Modifier
                        .width(SampleTileWidth)
                        .aspectRatio(1f)
                        .background(GiphiertoBrand.gradient, MaterialTheme.shapes.medium),
            ) {
                GifTileSavedBadge()
            }
        }
        GiphiertoNavigationBar(
            items =
                listOf(
                    GiphiertoNavItem("Home", GiphiertoIcons.Home, GiphiertoIcons.HomeSelected),
                    GiphiertoNavItem("Explore", GiphiertoIcons.Explore, GiphiertoIcons.ExploreSelected),
                    GiphiertoNavItem("Search", GiphiertoIcons.Search),
                    GiphiertoNavItem("Saved", GiphiertoIcons.Saved, GiphiertoIcons.SavedSelected),
                ),
            selectedIndex = 0,
            onSelect = {},
        )
    }
}

@Composable
private fun StateSection() {
    Column(verticalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.m)) {
        CatalogTitle("States")
        Row(horizontalArrangement = Arrangement.spacedBy(GiphiertoTheme.spacing.gridGutter)) {
            SkeletonBox(modifier = Modifier.width(SampleTileWidth).aspectRatio(PORTRAIT_RATIO))
            SkeletonBox(modifier = Modifier.width(SampleTileWidth).aspectRatio(LANDSCAPE_RATIO))
        }
        GiphiertoRetryFooter(message = "Couldn't load more GIFs", onRetry = {})
        GiphiertoMessageState(
            icon = GiphiertoIcons.Saved,
            title = "Nothing saved yet",
            body = "Tap the heart on any GIF and it will live here, even offline.",
            tone = GiphiertoStateTone.Secondary,
            primaryActionLabel = "Browse trending",
            onPrimaryAction = {},
        )
    }
}

@ThemePreviews
@Composable
private fun DesignSystemCatalogPreview() {
    GiphiertoTheme {
        DesignSystemCatalog()
    }
}
