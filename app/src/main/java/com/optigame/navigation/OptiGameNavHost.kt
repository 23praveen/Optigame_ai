package com.optigame.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.optigame.ui.screens.GamesScreen
import com.optigame.ui.screens.HomeScreen
import com.optigame.ui.screens.InsightsScreen
import com.optigame.ui.screens.MonitorScreen
import com.optigame.ui.screens.SettingsScreen
import com.optigame.ui.screens.VPNScreen

@Composable
fun OptiGameNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = OptiGameDestination.Home.route,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(route = OptiGameDestination.Home.route) {
            HomeScreen()
        }
        composable(route = OptiGameDestination.Games.route) {
            GamesScreen()
        }
        composable(route = OptiGameDestination.VPN.route) {
            VPNScreen()
        }
        composable(route = OptiGameDestination.Monitor.route) {
            MonitorScreen()
        }
        composable(route = OptiGameDestination.Insights.route) {
            InsightsScreen()
        }
        composable(route = OptiGameDestination.Settings.route) {
            SettingsScreen()
        }
    }
}
