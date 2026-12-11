package com.morozco.giphierto.redesign

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.m68476521.giphiertwo.R
import com.morozco.core.model.Image
import com.morozco.core.model.Screen
import com.morozco.core.ui.designsystem.components.GiphiertoIconButton
import com.morozco.core.ui.designsystem.components.GiphiertoIconButtonStyle
import com.morozco.core.ui.designsystem.components.GiphiertoNavItem
import com.morozco.core.ui.designsystem.components.GiphiertoNavigationBar
import com.morozco.core.ui.designsystem.theme.GiphiertoIcons
import com.morozco.core.ui.designsystem.theme.GiphiertoTheme
import com.morozco.domain.navigation.NavigationEvent
import com.morozco.domain.navigation.Navigator
import com.morozco.domain.settings.AppSettings
import com.morozco.domain.settings.ThemeMode
import com.morozco.presentation.category.CategoryScreen
import com.morozco.presentation.common.LocalGifAutoplay
import com.morozco.presentation.common.LocalNetworkStatus
import com.morozco.presentation.common.NetworkStatus
import com.morozco.presentation.explore.ExploreScreen
import com.morozco.presentation.gifdetail.GifDetailScreen
import com.morozco.presentation.home.HomeScreen
import com.morozco.presentation.saved.SavedScreen
import com.morozco.presentation.searchhome.SearchHomeScreen
import com.morozco.presentation.searchresults.SearchResultsScreen
import com.morozco.presentation.settings.SettingsScreen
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
 * Done: every screen in the plan (Home, Explore, Category, Search idle / autocomplete / results, GIF Detail, quick
 * preview, Saved, Settings). [settings] drives the theme and whether grids animate.
 */
@Composable
fun RedesignApp(
    navigator: Navigator,
    settings: AppSettings,
    onToggleDesign: (() -> Unit)?,
) {
    val darkTheme =
        when (settings.themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    val connection = rememberConnection()
    val animateGifs = settings.autoplay && !(settings.dataSaver && connection.metered)
    GiphiertoTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalGifAutoplay provides animateGifs) {
            RedesignShell(navigator = navigator, online = connection.online, onToggleDesign = onToggleDesign)
        }
    }
}

@Composable
private fun RedesignShell(
    navigator: Navigator,
    online: Boolean,
    onToggleDesign: (() -> Unit)?,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    // Detail is immersive and Settings is a pushed page: no bottom bar on either.
    val showBottomBar =
        destination?.hasRoute<Screen.DetailItem>() != true && destination?.hasRoute<Screen.Settings>() != true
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

    // "Connection lost · Retry" (mocks/11-states.svg) stays up while offline. Screens retry what failed when the
    // network returns or Retry is tapped (LocalNetworkStatus / RetryWhenBackOnline).
    val snackbarHostState = remember { SnackbarHostState() }
    var retryRequests by rememberSaveable { mutableIntStateOf(0) }
    val connectionLost = stringResource(R.string.redesign_connection_lost)
    val retry = stringResource(R.string.redesign_retry)
    LaunchedEffect(online) {
        while (!online) {
            val result = snackbarHostState.showSnackbar(connectionLost, retry, duration = SnackbarDuration.Indefinite)
            if (result == SnackbarResult.ActionPerformed) retryRequests++
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
        CompositionLocalProvider(LocalNetworkStatus provides NetworkStatus(online, retryRequests)) {
            RedesignNavHost(
                navController = navController,
                onToggleDesign = onToggleDesign,
                modifier = Modifier.fillMaxSize().padding(innerPadding),
            )
        }
    }
}

@Composable
private fun RedesignNavHost(
    navController: NavHostController,
    onToggleDesign: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        NavHost(navController = navController, startDestination = Screen.Dashboard) {
            composable<Screen.Dashboard> {
                HomeScreen(
                    headerActions = {
                        GiphiertoIconButton(
                            icon = GiphiertoIcons.Settings,
                            contentDescription = "Settings",
                            onClick = { navController.navigate(Screen.Settings) { launchSingleTop = true } },
                            style = GiphiertoIconButtonStyle.Tonal,
                        )
                        if (onToggleDesign != null) {
                            DesignToggleAction(isNewDesign = true, onToggle = onToggleDesign)
                        }
                    },
                )
            }
            composable<Screen.Categories> { ExploreScreen() }
            composable<Screen.Favorites> { SavedScreen() }
            composable<Screen.Settings> { SettingsScreen() }
            composable<Screen.SearchHome> { SearchHomeScreen() }
            composable<Screen.Search> { SearchResultsScreen() }
            composable<Screen.SubCategories> { CategoryScreen() }
            composable<Screen.DetailItem>(typeMap = mapOf(typeOf<Image>() to Image.NavigationType)) {
                GifDetailScreen()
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
