package com.example.moodmap.feature.log

import androidx.compose.ui.graphics.Color
import java.time.LocalDate

data class MoodLogUiModel(
    val id: Long,
    val score: Int,
    val moodLabel: String,
    val moodFace: String,
    val moodColor: Color,
    val recordedTimeText: String,
    val recordedDateTimeText: String,
    val comment: String?,
    val sleepHoursText: String?,
    val stepsText: String?,
    val tags: List<String>,
)

data class MoodLogDayGroupUiModel(
    val key: String,
    val date: LocalDate,
    val formattedDate: String,
    val averageScore: Double,
    val averageScoreText: String,
    val logs: List<MoodLogUiModel>,
)

data class CalendarDayUiModel(
    val date: LocalDate?,
    val dayText: String,
    val isToday: Boolean,
    val isSelected: Boolean,
    val hasLogs: Boolean,
    val averageScore: Double?,
    val averageScoreText: String?,
    val moodColor: Color?,
)
