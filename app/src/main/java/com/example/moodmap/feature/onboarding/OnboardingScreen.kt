package com.example.moodmap.feature.onboarding

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.moodmap.core.designsystem.MoodmapPlaceholderScreen

@Composable
fun OnboardingRoute(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    OnboardingScreen(
        onComplete = {
            viewModel.completeOnboarding()
            onComplete()
        },
    )
}

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
) {
    MoodmapPlaceholderScreen(
        title = "オンボーディング",
        description = "Moodmapの価値と権限の目的を説明する画面です。Phase 1では案内の骨格だけを用意しています。",
    ) {
        Button(onClick = onComplete) {
            Text("はじめる")
        }
    }
}
