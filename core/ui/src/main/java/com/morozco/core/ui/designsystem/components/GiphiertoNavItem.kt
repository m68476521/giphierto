package com.morozco.core.ui.designsystem.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

/** One top-level destination in [GiphiertoNavigationBar]. */
@Immutable
data class GiphiertoNavItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)
