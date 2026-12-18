package com.example.moodmap.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MoodLogInputValidatorTest {
    @Test
    fun score_oneToTen_isValid() {
        (1..10).forEach { score ->
            assertTrue(validate(score = score).isValid)
        }
    }

    @Test
    fun score_zeroAndEleven_areInvalid() {
        assertFalse(validate(score = 0).isValid)
        assertFalse(validate(score = 11).isValid)
    }

    @Test
    fun comment_threeHundredCharacters_isValid() {
        val result = validate(comment = "あ".repeat(300))

        assertTrue(result.isValid)
    }

    @Test
    fun comment_threeHundredOneCharacters_isInvalid() {
        val result = validate(comment = "あ".repeat(301))

        assertFalse(result.isValid)
        assertTrue(result.errors.containsKey(MoodLogInputField.Comment))
    }

    @Test
    fun emptyComment_becomesNull() {
        val result = validate(comment = "   ")

        assertNull(result.input?.comment)
    }

    @Test
    fun sleepHours_zeroToTwentyFour_isValid() {
        listOf("0", "7.5", "24").forEach { sleepHours ->
            assertTrue(validate(sleepHoursText = sleepHours).isValid)
        }
    }

    @Test
    fun sleepHours_outOfRangeOrTooManyDecimals_isInvalid() {
        listOf("-1", "24.1", "7.55").forEach { sleepHours ->
            val result = validate(sleepHoursText = sleepHours)

            assertFalse(result.isValid)
            assertTrue(result.errors.containsKey(MoodLogInputField.SleepHours))
        }
    }

    @Test
    fun steps_zeroToOneHundredThousand_isValid() {
        listOf("0", "5000", "100000").forEach { steps ->
            assertTrue(validate(stepsText = steps).isValid)
        }
    }

    @Test
    fun steps_outOfRange_isInvalid() {
        listOf("-1", "100001").forEach { steps ->
            val result = validate(stepsText = steps)

            assertFalse(result.isValid)
            assertTrue(result.errors.containsKey(MoodLogInputField.Steps))
        }
    }

    @Test
    fun tags_removeDuplicatesAndBlankValues() {
        val result = validate(tagNames = listOf(" 睡眠不足 ", "", "睡眠不足", "集中"))

        assertEquals(listOf("睡眠不足", "集中"), result.input?.tagNames)
    }

    @Test
    fun tags_sixOrMore_areInvalid() {
        val result = validate(tagNames = listOf("a", "b", "c", "d", "e", "f"))

        assertFalse(result.isValid)
        assertTrue(result.errors.containsKey(MoodLogInputField.Tags))
    }

    private fun validate(
        score: Int? = 5,
        comment: String = "",
        sleepHoursText: String = "",
        stepsText: String = "",
        tagNames: List<String> = emptyList(),
    ): MoodLogValidationResult = MoodLogInputValidator.validate(
        MoodLogInputDraft(
            score = score,
            comment = comment,
            sleepHoursText = sleepHoursText,
            stepsText = stepsText,
            tagNames = tagNames,
        ),
    )
}
