package com.feeling.koreansigns

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhaseOneSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun injectedFoundationScreenIsVisible() {
        composeRule.onNodeWithText("Feeling").assertIsDisplayed()
        composeRule.onNodeWithText("Phase 1 foundation ready").assertIsDisplayed()
    }
}
