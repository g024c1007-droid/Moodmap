package com.example.moodmap.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodmap.core.designsystem.moodScorePresentation
import com.example.moodmap.core.time.MoodmapDateTime
import com.example.moodmap.core.util.TimeProvider
import com.example.moodmap.data.repository.MoodLogRepository
import com.example.moodmap.feature.log.CalendarDayUiModel
import com.example.moodmap.feature.log.MoodLogUiMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class CalendarViewModel @Inject constructor(
    moodLogRepository: MoodLogRepository,
    timeProvider: TimeProvider,
) : ViewModel() {
    private val zoneId = ZoneId.systemDefault()
    private val today = MoodmapDateTime.localDate(timeProvider.nowEpochMillis(), zoneId)
    private val displayedYearMonth = MutableStateFlow(YearMonth.from(today))
    private val selectedDate = MutableStateFlow(today)

    val uiState: StateFlow<CalendarUiState> = combine(
        moodLogRepository.observeAllMoodLogs(),
        displayedYearMonth,
        selectedDate,
    ) { logs, yearMonth, selected ->
        val logsByDate = logs.groupBy { MoodmapDateTime.localDate(it.recordedAtEpochMillis, zoneId) }
        val selectedLogs = logsByDate[selected].orEmpty()
            .sortedByDescending { it.recordedAtEpochMillis }
        val selectedAverage = MoodLogUiMapper.averageScore(selectedLogs)
        CalendarUiState(
            displayedYearMonth = yearMonth,
            displayedMonthText = MoodmapDateTime.formatYearMonth(yearMonth),
            calendarDays = MoodmapDateTime.calendarDates(yearMonth).map { date ->
                date.toCalendarDayUiModel(
                    selectedDate = selected,
                    logsByDate = logsByDate,
                )
            },
            selectedDate = selected,
            selectedDateText = MoodmapDateTime.formatSelectedDate(selected),
            selectedDateAverage = selectedAverage,
            selectedDateAverageText = selectedAverage?.let(MoodLogUiMapper::formatAverage),
            selectedDateLogCount = selectedLogs.size,
            selectedDateLogs = selectedLogs.map { MoodLogUiMapper.toUiModel(it, zoneId) },
            isLoading = false,
        )
    }
        .catch {
            emit(
                CalendarUiState(
                    isLoading = false,
                    errorMessage = "カレンダーの読み込みに失敗しました",
                ),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CalendarUiState(),
        )

    fun previousMonth() {
        moveMonth(displayedYearMonth.value.minusMonths(1))
    }

    fun nextMonth() {
        moveMonth(displayedYearMonth.value.plusMonths(1))
    }

    fun goToToday() {
        displayedYearMonth.value = YearMonth.from(today)
        selectedDate.value = today
    }

    fun selectDate(date: LocalDate) {
        displayedYearMonth.value = YearMonth.from(date)
        selectedDate.value = date
    }

    private fun moveMonth(nextMonth: YearMonth) {
        displayedYearMonth.value = nextMonth
        val currentSelected = selectedDate.value
        val nextDayOfMonth = currentSelected.dayOfMonth.coerceAtMost(nextMonth.lengthOfMonth())
        selectedDate.value = nextMonth.atDay(nextDayOfMonth)
    }

    private fun LocalDate?.toCalendarDayUiModel(
        selectedDate: LocalDate,
        logsByDate: Map<LocalDate, List<com.example.moodmap.domain.model.MoodLog>>,
    ): CalendarDayUiModel {
        if (this == null) {
            return CalendarDayUiModel(
                date = null,
                dayText = "",
                isToday = false,
                isSelected = false,
                hasLogs = false,
                averageScore = null,
                averageScoreText = null,
                moodColor = null,
            )
        }
        val dayLogs = logsByDate[this].orEmpty()
        val average = MoodLogUiMapper.averageScore(dayLogs)
        val presentation = average?.let { moodScorePresentation(it) }
        return CalendarDayUiModel(
            date = this,
            dayText = dayOfMonth.toString(),
            isToday = this == today,
            isSelected = this == selectedDate,
            hasLogs = dayLogs.isNotEmpty(),
            averageScore = average,
            averageScoreText = average?.let(MoodLogUiMapper::formatAverage),
            moodColor = presentation?.color,
        )
    }
}
