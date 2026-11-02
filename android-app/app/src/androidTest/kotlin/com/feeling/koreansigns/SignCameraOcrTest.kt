package com.feeling.koreansigns

import android.graphics.BitmapFactory
import androidx.test.platform.app.InstrumentationRegistry
import com.feeling.koreansigns.core.domain.CardId
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.ContentCard
import com.feeling.koreansigns.core.domain.SignTextMatcher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

// Runs the bundled on-device Korean OCR model on packaged sign images (no network involved).
class SignCameraOcrTest {
    private val cards =
        listOf(
            "pharmacy" to "약국",
            "no-smoking" to "금연",
            "bank" to "은행",
            "exit" to "출구",
        ).mapIndexed { index, (id, korean) ->
            ContentCard(CardId(id), korean, "roman", CategoryId.DAILY, index, "images/$id.jpg")
        }

    private fun matchFor(asset: String): String? {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val bitmap = context.assets.open("content/images/$asset.jpg").use(BitmapFactory::decodeStream)
        val lines = runBlocking { SignTextReader.read(bitmap) }
        return SignTextMatcher
            .match(lines, cards)
            .firstOrNull()
            ?.id
            ?.value
    }

    @Test
    fun photographedPharmacySignIsRecognised() {
        assertEquals("pharmacy", matchFor("pharmacy"))
    }

    @Test
    fun illustratedSafetyAndShopSignsAreRecognised() {
        assertEquals("no-smoking", matchFor("no-smoking"))
        assertEquals("bank", matchFor("bank"))
    }
}
