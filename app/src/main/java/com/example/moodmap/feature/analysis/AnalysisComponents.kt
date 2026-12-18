package com.example.moodmap.feature.analysis

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moodmap.core.designsystem.moodScorePresentation
import com.example.moodmap.domain.analysis.WeeklyMoodSummary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun WeeklyMoodChart(
    summary: WeeklyMoodSummary,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "直近7日間",
                    style = if (compact) {
                        MaterialTheme.typography.titleMedium
                    } else {
                        MaterialTheme.typography.titleLarge
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (summary.averageScore == null) {
                        "平均 --"
                    } else {
                        "平均 ${AnalysisText.formatOneDecimal(summary.averageScore)}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (summary.totalLogCount == 0) {
                Text(
                    text = "まだグラフを表示できる記録がありません",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            MoodBarCanvas(
                summary = summary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 112.dp else 144.dp),
            )
            ChartLabels(summary = summary)
        }
    }
}

@Composable
fun InsightSection(
    title: String,
    modifier: Modifier = Modifier,
    content: ColumnScopeContent,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            content()
        }
    }
}

@Composable
fun StatisticCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun EmptyAnalysisState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier.fillMaxWidth(),
        text = message,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun MoodBarCanvas(
    summary: WeeklyMoodSummary,
    modifier: Modifier = Modifier,
) {
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val primary = MaterialTheme.colorScheme.primary
    val noDataColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
    val backgroundBarColor = MaterialTheme.colorScheme.surfaceVariant
    val today = summary.days.lastOrNull()?.date

    Canvas(modifier = modifier) {
        val barSlot = size.width / summary.days.size.coerceAtLeast(1)
        val barWidth = barSlot * 0.46f
        val chartHeight = size.height - 10.dp.toPx()
        val baselineY = chartHeight

        drawLine(
            color = outlineVariant,
            start = Offset(0f, baselineY),
            end = Offset(size.width, baselineY),
            strokeWidth = 1.dp.toPx(),
        )

        summary.days.forEachIndexed { index, point ->
            val centerX = barSlot * index + barSlot / 2f
            val left = centerX - barWidth / 2f
            val average = point.averageScore
            if (average == null) {
                drawCircle(
                    color = noDataColor,
                    radius = 4.dp.toPx(),
                    center = Offset(centerX, baselineY - 6.dp.toPx()),
                )
            } else {
                val normalized = ((average - 1.0) / 9.0).coerceIn(0.0, 1.0).toFloat()
                val minBarHeight = 12.dp.toPx()
                val barHeight = minBarHeight + normalized * (chartHeight - minBarHeight)
                val top = baselineY - barHeight
                val color = moodScorePresentation(average).color
                drawRoundRect(
                    color = backgroundBarColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, chartHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
                if (point.date == today) {
                    drawRoundRect(
                        color = primary,
                        topLeft = Offset(left - 3.dp.toPx(), top - 3.dp.toPx()),
                        size = Size(barWidth + 6.dp.toPx(), barHeight + 6.dp.toPx()),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            }
        }

        drawContext.canvas.nativeCanvas.apply {
            drawText(
                "10",
                0f,
                10.dp.toPx(),
                android.graphics.Paint().apply {
                    color = onSurfaceVariant.toArgb()
                    textSize = 10.dp.toPx()
                    isAntiAlias = true
                },
            )
            drawText(
                "1",
                0f,
                baselineY - 4.dp.toPx(),
                android.graphics.Paint().apply {
                    color = onSurfaceVariant.toArgb()
                    textSize = 10.dp.toPx()
                    isAntiAlias = true
                },
            )
        }
    }
}

@Composable
private fun ChartLabels(summary: WeeklyMoodSummary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        summary.days.forEachIndexed { index, point ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (index == summary.days.lastIndex) "今日" else point.date.shortLabel(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = point.averageScore?.let(AnalysisText::formatOneDecimal) ?: "--",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (point.averageScore == null) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private fun LocalDate.shortLabel(): String = DATE_LABEL_FORMATTER.format(this)

private val DATE_LABEL_FORMATTER = DateTimeFormatter.ofPattern("M/d", Locale.JAPAN)

private typealias ColumnScopeContent = @Composable ColumnScope.() -> Unit

private fun Color.toArgb(): Int = android.graphics.Color.argb(
    (alpha * 255).toInt(),
    (red * 255).toInt(),
    (green * 255).toInt(),
    (blue * 255).toInt(),
)
