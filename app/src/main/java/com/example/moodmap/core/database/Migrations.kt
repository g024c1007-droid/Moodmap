package com.example.moodmap.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tags` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_tags_name` ON `tags` (`name`)")
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `mood_log_tag_cross_refs` (
                `moodLogId` INTEGER NOT NULL,
                `tagId` INTEGER NOT NULL,
                PRIMARY KEY(`moodLogId`, `tagId`),
                FOREIGN KEY(`moodLogId`) REFERENCES `mood_logs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`tagId`) REFERENCES `tags`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_mood_log_tag_cross_refs_moodLogId` " +
                "ON `mood_log_tag_cross_refs` (`moodLogId`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_mood_log_tag_cross_refs_tagId` " +
                "ON `mood_log_tag_cross_refs` (`tagId`)",
        )
    }
}
