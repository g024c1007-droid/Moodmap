package com.example.moodmap.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodmap.core.time.MoodmapDateTime
import com.example.moodmap.core.util.IoDispatcher
import com.example.moodmap.core.util.TimeProvider
import com.example.moodmap.data.repository.MoodLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class Phase4DemoDataViewModel @Inject constructor(
    private val moodLogRepository: MoodLogRepository,
    private val demoDataStore: Phase4DemoDataStore,
    private val timeProvider: TimeProvider,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {
    private val _uiState = MutableStateFlow(Phase4DemoDataUiState())
    val uiState: StateFlow<Phase4DemoDataUiState> = _uiState.asStateFlow()

    fun createDemoData() {
        if (_uiState.value.isWorking) return
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, message = null, errorMessage = null) }
            runCatching {
                withContext(ioDispatcher) {
                    deleteStoredDemoLogs()
                    val zoneId = ZoneId.systemDefault()
                    val today = MoodmapDateTime.localDate(timeProvider.nowEpochMillis(), zoneId)
                    val ids = Phase4DemoDataFactory.createInputs(today, zoneId)
                        .map { input -> moodLogRepository.createMoodLog(input) }
                    demoDataStore.saveDemoLogIds(ids)
                    ids.size
                }
            }.onSuccess { count ->
                _uiState.update {
                    it.copy(
                        isWorking = false,
                        message = "デモデータ${count}件を作成しました",
                        errorMessage = null,
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isWorking = false,
                        message = null,
                        errorMessage = "デモデータの作成に失敗しました",
                    )
                }
            }
        }
    }

    fun deleteDemoData() {
        if (_uiState.value.isWorking) return
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, message = null, errorMessage = null) }
            runCatching {
                withContext(ioDispatcher) {
                    deleteStoredDemoLogs()
                }
            }.onSuccess { count ->
                _uiState.update {
                    it.copy(
                        isWorking = false,
                        message = "デモデータ${count}件を削除しました",
                        errorMessage = null,
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isWorking = false,
                        message = null,
                        errorMessage = "デモデータの削除に失敗しました",
                    )
                }
            }
        }
    }

    private suspend fun deleteStoredDemoLogs(): Int {
        var deletedCount = 0
        demoDataStore.readDemoLogIds().forEach { id ->
            val log = moodLogRepository.getMoodLog(id)
            if (log != null && Phase4DemoDataFactory.isDemoLog(log.comment, log.tagNames)) {
                moodLogRepository.deleteMoodLog(id)
                deletedCount += 1
            }
        }
        demoDataStore.clearDemoLogIds()
        return deletedCount
    }
}

data class Phase4DemoDataUiState(
    val isWorking: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null,
)
