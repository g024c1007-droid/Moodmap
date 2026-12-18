package com.example.moodmap.feature.calendar

import com.example.moodmap.feature.log.CalendarDayUiModel
import com.example.moodmap.feature.log.MoodLogUiModel
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val displayedYearMonth: YearMonth = YearMonth.now(),
    val displayedMonthText: String = "",
    val calendarDays: List<CalendarDayUiModel> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedDateText: String = "",
    val selectedDateAverage: Double? = null,
    val selectedDateAverageText: String? = null,
    val selectedDateLogCount: Int = 0,
    val selectedDateLogs: List<MoodLogUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
