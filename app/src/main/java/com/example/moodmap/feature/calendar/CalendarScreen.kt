package com.example.moodmap.feature.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moodmap.feature.log.CalendarDayUiModel
import com.example.moodmap.feature.log.MoodLogCard
import com.example.moodmap.feature.log.MoodmapEmptyState

@Composable
fun CalendarRoute(
    onNavigateToEditLog: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarScreen(
        uiState = uiState,
        onPreviousMonth = viewModel::previousMonth,
        onNextMonth = viewModel::nextMonth,
        onToday = viewModel::goToToday,
        onDateSelected = viewModel::selectDate,
        onNavigateToEditLog = onNavigateToEditLog,
        modifier = modifier,
    )
}

@Composable
fun CalendarScreen(
    uiState: CalendarUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
    onDateSelected: (java.time.LocalDate) -> Unit,
    onNavigateToEditLog: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expandedLogIds by rememberSaveable { mutableStateOf(emptySet<Long>()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            CalendarHeader(
                monthText = uiState.displayedMonthText,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onToday = onToday,
            )
        }

        item {
            CalendarGrid(
                days = uiState.calendarDays,
                onDateSelected = onDateSelected,
            )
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

            else -> {
                item {
                    SelectedDateSummary(uiState = uiState)
                }
                if (uiState.selectedDateLogs.isEmpty()) {
                    item {
                        MoodmapEmptyState(
                            title = "この日の記録はありません",
                            message = "別の日を選ぶと、その日の記録を確認できます",
                        )
                    }
                } else {
                    items(uiState.selectedDateLogs, key = { it.id }) { log ->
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
private fun CalendarHeader(
    monthText: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "カレンダー",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onPreviousMonth) {
                Text("<")
            }
            Text(
                modifier = Modifier.weight(1f),
                text = monthText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            OutlinedButton(onClick = onNextMonth) {
                Text(">")
            }
            Button(onClick = onToday) {
                Text("今日")
            }
        }
    }
}

@Composable
private fun CalendarGrid(
    days: List<CalendarDayUiModel>,
    onDateSelected: (java.time.LocalDate) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            WEEK_DAYS.forEach { weekday ->
                Text(
                    modifier = Modifier.weight(1f),
                    text = weekday,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        days.chunked(DAYS_IN_WEEK).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                week.forEach { day ->
                    CalendarDayCell(
                        day = day,
                        onDateSelected = onDateSelected,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: CalendarDayUiModel,
    onDateSelected: (java.time.LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        day.date == null -> Color.Transparent
        day.isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
        day.hasLogs -> day.moodColor?.copy(alpha = 0.18f) ?: MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        day.isSelected -> MaterialTheme.colorScheme.primary
        day.isToday -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .then(
                if (day.date == null) {
                    Modifier
                } else {
                    Modifier.clickable { onDateSelected(day.date) }
                },
            ),
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        border = if (day.date == null) {
            null
        } else {
            BorderStroke(1.dp, borderColor)
        },
    ) {
        Column(
            modifier = Modifier.padding(5.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = day.dayText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = day.averageScoreText.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SelectedDateSummary(uiState: CalendarUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = uiState.selectedDateText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (uiState.selectedDateAverageText == null) {
                    "記録 0件 / 平均 -"
                } else {
                    "記録 ${uiState.selectedDateLogCount}件 / 平均 ${uiState.selectedDateAverageText}"
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val WEEK_DAYS = listOf("日", "月", "火", "水", "木", "金", "土")
private const val DAYS_IN_WEEK = 7
