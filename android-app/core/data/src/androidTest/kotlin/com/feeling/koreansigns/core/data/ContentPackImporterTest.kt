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
    fun seedValidatesEveryAssetAndIsIdempotent() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val database = Room.inMemoryDatabaseBuilder(context, FeelingDatabase::class.java).build()
            try {
                val importer = ContentPackImporter(context, database)
                assertTrue(importer.seed())
                assertFalse(importer.seed())
                val cards = database.contentDao().observePublished().first()
                assertEquals(64, cards.size)
                assertEquals(192, cards.sumOf { it.translations.size })
                assertEquals(76, cards.sumOf { it.audioAssets.size })
                assertTrue(cards.flatMap { it.audioAssets }.all { it.durationMillis > 0 })
                assertEquals(1L, database.contentDao().getPack()?.version)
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
                    64,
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
