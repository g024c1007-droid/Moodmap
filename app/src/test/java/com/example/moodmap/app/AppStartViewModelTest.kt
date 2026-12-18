package com.example.moodmap.app

import com.example.moodmap.testing.FakeAppSettingsRepository
import com.example.moodmap.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppStartViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun onboardingCompleted_initialStateIsFalse() = runTest {
        val viewModel = AppStartViewModel(FakeAppSettingsRepository())

        assertFalse(viewModel.onboardingCompleted.value)
    }

    @Test
    fun onboardingCompleted_readsSavedTrueValue() = runTest {
        val viewModel = AppStartViewModel(
            FakeAppSettingsRepository(initialOnboardingCompleted = true),
        )

        assertTrue(viewModel.onboardingCompleted.value)
    }
}
