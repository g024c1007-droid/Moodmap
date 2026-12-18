package com.example.moodmap.feature.home

import com.example.moodmap.domain.analysis.WeeklyMoodSummary
import com.example.moodmap.feature.log.MoodLogDayGroupUiModel

data class HomeUiState(
    val dayGroups: List<MoodLogDayGroupUiModel> = emptyList(),
    val weeklySummary: WeeklyMoodSummary? = null,
    val availableTags: List<String> = emptyList(),
    val selectedTag: String? = null,
    val isLoading: Boolean = true,
    val isEmpty: Boolean = false,
    val isFilterEmpty: Boolean = false,
    val errorMessage: String? = null,
)
