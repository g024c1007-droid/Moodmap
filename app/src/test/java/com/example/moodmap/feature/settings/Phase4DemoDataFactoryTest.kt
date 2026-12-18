package com.example.moodmap.feature.settings

import com.example.moodmap.domain.analysis.MoodAnalytics
import com.example.moodmap.domain.model.MoodLog
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase4DemoDataFactoryTest {
    private val zoneId = ZoneId.of("Asia/Tokyo")
    private val today = LocalDate.of(2026, 8, 31)

    @Test
    fun createInputs_returnsThirtyDeterministicDemoLogs() {
        val first = Phase4DemoDataFactory.createInputs(today, zoneId)
        val second = Phase4DemoDataFactory.createInputs(today, zoneId)

        assertEquals(30, first.size)
        assertEquals(first, second)
    }

    @Test
    fun createInputs_containsDemoMarkerAndJapaneseContent() {
        val inputs = Phase4DemoDataFactory.createInputs(today, zoneId)

        assertTrue(inputs.all { it.comment?.startsWith(Phase4DemoDataFactory.COMMENT_PREFIX) == true })
        assertTrue(inputs.all { Phase4DemoDataFactory.DEMO_TAG in it.tagNames })
        assertTrue(inputs.any { it.comment?.contains("今日は調子がいい") == true })
    }

    @Test
    fun createInputs_hasEnoughSleepGroupsAndNullSleepLogs() {
        val inputs = Phase4DemoDataFactory.createInputs(today, zoneId)

        assertTrue(inputs.count { (it.sleepHours ?: -1.0) >= 7.0 } >= 3)
        assertTrue(inputs.count { it.sleepHours?.let { sleepHours -> sleepHours < 7.0 } == true } >= 3)
        assertTrue(inputs.any { it.sleepHours == null })
    }

    @Test
    fun createInputs_producesMeaningfulSleepDifference() {
        val logs = Phase4DemoDataFactory.createInputs(today, zoneId)
            .mapIndexed { index, input ->
                MoodLog(
                    id = index.toLong() + 1,
                    recordedAtEpochMillis = requireNotNull(input.recordedAtEpochMillis),
                    score = input.score,
                    comment = input.comment,
                    sleepHours = input.sleepHours,
                    steps = input.steps,
                    tagNames = input.tagNames,
                    createdAtEpochMillis = requireNotNull(input.recordedAtEpochMillis),
                    updatedAtEpochMillis = requireNotNull(input.recordedAtEpochMillis),
                )
            }
        val comparison = MoodAnalytics().sleepMoodComparison(logs)

        assertTrue(comparison.enoughData)
        assertTrue(comparison.hasMeaningfulDifference)
        assertTrue((comparison.difference ?: 0.0) >= 0.5)
    }

    @Test
    fun isDemoLog_requiresStoredMarkerAndTag() {
        assertTrue(
            Phase4DemoDataFactory.isDemoLog(
                comment = "${Phase4DemoDataFactory.COMMENT_PREFIX} 確認用",
                tagNames = listOf(Phase4DemoDataFactory.DEMO_TAG),
            ),
        )
        assertTrue(
            !Phase4DemoDataFactory.isDemoLog(
                comment = "${Phase4DemoDataFactory.COMMENT_PREFIX} 確認用",
                tagNames = listOf("通常タグ"),
            ),
        )
    }
}
