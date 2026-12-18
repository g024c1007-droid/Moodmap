package com.example.moodmap.feature.checkin

import com.example.moodmap.domain.model.MoodLogInputField

data class CheckInUiState(
    val logId: Long? = null,
    val score: Int? = null,
    val comment: String = "",
    val sleepHoursText: String = "",
    val stepsText: String = "",
    val selectedTags: List<String> = emptyList(),
    val availableTags: List<String> = emptyList(),
    val newTagText: String = "",
    val validationErrors: Map<MoodLogInputField, String> = emptyMap(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveCompleted: Boolean = false,
    val generalError: String? = null,
) {
    val isEditMode: Boolean = logId != null
}
