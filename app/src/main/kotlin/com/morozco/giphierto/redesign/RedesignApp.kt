package com.morozco.giphierto.redesign

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.morozco.core.model.Image
import com.morozco.core.model.Screen
import com.morozco.core.ui.designsystem.components.GiphiertoNavItem
import com.morozco.core.ui.designsystem.components.GiphiertoNavigationBar
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.domain.navigation.NavigationEvent
import com.morozco.domain.navigation.Navigator
import com.morozco.presentation.category.CategoryScreen
import com.morozco.presentation.explore.ExploreScreen
import com.morozco.presentation.favorites.FavoritesScreen
import com.morozco.presentation.gifdetail.GifDetailScreen
import com.morozco.presentation.home.HomeScreen
import com.morozco.presentation.searchhome.SearchHomeScreen
import com.morozco.presentation.searchresults.SearchResultsScreen
import kotlin.reflect.typeOf

/** A top-level tab: its nav item and the route it opens. */
private data class TopLevelTab(
    val item: GiphiertoNavItem,
    val route: Screen,
)

private val TopLevelTabs =
    listOf(
        TopLevelTab(GiphiertoNavItem("Home", GiphiertoIcons.Home, GiphiertoIcons.HomeSelected), Screen.Dashboard),
        TopLevelTab(
            GiphiertoNavItem("Explore", GiphiertoIcons.Explore, GiphiertoIcons.ExploreSelected),
            Screen.Categories,
        ),
        TopLevelTab(GiphiertoNavItem("Search", GiphiertoIcons.Search, GiphiertoIcons.Search), Screen.SearchHome),
        TopLevelTab(GiphiertoNavItem("Saved", GiphiertoIcons.Saved, GiphiertoIcons.SavedSelected), Screen.Favorites),
    )

/**
 * Root of the redesign (design/redesign/REDESIGN_PLAN.md), shown when FeatureFlag.NEW_DESIGN is on.
 * New screens replace legacy destinations here one at a time; flipping the flag off always restores
 * the legacy app untouched.
 *
 * Done: design system, app shell, Home / Trending, Explore, Category, Search (idle, autocomplete, results), GIF
 * Detail. Saved is still the legacy screen, shown in the new theme.
 */
@Composable
fun RedesignApp(
    navigator: Navigator,
    onToggleDesign: (() -> Unit)?,
) {
    GiphiertoTheme {
        RedesignShell(navigator = navigator, onToggleDesign = onToggleDesign)
    }
}

@Composable
private fun RedesignShell(
    navigator: Navigator,
    onToggleDesign: (() -> Unit)?,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    // Detail is immersive: no bottom bar.
    val showBottomBar = destination?.hasRoute<Screen.DetailItem>() != true
    // Pushed screens (Search results, Subcategories) keep the tab they were opened from highlighted.
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(destination) {
        val tab = TopLevelTabs.indexOfFirst { destination?.hasRoute(it.route::class) == true }
        if (tab >= 0) selectedTab = tab
    }

    LaunchedEffect(navigator, navController) {
        navigator.navigationEvents.collect { event ->
            when (event) {
                is NavigationEvent.NavigateBack -> navController.popBackStack()
                is NavigationEvent.NavigateTo -> {
                    val screen = event.screen as? Screen ?: return@collect
                    if (TopLevelTabs.any { it.route == screen }) {
                        navController.navigateToTab(screen)
                    } else {
                        navController.navigate(screen)
                    }
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                GiphiertoNavigationBar(
                    items = TopLevelTabs.map { it.item },
                    selectedIndex = selectedTab,
                    onSelect = { index -> navController.navigateToTab(TopLevelTabs[index].route) },
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(navController = navController, startDestination = Screen.Dashboard) {
                composable<Screen.Dashboard> {
                    HomeScreen(
                        headerActions = {
                            if (onToggleDesign != null) {
                                DesignToggleAction(isNewDesign = true, onToggle = onToggleDesign)
                            }
                        },
                    )
                }
                composable<Screen.Categories> { ExploreScreen() }
                composable<Screen.Favorites> { FavoritesScreen() }
                composable<Screen.SearchHome> { SearchHomeScreen() }
                composable<Screen.Search> { SearchResultsScreen() }
                composable<Screen.SubCategories> { CategoryScreen() }
                composable<Screen.DetailItem>(typeMap = mapOf(typeOf<Image>() to Image.NavigationType)) {
                    GifDetailScreen()
                }
            }
        }
    }
}

/** Switches tabs without stacking duplicates, keeping each tab's own back stack and scroll position. */
private fun NavHostController.navigateToTab(route: Screen) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Debug-only action that flips FeatureFlag.NEW_DESIGN. A filled icon means the redesign is on. */
@Composable
fun DesignToggleAction(
    isNewDesign: Boolean,
    onToggle: () -> Unit,
) {
    IconButton(onClick = onToggle) {
        Icon(
            imageVector = if (isNewDesign) Icons.Filled.Palette else Icons.Outlined.Palette,
            contentDescription = if (isNewDesign) "Switch to legacy design" else "Switch to new design",
        )
    }
}
