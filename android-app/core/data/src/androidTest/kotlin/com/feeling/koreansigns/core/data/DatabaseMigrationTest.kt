package com.feeling.koreansigns.core.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.feeling.koreansigns.core.data.db.FeelingDatabase
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {
    @Test
    fun versionOneProgressSurvivesMigration() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val name = "migration-${System.nanoTime()}.db"
            val file = context.getDatabasePath(name)
            file.parentFile?.mkdirs()
            val schemaPath = "com.feeling.koreansigns.core.data.db.FeelingDatabase/1.json"
            val schema =
                InstrumentationRegistry.getInstrumentation().context.assets.open(schemaPath).bufferedReader().use {
                    Json
                        .parseToJsonElement(it.readText())
                        .jsonObject
                        .getValue("database")
                        .jsonObject
                }
            SQLiteDatabase.openOrCreateDatabase(file, null).use { old ->
                schema.getValue("entities").jsonArray.forEach { element ->
                    val entity = element.jsonObject
                    val table = entity.getValue("tableName").jsonPrimitive.content
                    val sql = entity.getValue("createSql").jsonPrimitive.content
                    old.execSQL(sql.replace("\${TABLE_NAME}", table))
                    entity["indices"]?.jsonArray.orEmpty().forEach { index ->
                        old.execSQL(
                            index.jsonObject
                                .getValue("createSql")
                                .jsonPrimitive.content
                                .replace("\${TABLE_NAME}", table),
                        )
                    }
                }
                old.execSQL(
                    "INSERT INTO content_card VALUES ('exit', '출구', 'chul-gu', 'TRANSPORT', 0, 'exit.jpg', 1, 1)",
                )
                old.execSQL("INSERT INTO card_progress VALUES ('exit', 'I_KNOW', 2, 1, 1, 1000, 1000)")
                old.version = 1
            }
            val migrated =
                Room
                    .databaseBuilder(context, FeelingDatabase::class.java, name)
                    .addMigrations(FeelingDatabase.MIGRATION_1_2)
                    .build()
            try {
                assertEquals(2, migrated.progressDao().get("exit")?.seenCount)
                assertEquals(true, migrated.progressDao().get("exit")?.favorite)
                assertNull(migrated.contentDao().getPack())
            } finally {
                migrated.close()
                context.deleteDatabase(name)
            }
        }

    @Test
    fun missingMigrationReportsFailureWithoutDestroyingVersionOneData() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val name = "failed-migration-${System.nanoTime()}.db"
            val file = context.getDatabasePath(name)
            file.parentFile?.mkdirs()
            SQLiteDatabase.openOrCreateDatabase(file, null).use { old ->
                old.execSQL(
                    "CREATE TABLE IF NOT EXISTS content_card " +
                        "(id TEXT NOT NULL PRIMARY KEY, korean TEXT NOT NULL, romanization TEXT NOT NULL, " +
                        "category_id TEXT NOT NULL, sort_order INTEGER NOT NULL, image_asset TEXT NOT NULL, " +
                        "content_version INTEGER NOT NULL, published INTEGER NOT NULL)",
                )
                old.execSQL(
                    "INSERT INTO content_card VALUES " +
                        "('exit', '출구', 'chul-gu', 'TRANSPORT', 0, 'exit.jpg', 1, 1)",
                )
                old.version = 1
            }

            val incompatible = Room.databaseBuilder(context, FeelingDatabase::class.java, name).build()
            val failure = runCatching { incompatible.openHelper.writableDatabase }.exceptionOrNull()
            incompatible.close()

            assertTrue(failure is IllegalStateException)
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { preserved ->
                preserved.rawQuery("SELECT korean FROM content_card WHERE id = 'exit'", null).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("출구", cursor.getString(0))
                }
            }
            context.deleteDatabase(name)
        }
}
