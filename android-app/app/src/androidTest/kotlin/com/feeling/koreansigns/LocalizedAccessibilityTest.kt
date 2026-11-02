package com.feeling.koreansigns

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.ViewModelProvider
import com.feeling.koreansigns.core.domain.LocaleTag
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class LocalizedAccessibilityTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Before
    fun prepare() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        await { model.state.value.ready && !model.state.value.busy }
        compose.runOnIdle { model.reset() }
        await { model.state.value.ready && !model.state.value.busy }
    }

    @Test
    fun welcomeTaglineFollowsSelectedLanguage() {
        mapOf(
            "ko" to "한국어를 더 쉽고 편하게 배워요!",
            "ja" to "韓国語をもっとやさしく、気軽に学ぼう！",
            "zh-Hans" to "更轻松、更简单地学韩语！",
            "en" to "Learn Korean the easy way!",
        ).forEach { (tag, tagline) ->
            selectLanguage(tag)
            compose.onNodeWithText(tagline).assertExists()
        }
    }

    @Test
    fun languageScreenMarksOnlyTheChosenLanguage() {
        selectLanguage("ja")
        compose.runOnIdle { model.navigate(Screen.LANGUAGE) }
        compose.onNodeWithText("日本語").assertIsSelected()
        compose.onNodeWithText("English").assertIsNotSelected()
    }

    @Test
    fun languageChoiceExposesSelectedStateToAccessibility() {
        selectLanguage("ja")
        compose.runOnIdle { model.navigate(Screen.SETTINGS) }
        compose.onNodeWithText("✓ 日本語").assertIsSelected()
        compose.onNodeWithText("EN").assertIsNotSelected()
        compose.onNodeWithText("한국어").assertIsNotSelected()
        compose.onNodeWithText("中文").assertIsNotSelected()
    }

    private fun selectLanguage(tag: String) {
        compose.runOnIdle {
            model.settings { it.copy(locale = LocaleTag(tag)) }
            model.navigate(Screen.WELCOME)
        }
        await { model.state.value.library.settings.locale.value == tag && !model.state.value.busy }
        compose.waitForIdle()
    }

    private fun await(condition: () -> Boolean) = compose.waitUntil(30_000L, condition)
}
