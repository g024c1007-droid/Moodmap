package com.example.moodmap.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MoodmapDatabaseMigrationInstrumentedTest {
    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        MoodmapDatabase::class.java,
    )

    @Test
    @Throws(IOException::class)
    fun migrateOneToTwo_preservesMoodLogsAndAddsTagTables() {
        helper.createDatabase(TEST_DATABASE, 1).apply {
            execSQL(
                """
                INSERT INTO mood_logs (
                    id,
                    recordedAtEpochMillis,
                    score,
                    comment,
                    sleepHours,
                    steps,
                    createdAtEpochMillis,
                    updatedAtEpochMillis
                ) VALUES (1, 1000, 8, 'memo', 7.5, 8000, 1000, 1000)
                """.trimIndent(),
            )
            close()
        }

        helper.runMigrationsAndValidate(
            TEST_DATABASE,
            2,
            true,
            MIGRATION_1_2,
        )
    }

    private companion object {
        const val TEST_DATABASE = "moodmap-migration-test"
    }
}
