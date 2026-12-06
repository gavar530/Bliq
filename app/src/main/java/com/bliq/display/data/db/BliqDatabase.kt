package com.bliq.display.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

/**
 * Upgrade-Safe Room Database for Bliq.
 *
 * IMPORTANT POLICY FOR FUTURE VERSIONS:
 * 1. NEVER use fallbackToDestructiveMigration() in production.
 * 2. When adding new columns/tables in future releases, increment `version`,
 *    add a deterministic Migration(old, new) to ALL_MIGRATIONS, and commit
 *    the exported schema JSON under app/schemas/.
 * This guarantees user history is NEVER lost when updating from Play Store.
 */
@Database(
    entities = [HistoryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class BliqDatabase : RoomDatabase() {

    abstract fun historyDao(): HistoryDao

    companion object {
        private const val DB_NAME = "bliq_database"

        // Add future schema migrations here (e.g., MIGRATION_1_2) to preserve user data forever.
        val ALL_MIGRATIONS: Array<Migration> = arrayOf()

        @Volatile
        private var INSTANCE: BliqDatabase? = null

        fun getInstance(context: Context): BliqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BliqDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    // Single-file journal: Android Auto Backup then always copies a complete database.
                    .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
