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
}
