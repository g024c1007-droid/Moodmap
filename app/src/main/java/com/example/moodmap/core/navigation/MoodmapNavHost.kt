package com.example.moodmap.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.moodmap.core.designsystem.MoodmapScaffold
import com.example.moodmap.feature.calendar.CalendarRoute
import com.example.moodmap.feature.checkin.CheckInRoute
import com.example.moodmap.feature.home.HomeRoute
import com.example.moodmap.feature.insight.InsightRoute
import com.example.moodmap.feature.onboarding.OnboardingRoute
import com.example.moodmap.feature.settings.SettingsScreen

@Composable
fun MoodmapNavHost(
    startDestination: MoodmapRoute,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = MoodmapRoute.fromRoute(backStackEntry?.destination?.route)

    NavHost(
        navController = navController,
        startDestination = startDestination.route,
    ) {
        composable(MoodmapRoute.Onboarding.route) {
            OnboardingRoute(
                onComplete = {
                    navController.navigate(MoodmapRoute.Home.route) {
                        popUpTo(MoodmapRoute.Onboarding.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(MoodmapRoute.Home.route) {
            MoodmapScaffold(
                currentRoute = currentRoute,
                onNavigateToBottomRoute = { route -> navController.navigateBottomRoute(route) },
            ) { innerPadding ->
                HomeRoute(
                    modifier = Modifier.padding(innerPadding),
                    onNavigateToCheckIn = { navController.navigate(MoodmapRoute.CheckIn.createRoute()) },
                    onNavigateToEditLog = { logId ->
                        navController.navigate(
                            MoodmapRoute.CheckIn.createRoute(logId, MoodmapRoute.Home),
                        )
                    },
                )
            }
        }

        composable(MoodmapRoute.CheckIn.route) {
            CheckInRoute(
                onNavigateHome = {
                    navController.navigate(MoodmapRoute.Home.route) {
                        popUpTo(MoodmapRoute.Home.route) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(
            route = MoodmapRoute.CheckIn.editRoutePattern,
            arguments = listOf(
                navArgument(MoodmapRoute.CheckIn.LOG_ID_ARG) {
                    type = NavType.LongType
                },
                navArgument(MoodmapRoute.CheckIn.RETURN_TO_ARG) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) { entry ->
            val returnRoute = MoodmapRoute.fromRoute(
                entry.arguments?.getString(MoodmapRoute.CheckIn.RETURN_TO_ARG),
            ) ?: MoodmapRoute.Home
            CheckInRoute(
                onNavigateHome = {
                    navController.navigate(returnRoute.route) {
                        popUpTo(returnRoute.route) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(MoodmapRoute.Insight.route) {
            MoodmapScaffold(
                currentRoute = currentRoute,
                onNavigateToBottomRoute = { route -> navController.navigateBottomRoute(route) },
            ) { innerPadding ->
                InsightRoute(
                    modifier = Modifier.padding(innerPadding),
                    onNavigateHome = { navController.navigateBottomRoute(MoodmapRoute.Home) },
                    onNavigateToCheckIn = {
                        navController.navigate(MoodmapRoute.CheckIn.createRoute())
                    },
                )
            }
        }

        composable(MoodmapRoute.Calendar.route) {
            MoodmapScaffold(
                currentRoute = currentRoute,
                onNavigateToBottomRoute = { route -> navController.navigateBottomRoute(route) },
            ) { innerPadding ->
                CalendarRoute(
                    modifier = Modifier.padding(innerPadding),
                    onNavigateToEditLog = { logId ->
                        navController.navigate(
                            MoodmapRoute.CheckIn.createRoute(logId, MoodmapRoute.Calendar),
                        )
                    },
                )
            }
        }

        composable(MoodmapRoute.Settings.route) {
            MoodmapScaffold(
                currentRoute = currentRoute,
                onNavigateToBottomRoute = { route -> navController.navigateBottomRoute(route) },
            ) { innerPadding ->
                SettingsScreen(
                    modifier = Modifier.padding(innerPadding),
                    onNavigateHome = { navController.navigateBottomRoute(MoodmapRoute.Home) },
                )
            }
        }
    }
}

private fun NavHostController.navigateBottomRoute(route: MoodmapRoute) {
    navigate(route.route) {
        popUpTo(MoodmapRoute.Home.route) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
