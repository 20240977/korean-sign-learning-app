package com.feeling.koreansigns

import android.app.Activity
import android.os.Bundle
import android.os.Debug
import android.os.SystemClock
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.lang.ref.WeakReference

class LifecycleStressTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Test
    fun repeatedLibraryTraversalAndRecreationReleaseOldActivities() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        compose.waitUntil(30_000) { model.state.value.ready }
        val retired = mutableListOf<WeakReference<Activity>>()
        val started = SystemClock.elapsedRealtime()
        repeat(10) {
            val cards = model.state.value.library.cards
            assertEquals(100, cards.size)
            cards.forEach { card ->
                compose.runOnUiThread { model.selectCard(card.content.id) }
                compose.waitForIdle()
                assertEquals(card.content.id, model.currentCard()?.content?.id)
                assertNull(model.state.value.error)
            }
            val cache = requireNotNull(coil3.SingletonImageLoader.get(compose.activity).memoryCache)
            assertTrue(cache.size <= cache.maxSize)
            retired += WeakReference<Activity>(compose.activity)
            compose.activityRule.scenario.recreate()
            compose.waitUntil(30_000) { model.state.value.ready }
            compose.waitForIdle()
        }
        compose.waitUntil(15_000) {
            System.gc()
            System.runFinalization()
            retired.all { it.get() == null }
        }
        val memory = Debug.MemoryInfo().also { Debug.getMemoryInfo(it) }
        val elapsed = SystemClock.elapsedRealtime() - started
        InstrumentationRegistry.getInstrumentation().sendStatus(
            0,
            Bundle().apply {
                putString(
                    "stream",
                    "640 displays; 10 Activities released; elapsed=${elapsed}ms; PSS=${memory.totalPss}KB\n",
                )
            },
        )
    }
}
