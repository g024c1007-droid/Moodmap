package com.example.moodmap.testing

import com.example.moodmap.data.repository.AppSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAppSettingsRepository(
    initialOnboardingCompleted: Boolean = false,
) : AppSettingsRepository {
    private val onboardingCompletedState = MutableStateFlow(initialOnboardingCompleted)

    override val onboardingCompleted: Flow<Boolean> = onboardingCompletedState

    suspend fun currentOnboardingCompleted(): Boolean = onboardingCompletedState.value

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        onboardingCompletedState.value = completed
    }
}
