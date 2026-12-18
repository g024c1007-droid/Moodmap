package com.example.moodmap.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.moodmap.data.local.MoodLogDao
import com.example.moodmap.data.local.MoodLogEntity
import com.example.moodmap.data.local.MoodLogTagCrossRef
import com.example.moodmap.data.local.TagDao
import com.example.moodmap.data.local.TagEntity

@Database(
    entities = [
        MoodLogEntity::class,
        TagEntity::class,
        MoodLogTagCrossRef::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class MoodmapDatabase : RoomDatabase() {
    abstract fun moodLogDao(): MoodLogDao

    abstract fun tagDao(): TagDao
}
