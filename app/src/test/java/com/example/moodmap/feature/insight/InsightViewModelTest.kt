package com.example.moodmap.feature.insight

import com.example.moodmap.domain.analysis.MoodAnalytics
import com.example.moodmap.domain.model.MoodLog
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
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InsightViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun uiState_updatesWhenRepositoryLogsChange() = runTest {
        val repository = FakeMoodLogRepository(
            initialLogs = listOf(sampleMoodLog(id = 1, score = 4)),
        )
        val viewModel = insightViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        repository.setLogs(
            listOf(
                sampleMoodLog(id = 1, score = 4),
                sampleMoodLog(id = 2, score = 8),
            ),
        )
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.totalLogCount)
        assertEquals(6.0, viewModel.uiState.value.statistics?.averageScore ?: 0.0, 0.001)
    }

    @Test
    fun uiState_reanalyzesAfterNewLogEquivalent() = runTest {
        val repository = FakeMoodLogRepository()
        val viewModel = insightViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        repository.setLogs(listOf(sampleMoodLog(id = 1, score = 9)))
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.weeklySummary?.totalLogCount)
        assertEquals(9, viewModel.uiState.value.statistics?.highestScore)
    }

    @Test
    fun uiState_updatesStatisticsAfterDeleteEquivalent() = runTest {
        val repository = FakeMoodLogRepository(
            initialLogs = listOf(
                sampleMoodLog(id = 1, score = 4),
                sampleMoodLog(id = 2, score = 9),
            ),
        )
        val viewModel = insightViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        repository.setLogs(listOf(sampleMoodLog(id = 1, score = 4)))
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.totalLogCount)
        assertEquals(4, viewModel.uiState.value.statistics?.highestScore)
        assertEquals(4, viewModel.uiState.value.statistics?.lowestScore)
    }

    @Test
    fun uiState_referenceTrendIsFalseAtThirtyLogs() = runTest {
        val repository = FakeMoodLogRepository(
            initialLogs = (1L..30L).map { id -> sampleMoodLog(id = id, score = 6) },
        )
        val viewModel = insightViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isReferenceTrend)
    }

    private fun insightViewModel(repository: FakeMoodLogRepository): InsightViewModel =
        InsightViewModel(
            moodLogRepository = repository,
            moodAnalytics = MoodAnalytics(),
            timeProvider = FakeTimeProvider(epoch(2026, 8, 31, 10, 0)),
            defaultDispatcher = UnconfinedTestDispatcher(),
        )

    private fun sampleMoodLog(
        id: Long,
        score: Int,
    ): MoodLog {
        val recordedAt = epoch(2026, 8, 31, 10, 0)
        return MoodLog(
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
    }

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
