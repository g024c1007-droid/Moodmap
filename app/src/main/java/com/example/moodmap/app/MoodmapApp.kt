package com.example.moodmap.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moodmap.core.navigation.MoodmapNavHost
import com.example.moodmap.core.navigation.MoodmapRoute

@Composable
fun MoodmapApp(
    appStartViewModel: AppStartViewModel = hiltViewModel(),
) {
    val onboardingCompleted by appStartViewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val startDestination = if (onboardingCompleted) {
        MoodmapRoute.Home
    } else {
        MoodmapRoute.Onboarding
    }

    key(startDestination.route) {
        MoodmapNavHost(startDestination = startDestination)
    }
}
