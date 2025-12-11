package com.optigame.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import org.junit.Rule
import org.junit.Test

class AppScaffoldTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appScaffold_displaysBottomNavigationBar() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            AppScaffold(navController = navController)
        }

        // Verify bottom navigation items are displayed
        composeTestRule.onNodeWithText("Home").assertExists()
        composeTestRule.onNodeWithText("Games").assertExists()
        composeTestRule.onNodeWithText("Settings").assertExists()
    }

    @Test
    fun appScaffold_displaysInitialScreen() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            AppScaffold(navController = navController)
        }

        // Verify home screen is initially displayed
        composeTestRule.onNodeWithText("Home Screen").assertExists()
    }

    @Test
    fun appScaffold_showsAllNavigationItems() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            AppScaffold(navController = navController)
        }

        // Verify all navigation destinations are visible
        composeTestRule.onNodeWithText("Home").assertExists()
        composeTestRule.onNodeWithText("Games").assertExists()
        composeTestRule.onNodeWithText("VPN").assertExists()
        composeTestRule.onNodeWithText("Monitor").assertExists()
        composeTestRule.onNodeWithText("Insights").assertExists()
        composeTestRule.onNodeWithText("Settings").assertExists()
    }
}
