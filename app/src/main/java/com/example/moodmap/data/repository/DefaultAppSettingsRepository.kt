package com.example.moodmap.data.repository

import com.example.moodmap.core.datastore.AppPreferencesDataSource
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class DefaultAppSettingsRepository @Inject constructor(
    private val preferencesDataSource: AppPreferencesDataSource,
) : AppSettingsRepository {
    override val onboardingCompleted: Flow<Boolean> = preferencesDataSource.onboardingCompleted

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        preferencesDataSource.setOnboardingCompleted(completed)
    }
}
