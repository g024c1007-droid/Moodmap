package com.example.moodmap.core.database

import android.content.Context
import androidx.room.Room
import com.example.moodmap.data.local.MoodLogDao
import com.example.moodmap.data.local.TagDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideMoodmapDatabase(
        @ApplicationContext context: Context,
    ): MoodmapDatabase = Room.databaseBuilder(
        context,
        MoodmapDatabase::class.java,
        "moodmap.db",
    )
        .addMigrations(MIGRATION_1_2)
        .build()

    @Provides
    fun provideMoodLogDao(database: MoodmapDatabase): MoodLogDao = database.moodLogDao()

    @Provides
    fun provideTagDao(database: MoodmapDatabase): TagDao = database.tagDao()
}
