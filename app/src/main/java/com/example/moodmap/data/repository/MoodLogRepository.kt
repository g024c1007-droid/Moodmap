package com.example.moodmap.data.repository

import com.example.moodmap.domain.model.MoodLog
import com.example.moodmap.domain.model.MoodLogInput
import com.example.moodmap.domain.model.Tag
import kotlinx.coroutines.flow.Flow

interface MoodLogRepository {
    fun observeAllMoodLogs(): Flow<List<MoodLog>>

    suspend fun getMoodLog(id: Long): MoodLog?

    suspend fun createMoodLog(input: MoodLogInput): Long

    suspend fun updateMoodLog(id: Long, input: MoodLogInput)

    suspend fun deleteMoodLog(id: Long)

    fun observeAllTags(): Flow<List<Tag>>
}
