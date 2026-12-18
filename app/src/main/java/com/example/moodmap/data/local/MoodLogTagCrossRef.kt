package com.example.moodmap.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "mood_log_tag_cross_refs",
    primaryKeys = ["moodLogId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = MoodLogEntity::class,
            parentColumns = ["id"],
            childColumns = ["moodLogId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["moodLogId"]),
        Index(value = ["tagId"]),
    ],
)
data class MoodLogTagCrossRef(
    val moodLogId: Long,
    val tagId: Long,
)
