package com.example.moodmap.data.local

import com.example.moodmap.domain.model.MoodLog

fun MoodLogEntity.toDomain(): MoodLog = MoodLog(
    id = id,
    recordedAtEpochMillis = recordedAtEpochMillis,
    score = score,
    comment = comment,
    sleepHours = sleepHours,
    steps = steps,
    tagNames = emptyList(),
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

fun MoodLogWithTags.toDomain(): MoodLog = MoodLog(
    id = moodLog.id,
    recordedAtEpochMillis = moodLog.recordedAtEpochMillis,
    score = moodLog.score,
    comment = moodLog.comment,
    sleepHours = moodLog.sleepHours,
    steps = moodLog.steps,
    tagNames = tags.map { it.name },
    createdAtEpochMillis = moodLog.createdAtEpochMillis,
    updatedAtEpochMillis = moodLog.updatedAtEpochMillis,
)

fun MoodLog.toEntity(): MoodLogEntity = MoodLogEntity(
    id = id,
    recordedAtEpochMillis = recordedAtEpochMillis,
    score = score,
    comment = comment,
    sleepHours = sleepHours,
    steps = steps,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)
