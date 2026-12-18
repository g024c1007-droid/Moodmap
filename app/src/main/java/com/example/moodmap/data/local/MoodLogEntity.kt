package com.example.moodmap.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_logs")
data class MoodLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recordedAtEpochMillis: Long,
    val score: Int,
    val comment: String?,
    val sleepHours: Double?,
    val steps: Int?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
