package com.example.moodmap.feature.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.phase4DemoDataStore by preferencesDataStore(
    name = "moodmap_phase4_demo_data",
)

class Phase4DemoDataStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    suspend fun readDemoLogIds(): List<Long> =
        context.phase4DemoDataStore.data
            .map { preferences ->
                preferences[Keys.DEMO_LOG_IDS]
                    .orEmpty()
                    .split(",")
                    .mapNotNull { it.toLongOrNull() }
            }
            .first()

    suspend fun saveDemoLogIds(ids: List<Long>) {
        context.phase4DemoDataStore.edit { preferences ->
            preferences[Keys.DEMO_LOG_IDS] = ids.joinToString(",")
        }
    }

    suspend fun clearDemoLogIds() {
        context.phase4DemoDataStore.edit { preferences ->
            preferences.remove(Keys.DEMO_LOG_IDS)
        }
    }

    private object Keys {
        val DEMO_LOG_IDS = stringPreferencesKey("phase4_demo_log_ids")
    }
}
