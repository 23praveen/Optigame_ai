package com.optigame.navigation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class OptiGameNavHostTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setup() {
        // Test setup
    }

    @Test
    fun navHost_createsNavGraph() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            OptiGameNavHost(navController = navController)
        }

        // Verify initial destination (Home) is displayed
        composeTestRule.onNodeWithText("Home Screen").assertExists()
    }

    @Test
    fun navHost_navigatesToGames() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            OptiGameNavHost(navController = navController)
        }

        // Note: Full navigation test would require accessing the NavController
        // This is a placeholder demonstrating the test structure
        composeTestRule.onNodeWithText("Home Screen").assertExists()
    }

    @Test
    fun navGraph_hasAllDestinations() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            OptiGameNavHost(navController = navController)
        }

        // Verify nav graph creation
        val navController = composeTestRule.activity.window.decorView.context
        // This is a placeholder - actual implementation would verify all routes exist
    }
}
