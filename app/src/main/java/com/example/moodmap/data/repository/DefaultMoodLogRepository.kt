package com.example.moodmap.data.repository

import androidx.room.withTransaction
import com.example.moodmap.core.database.MoodmapDatabase
import com.example.moodmap.core.util.IoDispatcher
import com.example.moodmap.core.util.TimeProvider
import com.example.moodmap.data.local.MoodLogDao
import com.example.moodmap.data.local.MoodLogEntity
import com.example.moodmap.data.local.MoodLogTagCrossRef
import com.example.moodmap.data.local.TagDao
import com.example.moodmap.data.local.TagEntity
import com.example.moodmap.data.local.toDomain
import com.example.moodmap.domain.model.MoodLog
import com.example.moodmap.domain.model.MoodLogInput
import com.example.moodmap.domain.model.Tag
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class DefaultMoodLogRepository @Inject constructor(
    private val database: MoodmapDatabase,
    private val moodLogDao: MoodLogDao,
    private val tagDao: TagDao,
    private val timeProvider: TimeProvider,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MoodLogRepository {
    override fun observeAllMoodLogs(): Flow<List<MoodLog>> =
        moodLogDao.observeAllMoodLogsWithTags()
            .map { logs -> logs.map { it.toDomain() } }
            .flowOn(ioDispatcher)

    override suspend fun getMoodLog(id: Long): MoodLog? = withContext(ioDispatcher) {
        moodLogDao.getMoodLogWithTagsById(id)?.toDomain()
    }

    override suspend fun createMoodLog(input: MoodLogInput): Long = withContext(ioDispatcher) {
        database.withTransaction {
            val now = timeProvider.nowEpochMillis()
            val logId = moodLogDao.insertMoodLog(
                MoodLogEntity(
                    recordedAtEpochMillis = input.recordedAtEpochMillis ?: now,
                    score = input.score,
                    comment = input.comment,
                    sleepHours = input.sleepHours,
                    steps = input.steps,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now,
                ),
            )
            replaceMoodLogTags(logId, input.tagNames)
            logId
        }
    }

    override suspend fun updateMoodLog(id: Long, input: MoodLogInput) = withContext(ioDispatcher) {
        database.withTransaction {
            val existing = moodLogDao.getMoodLogWithTagsById(id)?.moodLog
                ?: throw IllegalArgumentException("MoodLog not found: $id")
            moodLogDao.updateMoodLog(
                existing.copy(
                    score = input.score,
                    comment = input.comment,
                    sleepHours = input.sleepHours,
                    steps = input.steps,
                    updatedAtEpochMillis = timeProvider.nowEpochMillis(),
                ),
            )
            replaceMoodLogTags(id, input.tagNames)
        }
    }

    override suspend fun deleteMoodLog(id: Long) = withContext(ioDispatcher) {
        database.withTransaction {
            moodLogDao.deleteCrossRefsForMoodLog(id)
            moodLogDao.deleteMoodLogById(id)
        }
    }

    override fun observeAllTags(): Flow<List<Tag>> =
        tagDao.observeAllTags()
            .map { tags -> tags.map { it.toDomain() } }
            .flowOn(ioDispatcher)

    private suspend fun replaceMoodLogTags(moodLogId: Long, tagNames: List<String>) {
        moodLogDao.deleteCrossRefsForMoodLog(moodLogId)
        tagNames
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .forEach { name ->
                val tagId = findOrCreateTagId(name)
                moodLogDao.insertCrossRef(
                    MoodLogTagCrossRef(
                        moodLogId = moodLogId,
                        tagId = tagId,
                    ),
                )
            }
    }

    private suspend fun findOrCreateTagId(name: String): Long {
        tagDao.findTagByName(name)?.let { return it.id }
        val insertedId = tagDao.insertTag(TagEntity(name = name))
        return if (insertedId == -1L) {
            requireNotNull(tagDao.findTagByName(name)).id
        } else {
            insertedId
        }
    }
}
