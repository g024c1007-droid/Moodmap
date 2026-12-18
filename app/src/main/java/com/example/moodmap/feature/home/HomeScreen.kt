package com.example.moodmap.feature.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moodmap.feature.analysis.WeeklyMoodChart
import com.example.moodmap.feature.log.MoodLogCard
import com.example.moodmap.feature.log.MoodLogDayHeader
import com.example.moodmap.feature.log.MoodmapEmptyState

@Composable
fun HomeRoute(
    onNavigateToCheckIn: () -> Unit,
    onNavigateToEditLog: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onNavigateToCheckIn = onNavigateToCheckIn,
        onNavigateToEditLog = onNavigateToEditLog,
        onSelectTag = viewModel::selectTag,
        modifier = modifier,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigateToCheckIn: () -> Unit,
    onNavigateToEditLog: (Long) -> Unit,
    onSelectTag: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expandedLogIds by rememberSaveable { mutableStateOf(emptySet<Long>()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "ホーム",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Button(onClick = onNavigateToCheckIn) {
                    Text("チェックイン")
                }
            }
        }

        uiState.weeklySummary?.let { summary ->
            item {
                WeeklyMoodChart(
                    summary = summary,
                    compact = true,
                )
            }
        }

        if (uiState.availableTags.isNotEmpty()) {
            item {
                TagFilterRow(
                    tags = uiState.availableTags,
                    selectedTag = uiState.selectedTag,
                    onSelectTag = onSelectTag,
                )
            }
        }

        when {
            uiState.isLoading -> item {
                Text(
                    text = "記録を読み込んでいます",
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            uiState.errorMessage != null -> item {
                MoodmapEmptyState(
                    title = "読み込みできませんでした",
                    message = uiState.errorMessage,
                )
            }

            uiState.isEmpty -> item {
                MoodmapEmptyState(
                    title = "まだ記録がありません",
                    message = "最初のチェックインをしてみましょう",
                )
            }

            uiState.isFilterEmpty -> item {
                MoodmapEmptyState(
                    title = "このタグの記録はありません",
                    message = "「すべて」を選択すると全記録を表示できます",
                )
            }

            else -> {
                uiState.dayGroups.forEach { group ->
                    item(key = "header-${group.key}") {
                        MoodLogDayHeader(group = group)
                    }
                    items(group.logs, key = { it.id }) { log ->
                        MoodLogCard(
                            log = log,
                            expanded = log.id in expandedLogIds,
                            onToggleExpanded = {
                                expandedLogIds = if (log.id in expandedLogIds) {
                                    expandedLogIds - log.id
                                } else {
                                    expandedLogIds + log.id
                                }
                            },
                            onEdit = { onNavigateToEditLog(log.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TagFilterRow(
    tags: List<String>,
    selectedTag: String?,
    onSelectTag: (String?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selectedTag == null,
            onClick = { onSelectTag(null) },
            label = { Text("すべて") },
        )
        tags.forEach { tag ->
            FilterChip(
                selected = selectedTag == tag,
                onClick = { onSelectTag(tag) },
                label = { Text(tag) },
            )
        }
    }
}
