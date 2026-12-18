package com.example.moodmap.testing

import com.example.moodmap.data.repository.MoodLogRepository
import com.example.moodmap.domain.model.MoodLog
import com.example.moodmap.domain.model.MoodLogInput
import com.example.moodmap.domain.model.Tag
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeMoodLogRepository(
    initialLogs: List<MoodLog> = emptyList(),
    initialTags: List<Tag> = emptyList(),
) : MoodLogRepository {
    private val logs = MutableStateFlow(initialLogs)
    private val tags = MutableStateFlow(initialTags)

    var createCalls = 0
        private set
    var updateCalls = 0
        private set
    var deleteCalls = 0
        private set
    var lastCreatedInput: MoodLogInput? = null
        private set
    var lastUpdatedInput: MoodLogInput? = null
        private set
    var lastUpdatedId: Long? = null
        private set
    var lastDeletedId: Long? = null
        private set
    var createGate: CompletableDeferred<Unit>? = null
    var failOnCreate = false

    override fun observeAllMoodLogs(): Flow<List<MoodLog>> = logs

    fun setLogs(nextLogs: List<MoodLog>) {
        logs.value = nextLogs
    }

    fun setTags(nextTags: List<Tag>) {
        tags.value = nextTags
    }

    override suspend fun getMoodLog(id: Long): MoodLog? = logs.value.firstOrNull { it.id == id }

    override suspend fun createMoodLog(input: MoodLogInput): Long {
        createCalls += 1
        lastCreatedInput = input
        createGate?.await()
        if (failOnCreate) error("保存に失敗しました")
        return 100L
    }

    override suspend fun updateMoodLog(id: Long, input: MoodLogInput) {
        updateCalls += 1
        lastUpdatedId = id
        lastUpdatedInput = input
    }

    override suspend fun deleteMoodLog(id: Long) {
        deleteCalls += 1
        lastDeletedId = id
    }

    override fun observeAllTags(): Flow<List<Tag>> = tags
}
