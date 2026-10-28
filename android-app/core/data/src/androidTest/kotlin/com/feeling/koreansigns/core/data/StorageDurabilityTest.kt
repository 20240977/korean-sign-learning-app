package com.feeling.koreansigns.core.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.feeling.koreansigns.core.data.db.ContentCardEntity
import com.feeling.koreansigns.core.data.db.FeelingDatabase
import com.feeling.koreansigns.core.data.db.toDomain
import com.feeling.koreansigns.core.domain.AnswerInput
import com.feeling.koreansigns.core.domain.CardId
import com.feeling.koreansigns.core.domain.LocaleTag
import com.feeling.koreansigns.core.domain.PersistAnswerCommand
import com.feeling.koreansigns.core.domain.RecallAnswer
import com.feeling.koreansigns.core.domain.SessionAnswer
import com.feeling.koreansigns.core.domain.SessionId
import com.feeling.koreansigns.core.domain.SessionStage
import com.feeling.koreansigns.core.domain.StudySession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class StorageDurabilityTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun completionAndCorrectionsSurviveDatabaseReopen() =
        runTest {
            val name = "durability-${System.nanoTime()}.db"
            var database = open(name)
            try {
                database.contentDao().upsertCards(
                    listOf(
                        ContentCardEntity("exit", "출구", "chul-gu", "TRANSPORT", 0, "exit.jpg", 1, true),
                    ),
                )
                val id = SessionId("durable-session")
                val card = CardId("exit")
                val sessions = RoomSessionAdapter(database, database.sessionDao(), database.progressDao())
                val progress =
                    RoomLearningProgressAdapter(database, database.progressDao(), database.sessionDao()) { 2000L }
                sessions.create(StudySession.start(id, listOf(card), 1000L))
                val command =
                    PersistAnswerCommand(id, SessionAnswer(card, RecallAnswer.I_KNOW, AnswerInput.BUTTON, 900L))
                progress.recordAnswer(command)
                repeat(3) {
                    progress.correctAnswer(command.copy(answer = command.answer.copy(answer = RecallAnswer.NOT_YET)))
                    progress.correctAnswer(command)
                }
                assertEquals(1, database.progressDao().get("exit")?.seenCount)
                sessions.complete(id, 2000L)
                database.close()
                database = open(name)
                val restored = requireNotNull(database.sessionDao().get(id.value)).toDomain()
                assertEquals(SessionStage.COMPLETED, restored.stage)
                assertEquals(1000L, restored.answers.getValue(card).answeredAtMillis)
                assertEquals(1, database.progressDao().completedKnownSessionCount("exit"))
                assertNull(database.sessionDao().getActive())
                RoomLearningProgressAdapter(database, database.progressDao(), database.sessionDao()) { 3000L }.reset()
                assertEquals(
                    "exit",
                    database
                        .contentDao()
                        .get("exit")
                        ?.card
                        ?.id,
                )
                assertNull(database.sessionDao().get(id.value))
            } finally {
                database.close()
                context.deleteDatabase(name)
            }
        }

    @Test
    fun settingsSurviveDataStoreRecreation() =
        runTest {
            val file = File(context.cacheDir, "durability-${System.nanoTime()}.preferences_pb")
            val firstJob = SupervisorJob()
            val secondJob = SupervisorJob()
            try {
                val first =
                    PreferenceDataStoreFactory.create(
                        scope = CoroutineScope(Dispatchers.IO + firstJob),
                    ) { file }
                PreferencesUserSettingsAdapter(first).update { it.copy(locale = LocaleTag("ja-JP")) }
                firstJob.cancelAndJoin()
                val reopened =
                    PreferenceDataStoreFactory.create(
                        scope = CoroutineScope(Dispatchers.IO + secondJob),
                    ) { file }
                assertEquals(LocaleTag("ja-JP"), PreferencesUserSettingsAdapter(reopened).settings.first().locale)
            } finally {
                firstJob.cancelAndJoin()
                secondJob.cancelAndJoin()
                file.delete()
            }
        }

    private fun open(name: String): FeelingDatabase =
        Room.databaseBuilder(context, FeelingDatabase::class.java, name).build()
}
