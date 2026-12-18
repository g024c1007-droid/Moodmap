package com.example.moodmap.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MoodLogValidationTest {
    @Test
    fun scoreRange_acceptsOneToTen() {
        MoodLog.SCORE_RANGE.forEach { score ->
            val moodLog = sampleMoodLog(score = score)

            assertEquals(score, moodLog.score)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun scoreRange_rejectsZero() {
        sampleMoodLog(score = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun scoreRange_rejectsEleven() {
        sampleMoodLog(score = 11)
    }

    private fun sampleMoodLog(score: Int): MoodLog = MoodLog(
        id = 1,
        recordedAtEpochMillis = 1_000,
        score = score,
        comment = null,
        sleepHours = null,
        steps = null,
        createdAtEpochMillis = 1_000,
        updatedAtEpochMillis = 1_000,
    )
}
