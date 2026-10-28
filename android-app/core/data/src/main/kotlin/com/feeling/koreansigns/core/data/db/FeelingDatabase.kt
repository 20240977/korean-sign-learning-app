package com.feeling.koreansigns.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ContentCardEntity::class,
        CardTranslationEntity::class,
        AudioAssetEntity::class,
        CardProgressEntity::class,
        StudySessionEntity::class,
        SessionAnswerEntity::class,
        RecentCardEntity::class,
        ContentPackEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class FeelingDatabase : RoomDatabase() {
    companion object {
        val MIGRATION_1_2 =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS content_pack " +
                            "(id INTEGER NOT NULL, version INTEGER NOT NULL, sha256 TEXT NOT NULL, PRIMARY KEY(id))",
                    )
                }
            }
    }

    abstract fun contentDao(): ContentDao

    abstract fun progressDao(): ProgressDao

    abstract fun sessionDao(): SessionDao
}
