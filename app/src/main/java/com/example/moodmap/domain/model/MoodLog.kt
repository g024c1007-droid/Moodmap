package com.example.moodmap.domain.model

data class MoodLog(
    val id: Long = 0,
    val recordedAtEpochMillis: Long,
    val score: Int,
    val comment: String?,
    val sleepHours: Double?,
    val steps: Int?,
    val tagNames: List<String> = emptyList(),
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
) {
    init {
        require(score in SCORE_RANGE) { "score must be between 1 and 10." }
    }

    companion object {
        val SCORE_RANGE = 1..10
    }
}
