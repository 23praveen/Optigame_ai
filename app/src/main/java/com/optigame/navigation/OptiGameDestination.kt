package com.optigame.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videogame
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Videogame
import androidx.compose.ui.graphics.vector.ImageVector

sealed class OptiGameDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val showInBottomNav: Boolean = true,
) {
    object Home : OptiGameDestination(
        route = "home",
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
    )

    object Games : OptiGameDestination(
        route = "games",
        label = "Games",
        selectedIcon = Icons.Filled.Videogame,
        unselectedIcon = Icons.Outlined.Videogame,
    )

    object VPN : OptiGameDestination(
        route = "vpn",
        label = "VPN",
        selectedIcon = Icons.Filled.Videogame,
        unselectedIcon = Icons.Outlined.Videogame,
    )

    object Monitor : OptiGameDestination(
        route = "monitor",
        label = "Monitor",
        selectedIcon = Icons.Filled.Videogame,
        unselectedIcon = Icons.Outlined.Videogame,
    )

    object Insights : OptiGameDestination(
        route = "insights",
        label = "Insights",
        selectedIcon = Icons.Filled.Videogame,
        unselectedIcon = Icons.Outlined.Videogame,
    )

    object Settings : OptiGameDestination(
        route = "settings",
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
    )

    companion object {
        fun destinations(): List<OptiGameDestination> = listOf(
            Home,
            Games,
            VPN,
            Monitor,
            Insights,
            Settings,
        )

        fun bottomNavDestinations(): List<OptiGameDestination> =
            destinations().filter { it.showInBottomNav }
    }
}
