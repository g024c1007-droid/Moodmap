package com.example.moodmap.core.time

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object MoodmapDateTime {
    private val dayHeaderFormatter = DateTimeFormatter.ofPattern("M月d日(E)", Locale.JAPAN)
    private val selectedDateFormatter = DateTimeFormatter.ofPattern("M月d日(E)", Locale.JAPAN)
    private val yearMonthFormatter = DateTimeFormatter.ofPattern("yyyy年M月", Locale.JAPAN)
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm", Locale.JAPAN)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.JAPAN)

    fun localDate(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): LocalDate = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()

    fun localTime(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): LocalTime = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalTime()

    fun formatDayHeader(date: LocalDate): String = dayHeaderFormatter.format(date)

    fun formatSelectedDate(date: LocalDate): String = selectedDateFormatter.format(date)

    fun formatYearMonth(yearMonth: YearMonth): String = yearMonthFormatter.format(yearMonth)

    fun formatDateTime(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String = dateTimeFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(zoneId))

    fun formatTime(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String = timeFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(zoneId))

    fun isSameDay(
        firstEpochMillis: Long,
        secondEpochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Boolean = localDate(firstEpochMillis, zoneId) == localDate(secondEpochMillis, zoneId)

    fun monthStart(yearMonth: YearMonth): LocalDate = yearMonth.atDay(1)

    fun monthEndExclusive(yearMonth: YearMonth): LocalDate = yearMonth.plusMonths(1).atDay(1)

    fun calendarDates(yearMonth: YearMonth): List<LocalDate?> {
        val firstDay = yearMonth.atDay(1)
        val leadingEmptyDays = firstDay.dayOfWeek.value % DAYS_IN_WEEK
        val dateCells = (1..yearMonth.lengthOfMonth()).map { yearMonth.atDay(it) }
        val cellsBeforeTrailing = leadingEmptyDays + dateCells.size
        val trailingEmptyDays = (DAYS_IN_WEEK - cellsBeforeTrailing % DAYS_IN_WEEK) % DAYS_IN_WEEK
        return List(leadingEmptyDays) { null } + dateCells + List(trailingEmptyDays) { null }
    }

    private const val DAYS_IN_WEEK = 7
}
