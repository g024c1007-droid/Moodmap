package com.example.moodmap.feature.calendar

import com.example.moodmap.domain.model.MoodLog
import com.example.moodmap.testing.FakeMoodLogRepository
import com.example.moodmap.testing.FakeTimeProvider
import com.example.moodmap.testing.MainDispatcherRule
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialState_selectsTodayAndBuildsCurrentMonth() = runTest {
        val now = epoch(2026, 8, 31, 10, 0)
        val viewModel = CalendarViewModel(
            moodLogRepository = FakeMoodLogRepository(
                initialLogs = listOf(sampleMoodLog(id = 1, score = 8, recordedAt = now)),
            ),
            timeProvider = FakeTimeProvider(now),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(YearMonth.of(2026, 8), viewModel.uiState.value.displayedYearMonth)
        assertEquals(LocalDate.of(2026, 8, 31), viewModel.uiState.value.selectedDate)
        assertEquals("8.0", viewModel.uiState.value.selectedDateAverageText)
    }

    @Test
    fun selectDate_updatesSelectedLogsAndAverage() = runTest {
        val viewModel = CalendarViewModel(
            moodLogRepository = FakeMoodLogRepository(
                initialLogs = listOf(
                    sampleMoodLog(id = 1, score = 4, recordedAt = epoch(2026, 8, 30, 8, 0)),
                    sampleMoodLog(id = 2, score = 8, recordedAt = epoch(2026, 8, 30, 20, 0)),
                    sampleMoodLog(id = 3, score = 9, recordedAt = epoch(2026, 8, 31, 9, 0)),
                ),
            ),
            timeProvider = FakeTimeProvider(epoch(2026, 8, 31, 10, 0)),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.selectDate(LocalDate.of(2026, 8, 30))
        advanceUntilIdle()

        assertEquals("6.0", viewModel.uiState.value.selectedDateAverageText)
        assertEquals(listOf(2L, 1L), viewModel.uiState.value.selectedDateLogs.map { it.id })
    }

    @Test
    fun monthNavigationKeepsValidSelectedDay() = runTest {
        val viewModel = CalendarViewModel(
            moodLogRepository = FakeMoodLogRepository(),
            timeProvider = FakeTimeProvider(epoch(2026, 3, 31, 10, 0)),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.previousMonth()
        advanceUntilIdle()

        assertEquals(YearMonth.of(2026, 2), viewModel.uiState.value.displayedYearMonth)
        assertEquals(LocalDate.of(2026, 2, 28), viewModel.uiState.value.selectedDate)
    }

    @Test
    fun calendarDays_markTodaySelectedAndLoggedDays() = runTest {
        val today = epoch(2026, 8, 31, 10, 0)
        val viewModel = CalendarViewModel(
            moodLogRepository = FakeMoodLogRepository(
                initialLogs = listOf(sampleMoodLog(id = 1, score = 8, recordedAt = today)),
            ),
            timeProvider = FakeTimeProvider(today),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        val todayCell = viewModel.uiState.value.calendarDays.single {
            it.date == LocalDate.of(2026, 8, 31)
        }
        assertTrue(todayCell.isToday)
        assertTrue(todayCell.isSelected)
        assertTrue(todayCell.hasLogs)
        assertEquals("8.0", todayCell.averageScoreText)
    }

    private fun sampleMoodLog(
        id: Long,
        score: Int,
        recordedAt: Long,
    ): MoodLog = MoodLog(
        id = id,
        recordedAtEpochMillis = recordedAt,
        score = score,
        comment = "メモ",
        sleepHours = null,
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
    ): Long = ZonedDateTime.of(year, month, day, hour, minute, 0, 0, ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}
