package com.example.moodmap.feature.log

import com.example.moodmap.domain.model.MoodLog
import com.example.moodmap.domain.model.Tag
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoodLogUiMapperTest {
    private val zoneId: ZoneId = ZoneId.of("Asia/Tokyo")

    @Test
    fun buildDayGroups_groupsByDateAndSortsNewestFirst() {
        val logs = listOf(
            sampleMoodLog(id = 1, score = 4, recordedAt = epoch(2026, 8, 30, 21, 0)),
            sampleMoodLog(id = 2, score = 8, recordedAt = epoch(2026, 8, 31, 8, 0)),
            sampleMoodLog(id = 3, score = 6, recordedAt = epoch(2026, 8, 31, 20, 0)),
        )

        val groups = MoodLogUiMapper.buildDayGroups(logs, zoneId = zoneId)

        assertEquals(listOf(LocalDate.of(2026, 8, 31), LocalDate.of(2026, 8, 30)), groups.map { it.date })
        assertEquals(listOf(3L, 2L), groups.first().logs.map { it.id })
        assertEquals("7.0", groups.first().averageScoreText)
    }

    @Test
    fun buildDayGroups_filtersBySingleTag() {
        val logs = listOf(
            sampleMoodLog(id = 1, score = 5, tagNames = listOf("睡眠")),
            sampleMoodLog(id = 2, score = 9, tagNames = listOf("運動")),
        )

        val groups = MoodLogUiMapper.buildDayGroups(logs, selectedTag = "運動", zoneId = zoneId)

        assertEquals(1, groups.single().logs.size)
        assertEquals(2L, groups.single().logs.single().id)
    }

    @Test
    fun availableTags_usesRepositoryTagsAndLogTagsWithoutDuplicates() {
        val tags = listOf(Tag(1, "睡眠"), Tag(2, "仕事"))
        val logs = listOf(sampleMoodLog(id = 1, score = 5, tagNames = listOf("睡眠", "散歩")))

        val availableTags = MoodLogUiMapper.availableTags(logs, tags)

        assertEquals(listOf("仕事", "散歩", "睡眠"), availableTags)
    }

    @Test
    fun filterLogs_unknownTagReturnsEmptyList() {
        val logs = listOf(sampleMoodLog(id = 1, score = 5, tagNames = listOf("睡眠")))

        assertTrue(MoodLogUiMapper.filterLogs(logs, selectedTag = "未使用").isEmpty())
    }

    @Test
    fun toUiModel_formatsDateAndSupportFields() {
        val uiModel = MoodLogUiMapper.toUiModel(
            sampleMoodLog(
                id = 1,
                score = 8,
                recordedAt = epoch(2026, 8, 31, 9, 5),
                sleepHours = 7.5,
                steps = 4321,
            ),
            zoneId,
        )

        assertEquals("09:05", uiModel.recordedTimeText)
        assertEquals("睡眠 7.5時間", uiModel.sleepHoursText)
        assertEquals("歩数 4321歩", uiModel.stepsText)
        assertEquals("好調", uiModel.moodLabel)
    }

    private fun sampleMoodLog(
        id: Long,
        score: Int,
        recordedAt: Long = epoch(2026, 8, 31, 10, 0),
        tagNames: List<String> = emptyList(),
        sleepHours: Double? = null,
        steps: Int? = null,
    ): MoodLog = MoodLog(
        id = id,
        recordedAtEpochMillis = recordedAt,
        score = score,
        comment = "メモ",
        sleepHours = sleepHours,
        steps = steps,
        tagNames = tagNames,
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
