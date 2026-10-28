package com.feeling.koreansigns.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ContentCardEntity::class,
        CardTranslationEntity::class,
        AudioAssetEntity::class,
        CardProgressEntity::class,
        StudySessionEntity::class,
        SessionAnswerEntity::class,
        RecentCardEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class FeelingDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao

    abstract fun progressDao(): ProgressDao

    abstract fun sessionDao(): SessionDao
}
