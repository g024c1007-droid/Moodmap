package com.example.moodmap.feature.analysis

import java.util.Locale

object AnalysisText {
    fun formatOneDecimal(value: Double): String = String.format(Locale.JAPAN, "%.1f", value)

    fun formatSignedOneDecimal(value: Double): String = String.format(Locale.JAPAN, "%+.1f", value)
}
