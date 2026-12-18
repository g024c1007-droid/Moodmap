package com.example.moodmap.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodLogDao {
    @Query("SELECT * FROM mood_logs ORDER BY recordedAtEpochMillis DESC")
    fun observeAllMoodLogs(): Flow<List<MoodLogEntity>>

    @Transaction
    @Query("SELECT * FROM mood_logs ORDER BY recordedAtEpochMillis DESC")
    fun observeAllMoodLogsWithTags(): Flow<List<MoodLogWithTags>>

    @Query("SELECT * FROM mood_logs WHERE id = :id LIMIT 1")
    suspend fun getMoodLogById(id: Long): MoodLogEntity?

    @Transaction
    @Query("SELECT * FROM mood_logs WHERE id = :id LIMIT 1")
    suspend fun getMoodLogWithTagsById(id: Long): MoodLogWithTags?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMoodLog(moodLog: MoodLogEntity): Long

    @Update
    suspend fun updateMoodLog(moodLog: MoodLogEntity)

    @Delete
    suspend fun deleteMoodLog(moodLog: MoodLogEntity)

    @Query("DELETE FROM mood_logs WHERE id = :id")
    suspend fun deleteMoodLogById(id: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrossRef(crossRef: MoodLogTagCrossRef)

    @Query("DELETE FROM mood_log_tag_cross_refs WHERE moodLogId = :moodLogId")
    suspend fun deleteCrossRefsForMoodLog(moodLogId: Long)
}
