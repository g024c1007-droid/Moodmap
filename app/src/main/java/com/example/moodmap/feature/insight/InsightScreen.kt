package com.example.moodmap.feature.insight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moodmap.domain.analysis.MoodStatistics
import com.example.moodmap.domain.analysis.SleepMoodComparison
import com.example.moodmap.feature.analysis.AnalysisText
import com.example.moodmap.feature.analysis.EmptyAnalysisState
import com.example.moodmap.feature.analysis.InsightSection
import com.example.moodmap.feature.analysis.StatisticCard
import com.example.moodmap.feature.analysis.WeeklyMoodChart

@Composable
fun InsightRoute(
    onNavigateHome: () -> Unit,
    onNavigateToCheckIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InsightViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    InsightScreen(
        uiState = uiState,
        onNavigateHome = onNavigateHome,
        onNavigateToCheckIn = onNavigateToCheckIn,
        modifier = modifier,
    )
}

@Composable
fun InsightScreen(
    uiState: InsightUiState,
    onNavigateHome: () -> Unit,
    onNavigateToCheckIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "インサイト",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onNavigateToCheckIn) {
                        Text("チェックイン")
                    }
                    OutlinedButton(onClick = onNavigateHome) {
                        Text("ホームへ")
                    }
                }
            }
        }

        when {
            uiState.isLoading -> item {
                Text(
                    text = "分析を読み込んでいます",
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            uiState.errorMessage != null -> item {
                InsightSection(title = "読み込みできませんでした") {
                    EmptyAnalysisState(uiState.errorMessage)
                }
            }

            else -> {
                uiState.weeklySummary?.let { summary ->
                    item {
                        WeeklyMoodChart(summary = summary)
                    }
                }

                item {
                    BasicStatisticsSection(
                        statistics = uiState.statistics,
                        totalLogCount = uiState.totalLogCount,
                        onNavigateToCheckIn = onNavigateToCheckIn,
                    )
                }

                item {
                    SleepComparisonSection(comparison = uiState.sleepComparison)
                }

                if (uiState.isReferenceTrend) {
                    item {
                        InsightSection(title = "記録件数について") {
                            Text(
                                text = "記録数がまだ少ないため、表示される内容は参考傾向です。",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item {
                    AnalysisNoticeSection()
                }
            }
        }
    }
}

@Composable
private fun BasicStatisticsSection(
    statistics: MoodStatistics?,
    totalLogCount: Int,
    onNavigateToCheckIn: () -> Unit,
) {
    InsightSection(title = "全記録の基本統計") {
        if (statistics == null || totalLogCount == 0) {
            EmptyAnalysisState("分析できる記録がまだありません")
            Button(onClick = onNavigateToCheckIn) {
                Text("最初のチェックイン")
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatisticCard(
                    label = "記録数",
                    value = "${statistics.logCount}件",
                    modifier = Modifier.weight(1f),
                )
                StatisticCard(
                    label = "平均",
                    value = statistics.averageScore?.let(AnalysisText::formatOneDecimal) ?: "--",
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatisticCard(
                    label = "最高",
                    value = statistics.highestScore?.toString() ?: "--",
                    modifier = Modifier.weight(1f),
                )
                StatisticCard(
                    label = "最低",
                    value = statistics.lowestScore?.toString() ?: "--",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SleepComparisonSection(comparison: SleepMoodComparison?) {
    InsightSection(title = "睡眠時間との関連傾向") {
        if (comparison == null || !comparison.enoughData) {
            EmptyAnalysisState("比較に必要な記録が不足しています")
            SleepGroupLine(
                label = "睡眠7時間以上",
                count = comparison?.atLeastSevenHours?.logCount ?: 0,
                average = comparison?.atLeastSevenHours?.averageScore,
            )
            SleepGroupLine(
                label = "睡眠7時間未満",
                count = comparison?.underSevenHours?.logCount ?: 0,
                average = comparison?.underSevenHours?.averageScore,
            )
        } else {
            SleepGroupLine(
                label = "睡眠7時間以上",
                count = comparison.atLeastSevenHours.logCount,
                average = comparison.atLeastSevenHours.averageScore,
            )
            SleepGroupLine(
                label = "睡眠7時間未満",
                count = comparison.underSevenHours.logCount,
                average = comparison.underSevenHours.averageScore,
            )
            Text(
                text = "平均との差 ${AnalysisText.formatSignedOneDecimal(requireNotNull(comparison.difference))}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = sleepComparisonMessage(comparison),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SleepGroupLine(
    label: String,
    count: Int,
    average: Double?,
) {
    val countText = if (count < SleepMoodComparison.MIN_GROUP_COUNT) {
        "$count/${SleepMoodComparison.MIN_GROUP_COUNT}件"
    } else {
        "${count}件"
    }
    Text(
        text = if (average == null) {
            "$label $countText / 平均 --"
        } else {
            "$label $countText / 平均 ${AnalysisText.formatOneDecimal(average)}"
        },
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun AnalysisNoticeSection() {
    InsightSection(title = "分析についての注意事項") {
        Text(
            text = "Moodmapの分析結果は、これまでの記録に基づく関連傾向です。原因や因果関係を特定するものではありません。医療診断・治療には使用できません。",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun sleepComparisonMessage(comparison: SleepMoodComparison): String {
    if (!comparison.hasMeaningfulDifference) {
        return "現在の記録では、睡眠時間による大きな差は確認できません。"
    }
    val difference = requireNotNull(comparison.difference)
    val absDifference = kotlin.math.abs(difference)
    return if (difference > 0) {
        "これまでの記録では、睡眠7時間以上の日の方が平均気分スコアが${AnalysisText.formatOneDecimal(absDifference)}高い傾向があります。"
    } else {
        "これまでの記録では、睡眠7時間未満の日の方が平均気分スコアが${AnalysisText.formatOneDecimal(absDifference)}高い傾向があります。"
    }
}
