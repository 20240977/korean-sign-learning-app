package com.feeling.koreansigns.core.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.feeling.koreansigns.core.data.db.FeelingDatabase
import com.feeling.koreansigns.core.data.db.toDomain
import com.feeling.koreansigns.core.domain.CardId
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.SessionSelectionPolicy
import com.feeling.koreansigns.core.domain.SessionSize
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PackSelectionTest {
    @Test
    fun realPackSelectionUsesStableOrderCategoriesAndAvailableCount() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val database = Room.inMemoryDatabaseBuilder(context, FeelingDatabase::class.java).build()
            try {
                ContentPackImporter(context, database).seed()
                val cards =
                    database
                        .contentDao()
                        .observePublished()
                        .first()
                        .map { it.toDomain().content }
                assertEquals(
                    listOf("pharmacy", "subway", "station", "platform", "exit"),
                    SessionSelectionPolicy.select(cards, SessionSize.SHORT).map { it.value },
                )
                val food = SessionSelectionPolicy.select(cards, SessionSize.STANDARD, CategoryId.FOOD)
                assertEquals(10, food.size)
                assertEquals(10, food.distinct().size)
                assertEquals("dakgalbi", food.first().value)
                assertEquals("bibimbap", food.last().value)
                assertEquals(true, food.all { id -> cards.single { it.id == id }.category == CategoryId.FOOD })
                val safety = SessionSelectionPolicy.select(cards, SessionSize.EXTENDED, CategoryId.SAFETY)
                assertEquals(20, safety.size)
                assertEquals(CardId("emergency"), safety.first())
                assertEquals(true, safety.all { id -> cards.single { it.id == id }.category == CategoryId.SAFETY })
                val interests = setOf(CategoryId.FOOD, CategoryId.TRANSPORT)
                val first =
                    SessionSelectionPolicy.select(
                        cards,
                        SessionSize.EXTENDED,
                        interests = interests,
                        firstSession = true,
                    )
                assertEquals(true, first.all { id -> cards.single { it.id == id }.category in interests })
                assertEquals(20, first.size)
                assertEquals(
                    CardId("pharmacy"),
                    SessionSelectionPolicy.select(cards, SessionSize.SHORT, firstSession = true).first(),
                )
                val ties = cards.take(3).map { it.copy(sortOrder = 0) }.reversed()
                assertEquals(
                    listOf("pharmacy", "station", "subway"),
                    SessionSelectionPolicy.select(ties, SessionSize.SHORT).map { it.value },
                )
            } finally {
                database.close()
            }
        }
}
