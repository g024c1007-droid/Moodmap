package com.example.moodmap.feature.settings

import com.example.moodmap.domain.model.MoodLogInput
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

object Phase4DemoDataFactory {
    const val DEMO_TAG = "Phase4デモ"
    const val COMMENT_PREFIX = "【Phase4デモ】"
    const val SEED = 20260831

    fun createInputs(
        today: LocalDate,
        zoneId: ZoneId,
    ): List<MoodLogInput> = demoRows.mapIndexed { index, row ->
        val recordedAt = ZonedDateTime.of(
            today.minusDays(row.daysAgo.toLong()),
            LocalTime.of(row.hour, row.minute),
            zoneId,
        ).toInstant().toEpochMilli()
        MoodLogInput(
            score = row.score,
            comment = "$COMMENT_PREFIX ${row.comment}",
            sleepHours = row.sleepHours,
            steps = row.steps,
            tagNames = listOf(DEMO_TAG) + row.tags,
            recordedAtEpochMillis = recordedAt,
        )
    }.also { inputs ->
        check(inputs.size == DEMO_LOG_COUNT) {
            "Phase 4 demo data must contain $DEMO_LOG_COUNT logs for seed $SEED."
        }
    }

    fun isDemoLog(comment: String?, tagNames: List<String>): Boolean =
        comment?.startsWith(COMMENT_PREFIX) == true && DEMO_TAG in tagNames

    private data class DemoRow(
        val daysAgo: Int,
        val hour: Int,
        val minute: Int,
        val score: Int,
        val sleepHours: Double?,
        val steps: Int?,
        val tags: List<String>,
        val comment: String,
    )

    private val demoRows = listOf(
        DemoRow(6, 8, 10, 3, 5.5, 3200, listOf("睡眠不足", "授業"), "朝から眠気が強い"),
        DemoRow(6, 13, 20, 4, 6.2, 4800, listOf("課題", "低め"), "提出前で少し焦りがある"),
        DemoRow(6, 21, 5, 5, null, 6200, listOf("休憩"), "夜は少し落ち着いた"),
        DemoRow(5, 7, 45, 8, 7.5, 7100, listOf("睡眠", "好調"), "起きた時点で体が軽い"),
        DemoRow(5, 12, 30, 9, 8.0, 8400, listOf("運動", "好調"), "昼の散歩で気分が上向いた"),
        DemoRow(5, 18, 40, 7, null, 9200, listOf("友人"), "友人と話して気持ちが楽になった"),
        DemoRow(5, 22, 10, 5, 6.5, 5000, listOf("夜更かし"), "夜は少し集中が切れた"),
        DemoRow(4, 8, 0, 7, 7.0, 6500, listOf("睡眠"), "授業前に余裕があった"),
        DemoRow(4, 11, 50, 8, 7.8, 7600, listOf("課題", "達成感"), "課題が一区切りついた"),
        DemoRow(4, 16, 25, 4, 5.8, 4300, listOf("疲れ"), "夕方に疲れが出た"),
        DemoRow(4, 20, 15, 6, null, 5800, listOf("休憩"), "休むと少し戻った"),
        DemoRow(3, 7, 35, 3, 6.0, 3000, listOf("睡眠不足"), "朝は頭が重い"),
        DemoRow(3, 12, 45, 4, 6.5, 5200, listOf("授業"), "集中が続きにくい"),
        DemoRow(3, 15, 30, 8, 7.2, 8600, listOf("運動"), "歩いた後は気分が軽い"),
        DemoRow(3, 18, 55, 5, null, 6100, listOf("休憩"), "少し波があった"),
        DemoRow(3, 22, 20, 9, 8.0, 7000, listOf("好調"), "夜に作業が進んだ"),
        DemoRow(2, 8, 15, 9, 7.5, 8200, listOf("睡眠", "好調"), "朝から集中しやすい"),
        DemoRow(2, 12, 10, 8, 7.0, 7600, listOf("授業"), "予定どおり進められた"),
        DemoRow(2, 17, 45, 5, 6.8, 4900, listOf("疲れ"), "夕方に少し失速した"),
        DemoRow(2, 21, 30, 7, null, 6400, listOf("休憩"), "夜は落ち着いた"),
        DemoRow(1, 7, 50, 2, 5.5, 2800, listOf("睡眠不足", "低め"), "朝からかなり眠い"),
        DemoRow(1, 11, 15, 4, 6.0, 4500, listOf("課題"), "作業量が多くて重い"),
        DemoRow(1, 14, 45, 9, 7.8, 9300, listOf("運動", "好調"), "軽く運動して切り替わった"),
        DemoRow(1, 18, 10, 10, 8.5, 8800, listOf("達成感"), "発表準備が進んで安心した"),
        DemoRow(1, 22, 5, 6, null, 5400, listOf("休憩"), "夜は普通くらい"),
        DemoRow(0, 8, 5, 8, 7.5, 7200, listOf("睡眠"), "今日は調子がいい"),
        DemoRow(0, 11, 40, 4, 6.4, 4100, listOf("授業", "疲れ"), "少し集中が途切れた"),
        DemoRow(0, 15, 25, 9, 8.0, 9600, listOf("運動", "好調"), "歩いた後に気持ちが上向いた"),
        DemoRow(0, 18, 50, 6, null, 6800, listOf("休憩"), "夕方は安定していた"),
        DemoRow(0, 22, 15, 3, 5.8, 3500, listOf("夜更かし"), "夜は眠気が強い"),
    )

    private const val DEMO_LOG_COUNT = 30
}
