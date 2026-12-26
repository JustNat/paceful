package com.g3tech.paceful.data.db

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val dbName = "migration-test"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun migrate1To2_existingRowsAreNotArchived() {
        helper.createDatabase(dbName, 1).apply {
            execSQL("INSERT INTO study_status (id, name) VALUES (1, 'PENDING')")
            execSQL("INSERT INTO subject (id, name, description, deadline) VALUES (1, 'S', NULL, '2030-01-01')")
            execSQL("INSERT INTO study (id, name, status, subject, deadline, start_date) VALUES (1, 'St', 1, 1, '2030-01-01', '2029-01-01')")
            execSQL("INSERT INTO topic (id, name, study_id, deadline) VALUES (1, 'T', 1, NULL)")
            close()
        }

        val db = helper.runMigrationsAndValidate(dbName, 2, true, MIGRATION_1_2)
        for (table in listOf("subject", "study", "topic")) {
            db.query("SELECT archived FROM $table").use {
                it.moveToFirst()
                assertEquals(table, 0, it.getInt(0))
            }
        }
    }

    @Test
    fun migrate2To3_deletesOnlyTopicsArchivedOnTheirOwn() {
        helper.createDatabase(dbName, 2).apply {
            execSQL("INSERT INTO study_status (id, name) VALUES (1, 'PENDING')")
            execSQL("INSERT INTO study (id, name, status, subject, deadline, start_date, archived) VALUES (1, 'Active', 1, NULL, '2030-01-01', '2029-01-01', 0)")
            execSQL("INSERT INTO study (id, name, status, subject, deadline, start_date, archived) VALUES (2, 'Archived', 1, NULL, '2030-01-01', '2029-01-01', 1)")
            execSQL("INSERT INTO topic (id, name, study_id, deadline, archived) VALUES (1, 'alone', 1, NULL, 1)")
            execSQL("INSERT INTO topic (id, name, study_id, deadline, archived) VALUES (2, 'kept', 1, NULL, 0)")
            execSQL("INSERT INTO topic (id, name, study_id, deadline, archived) VALUES (3, 'with study', 2, NULL, 1)")
            close()
        }

        val db = helper.runMigrationsAndValidate(dbName, 3, true, MIGRATION_2_3)
        val ids = mutableListOf<Int>()
        db.query("SELECT id FROM topic ORDER BY id").use {
            while (it.moveToNext()) ids += it.getInt(0)
        }
        assertEquals(listOf(2, 3), ids)
    }
}
