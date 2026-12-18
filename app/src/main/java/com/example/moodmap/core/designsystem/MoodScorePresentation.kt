package com.example.moodmap.core.designsystem

import androidx.compose.ui.graphics.Color

data class MoodScorePresentation(
    val label: String,
    val face: String,
    val color: Color,
)

fun moodScorePresentation(score: Int?): MoodScorePresentation = when (score) {
    in 1..3 -> MoodScorePresentation("不調", "(._.)", Color(0xFFFF8A80))
    in 4..5 -> MoodScorePresentation("低め", "(-_-)", Color(0xFFFFC66D))
    in 6..7 -> MoodScorePresentation("まあまあ", "(^-^)", MoodmapGreen)
    in 8..10 -> MoodScorePresentation("好調", "(^o^)", Color(0xFF71E6C1))
    else -> MoodScorePresentation("未選択", "(-)", MoodmapGreen)
}

fun moodScorePresentation(score: Double?): MoodScorePresentation =
    moodScorePresentation(score?.toInt())
