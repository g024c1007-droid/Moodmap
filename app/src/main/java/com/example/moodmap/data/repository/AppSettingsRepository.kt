package com.example.moodmap.data.repository

import kotlinx.coroutines.flow.Flow

interface AppSettingsRepository {
    val onboardingCompleted: Flow<Boolean>

    suspend fun setOnboardingCompleted(completed: Boolean)
}
