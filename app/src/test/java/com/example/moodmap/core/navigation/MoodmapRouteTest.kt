package com.example.moodmap.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MoodmapRouteTest {
    @Test
    fun routeDefinitions_containSixUniqueRoutes() {
        val routes = MoodmapRoute.allRoutes.map { it.route }

        assertEquals(6, routes.size)
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun bottomNavigation_excludesOnboardingAndCheckIn() {
        assertFalse(MoodmapRoute.Onboarding in MoodmapRoute.bottomNavigationRoutes)
        assertFalse(MoodmapRoute.CheckIn in MoodmapRoute.bottomNavigationRoutes)
        assertTrue(MoodmapRoute.Home in MoodmapRoute.bottomNavigationRoutes)
        assertTrue(MoodmapRoute.Insight in MoodmapRoute.bottomNavigationRoutes)
        assertTrue(MoodmapRoute.Calendar in MoodmapRoute.bottomNavigationRoutes)
        assertTrue(MoodmapRoute.Settings in MoodmapRoute.bottomNavigationRoutes)
    }

    @Test
    fun fromRoute_resolvesKnownRoute() {
        assertEquals(MoodmapRoute.Home, MoodmapRoute.fromRoute("home"))
    }

    @Test
    fun checkInCreateRoute_forEditCanIncludeReturnDestination() {
        assertEquals(
            "checkin/12?returnTo=calendar",
            MoodmapRoute.CheckIn.createRoute(12L, MoodmapRoute.Calendar),
        )
    }
}
