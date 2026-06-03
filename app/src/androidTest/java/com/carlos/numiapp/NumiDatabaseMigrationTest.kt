package com.carlos.numiapp

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NumiDatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        NumiDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrate1To2_preservesDataAndCreatesFechaIndex() {
        val dbName = "migration-test"

        val dbV1 = helper.createDatabase(dbName, 1)
        try {
            dbV1.execSQL("INSERT INTO user_stats (id, nombre, xp, numicoins, skinEquipada) VALUES (1, 'Carlos', 40.0, 77, 'Neon Night')")
            dbV1.execSQL("INSERT INTO retos_completados (fecha, tipo) VALUES (1700000000000, 'SUMAS')")
        } finally {
            dbV1.close()
        }

        val migratedDb = helper.runMigrationsAndValidate(dbName, 2, true, NumiDatabase.MIGRATION_1_2)
        try {
            assertUserStats(migratedDb)
            assertRetosData(migratedDb)
            assertIndexExists(migratedDb)
        } finally {
            migratedDb.close()
        }
    }

    private fun assertUserStats(db: SupportSQLiteDatabase) {
        db.query("SELECT nombre, xp, numicoins, skinEquipada FROM user_stats WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Carlos", cursor.getString(0))
            assertEquals(40.0, cursor.getDouble(1), 0.0)
            assertEquals(77, cursor.getInt(2))
            assertEquals("Neon Night", cursor.getString(3))
        }
    }

    private fun assertRetosData(db: SupportSQLiteDatabase) {
        db.query("SELECT COUNT(*) FROM retos_completados").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }
    }

    private fun assertIndexExists(db: SupportSQLiteDatabase) {
        db.query("PRAGMA index_list(`retos_completados`)").use { cursor ->
            var found = false
            while (cursor.moveToNext()) {
                if (cursor.getString(cursor.getColumnIndexOrThrow("name")) == "index_retos_completados_fecha") {
                    found = true
                    break
                }
            }
            assertTrue(found)
        }
    }
}
