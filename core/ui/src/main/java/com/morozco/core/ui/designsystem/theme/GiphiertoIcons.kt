package com.morozco.core.ui.designsystem.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * The redesign's icon set: Material Rounded, named after what the icon means in the app.
 * Screens use these instead of picking `Icons.*` directly, so the whole app can switch icon style in one place.
 */
object GiphiertoIcons {
    // Navigation
    val Home: ImageVector = Icons.Outlined.Home
    val HomeSelected: ImageVector = Icons.Rounded.Home
    val Explore: ImageVector = Icons.Outlined.Explore
    val ExploreSelected: ImageVector = Icons.Rounded.Explore
    val Search: ImageVector = Icons.Rounded.Search
    val Saved: ImageVector = Icons.Rounded.FavoriteBorder
    val SavedSelected: ImageVector = Icons.Rounded.Favorite
    val Settings: ImageVector = Icons.Rounded.Settings
    val Back: ImageVector = Icons.AutoMirrored.Rounded.ArrowBack
    val Close: ImageVector = Icons.Rounded.Close
    val More: ImageVector = Icons.Rounded.MoreVert
    val ChevronDown: ImageVector = Icons.Rounded.KeyboardArrowDown
    val ChevronRight: ImageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight

    // Actions
    val Share: ImageVector = Icons.Rounded.Share
    val Link: ImageVector = Icons.Rounded.Link
    val Image: ImageVector = Icons.Rounded.Image
    val OpenExternal: ImageVector = Icons.AutoMirrored.Rounded.OpenInNew
    val Shuffle: ImageVector = Icons.Rounded.Shuffle
    val Sort: ImageVector = Icons.AutoMirrored.Rounded.Sort
    val Grid: ImageVector = Icons.Rounded.GridView
    val Check: ImageVector = Icons.Rounded.Check
    val Retry: ImageVector = Icons.Rounded.Refresh
    val Mic: ImageVector = Icons.Rounded.Mic
    val InsertSuggestion: ImageVector = Icons.Rounded.NorthWest

    // Content
    val Trending: ImageVector = Icons.AutoMirrored.Rounded.TrendingUp
    val Hot: ImageVector = Icons.Rounded.LocalFireDepartment
    val Recent: ImageVector = Icons.Rounded.Schedule
    val Verified: ImageVector = Icons.Rounded.Verified

    // States
    val Offline: ImageVector = Icons.Rounded.WifiOff
    val NoResults: ImageVector = Icons.Rounded.SearchOff
    val Error: ImageVector = Icons.Rounded.ErrorOutline
}
