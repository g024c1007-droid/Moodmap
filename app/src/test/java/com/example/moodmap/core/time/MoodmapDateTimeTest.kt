package com.example.moodmap.core.time

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoodmapDateTimeTest {
    @Test
    fun localDate_usesProvidedZone() {
        val epochMillis = ZonedDateTime.of(2026, 8, 31, 0, 30, 0, 0, ZoneId.of("Asia/Tokyo"))
            .toInstant()
            .toEpochMilli()

        assertEquals(
            LocalDate.of(2026, 8, 30),
            MoodmapDateTime.localDate(epochMillis, ZoneId.of("UTC")),
        )
        assertEquals(
            LocalDate.of(2026, 8, 31),
            MoodmapDateTime.localDate(epochMillis, ZoneId.of("Asia/Tokyo")),
        )
    }

    @Test
    fun calendarDates_startsOnSundayAndFillsCompleteWeeks() {
        val dates = MoodmapDateTime.calendarDates(YearMonth.of(2026, 8))

        assertEquals(LocalDate.of(2026, 8, 1), dates[6])
        assertEquals(42, dates.size)
        assertTrue(dates.take(6).all { it == null })
    }

    @Test
    fun calendarDates_handlesLeapYearFebruary() {
        val dates = MoodmapDateTime.calendarDates(YearMonth.of(2024, 2))

        assertTrue(LocalDate.of(2024, 2, 29) in dates)
        assertEquals(35, dates.size)
    }
}
