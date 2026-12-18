package com.example.moodmap.data.local

import com.example.moodmap.domain.model.Tag

fun TagEntity.toDomain(): Tag = Tag(
    id = id,
    name = name,
)
