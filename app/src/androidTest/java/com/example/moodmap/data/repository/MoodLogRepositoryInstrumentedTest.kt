package com.example.moodmap.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.moodmap.core.database.MIGRATION_1_2
import com.example.moodmap.core.database.MoodmapDatabase
import com.example.moodmap.core.util.TimeProvider
import com.example.moodmap.domain.model.MoodLogInput
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class MoodLogRepositoryInstrumentedTest {
    private lateinit var context: Context
    private lateinit var database: MoodmapDatabase
    private lateinit var repository: MoodLogRepository
    private val dispatcher = UnconfinedTestDispatcher()
    private val timeProvider = FixedTimeProvider()

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, MoodmapDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = createRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun createMoodLog_storesLog() = runTest {
        val id = repository.createMoodLog(input(score = 8))

        val stored = repository.getMoodLog(id)

        assertNotNull(stored)
        assertEquals(8, stored?.score)
    }

    @Test
    fun getMoodLog_returnsTags() = runTest {
        val id = repository.createMoodLog(input(tagNames = listOf("集中", "朝")))

        val stored = repository.getMoodLog(id)

        assertEquals(listOf("集中", "朝"), stored?.tagNames)
    }

    @Test
    fun updateMoodLog_updatesFields() = runTest {
        val id = repository.createMoodLog(input(score = 5, comment = "前"))

        repository.updateMoodLog(id, input(score = 9, comment = "後"))
        val stored = repository.getMoodLog(id)

        assertEquals(9, stored?.score)
        assertEquals("後", stored?.comment)
        assertEquals(1_000L, stored?.recordedAtEpochMillis)
        assertEquals(2_000L, stored?.updatedAtEpochMillis)
    }

    @Test
    fun updateMoodLog_replacesTags() = runTest {
        val id = repository.createMoodLog(input(tagNames = listOf("朝", "集中")))

        repository.updateMoodLog(id, input(tagNames = listOf("夜")))
        val stored = repository.getMoodLog(id)

        assertEquals(listOf("夜"), stored?.tagNames)
    }

    @Test
    fun deleteMoodLog_removesLogAndCrossRefs() = runTest {
        val id = repository.createMoodLog(input(tagNames = listOf("朝")))

        repository.deleteMoodLog(id)

        assertNull(repository.getMoodLog(id))
        assertEquals(0, repository.observeAllMoodLogs().first().size)
    }

    @Test
    fun fileDatabase_keepsRecordAfterReopen() = runTest {
        val databaseName = "moodmap-phase2-persistence-test.db"
        context.deleteDatabase(databaseName)
        var fileDatabase = Room.databaseBuilder(context, MoodmapDatabase::class.java, databaseName)
            .addMigrations(MIGRATION_1_2)
            .build()
        var fileRepository = createRepository(fileDatabase)
        val id = fileRepository.createMoodLog(input(score = 7, tagNames = listOf("保存確認")))
        fileDatabase.close()

        fileDatabase = Room.databaseBuilder(context, MoodmapDatabase::class.java, databaseName)
            .addMigrations(MIGRATION_1_2)
            .build()
        fileRepository = createRepository(fileDatabase)

        val stored = fileRepository.getMoodLog(id)
        assertEquals(7, stored?.score)
        assertEquals(listOf("保存確認"), stored?.tagNames)

        fileDatabase.close()
        context.deleteDatabase(databaseName)
    }

    private fun createRepository(database: MoodmapDatabase): MoodLogRepository =
        DefaultMoodLogRepository(
            database = database,
            moodLogDao = database.moodLogDao(),
            tagDao = database.tagDao(),
            timeProvider = timeProvider,
            ioDispatcher = dispatcher,
        )

    private fun input(
        score: Int = 6,
        comment: String? = "memo",
        tagNames: List<String> = emptyList(),
    ): MoodLogInput = MoodLogInput(
        score = score,
        comment = comment,
        sleepHours = 7.5,
        steps = 8_000,
        tagNames = tagNames,
        recordedAtEpochMillis = 1_000L,
    )

    private class FixedTimeProvider : TimeProvider {
        override fun nowEpochMillis(): Long = 2_000L
    }
}
