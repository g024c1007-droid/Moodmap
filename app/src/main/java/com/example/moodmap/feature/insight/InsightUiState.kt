package com.example.moodmap.feature.insight

import com.example.moodmap.domain.analysis.MoodStatistics
import com.example.moodmap.domain.analysis.SleepMoodComparison
import com.example.moodmap.domain.analysis.WeeklyMoodSummary

data class InsightUiState(
    val weeklySummary: WeeklyMoodSummary? = null,
    val statistics: MoodStatistics? = null,
    val sleepComparison: SleepMoodComparison? = null,
    val totalLogCount: Int = 0,
    val isReferenceTrend: Boolean = true,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
