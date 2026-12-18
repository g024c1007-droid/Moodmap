package com.example.moodmap.feature.insight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodmap.core.time.MoodmapDateTime
import com.example.moodmap.core.util.DefaultDispatcher
import com.example.moodmap.core.util.TimeProvider
import com.example.moodmap.data.repository.MoodLogRepository
import com.example.moodmap.domain.analysis.MoodAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class InsightViewModel @Inject constructor(
    moodLogRepository: MoodLogRepository,
    private val moodAnalytics: MoodAnalytics,
    private val timeProvider: TimeProvider,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {
    private val zoneId = ZoneId.systemDefault()

    val uiState: StateFlow<InsightUiState> = moodLogRepository.observeAllMoodLogs()
        .map { logs ->
            val totalLogCount = logs.size
            InsightUiState(
                weeklySummary = moodAnalytics.weeklySummary(
                    logs = logs,
                    today = MoodmapDateTime.localDate(timeProvider.nowEpochMillis(), zoneId),
                    zoneId = zoneId,
                ),
                statistics = moodAnalytics.statistics(logs),
                sleepComparison = moodAnalytics.sleepMoodComparison(logs),
                totalLogCount = totalLogCount,
                isReferenceTrend = moodAnalytics.isReferenceTrend(totalLogCount),
                isLoading = false,
            )
        }
        .flowOn(defaultDispatcher)
        .catch {
            emit(
                InsightUiState(
                    isLoading = false,
                    errorMessage = "インサイトの読み込みに失敗しました",
                ),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = InsightUiState(),
        )
}
