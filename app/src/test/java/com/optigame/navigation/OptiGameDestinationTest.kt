package com.optigame.navigation

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OptiGameDestinationTest {
    @Test
    fun destinations_containsAllScreens() {
        val destinations = OptiGameDestination.destinations()

        assertEquals(6, destinations.size)
        assertTrue(destinations.any { it is OptiGameDestination.Home })
        assertTrue(destinations.any { it is OptiGameDestination.Games })
        assertTrue(destinations.any { it is OptiGameDestination.VPN })
        assertTrue(destinations.any { it is OptiGameDestination.Monitor })
        assertTrue(destinations.any { it is OptiGameDestination.Insights })
        assertTrue(destinations.any { it is OptiGameDestination.Settings })
    }

    @Test
    fun bottomNavDestinations_returnsAllDestinations() {
        val bottomNavDestinations = OptiGameDestination.bottomNavDestinations()

        assertEquals(6, bottomNavDestinations.size)
        assertTrue(bottomNavDestinations.all { it.showInBottomNav })
    }

    @Test
    fun homeDestination_hasCorrectRoute() {
        val home = OptiGameDestination.Home

        assertEquals("home", home.route)
        assertEquals("Home", home.label)
    }

    @Test
    fun gamesDestination_hasCorrectRoute() {
        val games = OptiGameDestination.Games

        assertEquals("games", games.route)
        assertEquals("Games", games.label)
    }

    @Test
    fun settingsDestination_hasCorrectRoute() {
        val settings = OptiGameDestination.Settings

        assertEquals("settings", settings.route)
        assertEquals("Settings", settings.label)
    }
}
