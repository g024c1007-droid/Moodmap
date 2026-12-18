package com.example.moodmap.domain.analysis

import java.time.LocalDate

data class DailyMoodPoint(
    val date: LocalDate,
    val averageScore: Double?,
    val logCount: Int,
)

data class WeeklyMoodSummary(
    val days: List<DailyMoodPoint>,
    val averageScore: Double?,
    val totalLogCount: Int,
)

data class MoodStatistics(
    val logCount: Int,
    val averageScore: Double?,
    val highestScore: Int?,
    val lowestScore: Int?,
)

data class SleepMoodGroup(
    val logCount: Int,
    val averageScore: Double?,
)

data class SleepMoodComparison(
    val enoughData: Boolean,
    val atLeastSevenHours: SleepMoodGroup,
    val underSevenHours: SleepMoodGroup,
    val difference: Double?,
    val hasMeaningfulDifference: Boolean,
) {
    companion object {
        const val MIN_GROUP_COUNT = 3
        const val MEANINGFUL_DIFFERENCE_THRESHOLD = 0.5
    }
}
