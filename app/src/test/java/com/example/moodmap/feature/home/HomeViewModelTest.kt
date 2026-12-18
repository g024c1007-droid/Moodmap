package com.example.moodmap.feature.home

import com.example.moodmap.domain.model.MoodLog
import com.example.moodmap.domain.analysis.MoodAnalytics
import com.example.moodmap.testing.FakeMoodLogRepository
import com.example.moodmap.testing.FakeTimeProvider
import com.example.moodmap.testing.MainDispatcherRule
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
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun uiState_groupsLogsByDateAndCalculatesAverage() = runTest {
        val repository = FakeMoodLogRepository(
            initialLogs = listOf(
                sampleMoodLog(id = 1, score = 4, recordedAt = epoch(2026, 8, 31, 8, 0)),
                sampleMoodLog(id = 2, score = 8, recordedAt = epoch(2026, 8, 31, 20, 0)),
                sampleMoodLog(id = 3, score = 7, recordedAt = epoch(2026, 8, 30, 20, 0)),
            ),
        )
        val viewModel = homeViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(2, viewModel.uiState.value.dayGroups.size)
        assertEquals("6.0", viewModel.uiState.value.dayGroups.first().averageScoreText)
        assertEquals(listOf(2L, 1L), viewModel.uiState.value.dayGroups.first().logs.map { it.id })
    }

    @Test
    fun selectTag_filtersLogsAndKeepsEmptyStateForNoMatches() = runTest {
        val repository = FakeMoodLogRepository(
            initialLogs = listOf(
                sampleMoodLog(id = 1, score = 5, tagNames = listOf("睡眠")),
                sampleMoodLog(id = 2, score = 9, tagNames = listOf("運動")),
            ),
        )
        val viewModel = homeViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        viewModel.selectTag("運動")
        advanceUntilIdle()
        assertEquals(listOf(2L), viewModel.uiState.value.dayGroups.single().logs.map { it.id })

        viewModel.selectTag("未使用")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isFilterEmpty)
    }

    @Test
    fun uiState_containsWeeklySummary() = runTest {
        val now = epoch(2026, 8, 31, 10, 0)
        val repository = FakeMoodLogRepository(
            initialLogs = listOf(
                sampleMoodLog(id = 1, score = 4, recordedAt = epoch(2026, 8, 30, 8, 0)),
                sampleMoodLog(id = 2, score = 8, recordedAt = now),
            ),
        )
        val viewModel = homeViewModel(repository, now)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.weeklySummary?.totalLogCount)
        assertEquals(6.0, viewModel.uiState.value.weeklySummary?.averageScore ?: 0.0, 0.001)
    }

    private fun homeViewModel(
        repository: FakeMoodLogRepository,
        now: Long = epoch(2026, 8, 31, 10, 0),
    ): HomeViewModel = HomeViewModel(
        moodLogRepository = repository,
        moodAnalytics = MoodAnalytics(),
        timeProvider = FakeTimeProvider(now),
        defaultDispatcher = UnconfinedTestDispatcher(),
    )

    private fun sampleMoodLog(
        id: Long,
        score: Int,
        recordedAt: Long = epoch(2026, 8, 31, 10, 0),
        tagNames: List<String> = emptyList(),
    ): MoodLog = MoodLog(
        id = id,
        recordedAtEpochMillis = recordedAt,
        score = score,
        comment = "メモ",
        sleepHours = null,
        steps = null,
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
    ): Long = ZonedDateTime.of(year, month, day, hour, minute, 0, 0, ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}
