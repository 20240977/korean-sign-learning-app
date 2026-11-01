package com.feeling.koreansigns

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.RecallAnswer
import com.feeling.koreansigns.core.domain.SessionSize
import org.junit.Rule
import org.junit.Test

class CardStackTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Test
    fun stackShowsAtMostTwoUpcomingCardsAndKeepsSizeAtLastCard() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready }
        command { model.reset() }
        command { model.settings { it.copy(sessionSize = SessionSize.SHORT) } }
        command { model.start(CategoryId.FOOD) }
        compose.onAllNodesWithTag("stack-card-1").assertCountEquals(1)
        compose.onAllNodesWithTag("stack-card-2").assertCountEquals(1)
        repeat(3) {
            command { model.answer(RecallAnswer.NOT_YET) }
            command { model.advance() }
        }
        compose.onAllNodesWithTag("stack-card-1").assertCountEquals(1)
        compose.onAllNodesWithTag("stack-card-2").assertCountEquals(0)
        command { model.answer(RecallAnswer.NOT_YET) }
        command { model.advance() }
        compose.onAllNodesWithTag("stack-card-1").assertCountEquals(0)
        compose.onAllNodesWithTag("stack-card-2").assertCountEquals(0)
        compose.onRoot().assertExists()
    }

    private fun command(block: () -> Unit) {
        compose.runOnIdle(block)
        await { !model.state.value.busy }
    }

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000L, condition)
}
