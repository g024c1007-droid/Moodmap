package com.example.moodmap.feature.log

import com.example.moodmap.core.designsystem.moodScorePresentation
import com.example.moodmap.core.time.MoodmapDateTime
import com.example.moodmap.domain.model.MoodLog
import com.example.moodmap.domain.model.Tag
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

object MoodLogUiMapper {
    fun toUiModel(
        log: MoodLog,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): MoodLogUiModel {
        val presentation = moodScorePresentation(log.score)
        return MoodLogUiModel(
            id = log.id,
            score = log.score,
            moodLabel = presentation.label,
            moodFace = presentation.face,
            moodColor = presentation.color,
            recordedTimeText = MoodmapDateTime.formatTime(log.recordedAtEpochMillis, zoneId),
            recordedDateTimeText = MoodmapDateTime.formatDateTime(log.recordedAtEpochMillis, zoneId),
            comment = log.comment,
            sleepHoursText = log.sleepHours?.let { "睡眠 ${formatOneDecimal(it)}時間" },
            stepsText = log.steps?.let { "歩数 ${it}歩" },
            tags = log.tagNames,
        )
    }

    fun buildDayGroups(
        logs: List<MoodLog>,
        selectedTag: String? = null,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<MoodLogDayGroupUiModel> = filterLogs(logs, selectedTag)
        .groupBy { MoodmapDateTime.localDate(it.recordedAtEpochMillis, zoneId) }
        .toSortedMap(compareByDescending { it })
        .map { (date, dayLogs) ->
            val sortedLogs = dayLogs.sortedByDescending { it.recordedAtEpochMillis }
            val average = averageScore(sortedLogs).orZero()
            MoodLogDayGroupUiModel(
                key = date.toString(),
                date = date,
                formattedDate = MoodmapDateTime.formatDayHeader(date),
                averageScore = average,
                averageScoreText = formatAverage(average),
                logs = sortedLogs.map { toUiModel(it, zoneId) },
            )
        }

    fun filterLogs(
        logs: List<MoodLog>,
        selectedTag: String?,
    ): List<MoodLog> = selectedTag
        ?.let { tag -> logs.filter { tag in it.tagNames } }
        ?: logs

    fun availableTags(
        logs: List<MoodLog>,
        tags: List<Tag>,
    ): List<String> = (tags.map { it.name } + logs.flatMap { it.tagNames })
        .distinct()
        .sorted()

    fun averageScore(logs: List<MoodLog>): Double? =
        logs.takeIf { it.isNotEmpty() }?.map { it.score }?.average()

    fun formatAverage(score: Double): String = String.format(Locale.JAPAN, "%.1f", score)

    private fun formatOneDecimal(value: Double): String =
        String.format(Locale.JAPAN, "%.1f", value)

    private fun Double?.orZero(): Double = this ?: 0.0
}
