package com.example.moodmap.testing

import com.example.moodmap.core.util.TimeProvider

class FakeTimeProvider(
    private val nowEpochMillis: Long,
) : TimeProvider {
    override fun nowEpochMillis(): Long = nowEpochMillis
}
