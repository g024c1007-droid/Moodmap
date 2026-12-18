package com.example.moodmap.data.local

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class MoodLogWithTags(
    @Embedded
    val moodLog: MoodLogEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = MoodLogTagCrossRef::class,
            parentColumn = "moodLogId",
            entityColumn = "tagId",
        ),
    )
    val tags: List<TagEntity>,
)
