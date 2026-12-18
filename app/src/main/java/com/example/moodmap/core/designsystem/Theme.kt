package com.example.moodmap.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MoodmapDarkColorScheme = darkColorScheme(
    primary = MoodmapGreen,
    onPrimary = MoodmapBlack,
    secondary = MoodmapGreenDark,
    onSecondary = MoodmapBlack,
    background = MoodmapBlack,
    onBackground = MoodmapOnSurface,
    surface = MoodmapSurface,
    onSurface = MoodmapOnSurface,
    surfaceVariant = MoodmapSurfaceVariant,
    onSurfaceVariant = MoodmapOnSurfaceVariant,
    outline = MoodmapOutline,
)

@Composable
fun MoodmapTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MoodmapDarkColorScheme,
        typography = MoodmapTypography,
        content = content,
    )
}
