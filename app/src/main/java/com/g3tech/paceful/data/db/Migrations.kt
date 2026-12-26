package com.g3tech.paceful.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds the `archived` soft-delete flag to subject, study and topic. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE subject ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE study ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE topic ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
    }
}

/**
 * Topics are now only archived together with their study: archiving a single topic deletes it.
 * Removes the topics that the old model had archived on their own.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "DELETE FROM topic WHERE archived = 1 AND study_id IN (SELECT id FROM study WHERE archived = 0)"
        )
    }
}
