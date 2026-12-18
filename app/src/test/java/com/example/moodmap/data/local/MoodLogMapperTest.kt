package com.example.moodmap.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class MoodLogMapperTest {
    @Test
    fun entityToDomainAndBack_keepsValues() {
        val entity = MoodLogEntity(
            id = 7,
            recordedAtEpochMillis = 1_000,
            score = 8,
            comment = "集中できた",
            sleepHours = 7.5,
            steps = 8_000,
            createdAtEpochMillis = 900,
            updatedAtEpochMillis = 950,
        )

        val domain = entity.toDomain()
        val roundTrip = domain.toEntity()

        assertEquals(entity, roundTrip)
    }
}
