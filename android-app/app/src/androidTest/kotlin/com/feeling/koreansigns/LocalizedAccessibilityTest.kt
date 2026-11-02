package com.feeling.koreansigns

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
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
    fun welcomePreviewImageIsNamedInSelectedLanguage() {
        mapOf(
            "ko" to "한국어 간판 미리보기",
            "ja" to "韓国の看板のプレビュー",
            "zh-Hans" to "韩文招牌预览",
            "en" to "Korean sign preview",
        ).forEach { (tag, description) ->
            selectLanguage(tag)
            compose.onNodeWithContentDescription(description).assertExists()
        }
    }

    @Test
    fun languageChoiceExposesSelectedStateToAccessibility() {
        selectLanguage("ja")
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
