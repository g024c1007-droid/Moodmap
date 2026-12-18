package com.example.moodmap.core.util

import javax.inject.Inject

class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun nowEpochMillis(): Long = System.currentTimeMillis()
}
