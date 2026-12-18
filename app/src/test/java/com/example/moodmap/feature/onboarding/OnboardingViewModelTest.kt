package com.example.moodmap.feature.onboarding

import com.example.moodmap.testing.FakeAppSettingsRepository
import com.example.moodmap.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun completeOnboarding_savesCompletedState() = runTest {
        val repository = FakeAppSettingsRepository()
        val viewModel = OnboardingViewModel(repository)

        viewModel.completeOnboarding()
        advanceUntilIdle()

        assertTrue(repository.currentOnboardingCompleted())
    }
}
