package com.example.moodmap.core.navigation

sealed interface MoodmapRoute {
    val route: String
    val label: String

    data object Onboarding : MoodmapRoute {
        override val route = "onboarding"
        override val label = "案内"
    }

    data object Home : MoodmapRoute {
        override val route = "home"
        override val label = "ホーム"
    }

    data object CheckIn : MoodmapRoute {
        override val route = "checkin"
        override val label = "記録"

        const val LOG_ID_ARG = "logId"
        const val RETURN_TO_ARG = "returnTo"
        const val editRoutePattern = "checkin/{$LOG_ID_ARG}?returnTo={$RETURN_TO_ARG}"

        fun createRoute(
            logId: Long? = null,
            returnTo: MoodmapRoute? = null,
        ): String = logId?.let {
            val returnToQuery = returnTo?.route?.let { route -> "?returnTo=$route" }.orEmpty()
            "checkin/$it$returnToQuery"
        } ?: route
    }

    data object Insight : MoodmapRoute {
        override val route = "insight"
        override val label = "インサイト"
    }

    data object Calendar : MoodmapRoute {
        override val route = "calendar"
        override val label = "カレンダー"
    }

    data object Settings : MoodmapRoute {
        override val route = "settings"
        override val label = "設定"
    }

    companion object {
        val allRoutes = listOf(
            Onboarding,
            Home,
            CheckIn,
            Insight,
            Calendar,
            Settings,
        )

        val bottomNavigationRoutes = listOf(
            Home,
            Insight,
            Calendar,
            Settings,
        )

        fun fromRoute(route: String?): MoodmapRoute? =
            allRoutes.firstOrNull { it.route == route }
    }
}
