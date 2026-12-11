package com.morozco.core.ui.designsystem.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.morozco.core.ui.designsystem.preview.ThemePreviews
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme

/**
 * Bottom navigation for the top-level tabs (Home · Explore · Search · Saved). Stateless: the app shell
 * derives [selectedIndex] from the back stack and handles [onSelect].
 */
@Composable
fun GiphiertoNavigationBar(
    items: List<GiphiertoNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(index) },
                icon = {
                    Icon(imageVector = if (selected) item.selectedIcon else item.icon, contentDescription = null)
                },
                label = { Text(text = item.label, style = MaterialTheme.typography.labelMedium) },
                colors =
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun NavigationBarPreview() {
    GiphiertoTheme {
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
