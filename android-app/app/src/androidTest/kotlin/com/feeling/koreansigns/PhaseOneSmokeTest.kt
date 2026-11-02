package com.feeling.koreansigns

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhaseOneSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun offlineWelcomeAndSkipFlowAreVisible() {
        val model = ViewModelProvider(composeRule.activity)[FeelingViewModel::class.java]
        composeRule.waitUntil(30_000) { model.state.value.ready }
        if (BuildConfig.APPLICATION_ID.endsWith(".uitest")) {
            composeRule.runOnUiThread { model.reset() }
            composeRule.waitUntil(30_000) {
                !model.state.value.busy &&
                    model.state.value.library.settings.locale.value == "en"
            }
        }
        composeRule.waitUntil(30_000) {
            composeRule.onAllNodesWithText("Get started").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Learn Korean the easy way!").assertIsDisplayed()
        composeRule.onNodeWithText("Get started").performClick()
        composeRule.onNodeWithText("Choose your language").assertIsDisplayed()
        composeRule.onNodeWithText("Next").performClick()
        composeRule.waitUntil(30_000) { model.state.value.navigation.screen == Screen.HOME }
    }
}
