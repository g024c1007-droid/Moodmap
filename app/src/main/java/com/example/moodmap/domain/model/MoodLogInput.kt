package com.example.moodmap.domain.model

data class MoodLogInput(
    val score: Int,
    val comment: String?,
    val sleepHours: Double?,
    val steps: Int?,
    val tagNames: List<String>,
    val recordedAtEpochMillis: Long? = null,
)

data class MoodLogInputDraft(
    val score: Int?,
    val comment: String,
    val sleepHoursText: String,
    val stepsText: String,
    val tagNames: List<String>,
    val recordedAtEpochMillis: Long? = null,
)

data class MoodLogValidationResult(
    val input: MoodLogInput?,
    val errors: Map<MoodLogInputField, String>,
) {
    val isValid: Boolean = errors.isEmpty() && input != null
}

enum class MoodLogInputField {
    Score,
    Comment,
    SleepHours,
    Steps,
    Tags,
}

object MoodLogInputValidator {
    private const val MAX_COMMENT_LENGTH = 300
    private const val MAX_TAG_LENGTH = 20
    private const val MAX_TAG_COUNT = 5
    private const val MAX_STEPS = 100_000
    private val sleepHoursPattern = Regex("""^\d{1,2}(\.\d)?$""")
    private val stepsPattern = Regex("""^\d+$""")

    fun normalizeTagNames(tagNames: List<String>): List<String> =
        tagNames
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

    fun validate(draft: MoodLogInputDraft): MoodLogValidationResult {
        val errors = linkedMapOf<MoodLogInputField, String>()

        val score = draft.score
        if (score == null) {
            errors[MoodLogInputField.Score] = "スコアを選択してください。"
        } else if (score !in MoodLog.SCORE_RANGE) {
            errors[MoodLogInputField.Score] = "スコアは1〜10で選択してください。"
        }

        val comment = draft.comment.trim().ifEmpty { null }
        if (comment != null && comment.length > MAX_COMMENT_LENGTH) {
            errors[MoodLogInputField.Comment] = "コメントは300文字以内で入力してください。"
        }

        val sleepHours = draft.sleepHoursText.trim().let { text ->
            when {
                text.isEmpty() -> null
                !sleepHoursPattern.matches(text) -> {
                    errors[MoodLogInputField.SleepHours] = "睡眠時間は0〜24の範囲で、小数第1位まで入力してください。"
                    null
                }
                else -> {
                    val parsed = text.toDouble()
                    if (parsed !in 0.0..24.0) {
                        errors[MoodLogInputField.SleepHours] = "睡眠時間は0〜24の範囲で入力してください。"
                    }
                    parsed.takeIf { it in 0.0..24.0 }
                }
            }
        }

        val steps = draft.stepsText.trim().let { text ->
            when {
                text.isEmpty() -> null
                !stepsPattern.matches(text) -> {
                    errors[MoodLogInputField.Steps] = "歩数は0以上の整数で入力してください。"
                    null
                }
                else -> {
                    val parsed = text.toIntOrNull()
                    if (parsed == null || parsed !in 0..MAX_STEPS) {
                        errors[MoodLogInputField.Steps] = "歩数は0〜100000の範囲で入力してください。"
                    }
                    parsed?.takeIf { it in 0..MAX_STEPS }
                }
            }
        }

        val tags = normalizeTagNames(draft.tagNames)

        if (tags.any { it.length > MAX_TAG_LENGTH }) {
            errors[MoodLogInputField.Tags] = "タグは1件20文字以内で入力してください。"
        } else if (tags.size > MAX_TAG_COUNT) {
            errors[MoodLogInputField.Tags] = "タグは最大5件まで選択できます。"
        }

        val input = if (errors.isEmpty() && score != null) {
            MoodLogInput(
                score = score,
                comment = comment,
                sleepHours = sleepHours,
                steps = steps,
                tagNames = tags,
                recordedAtEpochMillis = draft.recordedAtEpochMillis,
            )
        } else {
            null
        }

        return MoodLogValidationResult(input = input, errors = errors)
    }
}
