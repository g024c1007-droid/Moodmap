package com.example.moodmap.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moodmap.core.navigation.MoodmapRoute

@Composable
fun MoodmapScaffold(
    currentRoute: MoodmapRoute?,
    onNavigateToBottomRoute: (MoodmapRoute) -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (currentRoute != null && currentRoute in MoodmapRoute.bottomNavigationRoutes) {
                MoodmapBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = onNavigateToBottomRoute,
                )
            }
        },
        content = content,
    )
}

@Composable
fun MoodmapPlaceholderScreen(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = description,
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        actions()
    }
}

@Composable
private fun MoodmapBottomNavigation(
    currentRoute: MoodmapRoute?,
    onNavigate: (MoodmapRoute) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        MoodmapRoute.bottomNavigationRoutes.forEach { route ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = { onNavigate(route) },
                label = { Text(route.label) },
                icon = {},
            )
        }
    }
}
