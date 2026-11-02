package com.feeling.koreansigns.core.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.feeling.koreansigns.core.data.db.FeelingDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContentPackImporterTest {
    @Test
    fun audioPackUpgradePreservesLearningAndFavorite() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val database = Room.inMemoryDatabaseBuilder(context, FeelingDatabase::class.java).build()
            try {
                val importer = ContentPackImporter(context, database)
                assertTrue(importer.seed())
                val sql = database.openHelper.writableDatabase
                sql.execSQL("UPDATE content_pack SET version = 2, sha256 = 'previous-pack'")
                sql.execSQL("UPDATE audio_asset SET duration_ms = 760 WHERE card_id = 'pharmacy'")
                sql.execSQL("INSERT INTO card_progress VALUES ('pharmacy', 'NOT_YET', 3, 0, 1, 123, 123)")
                assertTrue(importer.seed())
                sql.query("SELECT seen_count, favorite FROM card_progress WHERE card_id = 'pharmacy'").use {
                    assertTrue(it.moveToFirst())
                    assertEquals(3, it.getInt(0))
                    assertEquals(1, it.getInt(1))
                }
                val pharmacy =
                    database
                        .contentDao()
                        .observePublished()
                        .first()
                        .single { it.card.id == "pharmacy" }
                assertTrue(pharmacy.audioAssets.single().durationMillis >= 1160)
                assertFalse(importer.seed())
            } finally {
                database.close()
            }
        }

    @Test
    fun seedValidatesEveryAssetAndIsIdempotent() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val database = Room.inMemoryDatabaseBuilder(context, FeelingDatabase::class.java).build()
            try {
                val importer = ContentPackImporter(context, database)
                assertTrue(importer.seed())
                assertFalse(importer.seed())
                val cards = database.contentDao().observePublished().first()
                assertEquals(100, cards.size)
                assertEquals(400, cards.sumOf { it.translations.size })
                assertEquals(112, cards.sumOf { it.audioAssets.size })
                assertTrue(cards.flatMap { it.audioAssets }.all { it.durationMillis > 0 })
                assertEquals(11L, database.contentDao().getPack()?.version)
            } finally {
                database.close()
            }
        }

    @Test
    fun seedFailureRollsBackAllRowsAndCanRetry() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val database = Room.inMemoryDatabaseBuilder(context, FeelingDatabase::class.java).build()
            try {
                database.openHelper.writableDatabase.execSQL(
                    "CREATE TRIGGER fail_seed BEFORE INSERT ON content_pack BEGIN SELECT RAISE(ABORT, 'test failure'); END",
                )
                val importer = ContentPackImporter(context, database)
                val failure = runCatching { importer.seed() }.exceptionOrNull()
                assertTrue(failure != null)
                assertEquals(
                    0,
                    database
                        .contentDao()
                        .observePublished()
                        .first()
                        .size,
                )
                assertNull(database.contentDao().getPack())
                database.openHelper.writableDatabase.execSQL("DROP TRIGGER fail_seed")
                assertTrue(importer.seed())
                assertEquals(
                    100,
                    database
                        .contentDao()
                        .observePublished()
                        .first()
                        .size,
                )
            } finally {
                database.close()
            }
        }
}
