package com.example.moodmap.feature.checkin

import androidx.lifecycle.SavedStateHandle
import com.example.moodmap.domain.model.MoodLog
import com.example.moodmap.testing.FakeMoodLogRepository
import com.example.moodmap.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CheckInViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun save_withValidInput_callsRepository() = runTest {
        val repository = FakeMoodLogRepository()
        val viewModel = CheckInViewModel(SavedStateHandle(), repository)

        viewModel.onScoreChange(8)
        viewModel.onCommentChange(" よい集中 ")
        viewModel.onSleepHoursChange("7.5")
        viewModel.onStepsChange("8000")
        viewModel.onNewTagTextChange("集中")
        viewModel.onAddTag()
        viewModel.save()
        advanceUntilIdle()

        assertEquals(1, repository.createCalls)
        assertEquals("よい集中", repository.lastCreatedInput?.comment)
        assertEquals(listOf("集中"), repository.lastCreatedInput?.tagNames)
    }

    @Test
    fun save_withInvalidInput_doesNotCallRepository() = runTest {
        val repository = FakeMoodLogRepository()
        val viewModel = CheckInViewModel(SavedStateHandle(), repository)

        viewModel.save()
        advanceUntilIdle()

        assertEquals(0, repository.createCalls)
        assertTrue(viewModel.uiState.value.validationErrors.isNotEmpty())
    }

    @Test
    fun save_whileSaving_preventsDuplicateCalls() = runTest {
        val repository = FakeMoodLogRepository().apply {
            createGate = CompletableDeferred()
        }
        val viewModel = CheckInViewModel(SavedStateHandle(), repository)

        viewModel.onScoreChange(7)
        viewModel.save()
        viewModel.save()

        assertEquals(1, repository.createCalls)
        repository.createGate?.complete(Unit)
        advanceUntilIdle()
    }

    @Test
    fun saveSuccess_setsCompletedState() = runTest {
        val viewModel = CheckInViewModel(SavedStateHandle(), FakeMoodLogRepository())

        viewModel.onScoreChange(6)
        viewModel.save()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.saveCompleted)
    }

    @Test
    fun saveFailure_keepsInput() = runTest {
        val repository = FakeMoodLogRepository().apply {
            failOnCreate = true
        }
        val viewModel = CheckInViewModel(SavedStateHandle(), repository)

        viewModel.onScoreChange(6)
        viewModel.onCommentChange("消えない入力")
        viewModel.save()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.saveCompleted)
        assertEquals("消えない入力", viewModel.uiState.value.comment)
        assertNotNull(viewModel.uiState.value.generalError)
    }

    @Test
    fun edit_loadsExistingMoodLog() = runTest {
        val repository = FakeMoodLogRepository(
            initialLogs = listOf(sampleMoodLog(id = 3, score = 9, tagNames = listOf("朝"))),
        )
        val viewModel = CheckInViewModel(SavedStateHandle(mapOf("logId" to 3L)), repository)
        advanceUntilIdle()

        assertEquals(9, viewModel.uiState.value.score)
        assertEquals(listOf("朝"), viewModel.uiState.value.selectedTags)
    }

    @Test
    fun delete_callsRepositoryAndCompletes() = runTest {
        val repository = FakeMoodLogRepository(
            initialLogs = listOf(sampleMoodLog(id = 4)),
        )
        val viewModel = CheckInViewModel(SavedStateHandle(mapOf("logId" to 4L)), repository)
        advanceUntilIdle()

        viewModel.delete()
        advanceUntilIdle()

        assertEquals(1, repository.deleteCalls)
        assertEquals(4L, repository.lastDeletedId)
        assertTrue(viewModel.uiState.value.saveCompleted)
    }

    private fun sampleMoodLog(
        id: Long = 1,
        score: Int = 5,
        tagNames: List<String> = emptyList(),
    ): MoodLog = MoodLog(
        id = id,
        recordedAtEpochMillis = 1_000,
        score = score,
        comment = "memo",
        sleepHours = 7.0,
        steps = 1_000,
        tagNames = tagNames,
        createdAtEpochMillis = 1_000,
        updatedAtEpochMillis = 1_000,
    )
}
