package com.example.bootstrap.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bootstrap.ui.home.HomeScreen
import com.example.bootstrap.ui.home.HomeUiState
import com.example.bootstrap.ui.theme.BootstrapAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreenShowsWelcomeMessage() {
        val uiState = HomeUiState(
            message = "Hello Compose",
            modelInsight = "TF Lite ready",
            isLoading = false,
            isWorkScheduled = false,
            lastUpdatedLabel = "10:00"
        )

        composeRule.setContent {
            BootstrapAppTheme {
                HomeScreen(
                    uiState = uiState,
                    onRefresh = {},
                    onScheduleWork = {}
                )
            }
        }

        composeRule.onNodeWithText("Hello Compose").assertIsDisplayed()
        composeRule.onNodeWithText("Model insight: TF Lite ready").assertIsDisplayed()
        composeRule.onNodeWithText("Last updated 10:00").assertIsDisplayed()
    }
}
