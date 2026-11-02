package com.feeling.koreansigns

import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.LocaleTag
import com.feeling.koreansigns.core.domain.RecallAnswer
import com.feeling.koreansigns.core.ui.FeelingTheme
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Logical viewports on the physical device; does not claim tablet hardware validation. */
class ViewportRegressionTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val model: FeelingViewModel
        get() = ViewModelProvider(compose.activity)[FeelingViewModel::class.java]

    @Test
    fun longPseudoCopyAndRtlKeepLearningControlsReachable() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        compose.waitUntil(30_000) { model.state.value.ready }
        compose.runOnUiThread { model.reset() }
        compose.waitUntil(30_000) { !model.state.value.busy }
        viewport(360, 640, 2f, pseudoRtl = true)
        navigate(Screen.WELCOME)
        compose.onNodeWithText(expanded(copy("Get started"))).performScrollTo().assertIsDisplayed()
        screenshot("pseudo-rtl-welcome")
        navigate(Screen.SETTINGS)
        compose.onNodeWithText(expanded(copy("Reset learning data"))).performScrollTo().assertIsDisplayed()
        screenshot("pseudo-rtl-settings")
        compose.runOnUiThread { model.start(CategoryId.SAFETY) }
        compose.waitUntil(30_000) { !model.state.value.busy && model.state.value.navigation.screen == Screen.STUDY }
        compose.onNodeWithText(expanded(copy("✕ NOT YET"))).assertIsDisplayed()
        compose.onNodeWithText(expanded(copy("✓ I KNOW"))).assertIsDisplayed()
        screenshot("pseudo-rtl-study")
        compose.runOnUiThread { model.answer(RecallAnswer.NOT_YET) }
        compose.waitUntil(30_000) { !model.state.value.busy && model.state.value.navigation.screen == Screen.REVEAL }
        compose.onNodeWithContentDescription(expanded(copy("Play pronunciation"))).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(model.currentCard()!!.content.korean).assertIsDisplayed()
        compose.onNodeWithText(expanded(copy("See results"))).assertIsDisplayed()
        screenshot("pseudo-rtl-reveal")
    }

    @Test
    fun primaryControlsRemainReachableAcrossViewportsLocalesAndFonts() {
        check(BuildConfig.APPLICATION_ID.endsWith(".uitest"))
        compose.waitUntil(30_000) { model.state.value.ready }
        compose.runOnUiThread {
            compose.activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        listOf(360 to 640, 390 to 844, 412 to 915, 800 to 1280).forEach { (width, height) ->
            listOf(1f, 2f).forEach { font ->
                viewport(width, height, font)
                listOf("en", "ko", "ja", "zh-Hans").forEach { locale ->
                    compose.runOnUiThread { model.settings { it.copy(locale = LocaleTag(locale)) } }
                    compose.waitUntil(30_000) {
                        !model.state.value.busy &&
                            model.state.value.library.settings.locale.value == locale
                    }
                    val name = "$width-$height-$locale-font$font"
                    navigate(Screen.WELCOME)
                    compose.onNodeWithText(copy("Get started")).performScrollTo().assertIsDisplayed()
                    screenshot("welcome-$name")
                    navigate(Screen.SETTINGS)
                    compose.onNodeWithText(copy("Reset learning data")).performScrollTo().assertIsDisplayed()
                    screenshot("settings-$name")
                    compose.runOnUiThread {
                        model.selectCard(
                            model.state.value.library.cards
                                .first()
                                .content.id,
                        )
                    }
                    compose.waitForIdle()
                    compose
                        .onNodeWithContentDescription(
                            copy("Play pronunciation"),
                        ).performScrollTo()
                        .assertIsDisplayed()
                    check(
                        compose
                            .onAllNodesWithText(model.currentCard()!!.content.korean)
                            .fetchSemanticsNodes()
                            .any { it.layoutInfo.isPlaced },
                    )
                    compose.onNodeWithText(copy("Back to Review")).assertIsDisplayed()
                    screenshot("reveal-$name")
                }
            }
        }
    }

    private fun viewport(
        width: Int,
        height: Int,
        font: Float,
        pseudoRtl: Boolean = false,
    ) {
        val decor = compose.activity.window.decorView
        val density = minOf(decor.width.toFloat() / width, decor.height.toFloat() / height)
        compose.runOnUiThread {
            compose.activity.setContent {
                CompositionLocalProvider(
                    LocalDensity provides Density(density, font),
                    LocalLayoutDirection provides if (pseudoRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                ) {
                    Box(Modifier.size(width.dp, height.dp)) {
                        val original = model.state.collectAsStateWithLifecycle().value
                        val rendered =
                            if (pseudoRtl) {
                                original.copy(
                                    library =
                                        original.library.copy(
                                            interfaceCopy = pseudoCopy(original.library.interfaceCopy),
                                        ),
                                )
                            } else {
                                original
                            }
                        FeelingTheme { FeelingApp(rendered, model) }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun navigate(screen: Screen) {
        compose.runOnUiThread { model.navigate(screen) }
        compose.waitForIdle()
    }

    private fun copy(key: String) = model.state.value.library.interfaceCopy[key] ?: key

    private fun expanded(value: String) = "[$value $value]"

    private fun pseudoCopy(copy: Map<String, String>) = copy.mapValues { expanded(it.value) }

    private fun screenshot(name: String) {
        val file = File(compose.activity.getExternalFilesDir("viewport-evidence"), "$name.png")
        file.outputStream().use {
            compose
                .onRoot()
                .captureToImage()
                .asAndroidBitmap()
                .compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
