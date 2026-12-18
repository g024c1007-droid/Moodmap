package com.example.moodmap.domain.analysis

import com.example.moodmap.domain.model.MoodLog
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MoodAnalyticsTest {
    private val analytics = MoodAnalytics()
    private val zoneId = ZoneId.of("Asia/Tokyo")
    private val today = LocalDate.of(2026, 8, 31)

    @Test
    fun weeklySummary_generatesSevenDaysIncludingToday() {
        val summary = analytics.weeklySummary(emptyList(), today, zoneId)

        assertEquals(7, summary.days.size)
        assertEquals(LocalDate.of(2026, 8, 25), summary.days.first().date)
        assertEquals(today, summary.days.last().date)
    }

    @Test
    fun weeklySummary_excludesLogFromEightDaysAgo() {
        val summary = analytics.weeklySummary(
            logs = listOf(sampleMoodLog(id = 1, score = 8, recordedAt = epoch(2026, 8, 23, 12, 0))),
            today = today,
            zoneId = zoneId,
        )

        assertEquals(0, summary.totalLogCount)
        assertTrue(summary.days.all { it.logCount == 0 })
    }

    @Test
    fun weeklySummary_includesTodayLog() {
        val summary = analytics.weeklySummary(
            logs = listOf(sampleMoodLog(id = 1, score = 8, recordedAt = epoch(2026, 8, 31, 12, 0))),
            today = today,
            zoneId = zoneId,
        )

        assertEquals(1, summary.days.last().logCount)
        assertEquals(8.0, summary.days.last().averageScore ?: 0.0, 0.001)
    }

    @Test
    fun weeklySummary_averagesMultipleLogsOnSameDay() {
        val summary = analytics.weeklySummary(
            logs = listOf(
                sampleMoodLog(id = 1, score = 4, recordedAt = epoch(2026, 8, 31, 8, 0)),
                sampleMoodLog(id = 2, score = 7, recordedAt = epoch(2026, 8, 31, 12, 0)),
                sampleMoodLog(id = 3, score = 9, recordedAt = epoch(2026, 8, 31, 21, 0)),
            ),
            today = today,
            zoneId = zoneId,
        )

        assertEquals(6.666, summary.days.last().averageScore ?: 0.0, 0.001)
    }

    @Test
    fun weeklySummary_missingDayHasNullAverage() {
        val summary = analytics.weeklySummary(emptyList(), today, zoneId)

        assertNull(summary.days.first().averageScore)
        assertEquals(0, summary.days.first().logCount)
    }

    @Test
    fun weeklySummary_missingDayIsNotTreatedAsZero() {
        val summary = analytics.weeklySummary(emptyList(), today, zoneId)

        assertNull(summary.averageScore)
        assertTrue(summary.days.all { it.averageScore == null })
    }

    @Test
    fun weeklySummary_averageExcludesMissingDays() {
        val summary = analytics.weeklySummary(
            logs = listOf(
                sampleMoodLog(id = 1, score = 4, recordedAt = epoch(2026, 8, 30, 8, 0)),
                sampleMoodLog(id = 2, score = 8, recordedAt = epoch(2026, 8, 31, 12, 0)),
            ),
            today = today,
            zoneId = zoneId,
        )

        assertEquals(6.0, summary.averageScore ?: 0.0, 0.001)
    }

    @Test
    fun weeklySummary_usesZoneIdForDateBoundary() {
        val utcEpoch = ZonedDateTime.of(2026, 8, 30, 15, 30, 0, 0, ZoneId.of("UTC"))
            .toInstant()
            .toEpochMilli()

        val summary = analytics.weeklySummary(
            logs = listOf(sampleMoodLog(id = 1, score = 9, recordedAt = utcEpoch)),
            today = today,
            zoneId = zoneId,
        )

        assertEquals(1, summary.days.last().logCount)
        assertEquals(9.0, summary.days.last().averageScore ?: 0.0, 0.001)
    }

    @Test
    fun statistics_emptyLogsHasNoScores() {
        val statistics = analytics.statistics(emptyList())

        assertEquals(0, statistics.logCount)
        assertNull(statistics.averageScore)
        assertNull(statistics.highestScore)
        assertNull(statistics.lowestScore)
    }

    @Test
    fun statistics_singleLogAverageHighestLowest() {
        val statistics = analytics.statistics(
            listOf(sampleMoodLog(id = 1, score = 7)),
        )

        assertEquals(1, statistics.logCount)
        assertEquals(7.0, statistics.averageScore ?: 0.0, 0.001)
        assertEquals(7, statistics.highestScore)
        assertEquals(7, statistics.lowestScore)
    }

    @Test
    fun statistics_multipleLogsAverage() {
        val statistics = analytics.statistics(
            listOf(
                sampleMoodLog(id = 1, score = 4),
                sampleMoodLog(id = 2, score = 8),
                sampleMoodLog(id = 3, score = 9),
            ),
        )

        assertEquals(7.0, statistics.averageScore ?: 0.0, 0.001)
    }

    @Test
    fun statistics_highestScore() {
        val statistics = analytics.statistics(
            listOf(sampleMoodLog(id = 1, score = 4), sampleMoodLog(id = 2, score = 9)),
        )

        assertEquals(9, statistics.highestScore)
    }

    @Test
    fun statistics_lowestScore() {
        val statistics = analytics.statistics(
            listOf(sampleMoodLog(id = 1, score = 4), sampleMoodLog(id = 2, score = 9)),
        )

        assertEquals(4, statistics.lowestScore)
    }

    @Test
    fun statistics_logCount() {
        val statistics = analytics.statistics(
            listOf(sampleMoodLog(id = 1, score = 4), sampleMoodLog(id = 2, score = 9)),
        )

        assertEquals(2, statistics.logCount)
    }

    @Test
    fun sleepComparison_excludesNullSleepHours() {
        val comparison = analytics.sleepMoodComparison(
            listOf(sampleMoodLog(id = 1, score = 9, sleepHours = null)),
        )

        assertEquals(0, comparison.atLeastSevenHours.logCount)
        assertEquals(0, comparison.underSevenHours.logCount)
    }

    @Test
    fun sleepComparison_sevenHoursBelongsToAtLeastSevenGroup() {
        val comparison = analytics.sleepMoodComparison(
            listOf(sampleMoodLog(id = 1, score = 8, sleepHours = 7.0)),
        )

        assertEquals(1, comparison.atLeastSevenHours.logCount)
        assertEquals(0, comparison.underSevenHours.logCount)
    }

    @Test
    fun sleepComparison_sixPointNineBelongsToUnderSevenGroup() {
        val comparison = analytics.sleepMoodComparison(
            listOf(sampleMoodLog(id = 1, score = 8, sleepHours = 6.9)),
        )

        assertEquals(0, comparison.atLeastSevenHours.logCount)
        assertEquals(1, comparison.underSevenHours.logCount)
    }

    @Test
    fun sleepComparison_calculatesGroupAverages() {
        val comparison = analytics.sleepMoodComparison(sleepComparisonLogs())

        assertEquals(8.0, comparison.atLeastSevenHours.averageScore ?: 0.0, 0.001)
        assertEquals(5.0, comparison.underSevenHours.averageScore ?: 0.0, 0.001)
    }

    @Test
    fun sleepComparison_calculatesGroupCounts() {
        val comparison = analytics.sleepMoodComparison(sleepComparisonLogs())

        assertEquals(3, comparison.atLeastSevenHours.logCount)
        assertEquals(3, comparison.underSevenHours.logCount)
    }

    @Test
    fun sleepComparison_enoughDataWhenBothGroupsHaveThreeLogs() {
        val comparison = analytics.sleepMoodComparison(sleepComparisonLogs())

        assertTrue(comparison.enoughData)
    }

    @Test
    fun sleepComparison_notEnoughDataWhenOneGroupHasTwoLogs() {
        val comparison = analytics.sleepMoodComparison(sleepComparisonLogs().dropLast(1))

        assertFalse(comparison.enoughData)
        assertNull(comparison.difference)
    }

    @Test
    fun sleepComparison_calculatesDifferenceAsAtLeastSevenMinusUnderSeven() {
        val comparison = analytics.sleepMoodComparison(sleepComparisonLogs())

        assertEquals(3.0, comparison.difference ?: 0.0, 0.001)
    }

    @Test
    fun sleepComparison_differenceUnderPointFiveIsNotMeaningful() {
        val comparison = analytics.sleepMoodComparison(
            listOf(
                sampleMoodLog(id = 1, score = 7, sleepHours = 7.0),
                sampleMoodLog(id = 2, score = 8, sleepHours = 7.5),
                sampleMoodLog(id = 3, score = 8, sleepHours = 8.0),
                sampleMoodLog(id = 4, score = 7, sleepHours = 6.0),
                sampleMoodLog(id = 5, score = 7, sleepHours = 6.5),
                sampleMoodLog(id = 6, score = 8, sleepHours = 6.9),
            ),
        )

        assertTrue(comparison.enoughData)
        assertFalse(comparison.hasMeaningfulDifference)
    }

    @Test
    fun sleepComparison_differencePointFiveOrMoreIsMeaningful() {
        val comparison = analytics.sleepMoodComparison(sleepComparisonLogs())

        assertTrue(comparison.hasMeaningfulDifference)
    }

    @Test
    fun referenceTrend_isTrueForTwentyNineLogs() {
        assertTrue(analytics.isReferenceTrend(29))
    }

    @Test
    fun referenceTrend_isFalseForThirtyLogs() {
        assertFalse(analytics.isReferenceTrend(30))
    }

    private fun sleepComparisonLogs(): List<MoodLog> = listOf(
        sampleMoodLog(id = 1, score = 7, sleepHours = 7.0),
        sampleMoodLog(id = 2, score = 8, sleepHours = 7.5),
        sampleMoodLog(id = 3, score = 9, sleepHours = 8.0),
        sampleMoodLog(id = 4, score = 4, sleepHours = 5.5),
        sampleMoodLog(id = 5, score = 5, sleepHours = 6.0),
        sampleMoodLog(id = 6, score = 6, sleepHours = 6.9),
    )

    private fun sampleMoodLog(
        id: Long,
        score: Int,
        recordedAt: Long = epoch(2026, 8, 31, 10, 0),
        sleepHours: Double? = null,
    ): MoodLog = MoodLog(
        id = id,
        recordedAtEpochMillis = recordedAt,
        score = score,
        comment = "メモ",
        sleepHours = sleepHours,
        steps = null,
        tagNames = emptyList(),
        createdAtEpochMillis = recordedAt,
        updatedAtEpochMillis = recordedAt,
    )

    private fun epoch(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
    ): Long = ZonedDateTime.of(year, month, day, hour, minute, 0, 0, zoneId)
        .toInstant()
        .toEpochMilli()
}
