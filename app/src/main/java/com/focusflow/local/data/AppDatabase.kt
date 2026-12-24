/*
 * File: app/src/main/java/com/focusflow/local/data/AppDatabase.kt
 * Purpose: Creates and exposes the single Room database instance with explicit migrations.
 * Called by: FocusFlowApp during application startup.
 * What can break it: Never call fallbackToDestructiveMigration (Rule 18). Every schema change
 * must bump Constants.DATABASE_VERSION and register a Migration object here.
 */
package com.focusflow.local.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.focusflow.local.core.Constants

@Database(
    entities = [
        StudyVideo::class,
        SavedPlaylist::class,
        AppRule::class,
        FocusSession::class,
        DailyUsage::class,
        AllowedChannel::class,
        BlockedSite::class,
        AllowedSite::class
    ],
    version = Constants.DATABASE_VERSION,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `allowed_channels` (
                        `channelName` TEXT NOT NULL,
                        `addedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`channelName`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `blocked_sites` (
                        `domain` TEXT NOT NULL,
                        `addedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`domain`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `allowed_sites` (
                        `domain` TEXT NOT NULL,
                        `addedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`domain`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            val existing = instance
            if (existing != null) {
                return existing
            }
            return synchronized(this) {
                val doubleChecked = instance
                if (doubleChecked != null) {
                    doubleChecked
                } else {
                    val created = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        Constants.DATABASE_NAME
                    )
                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                        .build()
                    instance = created
                    created
                }
            }
        }
    }
}
