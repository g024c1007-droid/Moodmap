package com.example.moodmap.feature.checkin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodmap.core.navigation.MoodmapRoute
import com.example.moodmap.data.repository.MoodLogRepository
import com.example.moodmap.domain.model.MoodLog
import com.example.moodmap.domain.model.MoodLogInputDraft
import com.example.moodmap.domain.model.MoodLogInputField
import com.example.moodmap.domain.model.MoodLogInputValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CheckInViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val moodLogRepository: MoodLogRepository,
) : ViewModel() {
    private val logId: Long? = savedStateHandle[MoodmapRoute.CheckIn.LOG_ID_ARG]
    private val _uiState = MutableStateFlow(
        CheckInUiState(
            logId = logId,
            isLoading = logId != null,
        ),
    )
    val uiState: StateFlow<CheckInUiState> = _uiState.asStateFlow()

    init {
        observeTags()
        if (logId != null) {
            loadMoodLog(logId)
        }
    }

    fun onScoreChange(score: Int) {
        _uiState.update {
            it.copy(
                score = score,
                validationErrors = it.validationErrors - MoodLogInputField.Score,
            )
        }
    }

    fun onCommentChange(comment: String) {
        _uiState.update {
            it.copy(
                comment = comment,
                validationErrors = it.validationErrors - MoodLogInputField.Comment,
            )
        }
    }

    fun onSleepHoursChange(sleepHoursText: String) {
        _uiState.update {
            it.copy(
                sleepHoursText = sleepHoursText,
                validationErrors = it.validationErrors - MoodLogInputField.SleepHours,
            )
        }
    }

    fun onStepsChange(stepsText: String) {
        _uiState.update {
            it.copy(
                stepsText = stepsText,
                validationErrors = it.validationErrors - MoodLogInputField.Steps,
            )
        }
    }

    fun onNewTagTextChange(newTagText: String) {
        _uiState.update {
            it.copy(
                newTagText = newTagText,
                validationErrors = it.validationErrors - MoodLogInputField.Tags,
            )
        }
    }

    fun onTagToggle(tagName: String) {
        _uiState.update { state ->
            val nextTags = if (tagName in state.selectedTags) {
                state.selectedTags - tagName
            } else {
                state.selectedTags + tagName
            }
            val validation = MoodLogInputValidator.validate(state.toDraft(tagNames = nextTags))
            val normalizedTags = MoodLogInputValidator.normalizeTagNames(nextTags)
            state.copy(
                selectedTags = if (validation.errors.containsKey(MoodLogInputField.Tags)) {
                    state.selectedTags
                } else {
                    normalizedTags
                },
                validationErrors = if (validation.errors.containsKey(MoodLogInputField.Tags)) {
                    state.validationErrors + (MoodLogInputField.Tags to validation.errors.getValue(MoodLogInputField.Tags))
                } else {
                    state.validationErrors - MoodLogInputField.Tags
                },
            )
        }
    }

    fun onAddTag() {
        _uiState.update { state ->
            val nextTags = state.selectedTags + state.newTagText
            val validation = MoodLogInputValidator.validate(state.toDraft(tagNames = nextTags))
            val normalizedTags = MoodLogInputValidator.normalizeTagNames(nextTags)
            if (validation.errors.containsKey(MoodLogInputField.Tags)) {
                state.copy(
                    validationErrors = state.validationErrors +
                        (MoodLogInputField.Tags to validation.errors.getValue(MoodLogInputField.Tags)),
                )
            } else {
                state.copy(
                    selectedTags = normalizedTags,
                    newTagText = "",
                    validationErrors = state.validationErrors - MoodLogInputField.Tags,
                )
            }
        }
    }

    fun save() {
        val currentState = _uiState.value
        if (currentState.isSaving) return

        val validation = MoodLogInputValidator.validate(currentState.toDraft())
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    validationErrors = validation.errors,
                    generalError = null,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isSaving = true,
                validationErrors = emptyMap(),
                generalError = null,
            )
        }
        viewModelScope.launch {
            try {
                val input = requireNotNull(validation.input)
                if (currentState.logId == null) {
                    moodLogRepository.createMoodLog(input)
                } else {
                    moodLogRepository.updateMoodLog(currentState.logId, input)
                }
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveCompleted = true,
                    )
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        generalError = error.message ?: "保存できませんでした。",
                    )
                }
            }
        }
    }

    fun delete() {
        val currentLogId = _uiState.value.logId ?: return
        if (_uiState.value.isSaving) return

        _uiState.update {
            it.copy(
                isSaving = true,
                generalError = null,
            )
        }
        viewModelScope.launch {
            try {
                moodLogRepository.deleteMoodLog(currentLogId)
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveCompleted = true,
                    )
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        generalError = error.message ?: "削除できませんでした。",
                    )
                }
            }
        }
    }

    private fun observeTags() {
        viewModelScope.launch {
            moodLogRepository.observeAllTags().collect { tags ->
                _uiState.update { state ->
                    state.copy(availableTags = tags.map { it.name })
                }
            }
        }
    }

    private fun loadMoodLog(id: Long) {
        viewModelScope.launch {
            try {
                val moodLog = moodLogRepository.getMoodLog(id)
                _uiState.update { state ->
                    if (moodLog == null) {
                        state.copy(
                            isLoading = false,
                            generalError = "記録が見つかりませんでした。",
                        )
                    } else {
                        state.fromMoodLog(moodLog)
                    }
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalError = error.message ?: "記録を読み込めませんでした。",
                    )
                }
            }
        }
    }

    private fun CheckInUiState.toDraft(
        tagNames: List<String> = selectedTags,
    ): MoodLogInputDraft = MoodLogInputDraft(
        score = score,
        comment = comment,
        sleepHoursText = sleepHoursText,
        stepsText = stepsText,
        tagNames = tagNames,
    )

    private fun CheckInUiState.fromMoodLog(moodLog: MoodLog): CheckInUiState = copy(
        logId = moodLog.id,
        score = moodLog.score,
        comment = moodLog.comment.orEmpty(),
        sleepHoursText = moodLog.sleepHours?.toString().orEmpty(),
        stepsText = moodLog.steps?.toString().orEmpty(),
        selectedTags = moodLog.tagNames,
        validationErrors = emptyMap(),
        isLoading = false,
        generalError = null,
    )
}
