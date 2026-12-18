package com.example.moodmap.domain.analysis

import com.example.moodmap.core.time.MoodmapDateTime
import com.example.moodmap.domain.model.MoodLog
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class MoodAnalytics @Inject constructor() {
    fun weeklySummary(
        logs: List<MoodLog>,
        today: LocalDate,
        zoneId: ZoneId,
    ): WeeklyMoodSummary {
        val logsByDate = logs.groupBy { MoodmapDateTime.localDate(it.recordedAtEpochMillis, zoneId) }
        val days = (DAYS_IN_WEEK - 1 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val dayLogs = logsByDate[date].orEmpty()
            DailyMoodPoint(
                date = date,
                averageScore = dayLogs.averageScore(),
                logCount = dayLogs.size,
            )
        }
        val availableDailyAverages = days.mapNotNull { it.averageScore }
        return WeeklyMoodSummary(
            days = days,
            averageScore = availableDailyAverages.takeIf { it.isNotEmpty() }?.average(),
            totalLogCount = days.sumOf { it.logCount },
        )
    }

    fun statistics(logs: List<MoodLog>): MoodStatistics =
        MoodStatistics(
            logCount = logs.size,
            averageScore = logs.averageScore(),
            highestScore = logs.maxOfOrNull { it.score },
            lowestScore = logs.minOfOrNull { it.score },
        )

    fun sleepMoodComparison(logs: List<MoodLog>): SleepMoodComparison {
        val logsWithSleep = logs.filter { it.sleepHours != null }
        val atLeastSeven = logsWithSleep.filter { requireNotNull(it.sleepHours) >= SLEEP_THRESHOLD_HOURS }
        val underSeven = logsWithSleep.filter { requireNotNull(it.sleepHours) < SLEEP_THRESHOLD_HOURS }
        val atLeastSevenGroup = atLeastSeven.toSleepMoodGroup()
        val underSevenGroup = underSeven.toSleepMoodGroup()
        val enoughData = atLeastSevenGroup.logCount >= SleepMoodComparison.MIN_GROUP_COUNT &&
            underSevenGroup.logCount >= SleepMoodComparison.MIN_GROUP_COUNT
        val difference = if (enoughData) {
            requireNotNull(atLeastSevenGroup.averageScore) - requireNotNull(underSevenGroup.averageScore)
        } else {
            null
        }
        return SleepMoodComparison(
            enoughData = enoughData,
            atLeastSevenHours = atLeastSevenGroup,
            underSevenHours = underSevenGroup,
            difference = difference,
            hasMeaningfulDifference = difference?.let {
                abs(it) >= SleepMoodComparison.MEANINGFUL_DIFFERENCE_THRESHOLD
            } ?: false,
        )
    }

    fun isReferenceTrend(totalLogCount: Int): Boolean = totalLogCount < REFERENCE_TREND_THRESHOLD

    private fun List<MoodLog>.averageScore(): Double? =
        takeIf { it.isNotEmpty() }?.map { it.score }?.average()

    private fun List<MoodLog>.toSleepMoodGroup(): SleepMoodGroup =
        SleepMoodGroup(
            logCount = size,
            averageScore = averageScore(),
        )

    private companion object {
        const val DAYS_IN_WEEK = 7
        const val SLEEP_THRESHOLD_HOURS = 7.0
        const val REFERENCE_TREND_THRESHOLD = 30
    }
}
